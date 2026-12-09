package hu.kriwdi.intersolarsystem.camp;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import hu.kriwdi.intersolarsystem.core.ConsolePanel;
import hu.kriwdi.intersolarsystem.core.ConsolePanel.Tone;

/** The notice board's pages: the camp and your standing, the trade, the jobs. */
public final class CampPanels {
	private static final int TRADE_PAGE = 6;

	private CampPanels() {
	}

	static Component name(Camp camp) {
		return Component.translatable("camp.intersolarsystem.name." + camp.name());
	}

	static Component standing(int rep) {
		int tier = Camp.tier(rep);
		Component t = Component.translatable("camp.intersolarsystem.tier." + tier);
		return tier >= 3 || tier < 0 ? Component.translatable("camp.intersolarsystem.standing_top", t, rep)
				: Component.translatable("camp.intersolarsystem.standing", t, rep, Camp.nextTier(rep));
	}

	public static void main(ServerLevel level, BlockPos board, ServerPlayer player) {
		Camp camp = Camps.camp(level, board);
		int rep = camp.reputation(player.getUUID());
		ConsolePanel p = ConsolePanel.of(Component.translatable("camp.intersolarsystem.title", name(camp)))
				.sub(standing(rep));
		if (rep < Camp.HOSTILE) {
			p.line(Tone.BAD, Component.translatable("camp.intersolarsystem.hostile"));
			p.button(Component.translatable("camp.intersolarsystem.close"), () -> {
			});
			p.open(player);
			return;
		}
		p.text(Component.translatable("camp.intersolarsystem.motto." + camp.name()));
		p.gap();
		long people = level.getEntitiesOfClass(hu.kriwdi.intersolarsystem.creature.Survivor.class,
				new net.minecraft.world.phys.AABB(board).inflate(Camps.HOME_RADIUS + 8), s -> s.isAlive()).size();
		p.line(Tone.INFO, Component.translatable("camp.intersolarsystem.people", people, Camps.PEOPLE));
		if (camp.raiding()) {
			p.line(Tone.BAD, Component.translatable("camp.intersolarsystem.under_attack", camp.raiders.size()));
		}
		long done = camp.quests().stream().filter(Camp.Quest::done).count();
		p.line(Tone.TEXT, Component.translatable("camp.intersolarsystem.jobs_summary", camp.quests().size(), done));
		p.line(Tone.HINT, Component.translatable("camp.intersolarsystem.tiers_hint"));
		p.primary(Component.translatable("camp.intersolarsystem.jobs"), () -> jobs(level, board, player));
		p.button(Component.translatable("camp.intersolarsystem.trade"), () -> trade(level, board, player, 0));
		p.button(Component.translatable("camp.intersolarsystem.close"), () -> {
		});
		p.open(player);
	}

	static void trade(ServerLevel level, BlockPos board, ServerPlayer player, int page) {
		Camp camp = Camps.camp(level, board);
		int rep = camp.reputation(player.getUUID());
		int tier = Camp.tier(rep);
		List<Camps.Offer> offers = Camps.OFFERS;
		int pages = (offers.size() + TRADE_PAGE - 1) / TRADE_PAGE;
		int from = Math.min(page, pages - 1) * TRADE_PAGE;
		ConsolePanel p = ConsolePanel.of(Component.translatable("camp.intersolarsystem.trade_title", name(camp)))
				.sub(Component.translatable("camp.intersolarsystem.trade_sub", standing(rep), page + 1, pages));
		for (int i = from; i < Math.min(offers.size(), from + TRADE_PAGE); i++) {
			Camps.Offer o = offers.get(i);
			int index = i;
			int stock = camp.stock.get(i);
			Component text = Component.translatable("camp.intersolarsystem.offer", o.costCount(),
					new ItemStack(o.costItem()).getHoverName(), o.resultCount(),
					new ItemStack(o.resultItem()).getHoverName(), stock);
			if (tier < o.tier()) {
				p.item(Tone.HINT, Component.translatable("camp.intersolarsystem.offer_locked", text,
						Component.translatable("camp.intersolarsystem.tier." + o.tier())), o.result());
				continue;
			}
			boolean can = stock > 0 && Camps.count(player, o.costItem()) >= o.costCount();
			p.item(can ? Tone.GOOD : stock > 0 ? Tone.TEXT : Tone.HINT, text, o.result());
			if (can) {
				p.button(Component.translatable("camp.intersolarsystem.buy",
						new ItemStack(o.resultItem()).getHoverName()), () -> {
							Camps.trade(level, Camps.camp(level, board), player, index);
							trade(level, board, player, page);
						});
			}
		}
		if (pages > 1) {
			p.button(Component.translatable("camp.intersolarsystem.more"), () -> trade(level, board, player,
					(page + 1) % pages));
		}
		p.button(Component.translatable("camp.intersolarsystem.back"), () -> main(level, board, player));
		p.open(player);
	}

	static void jobs(ServerLevel level, BlockPos board, ServerPlayer player) {
		Camp camp = Camps.camp(level, board);
		ConsolePanel p = ConsolePanel.of(Component.translatable("camp.intersolarsystem.jobs_title", name(camp)))
				.sub(standing(camp.reputation(player.getUUID())));
		List<Camp.Quest> quests = camp.quests();
		for (int i = 0; i < quests.size(); i++) {
			Camp.Quest q = quests.get(i);
			int index = i;
			String[] pay = Camps.REWARDS.get(Math.floorMod(q.reward(), Camps.REWARDS.size()));
			Component reward = Component.translatable("camp.intersolarsystem.reward", Integer.parseInt(pay[1]),
					new ItemStack(Camps.item(pay[0])).getHoverName(), Camps.QUEST_REP[q.kind()]);
			switch (q.kind()) {
				case Camp.Quest.DELIVER -> {
					ItemStack wanted = new ItemStack(Camps.item(q.target()));
					p.bar(Component.translatable("camp.intersolarsystem.quest.deliver", q.need(), wanted.getHoverName()),
							q.have(), q.need(), q.target());
					p.line(Tone.HINT, reward);
					int carried = Camps.count(player, wanted.getItem());
					if (carried > 0) {
						p.button(Component.translatable("camp.intersolarsystem.hand_over", wanted.getHoverName()), () -> {
							Camps.work(level, Camps.camp(level, board), player, index);
							jobs(level, board, player);
						});
					}
				}
				case Camp.Quest.CULL -> {
					EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(q.target()));
					p.bar(Component.translatable("camp.intersolarsystem.quest.cull", q.need(), type.getDescription()),
							q.have(), q.need(), "minecraft:iron_sword");
					p.line(Tone.HINT, reward);
					if (q.done()) {
						p.button(Component.translatable("camp.intersolarsystem.collect"), () -> {
							Camps.work(level, Camps.camp(level, board), player, index);
							jobs(level, board, player);
						});
					}
				}
				default -> {
					// Roughly where: the last report gives a spot within a few dozen blocks, and a bearing.
					int dx = q.site().getX() - board.getX();
					int dz = q.site().getZ() - board.getZ();
					int dist = (int) Math.sqrt((double) dx * dx + (double) dz * dz);
					String bearing = bearing(dx, dz);
					int ax = Math.round(q.site().getX() / 25.0F) * 25;
					int az = Math.round(q.site().getZ() / 25.0F) * 25;
					p.bar(Component.translatable("camp.intersolarsystem.quest.scout",
							Component.translatable("camp.intersolarsystem.scout_name." + camp.name() % 6)), q.have(),
							q.need(), "intersolarsystem:scout_tags");
					p.line(Tone.TEXT, Component.translatable("camp.intersolarsystem.quest.scout_where",
							Component.translatable("camp.intersolarsystem.bearing." + bearing), dist, ax, az));
					p.line(Tone.HINT, reward);
					if (Camps.count(player, CampItems.SCOUT_TAGS) > 0) {
						p.button(Component.translatable("camp.intersolarsystem.hand_over",
								new ItemStack(CampItems.SCOUT_TAGS).getHoverName()), () -> {
									Camps.work(level, Camps.camp(level, board), player, index);
									jobs(level, board, player);
								});
					}
				}
			}
			p.gap();
		}
		p.button(Component.translatable("camp.intersolarsystem.back"), () -> main(level, board, player));
		p.open(player);
	}

	/** Eight-point compass bearing (north is -z). */
	static String bearing(int dx, int dz) {
		double angle = Math.toDegrees(Math.atan2(dx, -dz));
		int sector = (int) Math.floorMod(Math.round(angle / 45.0), 8L);
		return new String[] {"n", "ne", "e", "se", "s", "sw", "w", "nw"}[sector];
	}
}
