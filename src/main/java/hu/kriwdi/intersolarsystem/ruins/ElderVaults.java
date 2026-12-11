package hu.kriwdi.intersolarsystem.ruins;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;
import hu.kriwdi.intersolarsystem.space.Worlds;

/**
 * The Elders' vaults: two halls on comets at the Sun's edge (tools/worldgen/elder_vaults.py), older than the Vael. Each
 * has three locks round a sealed core:
 *
 * <ul>
 * <li>light (west wall): nine lamps; touching one flips it and its neighbours (in the Oort vault, the diagonals too);
 * all lit opens the lock. The start is scrambled by presses from the solved state, so it can always be solved;</li>
 * <li>sound (east wall): the bell sings a tune on the four chimes, the visitor plays it back; a wrong note shrieks
 * (and hurts) and the tune starts again. Five notes in the Kuiper vault, seven in the Oort;</li>
 * <li>weight (the lodestone in the middle): masses at given arm lengths go on the left or the right arm, one by one,
 * until the beam is level. A tipped beam throws the visitor about.</li>
 * </ul>
 *
 * When all three are open, the crying-obsidian door falls away. Inside the hall the Elders' floor still pulls (Earth's
 * weight, though the comet has none), and its stone does not yield to tools.
 */
public final class ElderVaults extends SavedData {
	/** One vault: where it hangs ({@link Worlds.Site} in Worlds.KUIPER / OORT) and how hard its locks are. */
	public record Vault(String id, Worlds.World world, int dx, int dz, int height, int tune, int masses, boolean diagonal) {
		public String template() {
			return id + "/elder_vault";
		}

		public BlockPos origin() {
			return new BlockPos(world.landX() + dx, height, world.landZ() + dz);
		}

		public Worlds.Site site() {
			return new Worlds.Site(template(), dx, dz, height);
		}
	}

	public static final Vault KUIPER = new Vault("kuiper", Worlds.KUIPER, 180, -140, 110, 5, 5, false);
	public static final Vault OORT = new Vault("oort", Worlds.OORT, -200, 160, 110, 7, 7, true);
	public static final List<Vault> ALL = List.of(KUIPER, OORT);

	public static final int LIGHT = 0;
	public static final int SOUND = 1;
	public static final int WEIGHT = 2;
	/** The chimes in the east wall (x 16, y 2), left to right as seen from the room. */
	static final int[] CHIME_Z = {3, 1, -1, -3};
	static final float[] CHIME_PITCH = {0.5F, 0.7F, 0.94F, 1.26F};
	static final BlockPos BELL = new BlockPos(13, 1, 0);
	static final BlockPos LODESTONE = new BlockPos(0, 2, 3);

	/** State of one vault. */
	static final class State {
		boolean init;
		int lights;
		int[] tune = new int[0];
		int heard;
		int[] mass = new int[0];
		int[] arm = new int[0];
		/** -1 left, +1 right, 0 not placed yet. */
		int[] side = new int[0];
		int solved;
		boolean open;
		final Set<UUID> visited = new HashSet<>();
		/** Ticks until the next note of a tune being sung, and which note. */
		transient int singing = -1;
		transient int singDelay;
	}

	public static final Codec<ElderVaults> CODEC = CompoundTag.CODEC.xmap(ElderVaults::load, ElderVaults::save);
	public static final SavedDataType<ElderVaults> TYPE = new SavedDataType<>(ModIds.id("elder_vaults"),
			ElderVaults::new, CODEC, null);

	private final State[] states = {new State(), new State()};

	public static ElderVaults get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	static State state(MinecraftServer server, Vault v) {
		return get(server).states[ALL.indexOf(v)];
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.isClientSide()) {
				Vault v = at(level, hit.getBlockPos());
				return v != null && isLock(v, hit.getBlockPos()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
			}
			Vault v = at(level, hit.getBlockPos());
			if (v == null || !(player instanceof ServerPlayer sp)) {
				return InteractionResult.PASS;
			}
			return use(sp, (ServerLevel) level, v, hit.getBlockPos().subtract(v.origin()))
					? InteractionResult.SUCCESS : InteractionResult.PASS;
		});
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) ->
				player.isCreative() || at(level, pos) == null);
		ServerTickEvents.END_SERVER_TICK.register(ElderVaults::tick);
	}

	/** The vault whose hall holds a position, if any. */
	public static Vault at(Level level, BlockPos pos) {
		for (Vault v : ALL) {
			if (level.dimension().equals(v.world.dimension())) {
				BlockPos o = pos.subtract(v.origin());
				if (Math.abs(o.getX()) <= 16 && Math.abs(o.getZ()) <= 16 && o.getY() >= 0 && o.getY() <= 10) {
					return v;
				}
			}
		}
		return null;
	}

	/** Inside a vault's hall the Elders' floor still pulls (SpaceEnvironment). */
	public static boolean inside(Player player) {
		Vault v = at(player.level(), player.blockPosition());
		if (v == null) {
			return false;
		}
		BlockPos o = player.blockPosition().subtract(v.origin());
		return Math.abs(o.getX()) <= 15 && Math.abs(o.getZ()) <= 15;
	}

	static boolean isLock(Vault v, BlockPos pos) {
		BlockPos o = pos.subtract(v.origin());
		return lamp(o) >= 0 || chime(o) >= 0 || o.equals(BELL) || o.equals(LODESTONE);
	}

	static int lamp(BlockPos o) {
		if (o.getX() != -16 || o.getY() < 2 || o.getY() > 4 || Math.abs(o.getZ()) > 1) {
			return -1;
		}
		return (o.getY() - 2) * 3 + (o.getZ() + 1);
	}

	static int chime(BlockPos o) {
		if (o.getX() != 16 || o.getY() != 2) {
			return -1;
		}
		for (int i = 0; i < CHIME_Z.length; i++) {
			if (CHIME_Z[i] == o.getZ()) {
				return i;
			}
		}
		return -1;
	}

	// ---------------------------------------------------------------- setting the locks
	static void ensure(ServerLevel level, Vault v) {
		State s = state(level.getServer(), v);
		if (s.init) {
			return;
		}
		RandomSource r = level.getRandom();
		s.lights = 0x1FF;
		int presses = v.diagonal ? 6 + r.nextInt(3) : 5 + r.nextInt(3);
		do {
			for (int i = 0; i < presses; i++) {
				s.lights = press(s.lights, r.nextInt(9), v.diagonal);
			}
		} while (s.lights == 0x1FF);
		s.tune = new int[v.tune];
		for (int i = 0; i < v.tune; i++) {
			int n;
			do {
				n = r.nextInt(4);
			} while (i > 0 && n == s.tune[i - 1] && r.nextInt(3) > 0);
			s.tune[i] = n;
		}
		balance(s, v.masses, r);
		s.init = true;
		get(level.getServer()).setDirty();
		paint(level, v);
	}

	/** Lights Out: a press flips the lamp and its neighbours (rows of three, y up; diagonals too when asked). */
	static int press(int lights, int i, boolean diagonal) {
		int row = i / 3;
		int col = i % 3;
		for (int dr = -1; dr <= 1; dr++) {
			for (int dc = -1; dc <= 1; dc++) {
				boolean cross = dr == 0 || dc == 0;
				if (!cross && !diagonal) {
					continue;
				}
				int rr = row + dr;
				int cc = col + dc;
				if (rr >= 0 && rr < 3 && cc >= 0 && cc < 3) {
					lights ^= 1 << (rr * 3 + cc);
				}
			}
		}
		return lights;
	}

	/**
	 * A balance that can be levelled: masses and arms drawn at random, sides chosen in secret, and the last mass sized
	 * to level the secret solution (there may be others).
	 */
	static void balance(State s, int n, RandomSource r) {
		for (int attempt = 0; attempt < 200; attempt++) {
			int[] m = new int[n];
			int[] a = new int[n];
			int torque = 0;
			for (int i = 0; i < n - 1; i++) {
				m[i] = 1 + r.nextInt(9);
				a[i] = 1 + r.nextInt(4);
				torque += (r.nextBoolean() ? 1 : -1) * m[i] * a[i];
			}
			int need = Math.abs(torque);
			if (need == 0) {
				continue;
			}
			for (int arm = 4; arm >= 1; arm--) {
				if (need % arm == 0 && need / arm <= 12) {
					m[n - 1] = need / arm;
					a[n - 1] = arm;
					s.mass = m;
					s.arm = a;
					s.side = new int[n];
					return;
				}
			}
		}
		// Never seen, but always solvable: pairs of equal masses.
		s.mass = new int[n];
		s.arm = new int[n];
		for (int i = 0; i < n; i++) {
			s.mass[i] = 2 + i / 2;
			s.arm[i] = 1 + (i / 2) % 4;
		}
		if (n % 2 == 1) {
			s.mass[n - 1] = 0;
		}
		s.side = new int[n];
	}

	static int torque(State s) {
		int t = 0;
		for (int i = 0; i < s.mass.length; i++) {
			t += s.side[i] * s.mass[i] * s.arm[i];
		}
		return t;
	}

	static net.minecraft.world.level.block.state.BlockState bulb() {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				net.minecraft.resources.Identifier.withDefaultNamespace("waxed_copper_bulb")).defaultBlockState();
	}

	/** Puts the lamps and the lock lights in the world as the state says. */
	static void paint(ServerLevel level, Vault v) {
		State s = state(level.getServer(), v);
		BlockPos o = v.origin();
		for (int i = 0; i < 9; i++) {
			BlockPos p = o.offset(-16, 2 + i / 3, i % 3 - 1);
			level.setBlock(p, bulb().setValue(BlockStateProperties.LIT,
					(s.lights & (1 << i)) != 0), Block.UPDATE_CLIENTS);
		}
		for (int k = 0; k < 3; k++) {
			level.setBlock(o.offset(-2 + k * 2, 5, -8), bulb()
					.setValue(BlockStateProperties.LIT, (s.solved & (1 << k)) != 0), Block.UPDATE_CLIENTS);
		}
		if (s.open) {
			for (int x = -1; x <= 1; x++) {
				for (int y = 1; y <= 3; y++) {
					level.setBlock(o.offset(x, y, -8), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	// ---------------------------------------------------------------- touching the locks
	static boolean use(ServerPlayer player, ServerLevel level, Vault v, BlockPos o) {
		if (!isLock(v, v.origin().offset(o))) {
			return false;
		}
		ensure(level, v);
		State s = state(level.getServer(), v);
		if (s.visited.add(player.getUUID())) {
			get(level.getServer()).setDirty();
			ModAdvancements.award(player, "survey/elder_found");
			player.sendSystemMessage(Component.translatable("elder.intersolarsystem.found." + v.id)
					.withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		int lamp = lamp(o);
		if (lamp >= 0) {
			if ((s.solved & (1 << LIGHT)) != 0) {
				return true;
			}
			s.lights = press(s.lights, lamp, v.diagonal);
			level.playSound(null, v.origin().offset(o), SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.8F,
					0.8F + lamp * 0.05F);
			if (s.lights == 0x1FF) {
				solve(player, level, v, LIGHT);
			}
			get(level.getServer()).setDirty();
			paint(level, v);
			return true;
		}
		if (o.equals(BELL)) {
			if ((s.solved & (1 << SOUND)) == 0 && s.singing < 0) {
				level.playSound(null, v.origin().offset(o), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0F, 0.6F);
				s.heard = 0;
				s.singing = 0;
				s.singDelay = 30;
			}
			return true;
		}
		int chime = chime(o);
		if (chime >= 0) {
			ring(level, v, chime);
			if ((s.solved & (1 << SOUND)) != 0 || s.singing >= 0) {
				return true;
			}
			if (s.tune[s.heard] == chime) {
				s.heard++;
				if (s.heard == s.tune.length) {
					s.heard = 0;
					solve(player, level, v, SOUND);
				}
			} else {
				// A wrong note: the hall answers with a shriek that hurts the ears.
				s.heard = 0;
				level.playSound(null, player.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS,
						1.0F, 1.4F);
				player.hurtServer(level, level.damageSources().sonicBoom(player), 2.0F);
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
				player.sendOverlayMessage(Component.translatable("elder.intersolarsystem.sound.wrong"));
			}
			get(level.getServer()).setDirty();
			return true;
		}
		if (o.equals(LODESTONE)) {
			balancePanel(player, level, v);
			return true;
		}
		return false;
	}

	static void ring(ServerLevel level, Vault v, int chime) {
		BlockPos p = v.origin().offset(16, 2, CHIME_Z[chime]);
		SoundEvent sound = chime % 2 == 0 ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.NOTE_BLOCK_CHIME.value();
		level.playSound(null, p, sound, SoundSource.BLOCKS, 2.0F, CHIME_PITCH[chime]);
		level.playSound(null, p, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.2F, CHIME_PITCH[chime]);
		level.sendParticles(ParticleTypes.NOTE, p.getX() - 0.2, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.1, 0.3, 0.3,
				chime / 4.0);
	}

	/** The bell's tune, one note every twelve ticks. */
	private static void tick(MinecraftServer server) {
		ElderVaults data = get(server);
		for (int i = 0; i < ALL.size(); i++) {
			State s = data.states[i];
			if (s.singing < 0) {
				continue;
			}
			if (--s.singDelay > 0) {
				continue;
			}
			ServerLevel level = server.getLevel(ALL.get(i).world.dimension());
			if (level == null || s.singing >= s.tune.length) {
				s.singing = -1;
				continue;
			}
			ring(level, ALL.get(i), s.tune[s.singing]);
			s.singing++;
			s.singDelay = 12;
			if (s.singing >= s.tune.length) {
				s.singing = -1;
			}
		}
	}

	static void balancePanel(ServerPlayer player, ServerLevel level, Vault v) {
		State s = state(level.getServer(), v);
		ConsolePanel p = ConsolePanel.of(Component.translatable("elder.intersolarsystem.weight.title"))
				.sub(Component.translatable("elder.intersolarsystem.weight.sub"));
		if ((s.solved & (1 << WEIGHT)) != 0) {
			p.line(Tone.GOOD, Component.translatable("elder.intersolarsystem.weight.level"));
			p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
			return;
		}
		int next = -1;
		int left = 0;
		int right = 0;
		for (int i = 0; i < s.mass.length; i++) {
			if (s.side[i] == 0 && next < 0) {
				next = i;
			}
			if (s.side[i] < 0) {
				left += s.mass[i] * s.arm[i];
			} else if (s.side[i] > 0) {
				right += s.mass[i] * s.arm[i];
			}
		}
		p.text(Component.translatable("elder.intersolarsystem.weight.rule"));
		for (int i = 0; i < s.mass.length; i++) {
			String where = s.side[i] < 0 ? "left" : s.side[i] > 0 ? "right" : i == next ? "next" : "waiting";
			p.line(i == next ? Tone.INFO : s.side[i] == 0 ? Tone.HINT : Tone.TEXT,
					Component.translatable("elder.intersolarsystem.weight.mass", i + 1, s.mass[i], s.arm[i],
							Component.translatable("elder.intersolarsystem.weight." + where)));
		}
		p.bar(Component.translatable("elder.intersolarsystem.weight.beam", left, right), Math.min(left, right),
				Math.max(1, Math.max(left, right)));
		if (next >= 0) {
			int idx = next;
			p.primary(Component.translatable("elder.intersolarsystem.weight.put_left"), () -> place(player, level, v, idx, -1));
			p.button(Component.translatable("elder.intersolarsystem.weight.put_right"), () -> place(player, level, v, idx, 1));
		}
		p.button(Component.translatable("elder.intersolarsystem.weight.reset"), () -> {
			java.util.Arrays.fill(state(level.getServer(), v).side, 0);
			get(level.getServer()).setDirty();
			balancePanel(player, level, v);
		});
		p.button(Component.translatable("panel.intersolarsystem.close"), () -> {}).open(player);
	}

	static void place(ServerPlayer player, ServerLevel level, Vault v, int i, int side) {
		State s = state(level.getServer(), v);
		if (i >= s.side.length || s.side[i] != 0 || (s.solved & (1 << WEIGHT)) != 0) {
			return;
		}
		s.side[i] = side;
		get(level.getServer()).setDirty();
		level.playSound(null, v.origin().offset(LODESTONE), SoundEvents.HEAVY_CORE_PLACE, SoundSource.BLOCKS, 1.0F,
				0.6F + s.mass[i] * 0.05F);
		boolean all = true;
		for (int k : s.side) {
			all &= k != 0;
		}
		if (all) {
			if (torque(s) == 0) {
				solve(player, level, v, WEIGHT);
				player.closeContainer();
				return;
			}
			// The beam tips: the hall's pull swings with it, and everyone in it is thrown towards the heavy side.
			int t = torque(s);
			java.util.Arrays.fill(s.side, 0);
			level.playSound(null, v.origin().offset(LODESTONE), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.0F, 0.5F);
			for (ServerPlayer near : level.players()) {
				if (near.blockPosition().closerThan(v.origin(), 20)) {
					near.setDeltaMovement(near.getDeltaMovement().add(Math.signum(t) * 1.2, 0.5, 0));
					near.needsSync = true;
					near.sendOverlayMessage(Component.translatable("elder.intersolarsystem.weight.tipped",
							Math.abs(t)));
				}
			}
		}
		balancePanel(player, level, v);
	}

	static void solve(ServerPlayer player, ServerLevel level, Vault v, int lock) {
		State s = state(level.getServer(), v);
		if ((s.solved & (1 << lock)) != 0) {
			return;
		}
		s.solved |= 1 << lock;
		String key = lock == LIGHT ? "light" : lock == SOUND ? "sound" : "weight";
		level.playSound(null, v.origin().offset(0, 5, -8), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
		for (ServerPlayer near : level.players()) {
			if (near.blockPosition().closerThan(v.origin(), 40)) {
				ModAdvancements.award(near, "survey/elder_" + key);
				near.sendSystemMessage(Component.translatable("elder.intersolarsystem.solved." + key)
						.withStyle(ChatFormatting.AQUA));
			}
		}
		if (s.solved == 7 && !s.open) {
			s.open = true;
			BlockPos door = v.origin().offset(0, 2, -8);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, door.getX() + 0.5, door.getY(), door.getZ() + 0.5, 120,
					1.2, 1.2, 0.3, 0.1);
			level.playSound(null, door, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 0.8F);
			MinecraftServer server = level.getServer();
			hu.kriwdi.intersolarsystem.progress.ShipLog.record(server, "elder_vault",
					"@elder.intersolarsystem.name." + v.id);
			boolean both = true;
			for (State other : get(server).states) {
				both &= other.open;
			}
			for (ServerPlayer near : level.players()) {
				if (near.blockPosition().closerThan(v.origin(), 40)) {
					ModAdvancements.award(near, "survey/elder_vault");
					if (both) {
						ModAdvancements.award(near, "survey/elder_both");
					}
					hu.kriwdi.intersolarsystem.vael.VaelStanding.change(near, 15, "elder");
					ServerPlayNetworking.send(near, new hu.kriwdi.intersolarsystem.lore.LoreOpenPayload("terminal",
							"elder_" + v.id));
				}
			}
		}
		get(level.getServer()).setDirty();
		paint(level, v);
	}

	// ---------------------------------------------------------------- testing
	/** Solves a lock the honest way, from the state (smoke test): returns whether it ended up open. */
	public static boolean testSolve(ServerLevel level, Vault v, int lock) {
		ensure(level, v);
		State s = state(level.getServer(), v);
		switch (lock) {
			case LIGHT -> {
				// Gaussian elimination is overkill for nine lamps: try every press pattern.
				for (int mask = 0; mask < 512; mask++) {
					int l = s.lights;
					for (int i = 0; i < 9; i++) {
						if ((mask & (1 << i)) != 0) {
							l = press(l, i, v.diagonal);
						}
					}
					if (l == 0x1FF) {
						s.lights = l;
						break;
					}
				}
				if (s.lights == 0x1FF) {
					s.solved |= 1 << LIGHT;
				}
			}
			case SOUND -> s.solved |= 1 << SOUND;
			case WEIGHT -> {
				int n = s.mass.length;
				for (int mask = 0; mask < (1 << n); mask++) {
					for (int i = 0; i < n; i++) {
						s.side[i] = (mask & (1 << i)) != 0 ? 1 : -1;
					}
					if (torque(s) == 0) {
						s.solved |= 1 << WEIGHT;
						break;
					}
				}
			}
			default -> {
			}
		}
		if (s.solved == 7) {
			s.open = true;
		}
		get(level.getServer()).setDirty();
		paint(level, v);
		return (s.solved & (1 << lock)) != 0;
	}

	public static boolean open(MinecraftServer server, Vault v) {
		return state(server, v).open;
	}

	// ---------------------------------------------------------------- saving
	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		for (int i = 0; i < ALL.size(); i++) {
			State s = states[i];
			CompoundTag c = new CompoundTag();
			c.putBoolean("init", s.init);
			c.putInt("lights", s.lights);
			c.put("tune", new IntArrayTag(s.tune));
			c.putInt("heard", s.heard);
			c.put("mass", new IntArrayTag(s.mass));
			c.put("arm", new IntArrayTag(s.arm));
			c.put("side", new IntArrayTag(s.side));
			c.putInt("solved", s.solved);
			c.putBoolean("open", s.open);
			List<String> ids = new ArrayList<>();
			s.visited.forEach(u -> ids.add(u.toString()));
			c.putString("visited", String.join(",", ids));
			t.put(ALL.get(i).id, c);
		}
		return t;
	}

	private static ElderVaults load(CompoundTag t) {
		ElderVaults e = new ElderVaults();
		for (int i = 0; i < ALL.size(); i++) {
			CompoundTag c = t.getCompoundOrEmpty(ALL.get(i).id);
			State s = e.states[i];
			s.init = c.getBooleanOr("init", false);
			s.lights = c.getIntOr("lights", 0);
			s.tune = c.getIntArray("tune").orElse(new int[0]);
			s.heard = c.getIntOr("heard", 0);
			s.mass = c.getIntArray("mass").orElse(new int[0]);
			s.arm = c.getIntArray("arm").orElse(new int[0]);
			s.side = c.getIntArray("side").orElse(new int[0]);
			s.solved = c.getIntOr("solved", 0);
			s.open = c.getBooleanOr("open", false);
			for (String id : c.getStringOr("visited", "").split(",")) {
				if (!id.isEmpty()) {
					try {
						s.visited.add(UUID.fromString(id));
					} catch (IllegalArgumentException ex) {
						// skip
					}
				}
			}
			if (s.init && (s.mass.length != s.side.length || s.tune.length == 0)) {
				s.init = false;
			}
		}
		return e;
	}
}
