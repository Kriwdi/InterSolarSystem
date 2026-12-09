package hu.kriwdi.intersolarsystem.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * A console's screen: the machines and consoles of the mod (spaceport cabinets, the fabricator, the space crane, the
 * hangar, the diagnostic scan, the recycler...) show their status, checklists and progress on a panel in the style of
 * the star map instead of lines of chat. A panel has a title, a subtitle, lines (plain, a checklist item done or open,
 * a progress bar, an item icon) and buttons; a button runs its action on the server, for the player who opened the
 * panel and only for the panel last opened to them.
 *
 * <pre>
 * ConsolePanel.of(title).sub(text).check(ok, text).bar(text, have, need).button(label, () -> ...).open(player);
 * </pre>
 */
public final class ConsolePanel {
	/** Colour of a line. */
	public enum Tone { TEXT, GOOD, WARN, BAD, HINT, HEADER, INFO }

	/** One line. {@code mark}: 0 none, 1 done (✔), 2 open (•). A bar when {@code max} > 0. */
	public record Line(Component text, int tone, int mark, int value, int max, String icon) {
		static final StreamCodec<RegistryFriendlyByteBuf, Line> CODEC = StreamCodec.of((buf, l) -> {
			ComponentSerialization.STREAM_CODEC.encode(buf, l.text());
			ByteBufCodecs.VAR_INT.encode(buf, l.tone());
			ByteBufCodecs.VAR_INT.encode(buf, l.mark());
			ByteBufCodecs.VAR_INT.encode(buf, l.value());
			ByteBufCodecs.VAR_INT.encode(buf, l.max());
			ByteBufCodecs.STRING_UTF8.encode(buf, l.icon());
		}, buf -> new Line(ComponentSerialization.STREAM_CODEC.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
				ByteBufCodecs.STRING_UTF8.decode(buf)));
	}

	/** Server -> client: show a panel. Buttons are numbered in order; {@code primary} draws one green. */
	public record Show(int id, Component title, Component subtitle, List<Line> lines, List<Component> buttons,
			int primary) implements CustomPacketPayload {
		public static final Type<Show> TYPE = new Type<>(ModIds.id("console_panel"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.of((buf, s) -> {
			ByteBufCodecs.VAR_INT.encode(buf, s.id());
			ComponentSerialization.STREAM_CODEC.encode(buf, s.title());
			ComponentSerialization.STREAM_CODEC.encode(buf, s.subtitle());
			Line.CODEC.apply(ByteBufCodecs.list(256)).encode(buf, s.lines());
			ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(8)).encode(buf, s.buttons());
			ByteBufCodecs.VAR_INT.encode(buf, s.primary());
		}, buf -> new Show(ByteBufCodecs.VAR_INT.decode(buf), ComponentSerialization.STREAM_CODEC.decode(buf),
				ComponentSerialization.STREAM_CODEC.decode(buf), Line.CODEC.apply(ByteBufCodecs.list(256)).decode(buf),
				ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(8)).decode(buf),
				ByteBufCodecs.VAR_INT.decode(buf)));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Client -> server: a button of panel {@code id} was pressed. */
	public record Press(int id, int button) implements CustomPacketPayload {
		public static final Type<Press> TYPE = new Type<>(ModIds.id("console_panel_press"));
		public static final StreamCodec<ByteBuf, Press> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Press::id,
				ByteBufCodecs.VAR_INT, Press::button, Press::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private record Open(int id, List<Runnable> actions) {
	}

	/** The panel last opened to each player, with its buttons' actions. */
	private static final Map<UUID, Open> OPEN = new HashMap<>();
	private static int nextId = 1;

	private final Component title;
	private Component subtitle = Component.empty();
	private final List<Line> lines = new ArrayList<>();
	private final List<Component> buttons = new ArrayList<>();
	private final List<Runnable> actions = new ArrayList<>();
	private int primary = -1;

	private ConsolePanel(Component title) {
		this.title = title;
	}

	public static ConsolePanel of(Component title) {
		return new ConsolePanel(title);
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Show.TYPE, Show.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> press(player, payload.id(), payload.button()));
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			OPEN.remove(handler.getPlayer().getUUID());
			hu.kriwdi.intersolarsystem.ship.ShipNavigation.forget(handler.getPlayer().getUUID());
		});
	}

	public ConsolePanel sub(Component text) {
		subtitle = text;
		return this;
	}

	public ConsolePanel line(Tone tone, Component text) {
		lines.add(new Line(text, tone.ordinal(), 0, 0, 0, ""));
		return this;
	}

	public ConsolePanel text(Component text) {
		return line(Tone.TEXT, text);
	}

	public ConsolePanel header(Component text) {
		return line(Tone.HEADER, text);
	}

	/** A checklist item: green with a tick when done, white with a dot while open. */
	public ConsolePanel check(boolean ok, Component text) {
		lines.add(new Line(text, (ok ? Tone.GOOD : Tone.TEXT).ordinal(), ok ? 1 : 2, 0, 0, ""));
		return this;
	}

	/** A progress bar with its label (for example a material: delivered of needed), with the item's icon. */
	public ConsolePanel bar(Component text, int value, int max, String icon) {
		lines.add(new Line(text, (value >= max ? Tone.GOOD : Tone.TEXT).ordinal(), 0, Math.max(0, value),
				Math.max(1, max), icon == null ? "" : icon));
		return this;
	}

	public ConsolePanel bar(Component text, int value, int max) {
		return bar(text, value, max, "");
	}

	/** A line with an item's icon in front (the item's id, e.g. "minecraft:bread"). */
	public ConsolePanel item(Tone tone, Component text, String icon) {
		lines.add(new Line(text, tone.ordinal(), 0, 0, 0, icon == null ? "" : icon));
		return this;
	}

	/** A blank line between groups. */
	public ConsolePanel gap() {
		lines.add(new Line(Component.empty(), Tone.TEXT.ordinal(), 0, 0, 0, ""));
		return this;
	}

	public ConsolePanel button(Component label, Runnable action) {
		buttons.add(label);
		actions.add(action);
		return this;
	}

	/** A button drawn as the panel's main action (green). */
	public ConsolePanel primary(Component label, Runnable action) {
		primary = buttons.size();
		return button(label, action);
	}

	public boolean isEmpty() {
		return lines.isEmpty();
	}

	public void open(ServerPlayer player) {
		int id = nextId++;
		OPEN.put(player.getUUID(), new Open(id, List.copyOf(actions)));
		ServerPlayNetworking.send(player, new Show(id, title, subtitle, List.copyOf(lines), List.copyOf(buttons),
				primary));
	}

	private static void press(ServerPlayer player, int id, int button) {
		Open open = OPEN.get(player.getUUID());
		if (open == null || open.id() != id || button < 0 || button >= open.actions().size()) {
			return;
		}
		OPEN.remove(player.getUUID());
		open.actions().get(button).run();
	}
}
