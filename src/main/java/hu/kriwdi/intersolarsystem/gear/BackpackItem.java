package hu.kriwdi.intersolarsystem.gear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** A backpack: 27 slots carried as an item. Use it in the hand, or wear it in the backpack slot. */
public class BackpackItem extends Item {
	public BackpackItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer sp) {
			BackpackMenu.open(sp, hand == InteractionHand.MAIN_HAND ? BackpackMenu.Source.MAIN_HAND
					: BackpackMenu.Source.OFF_HAND);
		}
		return InteractionResult.SUCCESS;
	}
}
