package hu.kriwdi.intersolarsystem.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import hu.kriwdi.intersolarsystem.space.DeepSystems;

/**
 * The deep field's names come from the server's seed ({@link DeepSystems}): this puts them over the language table,
 * so {@code body.intersolarsystem.deep_N} (the world) and {@code sky.intersolarsystem.target.deep_N} (its star) read
 * the seed's names wherever they are shown. A resource reload swaps the language: the overlay goes back on top at the
 * next tick.
 */
public final class DeepNames {
	private static volatile Map<String, String> names = Map.of();

	private DeepNames() {
	}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(DeepSystems.Sync.TYPE, (payload, context) -> context.client()
				.execute(() -> {
					DeepSystems.accept(payload.data());
					update(DeepSystems.all());
				}));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!names.isEmpty() && !(Language.getInstance() instanceof Overlay)) {
				Language.inject(new Overlay(Language.getInstance()));
			}
		});
	}

	static void update(List<DeepSystems.System> systems) {
		Map<String, String> m = new HashMap<>();
		for (DeepSystems.System s : systems) {
			m.put("body.intersolarsystem." + s.id(), s.world());
			m.put("sky.intersolarsystem.target." + s.id(), s.star());
			m.put("deep.intersolarsystem.star." + s.id(), s.star());
		}
		names = Map.copyOf(m);
		Language current = Language.getInstance();
		Language.inject(new Overlay(current instanceof Overlay o ? o.base : current));
	}

	private static final class Overlay extends Language {
		private final Language base;

		Overlay(Language base) {
			this.base = base;
		}

		@Override
		public String getOrDefault(String key, String fallback) {
			String n = names.get(key);
			return n != null ? n : base.getOrDefault(key, fallback);
		}

		@Override
		public boolean has(String key) {
			return names.containsKey(key) || base.has(key);
		}

		@Override
		public boolean isDefaultRightToLeft() {
			return base.isDefaultRightToLeft();
		}

		@Override
		public FormattedCharSequence getVisualOrder(FormattedText text) {
			return base.getVisualOrder(text);
		}
	}
}
