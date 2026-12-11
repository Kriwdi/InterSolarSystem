package hu.kriwdi.intersolarsystem.space;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.content.ModSounds;

import hu.kriwdi.intersolarsystem.content.ModArmor;
import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.ship.ShipDimensions;
import hu.kriwdi.intersolarsystem.ship.ShipState;
import hu.kriwdi.intersolarsystem.ship.ShipStateAccess;
import hu.kriwdi.intersolarsystem.ship.ShipSubsystem;

/**
 * What space does to a player, every server tick: microgravity in orbit (and in the ship when its stabiliser fails),
 * vacuum without a sealed, filled suit, oxygen use, and refilling inside the ship.
 */
public final class SpaceEnvironment {
	/** Weightless: the floating (handholds, drift, the manoeuvring unit) is done client-side, see ZeroGravity. */
	public static final double ORBIT_GRAVITY_FACTOR = -1.0;
	/** One sixth of Earth's gravity. */
	public static final double MOON_GRAVITY_FACTOR = -0.83;
	public static final int MOON_SIZE = 5500;
	/** Mars: 38% of Earth's gravity, 10 600 blocks round. */
	public static final double MARS_GRAVITY_FACTOR = -0.62;
	public static final double FAILED_STABILISER_GRAVITY_FACTOR = -0.6;
	public static final int STABILISER_FAILURE = 20;
	public static final int LIFE_SUPPORT_MINIMUM = 20;
	/** Width of the Earth (the overworld border) in blocks. */
	public static final double EARTH_SIZE = 20_000.0;
	private static final Identifier GRAVITY_ID = ModIds.id("microgravity");
	private static final Identifier FALL_ID = ModIds.id("microgravity_fall");

	private SpaceEnvironment() {
	}

	/**
	 * How much lighter than on Earth things fall in a dimension: 1 on Earth, 0.17 on the Moon, 0 in orbit (used by
	 * the rovers; players get the same factor as an attribute modifier).
	 */
	public static double gravityScale(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
		var far = Worlds.byDimension(dimension);
		double factor = dimension.equals(ShipDimensions.ORBIT) ? ORBIT_GRAVITY_FACTOR
				: far.isPresent() ? far.get().gravity()
				: dimension.equals(ShipDimensions.MOON) ? MOON_GRAVITY_FACTOR
				: dimension.equals(ShipDimensions.MARS) ? MARS_GRAVITY_FACTOR : 0.0;
		return 1.0 + factor;
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(SpaceEnvironment::tick);
		VacuumBreathing.register();
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			// The Moon is 5500 blocks across (scaled against the 20 000-block Earth).
			ServerLevel moon = server.getLevel(ShipDimensions.MOON);
			if (moon != null) {
				moon.getWorldBorder().setSize(MOON_SIZE);
			}
			ServerLevel mars = server.getLevel(ShipDimensions.MARS);
			if (mars != null) {
				mars.getWorldBorder().setSize(hu.kriwdi.intersolarsystem.worldgen.MarsSurfaceFeature.SIZE);
			}
			Worlds.setBorders(server);
			// The Earth is 20 000 blocks across. Only a border still at the vanilla default is changed, so a size an
			// admin set on purpose stays.
			var earthBorder = server.overworld().getWorldBorder();
			if (earthBorder.getSize() > EARTH_SIZE * 2) {
				earthBorder.setCenter(0.0, 0.0);
				earthBorder.setSize(EARTH_SIZE);
			}
		});
	}

	/** Worlds without air to breathe: the orbit, the Moon, Mars (six millibars of CO2) and most of the far worlds. */
	public static boolean airless(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) {
		if (dim.equals(ShipDimensions.ORBIT) || dim.equals(ShipDimensions.MOON) || dim.equals(ShipDimensions.MARS)) {
			return true;
		}
		var far = Worlds.byDimension(dim);
		return far.isPresent() && !Worlds.breathable(far.get());
	}

	private static void tick(MinecraftServer server) {
		ShipState ship = ShipStateAccess.get(server);
		long now = server.overworld().getGameTime();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			boolean orbit = player.level().dimension().equals(ShipDimensions.ORBIT);
			boolean moon = player.level().dimension().equals(ShipDimensions.MOON);
			boolean mars = player.level().dimension().equals(ShipDimensions.MARS);
			boolean interior = player.level().dimension().equals(ShipDimensions.INTERIOR);
			var far = Worlds.byDimension(player.level().dimension());
			double gravity = orbit ? ORBIT_GRAVITY_FACTOR
					: far.isPresent() ? far.get().gravity()
					: moon ? MOON_GRAVITY_FACTOR
					: mars ? MARS_GRAVITY_FACTOR
					: interior && ship.condition(ShipSubsystem.STABILIZER) < STABILISER_FAILURE
							? FAILED_STABILISER_GRAVITY_FACTOR : 0.0;
			if (far.isPresent() && far.get().zeroG() && hu.kriwdi.intersolarsystem.ruins.ElderVaults.inside(player)) {
				gravity = 0.0;
			}
			setModifier(player, Attributes.GRAVITY, GRAVITY_ID, gravity, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
			setModifier(player, Attributes.SAFE_FALL_DISTANCE, FALL_ID, gravity != 0.0 ? 256.0 : 0.0,
					AttributeModifier.Operation.ADD_VALUE);
			if (player.isCreative() || player.isSpectator()) {
				continue;
			}
			if ((far.isPresent() && Worlds.breathable(far.get()))
					|| (mars && hu.kriwdi.intersolarsystem.spaceport.Terraforming.breathable(server))) {
				VacuumBreathing.breatheAir(player, now);
			} else if ((orbit || moon || mars || far.isPresent())
					&& hu.kriwdi.intersolarsystem.habitat.Habitats.pressurized(player.level(), player.blockPosition())) {
				// Inside a pressurised habitat: air to breathe, and the generator tops up the suit.
				VacuumBreathing.breatheAir(player, now);
				if (now % 5 == 0) {
					refill(player);
				}
			} else if (orbit || moon || mars || far.isPresent()) {
				// Mars has air, but six millibars of carbon dioxide: as good as none.
				VacuumBreathing.breathe(player, now);
				far.ifPresent(w -> PlanetHazards.tick(player, w, now));
			} else {
				VacuumBreathing.breatheAir(player, now);
				if (interior && ship.condition(ShipSubsystem.LIFE_SUPPORT) >= LIFE_SUPPORT_MINIMUM && now % 5 == 0) {
					refill(player);
				}
			}
		}
	}

	private static void refill(ServerPlayer player) {
		ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
		if (suit.getItem() == ModItems.SPACE_SUIT && suit.getDamageValue() > 0) {
			suit.setDamageValue(Math.max(0, suit.getDamageValue() - 6));
		}
	}

	private static void setModifier(ServerPlayer player, Holder<Attribute> attribute, Identifier id, double amount,
			AttributeModifier.Operation operation) {
		AttributeInstance instance = player.getAttribute(attribute);
		if (instance == null) {
			return;
		}
		if (amount == 0.0) {
			if (instance.hasModifier(id)) {
				instance.removeModifier(id);
			}
		} else {
			AttributeModifier current = instance.getModifier(id);
			if (current == null || current.amount() != amount) {
				instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
			}
		}
	}
}
