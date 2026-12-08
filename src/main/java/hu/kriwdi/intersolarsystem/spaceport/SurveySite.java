package hu.kriwdi.intersolarsystem.spaceport;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import hu.kriwdi.intersolarsystem.space.MarsSites;
import hu.kriwdi.intersolarsystem.space.MoonSites;
import hu.kriwdi.intersolarsystem.space.SpaceSites;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * A known site on a body, as the research ship's scanner and helm know it: the Apollo landings and the probes on the
 * Moon, the landers and the Ark-2 colony on Mars, the stations and wrecks of the far worlds. {@code ground}: it stands
 * on the surface (the ship can land beside it); the aerostats and floating outposts do not.
 */
public record SurveySite(String key, int x, int z, boolean ground, Component name) {
	public double distance(BlockPos from) {
		double dx = x - from.getX();
		double dz = z - from.getZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	private static SurveySite of(String template, int x, int z, boolean ground) {
		String key = template.replace('/', '.');
		return new SurveySite(key, x, z, ground, Component.translatable("site.intersolarsystem." + key));
	}

	public static List<SurveySite> on(String body) {
		List<SurveySite> out = new ArrayList<>();
		switch (body) {
			case "moon" -> {
				for (MoonSites.Apollo a : MoonSites.APOLLO) {
					out.add(new SurveySite("apollo" + a.mission(), a.x(), a.z(), true,
							Component.translatable("site.intersolarsystem.apollo", a.mission())));
				}
				for (SpaceSites.MoonSite s : SpaceSites.MOON) {
					out.add(of(s.template(), s.x(), s.z(), true));
				}
			}
			case "mars" -> {
				for (MarsSites.Site s : MarsSites.SITES) {
					out.add(of(s.template(), s.x(), s.z(), true));
				}
			}
			default -> Worlds.byBody(body).ifPresent(w -> {
				for (Worlds.Site s : w.sites()) {
					out.add(of(s.template(), w.landX() + s.dx(), w.landZ() + s.dz(), s.height() < 0));
				}
			});
		}
		return out;
	}
}
