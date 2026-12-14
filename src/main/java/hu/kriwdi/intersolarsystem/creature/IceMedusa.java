package hu.kriwdi.intersolarsystem.creature;

import java.util.List;

import org.jspecify.annotations.Nullable;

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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The ice-light medusae of Europa's sea: bells of cold blue light the size of a person, trailing three metres of
 * tentacles, that drift in swarms of half a dozen or more. They pulse in waves, one after another round the swarm, which
 * is the most beautiful thing under Europa's ice and the last a careless diver sees. They are drawn to light: a diver
 * carrying a lamp is found from twenty-five metres, one in the dark only when it is close. A tentacle's touch paralyses
 * for three seconds (and a paralysed diver drifts into the next one), and it stings with cold.
 */
public class IceMedusa extends Monster {
	private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(IceMedusa.class,
			EntityDataSerializers.INT);
	public static final int PARALYSIS = 60;
	private static final double LIT_SENSE = 25.0;
	private static final double DARK_SENSE = 6.0;

	private int sting;
	private int pulse;

	public IceMedusa(EntityType<? extends IceMedusa> type, Level level) {
		super(type, level);
		this.xpReward = 6;
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ATTACK_DAMAGE, 2.0)
				.add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.MOVEMENT_SPEED, 0.2);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_PHASE, 0);
	}

	/** Where in the swarm's wave of light this one pulses (0 to 39 ticks of a 40-tick beat). */
	public int phase() {
		return entityData.get(DATA_PHASE);
	}

	public void setPhase(int phase) {
		entityData.set(DATA_PHASE, Math.floorMod(phase, 40));
	}

	/** Whether a diver carries light the swarm can see. */
	public static boolean lit(Player p) {
		for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) {
			if (s.is(Items.TORCH) || s.is(Items.LANTERN) || s.is(Items.SOUL_LANTERN) || s.is(Items.GLOWSTONE)
					|| s.is(Items.SEA_LANTERN) || s.is(Items.GLOW_BERRIES) || s.is(Items.SHROOMLIGHT)
					|| s.is(Items.GLOW_INK_SAC) || s.is(Items.JACK_O_LANTERN) || s.is(Items.REDSTONE_TORCH)) {
				return true;
			}
		}
		return p.hasEffect(MobEffects.GLOWING);
	}

	/** A bell of jelly squeezes through cracks in the ice: it is not crushed against it, nor does it drown. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
				|| source.is(net.minecraft.world.damagesource.DamageTypes.DROWN)
				|| source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)) {
			return false;
		}
		return super.hurtServer(level, source, amount);
	}

	/** Ticks spent out of the water. */
	private int dry;

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public void travel(Vec3 input) {
		if (isInWater()) {
			move(MoverType.SELF, getDeltaMovement());
			setDeltaMovement(getDeltaMovement().scale(0.92));
		} else {
			super.travel(input);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!isInWater()) {
			setNoGravity(false);
			// Its own count (tickCount is the level's to advance): one sting of the dry air a second.
			if (++dry % 20 == 0) {
				hurtServer(level, damageSources().dryOut(), 2.0F);
			}
			return;
		}
		dry = 0;
		setNoGravity(true);
		if (sting > 0) {
			sting--;
		}
		// A bell's beat: a push every forty ticks, timed with its place in the swarm's wave.
		pulse = (tickCount + phase()) % 40;
		Player prey = prey(level);
		Vec3 goal;
		if (prey != null) {
			goal = prey.position().add(0, prey.getBbHeight() * 0.5, 0);
		} else {
			goal = swarmCentre(level).add(Math.sin(tickCount * 0.01 + getId()) * 4, Math.sin(tickCount * 0.013) * 2,
					Math.cos(tickCount * 0.01 + getId()) * 4);
		}
		if (pulse == 0) {
			Vec3 to = goal.subtract(position());
			double len = to.length();
			Vec3 push = len < 1e-3 ? new Vec3(0, 0.1, 0) : to.scale(1 / len).scale(prey != null ? 0.45 : 0.18);
			setDeltaMovement(getDeltaMovement().add(push.x, push.y + 0.05, push.z));
		} else {
			setDeltaMovement(getDeltaMovement().add(0, -0.003, 0));
		}
		Vec3 v = getDeltaMovement();
		if (v.horizontalDistanceSqr() > 1e-4) {
			setYRot((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F);
			yBodyRot = getYRot();
		}
		// The tentacles hang under the bell: whatever is in them is stung.
		if (sting == 0) {
			AABB reach = getBoundingBox().inflate(0.4, 0.2, 0.4).expandTowards(0, -2.6, 0);
			for (Player p : level.getEntitiesOfClass(Player.class, reach, p -> !p.isCreative() && !p.isSpectator())) {
				paralyse(level, p);
				sting = 50;
			}
		}
	}

	private void paralyse(ServerLevel level, Player p) {
		doHurtTarget(level, p);
		p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, PARALYSIS, 6, false, true, true));
		p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, PARALYSIS, 3, false, true, true));
		p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, PARALYSIS, 2, false, true, true));
		p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 40, p.getTicksFrozen() + 60));
		level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GLOW_SQUID_SQUIRT, SoundSource.HOSTILE, 1.0F,
				1.6F);
		if (p instanceof ServerPlayer sp) {
			sp.sendOverlayMessage(net.minecraft.network.chat.Component.translatable(
					"creature.intersolarsystem.ice_medusa.stung"));
		}
	}

	private @Nullable Player prey(ServerLevel level) {
		Player best = null;
		double bestD = Double.MAX_VALUE;
		for (ServerPlayer p : level.players()) {
			if (p.isCreative() || p.isSpectator() || !p.isInWater()) {
				continue;
			}
			double d = p.distanceToSqr(this);
			double sense = lit(p) ? LIT_SENSE : DARK_SENSE;
			if (d < sense * sense && d < bestD) {
				bestD = d;
				best = p;
			}
		}
		return best;
	}

	private Vec3 swarmCentre(ServerLevel level) {
		List<IceMedusa> swarm = level.getEntitiesOfClass(IceMedusa.class, getBoundingBox().inflate(16));
		Vec3 sum = Vec3.ZERO;
		for (IceMedusa m : swarm) {
			sum = sum.add(m.position());
		}
		return swarm.isEmpty() ? position() : sum.scale(1.0 / swarm.size());
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 96 * 96;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.GLOW_SQUID_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.GLOW_SQUID_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.GLOW_SQUID_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 1.5F;
	}
}
