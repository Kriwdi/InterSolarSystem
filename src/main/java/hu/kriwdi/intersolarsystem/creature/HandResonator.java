package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The hand resonator: a shard of resonator crystal in a grip, struck against its own frame. One pulse turns every
 * giant within {@link #RADIUS} blocks away for fifteen seconds and throws back the smaller creatures close by. Half a
 * minute to recover; twenty-four pulses before the crystal cracks.
 */
public class HandResonator extends Item {
	public static final double RADIUS = 20;
	public static final int SCARE = 300;
	public static final int COOLDOWN = 600;

	public HandResonator(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel sl)) {
			return InteractionResult.SUCCESS;
		}
		sp.getCooldowns().addCooldown(stack, COOLDOWN);
		stack.hurtAndBreak(1, sp, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		int heard = pulse(sl, sp.position(), sp);
		sp.sendOverlayMessage(Component.translatable(heard > 0 ? "item.intersolarsystem.hand_resonator.heard"
				: "item.intersolarsystem.hand_resonator.pulse", heard).withStyle(ChatFormatting.AQUA));
		return InteractionResult.SUCCESS;
	}

	/** One pulse from {@code at}: giants flee, eels and gliders within eight blocks are thrown back. */
	public static int pulse(ServerLevel level, Vec3 at, LivingEntity source) {
		level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 2.0F, 0.5F);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.4F, 1.8F);
		for (int i = 0; i < 24; i++) {
			double a = i * Math.PI / 12;
			level.sendParticles(ParticleTypes.SONIC_BOOM, at.x + Math.cos(a) * 3, at.y + 1, at.z + Math.sin(a) * 3,
					1, 0, 0, 0, 0);
		}
		int heard = 0;
		for (Giant g : level.getEntitiesOfClass(Giant.class, new AABB(at, at).inflate(RADIUS))) {
			g.deter(SCARE, at);
			heard++;
		}
		for (LivingEntity small : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(8),
				e -> e instanceof BrineEel || e instanceof CaveGlider)) {
			Vec3 away = small.position().subtract(at).normalize().scale(1.5);
			small.push(away.x, 0.4, away.z);
			small.hurtServer(level, level.damageSources().sonicBoom(source), 3.0F);
		}
		return heard;
	}
}
