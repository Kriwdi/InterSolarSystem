package hu.kriwdi.intersolarsystem.gear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** The codex. It lives in its own inventory slot; if one is ever held, using it opens the book too. */
public class CodexItem extends Item {
	public CodexItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer sp) {
			Gear.openCodex(sp);
		}
		return InteractionResult.SUCCESS;
	}
}
