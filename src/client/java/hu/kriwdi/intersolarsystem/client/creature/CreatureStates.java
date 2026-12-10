package hu.kriwdi.intersolarsystem.client.creature;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the creature models read beyond the vanilla render state (copied from the entity every frame). */
public final class CreatureStates {
	private CreatureStates() {
	}

	/** Boar and ram: the phase of the charge and how long it has lasted (ticks, with the partial tick). */
	public static class Charger extends LivingEntityRenderState {
		public byte phase;
		public float phaseTime;
		public boolean sheared;
		public boolean onGround = true;
	}

	public static class Toad extends LivingEntityRenderState {
		/** 0 at rest, rising to 1 as the throat inflates for a spit. */
		public float inflate;
		public boolean onGround = true;
		public float verticalSpeed;
	}

	public static class Drone extends LivingEntityRenderState {
		public int mode;
		public float health = 1.0F;
	}

	public static class Hound extends LivingEntityRenderState {
		/** 0..1 while howling. */
		public float howl;
		public float attackAnim;
	}

	public static class Crawler extends LivingEntityRenderState {
		public boolean drilling;
		public float attackAnim;
	}

	public static class Moth extends LivingEntityRenderState {
		public boolean resting;
	}

	/** The Deep Choir: whether it sings (its lights pulse and its throat opens). */
	public static class Choir extends LivingEntityRenderState {
		public boolean singing;
	}

	/** The Burrower: roaming in the rock, erupting or diving, and for how long. */
	public static class Burrower extends LivingEntityRenderState {
		public int phase;
		public float phaseTime;
	}

	public static class Small extends LivingEntityRenderState {
		public boolean inWater = true;
	}
}
