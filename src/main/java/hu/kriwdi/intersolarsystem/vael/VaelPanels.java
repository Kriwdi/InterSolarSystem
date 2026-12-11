package hu.kriwdi.intersolarsystem.vael;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import hu.kriwdi.intersolarsystem.content.ModItems;
import hu.kriwdi.intersolarsystem.content.OuterBlocks;
import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;
import hu.kriwdi.intersolarsystem.creature.Vael;
import hu.kriwdi.intersolarsystem.vael.VaelStanding.Tier;

/**
 * Talking with a Vael: the panel that opens on a right-click. The greeting (in what the player understands of it),
 * the standing and what the next tier brings; trade, talk (and, with an archivist, a lesson), gifts, the day's
 * requests and the long tasks; for an Outcast only the way back, penance.
 */
public final class VaelPanels {
	/** Penance: sixteen chips, or eight flare shards and four cryo pearls. */
	public static final int PENANCE_CHIPS = 16;
	public static final int PENANCE_SHARDS = 8;
	public static final int PENANCE_PEARLS = 4;
	public static final int LESSON_PRICE = 3;
	public static final int CORES = 3;
	/** The collector's parts: four magnets, eight circuits, six titanium plates, two fuel rods. */
	static final Item[] PARTS = {ModItems.RARE_EARTH_MAGNET, ModItems.SALVAGED_CIRCUIT, ModItems.TITANIUM_PLATE,
			ModItems.URANIUM_FUEL_ROD};
	static final int[] PARTS_NEED = {4, 8, 6, 2};
	static final int[] TASK_REP = {30, 40, 60};

	/** A request of the day: so many of an item, for standing and chips. */
	record Request(Item item, int count, int rep) {
		int chips() {
			return rep / 2 + 1;
		}
	}

	static final List<Request> REQUESTS = List.of(new Request(VaelItems.FLARE_SHARD, 8, 5),
			new Request(VaelItems.CRYO_PEARL, 4, 5), new Request(OuterBlocks.DEUTERIUM_ICE.asItem(), 6, 5),
			new Request(OuterBlocks.DIAMOND_HAIL.asItem(), 3, 6), new Request(ModItems.IRIDIUM_INGOT, 3, 6),
			new Request(ModItems.BIOSAMPLE, 2, 6), new Request(ModItems.DATA_TAPE, 1, 6),
			new Request(ModItems.TITANIUM_PLATE, 6, 5), new Request(ModItems.SALVAGED_CIRCUIT, 4, 5),
			new Request(ModItems.CLEAN_WATER_CANISTER, 3, 4), new Request(Items.BREAD, 12, 4),
			new Request(Items.WRITTEN_BOOK, 1, 5), new Request(Items.GLOWSTONE_DUST, 16, 4),
			new Request(Items.COPPER_INGOT, 16, 4), new Request(ModItems.THOLIN_RESIN, 4, 5),
			new Request(ModItems.URANIUM_INGOT, 2, 6));

	private VaelPanels() {
	}

	static Component standing(VaelStanding.Entry e) {
		int next = e.next();
		return next < 0 || e.tier() == Tier.OUTCAST
				? Component.translatable("vael.intersolarsystem.standing.top", e.tier().title(), e.rep())
				: Component.translatable("vael.intersolarsystem.standing", e.tier().title(), e.rep(), next);
	}

	private static Component title(Vael vael) {
		return vael.getDisplayName();
	}

	// ---- the main panel

	public static void main(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		Tier tier = e.tier();
		ConsolePanel p = ConsolePanel.of(title(vael)).sub(standing(e));
		p.text(VaelTongue.say(player, VaelRelations.greeting(e), true));
		p.gap();
		if (tier == Tier.OUTCAST) {
			outcast(vael, player, p, e);
			return;
		}
		int from = switch (tier) {
			case STRANGER -> 0;
			case VISITOR -> VaelStanding.AT[0];
			case GUEST -> VaelStanding.AT[1];
			default -> VaelStanding.AT[2];
		};
		int next = e.next();
		if (next > 0) {
			p.bar(Component.translatable("vael.intersolarsystem.standing.bar", e.rep(), next), e.rep() - from,
					next - from, "intersolarsystem:graviton_chip");
		}
		if (e.rep() < 0) {
			p.line(Tone.WARN, Component.translatable("vael.intersolarsystem.distrusted"));
		}
		p.line(Tone.INFO, Component.translatable("vael.intersolarsystem.tongue.summary", VaelTongue.known(e),
				VaelTongue.WORDS.size(), e.learned().size()));
		p.line(Tone.INFO, Component.translatable("vael.intersolarsystem.today", e.tradeToday,
				VaelStanding.TRADE_CAP, e.giftToday, VaelStanding.GIFT_CAP));
		int pct = Math.round((VaelRelations.priceFactor(e) - 1.0F) * 100.0F);
		p.line(pct > 0 ? Tone.WARN : pct < 0 ? Tone.GOOD : Tone.TEXT, Component.translatable(
				"vael.intersolarsystem.prices", (pct > 0 ? "+" : "") + pct));
		if (tier != Tier.KIN) {
			p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.unlock." + Tier.values()[tier.ordinal()
					+ 1].name().toLowerCase()));
		}
		p.primary(Component.translatable("vael.intersolarsystem.button.trade"), () -> vael.openTrade(player));
		p.button(Component.translatable("vael.intersolarsystem.button.talk"), () -> talk(vael, player));
		p.button(Component.translatable("vael.intersolarsystem.button.gift"), () -> gift(vael, player));
		p.button(Component.translatable("vael.intersolarsystem.button.tasks"), () -> tasks(vael, player, null));
		if (tier == Tier.KIN) {
			p.button(Component.translatable("horizon.intersolarsystem.button"), () -> HorizonExpedition.offer(player));
		}
		p.open(player);
	}

	private static void back(ConsolePanel p, Vael vael, ServerPlayer player) {
		p.button(Component.translatable("vael.intersolarsystem.button.back"), () -> {
			if (vael.isAlive()) {
				main(vael, player);
			}
		});
	}

	// ---- an Outcast: penance

	private static void outcast(Vael vael, ServerPlayer player, ConsolePanel p, VaelStanding.Entry e) {
		p.line(Tone.BAD, Component.translatable("vael.intersolarsystem.outcast"));
		p.line(Tone.TEXT, Component.translatable("vael.intersolarsystem.penance.what", PENANCE_CHIPS,
				PENANCE_SHARDS, PENANCE_PEARLS));
		int chips = count(player, VaelItems.GRAVITON_CHIP);
		int shards = count(player, VaelItems.FLARE_SHARD);
		int pearls = count(player, VaelItems.CRYO_PEARL);
		p.bar(Component.translatable("item.intersolarsystem.graviton_chip"), chips, PENANCE_CHIPS,
				"intersolarsystem:graviton_chip");
		p.bar(Component.translatable("item.intersolarsystem.flare_shard"), shards, PENANCE_SHARDS,
				"intersolarsystem:flare_shard");
		p.bar(Component.translatable("item.intersolarsystem.cryo_pearl"), pearls, PENANCE_PEARLS,
				"intersolarsystem:cryo_pearl");
		if (chips >= PENANCE_CHIPS) {
			p.primary(Component.translatable("vael.intersolarsystem.button.penance_chips"), () -> {
				if (take(player, VaelItems.GRAVITON_CHIP, PENANCE_CHIPS)) {
					penance(vael, player);
				}
			});
		}
		if (shards >= PENANCE_SHARDS && pearls >= PENANCE_PEARLS) {
			p.button(Component.translatable("vael.intersolarsystem.button.penance_goods"), () -> {
				if (count(player, VaelItems.FLARE_SHARD) >= PENANCE_SHARDS
						&& count(player, VaelItems.CRYO_PEARL) >= PENANCE_PEARLS) {
					take(player, VaelItems.FLARE_SHARD, PENANCE_SHARDS);
					take(player, VaelItems.CRYO_PEARL, PENANCE_PEARLS);
					penance(vael, player);
				}
			});
		}
		p.open(player);
	}

	/** Penance done: back to a Stranger, the offences forgiven, the wardens stood down. */
	static void penance(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		e.offences = 0;
		VaelStanding.set(player, 0);
		ServerLevel level = player.level();
		for (Vael w : level.getEntitiesOfClass(Vael.class, player.getBoundingBox().inflate(64), Vael::isWarden)) {
			w.setTarget(null);
		}
		level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 1.2F);
		player.sendSystemMessage(Component.translatable("vael.intersolarsystem.penance.done")
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		ConsolePanel p = ConsolePanel.of(title(vael)).sub(standing(e));
		p.text(VaelTongue.say(player, "penance", true));
		p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.penance.done"));
		back(p, vael, player);
		p.open(player);
	}

	// ---- talk, the greeting in their tongue, lessons

	static void talk(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		RandomSource random = player.getRandom();
		ConsolePanel p = ConsolePanel.of(title(vael)).sub(Component.translatable("vael.intersolarsystem.talk.sub"));
		p.text(VaelTongue.say(player, "role." + vael.roleName(), true));
		int n = e.tier().atLeast(Tier.FRIEND) ? 10 : 8;
		p.text(VaelTongue.say(player, "ambient." + random.nextInt(n), true));
		// The long tasks, as they speak of them.
		String about = switch (e.stage) {
			case 0, 1 -> "task.cores";
			case 2, 3 -> "task.collector";
			case 4, 5 -> "task.ship";
			default -> "task.council";
		};
		p.text(VaelTongue.say(player, about, true));
		p.gap();
		p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.talk.hint", VaelTongue.HEARINGS));
		VaelTongue.Word sha = VaelTongue.WORDS.get("sha");
		VaelTongue.Word ves = VaelTongue.WORDS.get("ves");
		if (!e.done(4) && VaelTongue.knows(e, sha) && VaelTongue.knows(e, ves)) {
			p.primary(Component.translatable("vael.intersolarsystem.button.greet"), () -> {
				VaelStanding.Entry now = VaelStanding.of(player);
				if (!now.done(4)) {
					now.doneToday |= 1 << 4;
					VaelStanding.change(player, 2, "greeting");
				}
				talk(vael, player);
			});
		}
		if (vael.role() == 2 && !e.done(3)) {
			p.button(Component.translatable("vael.intersolarsystem.button.lesson", LESSON_PRICE), () -> lesson(vael,
					player));
		}
		p.button(Component.translatable("vael.intersolarsystem.button.primer"), () -> primer(player));
		back(p, vael, player);
		p.open(player);
	}

	static void lesson(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		ConsolePanel p = ConsolePanel.of(title(vael)).sub(Component.translatable("vael.intersolarsystem.lesson.sub"));
		if (e.done(3)) {
			p.line(Tone.WARN, Component.translatable("vael.intersolarsystem.lesson.tomorrow"));
		} else if (!take(player, VaelItems.GRAVITON_CHIP, LESSON_PRICE)) {
			p.line(Tone.BAD, Component.translatable("vael.intersolarsystem.lesson.price", LESSON_PRICE));
		} else {
			e.doneToday |= 1 << 3;
			p.text(VaelTongue.say(player, "lesson", false));
			List<VaelTongue.Word> taught = VaelTongue.teach(player, 3, player.getRandom());
			if (taught.isEmpty()) {
				p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.lesson.nothing"));
			}
			for (VaelTongue.Word w : taught) {
				p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.primer.word", w.glyphs(), w.id(),
						w.gloss()));
			}
			if (VaelStanding.of(player).learned().size() >= 30) {
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/tongue");
			}
		}
		back(p, vael, player);
		p.open(player);
	}

	/** The primer: every word by grade, what the player can read and what they have half heard. */
	public static void primer(ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		ConsolePanel p = ConsolePanel.of(Component.translatable("item.intersolarsystem.vael_primer")).sub(
				Component.translatable("vael.intersolarsystem.tongue.summary", VaelTongue.known(e),
						VaelTongue.WORDS.size(), e.learned().size()));
		p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.primer.how", e.tier().title(),
				e.tier().understands));
		for (int grade = 1; grade <= 5; grade++) {
			p.header(Component.translatable("vael.intersolarsystem.primer.grade." + grade));
			for (VaelTongue.Word w : VaelTongue.WORDS.values()) {
				if (w.grade() != grade) {
					continue;
				}
				if (VaelTongue.knows(e, w)) {
					p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.primer.word", w.glyphs(), w.id(),
							w.gloss()));
				} else {
					boolean reach = w.grade() <= e.tier().understands + 1;
					p.line(reach ? Tone.TEXT : Tone.HINT, Component.translatable(reach
							? "vael.intersolarsystem.primer.unknown" : "vael.intersolarsystem.primer.locked",
							w.glyphs(), e.heard(w.id()), VaelTongue.HEARINGS));
				}
			}
		}
		p.open(player);
	}

	// ---- gifts

	/** What a gift is worth to the Vael (0: nothing, they make it themselves or do not want it). */
	static int worth(ItemStack stack, Vael vael) {
		Item i = stack.getItem();
		int base;
		String likes;
		if (i == VaelItems.FLARE_SHARD || i == ModItems.IRIDIUM_INGOT || i == OuterBlocks.DIAMOND_HAIL.asItem()) {
			base = i == VaelItems.FLARE_SHARD ? 1 : 2;
			likes = "artificer";
		} else if (i == VaelItems.CRYO_PEARL) {
			base = 2;
			likes = "artificer";
		} else if (i == Items.DIAMOND) {
			base = 3;
			likes = "artificer";
		} else if (i == ModItems.BIOSAMPLE || i == Items.GOLDEN_APPLE || i == Items.CAKE) {
			base = i == ModItems.BIOSAMPLE ? 3 : 4;
			likes = "provisioner";
		} else if (i == Items.APPLE || i == Items.HONEY_BOTTLE || i == Items.SWEET_BERRIES || i == Items.POPPY || i == Items.DANDELION) {
			base = 1;
			likes = "provisioner";
		} else if (i == Items.WRITTEN_BOOK || i == ModItems.DATA_TAPE || i == ModItems.NOTE) {
			base = 3;
			likes = "archivist";
		} else if (i == Items.BOOK || i == Items.MAP || i == Items.FILLED_MAP) {
			base = 1;
			likes = "archivist";
		} else if (i == ModItems.TITANIUM_PLATE || i == ModItems.RARE_EARTH_MAGNET || i == Items.COPPER_INGOT) {
			base = i == ModItems.RARE_EARTH_MAGNET ? 2 : 1;
			likes = "builder";
		} else if (stack.has(DataComponents.JUKEBOX_PLAYABLE)) {
			// Music from Earth: every one of them loves it, the concierges most.
			base = 5;
			likes = "concierge";
		} else if (i == Items.EMERALD || i == Items.GOLD_INGOT || i == Items.AMETHYST_SHARD) {
			base = 1;
			likes = "";
		} else {
			return 0;
		}
		return vael.roleName().equals(likes) ? base * 2 : base;
	}

	static void gift(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		ItemStack held = player.getMainHandItem();
		ConsolePanel p = ConsolePanel.of(title(vael)).sub(Component.translatable("vael.intersolarsystem.gift.sub"));
		if (held.isEmpty()) {
			p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.gift.hold"));
		} else if (e.giftToday >= VaelStanding.GIFT_CAP) {
			p.text(VaelTongue.say(player, "gift.enough", true));
			p.line(Tone.WARN, Component.translatable("vael.intersolarsystem.gift.enough"));
		} else {
			int worth = worth(held, vael);
			if (worth <= 0) {
				p.text(VaelTongue.say(player, "gift.none", true));
				p.line(Tone.WARN, Component.translatable("vael.intersolarsystem.gift.none", held.getHoverName()));
			} else {
				int made = Math.min(worth, VaelStanding.GIFT_CAP - e.giftToday);
				Component name = held.getHoverName();
				held.shrink(1);
				e.giftToday += made;
				VaelStanding.change(player, made, "gift");
				player.level().playSound(null, vael.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
						SoundSource.NEUTRAL, 1.0F, 1.4F);
				((ServerLevel) player.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, vael.getX(), vael.getY()
						+ 2.2, vael.getZ(), 6, 0.3, 0.2, 0.3, 0.0);
				p.text(VaelTongue.say(player, worth >= 4 ? "gift.great" : "gift.ok", true));
				p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.gift.taken", name, made,
						e.giftToday, VaelStanding.GIFT_CAP));
				if (worth > made) {
					p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.gift.capped"));
				}
			}
		}
		p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.gift.likes." + vael.roleName()));
		if (!player.getMainHandItem().isEmpty() && e.giftToday < VaelStanding.GIFT_CAP
				&& worth(player.getMainHandItem(), vael) > 0) {
			p.primary(Component.translatable("vael.intersolarsystem.button.gift_more"), () -> gift(vael, player));
		}
		back(p, vael, player);
		p.open(player);
	}

	// ---- requests and the long tasks

	/** Today's three requests for this player. */
	static List<Request> today(ServerPlayer player) {
		long day = player.level().getServer().overworld().getGameTime() / 24000L;
		RandomSource r = RandomSource.create(day * 7919L ^ player.getUUID().getLeastSignificantBits());
		List<Request> pool = new ArrayList<>(REQUESTS);
		List<Request> out = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			out.add(pool.remove(r.nextInt(pool.size())));
		}
		return out;
	}

	static void tasks(Vael vael, ServerPlayer player, Component note) {
		VaelStanding.Entry e = VaelStanding.of(player);
		ConsolePanel p = ConsolePanel.of(Component.translatable("vael.intersolarsystem.tasks.title")).sub(standing(e));
		if (note != null) {
			p.line(Tone.INFO, note);
			p.gap();
		}
		p.header(Component.translatable("vael.intersolarsystem.requests"));
		List<Request> today = today(player);
		boolean any = false;
		for (int i = 0; i < today.size(); i++) {
			Request r = today.get(i);
			boolean done = e.done(i);
			int have = count(player, r.item());
			String icon = BuiltInRegistries.ITEM.getKey(r.item()).toString();
			if (done) {
				p.check(true, Component.translatable("vael.intersolarsystem.request.done", r.count(),
						new ItemStack(r.item()).getHoverName()));
			} else {
				p.bar(Component.translatable("vael.intersolarsystem.request", r.count(), new ItemStack(r.item())
						.getHoverName(), r.rep(), r.chips()), have, r.count(), icon);
				any |= have >= r.count();
			}
		}
		if (any) {
			p.primary(Component.translatable("vael.intersolarsystem.button.deliver"), () -> deliver(vael, player));
		}
		p.gap();
		longTask(vael, player, p, e);
		back(p, vael, player);
		p.open(player);
	}

	static void deliver(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		List<Request> today = today(player);
		int done = 0;
		for (int i = 0; i < today.size(); i++) {
			Request r = today.get(i);
			if (!e.done(i) && count(player, r.item()) >= r.count()) {
				take(player, r.item(), r.count());
				e.doneToday |= 1 << i;
				give(player, new ItemStack(VaelItems.GRAVITON_CHIP, r.chips()));
				VaelStanding.change(player, r.rep(), "request");
				done++;
			}
		}
		Component note = done > 0 ? VaelTongue.say(player, "request.done", true) : null;
		tasks(vael, player, note);
	}

	private static void longTask(Vael vael, ServerPlayer player, ConsolePanel p, VaelStanding.Entry e) {
		Tier tier = e.tier();
		ServerLevel level = player.level();
		switch (e.stage) {
			case 0, 2, 4 -> {
				int k = e.stage / 2;
				Tier needs = k == 0 ? Tier.VISITOR : k == 1 ? Tier.GUEST : Tier.FRIEND;
				p.header(Component.translatable("vael.intersolarsystem.task." + k));
				p.text(Component.translatable("vael.intersolarsystem.task." + k + ".offer"));
				if (tier.atLeast(needs)) {
					p.button(Component.translatable("vael.intersolarsystem.button.accept"), () -> {
						VaelStanding.Entry now = VaelStanding.of(player);
						if (now.stage == k * 2) {
							now.stage = k * 2 + 1;
							now.progress = 0;
							VaelStanding.touch(player);
						}
						tasks(vael, player, Component.translatable("vael.intersolarsystem.task.accepted"));
					});
				} else {
					p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.task.needs", needs.title()));
				}
			}
			case 1 -> {
				p.header(Component.translatable("vael.intersolarsystem.task.0"));
				p.bar(Component.translatable("vael.intersolarsystem.task.0.bar"), e.progress, CORES,
						"intersolarsystem:data_core");
				p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.task.0.how"));
				if (count(player, VaelTech.DATA_CORE) > 0) {
					p.primary(Component.translatable("vael.intersolarsystem.button.hand_cores"), () -> {
						VaelStanding.Entry now = VaelStanding.of(player);
						while (now.stage == 1 && now.progress < CORES && take(player, VaelTech.DATA_CORE, 1)) {
							now.progress++;
						}
						VaelStanding.touch(player);
						if (now.stage == 1 && now.progress >= CORES) {
							finish(player, 0);
						}
						tasks(vael, player, null);
					});
				}
				p.button(Component.translatable("vael.intersolarsystem.button.directions"), () -> tasks(vael, player,
						nearestWreck(player)));
			}
			case 3 -> {
				p.header(Component.translatable("vael.intersolarsystem.task.1"));
				for (int i = 0; i < PARTS.length; i++) {
					p.bar(new ItemStack(PARTS[i]).getHoverName(), part(e, i), PARTS_NEED[i],
							BuiltInRegistries.ITEM.getKey(PARTS[i]).toString());
				}
				boolean onBoom = vael.getZ() < -UmbraStation.DECK_R + 4;
				if (!onBoom) {
					p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.task.1.where"));
				} else {
					p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.task.1.how"));
					p.primary(Component.translatable("vael.intersolarsystem.button.hand_parts"), () -> {
						VaelStanding.Entry now = VaelStanding.of(player);
						for (int i = 0; i < PARTS.length; i++) {
							int need = PARTS_NEED[i] - part(now, i);
							int give = Math.min(need, count(player, PARTS[i]));
							if (give > 0 && take(player, PARTS[i], give)) {
								setPart(now, i, part(now, i) + give);
							}
						}
						VaelStanding.touch(player);
						boolean all = true;
						for (int i = 0; i < PARTS.length; i++) {
							all &= part(now, i) >= PARTS_NEED[i];
						}
						if (now.stage == 3 && all) {
							finish(player, 1);
						}
						tasks(vael, player, null);
					});
				}
			}
			case 5 -> {
				p.header(Component.translatable("vael.intersolarsystem.task.2"));
				p.text(Component.translatable("vael.intersolarsystem.task.2.how"));
				p.line(Tone.WARN, Component.translatable("vael.intersolarsystem.task.2.danger"));
				if (count(player, VaelTech.FLIGHT_RECORDER) > 0) {
					if (vael.role() == 2) {
						p.primary(Component.translatable("vael.intersolarsystem.button.hand_recorder"), () -> {
							if (VaelStanding.of(player).stage == 5 && take(player, VaelTech.FLIGHT_RECORDER, 1)) {
								finish(player, 2);
							}
							tasks(vael, player, null);
						});
					} else {
						p.line(Tone.HINT, Component.translatable("vael.intersolarsystem.task.2.archivist"));
					}
				}
				p.button(Component.translatable("vael.intersolarsystem.button.directions"), () -> tasks(vael, player,
						VaelWrecks.directions(player, VaelWrecks.site(level, VaelWrecks.TESSARAL))));
			}
			case 6 -> {
				p.header(Component.translatable("vael.intersolarsystem.task.council"));
				int need = VaelStanding.AT[3];
				p.bar(Component.translatable("vael.intersolarsystem.task.council.bar", e.rep(), need), e.rep(), need,
						"intersolarsystem:graviton_chip");
				boolean host = vael.role() == 2 || vael.role() == 4;
				if (e.rep() >= need && host) {
					p.primary(Component.translatable("vael.intersolarsystem.button.council"), () -> council(vael,
							player));
				} else {
					p.line(Tone.HINT, Component.translatable(e.rep() >= need
							? "vael.intersolarsystem.task.council.who" : "vael.intersolarsystem.task.council.more"));
				}
			}
			default -> {
				p.header(Component.translatable("vael.intersolarsystem.task.kin"));
				if (e.penthouseTower >= 0) {
					VaelPenthouse.Tower t = VaelPenthouse.tower(e.penthouseTower);
					p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.penthouse.where", t.x(), t.z(),
							t.roof()));
				}
			}
		}
	}

	static int part(VaelStanding.Entry e, int i) {
		return (e.progress >> (i * 8)) & 0xFF;
	}

	static void setPart(VaelStanding.Entry e, int i, int n) {
		e.progress = (e.progress & ~(0xFF << (i * 8))) | (Math.min(255, n) << (i * 8));
	}

	/** The directions to the nearest wreck whose core this player has not drawn yet. */
	static Component nearestWreck(ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		VaelWrecks.Site best = null;
		double bestD = Double.MAX_VALUE;
		for (int i = 0; i < VaelWrecks.SHUTTLES; i++) {
			if ((e.found & (1 << i)) != 0) {
				continue;
			}
			VaelWrecks.Site s = VaelWrecks.site(player.level(), i);
			double d = s.centre().distSqr(player.blockPosition());
			if (d < bestD) {
				bestD = d;
				best = s;
			}
		}
		return best == null ? Component.translatable("vael.intersolarsystem.wreck.none")
				: VaelWrecks.directions(player, best);
	}

	/** A long task done: standing, the reward, the advancement. */
	static void finish(ServerPlayer player, int k) {
		VaelStanding.Entry e = VaelStanding.of(player);
		e.stage = k * 2 + 2;
		e.progress = 0;
		VaelStanding.change(player, TASK_REP[k], "task");
		switch (k) {
			case 0 -> {
				give(player, new ItemStack(VaelItems.GRAVITON_CHIP, 6));
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/cores");
			}
			case 1 -> {
				give(player, new ItemStack(VaelItems.GRAVITON_CHIP, 8));
				give(player, new ItemStack(VaelTech.VAEL_WEAVE));
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/collector");
			}
			default -> {
				give(player, new ItemStack(VaelItems.GRAVITON_CHIP, 12));
				give(player, new ItemStack(VaelTech.SINGULARITY_CELL));
				hu.kriwdi.intersolarsystem.progress.ModAdvancements.award(player, "vael/ship");
			}
		}
		player.sendSystemMessage(Component.translatable("vael.intersolarsystem.task." + k + ".done")
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
				SoundSource.PLAYERS, 0.8F, 1.0F);
	}

	/** The Council swears the player in as Kin, and the Halo gives them a home at the top of a tower. */
	static void council(Vael vael, ServerPlayer player) {
		VaelStanding.Entry e = VaelStanding.of(player);
		if (e.stage != 6 || e.rep() < VaelStanding.AT[3]) {
			return;
		}
		ServerLevel level = player.level();
		VaelStanding.stage(player, VaelStanding.KIN_STAGE);
		VaelPenthouse.Tower t = VaelPenthouse.grant(level, player);
		for (Vael v : level.getEntitiesOfClass(Vael.class, new AABB(player.blockPosition()).inflate(20),
				x -> x.isAlive() && !x.isWarden())) {
			v.getLookControl().setLookAt(player);
			level.sendParticles(ParticleTypes.END_ROD, v.getX(), v.getY() + 2.3, v.getZ(), 8, 0.2, 0.3, 0.2, 0.02);
		}
		level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 80, 0.6,
				1.0, 0.6, 0.4);
		level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2F, 0.8F);
		player.sendSystemMessage(Component.translatable("vael.intersolarsystem.council.gather")
				.withStyle(ChatFormatting.GOLD));
		player.sendSystemMessage(VaelTongue.say(player, "council", false));
		player.sendSystemMessage(Component.translatable("vael.intersolarsystem.penthouse.granted", t.x(), t.z(),
				t.roof()).withStyle(ChatFormatting.LIGHT_PURPLE));
		ConsolePanel p = ConsolePanel.of(Component.translatable("vael.intersolarsystem.council.title")).sub(
				standing(VaelStanding.of(player)));
		p.text(VaelTongue.say(player, "council", false));
		p.line(Tone.GOOD, Component.translatable("vael.intersolarsystem.council.sworn"));
		p.line(Tone.INFO, Component.translatable("vael.intersolarsystem.penthouse.granted", t.x(), t.z(), t.roof()));
		back(p, vael, player);
		p.open(player);
	}

	// ---- inventory helpers

	static int count(ServerPlayer player, Item item) {
		int n = 0;
		for (ItemStack s : player.getInventory()) {
			if (s.is(item)) {
				n += s.getCount();
			}
		}
		return n;
	}

	static boolean take(ServerPlayer player, Item item, int n) {
		if (count(player, item) < n) {
			return false;
		}
		int left = n;
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(item)) {
				int k = Math.min(left, s.getCount());
				s.shrink(k);
				left -= k;
			}
		}
		inv.setChanged();
		return true;
	}

	static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.spawnAtLocation(player.level(), stack);
		}
	}
}
