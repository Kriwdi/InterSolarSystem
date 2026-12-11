package hu.kriwdi.intersolarsystem.creature;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import hu.kriwdi.intersolarsystem.content.OuterBlocks;

/**
 * The dune trap of Titan: something like an antlion the size of a car, buried under the tholin dunes with only the
 * tips of its mandibles above the sand. Walk within seven metres and the ground opens: the sand drains into a funnel
 * round it (a real pit, six metres across), and everything on the slope slides down towards the jaws, which close on
 * whatever reaches the bottom. Sprinting and jumping up the slope gets a person out; so does hurting it enough, when it
 * lets go and sinks back, and the dune fills in again behind it.
 */
public class DuneTrap extends Giant {
	private static final EntityDataAccessor<Boolean> DATA_OPEN = SynchedEntityData.defineId(DuneTrap.class,
			EntityDataSerializers.BOOLEAN);
	public static final double TRIGGER = 7.0;
	public static final double RELEASE = 11.0;
	private static final int PIT = 3;

	/** What the pit took out of the dune, to give back when it closes. */
	private final Map<BlockPos, BlockState> taken = new LinkedHashMap<>();
	private int open;
	private int closedFor;
	private int bite;
	private float hurtWhileOpen;

	public DuneTrap(EntityType<? extends DuneTrap> type, Level level) {
		super(type, level);
		this.xpReward = 50;
		setNoGravity(true);
		this.noPhysics = true;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 160.0).add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.ARMOR, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.MOVEMENT_SPEED, 0.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_OPEN, false);
	}

	/** Whether the pit is open and the jaws are up. */
	public boolean isOpen() {
		return entityData.get(DATA_OPEN);
	}

	/** Sand it may take for the funnel: the loose stuff of Titan's dunes and plains, and other sand. */
	public static boolean loose(BlockState s) {
		return s.is(OuterBlocks.THOLIN_SAND) || s.is(OuterBlocks.TITAN_ORGANIC_PLAIN) || s.is(Blocks.SAND)
				|| s.is(Blocks.RED_SAND) || s.is(Blocks.GRAVEL);
	}

	@Override
	public void tick() {
		super.tick();
		setDeltaMovement(Vec3.ZERO);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		Player prey = prey(level);
		if (!isOpen()) {
			closedFor++;
			if (prey != null && !isDeterred() && closedFor > 100) {
				openPit(level);
			}
			// A faint trickle of sand over the mandible tips: the only sign.
			if (tickCount % 30 == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST,
						OuterBlocks.THOLIN_SAND.defaultBlockState()), getX(), getY() + 1.2, getZ(), 2, 0.6, 0.1, 0.6, 0);
			}
			return;
		}
		open++;
		if (prey == null || isDeterred() || hurtWhileOpen > 40 || open > 600) {
			closePit(level);
			return;
		}
		// The slope pulls: everyone within reach slides towards the jaws, faster near the bottom.
		for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(RELEASE, 4, RELEASE),
				p -> !p.isCreative() && !p.isSpectator())) {
			Vec3 to = position().subtract(p.position());
			double d = to.horizontalDistance();
			if (d > RELEASE || d < 0.3) {
				continue;
			}
			double pull = 0.05 + 0.10 * (1 - d / RELEASE);
			Vec3 dir = to.multiply(1, 0, 1).normalize().scale(pull);
			p.push(dir.x, -0.02, dir.z);
			p.syncVelocity = true;
			if (d < 5) {
				p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, d < 2.5 ? 3 : 1, false, false, true));
			}
			if (d < 2.4 && --bite <= 0) {
				doHurtTarget(level, p);
				bite = 20;
				level.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE,
						1.5F, 0.6F);
			}
		}
		if (tickCount % 4 == 0) {
			for (int i = 0; i < 4; i++) {
				double a = random.nextDouble() * Math.PI * 2;
				double r = 2 + random.nextDouble() * 3;
				level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST,
						OuterBlocks.THOLIN_SAND.defaultBlockState()), getX() + Math.cos(a) * r, getY() + 1.5,
						getZ() + Math.sin(a) * r, 2, 0.2, 0.2, 0.2, 0);
			}
		}
		if (tickCount % 25 == 0) {
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_FALL, SoundSource.BLOCKS, 1.5F, 0.5F);
		}
	}

	private @Nullable Player prey(ServerLevel level) {
		Player best = null;
		double reach = isOpen() ? RELEASE : TRIGGER;
		double bestD = reach * reach;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator()) {
				continue;
			}
			double d = p.distanceToSqr(this);
			if (d < bestD && Math.abs(p.getY() - getY()) < 6) {
				bestD = d;
				best = p;
			}
		}
		return best;
	}

	/** Drains the dune into a funnel round the jaws: loose blocks only, a cone three deep and six across. */
	private void openPit(ServerLevel level) {
		BlockPos c = blockPosition();
		for (int dy = 0; dy <= PIT; dy++) {
			int r = PIT + 1 - dy;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (dx * dx + dz * dz > r * r + 1) {
						continue;
					}
					BlockPos at = c.offset(dx, 1 - dy, dz);
					BlockState s = level.getBlockState(at);
					if (loose(s)) {
						taken.put(at.immutable(), s);
						level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
		}
		entityData.set(DATA_OPEN, true);
		open = 0;
		hurtWhileOpen = 0;
		bite = 10;
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 2.5F, 0.4F);
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5F, 1.4F);
	}

	/** Lets go and sinks: the sand runs back in over it. */
	private void closePit(ServerLevel level) {
		restore(level);
		entityData.set(DATA_OPEN, false);
		closedFor = 0;
		level.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 2.0F, 0.5F);
	}

	/** For the smoke test: opens the pit and closes it again; returns {blocks taken, blocks not given back}. */
	public int[] testPit(ServerLevel level) {
		openPit(level);
		int took = taken.size();
		java.util.List<BlockPos> where = new java.util.ArrayList<>(taken.keySet());
		closePit(level);
		int lost = 0;
		for (BlockPos at : where) {
			if (level.getBlockState(at).isAir()) {
				lost++;
			}
		}
		return new int[] {took, lost};
	}

	private void restore(ServerLevel level) {
		List<Map.Entry<BlockPos, BlockState>> back = new ArrayList<>(taken.entrySet());
		for (int i = back.size() - 1; i >= 0; i--) {
			var e = back.get(i);
			if (level.getBlockState(e.getKey()).isAir()) {
				level.setBlock(e.getKey(), e.getValue(), 2);
			}
		}
		taken.clear();
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (level() instanceof ServerLevel level && !taken.isEmpty()) {
			restore(level);
		}
		super.remove(reason);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (!isOpen() && source.getEntity() instanceof LivingEntity) {
			// Struck while hidden: it opens at once on whoever found it.
			closedFor = 1000;
		}
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && isOpen()) {
			hurtWhileOpen += amount;
		}
		return hurt;
	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		return source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || super.isInvulnerableTo(level, source);
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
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
	public float getVoicePitch() {
		return 1.3F;
	}
}
