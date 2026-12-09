package hu.kriwdi.intersolarsystem.camp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.core.Difficulty;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.core.ModSettings;
import hu.kriwdi.intersolarsystem.creature.Creatures;
import hu.kriwdi.intersolarsystem.creature.Survivor;

/**
 * The survivor camps of the dead Earth. Each camp lives around its notice board ({@link CampBoard}):
 * <ul>
 * <li><b>People</b>: four of them, who stay within the fence; the dead are replaced by newcomers, slowly.</li>
 * <li><b>Reputation</b>, per player and camp: stranger, known (15), trusted (50), one of us (120). Trading, jobs and
 * defending the camp raise it; killing one of them drops it, and far enough down the camp shoots on sight.</li>
 * <li><b>Trade</b> ({@link #OFFERS}): salvage and metal for water, food, medicine and gear; better offers at higher
 * reputation; the stock comes back over the day.</li>
 * <li><b>Jobs</b>: three on the board at a time: deliver supplies, cull the hounds or drones around the camp, find the
 * scout who did not come back (the board says where they were last heard; their campfire still smokes).</li>
 * <li><b>Attacks</b>: now and then, with someone the camp knows nearby, hounds (at night), crawlers or drones fall on
 * the camp. Everyone who helps is remembered.</li>
 * </ul>
 */
public final class Camps extends SavedData {
	public static final ResourceKey<Structure> STRUCTURE = ResourceKey.create(Registries.STRUCTURE,
			ModIds.id("survivor_camp"));
	public static final String RAIDER_TAG = "intersolarsystem_raider";
	static final int PEOPLE = 4;
	static final int HOME_RADIUS = 15;
	static final int RESTOCK = 12000;

	/** A trade: {@code cost} for {@code result}, from reputation tier {@code tier}, {@code stock} a day. */
	public record Offer(String cost, int costCount, String result, int resultCount, int tier, int stock) {
		public Item costItem() {
			return item(cost);
		}

		public Item resultItem() {
			return item(result);
		}
	}

	public static final List<Offer> OFFERS = List.of(
			new Offer("intersolarsystem:scrap_metal", 8, "intersolarsystem:clean_water_canister", 1, 0, 4),
			new Offer("intersolarsystem:scrap_metal", 6, "minecraft:bread", 3, 0, 4),
			new Offer("intersolarsystem:salvaged_wiring", 4, "minecraft:arrow", 12, 0, 3),
			new Offer("minecraft:iron_ingot", 3, "intersolarsystem:air_filter", 1, 0, 3),
			new Offer("intersolarsystem:cooked_boar_meat", 3, "intersolarsystem:salvaged_circuit", 1, 0, 3),
			new Offer("intersolarsystem:salvaged_circuit", 2, "intersolarsystem:antibiotics", 1, 1, 2),
			new Offer("intersolarsystem:battery_cell", 1, "intersolarsystem:medkit", 1, 1, 2),
			new Offer("intersolarsystem:scrap_metal", 12, "intersolarsystem:respirator", 1, 1, 1),
			new Offer("minecraft:copper_ingot", 6, "intersolarsystem:iodine_tablets", 2, 1, 2),
			new Offer("intersolarsystem:titanium_plate", 2, "intersolarsystem:rad_injector", 1, 2, 1),
			new Offer("intersolarsystem:salvaged_circuit", 4, "intersolarsystem:dosimeter", 1, 2, 1),
			new Offer("minecraft:iron_ingot", 8, "minecraft:crossbow", 1, 2, 1),
			new Offer("intersolarsystem:battery_cell", 2, "intersolarsystem:field_radio", 1, 2, 1),
			new Offer("intersolarsystem:salvaged_circuit", 6, "intersolarsystem:oxygen_canister", 4, 3, 2),
			new Offer("intersolarsystem:rare_earth_magnet", 2, "intersolarsystem:prussian_blue", 2, 3, 1),
			new Offer("intersolarsystem:scrap_metal", 24, "minecraft:golden_apple", 1, 3, 1));

	/** What the jobs ask for: deliveries (item, count) and culls (creature, count). */
	static final List<String[]> DELIVERIES = List.of(new String[] {"intersolarsystem:clean_water_canister", "4"},
			new String[] {"intersolarsystem:air_filter", "3"}, new String[] {"intersolarsystem:medkit", "2"},
			new String[] {"minecraft:bread", "10"}, new String[] {"intersolarsystem:cooked_boar_meat", "6"},
			new String[] {"intersolarsystem:battery_cell", "3"}, new String[] {"intersolarsystem:repair_kit", "2"},
			new String[] {"intersolarsystem:scrap_metal", "32"}, new String[] {"intersolarsystem:salvaged_circuit", "8"},
			new String[] {"intersolarsystem:sealant", "6"}, new String[] {"minecraft:wheat_seeds", "16"});
	static final List<String[]> CULLS = List.of(new String[] {"intersolarsystem:rot_hound", "6"},
			new String[] {"intersolarsystem:scrap_crawler", "5"}, new String[] {"intersolarsystem:sentry_drone", "3"},
			new String[] {"intersolarsystem:acid_toad", "4"});
	/** What a job pays (item, count), besides the reputation. */
	static final List<String[]> REWARDS = List.of(new String[] {"intersolarsystem:antibiotics", "2"},
			new String[] {"intersolarsystem:medkit", "2"}, new String[] {"intersolarsystem:respirator", "1"},
			new String[] {"intersolarsystem:iodine_tablets", "3"}, new String[] {"intersolarsystem:battery_cell", "2"},
			new String[] {"intersolarsystem:rad_injector", "1"}, new String[] {"intersolarsystem:titanium_plate", "3"},
			new String[] {"intersolarsystem:oxygen_canister", "3"}, new String[] {"intersolarsystem:splint", "2"},
			new String[] {"intersolarsystem:heat_pack", "3"}, new String[] {"intersolarsystem:repair_kit", "2"});
	static final int[] QUEST_REP = {8, 10, 16};

	public static final Codec<Camps> CODEC = Camp.CODEC.listOf().xmap(list -> {
		Camps c = new Camps();
		list.forEach(camp -> c.camps.put(camp.board.asLong(), camp));
		return c;
	}, c -> List.copyOf(c.camps.values()));
	public static final SavedDataType<Camps> TYPE = new SavedDataType<>(ModIds.id("survivor_camps"), Camps::new,
			CODEC, null);

	private final Map<Long, Camp> camps = new HashMap<>();

	static Item item(String id) {
		return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
	}

	public static Camps get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public static void register() {
		CampBoard.initialize();
		CampItems.initialize();
		ServerTickEvents.END_SERVER_TICK.register(Camps::tick);
		ServerLivingEntityEvents.AFTER_DEATH.register(Camps::died);
		net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher, access, env) ->
				dispatcher.register(net.minecraft.commands.Commands.literal("iss").then(
						net.minecraft.commands.Commands.literal("camp")
								.requires(net.minecraft.commands.Commands.hasPermission(
										net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
								.then(net.minecraft.commands.Commands.literal("raid").executes(c -> command(c.getSource(), null)))
								.then(net.minecraft.commands.Commands.literal("standing").then(
										net.minecraft.commands.Commands.argument("value",
												com.mojang.brigadier.arguments.IntegerArgumentType.integer(-200, 400))
												.executes(c -> command(c.getSource(),
														com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,
																"value"))))))));
	}

	/** Test command: the nearest camp (within 64 blocks) is raided at once, or the player's standing is set. */
	private static int command(net.minecraft.commands.CommandSourceStack source, Integer standing)
			throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		Optional<Camp> found = near(source.getServer(), player.blockPosition(), 64);
		if (found.isEmpty()) {
			source.sendFailure(Component.literal("No survivor camp board within 64 blocks (open its board once first)."));
			return 0;
		}
		Camp camp = found.get();
		ServerLevel level = player.level();
		if (standing == null) {
			camp.nextRaid = level.getGameTime();
			source.sendSuccess(() -> Component.literal("Raid starts at the next board tick."), true);
		} else {
			reputation(level, camp, player, standing - camp.reputation(player.getUUID()));
			source.sendSuccess(() -> Component.literal("Standing set to " + standing), true);
		}
		get(source.getServer()).setDirty();
		return 1;
	}

	public List<Camp> all() {
		return List.copyOf(camps.values());
	}

	/** The camp of a board (set up the first time it is seen). */
	public static Camp camp(ServerLevel level, BlockPos board) {
		Camps all = get(level.getServer());
		Camp camp = all.camps.get(board.asLong());
		if (camp == null) {
			camp = new Camp(board, nameFor(level, board));
			long now = level.getGameTime();
			RandomSource random = RandomSource.create(board.asLong());
			for (Offer o : OFFERS) {
				camp.stock.add(o.stock());
			}
			camp.restock = now + RESTOCK;
			camp.nextRaid = now + 30000 + random.nextInt(24000);
			while (camp.quests.size() < 3) {
				camp.quests.add(newQuest(camp, random));
			}
			all.camps.put(board.asLong(), camp);
			all.setDirty();
		}
		return camp;
	}

	/** The camp a spot belongs to (within 40 blocks of its board), if any. */
	public static Optional<Camp> near(MinecraftServer server, BlockPos pos, int reach) {
		Camp best = null;
		double bestDist = (double) reach * reach;
		for (Camp c : get(server).camps.values()) {
			double d = c.board.distSqr(pos);
			if (d < bestDist) {
				best = c;
				bestDist = d;
			}
		}
		return Optional.ofNullable(best);
	}

	/** A camp's name follows its site (so the radio and the board agree). */
	static int nameFor(ServerLevel level, BlockPos board) {
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		Optional<Holder.Reference<Structure>> structure = registry.get(STRUCTURE);
		if (structure.isPresent()) {
			StructureStart start = level.structureManager().getStructureWithPieceAt(board,
					net.minecraft.core.HolderSet.direct(structure.get()));
			if (start.isValid()) {
				return nameForChunk(start.getChunkPos().x(), start.getChunkPos().z());
			}
		}
		return nameForChunk(board.getX() >> 4, board.getZ() >> 4);
	}

	public static int nameForChunk(int cx, int cz) {
		long h = cx * 341873128712L + cz * 132897987541L;
		h ^= h >>> 29;
		return (int) Math.floorMod(h, (long) Camp.NAMES);
	}

	static Camp.Quest newQuest(Camp camp, RandomSource random) {
		boolean scoutOut = camp.quests.stream().anyMatch(q -> q.kind() == Camp.Quest.SCOUT);
		int roll = random.nextInt(10);
		int reward = random.nextInt(REWARDS.size());
		if (roll < 2 && !scoutOut) {
			double angle = random.nextDouble() * Math.PI * 2;
			int dist = 180 + random.nextInt(140);
			BlockPos site = new BlockPos(camp.board.getX() + (int) (Math.cos(angle) * dist), 0,
					camp.board.getZ() + (int) (Math.sin(angle) * dist));
			return new Camp.Quest(Camp.Quest.SCOUT, "intersolarsystem:scout_tags", 1, 0, reward, site, false);
		}
		if (roll < 6) {
			String[] c = CULLS.get(random.nextInt(CULLS.size()));
			return new Camp.Quest(Camp.Quest.CULL, c[0], Integer.parseInt(c[1]), 0, reward, BlockPos.ZERO, false);
		}
		String[] d = DELIVERIES.get(random.nextInt(DELIVERIES.size()));
		return new Camp.Quest(Camp.Quest.DELIVER, d[0], Integer.parseInt(d[1]), 0, reward, BlockPos.ZERO, false);
	}

	/** Changes a player's standing in a camp (and says so). */
	public static void reputation(ServerLevel level, Camp camp, ServerPlayer player, int change) {
		int before = camp.reputation(player.getUUID());
		int after = Mth.clamp(before + change, -200, 400);
		camp.rep.put(player.getUUID(), after);
		get(level.getServer()).setDirty();
		int was = Camp.tier(before);
		int now = Camp.tier(after);
		if (now != was) {
			player.sendSystemMessage(Component.translatable("camp.intersolarsystem.tier_change",
					Component.translatable("camp.intersolarsystem.name." + camp.name),
					Component.translatable("camp.intersolarsystem.tier." + now))
					.withStyle(now > was ? ChatFormatting.GREEN : ChatFormatting.RED));
		}
	}

	/** Whether a camp's people treat this player as an enemy. */
	public static boolean hostileTo(Survivor survivor, LivingEntity target) {
		if (!(target instanceof ServerPlayer player) || !survivor.hasHome()
				|| !(survivor.level() instanceof ServerLevel level)) {
			return false;
		}
		Camp camp = get(level.getServer()).camps.get(survivor.getHomePosition().asLong());
		return camp != null && camp.reputation(player.getUUID()) < Camp.HOSTILE;
	}

	/** Trades once; false if the player cannot pay, the tier is too low or the stock is out. */
	public static boolean trade(ServerLevel level, Camp camp, ServerPlayer player, int index) {
		if (index < 0 || index >= OFFERS.size()) {
			return false;
		}
		Offer o = OFFERS.get(index);
		if (Camp.tier(camp.reputation(player.getUUID())) < o.tier() || camp.stock.get(index) <= 0
				|| count(player, o.costItem()) < o.costCount()) {
			return false;
		}
		take(player, o.costItem(), o.costCount());
		give(player, new ItemStack(o.resultItem(), o.resultCount()));
		camp.stock.set(index, camp.stock.get(index) - 1);
		get(level.getServer()).setDirty();
		level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.6F, 0.8F);
		reputation(level, camp, player, 1);
		return true;
	}

	/**
	 * Works on job {@code index}: hands over what a delivery needs, or collects a finished cull's or scout search's
	 * pay. Returns true if the job was completed.
	 */
	public static boolean work(ServerLevel level, Camp camp, ServerPlayer player, int index) {
		if (index < 0 || index >= camp.quests.size()) {
			return false;
		}
		Camp.Quest q = camp.quests.get(index);
		if (q.kind() == Camp.Quest.DELIVER || q.kind() == Camp.Quest.SCOUT) {
			Item wanted = item(q.target());
			int give = Math.min(q.need() - q.have(), count(player, wanted));
			if (give > 0) {
				take(player, wanted, give);
				q = q.with(q.have() + give);
				camp.quests.set(index, q);
			}
		}
		if (!q.done()) {
			get(level.getServer()).setDirty();
			return false;
		}
		String[] pay = REWARDS.get(Math.floorMod(q.reward(), REWARDS.size()));
		give(player, new ItemStack(item(pay[0]), Integer.parseInt(pay[1])));
		reputation(level, camp, player, QUEST_REP[q.kind()]);
		level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
		camp.quests.set(index, newQuest(camp, level.getRandom()));
		get(level.getServer()).setDirty();
		return true;
	}

	static int count(Player player, Item item) {
		int n = 0;
		for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
			if (s.is(item)) {
				n += s.getCount();
			}
		}
		return n;
	}

	private static void take(Player player, Item item, int amount) {
		for (ItemStack s : player.getInventory().getNonEquipmentItems()) {
			if (amount <= 0) {
				break;
			}
			if (s.is(item)) {
				int t = Math.min(amount, s.getCount());
				s.shrink(t);
				amount -= t;
			}
		}
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.spawnAtLocation((ServerLevel) player.level(), stack);
		}
	}

	/** Every two seconds while the board's chunk is loaded: the people, the stock, the attacks. */
	static void boardTick(ServerLevel level, BlockPos board) {
		Camp camp = camp(level, board);
		long now = level.getGameTime();
		Camps all = get(level.getServer());
		if (now >= camp.restock) {
			for (int i = 0; i < OFFERS.size() && i < camp.stock.size(); i++) {
				camp.stock.set(i, OFFERS.get(i).stock());
			}
			camp.restock = now + RESTOCK;
			all.setDirty();
		}
		// The people.
		List<Survivor> people = level.getEntitiesOfClass(Survivor.class, new AABB(board).inflate(HOME_RADIUS + 8),
				s -> s.isAlive());
		if (people.size() < PEOPLE && (camp.nextNewcomer == 0 || now >= camp.nextNewcomer)) {
			int missing = camp.nextNewcomer == 0 ? PEOPLE - people.size() : 1;
			for (int i = 0; i < missing; i++) {
				spawnSurvivor(level, board);
			}
			camp.nextNewcomer = now + 9600;
			all.setDirty();
		}
		for (Survivor s : people) {
			if (!s.hasHome()) {
				s.setHomeTo(board, HOME_RADIUS);
				s.setPersistenceRequired();
			}
		}
		raids(level, camp, people, now);
	}

	private static void spawnSurvivor(ServerLevel level, BlockPos board) {
		RandomSource r = level.getRandom();
		for (int tries = 0; tries < 8; tries++) {
			int x = board.getX() + r.nextInt(13) - 6;
			int z = board.getZ() + r.nextInt(13) - 6;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos at = new BlockPos(x, y, z);
			if (Math.abs(y - board.getY()) > 6 || !level.getBlockState(at).isAir()) {
				continue;
			}
			Survivor s = Creatures.SURVIVOR.spawn(level, at, EntitySpawnReason.STRUCTURE);
			if (s != null) {
				s.setHomeTo(board, HOME_RADIUS);
				s.setPersistenceRequired();
			}
			return;
		}
	}

	private static void raids(ServerLevel level, Camp camp, List<Survivor> people, long now) {
		Camps all = get(level.getServer());
		if (camp.raiding()) {
			camp.raiders.removeIf(id -> {
				Entity e = level.getEntity(id);
				return e == null || !e.isAlive();
			});
			if (!camp.raiders.isEmpty() && now < camp.raidEnds) {
				// Point the raiders at the camp.
				for (UUID id : camp.raiders) {
					if (level.getEntity(id) instanceof Mob m && m.getTarget() == null && !people.isEmpty()) {
						m.setTarget(people.get(level.getRandom().nextInt(people.size())));
					}
				}
				return;
			}
			// Over: beaten off or given up.
			boolean held = !people.isEmpty();
			for (Map.Entry<UUID, Integer> e : camp.help.entrySet()) {
				if (level.getServer().getPlayerList().getPlayer(e.getKey()) instanceof ServerPlayer p) {
					p.sendSystemMessage(Component.translatable(held ? "camp.intersolarsystem.raid.held"
							: "camp.intersolarsystem.raid.lost",
							Component.translatable("camp.intersolarsystem.name." + camp.name), e.getValue())
							.withStyle(held ? ChatFormatting.GREEN : ChatFormatting.GRAY));
					if (held) {
						reputation(level, camp, p, 12);
					}
				}
			}
			for (UUID id : camp.raiders) {
				if (level.getEntity(id) instanceof Mob m) {
					m.setTarget(null);
					m.setPersistenceRequired();
				}
			}
			camp.raiders.clear();
			camp.help.clear();
			camp.nextRaid = now + 48000 + level.getRandom().nextInt(48000);
			all.setDirty();
			return;
		}
		if (now < camp.nextRaid || people.isEmpty()
				|| ModSettings.get(level.getServer()).difficulty() == Difficulty.EASY && now < camp.nextRaid + 24000) {
			return;
		}
		// Only with someone the camp knows close by (a raid nobody sees would just empty the camp).
		ServerPlayer witness = null;
		for (ServerPlayer p : level.players()) {
			if (!p.isSpectator() && p.distanceToSqr(board(camp)) < 56 * 56
					&& camp.reputation(p.getUUID()) >= 0) {
				witness = p;
				break;
			}
		}
		if (witness == null) {
			return;
		}
		RandomSource r = level.getRandom();
		boolean night = !level.isBrightOutside();
		EntityType<? extends Mob> kind = night ? Creatures.ROT_HOUND
				: r.nextBoolean() ? Creatures.SCRAP_CRAWLER : Creatures.SENTRY_DRONE;
		int count = kind == Creatures.ROT_HOUND ? 4 + r.nextInt(3) : kind == Creatures.SCRAP_CRAWLER ? 3 + r.nextInt(3)
				: 2 + r.nextInt(2);
		if (ModSettings.get(level.getServer()).difficulty() == Difficulty.REALISTIC) {
			count += 2;
		}
		double angle = r.nextDouble() * Math.PI * 2;
		for (int i = 0; i < count; i++) {
			double a = angle + (r.nextDouble() - 0.5) * 0.6;
			int dist = 26 + r.nextInt(8);
			int x = camp.board.getX() + (int) (Math.cos(a) * dist);
			int z = camp.board.getZ() + (int) (Math.sin(a) * dist);
			BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			Mob raider = kind.spawn(level, kind == Creatures.SENTRY_DRONE ? at.above(4) : at, EntitySpawnReason.EVENT);
			if (raider != null) {
				raider.addTag(RAIDER_TAG);
				raider.setPersistenceRequired();
				raider.setTarget(people.get(r.nextInt(people.size())));
				camp.raiders.add(raider.getUUID());
			}
		}
		camp.raidEnds = level.getGameTime() + 3600;
		all.setDirty();
		Component name = Component.translatable("camp.intersolarsystem.name." + camp.name);
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(board(camp)) < 96 * 96) {
				p.sendSystemMessage(Component.translatable("camp.intersolarsystem.raid.start." + kindKey(kind), name)
						.withStyle(ChatFormatting.RED));
			}
		}
		level.playSound(null, camp.board, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.8F);
		level.playSound(null, camp.board, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.8F);
	}

	private static net.minecraft.world.phys.Vec3 board(Camp camp) {
		return net.minecraft.world.phys.Vec3.atCenterOf(camp.board);
	}

	private static String kindKey(EntityType<?> kind) {
		return kind == Creatures.ROT_HOUND ? "hounds" : kind == Creatures.SCRAP_CRAWLER ? "crawlers" : "drones";
	}

	/** Deaths that matter to a camp: one of its people, a raider, a job's quarry. */
	private static void died(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
		if (!(entity.level() instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) {
			return;
		}
		Camps all = get(level.getServer());
		if (all.camps.isEmpty()) {
			return;
		}
		ServerPlayer killer = source.getEntity() instanceof ServerPlayer p ? p : null;
		if (entity instanceof Survivor s && s.hasHome()) {
			Camp camp = all.camps.get(s.getHomePosition().asLong());
			if (camp != null && killer != null) {
				reputation(level, camp, killer, -45);
				killer.sendSystemMessage(Component.translatable("camp.intersolarsystem.murder",
						Component.translatable("camp.intersolarsystem.name." + camp.name)).withStyle(ChatFormatting.RED));
			}
			return;
		}
		if (killer == null) {
			return;
		}
		if (entity.entityTags().contains(RAIDER_TAG)) {
			for (Camp camp : all.camps.values()) {
				if (camp.raiders.remove(entity.getUUID())) {
					camp.help.merge(killer.getUUID(), 1, Integer::sum);
					reputation(level, camp, killer, 2);
					break;
				}
			}
		}
		String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
		for (Camp camp : all.camps.values()) {
			if (camp.board.distSqr(entity.blockPosition()) > 128 * 128) {
				continue;
			}
			for (int i = 0; i < camp.quests.size(); i++) {
				Camp.Quest q = camp.quests.get(i);
				if (q.kind() == Camp.Quest.CULL && q.target().equals(type) && !q.done()) {
					camp.quests.set(i, q.with(q.have() + 1));
					all.setDirty();
					if (q.have() + 1 >= q.need()) {
						killer.sendOverlayMessage(Component.translatable("camp.intersolarsystem.quest.culled",
								Component.translatable("camp.intersolarsystem.name." + camp.name))
								.withStyle(ChatFormatting.GREEN));
					}
					break;
				}
			}
		}
	}

	/** Twice a second: the missing scouts' last camps appear when someone comes near. */
	private static void tick(MinecraftServer server) {
		ServerLevel earth = server.overworld();
		if (earth.getGameTime() % 40 != 29) {
			return;
		}
		Camps all = get(server);
		for (Camp camp : all.camps.values()) {
			for (int i = 0; i < camp.quests.size(); i++) {
				Camp.Quest q = camp.quests.get(i);
				if (q.kind() != Camp.Quest.SCOUT || q.isPlaced()) {
					continue;
				}
				for (ServerPlayer p : earth.players()) {
					double dx = p.getX() - q.site().getX();
					double dz = p.getZ() - q.site().getZ();
					if (dx * dx + dz * dz < 72 * 72) {
						scoutSite(earth, q.site());
						camp.quests.set(i, q.markPlaced());
						all.setDirty();
						break;
					}
				}
			}
		}
	}

	/** Where the scout's trail ends: a smouldering campfire, the bedroll, the pack (with the tags), and the hounds. */
	static BlockPos scoutSite(ServerLevel level, BlockPos site) {
		level.getChunk(site.getX() >> 4, site.getZ() >> 4);
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.getX(), site.getZ());
		BlockPos ground = new BlockPos(site.getX(), y, site.getZ());
		level.setBlock(ground, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true),
				Block.UPDATE_ALL);
		level.setBlock(ground.below(), Blocks.HAY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		BlockPos bed = ground.offset(2, 0, 1);
		level.setBlock(bed, Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(bed.east(), Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState(), Block.UPDATE_ALL);
		BlockPos pack = ground.offset(-2, 0, 1);
		level.setBlock(pack, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, net.minecraft.core.Direction.UP),
				Block.UPDATE_ALL);
		if (level.getBlockEntity(pack) instanceof BarrelBlockEntity barrel) {
			barrel.setItem(4, new ItemStack(CampItems.SCOUT_TAGS));
			barrel.setItem(10, new ItemStack(item("intersolarsystem:medkit")));
			barrel.setItem(13, new ItemStack(item("minecraft:arrow"), 6));
			barrel.setItem(16, new ItemStack(item("intersolarsystem:respirator")));
		}
		// What got the scout.
		RandomSource r = level.getRandom();
		for (int i = 0; i < 3; i++) {
			int x = site.getX() + r.nextInt(17) - 8;
			int z = site.getZ() + r.nextInt(17) - 8;
			level.getChunk(x >> 4, z >> 4);
			BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			Mob hound = Creatures.ROT_HOUND.spawn(level, at, EntitySpawnReason.EVENT);
			if (hound != null) {
				hound.setPersistenceRequired();
			}
		}
		return pack;
	}

	/** Test hook: forget every camp. */
	public void clearForTest() {
		camps.clear();
		setDirty();
	}

	static Iterator<Camp> iterator(MinecraftServer server) {
		return new ArrayList<>(get(server).camps.values()).iterator();
	}
}
