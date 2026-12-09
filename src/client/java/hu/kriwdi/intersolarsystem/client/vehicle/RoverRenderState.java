package hu.kriwdi.intersolarsystem.client.vehicle;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import hu.kriwdi.intersolarsystem.vehicle.Rover;

public class RoverRenderState extends EntityRenderState {
	public Rover.Kind kind = Rover.Kind.SCOUT;
	public float yRot;
	public float wheelRot;
	public float steer;
	public float hurtTime;
	public int hurtDir;
	public float damageTime;
}
