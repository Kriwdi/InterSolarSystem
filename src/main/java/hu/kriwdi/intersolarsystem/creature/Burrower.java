package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Burrower: the worm whose tunnels riddle Hollow. It swims through rock as through water and hears footsteps
 * from far off: first the ground trembles, louder as it closes, then it breaks out under its prey with a ring of
 * teeth, and sinks back. Out of the rock it can be hurt; inside it, nothing reaches it. A resonator's pulse turns it.
 */
public class Burrower extends Giant {
	private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(Burrower.class,
			EntityDataSerializers.INT);
	public static final int ROAM = 0;
	public static final int ERUPT = 1;
	public static final int DIVE = 2;
	public static final int ERUPT_TICKS = 24;
	public static final int DIVE_TICKS = 40;

	private int phaseTicks;
	private int cooldown = 100;
	private @Nullable Vec3 strike;
	private @Nullable Vec3 wander;
	private final java.util.Set<Integer> bitten = new java.util.HashSet<>();

	public Burrower(EntityType<? extends Burrower> type, Level level) {
		super(type, level);
		this.xpReward = 100;
		this.noPhysics = true;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 260.0).add(Attributes.ATTACK_DAMAGE, 16.0)
				.add(Attributes.ARMOR, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.MOVEMENT_SPEED, 0.3);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_PHASE, ROAM);
	}

	public int phase() {
		return entityData.get(DATA_PHASE);
	}

	public int phaseTicks() {
		return phaseTicks;
	}

	private void setPhase(int phase) {
		entityData.set(DATA_PHASE, phase);
		phaseTicks = 0;
	}

	/** Only out of the rock can anything hurt it. */
	public boolean exposed() {
		return phase() != ROAM;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (!exposed() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean canBeCollidedWith(net.minecraft.world.entity.@Nullable Entity entity) {
		return exposed();
	}

	@Override
	public boolean isInWall() {
		return false;
	}

	@Override
	public void tick() {
		this.noPhysics = true;
		super.tick();
		phaseTicks++;
	}

	@Override
	public void travel(Vec3 input) {
		setPos(position().add(getDeltaMovement()));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		ServerPlayer prey = prey(level);
		switch (phase()) {
			case ERUPT -> erupt(level);
			case DIVE -> {
				setDeltaMovement(0, -0.22, 0);
				if (phaseTicks >= DIVE_TICKS) {
					setPhase(ROAM);
					cooldown = 120 + random.nextInt(120);
				}
			}
			default -> roam(level, prey);
		}
		face();
	}

	private @Nullable ServerPlayer prey(ServerLevel level) {
		ServerPlayer best = null;
		double bestD = 56 * 56;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator()) {
				continue;
			}
			double d = p.distanceToSqr(this);
			if (d < bestD) {
				bestD = d;
				best = p;
			}
		}
		return best;
	}

	private void roam(ServerLevel level, @Nullable ServerPlayer prey) {
		if (cooldown > 0) {
			cooldown--;
		}
		Vec3 goal;
		double speed;
		if (isDeterred()) {
			goal = position().add(position().subtract(deterredFrom).normalize().scale(10)).add(0, -3, 0);
			speed = 0.45;
		} else if (prey != null) {
			// Under its prey, a few blocks down; when close and ready, it strikes.
			goal = prey.position().add(0, -7, 0);
			speed = 0.32;
			double flat = Math.hypot(prey.getX() - getX(), prey.getZ() - getZ());
			if (tickCount % 20 == 0) {
				tremor(level, prey, flat);
			}
			if (flat < 3.0 && cooldown <= 0 && getY() < prey.getY()) {
				strike = prey.position();
				bitten.clear();
				setPhase(ERUPT);
				level.playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.WARDEN_EMERGE,
						SoundSource.HOSTILE, 3.0F, 0.6F);
				return;
			}
		} else {
			if (wander == null || wander.distanceToSqr(position()) < 4 || random.nextInt(400) == 0) {
				wander = position().add(random.nextInt(61) - 30, random.nextInt(11) - 5, random.nextInt(61) - 30);
			}
			goal = wander;
			speed = 0.18;
		}
		goal = new Vec3(goal.x, Math.clamp(goal.y, 8, 96), goal.z);
		Vec3 to = goal.subtract(position());
		Vec3 want = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(speed);
		setDeltaMovement(getDeltaMovement().lerp(want, 0.08));
	}

	/** The ground shakes under a player as it comes: dust, a rumble, and a warning the first time it is close. */
	private void tremor(ServerLevel level, ServerPlayer prey, double flat) {
		if (flat > 40) {
			return;
		}
		float loud = (float) (1.0 - flat / 40.0);
		BlockPos under = prey.blockPosition().below();
		BlockState ground = level.getBlockState(under);
		if (!ground.isAir()) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), prey.getX(), prey.getY() + 0.1,
					prey.getZ(), (int) (6 + 30 * loud), 1.5, 0.1, 1.5, 0.05);
		}
		level.playSound(null, prey.getX(), prey.getY() - 3, prey.getZ(), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE,
				0.6F + loud * 2.0F, 0.4F + loud * 0.3F);
		if (flat < 16 && tickCount % 100 == 0) {
			prey.sendOverlayMessage(Component.translatable("creature.intersolarsystem.burrower.tremor")
					.withStyle(ChatFormatting.GOLD));
		}
	}

	/** Up through the strike point, mouth first, catching what stands there; then down again. */
	private void erupt(ServerLevel level) {
		Vec3 target = strike == null ? position() : strike;
		double rise = target.y + 5 - getY();
		setDeltaMovement((target.x - getX()) * 0.3, Math.max(0.2, rise * 0.25), (target.z - getZ()) * 0.3);
		if (phaseTicks % 3 == 0) {
			BlockState at = level.getBlockState(BlockPos.containing(target).below());
			if (!at.isAir()) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, at), target.x, target.y, target.z, 40,
						1.2, 0.6, 1.2, 0.2);
			}
		}
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position())
				.inflate(2.2, 3.0, 2.2), e -> e != this && !(e instanceof Giant))) {
			if (bitten.add(e.getId())) {
				doHurtTarget(level, e);
				e.push(0, 1.1, 0);
			}
		}
		if (phaseTicks == 8) {
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 4.0F, 0.4F);
		}
		if (phaseTicks >= ERUPT_TICKS) {
			setPhase(DIVE);
		}
	}

	private void face() {
		Vec3 v = getDeltaMovement();
		if (v.lengthSqr() < 1e-5) {
			return;
		}
		if (v.horizontalDistanceSqr() > 1e-4) {
			float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
			setYRot(Mth.rotLerp(0.2F, getYRot(), yaw));
			yBodyRot = getYRot();
			yHeadRot = getYRot();
		}
		setXRot((float) (-Mth.atan2(v.y, Math.sqrt(v.horizontalDistanceSqr())) * Mth.RAD_TO_DEG));
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return exposed() ? SoundEvents.RAVAGER_AMBIENT : null;
	}

	@Override
	public float getVoicePitch() {
		return 0.4F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
	}
}
