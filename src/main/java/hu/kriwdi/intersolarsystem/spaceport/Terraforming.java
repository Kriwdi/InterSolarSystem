package hu.kriwdi.intersolarsystem.spaceport;

import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * Making Mars a home: a project of four stages, run from the mothership while it is parked in Mars orbit.
 *
 * <p>Each stage takes a heap of materials (delivered a little at a time, as they are found), then days of the outside
 * clock to take hold ({@link Stage#days}): warming (greenhouse factories on the poles), an atmosphere (oxygen out of
 * the regolith), water (comet ice dropped on the basins), and life (moss, grass and the seed bank). The effect of a
 * stage grows over its days, so Mars warms, its radiation thins and at last its air can be breathed
 * ({@link #level}, used by Climate, Exposure and SpaceEnvironment). From the water stage on, the soil darkens round
 * anyone walking on Mars; with life, grass and moss spread.
 */
public final class Terraforming extends SavedData {
	public record Need(String item, int count) {
	}

	public enum Stage {
		WARMING("warming", 8, List.of(new Need("intersolarsystem:thermal_module", 8),
				new Need("intersolarsystem:refined_fuel", 96), new Need("intersolarsystem:titanium_plate", 24))),
		ATMOSPHERE("atmosphere", 12, List.of(new Need("intersolarsystem:oxygen_canister", 64),
				new Need("intersolarsystem:battery_cell", 24), new Need("intersolarsystem:salvaged_circuit", 32))),
		WATER("water", 16, List.of(new Need("intersolarsystem:clean_water_canister", 64),
				new Need("minecraft:packed_ice", 128), new Need("intersolarsystem:truss", 32))),
		LIFE("life", 20, List.of(new Need("intersolarsystem:biosample", 24), new Need("minecraft:moss_block", 64),
				new Need("minecraft:wheat_seeds", 64), new Need("minecraft:bone_meal", 64)));

		public final String id;
		/** Days of the outside clock the stage takes to take hold once everything is delivered. */
		public final int days;
		public final List<Need> needs;

		Stage(String id, int days, List<Need> needs) {
			this.id = id;
			this.days = days;
			this.needs = needs;
		}

		public Component title() {
			return Component.translatable("terraform.intersolarsystem.stage." + id);
		}
	}

	public static final long DAY = 24_000L;
	/** {@link #started} while the materials are still coming in. */
	static final long NONE = Long.MIN_VALUE;
	public static final Codec<Terraforming> CODEC = CompoundTag.CODEC.xmap(Terraforming::load, Terraforming::save);
	public static final SavedDataType<Terraforming> TYPE = new SavedDataType<>(ModIds.id("terraforming"),
			Terraforming::new, CODEC, null);

	/** The stage being worked on (4: all done). */
	private int stage;
	/** What has been delivered for the current stage, per need. */
	private int[] delivered = new int[4];
	/** When the current stage's materials were all in (outside ticks); -1 while still delivering. */
	private long started = NONE;

	public static Terraforming get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/** The outside clock: game time plus what the horizon voyages added. */
	static long now(MinecraftServer server) {
		return server.overworld().getGameTime() + hu.kriwdi.intersolarsystem.vael.HorizonExpedition.offset(server);
	}

	/**
	 * How far Mars has come, 0 (dead) to 4 (alive): whole stages done plus the part of the current one that has taken
	 * hold.
	 */
	public static float level(MinecraftServer server) {
		if (server == null) {
			return 0.0F;
		}
		Terraforming t = get(server);
		float done = t.stage;
		if (t.stage < Stage.values().length && t.started != NONE) {
			Stage s = Stage.values()[t.stage];
			done += Mth.clamp((now(server) - t.started) / (float) (s.days * DAY), 0.0F, 1.0F);
		}
		return done;
	}

	public static boolean breathable(MinecraftServer server) {
		return level(server) >= 4.0F;
	}

	/** Mars' temperature (Climate), warmer with every stage. */
	public static float temperature(MinecraftServer server, boolean open, float light) {
		float l = level(server);
		float night = -80.0F + 18.0F * l;
		float day = -5.0F + 7.0F * l;
		return open ? night + (day - night) * light : -30.0F + 12.0F * l;
	}

	/** How much of the radiation still reaches the ground (Exposure). */
	public static float shielding(MinecraftServer server) {
		return 1.0F - 0.2F * level(server);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 == 0) {
				get(server).tick(server);
			}
		});
	}

	private void tick(MinecraftServer server) {
		if (stage < Stage.values().length && started != NONE) {
			Stage s = Stage.values()[stage];
			if (now(server) - started >= s.days * DAY) {
				stage++;
				started = NONE;
				delivered = new int[4];
				setDirty();
				server.getPlayerList().broadcastSystemMessage(Component.translatable(
						"terraform.intersolarsystem.took_hold." + s.id).withStyle(ChatFormatting.GREEN), false);
				ServerLevel mars = server.getLevel(ShipDimensions.MARS);
				for (ServerPlayer p : server.getPlayerList().getPlayers()) {
					ModAdvancements.award(p, "shiplife/terraform_" + s.id);
				}
				hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, "terraform",
						"@terraform.intersolarsystem.stage." + s.id);
				if (mars == null) {
					return;
				}
			}
		}
		float l = level(server);
		if (l < 2.5F) {
			return;
		}
		ServerLevel mars = server.getLevel(ShipDimensions.MARS);
		if (mars == null) {
			return;
		}
		for (ServerPlayer p : mars.players()) {
			green(mars, p.blockPosition(), l, mars.getRandom(), 6);
		}
	}

	/** The soil changing round a walker: darker, wet ground once there is water, then moss and grass. */
	static int green(ServerLevel mars, BlockPos near, float level, RandomSource r, int tries) {
		int changed = 0;
		for (int i = 0; i < tries; i++) {
			int x = near.getX() + r.nextInt(81) - 40;
			int z = near.getZ() + r.nextInt(81) - 40;
			if (!mars.isLoaded(new BlockPos(x, 0, z))) {
				continue;
			}
			BlockPos top = mars.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, z)).below();
			BlockState st = mars.getBlockState(top);
			boolean soil = st.is(ModBlocks.MARS_REGOLITH) || st.is(ModBlocks.MARS_DUST);
			boolean wet = st.is(Blocks.COARSE_DIRT) || st.is(Blocks.MUD);
			if (!soil && !(wet && level >= 3.5F) && !(st.is(Blocks.GRASS_BLOCK) && level >= 4.0F)) {
				continue;
			}
			if (soil) {
				mars.setBlock(top, (r.nextInt(4) == 0 ? Blocks.MUD : Blocks.COARSE_DIRT).defaultBlockState(),
						Block.UPDATE_ALL);
			} else if (wet) {
				mars.setBlock(top, (r.nextInt(3) == 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState(),
						Block.UPDATE_ALL);
			} else if (mars.getBlockState(top.above()).isAir()) {
				mars.setBlock(top.above(), (r.nextInt(5) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(),
						Block.UPDATE_ALL);
			}
			changed++;
		}
		return changed;
	}

	// ---------------------------------------------------------------- the panel (from the mothership at Mars)
	public static boolean here(MinecraftServer server) {
		return "mars_orbit".equals(Mothership.get(server).station());
	}

	public static void panel(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		Terraforming t = get(server);
		float l = level(server);
		ConsolePanel p = ConsolePanel.of(Component.translatable("terraform.intersolarsystem.title"))
				.sub(Component.translatable("terraform.intersolarsystem.sub", String.format(java.util.Locale.ROOT,
						"%.0f", l * 25.0F)));
		p.bar(Component.translatable("terraform.intersolarsystem.progress"), Math.round(l * 100), 400);
		for (Stage s : Stage.values()) {
			p.check(s.ordinal() < t.stage, s.title());
		}
		p.line(Tone.INFO, Component.translatable("terraform.intersolarsystem.now",
				String.format(java.util.Locale.ROOT, "%.0f", temperature(server, true, 0.0F)),
				String.format(java.util.Locale.ROOT, "%.0f", temperature(server, true, 1.0F)),
				String.format(java.util.Locale.ROOT, "%.0f", shielding(server) * 100.0F),
				Component.translatable(breathable(server) ? "terraform.intersolarsystem.air_yes"
						: "terraform.intersolarsystem.air_no")));
		if (t.stage >= Stage.values().length) {
			p.line(Tone.GOOD, Component.translatable("terraform.intersolarsystem.done"));
			p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		Stage s = Stage.values()[t.stage];
		p.header(s.title());
		p.text(Component.translatable("terraform.intersolarsystem.about." + s.id));
		if (t.started != NONE) {
			long left = Math.max(0, s.days * DAY - (now(server) - t.started));
			p.line(Tone.INFO, Component.translatable("terraform.intersolarsystem.settling",
					(left + DAY - 1) / DAY));
		} else {
			for (int i = 0; i < s.needs.size(); i++) {
				Need n = s.needs.get(i);
				p.bar(Spaceports.name(n.item()), t.delivered[i], n.count(), n.item());
			}
			p.line(Tone.HINT, Component.translatable("terraform.intersolarsystem.deliver_hint", s.days));
			p.primary(Component.translatable("terraform.intersolarsystem.deliver"), () -> {
				deliver(player);
				panel(player);
			});
		}
		p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	/** Hands over what the player carries of the current stage's needs; starts the stage when all is in. */
	public static int deliver(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		Terraforming t = get(server);
		if (t.stage >= Stage.values().length || t.started != NONE) {
			return 0;
		}
		Stage s = Stage.values()[t.stage];
		int moved = 0;
		boolean all = true;
		for (int i = 0; i < s.needs.size(); i++) {
			Need n = s.needs.get(i);
			int want = n.count() - t.delivered[i];
			int got = player.getAbilities().instabuild ? want : take(player, n.item(), want);
			t.delivered[i] += got;
			moved += got;
			all &= t.delivered[i] >= n.count();
		}
		if (all) {
			t.started = now(server);
			server.getPlayerList().broadcastSystemMessage(Component.translatable("terraform.intersolarsystem.begun."
					+ s.id).withStyle(ChatFormatting.GOLD), false);
			ModAdvancements.award(player, "shiplife/terraform_begun");
		}
		t.setDirty();
		return moved;
	}

	static int take(ServerPlayer player, String id, int max) {
		Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
		Inventory inv = player.getInventory();
		int left = max;
		for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
			ItemStack st = inv.getItem(i);
			if (st.is(item)) {
				int n = Math.min(left, st.getCount());
				st.shrink(n);
				left -= n;
			}
		}
		return max - left;
	}

	// ---------------------------------------------------------------- testing
	/** Delivers everything for the current stage and lets its days pass (smoke test). */
	public static void testAdvance(MinecraftServer server) {
		Terraforming t = get(server);
		if (t.stage >= Stage.values().length) {
			return;
		}
		Stage s = Stage.values()[t.stage];
		for (int i = 0; i < s.needs.size(); i++) {
			t.delivered[i] = s.needs.get(i).count();
		}
		t.started = now(server) - s.days * DAY;
		t.tick(server);
	}

	public static int testGreen(ServerLevel mars, BlockPos near) {
		return green(mars, near, 4.0F, mars.getRandom(), 400);
	}

	public static int stage(MinecraftServer server) {
		return get(server).stage;
	}

	// ---------------------------------------------------------------- saving
	private CompoundTag save() {
		CompoundTag c = new CompoundTag();
		c.putInt("stage", stage);
		c.put("delivered", new IntArrayTag(delivered));
		c.putLong("started", started);
		return c;
	}

	private static Terraforming load(CompoundTag c) {
		Terraforming t = new Terraforming();
		t.stage = Mth.clamp(c.getIntOr("stage", 0), 0, Stage.values().length);
		int[] d = c.getIntArray("delivered").orElse(new int[4]);
		t.delivered = d.length == 4 ? d : new int[4];
		t.started = c.getLongOr("started", NONE);
		return t;
	}
}
