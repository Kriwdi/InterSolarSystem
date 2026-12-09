package hu.kriwdi.intersolarsystem.survey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ModIds;
import hu.kriwdi.intersolarsystem.progress.ModAdvancements;

/**
 * The resource scanner: hold it up for a second and it sends out a pulse that reads the rock round you, groups what
 * it finds into deposits (veins of the same ore, the deepslate kind counted with it) and lists them: how much, how
 * far, which way, how deep. A deposit can be followed with the guide at the top of the screen, and is marked on the
 * holomap for three days. The survey scanner reaches twice as far, counts exactly, and in signal mode (crouch while
 * scanning) listens for the transponders of lost expeditions instead.
 *
 * <p>Each pulse costs a charge (a battery cell refills it at the crafting table). And the pulse is loud: things that
 * hunt by sound come to see what made it.
 */
public final class Scanner {
	public static final TagKey<Block> TARGETS = TagKey.create(Registries.BLOCK, ModIds.id("scanner_targets"));
	public static final int CHARGE_TICKS = 20;
	public static final int COOLDOWN = 60;
	/** Deposits listed (and the guide buttons: the first six). */
	private static final int LIST = 8;
	private static final int MAX_BLOCKS = 6000;

	private Scanner() {
	}

	/** A deposit: a group of the same resource, how many, its middle, and the block of it nearest the scanner. */
	public record Deposit(String key, Block block, int count, BlockPos centre, BlockPos nearest, double distance) {
	}

	public static class Device extends Item {
		final boolean survey;

		public Device(Properties properties, boolean survey) {
			super(properties);
			this.survey = survey;
		}

		public int range() {
			return survey ? 32 : 16;
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
				if (player instanceof ServerPlayer sp) {
					sp.sendOverlayMessage(Component.translatable("scanner.intersolarsystem.flat")
							.withStyle(ChatFormatting.RED));
				}
				return InteractionResult.FAIL;
			}
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		@Override
		public ItemUseAnimation getUseAnimation(ItemStack stack) {
			return ItemUseAnimation.TOOT_HORN;
		}

		@Override
		public int getUseDuration(ItemStack stack, LivingEntity entity) {
			return 72_000;
		}

		@Override
		public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
			int held = getUseDuration(stack, entity) - remaining;
			if (level instanceof ServerLevel sl && held % 4 == 0 && held <= CHARGE_TICKS) {
				sl.playSound(null, entity.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS,
						0.25F, 0.6F + held / (float) CHARGE_TICKS);
			}
			if (held == CHARGE_TICKS && entity instanceof ServerPlayer player) {
				entity.stopUsingItem();
				pulse(player, stack, this);
			}
		}
	}

	public static boolean carries(Player player) {
		return player.getInventory().contains(s -> s.getItem() instanceof Device);
	}

	/** Whether a block is something the scanner looks for: any ore, and the resources in the scanner tag. */
	public static boolean target(BlockState state) {
		if (state.isAir()) {
			return false;
		}
		if (state.is(TARGETS)) {
			return true;
		}
		return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().endsWith("_ore");
	}

	/** Deepslate and stone kinds of one ore are one resource. */
	static String key(Block block) {
		var id = BuiltInRegistries.BLOCK.getKey(block);
		return id.getNamespace() + ":" + id.getPath().replace("deepslate_", "");
	}

	/** Reads the rock in a ball round a spot; the deposits, nearest first. */
	public static List<Deposit> scan(ServerLevel level, BlockPos centre, int range) {
		List<BlockPos> found = new ArrayList<>();
		int r2 = range * range;
		for (int cx = (centre.getX() - range) >> 4; cx <= (centre.getX() + range) >> 4; cx++) {
			for (int cz = (centre.getZ() - range) >> 4; cz <= (centre.getZ() + range) >> 4; cz++) {
				if (!(level.getChunkSource().getChunkNow(cx, cz) instanceof LevelChunk chunk)) {
					continue;
				}
				LevelChunkSection[] sections = chunk.getSections();
				for (int si = 0; si < sections.length; si++) {
					LevelChunkSection section = sections[si];
					int sy = level.getSectionYFromSectionIndex(si) << 4;
					if (section.hasOnlyAir() || sy + 15 < centre.getY() - range || sy > centre.getY() + range
							|| !section.maybeHas(Scanner::target)) {
						continue;
					}
					for (int y = 0; y < 16; y++) {
						for (int z = 0; z < 16; z++) {
							for (int x = 0; x < 16; x++) {
								int wx = (cx << 4) + x;
								int wy = sy + y;
								int wz = (cz << 4) + z;
								int dx = wx - centre.getX();
								int dy = wy - centre.getY();
								int dz = wz - centre.getZ();
								if (dx * dx + dy * dy + dz * dz > r2) {
									continue;
								}
								if (target(section.getBlockState(x, y, z)) && found.size() < MAX_BLOCKS) {
									found.add(new BlockPos(wx, wy, wz));
								}
							}
						}
					}
				}
			}
		}
		return group(level, found, centre);
	}

	/** Groups found blocks: those of one resource no more than two blocks apart are one deposit. */
	static List<Deposit> group(ServerLevel level, List<BlockPos> found, BlockPos from) {
		int n = found.size();
		int[] parent = new int[n];
		String[] keys = new String[n];
		Map<Long, Integer> at = new HashMap<>();
		for (int i = 0; i < n; i++) {
			parent[i] = i;
			keys[i] = key(level.getBlockState(found.get(i)).getBlock());
			at.put(found.get(i).asLong(), i);
		}
		for (int i = 0; i < n; i++) {
			BlockPos p = found.get(i);
			for (int dx = -2; dx <= 2; dx++) {
				for (int dy = -2; dy <= 2; dy++) {
					for (int dz = -2; dz <= 2; dz++) {
						Integer j = at.get(p.offset(dx, dy, dz).asLong());
						if (j != null && j > i && keys[i].equals(keys[j])) {
							union(parent, i, j);
						}
					}
				}
			}
		}
		Map<Integer, List<BlockPos>> groups = new HashMap<>();
		for (int i = 0; i < n; i++) {
			groups.computeIfAbsent(root(parent, i), k -> new ArrayList<>()).add(found.get(i));
		}
		List<Deposit> out = new ArrayList<>();
		for (Map.Entry<Integer, List<BlockPos>> g : groups.entrySet()) {
			List<BlockPos> blocks = g.getValue();
			long sx = 0;
			long sy = 0;
			long sz = 0;
			BlockPos nearest = blocks.get(0);
			for (BlockPos p : blocks) {
				sx += p.getX();
				sy += p.getY();
				sz += p.getZ();
				if (p.distSqr(from) < nearest.distSqr(from)) {
					nearest = p;
				}
			}
			int c = blocks.size();
			BlockPos centre = new BlockPos((int) (sx / c), (int) (sy / c), (int) (sz / c));
			Block block = level.getBlockState(nearest).getBlock();
			out.add(new Deposit(keys[g.getKey()], block, c, centre, nearest, Math.sqrt(nearest.distSqr(from))));
		}
		out.sort(Comparator.comparingDouble(Deposit::distance));
		return out;
	}

	private static int root(int[] parent, int i) {
		while (parent[i] != i) {
			parent[i] = parent[parent[i]];
			i = parent[i];
		}
		return i;
	}

	private static void union(int[] parent, int a, int b) {
		parent[root(parent, a)] = root(parent, b);
	}

	/** How a basic scanner names an amount. */
	static Component amount(int count, boolean exact) {
		if (exact) {
			return Component.translatable("scanner.intersolarsystem.count", count);
		}
		return Component.translatable(count < 4 ? "scanner.intersolarsystem.trace" : count < 10
				? "scanner.intersolarsystem.vein" : "scanner.intersolarsystem.rich");
	}

	/** Compass point from one spot to another (the keys the Vael directions use too). */
	public static Component point(BlockPos from, BlockPos to) {
		double dx = to.getX() - from.getX();
		double dz = to.getZ() - from.getZ();
		int bearing = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dz))), 360);
		String[] points = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
		return Component.translatable("vael.intersolarsystem.compass." + points[Math.floorMod(Math.round(bearing
				/ 45.0F), 8)]);
	}

	/** Up or down, in words. */
	static Component depth(int dy) {
		if (Math.abs(dy) < 2) {
			return Component.translatable("scanner.intersolarsystem.level");
		}
		return Component.translatable(dy < 0 ? "scanner.intersolarsystem.below" : "scanner.intersolarsystem.above",
				Math.abs(dy));
	}

	public static void pulse(ServerPlayer player, ItemStack stack, Device device) {
		ServerLevel level = player.level();
		player.getCooldowns().addCooldown(stack, COOLDOWN);
		stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
		SurveyMarks.Entry marks = SurveyMarks.of(player);
		marks.scans++;
		ModAdvancements.award(player, "survey/scanner");
		BlockPos from = player.blockPosition();
		ServerPlayNetworking.send(player, new SurveyPayloads.Pulse(player.getX(), player.getY() + 1.0, player.getZ(),
				device.range(), player.isShiftKeyDown() && device.survey));
		level.playSound(null, from, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9F, 1.6F);
		level.playSound(null, from, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 0.7F);
		Charts.chartAround(level, from, Charts.PULSE_RADIUS + (device.survey ? 1 : 0));
		alert(level, player, device.range() * 2);
		if (player.isShiftKeyDown()) {
			if (device.survey) {
				Expeditions.signal(player);
				return;
			}
			player.sendSystemMessage(Component.translatable("scanner.intersolarsystem.no_antenna")
					.withStyle(ChatFormatting.GRAY));
		}
		List<Deposit> deposits = scan(level, from.above(), device.range());
		show(player, deposits, device);
	}

	/** The pulse carries: hunters round about turn toward it (half of them; those already busy stay busy). */
	static void alert(ServerLevel level, ServerPlayer player, int reach) {
		if (player.isCreative()) {
			return;
		}
		int drawn = 0;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(reach))) {
			if (mob instanceof Enemy && mob.getTarget() == null && level.getRandom().nextBoolean()) {
				mob.setTarget(player);
				drawn++;
			}
		}
		if (drawn > 0) {
			player.sendOverlayMessage(Component.translatable("scanner.intersolarsystem.heard")
					.withStyle(ChatFormatting.GOLD));
		}
	}

	static void show(ServerPlayer player, List<Deposit> deposits, Device device) {
		ServerLevel level = player.level();
		BlockPos from = player.blockPosition();
		String world = HoloMap.world(level);
		long now = level.getGameTime();
		ConsolePanel p = ConsolePanel.of(Component.translatable(device.survey ? "scanner.intersolarsystem.title_survey"
				: "scanner.intersolarsystem.title"));
		p.sub(Component.translatable("scanner.intersolarsystem.sub", device.range(), deposits.size()));
		if (deposits.isEmpty()) {
			p.line(ConsolePanel.Tone.HINT, Component.translatable("scanner.intersolarsystem.nothing"));
		}
		int largest = 0;
		for (int i = 0; i < Math.min(LIST, deposits.size()); i++) {
			Deposit d = deposits.get(i);
			largest = Math.max(largest, d.count());
			SurveyMarks.deposit(player, new SurveyMarks.Deposit(world, d.centre().getX(), d.centre().getY(),
					d.centre().getZ(), BuiltInRegistries.BLOCK.getKey(d.block()).toString(), d.count(), now));
			int dist = (int) Math.round(d.distance());
			if (!device.survey) {
				dist = Math.max(5, Math.round(dist / 5.0F) * 5);
			}
			BlockPos to = device.survey ? d.nearest() : d.centre();
			Component text = Component.translatable(device.survey ? "scanner.intersolarsystem.line_exact"
					: "scanner.intersolarsystem.line", i + 1, d.block().getName(), amount(d.count(), device.survey),
					dist, point(from, to), depth(to.getY() - from.getY()));
			ConsolePanel.Tone tone = d.count() >= 10 ? ConsolePanel.Tone.GOOD : d.count() >= 4
					? ConsolePanel.Tone.TEXT : ConsolePanel.Tone.HINT;
			p.item(tone, text, BuiltInRegistries.ITEM.getKey(d.block().asItem()).toString());
			// A glint where the nearest of it is, for those close enough to see.
			if (d.distance() < 20) {
				level.sendParticles(player, ParticleTypes.GLOW, true, true, d.nearest().getX() + 0.5,
						d.nearest().getY() + 0.5, d.nearest().getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
			}
		}
		if (largest >= 16) {
			ModAdvancements.award(player, "survey/rich_vein");
		}
		if (deposits.size() > LIST) {
			p.line(ConsolePanel.Tone.HINT, Component.translatable("scanner.intersolarsystem.more", deposits.size()
					- LIST));
		}
		p.gap();
		p.line(ConsolePanel.Tone.HINT, Component.translatable("scanner.intersolarsystem.charge",
				Math.max(0, player.getMainHandItem().getMaxDamage() - player.getMainHandItem().getDamageValue()
						- 1)));
		if (!device.survey) {
			p.line(ConsolePanel.Tone.HINT, Component.translatable("scanner.intersolarsystem.basic_hint"));
		}
		for (int i = 0; i < Math.min(6, deposits.size()); i++) {
			Deposit d = deposits.get(i);
			int colour = 0xFF000000 | d.block().defaultMapColor().col;
			BlockPos to = device.survey ? d.nearest() : d.centre();
			p.button(Component.translatable("scanner.intersolarsystem.follow", i + 1), () -> track(player, to,
					device.survey, colour, d.block().getName(), 2400));
		}
		if (HoloMap.carries(player)) {
			p.button(Component.translatable("scanner.intersolarsystem.map"), () -> HoloMap.open(player));
		}
		p.open(player);
	}

	/** Puts the guide on a player's screen toward a spot, for {@code ticks}. */
	public static void track(ServerPlayer player, BlockPos to, boolean exact, int colour, Component label, int ticks) {
		ServerPlayNetworking.send(player, new SurveyPayloads.Track(HoloMap.world(player.level()), to.getX(),
				to.getY(), to.getZ(), exact, colour, player.level().getGameTime() + ticks, label));
		player.sendOverlayMessage(Component.translatable("scanner.intersolarsystem.following", label)
				.withStyle(ChatFormatting.AQUA));
	}

}
