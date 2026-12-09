package hu.kriwdi.intersolarsystem.vehicle;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;

/**
 * The ship's vehicle hold: rovers parked by the ship (empty, within {@link #REACH} blocks of the hatch) are
 * winched aboard when it lifts off, cargo, charge and name included, and rolled out beside the hatch at the next
 * landing on solid ground (they stay aboard through dockings at the station and the mothership). Two at most.
 */
public final class RoverBay extends SavedData {
	public static final int REACH = 12;
	public static final int CAPACITY = 2;

	/** A rover in the hold. */
	public record Stowed(String kind, float charge, String name, List<ItemStack> cargo) {
		static final Codec<Stowed> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.STRING.fieldOf("kind").forGetter(Stowed::kind),
				Codec.FLOAT.optionalFieldOf("charge", 1.0F).forGetter(Stowed::charge),
				Codec.STRING.optionalFieldOf("name", "").forGetter(Stowed::name),
				ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("cargo", List.of()).forGetter(Stowed::cargo))
				.apply(i, Stowed::new));
	}

	public static final Codec<RoverBay> CODEC = Stowed.CODEC.listOf().optionalFieldOf("rovers", List.of())
			.codec().xmap(list -> {
				RoverBay bay = new RoverBay();
				bay.rovers.addAll(list);
				return bay;
			}, bay -> List.copyOf(bay.rovers));
	public static final SavedDataType<RoverBay> TYPE = new SavedDataType<>(ModIds.id("rover_bay"), RoverBay::new,
			CODEC, null);

	private final List<Stowed> rovers = new ArrayList<>();

	public static RoverBay get(ServerLevel any) {
		return any.getServer().getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Stowed> rovers() {
		return List.copyOf(rovers);
	}

	/** Lift-off: winches the empty rovers parked by the hatch into the hold. Returns how many went aboard. */
	public static int stow(ServerLevel level, BlockPos hatch) {
		RoverBay bay = get(level);
		int taken = 0;
		for (Rover rover : level.getEntitiesOfClass(Rover.class, new AABB(hatch).inflate(REACH))) {
			if (bay.rovers.size() >= CAPACITY || rover.isVehicle() || !rover.isAlive()) {
				continue;
			}
			List<ItemStack> cargo = new ArrayList<>();
			for (int i = 0; i < rover.cargo().getContainerSize(); i++) {
				cargo.add(rover.cargo().getItem(i).copy());
				rover.cargo().setItem(i, ItemStack.EMPTY);
			}
			bay.rovers.add(new Stowed(rover.kind().name(), rover.charge(),
					rover.hasCustomName() ? rover.getCustomName().getString() : "", cargo));
			rover.discard();
			taken++;
		}
		if (taken > 0) {
			bay.setDirty();
			level.playSound(null, hatch, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.0F, 0.5F);
			tell(level, Component.translatable("rover.intersolarsystem.bay.stowed", taken));
		}
		return taken;
	}

	/** Landing on solid ground: rolls the rovers out beside the hatch, on the ground. */
	public static int unload(ServerLevel level, BlockPos hatch, Direction out) {
		RoverBay bay = get(level);
		if (bay.rovers.isEmpty() || level.dimension().equals(ShipDimensions.ORBIT)
				|| level.dimension().equals(ShipDimensions.MOTHERSHIP)) {
			return 0;
		}
		int placed = 0;
		Direction side = out.getClockWise();
		for (Stowed s : List.copyOf(bay.rovers)) {
			EntityType<Rover> type = "HAULER".equals(s.kind()) ? Rovers.HAULER_ROVER : Rovers.SCOUT_ROVER;
			Rover rover = type.create(level, EntitySpawnReason.TRIGGERED);
			if (rover == null) {
				continue;
			}
			// Beside the ship, clear of its landing legs: out from the hatch and to one side, each a little further.
			BlockPos base = hatch.relative(out, 6 + placed * 4).relative(side, 6);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ());
			rover.snapTo(base.getX() + 0.5, y, base.getZ() + 0.5, out.toYRot(), 0.0F);
			rover.setCharge(s.charge());
			if (!s.name().isEmpty()) {
				rover.setCustomName(Component.literal(s.name()));
			}
			for (int i = 0; i < Math.min(s.cargo().size(), rover.cargo().getContainerSize()); i++) {
				rover.cargo().setItem(i, s.cargo().get(i));
			}
			level.addFreshEntity(rover);
			bay.rovers.remove(s);
			placed++;
		}
		if (placed > 0) {
			bay.setDirty();
			tell(level, Component.translatable("rover.intersolarsystem.bay.unloaded", placed));
		}
		return placed;
	}

	private static void tell(ServerLevel any, Component message) {
		ServerLevel interior = any.getServer().getLevel(ShipDimensions.INTERIOR);
		if (interior != null) {
			interior.players().forEach(p -> p.sendSystemMessage(message));
		}
	}
}
