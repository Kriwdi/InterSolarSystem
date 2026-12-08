package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Dust moth: a pale moth as wide as a hand, with dark eye-spots on its wings. By day it rests on the ground with its
 * wings folded; at night it flutters about and is drawn to light: lamps, torches and the ship's windows gather small
 * clouds of them. Harmless.
 */
public class DustMoth extends AmbientCreature {
	private static final EntityDataAccessor<Boolean> DATA_RESTING = SynchedEntityData.defineId(DustMoth.class,
			EntityDataSerializers.BOOLEAN);

	private @Nullable BlockPos lamp;
	private @Nullable Vec3 target;

	public DustMoth(EntityType<? extends DustMoth> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0);
	}

	public static boolean checkMothSpawnRules(EntityType<DustMoth> type, ServerLevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getLevel().isDarkOutside() && level.getBlockState(pos).isAir()
				&& level.canSeeSky(pos) && random.nextInt(3) == 0;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_RESTING, false);
	}

	public boolean isResting() {
		return this.entityData.get(DATA_RESTING);
	}

	private void setResting(boolean resting) {
		this.entityData.set(DATA_RESTING, resting);
	}

	@Override
	public void tick() {
		super.tick();
		if (isResting()) {
			setDeltaMovement(Vec3.ZERO);
		} else {
			setDeltaMovement(getDeltaMovement().multiply(1.0, 0.6, 1.0));
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		boolean night = level.isDarkOutside();
		if (isResting()) {
			if ((night && random.nextInt(100) == 0) || level.getNearestPlayer(this, 3.0) != null) {
				setResting(false);
			}
			return;
		}
		if (!night && onGround() && random.nextInt(80) == 0) {
			setResting(true);
			lamp = null;
			return;
		}
		if (night && tickCount % 40 == getId() % 40) {
			lamp = findLight(level);
		}
		if (target == null || random.nextInt(25) == 0 || target.distanceToSqr(position()) < 1.0) {
			if (lamp != null && level.getBrightness(LightLayer.BLOCK, lamp) >= 10) {
				// Erratic loops around the light.
				target = Vec3.atCenterOf(lamp).add(random.nextGaussian() * 1.3, random.nextGaussian() * 0.9,
						random.nextGaussian() * 1.3);
			} else {
				lamp = null;
				double down = night ? 0.0 : -2.0;
				target = position().add(random.nextInt(9) - 4, random.nextInt(5) - 2 + down, random.nextInt(9) - 4);
			}
		}
		Vec3 to = target.subtract(position());
		Vec3 dm = getDeltaMovement();
		Vec3 next = dm.add((Math.signum(to.x) * 0.4 - dm.x) * 0.1, (Math.signum(to.y) * 0.6 - dm.y) * 0.1,
				(Math.signum(to.z) * 0.4 - dm.z) * 0.1);
		setDeltaMovement(next);
		float yaw = (float) (Mth.atan2(next.z, next.x) * (180.0 / Math.PI)) - 90.0F;
		setYRot(getYRot() + Mth.wrapDegrees(yaw - getYRot()) * 0.5F);
		this.zza = 0.4F;
	}

	/** The brightest lit block among a few random spots within ten blocks. */
	private @Nullable BlockPos findLight(ServerLevel level) {
		BlockPos best = lamp;
		int bestLight = best == null ? 0 : level.getBrightness(LightLayer.BLOCK, best);
		BlockPos here = blockPosition();
		for (int i = 0; i < 12; i++) {
			BlockPos p = here.offset(random.nextInt(21) - 10, random.nextInt(9) - 4, random.nextInt(21) - 10);
			int light = level.getBrightness(LightLayer.BLOCK, p);
			if (light > bestLight && light >= 10) {
				best = p;
				bestLight = light;
			}
		}
		return best;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.EVENTS;
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}

	@Override
	protected float getSoundVolume() {
		return 0.15F;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isResting() ? null : CreatureSounds.MOTH_FLUTTER;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.MOTH_FLUTTER;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.MOTH_FLUTTER;
	}
}
