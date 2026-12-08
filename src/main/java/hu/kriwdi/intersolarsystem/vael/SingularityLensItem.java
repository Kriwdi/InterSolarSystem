package hu.kriwdi.intersolarsystem.vael;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The singularity lens, a Vael tool: folds space ahead of you and you step through it, up to ten blocks in the
 * direction you look, stopping short of walls. A short cooldown; wears out slowly.
 */
public class SingularityLensItem extends Item {
	private static final double RANGE = 10.0;
	private static final int COOLDOWN = 40;

	public SingularityLensItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		Vec3 target = null;
		// Step along the look in half blocks; keep the last spot where the player's body fits.
		for (double d = 1.0; d <= RANGE; d += 0.5) {
			Vec3 at = eye.add(look.scale(d)).subtract(0, player.getEyeHeight(), 0);
			var box = player.getBoundingBox().move(at.subtract(player.position()));
			if (!level.noCollision(player, box)) {
				break;
			}
			target = at;
		}
		if (target == null || target.distanceTo(player.position()) < 1.5) {
			return InteractionResult.FAIL;
		}
		serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 30,
				0.3, 0.6, 0.3, 0.05);
		player.teleportTo(target.x, target.y, target.z);
		player.resetFallDistance();
		serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, target.x, target.y + 1, target.z, 30, 0.3, 0.6, 0.3,
				0.05);
		level.playSound(null, BlockPos.containing(target), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 0.6F,
				1.5F);
		player.getCooldowns().addCooldown(stack, COOLDOWN);
		if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
			hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(sp, "vael/jump");
		}
		stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		return InteractionResult.SUCCESS_SERVER;
	}
}
