package hu.kriwdi.intersolarsystem.creature;

import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The giants round Alpha Centauri (the Deep Choir under Rime's ice, the Burrower in Hollow's rock): too big to fight
 * fairly, so people keep them off with sound. A pulse at the right pitch (a resonator crystal's) makes them turn and go
 * for a while ({@link #scare}): the sonic deterrent by a base or a landed ship, the hand resonator in a pinch.
 */
public abstract class Giant extends Monster {
	/** Ticks left of fleeing from a pulse, and where it came from. */
	protected int deterred;
	protected Vec3 deterredFrom = Vec3.ZERO;

	protected Giant(EntityType<? extends Giant> type, Level level) {
		super(type, level);
		this.xpReward = 60;
	}

	public void deter(int ticks, Vec3 from) {
		deterred = Math.max(deterred, ticks);
		deterredFrom = from;
		setTarget(null);
	}

	public boolean isDeterred() {
		return deterred > 0;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (deterred > 0) {
			deterred--;
		}
	}

	/** A pulse at {@code at}: every giant within {@code radius} flees for {@code ticks}. Returns how many heard it. */
	public static int scare(ServerLevel level, Vec3 at, double radius, int ticks) {
		return scare(level.getEntitiesOfClass(Giant.class, new AABB(at, at).inflate(radius)), at, radius, ticks);
	}

	/** The same for a given list of giants: those within {@code radius} flee. Returns how many did. */
	public static int scare(List<? extends Giant> giants, Vec3 at, double radius, int ticks) {
		int heard = 0;
		for (Giant g : giants) {
			if (g.position().distanceTo(at) <= radius) {
				g.deter(ticks, at);
				heard++;
			}
		}
		return heard;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 160 * 160;
	}

	@Override
	public boolean isPushable() {
		return false;
	}
}
