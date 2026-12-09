package hu.kriwdi.intersolarsystem.weather;

import java.util.Locale;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.body.Body;
import hu.kriwdi.intersolarsystem.body.Infection;
import hu.kriwdi.intersolarsystem.body.SuitWear;
import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.core.Difficulty;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The dead Earth's weather: calm spells of a quarter to half an hour, then a front ({@link Front}) for five to ten
 * minutes, building up and dying down over half a minute. A minute before it arrives the sky gives a sign; a weather
 * station reads the next front and its arrival to the minute.
 * <ul>
 * <li>Acid rain: under the open sky it eats armour (the sealed suit wears fast instead) and burns bare skin; crops,
 * leaves and grass die, copper corrodes. A roof is enough.</li>
 * <li>Ash storm: sight down to a few blocks, the suit's joints grind, and every unfiltered breath may carry ashlung
 * spores ({@link Infection}): a respirator or a sealed suit.</li>
 * <li>Blizzard: the wind chill takes twenty degrees and more off the felt temperature, and doubles the heat loss.</li>
 * <li>Fallout: the crater's dust drifts over everything; outdoors the dose climbs (see body.Exposure).</li>
 * </ul>
 * What each player feels ({@link Feel}) is sent to them for the sky, the fog and the particles.
 */
public final class EarthWeather extends SavedData {
	public static final ResourceKey<DamageType> ACID = ResourceKey.create(Registries.DAMAGE_TYPE, ModIds.id("acid_rain"));
	/** Build-up and dying down, ticks. */
	static final int RAMP = 600;
	/** The sign in the sky, ticks before the front. */
	static final int OMEN = 1200;
	static final int MIN_CALM = 16800;
	static final int MAX_CALM = 36000;

	/** What one player feels of the weather right now (synced to them). */
	public record Feel(byte front, float strength, boolean open) {
		public static final Feel NONE = new Feel((byte) 0, 0.0F, false);
		public static final StreamCodec<ByteBuf, Feel> STREAM_CODEC = StreamCodec.of((buf, f) -> {
			buf.writeByte(f.front);
			buf.writeFloat(f.strength);
			buf.writeBoolean(f.open);
		}, buf -> new Feel(buf.readByte(), buf.readFloat(), buf.readBoolean()));

		public Front kind() {
			return Front.of(front);
		}
	}

	public static final AttachmentType<Feel> FEEL = AttachmentRegistry.create(ModIds.id("weather"),
			b -> b.initializer(() -> Feel.NONE).syncWith(Feel.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	private record Saved(int front, long start, long end, int next, long nextStart) {
		static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.optionalFieldOf("front", 0).forGetter(Saved::front),
				Codec.LONG.optionalFieldOf("start", 0L).forGetter(Saved::start),
				Codec.LONG.optionalFieldOf("end", 0L).forGetter(Saved::end),
				Codec.INT.optionalFieldOf("next", 0).forGetter(Saved::next),
				Codec.LONG.optionalFieldOf("next_start", -1L).forGetter(Saved::nextStart))
				.apply(i, Saved::new));
	}

	public static final Codec<EarthWeather> CODEC = Saved.CODEC.xmap(s -> {
		EarthWeather w = new EarthWeather();
		w.front = Front.of(s.front());
		w.start = s.start();
		w.end = s.end();
		w.next = Front.of(s.next());
		w.nextStart = s.nextStart();
		return w;
	}, w -> new Saved(w.front.ordinal(), w.start, w.end, w.next.ordinal(), w.nextStart));
	public static final SavedDataType<EarthWeather> TYPE = new SavedDataType<>(ModIds.id("earth_weather"),
			EarthWeather::new, CODEC, null);

	private Front front = Front.CLEAR;
	private long start;
	private long end;
	private Front next = Front.CLEAR;
	/** When the next front arrives; -1 not planned yet. */
	private long nextStart = -1L;
	private boolean omenGiven;

	public static EarthWeather get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(EarthWeather::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
				Commands.literal("iss").then(Commands.literal("weather")
						.then(Commands.literal("forecast").executes(c -> {
							c.getSource().sendSuccess(() -> forecast(c.getSource().getServer()), false);
							return 1;
						}))
						.then(Commands.argument("front", StringArgumentType.word())
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.suggests((c, b) -> SharedSuggestionProvider.suggest(
										java.util.Arrays.stream(Front.values()).map(Front::id), b))
								.executes(c -> force(c.getSource(), StringArgumentType.getString(c, "front"), 6))
								.then(Commands.argument("minutes", IntegerArgumentType.integer(1, 60))
										.executes(c -> force(c.getSource(), StringArgumentType.getString(c, "front"),
												IntegerArgumentType.getInteger(c, "minutes"))))))));
	}

	private static int force(CommandSourceStack source, String id, int minutes) {
		Front f = Front.byId(id);
		if (f == null) {
			source.sendFailure(Component.literal("Unknown front: " + id));
			return 0;
		}
		MinecraftServer server = source.getServer();
		get(server).set(f, server.overworld().getGameTime(), minutes * 1200L, server.overworld().getRandom(),
				Body.difficulty(server));
		source.sendSuccess(() -> Component.literal("Earth weather: " + f.id() + " for " + minutes + " min"), true);
		return 1;
	}

	/** Starts a front now (CLEAR ends the current one) and plans the next. */
	public void set(Front f, long now, long ticks, RandomSource random, Difficulty diff) {
		if (f == Front.CLEAR) {
			front = Front.CLEAR;
			end = now;
			plan(now, random, diff);
		} else {
			front = f;
			// Starting at full strength (a forced front skips the build-up).
			start = now - RAMP;
			end = now + ticks;
			next = Front.CLEAR;
			nextStart = -1L;
		}
		setDirty();
	}

	public Front front() {
		return front;
	}

	public Front next() {
		return next;
	}

	public long nextStart() {
		return nextStart;
	}

	public long end() {
		return end;
	}

	/** The front's strength now, 0 to 1: building up, full, dying down. */
	public float intensity(long now) {
		if (front == Front.CLEAR || now >= end) {
			return 0.0F;
		}
		return Math.max(0.0F, Math.min(1.0F, Math.min((now - start) / (float) RAMP, (end - now) / (float) RAMP)));
	}

	/** How hard a front hits a spot right now (0 when it is another front or clear). */
	public static float strength(ServerLevel level, BlockPos pos, Front kind) {
		if (!level.dimension().equals(Level.OVERWORLD)) {
			return 0.0F;
		}
		EarthWeather w = get(level.getServer());
		if (w.front != kind) {
			return 0.0F;
		}
		float intensity = w.intensity(level.getGameTime());
		return intensity <= 0.0F ? 0.0F : intensity * kind.local(level.getBiome(pos), pos.getY());
	}

	/** The weather's push on the felt temperature, °C (body.Climate). */
	public static float chill(ServerLevel level, BlockPos pos, boolean open) {
		float blizzard = strength(level, pos, Front.BLIZZARD);
		if (blizzard > 0.0F) {
			return (open ? -24.0F : -8.0F) * blizzard;
		}
		float rain = strength(level, pos, Front.ACID_RAIN);
		if (rain > 0.0F) {
			return (open ? -5.0F : -1.5F) * rain;
		}
		float ash = strength(level, pos, Front.ASH_STORM);
		// The ash hides the sun.
		return open ? -4.0F * ash : 0.0F;
	}

	/** Wind chill on the heat flow (1: still air). */
	public static float wind(ServerLevel level, BlockPos pos, boolean open) {
		return open ? 1.0F + 1.0F * strength(level, pos, Front.BLIZZARD) : 1.0F;
	}

	/** The fallout cloud's dose rate at a spot, mSv/s, before any protection (indoors a little dust gets in). */
	public static float fallout(ServerLevel level, BlockPos pos, boolean open) {
		float f = strength(level, pos, Front.FALLOUT);
		return f <= 0.0F ? 0.0F : (open ? 3.2F : 0.35F) * f;
	}

	private void plan(long now, RandomSource random, Difficulty diff) {
		int total = 0;
		for (Front f : Front.values()) {
			total += f.weight;
		}
		int pick = random.nextInt(total);
		Front chosen = Front.ACID_RAIN;
		for (Front f : Front.values()) {
			pick -= f.weight;
			if (f.weight > 0 && pick < 0) {
				chosen = f;
				break;
			}
		}
		double calm = (MIN_CALM + random.nextInt(MAX_CALM - MIN_CALM))
				* (diff == Difficulty.EASY ? 1.4 : diff == Difficulty.REALISTIC ? 0.7 : 1.0);
		next = chosen;
		nextStart = now + (long) calm;
		omenGiven = false;
		setDirty();
	}

	private static void tick(MinecraftServer server) {
		ServerLevel earth = server.overworld();
		long now = earth.getGameTime();
		if (now % 20 != 3) {
			return;
		}
		EarthWeather w = get(server);
		Difficulty diff = Body.difficulty(server);
		if (w.front != Front.CLEAR && now >= w.end) {
			Front over = w.front;
			w.front = Front.CLEAR;
			w.setDirty();
			announce(earth, over, over.key("over"), ChatFormatting.GREEN);
		}
		if (w.front == Front.CLEAR && w.nextStart < 0) {
			w.plan(now, earth.getRandom(), diff);
		}
		if (w.front == Front.CLEAR && !w.omenGiven && w.nextStart - now <= OMEN) {
			w.omenGiven = true;
			announce(earth, w.next, w.next.key("omen"), ChatFormatting.GOLD);
		}
		if (w.front == Front.CLEAR && now >= w.nextStart) {
			Front f = w.next;
			w.front = f;
			w.start = now;
			w.end = now + f.minTicks + earth.getRandom().nextInt(f.maxTicks - f.minTicks);
			w.next = Front.CLEAR;
			w.nextStart = -1L;
			w.setDirty();
			announce(earth, f, f.key("start"), ChatFormatting.RED);
		}
		float intensity = w.intensity(now);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level() != earth) {
				if (player.getAttachedOrElse(FEEL, Feel.NONE) != Feel.NONE) {
					player.setAttached(FEEL, Feel.NONE);
				}
				continue;
			}
			BlockPos pos = player.blockPosition();
			Holder<Biome> biome = earth.getBiome(pos);
			float local = intensity * w.front.local(biome, pos.getY());
			boolean open = earth.canSeeSky(BlockPos.containing(player.getEyePosition()));
			Feel feel = new Feel((byte) (local > 0.0F ? w.front.ordinal() : 0), local, open);
			Feel before = player.getAttachedOrElse(FEEL, Feel.NONE);
			if (before.front() != feel.front() || before.open() != feel.open()
					|| Math.abs(before.strength() - feel.strength()) > 0.02F) {
				player.setAttached(FEEL, feel);
			}
			if (local > 0.05F && !player.isCreative() && !player.isSpectator()) {
				expose(player, earth, w.front, local, open, diff, now);
			}
			if (w.front == Front.ACID_RAIN && local > 0.0F) {
				corrode(earth, pos, w.front, intensity, earth.getRandom());
			}
		}
	}

	/** One second out in the weather. */
	private static void expose(ServerPlayer player, ServerLevel level, Front front, float local, boolean open,
			Difficulty diff, long now) {
		float wearScale = diff == Difficulty.EASY ? 0.6F : diff == Difficulty.REALISTIC ? 1.4F : 1.0F;
		boolean suit = ModArmor.fullSuit(player);
		switch (front) {
			case ACID_RAIN -> {
				if (!open) {
					return;
				}
				if (suit) {
					SuitWear.wear(player, 0.0004F * local * wearScale);
					return;
				}
				boolean armour = false;
				if (now / 20 % 2 == 0) {
					for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
							EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
						ItemStack piece = player.getItemBySlot(slot);
						if (!piece.isEmpty() && piece.isDamageableItem()) {
							piece.hurtAndBreak(1, player, slot);
							armour = true;
						}
					}
				}
				// Whatever the armour leaves bare burns.
				if (local > 0.35F && now / 20 % (armour ? 6 : 3) == 0) {
					player.hurtServer(level, new DamageSource(level.registryAccess()
							.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ACID)), 1.0F);
					level.playSound(null, player.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS,
							0.25F, 1.8F);
				}
			}
			case ASH_STORM -> {
				if (open) {
					if (suit) {
						SuitWear.wear(player, 0.00018F * local * wearScale);
					}
					player.causeFoodExhaustion(0.06F * local);
					if (local > 0.6F) {
						Body.effect(player, MobEffects.SLOWNESS, 0);
					}
				}
				// The fine spores get in everywhere the wind does: less indoors, but not none.
				Infection.breathe(player, (open ? 0.004F : 0.0008F) * local);
			}
			case BLIZZARD -> {
				if (open && local > 0.5F) {
					Body.effect(player, MobEffects.SLOWNESS, 0);
				}
			}
			default -> {
			}
		}
	}

	/** A few columns around a player under acid rain: crops and leaves die, grass and farmland spoil, copper ages. */
	private static void corrode(ServerLevel level, BlockPos around, Front front, float intensity, RandomSource random) {
		for (int i = 0; i < 4; i++) {
			int x = around.getX() + random.nextInt(41) - 20;
			int z = around.getZ() + random.nextInt(41) - 20;
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z)).below();
			if (!level.isLoaded(top)) {
				continue;
			}
			float local = intensity * front.local(level.getBiome(top), top.getY());
			if (random.nextFloat() >= local * 0.35F) {
				continue;
			}
			spoil(level, top);
		}
	}

	/** What acid rain does to the top of one column (crops on {@code top}, or {@code top} itself). */
	static void spoil(ServerLevel level, BlockPos top) {
		{
			BlockState state = level.getBlockState(top);
			BlockState above = level.getBlockState(top.above());
			if (above.getBlock() instanceof CropBlock || above.getBlock() instanceof StemBlock
					|| above.getBlock() instanceof VegetationBlock || above.is(BlockTags.FLOWERS)
					|| above.is(BlockTags.SAPLINGS)) {
				level.setBlock(top.above(), Blocks.AIR.defaultBlockState(), 3);
				level.levelEvent(2001, top.above(), net.minecraft.world.level.block.Block.getId(above));
			} else if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock) {
				level.destroyBlock(top, false);
			} else if (state.is(BlockTags.LEAVES)) {
				level.destroyBlock(top, false);
			} else if (state.getBlock() instanceof FarmlandBlock || state.is(Blocks.GRASS_BLOCK)) {
				level.setBlock(top, Blocks.COARSE_DIRT.defaultBlockState(), 3);
			} else if (state.getBlock() instanceof WeatheringCopper copper) {
				copper.getNext(state).ifPresent(aged -> level.setBlock(top, aged, 3));
			}
		}
	}

	private static void announce(ServerLevel earth, Front front, String key, ChatFormatting colour) {
		for (ServerPlayer player : earth.players()) {
			BlockPos pos = player.blockPosition();
			if (front.local(earth.getBiome(pos), pos.getY()) > 0.2F) {
				player.sendSystemMessage(Component.translatable(key).withStyle(colour));
				if (colour == ChatFormatting.RED) {
					earth.playSound(null, pos, SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, 0.4F, 0.5F);
				}
			}
		}
	}

	/** The weather station's reading: what is out there now and what comes next, to the minute. */
	public static Component forecast(MinecraftServer server) {
		EarthWeather w = get(server);
		long now = server.overworld().getGameTime();
		Component nowLine = w.front == Front.CLEAR || now >= w.end
				? Component.translatable("weather.intersolarsystem.forecast.clear")
				: Component.translatable("weather.intersolarsystem.forecast.now",
						Component.translatable(w.front.key("name")),
						Math.round(w.intensity(now) * 100), minutes(w.end - now));
		Component nextLine = w.nextStart < 0 || w.next == Front.CLEAR
				? Component.translatable("weather.intersolarsystem.forecast.after")
				: Component.translatable("weather.intersolarsystem.forecast.next",
						Component.translatable(w.next.key("name")), minutes(w.nextStart - now));
		return Component.empty().append(nowLine.copy().withStyle(ChatFormatting.AQUA)).append("\n")
				.append(nextLine.copy().withStyle(ChatFormatting.GRAY));
	}

	private static String minutes(long ticks) {
		long m = Math.max(0, (ticks + 599) / 1200);
		return String.format(Locale.ROOT, "%d", Math.max(1, m));
	}
}
