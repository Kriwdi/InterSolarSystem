package hu.kriwdi.intersolarsystem.gear;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The two gear slots of a player's inventory menu: 0 always shows the codex (nothing goes in, nothing comes out),
 * 1 is the worn backpack, kept in the player's attachment (on the client the copy the server keeps in sync).
 */
public class GearContainer implements Container {
	private final Player player;

	public GearContainer(Player player) {
		this.player = player;
	}

	@Override
	public int getContainerSize() {
		return 2;
	}

	@Override
	public boolean isEmpty() {
		return false;
	}

	@Override
	public ItemStack getItem(int slot) {
		return slot == 0 ? new ItemStack(Gear.CODEX) : Gear.worn(player);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		if (slot != 1) {
			return ItemStack.EMPTY;
		}
		ItemStack worn = Gear.worn(player);
		ItemStack taken = worn.split(count);
		player.setAttached(Gear.WORN_BACKPACK, worn.isEmpty() ? ItemStack.EMPTY : worn);
		return taken;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return removeItem(slot, 64);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot == 1) {
			player.setAttached(Gear.WORN_BACKPACK, stack);
		}
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public void setChanged() {
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		setItem(1, ItemStack.EMPTY);
	}

	/** The slots themselves, as the inventory menu adds them. */
	public static final class GearSlot extends net.minecraft.world.inventory.Slot {
		public GearSlot(GearContainer container, int slot, int x, int y) {
			super(container, slot, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return getContainerSlot() == 1 && stack.is(Gear.BACKPACK);
		}

		@Override
		public boolean mayPickup(Player player) {
			return getContainerSlot() == 1;
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public net.minecraft.resources.Identifier getNoItemIcon() {
			return getContainerSlot() == 1 ? hu.kriwdi.intersolarsystem.core.ModIds.id("container/slot/backpack")
					: null;
		}
	}
}
