package hu.kriwdi.intersolarsystem.ship;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

import hu.kriwdi.intersolarsystem.content.ShipMachineBlock;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;

/** The panels of the power distribution panel and the water recycler. */
public final class ShipLifePanels {
	static final String[] CHANNEL = {"engine", "shield", "life", "lab"};

	private ShipLifePanels() {
	}

	private static Component t(String key, Object... args) {
		return Component.translatable("panel.intersolarsystem.power." + key, args);
	}

	/** The power panel: the reactor's output, the four shares as bars and +/- buttons for each. */
	public static void power(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		ShipLife life = ShipLife.get(server);
		ShipState state = ShipStateAccess.get(server);
		int budget = ShipLife.budget(server);
		int used = life.used();
		ConsolePanel panel = ConsolePanel.of(t("title"))
				.sub(t("sub", budget, state.condition(ShipSubsystem.FUEL_ENERGY), used));
		if (used > budget) {
			panel.line(Tone.BAD, t("overdrawn", used, budget));
		} else {
			panel.line(Tone.HINT, t("free", budget - used));
		}
		panel.gap();
		String[] icons = {"intersolarsystem:lander_engine", "intersolarsystem:radiation_shielding",
				"intersolarsystem:air_filter", "minecraft:brewing_stand"};
		for (int c = 0; c < ShipLife.CHANNELS; c++) {
			panel.bar(t("channel." + CHANNEL[c], life.share(c)), life.share(c), ShipLife.MAX_SHARE, icons[c]);
		}
		panel.gap();
		panel.line(Tone.INFO, t("effect.engine", Math.round(ShipLife.pace(server) * 100)));
		panel.line(Tone.INFO, t("effect.shield", Math.round(ShipLife.shieldFactor(server) * 100)));
		panel.line(Tone.INFO, t("effect.life", Math.round(ShipLife.lifeFactor(server) * 100)));
		panel.line(Tone.INFO, t("effect.lab", Math.round(ShipLife.labFactor(server) * 100)));
		if (life.share(ShipLife.ENGINE) > ShipLife.DEFAULT_SHARES[ShipLife.ENGINE]) {
			panel.line(Tone.WARN, t("engine_wear"));
		}
		for (int c = 0; c < ShipLife.CHANNELS; c++) {
			int channel = c;
			panel.button(t("plus", t("short." + CHANNEL[c])), () -> change(player, channel, 1));
			panel.button(t("minus", t("short." + CHANNEL[c])), () -> change(player, channel, -1));
		}
		panel.open(player);
	}

	private static void change(ServerPlayer player, int channel, int delta) {
		MinecraftServer server = player.level().getServer();
		if (!player.level().dimension().equals(ShipDimensions.INTERIOR)) {
			return;
		}
		if (ShipLife.get(server).shift(server, channel, delta)) {
			player.level().playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS,
					0.6F, delta > 0 ? 1.3F : 0.9F);
		} else {
			player.sendOverlayMessage(t(delta > 0 ? "no_power" : "at_zero"));
		}
		power(player);
	}

	/** The recycler's panel: the cabin air, the water tank, filters, membrane and the plants aboard. */
	public static void life(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		ServerLevel interior = server.getLevel(ShipDimensions.INTERIOR);
		ShipLife life = ShipLife.get(server);
		ShipInteriorLayout layout = ShipInteriorLayout.capsule();
		ConsolePanel panel = ConsolePanel.of(Component.translatable("panel.intersolarsystem.life.title"))
				.sub(Component.translatable("panel.intersolarsystem.life.sub"));
		int co2 = life.co2();
		Tone air = co2 > 10000 ? Tone.BAD : co2 > 5000 ? Tone.WARN : Tone.GOOD;
		panel.line(air, Component.translatable("panel.intersolarsystem.life.co2", co2));
		panel.bar(Component.translatable("panel.intersolarsystem.life.water", life.water() / 100, ShipLife.TANK / 100),
				life.water(), ShipLife.TANK, "intersolarsystem:clean_water_canister");
		if (interior != null) {
			BlockState unit = interior.getBlockState(ShipInteriorBuilder.at(layout.lifeSupport()));
			if (unit.getBlock() instanceof ShipMachineBlock m) {
				panel.bar(Component.translatable("panel.intersolarsystem.life.filters", unit.getValue(ShipMachineBlock.LEVEL),
						m.max(), life.filterPercent()), unit.getValue(ShipMachineBlock.LEVEL), m.max(),
						"intersolarsystem:air_filter");
			}
			BlockState rec = interior.getBlockState(ShipInteriorBuilder.at(layout.recycler()));
			if (rec.getBlock() instanceof ShipMachineBlock m) {
				panel.bar(Component.translatable("panel.intersolarsystem.life.membrane", rec.getValue(ShipMachineBlock.LEVEL),
						m.max(), life.membranePercent()), rec.getValue(ShipMachineBlock.LEVEL), m.max(),
						"intersolarsystem:recycler_membrane");
			}
		}
		panel.line(Tone.INFO, Component.translatable("panel.intersolarsystem.life.plants", ShipLife.plants()));
		panel.gap();
		panel.line(Tone.HINT, Component.translatable("panel.intersolarsystem.life.hint"));
		panel.open(player);
	}
}
