package hu.kriwdi.intersolarsystem.vael;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.ModBlocks;
import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * What the Vael make and share only with those they trust, and the things their quests turn on.
 * <ul>
 * <li>gravity soles (Guest): fitted to the boots you wear; a second jump in the air, and a slow, soft fall unless you
 * crouch;
 * <li>the Vael weave (Guest): a suit module that is the thermal and the radiation module in one;
 * <li>the gravity lifter (Friend): lifts a block out of the ground and carries it before you, sets it down or throws
 * it;
 * <li>the singularity cell (Friend): a generator for the power grid, six kilowatts, day and night, anywhere;
 * <li>the Vael primer: the words you know;
 * <li>data cores and the flight recorder, drawn from the memory sockets of the wrecks out past the rim;
 * <li>the lift to a Kin's penthouse.
 * </ul>
 */
public final class VaelTech {
	public static final String SOLES = "intersolarsystem_gravity_soles";

	public static final Block CORE_SOCKET = ModBlocks.registerExternal("memory_socket", MemorySocket::new,
			BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.AMETHYST).lightLevel(s -> 9)
					.noLootTable());
	public static final Block LIFT = ModBlocks.registerExternal("vael_lift", Lift::new,
			BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.AMETHYST).lightLevel(s -> 12)
					.noLootTable());
	public static final Block SINGULARITY_CELL = ModBlocks.registerExternal("singularity_cell", Block::new,
			BlockBehaviour.Properties.of().strength(4.0F, 12.0F).sound(SoundType.AMETHYST).lightLevel(s -> 11));

	public static final Item DATA_CORE = item("data_core", Item::new, new Item.Properties().stacksTo(16)
			.rarity(Rarity.UNCOMMON));
	public static final Item FLIGHT_RECORDER = item("flight_recorder", Item::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.EPIC));
	public static final Item PRIMER = item("vael_primer", Primer::new, new Item.Properties().stacksTo(1));
	public static final Item GRAVITY_SOLES = item("gravity_soles", Soles::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.RARE));
	public static final Item GRAVITY_LIFTER = item("gravity_lifter", Lifter::new, new Item.Properties()
			.durability(256).rarity(Rarity.EPIC));
	public static final Item VAEL_WEAVE = item("vael_weave", Item::new, new Item.Properties().stacksTo(1)
			.rarity(Rarity.RARE));

	/** The air jump: the client asks, the server checks the soles and that the player is off the ground. */
	public record AirJump() implements CustomPacketPayload {
		public static final Type<AirJump> TYPE = new Type<>(ModIds.id("air_jump"));
		public static final StreamCodec<ByteBuf, AirJump> CODEC = StreamCodec.unit(new AirJump());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Players who have used their air jump since they last stood on something. */
	private static final java.util.Set<UUID> JUMPED = new java.util.HashSet<>();
	/** What each player's lifter holds. */
	private static final Map<UUID, FallingBlockEntity> HELD = new HashMap<>();

	private VaelTech() {
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(AirJump.TYPE, AirJump.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AirJump.TYPE, (payload, context) -> context.server()
				.execute(() -> airJump(context.player())));
		ServerTickEvents.END_SERVER_TICK.register(VaelTech::tick);
	}

	// ---- gravity soles

	public static boolean hasSoles(Player player) {
		CustomData data = player.getItemBySlot(EquipmentSlot.FEET).get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().getBooleanOr(SOLES, false);
	}

	static void airJump(ServerPlayer player) {
		if (!hasSoles(player) || player.onGround() || player.isInWater() || player.getAbilities().flying
				|| player.isPassenger() || JUMPED.contains(player.getUUID())) {
			return;
		}
		JUMPED.add(player.getUUID());
		Vec3 v = player.getDeltaMovement();
		Vec3 look = player.getLookAngle();
		player.setDeltaMovement(v.x + look.x * 0.25, 0.62, v.z + look.z * 0.25);
		player.resetFallDistance();
		player.needsSync = true;
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
		ServerLevel level = player.level();
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(), player.getZ(), 16, 0.25, 0.05,
				0.25, 0.02);
		level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_STEP, SoundSource.PLAYERS, 0.8F,
				1.6F);
		hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/boots");
	}

	private static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.onGround() || player.isInWater() || player.isPassenger()) {
				JUMPED.remove(player.getUUID());
			}
			// The soft fall: past a few blocks of fall the soles catch you, unless you crouch to drop.
			if (server.getTickCount() % 5 == 0 && hasSoles(player) && !player.isShiftKeyDown()
					&& player.getDeltaMovement().y < -0.45 && player.fallDistance > 3.0) {
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 15, 0, true, false, true));
			}
		}
		HELD.entrySet().removeIf(e -> !carry(server, e.getKey(), e.getValue()));
	}

	/** Fits the soles to the boots the player wears. */
	public static class Soles extends Item {
		public Soles(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
			if (boots.isEmpty()) {
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("vael.intersolarsystem.soles.no_boots"));
				}
				return InteractionResult.FAIL;
			}
			if (hasSoles(player)) {
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("vael.intersolarsystem.soles.already"));
				}
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide()) {
				CustomData data = boots.get(DataComponents.CUSTOM_DATA);
				CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
				tag.putBoolean(SOLES, true);
				CustomData.set(DataComponents.CUSTOM_DATA, boots, tag);
				player.getItemInHand(hand).consume(1, player);
				level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS,
						1.0F, 1.3F);
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("vael.intersolarsystem.soles.fitted",
							boots.getHoverName()).withStyle(ChatFormatting.LIGHT_PURPLE));
				}
			}
			return InteractionResult.SUCCESS;
		}
	}

	// ---- gravity lifter

	/** Blocks the lifter will not take: with a block entity, unbreakable, or as hard as obsidian. */
	static boolean liftable(Level level, BlockPos pos, BlockState state) {
		float hardness = state.getDestroySpeed(level, pos);
		return !state.isAir() && !state.hasBlockEntity() && hardness >= 0.0F && hardness < 40.0F
				&& state.getFluidState().isEmpty() && state.getBlock() != CORE_SOCKET && state.getBlock() != LIFT;
	}

	public static class Lifter extends Item {
		public Lifter(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult useOn(UseOnContext context) {
			if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer p)) {
				return InteractionResult.SUCCESS;
			}
			if (HELD.containsKey(p.getUUID())) {
				release(p, p.isShiftKeyDown());
				return InteractionResult.SUCCESS_SERVER;
			}
			BlockPos pos = context.getClickedPos();
			BlockState state = level.getBlockState(pos);
			if (!liftable(level, pos, state) || !level.mayInteract(p, pos)) {
				p.sendOverlayMessage(Component.translatable("vael.intersolarsystem.lifter.too_heavy"));
				return InteractionResult.FAIL;
			}
			if (VaelRelations.tamper(p, level, pos, state)) {
				return InteractionResult.FAIL;
			}
			FallingBlockEntity f = FallingBlockEntity.fall(level, pos, state);
			f.setNoGravity(true);
			f.dropItem = true;
			HELD.put(p.getUUID(), f);
			level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.8F);
			context.getItemInHand().hurtAndBreak(1, p, context.getHand().asEquipmentSlot());
			return InteractionResult.SUCCESS_SERVER;
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer p && HELD.containsKey(p.getUUID())) {
				release(p, p.isShiftKeyDown());
				return InteractionResult.SUCCESS_SERVER;
			}
			return InteractionResult.PASS;
		}
	}

	/** Lets go of what the lifter holds: it falls where it is, or, thrown, flies where the player looks. */
	static void release(ServerPlayer player, boolean thrown) {
		FallingBlockEntity f = HELD.remove(player.getUUID());
		if (f == null || f.isRemoved()) {
			return;
		}
		f.setNoGravity(false);
		f.setDeltaMovement(thrown ? player.getLookAngle().scale(1.3) : Vec3.ZERO);
		f.needsSync = true;
		player.level().playSound(null, f.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.5F,
				thrown ? 1.4F : 1.9F);
	}

	/** One tick of carrying: false once the hold has ended. */
	private static boolean carry(MinecraftServer server, UUID id, FallingBlockEntity f) {
		ServerPlayer p = server.getPlayerList().getPlayer(id);
		if (p == null || f.isRemoved() || f.level() != p.level() || !p.isHolding(GRAVITY_LIFTER)) {
			if (!f.isRemoved()) {
				f.setNoGravity(false);
			}
			return false;
		}
		f.time = 1;
		Vec3 target = p.getEyePosition().add(p.getLookAngle().scale(3.2)).subtract(0, 0.5, 0);
		Vec3 pull = target.subtract(f.position());
		f.setDeltaMovement(pull.scale(0.35));
		f.needsSync = true;
		if (server.getTickCount() % 4 == 0 && f.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, f.getX(), f.getY() + 0.5, f.getZ(), 3, 0.35, 0.35, 0.35,
					0.01);
		}
		return true;
	}

	/** Whether a player is carrying a block (tests). */
	public static boolean carrying(ServerPlayer player) {
		return HELD.containsKey(player.getUUID());
	}

	// ---- the primer

	public static class Primer extends Item {
		public Primer(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp) {
				VaelPanels.primer(sp);
			}
			return InteractionResult.SUCCESS;
		}
	}

	// ---- memory sockets and the lift

	/** The memory socket of a wreck: draws one data core (the lost ship's: its flight recorder) for each player. */
	public static class MemorySocket extends Block {
		public MemorySocket(Properties properties) {
			super(properties);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
				BlockHitResult hit) {
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				VaelWrecks.draw(sl, pos, sp);
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** The penthouse lift: from the tower lobby up to its owner's penthouse and back. */
	public static class Lift extends Block {
		public Lift(Properties properties) {
			super(properties);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
				BlockHitResult hit) {
			if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
				VaelPenthouse.ride(sl, pos, sp);
			}
			return InteractionResult.SUCCESS;
		}
	}

	public static void initialize() {
	}
}
