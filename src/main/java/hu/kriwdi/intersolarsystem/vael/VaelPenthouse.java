package hu.kriwdi.intersolarsystem.vael;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.VaelBlocks;

/**
 * A Kin's home: a glass penthouse on the roof of one of the Halo's towers (the towers of {@code vael_sites.towers}),
 * round the tower's spire, with a lift from the lobby. Each Kin gets a tower of their own while towers last; after
 * that they share the last.
 */
public final class VaelPenthouse {
	/** The towers' angles and heights, as {@code vael_sites.tower_spots} and {@code towers} lay them out. */
	private static final int TOWER_R = 96;
	private static final int R = 6;

	public record Tower(int index, int x, int z, int height) {
		/** The roof's top face: where one stands on the roof. */
		public int roof() {
			return UmbraStation.DECK_Y + height + 2;
		}

		public BlockPos lobbyLift() {
			return new BlockPos(x - 2, UmbraStation.DECK_Y + 1, z);
		}

		public BlockPos roofLift() {
			return new BlockPos(x - 2, roof(), z);
		}
	}

	private VaelPenthouse() {
	}

	public static List<Tower> towers() {
		List<Tower> out = new ArrayList<>();
		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(i * 30 + 15);
			int x = (int) Math.round(Math.cos(a) * TOWER_R);
			int z = (int) Math.round(Math.sin(a) * TOWER_R);
			if (z < -60 && Math.abs(x) < 40) {
				continue;
			}
			out.add(new Tower(i, x, z, 30 + (i * 7) % 4 * 8));
		}
		return out;
	}

	static Tower tower(int index) {
		return towers().stream().filter(t -> t.index() == index).findFirst().orElse(towers().get(0));
	}

	/** The tower for a new Kin: the first nobody holds yet (the tallest first), or the last when all are taken. */
	static Tower free(ServerLevel level) {
		Map<UUID, VaelStanding.Entry> all = VaelStanding.get(level.getServer()).all();
		List<Tower> ts = new ArrayList<>(towers());
		ts.sort((a, b) -> Integer.compare(b.height(), a.height()));
		for (Tower t : ts) {
			if (all.values().stream().noneMatch(e -> e.penthouseTower == t.index())) {
				return t;
			}
		}
		return ts.get(ts.size() - 1);
	}

	/** Builds a penthouse for this player and gives them the way up. */
	public static Tower grant(ServerLevel level, ServerPlayer player) {
		Tower t = free(level);
		build(level, t);
		VaelStanding.penthouse(player, t.index(), t.roofLift());
		return t;
	}

	private static void set(ServerLevel level, BlockPos p, BlockState s) {
		level.setBlock(p, s, 2);
	}

	/** The penthouse: glass walls on the roof's octagon, a lit trim, a glass ceiling, a garden, a bed, the lift. */
	static void build(ServerLevel level, Tower t) {
		for (int cx = (t.x() - R - 1) >> 4; cx <= (t.x() + R + 1) >> 4; cx++) {
			for (int cz = (t.z() - R - 1) >> 4; cz <= (t.z() + R + 1) >> 4; cz++) {
				level.getChunk(cx, cz);
			}
		}
		int floor = t.roof();
		int r = R - 1;
		for (int x = t.x() - r; x <= t.x() + r; x++) {
			for (int z = t.z() - r; z <= t.z() + r; z++) {
				int dx = Math.abs(x - t.x());
				int dz = Math.abs(z - t.z());
				if (dx + dz > r * 1.45) {
					continue;
				}
				boolean edge = Math.max(dx, dz) == r || dx + dz > r * 1.45 - 1;
				for (int y = 0; y < 5; y++) {
					BlockPos p = new BlockPos(x, floor + y, z);
					if (dx == 0 && dz == 0) {
						continue;
					}
					if (edge) {
						set(level, p, y == 4 ? VaelBlocks.VAEL_TRIM.defaultBlockState()
								: y == 0 ? VaelBlocks.VAEL_PANEL.defaultBlockState()
										: VaelBlocks.VAEL_GLASS.defaultBlockState());
					} else if (y == 4) {
						set(level, p, (x + z) % 4 == 0 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
								: VaelBlocks.VAEL_GLASS.defaultBlockState());
					} else {
						set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
				if (!edge) {
					set(level, new BlockPos(x, floor - 1, z), VaelBlocks.VAEL_FLOOR.defaultBlockState());
				}
			}
		}
		// The spire through the middle stays; round it a garden, and a bed, a chest and a console.
		BlockPos c = new BlockPos(t.x(), floor, t.z());
		for (int[] g : new int[][] {{2, 2}, {2, 3}, {3, 2}, {-2, 2}, {-3, 2}}) {
			set(level, c.offset(g[0], -1, g[1]), VaelBlocks.LUMEN_SOIL.defaultBlockState());
			set(level, c.offset(g[0], 0, g[1]), VaelBlocks.GLOW_FROND.defaultBlockState());
		}
		set(level, c.offset(2, 0, -3), Blocks.BED.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE).defaultBlockState()
				.setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.NORTH)
				.setValue(net.minecraft.world.level.block.BedBlock.PART,
						net.minecraft.world.level.block.state.properties.BedPart.HEAD));
		set(level, c.offset(2, 0, -2), Blocks.BED.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE).defaultBlockState()
				.setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.NORTH)
				.setValue(net.minecraft.world.level.block.BedBlock.PART,
						net.minecraft.world.level.block.state.properties.BedPart.FOOT));
		set(level, c.offset(3, 0, 0), Blocks.CHEST.defaultBlockState());
		set(level, c.offset(-3, 0, -2), VaelBlocks.HABITAT_CONSOLE.defaultBlockState());
		set(level, t.roofLift(), VaelTech.LIFT.defaultBlockState());
		// And the lift in the lobby.
		set(level, t.lobbyLift(), VaelTech.LIFT.defaultBlockState());
	}

	/** Riding a lift: up from a lobby to the rider's own penthouse, down from a penthouse to its lobby. */
	static void ride(ServerLevel level, BlockPos pos, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		Tower here = towers().stream().filter(t -> t.lobbyLift().equals(pos) || t.roofLift().equals(pos))
				.findFirst().orElse(null);
		if (here == null) {
			player.sendOverlayMessage(Component.translatable("vael.intersolarsystem.lift.dead"));
			return;
		}
		boolean up = pos.equals(here.lobbyLift());
		if (up && e.penthouseTower != here.index()) {
			player.sendOverlayMessage(Component.translatable("vael.intersolarsystem.lift.not_yours")
					.withStyle(ChatFormatting.GRAY));
			return;
		}
		BlockPos to = up ? here.roofLift() : here.lobbyLift();
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 30, 0.3,
				0.8, 0.3, 0.05);
		player.teleportTo(to.getX() + 1.5, to.getY(), to.getZ() + 0.5);
		player.resetFallDistance();
		level.playSound(null, to, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, up ? 1.6F : 1.0F);
	}
}
