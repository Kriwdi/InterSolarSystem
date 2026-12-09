package hu.kriwdi.intersolarsystem.gear;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * A backpack opened: a three-row chest over the backpack's own contents. The backpack itself (in the hand or the
 * backpack slot) cannot be moved while it is open, and backpacks do not go into backpacks.
 */
public class BackpackMenu extends ChestMenu {
	public static final int SIZE = 27;

	public enum Source {
		MAIN_HAND, OFF_HAND, WORN
	}

	private final Player player;
	private final Source source;
	private final ItemStack bag;

	private BackpackMenu(int id, Inventory inventory, Player player, Source source, ItemStack bag) {
		super(MenuType.GENERIC_9x3, id, inventory, new Contents(bag), 3);
		this.player = player;
		this.source = source;
		this.bag = bag;
		for (int i = 0; i < SIZE; i++) {
			Slot old = slots.get(i);
			Slot guarded = new Slot(old.container, old.getContainerSlot(), old.x, old.y) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return !stack.is(Gear.BACKPACK) && stack.getItem().canFitInsideContainerItems();
				}
			};
			guarded.index = i;
			slots.set(i, guarded);
		}
	}

	public static void open(ServerPlayer player, Source source) {
		ItemStack bag = stack(player, source);
		if (!bag.is(Gear.BACKPACK)) {
			return;
		}
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new BackpackMenu(id, inv, p, source, bag),
				bag.getHoverName()));
	}

	static ItemStack stack(Player player, Source source) {
		return switch (source) {
			case MAIN_HAND -> player.getItemInHand(InteractionHand.MAIN_HAND);
			case OFF_HAND -> player.getItemInHand(InteractionHand.OFF_HAND);
			case WORN -> Gear.worn(player);
		};
	}

	@Override
	public boolean stillValid(Player player) {
		return stack(player, source) == bag && !bag.isEmpty();
	}

	@Override
	public void clicked(int slotIndex, int buttonNum, ContainerInput input, Player player) {
		if (slotIndex >= 0 && slotIndex < slots.size() && slots.get(slotIndex).getItem() == bag) {
			return;
		}
		if (input == ContainerInput.SWAP && (buttonNum == 40 && source == Source.OFF_HAND
				|| buttonNum >= 0 && buttonNum < 9 && player.getInventory().getItem(buttonNum) == bag)) {
			return;
		}
		super.clicked(slotIndex, buttonNum, input, player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		if (slotIndex >= SIZE && slots.get(slotIndex).getItem().is(Gear.BACKPACK)) {
			return ItemStack.EMPTY;
		}
		return super.quickMoveStack(player, slotIndex);
	}

	/** The backpack's slots, written back into the item at every change. */
	static final class Contents extends SimpleContainer {
		private final ItemStack bag;

		Contents(ItemStack bag) {
			super(SIZE);
			this.bag = bag;
			NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
			bag.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
			for (int i = 0; i < SIZE; i++) {
				super.setItem(i, items.get(i));
			}
		}

		@Override
		public void setChanged() {
			super.setChanged();
			bag.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
		}
	}

	/** For the smoke test: an item put into a backpack's slots is in the backpack, and comes back out. */
	public static boolean roundTrip(ItemStack bag, ItemStack item) {
		Contents c = new Contents(bag);
		c.setItem(4, item.copy());
		c.setChanged();
		return ItemStack.matches(new Contents(bag).getItem(4), item);
	}
}
