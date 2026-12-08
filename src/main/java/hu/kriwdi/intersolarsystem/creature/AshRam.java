package hu.kriwdi.intersolarsystem.creature;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Ash ram: a sure-footed wild sheep of the junk mountains and salt flats, with ash-matted grey wool and heavy horns.
 * The flock keeps together; a ram that is hurt lowers its horns, rams the attacker once and then runs. Climbs a
 * block without jumping and shrugs off long falls. Can be shorn (the wool grows back) and bred with wheat.
 */
public class AshRam extends ChargingAnimal {
	private static final EntityDataAccessor<Boolean> DATA_SHEARED = SynchedEntityData.defineId(AshRam.class,
			EntityDataSerializers.BOOLEAN);

	public AshRam(EntityType<? extends AshRam> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.STEP_HEIGHT, 1.1)
				.add(Attributes.JUMP_STRENGTH, 0.62).add(Attributes.SAFE_FALL_DISTANCE, 8.0)
				.add(Attributes.FOLLOW_RANGE, 16.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SHEARED, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new ChargeGoal(this));
		this.goalSelector.addGoal(2, new PanicGoal(this, 1.5) {
			@Override
			public boolean canUse() {
				return (isBaby() || getTarget() == null || distanceToSqr(getTarget()) < 9.0) && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.1, this::isFood, false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (getTarget() != null && tickCount % 20 == 0 && distanceToSqr(getTarget()) > 20 * 20) {
			setTarget(null);
		}
		// Keep with the flock: wander back towards the others when strayed too far.
		if (getTarget() == null && tickCount % 40 == getId() % 40 && getNavigation().isDone()) {
			List<AshRam> flock = level.getEntitiesOfClass(AshRam.class, getBoundingBox().inflate(24), r -> r != this);
			if (!flock.isEmpty()) {
				Vec3 centre = Vec3.ZERO;
				for (AshRam r : flock) {
					centre = centre.add(r.position());
				}
				centre = centre.scale(1.0 / flock.size());
				if (centre.distanceToSqr(position()) > 100) {
					getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
				}
			}
		}
		// Shorn wool grows back slowly (about five minutes).
		if (isSheared() && random.nextInt(6000) == 0) {
			setSheared(false);
		}
	}

	@Override
	protected void onChargeHit() {
		// One blow, then it backs off.
		setTarget(null);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(Items.SHEARS) && !isSheared() && !isBaby()) {
			if (level() instanceof ServerLevel level) {
				setSheared(true);
				level.playSound(null, this, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 0.9F);
				int count = 1 + random.nextInt(3);
				for (int i = 0; i < count; i++) {
					var item = spawnAtLocation(level, new ItemStack(Items.WOOL.pick(net.minecraft.world.item.DyeColor.GRAY)), 1.0F);
					if (item != null) {
						item.setDeltaMovement(item.getDeltaMovement().add((random.nextFloat() - random.nextFloat()) * 0.1F,
								random.nextFloat() * 0.05F, (random.nextFloat() - random.nextFloat()) * 0.1F));
					}
				}
				stack.hurtAndBreak(1, player, hand);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	public boolean isSheared() {
		return this.entityData.get(DATA_SHEARED);
	}

	public void setSheared(boolean sheared) {
		this.entityData.set(DATA_SHEARED, sheared);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Sheared", isSheared());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setSheared(input.getBooleanOr("Sheared", false));
	}

	@Override
	public float chargeDamage() {
		return 5.0F;
	}

	@Override
	public double chargeKnockback() {
		return 1.8;
	}

	@Override
	public double chargeSpeed() {
		return 0.38;
	}

	@Override
	public int windupTicks() {
		return 14;
	}

	@Override
	public boolean stunsOnWall() {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.WHEAT);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return Creatures.ASH_RAM.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return CreatureSounds.RAM_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CreatureSounds.RAM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CreatureSounds.RAM_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.GOAT_STEP, 0.15F, 1.0F);
	}
}
