package hu.kriwdi.intersolarsystem.creature;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The sulphur colossus of Io: a walking volcano, a hill of crusted sulphur on four stumps with a vent on its back that
 * never stops smoking. It feeds on heat. Every few seconds it tastes the air for it, out to fifty metres: a lit
 * furnace or campfire, lava, and people who carry heat (a torch, a lantern, lava in a bucket, anything burning). It
 * walks to the warmest; a fire it drinks out (the campfire goes dark, the furnace cold); a person it stamps on, and
 * from further off it lobs molten sulphur. It leaves a trail of magma behind.
 * <p>
 * It is too hot to burn and too heavy to push, but cold hurts it: a snowball cracks its crust, water makes it seize up
 * for a moment, and a sonic pulse turns it round like any giant. Walk dark and cold on Io and it never notices you.
 */
public class SulfurColossus extends Giant {
	private static final EntityDataAccessor<Integer> DATA_HEAT = SynchedEntityData.defineId(SulfurColossus.class,
			EntityDataSerializers.INT);
	private static final double SENSE = 50.0;

	private @Nullable Vec3 heatAt;
	private @Nullable LivingEntity heatPerson;
	private int stomp;
	private int spit = 60;
	private int seized;

	public SulfurColossus(EntityType<? extends SulfurColossus> type, Level level) {
		super(type, level);
		this.xpReward = 100;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 400.0).add(Attributes.ATTACK_DAMAGE, 14.0)
				.add(Attributes.ARMOR, 18.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.MOVEMENT_SPEED, 0.16)
				.add(Attributes.STEP_HEIGHT, 1.6);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_HEAT, 0);
	}

	/** 0 to 100: how much heat it holds; it glows and smokes with it. */
	public int heat() {
		return entityData.get(DATA_HEAT);
	}

	private void setHeat(int heat) {
		entityData.set(DATA_HEAT, Math.max(0, Math.min(100, heat)));
	}

	/** Whether a person carries heat the colossus can taste. */
	public static boolean carriesHeat(Player p) {
		if (p.isOnFire()) {
			return true;
		}
		for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) {
			if (s.is(Items.TORCH) || s.is(Items.LANTERN) || s.is(Items.SOUL_TORCH) || s.is(Items.SOUL_LANTERN)
					|| s.is(Items.LAVA_BUCKET) || s.is(Items.CAMPFIRE) || s.is(Items.FLINT_AND_STEEL)
					|| s.is(Items.BLAZE_ROD) || s.is(Items.FIRE_CHARGE) || s.is(Items.MAGMA_BLOCK)) {
				return true;
			}
		}
		return false;
	}

	/** Whether a block gives off heat it wants: a lit furnace or campfire, lava, fire. */
	public static boolean hot(BlockState s) {
		if (s.getBlock() instanceof AbstractFurnaceBlock && s.getValue(AbstractFurnaceBlock.LIT)) {
			return true;
		}
		if (s.getBlock() instanceof CampfireBlock && s.getValue(CampfireBlock.LIT)) {
			return true;
		}
		return s.is(Blocks.FIRE) || s.getFluidState().is(FluidTags.LAVA) && s.getFluidState().isSource();
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (isInWater()) {
			// Water seizes it: the crust steams and it cannot move for a while.
			if (seized == 0) {
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 3.0F, 0.5F);
			}
			seized = 60;
			setHeat(heat() - 2);
		}
		if (seized > 0) {
			seized--;
			getNavigation().stop();
			level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + getBbHeight() * 0.7, getZ(), 3, 1.0, 1.0, 1.0, 0.02);
			return;
		}
		if (tickCount % 40 == 0) {
			taste(level);
		}
		if (isDeterred()) {
			Vec3 away = position().add(position().subtract(deterredFrom).normalize().scale(16));
			getNavigation().moveTo(away.x, away.y, away.z, 1.4);
		} else if (heatPerson != null && heatPerson.isAlive()) {
			getNavigation().moveTo(heatPerson, 1.0);
			double d = distanceTo(heatPerson);
			if (d < 4.5 && --stomp <= 0) {
				stomp(level);
			} else if (d > 8 && d < 26 && --spit <= 0) {
				spit(level, heatPerson);
			}
		} else if (heatAt != null) {
			getNavigation().moveTo(heatAt.x, heatAt.y, heatAt.z, 1.0);
			if (position().distanceTo(heatAt) < 4.0) {
				drink(level, BlockPos.containing(heatAt));
				heatAt = null;
			}
		}
		// The vent smokes, harder the more heat it holds; it cools slowly; walking, it leaves magma in its prints.
		if (tickCount % 4 == 0) {
			level.sendParticles(heat() > 50 ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE, getX(),
					getY() + getBbHeight(), getZ(), 1 + heat() / 30, 0.4, 0.2, 0.4, 0.02);
		}
		if (tickCount % 100 == 0) {
			setHeat(heat() - 1);
		}
		if (walkAnimation.isMoving() && tickCount % 30 == 0 && random.nextInt(3) == 0) {
			BlockPos under = blockPosition().below();
			BlockState s = level.getBlockState(under);
			if (s.isSolidRender() && !s.hasBlockEntity() && s.getDestroySpeed(level, under) >= 0
					&& s.getDestroySpeed(level, under) < 5) {
				level.setBlockAndUpdate(under, Blocks.MAGMA_BLOCK.defaultBlockState());
			}
		}
	}

	/** Finds the strongest heat in reach: a person carrying it first, then the nearest hot block round any player. */
	private void taste(ServerLevel level) {
		heatPerson = null;
		double best = SENSE * SENSE;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator()) {
				continue;
			}
			double d = p.distanceToSqr(this);
			if (d < best && (carriesHeat(p) || d < 6 * 6)) {
				best = d;
				heatPerson = p;
			}
		}
		if (heatPerson != null) {
			heatAt = null;
			return;
		}
		if (heatAt != null && hot(level.getBlockState(BlockPos.containing(heatAt)))) {
			return;
		}
		heatAt = null;
		double bestBlock = SENSE * SENSE;
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(this) > (SENSE + 12) * (SENSE + 12)) {
				continue;
			}
			for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-10, -4, -10),
					p.blockPosition().offset(10, 4, 10))) {
				if (hot(level.getBlockState(at))) {
					double d = at.distToCenterSqr(position());
					if (d < bestBlock) {
						bestBlock = d;
						heatAt = Vec3.atCenterOf(at);
					}
				}
			}
		}
	}

	/** Drinks a fire out: the furnace or campfire goes cold, fire goes out, lava crusts over; it grows hotter. */
	private void drink(ServerLevel level, BlockPos at) {
		BlockState s = level.getBlockState(at);
		if (s.getBlock() instanceof AbstractFurnaceBlock && s.getValue(AbstractFurnaceBlock.LIT)) {
			level.setBlockAndUpdate(at, s.setValue(AbstractFurnaceBlock.LIT, false));
		} else if (s.getBlock() instanceof CampfireBlock) {
			level.setBlockAndUpdate(at, s.setValue(CampfireBlock.LIT, false));
		} else if (s.is(Blocks.FIRE)) {
			level.removeBlock(at, false);
		} else if (s.getFluidState().is(FluidTags.LAVA)) {
			level.setBlockAndUpdate(at, Blocks.BASALT.defaultBlockState());
		} else {
			return;
		}
		setHeat(heat() + 25);
		heal(20);
		level.playSound(null, at, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.4F);
		level.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 20, 0.3, 0.5, 0.3,
				0.05);
	}

	/** A stamp that shakes the ground: everything close is thrown and set burning. */
	private void stomp(ServerLevel level) {
		stomp = 40;
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F,
				0.5F);
		level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 3, 1.5, 0.2, 1.5, 0.0);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(5, 2, 5),
				e -> e != this && !(e instanceof Giant))) {
			doHurtTarget(level, e);
			Vec3 push = e.position().subtract(position()).normalize().scale(1.4);
			e.push(push.x, 0.6, push.z);
			e.syncVelocity = true;
			e.igniteForSeconds(4);
		}
		setHeat(heat() + 5);
	}

	/** A lump of molten sulphur lobbed at someone out of reach of its feet. */
	private void spit(ServerLevel level, LivingEntity target) {
		spit = 50 + random.nextInt(40);
		Vec3 from = position().add(0, getBbHeight() * 0.9, 0);
		Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from);
		for (int i = 0; i < 3; i++) {
			Vec3 dir = to.add(random.nextGaussian() * 1.5, random.nextGaussian() * 0.5 + to.length() * 0.08,
					random.nextGaussian() * 1.5).normalize();
			SmallFireball ball = new SmallFireball(level, this, dir);
			ball.setPos(from);
			level.addFreshEntity(ball);
		}
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.4F);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.getDirectEntity() instanceof Snowball) {
			// Cold cracks the crust: a snowball hurts it like a sword.
			amount = 6.0F;
			level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + getBbHeight() * 0.6, getZ(), 8, 0.8, 0.8, 0.8,
					0.02);
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.5F, 0.6F);
		}
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && source.getEntity() instanceof LivingEntity attacker && heatPerson == null) {
			heatPerson = attacker;
		}
		return hurt;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.BASALT_BREAK;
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
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.4F);
	}

	@Override
	public float getVoicePitch() {
		return 0.35F;
	}

	@Override
	protected float getSoundVolume() {
		return 2.5F;
	}
}
