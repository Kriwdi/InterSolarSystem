package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A glob of the acid toad's spit: a little damage and poison on a hit, a hiss and fumes where it lands. */
public class AcidGlob extends ThrowableItemProjectile {
	public AcidGlob(EntityType<? extends AcidGlob> type, Level level) {
		super(type, level);
	}

	public AcidGlob(Level level, LivingEntity owner, ItemStack stack) {
		super(Creatures.ACID_GLOB, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return CreatureItems.ACID_GLOB;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() && tickCount % 2 == 0) {
			level().addParticle(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 0, 0, 0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		Entity entity = hit.getEntity();
		if (level() instanceof ServerLevel level && entity.hurtServer(level,
				damageSources().mobProjectile(this, getOwner() instanceof LivingEntity l ? l : null), 2.0F)
				&& entity instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), getOwner());
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 10, 0.15, 0.1, 0.15, 0.05);
			level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.1, getZ(), 5, 0.1, 0.05, 0.1, 0.01);
			playSound(SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.6F);
			discard();
		}
	}
}
