package hu.kriwdi.intersolarsystem.content;

import java.util.Arrays;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * What the status wall shows, as plain keys and numbers (the client words them in its own language): whether it has
 * a link to the mothership, its place, its target, the open fault, and minutes left, leg %, drive tier, modules built
 * and in all, and a storm flag.
 */
public class StatusDisplayBlockEntity extends BlockEntity {
	private boolean linked;
	private String location = "";
	private String target = "";
	private String fault = "";
	private int[] numbers = new int[6];

	public StatusDisplayBlockEntity(BlockPos pos, BlockState state) {
		super(UrbanBlocks.STATUS_DISPLAY_ENTITY, pos, state);
	}

	public boolean linked() {
		return linked;
	}

	public String location() {
		return location;
	}

	public String target() {
		return target;
	}

	public String fault() {
		return fault;
	}

	public int number(int i) {
		return i < numbers.length ? numbers[i] : 0;
	}

	void serverTick(Level level) {
		if (!(level instanceof ServerLevel server) || server.getGameTime() % 40 != (worldPosition.asLong() & 31)) {
			return;
		}
		boolean link = server.dimension().equals(hu.kriwdi.intersolarsystem.ship.ShipDimensions.MOTHERSHIP);
		String loc = "";
		String tgt = "";
		String flt = "";
		int[] nums = new int[6];
		if (link) {
			var ship = hu.kriwdi.intersolarsystem.spaceport.Mothership.get(server.getServer());
			String[] text = ship.statusText();
			loc = text[0];
			tgt = text[1];
			flt = text[2];
			nums = ship.statusNumbers(server.getServer());
		}
		if (link == linked && loc.equals(location) && tgt.equals(target) && flt.equals(fault)
				&& Arrays.equals(nums, numbers)) {
			return;
		}
		linked = link;
		location = loc;
		target = tgt;
		fault = flt;
		numbers = nums;
		setChanged();
		server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putBoolean("linked", linked);
		out.putString("location", location);
		out.putString("target", target);
		out.putString("fault", fault);
		out.putIntArray("numbers", numbers);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		linked = in.getBooleanOr("linked", false);
		location = in.getStringOr("location", "");
		target = in.getStringOr("target", "");
		fault = in.getStringOr("fault", "");
		numbers = in.getIntArray("numbers").orElse(new int[6]);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}
}
