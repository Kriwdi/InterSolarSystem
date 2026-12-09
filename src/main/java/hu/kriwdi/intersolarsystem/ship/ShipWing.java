package hu.kriwdi.intersolarsystem.ship;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.ShipFacingBlock;
import hu.kriwdi.intersolarsystem.content.UrbanBlocks;

/**
 * The ship's wing: a room built onto the right side of the living section by an expansion kit, which also makes the
 * ship a different class. A cargo bay (cargo miner: chests and crates; the reinforced bay halves hull wear), a
 * laboratory with a greenhouse (research vessel: a lab bench for the codex, living-soil beds under grow lights; the
 * plants keep the air, so life support does not wear), or an observation deck (scout: a glass wall and roof and
 * seats; with the view, navigation and the stabilizer wear half as much).
 *
 * <p>The wing is cells x 8..16, y 0..6, z 4..15 of the interior (x 8 is the ship's right wall, with a doorway at
 * z 9). One wing per ship.
 */
public final class ShipWing {
	public static final int X0 = 8;
	public static final int X1 = 16;
	public static final int Z0 = 4;
	public static final int Z1 = 15;
	public static final int Y1 = ShipInteriorLayout.SIZE_Y - 1;
	public static final Set<ShipInteriorLayout.Cell> DOORWAY = Set.of(new ShipInteriorLayout.Cell(X0, 1, 9),
			new ShipInteriorLayout.Cell(X0, 2, 9), new ShipInteriorLayout.Cell(X0, 1, 10),
			new ShipInteriorLayout.Cell(X0, 2, 10));

	public enum Kind {
		CARGO(ShipHullClass.CARGO_MINER), LAB(ShipHullClass.RESEARCH_VESSEL), OBSERVATION(ShipHullClass.SCOUT);

		private final ShipHullClass hull;

		Kind(ShipHullClass hull) {
			this.hull = hull;
		}

		public ShipHullClass hull() {
			return hull;
		}

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** The kit that builds this wing (its item id). */
		public String kit() {
			return switch (this) {
				case CARGO -> "cargo_bay_kit";
				case LAB -> "lab_module_kit";
				case OBSERVATION -> "observation_deck_kit";
			};
		}

		public static Kind of(ItemStack stack) {
			if (stack.is(ModItems.CARGO_BAY_KIT)) {
				return CARGO;
			}
			if (stack.is(ModItems.LAB_MODULE_KIT)) {
				return LAB;
			}
			return stack.is(ModItems.OBSERVATION_DECK_KIT) ? OBSERVATION : null;
		}

		public static Kind of(ShipHullClass hull) {
			for (Kind k : values()) {
				if (k.hull == hull) {
					return k;
				}
			}
			return null;
		}
	}

	private ShipWing() {
	}

	/** Using an expansion kit inside the ship builds its wing. */
	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack held = player.getItemInHand(hand);
			Kind kind = Kind.of(held);
			if (kind == null || !level.dimension().equals(ShipDimensions.INTERIOR)) {
				return InteractionResult.PASS;
			}
			if (player instanceof ServerPlayer sp && level instanceof ServerLevel interior) {
				Component result = install(interior, kind);
				if (result == null) {
					held.consume(1, sp);
					sp.sendSystemMessage(Component.translatable("message.intersolarsystem.wing.built",
							Component.translatable("item.intersolarsystem." + kind.kit()),
							Component.translatable(ShipCommands.hullKey(kind.hull()))).withStyle(ChatFormatting.GREEN));
				} else {
					sp.sendOverlayMessage(result);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Builds the wing and sets the ship's class; returns why not, or null when it was built. */
	public static Component install(ServerLevel interior, Kind kind) {
		ShipState state = ShipStateAccess.get(interior.getServer());
		if (of(interior.getServer()) != null) {
			return Component.translatable("message.intersolarsystem.wing.has_one",
					Component.translatable(ShipCommands.hullKey(state.hullClass())));
		}
		if (state.hullClass() == ShipHullClass.MOTHERSHIP) {
			return Component.translatable("message.intersolarsystem.wing.mothership");
		}
		build(interior, kind, true);
		state.setHullClass(kind.hull());
		ShipInteriorBuilder.paintSpace(interior);
		// The wing's pod shows on the hull outside.
		if (state.phase() == ShipFlightPhase.LANDED) {
			ShipShell.ensureBuilt(interior.getServer());
		}
		return null;
	}

	public static boolean inside(int dx, int dy, int dz) {
		return dx >= X0 && dx <= X1 + 1 && dy >= -1 && dy <= Y1 + 1 && dz >= Z0 - 1 && dz <= Z1 + 1;
	}

	private static boolean shell(int x, int y, int z) {
		return x == X1 || y == 0 || y == Y1 || z == Z0 || z == Z1;
	}

	/** The wing's walls, floor and roof: not to be broken from inside. */
	public static Set<ShipInteriorLayout.Cell> protectedCells() {
		Set<ShipInteriorLayout.Cell> set = new HashSet<>();
		for (int x = X0 + 1; x <= X1; x++) {
			for (int y = 0; y <= Y1; y++) {
				for (int z = Z0; z <= Z1; z++) {
					if (shell(x, y, z)) {
						set.add(new ShipInteriorLayout.Cell(x, y, z));
					}
				}
			}
		}
		return set;
	}

	/** The wing this ship has, from its class. */
	public static Kind of(MinecraftServer server) {
		return Kind.of(ShipStateAccess.get(server).hullClass());
	}

	/**
	 * Builds the wing (first time: the inside too) and opens the doorway. Called again after the ship is repaired
	 * or rebuilt, with {@code fresh} false: only the shell and the doorway are put back.
	 */
	public static void build(ServerLevel interior, Kind kind, boolean fresh) {
		for (int x = X0 + 1; x <= X1; x++) {
			for (int y = 0; y <= Y1; y++) {
				for (int z = Z0; z <= Z1; z++) {
					BlockPos pos = at(x, y, z);
					interior.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
					BlockState want = shellState(kind, x, y, z);
					if (want != null) {
						interior.setBlock(pos, want, Block.UPDATE_CLIENTS);
					} else if (fresh) {
						interior.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
		}
		for (ShipInteriorLayout.Cell c : DOORWAY) {
			interior.setBlock(at(c.dx(), c.dy(), c.dz()), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		if (fresh) {
			furnish(interior, kind);
		}
	}

	/** After a repair or a rebuild of the ship: the wing's shell and doorway again, if the ship has one. */
	public static void restore(ServerLevel interior) {
		Kind kind = of(interior.getServer());
		if (kind != null) {
			build(interior, kind, false);
		}
	}

	private static BlockState shellState(Kind kind, int x, int y, int z) {
		if (!shell(x, y, z)) {
			return null;
		}
		boolean glass = kind == Kind.OBSERVATION;
		if (y == 0) {
			return (x >= 10 && x <= 14 && z > Z0 && z < Z1 ? ModBlocks.STATION_HULL : ModBlocks.RUSTED_PANEL)
					.defaultBlockState();
		}
		if (y == Y1) {
			if (glass && x < X1 && z > Z0 + 1 && z < Z1 - 1) {
				return ModBlocks.SHIP_VIEWPORT.defaultBlockState();
			}
			boolean light = (x == 10 || x == 14) && (z == 6 || z == 10 || z == 13);
			return (light ? ModBlocks.STATION_LIGHT : ModBlocks.RUSTED_PANEL).defaultBlockState();
		}
		if (x == X1) {
			boolean window = glass ? y <= 5 && z > Z0 && z < Z1 : y == 3 && (z == 6 || z == 9 || z == 12);
			return (window ? ModBlocks.SHIP_VIEWPORT : ModBlocks.RUSTED_PANEL).defaultBlockState();
		}
		return ModBlocks.RUSTED_PANEL.defaultBlockState();
	}

	private static void put(ServerLevel level, int x, int y, int z, BlockState state) {
		level.setBlock(at(x, y, z), state, Block.UPDATE_ALL);
	}

	private static BlockState facing(Block block, Direction d) {
		return block.defaultBlockState().setValue(ShipFacingBlock.FACING, d);
	}

	private static void furnish(ServerLevel l, Kind kind) {
		switch (kind) {
			case CARGO -> {
				// Double chests along the outer wall, barrels and crates along the end walls, a crafting table.
				for (int z = Z0 + 1; z < Z1 - 1; z += 2) {
					put(l, X1 - 1, 1, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST)
							.setValue(ChestBlock.TYPE, ChestType.RIGHT));
					put(l, X1 - 1, 1, z + 1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST)
							.setValue(ChestBlock.TYPE, ChestType.LEFT));
				}
				for (int x = X0 + 2; x < X1 - 1; x++) {
					put(l, x, 1, Z1 - 1, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
					put(l, x, 2, Z1 - 1, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
					put(l, x, 1, Z0 + 1, UrbanBlocks.SHIPPING_CRATE.defaultBlockState());
				}
				put(l, X0 + 2, 2, Z0 + 1, UrbanBlocks.SHIPPING_CRATE.defaultBlockState());
				put(l, X0 + 1, 1, Z1 - 1, Blocks.CRAFTING_TABLE.defaultBlockState());
			}
			case LAB -> {
				// The lab at the far end: the bench, a brewing stand, a bookshelf; the greenhouse beds along the outer
				// wall, living soil tilled round a water channel, under grow lights.
				put(l, 12, 1, Z1 - 1, facing(UrbanBlocks.LAB_BENCH, Direction.NORTH));
				put(l, 13, 1, Z1 - 1, Blocks.BREWING_STAND.defaultBlockState());
				put(l, 14, 1, Z1 - 1, Blocks.BOOKSHELF.defaultBlockState());
				put(l, 14, 2, Z1 - 1, Blocks.BOOKSHELF.defaultBlockState());
				put(l, 10, 1, Z1 - 1, Blocks.CRAFTING_TABLE.defaultBlockState());
				for (int z = Z0 + 1; z <= Z0 + 7; z++) {
					for (int x = X1 - 3; x <= X1 - 1; x++) {
						boolean water = x == X1 - 2;
						put(l, x, 1, z, water ? Blocks.WATER.defaultBlockState()
								: Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7));
					}
					put(l, X1 - 4, 1, z, Blocks.OAK_SLAB.defaultBlockState());
				}
				// The end of the bed: the channel stops at the composter and a planter.
				put(l, X1 - 3, 1, Z0 + 8, Blocks.OAK_SLAB.defaultBlockState());
				put(l, X1 - 2, 1, Z0 + 8, Blocks.COMPOSTER.defaultBlockState());
				put(l, X1 - 1, 1, Z0 + 8, Blocks.OAK_SLAB.defaultBlockState());
				for (int z = Z0 + 1; z <= Z0 + 7; z += 3) {
					put(l, X1 - 2, Y1 - 1, z, Blocks.GLOWSTONE.defaultBlockState());
				}
			}
			case OBSERVATION -> {
				// Seats facing the glass wall, a table with a spyglass rack (a lectern), plants in pots.
				for (int z = Z0 + 2; z <= Z1 - 2; z += 2) {
					put(l, X1 - 3, 1, z, facing(ModBlocks.ASTRONAUT_SEAT, Direction.EAST));
				}
				put(l, X0 + 2, 1, Z1 - 1, Blocks.LECTERN.defaultBlockState());
				put(l, X0 + 2, 1, Z0 + 1, Blocks.POTTED_FERN.defaultBlockState());
				put(l, X1 - 1, 1, Z0 + 1, Blocks.POTTED_FERN.defaultBlockState());
				put(l, X1 - 1, 1, Z1 - 1, Blocks.POTTED_FERN.defaultBlockState());
			}
		}
	}

	private static BlockPos at(int x, int y, int z) {
		return ShipDimensions.ANCHOR.offset(x, y, z);
	}
}
