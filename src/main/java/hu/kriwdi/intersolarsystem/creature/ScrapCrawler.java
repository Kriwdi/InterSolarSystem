package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Scrap crawler: a six-legged mining robot that went feral and lives on junk. It walks with a tripod gait, climbs
 * walls, and attacks with its drill (which also grinds at armour). Its orange sensor glows in the dark. Heavily plated
 * and fire-proof; it breaks down into salvage.
 */
public class ScrapCrawler extends Monster {
	private static final EntityDataAccessor<Byte> DATA_FLAGS = SynchedEntityData.defineId(ScrapCrawler.class,
			EntityDataSerializers.BYTE);
	private static final int CLIMBING = 1;
	private static final int DRILLING = 2;

	public ScrapCrawler(EntityType<? extends ScrapCrawler> type, Level level) {
		super(type, level);
		this.xpReward = 7;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.ARMOR, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 18.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_FLAGS, (byte) 0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WallClimberNavigation(this, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Survivor.class, true));
	}

	private boolean flag(int bit) {
		return (this.entityData.get(DATA_FLAGS) & bit) != 0;
	}

	private void setFlag(int bit, boolean on) {
		byte flags = this.entityData.get(DATA_FLAGS);
		this.entityData.set(DATA_FLAGS, (byte) (on ? flags | bit : flags & ~bit));
	}

	public boolean isClimbing() {
		return flag(CLIMBING);
	}

	/** The drill spins up when the target is within reach. */
	public boolean isDrilling() {
		return flag(DRILLING);
	}

	@Override
	public boolean onClimbable() {
		return isClimbing();
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide()) {
			setFlag(CLIMBING, horizontalCollision);
			LivingEntity target = getTarget();
			setFlag(DRILLING, target != null && distanceToSqr(target) < 9.0);
		} else if (isDrilling() && random.nextInt(3) == 0) {
			float yaw = yBodyRot * ((float) Math.PI / 180.0F);
			level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() - Math.sin(yaw) * 0.9, getY() + 0.35,
					getZ() + Math.cos(yaw) * 0.9, (random.nextDouble() - 0.5) * 0.3, 0.15,
					(random.nextDouble() - 0.5) * 0.3);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			playSound(CreatureSounds.CRAWLER_DRILL, 1.0F, 0.9F + random.nextFloat() * 0.2F);
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(), 8, 0.2,
					0.2, 0.2, 0.2);
			if (target instanceof LivingEntity living) {
				// The drill grinds at whatever armour it meets.
				for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.CHEST, EquipmentSlot.LEGS }) {
					var armour = living.getItemBySlot(slot);
					if (!armour.isEmpty() && armour.isDamageableItem()) {
						armour.hurtAndBreak(2, living, slot);
					}
				}
			}
		}
		return hit;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CreatureSounds.CRAWLER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.CRAWLER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.CRAWLER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.IRON_GOLEM_STEP, 0.2F, 1.8F);
	}
}
