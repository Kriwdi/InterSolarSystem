package hu.kriwdi.intersolarsystem.habitat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.salvage.Machines;

/**
 * The blocks of a habitat: the hull (panels, windows, light panels, a power port that carries a cable through the
 * wall), the airlock hatch, the oxygen generator and the hydroponic tray (the radioisotope generator is {@code UrbanBlocks.RTG}). What is airtight
 * and what is not is decided by {@link Habitats}: any full block seals.
 */
public final class HabitatBlocks {
	public static final Block PANEL = ModBlocks.registerExternal("habitat_panel", Block::new,
			BlockBehaviour.Properties.of().strength(3.0F, 9.0F).sound(SoundType.METAL));
	public static final Block WINDOW = ModBlocks.registerExternal("habitat_window", TransparentBlock::new,
			BlockBehaviour.Properties.of().strength(2.5F, 9.0F).sound(SoundType.GLASS).noOcclusion()
					.isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
					.isSuffocating((s, l, p) -> false));
	public static final Block LIGHT = ModBlocks.registerExternal("habitat_light", Block::new,
			BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.GLASS).lightLevel(s -> 15));
	/** A full block the grid passes through: the way a cable gets in without a gap round it. */
	public static final Block POWER_PORT = ModBlocks.registerExternal("power_port", Block::new,
			BlockBehaviour.Properties.of().strength(3.0F, 9.0F).sound(SoundType.METAL));
	public static final Block HATCH = ModBlocks.registerExternal("airlock_hatch", Hatch::new,
			BlockBehaviour.Properties.of().strength(4.0F, 12.0F).sound(SoundType.METAL).noOcclusion());
	public static final Block OXYGEN_GENERATOR = ModBlocks.registerExternal("oxygen_generator", OxygenGenerator::new,
			BlockBehaviour.Properties.of().strength(3.0F, 8.0F).sound(SoundType.METAL).noOcclusion()
					.lightLevel(s -> 5));
	public static final Block HYDROPONIC_TRAY = ModBlocks.registerExternal("hydroponic_tray", Tray::new,
			BlockBehaviour.Properties.of().strength(1.5F, 4.0F).sound(SoundType.METAL).randomTicks().noOcclusion());
	public static final Item HABITAT_KIT = item("habitat_kit", p -> new HabitatKit(p, HabitatKit.Kind.HABITAT));
	public static final Item GREENHOUSE_KIT = item("greenhouse_kit", p -> new HabitatKit(p, HabitatKit.Kind.GREENHOUSE));
	public static final Item AIRLOCK_KIT = item("airlock_kit", p -> new HabitatKit(p, HabitatKit.Kind.AIRLOCK));

	private HabitatBlocks() {
	}

	private static Item item(String name, java.util.function.Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().stacksTo(1).setId(key)));
	}

	static void initialize() {
	}

	/**
	 * An airlock hatch: a heavy door one block high (stack two for a doorway; they open together). Closed it seals;
	 * open it is a doorway. It swings shut by itself after three seconds.
	 */
	public static final class Hatch extends HorizontalDirectionalBlock {
		public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
		private static final VoxelShape NS_OPEN = Shapes.or(Block.box(0, 0, 7, 2, 16, 9), Block.box(14, 0, 7, 16, 16, 9));
		private static final VoxelShape EW_OPEN = Shapes.or(Block.box(7, 0, 0, 9, 16, 2), Block.box(7, 0, 14, 9, 16, 16));

		public Hatch(BlockBehaviour.Properties properties) {
			super(properties);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(FACING, OPEN);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			if (!state.getValue(OPEN)) {
				return Shapes.block();
			}
			return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS_OPEN : EW_OPEN;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
				BlockHitResult hit) {
			if (level instanceof ServerLevel server) {
				set(server, pos, !state.getValue(OPEN));
			}
			return InteractionResult.SUCCESS;
		}

		/** Opens or shuts this hatch and the ones stacked on it. */
		public static void set(ServerLevel level, BlockPos pos, boolean open) {
			BlockPos bottom = pos;
			while (level.getBlockState(bottom.below()).is(HATCH)) {
				bottom = bottom.below();
			}
			for (BlockPos p = bottom; level.getBlockState(p).is(HATCH); p = p.above()) {
				level.setBlock(p, level.getBlockState(p).setValue(OPEN, open), Block.UPDATE_ALL);
				if (open) {
					level.scheduleTick(p, HATCH, 60);
				}
			}
			level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS,
					0.9F, open ? 0.7F : 0.6F);
			if (open) {
				level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5F, 1.6F);
			}
		}

		@Override
		protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
			if (!state.getValue(OPEN)) {
				return;
			}
			// Nobody in the doorway: swing shut.
			if (!level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
					new net.minecraft.world.phys.AABB(pos).inflate(0.1)).isEmpty()) {
				level.scheduleTick(pos, HATCH, 20);
				return;
			}
			if (!level.getBlockState(pos.below()).is(HATCH)) {
				set(level, pos, false);
			}
		}
	}

	/** The oxygen generator: splits water into oxygen for its room (see {@link Habitats}). */
	public static final class OxygenGenerator extends HorizontalDirectionalBlock {
		private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 15, 15);

		public OxygenGenerator(BlockBehaviour.Properties properties) {
			super(properties);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return SHAPE;
		}

		@Override
		protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
			if (level instanceof ServerLevel server) {
				Machines.enlist(server, pos);
			}
		}

		@Override
		protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
				Player player, InteractionHand hand, BlockHitResult hit) {
			if (Habitats.waterIn(stack) <= 0) {
				return InteractionResult.TRY_WITH_EMPTY_HAND;
			}
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
				Habitats.feed(server, pos, sp, stack);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
				BlockHitResult hit) {
			if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
				Habitats.panel(server, pos, sp);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/**
	 * A hydroponic tray: crops take root in it. Powered and under pressure they grow fast; left in a vacuum they die.
	 */
	public static final class Tray extends Block {
		private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

		public Tray(BlockBehaviour.Properties properties) {
			super(properties);
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return SHAPE;
		}

		@Override
		protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
			if (level instanceof ServerLevel server) {
				Machines.enlist(server, pos);
			}
		}

		@Override
		protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
			Machines.enlist(level, pos);
			BlockPos up = pos.above();
			BlockState crop = level.getBlockState(up);
			if (!(crop.getBlock() instanceof CropBlock c)) {
				return;
			}
			if (Habitats.airless(level) && !Habitats.pressurized(level, up)) {
				// Frozen and boiled dry at once.
				level.destroyBlock(up, false);
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, up.getX() + 0.5,
						up.getY() + 0.3, up.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0.01);
				return;
			}
			if (Machines.powered(level, pos) && !c.isMaxAge(crop) && level.getRawBrightness(up, 0) >= 9) {
				level.setBlock(up, c.getStateForAge(Math.min(c.getMaxAge(), c.getAge(crop) + 1)), Block.UPDATE_CLIENTS);
			}
		}
	}
}
