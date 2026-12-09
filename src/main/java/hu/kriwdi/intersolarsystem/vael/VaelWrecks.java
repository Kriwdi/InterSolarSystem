package hu.kriwdi.intersolarsystem.vael;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.VaelBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The wrecks out past the Halo's rim, in the dark round Umbra: five Vael shuttles that fell short of the station, and
 * the Tessaral, the long ship lost a generation ago, broken against the field and drifting further out.
 *
 * <p>They are built when a player first comes within reach (their chunks loaded then), each with a trail of debris back
 * to the rim that one can jump along, a gap in the rim's railing where it starts, and a slow plume of light above it
 * seen from far off. Each shuttle's memory socket gives every player one data core; the Tessaral's gives its flight
 * recorder. The Tessaral's reactor is cracked: its radiation reaches some twenty blocks round the stern.
 */
public final class VaelWrecks {
	public static final int SHUTTLES = 5;
	public static final int TESSARAL = 5;
	private static final int BUILD_REACH = 160;
	private static final int PLUME_REACH = 420;
	private static final int REACTOR_REACH = 22;
	private static final float REACTOR_DOSE = 3.0F;
	private static final double RIM = 641.0;

	/** Which sites are built (bit per site). */
	public static final class Built extends SavedData {
		public static final Codec<Built> CODEC = Codec.INT.xmap(b -> {
			Built x = new Built();
			x.bits = b;
			return x;
		}, b -> b.bits);
		public static final SavedDataType<Built> TYPE = new SavedDataType<>(ModIds.id("vael_wrecks"), Built::new,
				CODEC, null);
		int bits;

		static Built get(MinecraftServer server) {
			return server.getDataStorage().computeIfAbsent(TYPE);
		}
	}

	/** A site: where its centre is, the way its hull points, and where its socket and (the Tessaral's) reactor are. */
	public record Site(int index, BlockPos centre, Direction along, double angle, double radius) {
		public boolean tessaral() {
			return index == TESSARAL;
		}

		public int length() {
			return tessaral() ? 33 : 13;
		}

		public int girth() {
			return tessaral() ? 5 : 3;
		}

		/** The memory socket, on the floor amidships (the Tessaral's: on its bridge, near the bow). */
		public BlockPos socket() {
			return tessaral() ? centre.relative(along, 10).below(girth() - 2)
					: centre.below(girth() - 2);
		}

		public BlockPos reactor() {
			return centre.relative(along.getOpposite(), 12);
		}
	}

	private VaelWrecks() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(VaelWrecks::tick);
	}

	/** The six sites of this world (the same every time for the same seed). */
	public static Site site(long seed, int index) {
		RandomSource r = RandomSource.create(seed ^ (0x7E55A1L * (index + 1)));
		// Round the rim, away from the north where the collector and the Reach are.
		double[] bearings = {20, 95, 160, 215, 335, 128};
		double angle = bearings[index] + (r.nextDouble() - 0.5) * 22.0;
		double radius = index == TESSARAL ? 820 + r.nextInt(30) : 688 + r.nextInt(48);
		double a = Math.toRadians(angle);
		int y = UmbraStation.DECK_Y + (index == TESSARAL ? 2 : 1 + r.nextInt(6));
		BlockPos centre = new BlockPos((int) Math.round(Math.cos(a) * radius), y, (int) Math.round(Math.sin(a)
				* radius));
		Direction along = Direction.from2DDataValue(r.nextInt(4));
		return new Site(index, centre, along, angle, radius);
	}

	public static Site site(ServerLevel level, int index) {
		return site(level.getSeed(), index);
	}

	static boolean umbra(Level level) {
		return level.dimension().equals(Worlds.UMBRA.dimension());
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) {
			return;
		}
		ServerLevel umbra = server.getLevel(Worlds.UMBRA.dimension());
		if (umbra == null || umbra.players().isEmpty()) {
			return;
		}
		Built built = Built.get(server);
		for (int i = 0; i <= TESSARAL; i++) {
			Site s = site(umbra, i);
			for (ServerPlayer p : umbra.players()) {
				double d = Math.hypot(p.getX() - s.centre().getX(), p.getZ() - s.centre().getZ());
				if ((built.bits & (1 << i)) == 0 && d < BUILD_REACH) {
					build(umbra, s);
					built.bits |= 1 << i;
					built.setDirty();
				}
				// The plume: a slow column of light over the wreck, only for those who still have something to find
				// there.
				if ((built.bits & (1 << i)) != 0 && d < PLUME_REACH
						&& (VaelStanding.of(p).found & (1 << i)) == 0) {
					BlockPos at = s.socket();
					for (int k = 0; k < 6; k++) {
						umbra.sendParticles(p, ParticleTypes.END_ROD, true, true, at.getX() + 0.5,
								at.getY() + 4 + k * 6, at.getZ() + 0.5, 2, 0.15, 2.5, 0.15, 0.01);
					}
				}
			}
		}
	}

	/** Builds a site whether or not a player is near (tests, and the command). */
	public static void ensure(ServerLevel level, int index) {
		Built built = Built.get(level.getServer());
		if ((built.bits & (1 << index)) == 0) {
			build(level, site(level, index));
			built.bits |= 1 << index;
			built.setDirty();
		}
	}

	// ---- building

	static void build(ServerLevel level, Site s) {
		RandomSource r = RandomSource.create(level.getSeed() ^ (s.index() * 0x51L));
		int reach = s.length() / 2 + 14;
		for (int cx = (s.centre().getX() - reach) >> 4; cx <= (s.centre().getX() + reach) >> 4; cx++) {
			for (int cz = (s.centre().getZ() - reach) >> 4; cz <= (s.centre().getZ() + reach) >> 4; cz++) {
				level.getChunk(cx, cz);
			}
		}
		hull(level, s, r);
		trail(level, s, r);
	}

	private static void set(ServerLevel level, BlockPos p, BlockState state) {
		level.setBlock(p, state, 2);
	}

	/** The hull: an ellipsoid shell broken open, scorched, its nose glazed; a floor inside, the socket, a locker. */
	private static void hull(ServerLevel level, Site s, RandomSource r) {
		int half = s.length() / 2;
		int g = s.girth();
		Direction along = s.along();
		Direction side = along.getClockWise();
		BlockPos c = s.centre();
		for (int a = -half; a <= half; a++) {
			// Taper to the nose and the stern.
			double t = (double) a / half;
			double rad = g * Math.sqrt(Math.max(0.0, 1.0 - t * t * (s.tessaral() ? 0.55 : 0.75)));
			for (int u = -g; u <= g; u++) {
				for (int v = -g; v <= g; v++) {
					double d = Math.hypot(u, v);
					if (d > rad + 0.5) {
						continue;
					}
					BlockPos p = c.relative(along, a).relative(side, u).above(v);
					boolean shell = d > rad - 0.7;
					boolean floor = v == -g + 1 && !shell;
					if (shell) {
						// Torn open: one side of the shuttles ripped away; the Tessaral holed along its flank.
						boolean torn = s.tessaral() ? (u > 0 && a > -6 && a < 4 && v > -1)
								|| r.nextFloat() < 0.08 : (u > 1 && v > 0 && a < 3) || r.nextFloat() < 0.14;
						if (torn) {
							continue;
						}
						BlockState st;
						if (a >= half - 2 && v >= 0) {
							st = VaelBlocks.VAEL_GLASS.defaultBlockState();
						} else if (r.nextFloat() < 0.18) {
							st = r.nextBoolean() ? Blocks.BLACKSTONE.defaultBlockState()
									: Blocks.POLISHED_BASALT.defaultBlockState();
						} else if (s.tessaral() && Math.floorMod(a, 4) == 0) {
							st = VaelBlocks.VAEL_TRIM.defaultBlockState();
						} else {
							st = (u + v + a) % 3 == 0 ? VaelBlocks.VAEL_PANEL.defaultBlockState()
									: VaelBlocks.VAEL_HULL.defaultBlockState();
						}
						set(level, p, st);
					} else if (floor) {
						set(level, p, VaelBlocks.VAEL_FLOOR.defaultBlockState());
					} else if (v < -g + 1) {
						set(level, p, VaelBlocks.VAEL_HULL.defaultBlockState());
					} else {
						set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		// Lights still flickering along the ceiling, some dead.
		for (int a = -half + 2; a < half - 1; a += 3) {
			BlockPos p = c.relative(along, a).above(g - 1);
			set(level, p, r.nextFloat() < 0.6 ? VaelBlocks.VAEL_LIGHT.defaultBlockState()
					: Blocks.REDSTONE_LAMP.defaultBlockState());
		}
		BlockPos socket = s.socket();
		set(level, socket.below(), VaelBlocks.VAEL_FLOOR.defaultBlockState());
		set(level, socket, VaelTech.CORE_SOCKET.defaultBlockState());
		set(level, socket.above(), Blocks.AIR.defaultBlockState());
		// A locker of what was aboard.
		BlockPos locker = c.relative(along, -2).relative(side, -(g - 2)).below(g - 2);
		set(level, locker, Blocks.BARREL.defaultBlockState());
		if (level.getBlockEntity(locker) instanceof Container box) {
			box.setItem(0, new ItemStack(VaelItems.GRAVITON_CHIP, 2 + r.nextInt(5)));
			box.setItem(4, new ItemStack(VaelItems.FLARE_SHARD, 1 + r.nextInt(4)));
			box.setItem(9, new ItemStack(s.tessaral() ? VaelItems.SINGULARITY_LENS : VaelItems.LUMEN_FRUIT, s
					.tessaral() ? 1 : 2 + r.nextInt(3)));
			if (r.nextBoolean() || s.tessaral()) {
				box.setItem(13, new ItemStack(VaelItems.CRYO_PEARL, 1 + r.nextInt(3)));
			}
		}
		if (s.tessaral()) {
			// The stern: the reactor, cracked, glowing; flare crystal grown out of the leak.
			BlockPos core = s.reactor();
			set(level, core, Blocks.MAGMA_BLOCK.defaultBlockState());
			set(level, core.above(), hu.kriwdi.intersolarsystem.content.UrbanBlocks.RTG.defaultBlockState());
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (r.nextBoolean()) {
					set(level, core.relative(d).above(), VaelBlocks.FLARE_CRYSTAL.defaultBlockState());
				}
			}
			// A name on the hull, in glyphs, in light.
			BlockPos plate = c.relative(along, 6).relative(side, -g).above(1);
			for (int k = 0; k < 4; k++) {
				set(level, plate.relative(along, -k), VaelBlocks.VAEL_LIGHT.defaultBlockState());
			}
		}
		// Debris round it.
		for (int n = 0; n < (s.tessaral() ? 14 : 7); n++) {
			BlockPos p = c.offset(r.nextInt(2 * half + 9) - half - 4, r.nextInt(9) - 4, r.nextInt(2 * half + 9) - half
					- 4);
			if (level.getBlockState(p).isAir()) {
				set(level, p, r.nextBoolean() ? VaelBlocks.VAEL_HULL.defaultBlockState()
						: Blocks.BLACKSTONE.defaultBlockState());
				if (r.nextBoolean() && level.getBlockState(p.above()).isAir()) {
					set(level, p.above(), VaelBlocks.VAEL_PANEL.defaultBlockState());
				}
			}
		}
	}

	/**
	 * The trail: debris, two blocks square, from the rim out to the wreck, a jump apart (the Tessaral's a long jump
	 * apart, easier with gravity soles); a gap cut in the rim's railing where it leaves.
	 */
	private static void trail(ServerLevel level, Site s, RandomSource r) {
		double a = Math.toRadians(s.angle());
		Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
		int deck = UmbraStation.DECK_Y;
		// The gap in the railing.
		for (double d = RIM - 5; d <= RIM + 1; d += 0.5) {
			for (int w = -1; w <= 1; w++) {
				int x = (int) Math.round(dir.x * d - dir.z * w);
				int z = (int) Math.round(dir.z * d + dir.x * w);
				level.getChunk(x >> 4, z >> 4);
				for (int y = 1; y <= 3; y++) {
					BlockPos p = new BlockPos(x, deck + y, z);
					if (!level.getBlockState(p).isAir()) {
						set(level, p, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
		double step = s.tessaral() ? 5.0 : 4.0;
		int y = deck;
		// Out until the next stone would touch the hull (or the debris round it).
		for (double d = RIM + 2.0; d < s.radius(); d += step) {
			int x = (int) Math.round(dir.x * d);
			int z = (int) Math.round(dir.z * d);
			level.getChunk(x >> 4, z >> 4);
			int target = s.centre().getY() - s.girth() + 1;
			int ny = y < target && r.nextFloat() < 0.5 ? y + 1 : y > target ? y - 1 : y;
			if (d > RIM + 8.0 && !clear(level, x, ny, z)) {
				break;
			}
			y = ny;
			for (int dx = 0; dx < 2; dx++) {
				for (int dz = 0; dz < 2; dz++) {
					set(level, new BlockPos(x + dx, y, z + dz), r.nextFloat() < 0.3 ? Blocks.BLACKSTONE
							.defaultBlockState() : VaelBlocks.VAEL_HULL.defaultBlockState());
				}
			}
		}
	}

	/** Whether the room round a stone (a block's margin, three high) is empty. */
	private static boolean clear(ServerLevel level, int x, int y, int z) {
		for (int dx = -1; dx < 3; dx++) {
			for (int dz = -1; dz < 3; dz++) {
				for (int dy = 0; dy < 3; dy++) {
					if (!level.getBlockState(new BlockPos(x + dx, y + dy, z + dz)).isAir()) {
						return false;
					}
				}
			}
		}
		return true;
	}

	// ---- the sockets and the reactor

	/** Which site a socket belongs to (the nearest within its length), or -1. */
	static int siteOf(ServerLevel level, BlockPos pos) {
		for (int i = 0; i <= TESSARAL; i++) {
			if (site(level, i).socket().distSqr(pos) < 9) {
				return i;
			}
		}
		return -1;
	}

	/** A player draws from a socket: a data core (once per wreck per player), or the Tessaral's recorder. */
	static void draw(ServerLevel level, BlockPos pos, ServerPlayer player) {
		int i = siteOf(level, pos);
		if (i < 0) {
			// A socket somewhere else (placed by an operator): it gives nothing.
			player.sendOverlayMessage(Component.translatable("vael.intersolarsystem.socket.dark"));
			return;
		}
		VaelStanding.Entry e = VaelStanding.of(player);
		if ((e.found & (1 << i)) != 0) {
			player.sendOverlayMessage(Component.translatable("vael.intersolarsystem.socket.drawn"));
			return;
		}
		e.found |= 1 << i;
		VaelStanding.touch(player);
		ItemStack got = new ItemStack(i == TESSARAL ? VaelTech.FLIGHT_RECORDER : VaelTech.DATA_CORE);
		if (!player.getInventory().add(got)) {
			player.spawnAtLocation(level, got);
		}
		level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.5F);
		level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 0.3, 0.4,
				0.3, 0.6);
		player.sendSystemMessage(Component.translatable(i == TESSARAL ? "vael.intersolarsystem.socket.recorder"
				: "vael.intersolarsystem.socket.core").withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	/** The radiation from the Tessaral's cracked reactor at a spot (0 elsewhere). */
	public static float leak(Level level, BlockPos pos) {
		if (!umbra(level) || !(level instanceof ServerLevel sl)) {
			return 0.0F;
		}
		BlockPos core = site(sl, TESSARAL).reactor();
		double d = Math.sqrt(core.distSqr(pos));
		return d >= REACTOR_REACH ? 0.0F : REACTOR_DOSE * (float) (1.0 - d / REACTOR_REACH);
	}

	/** Bearing and distance from a player to a site, for the archivists' directions. */
	public static Component directions(ServerPlayer player, Site s) {
		double dx = s.centre().getX() - player.getX();
		double dz = s.centre().getZ() - player.getZ();
		int dist = (int) Math.round(Math.hypot(dx, dz));
		// Minecraft's compass: south is +z; the bearing here is clockwise from north.
		int bearing = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dz))), 360);
		String[] points = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
		String point = points[Math.floorMod(Math.round(bearing / 45.0F), 8)];
		return Component.translatable("vael.intersolarsystem.wreck.where", dist, bearing,
				Component.translatable("vael.intersolarsystem.compass." + point), Mth.floor(s.centre().getX()),
				Mth.floor(s.centre().getZ()));
	}
}
