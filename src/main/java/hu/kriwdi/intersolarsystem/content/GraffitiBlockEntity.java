package hu.kriwdi.intersolarsystem.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A graffiti's picture: {@value #SIZE}×{@value #SIZE} pixels, one hex digit each (0 bare wall, 1-15 a colour of
 * {@link #PALETTE}), row by row from the top left. Saved with the world and sent to everyone who sees it.
 */
public class GraffitiBlockEntity extends BlockEntity {
	public static final int SIZE = 32;
	public static final int PIXELS = SIZE * SIZE;
	/** The spray colours (ARGB); index 0 is the bare wall. */
	public static final int[] PALETTE = {0x00000000, 0xFFF4F4F0, 0xFF9DA3A6, 0xFF4A4F55, 0xFF16181C, 0xFFD8332E,
			0xFFF07A1E, 0xFFF5D033, 0xFF8BD23A, 0xFF2E9E4A, 0xFF2BC4C8, 0xFF4A9BEA, 0xFF2D44B8, 0xFF8E3DCB, 0xFFE05BB8,
			0xFF7A4A2A};
	public static final String BLANK = "0".repeat(PIXELS);

	private String art = BLANK;

	public GraffitiBlockEntity(BlockPos pos, BlockState state) {
		super(UrbanBlocks.GRAFFITI_ENTITY, pos, state);
	}

	public String art() {
		return art;
	}

	public void setArt(String art) {
		this.art = valid(art) ? art : BLANK;
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	/** A picture as the screen sends it: exactly {@value #PIXELS} hex digits. */
	public static boolean valid(String art) {
		if (art == null || art.length() != PIXELS) {
			return false;
		}
		for (int i = 0; i < art.length(); i++) {
			if (Character.digit(art.charAt(i), 16) < 0) {
				return false;
			}
		}
		return true;
	}

	public static boolean blank(String art) {
		return art.chars().allMatch(c -> c == '0');
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putString("art", art);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		String read = in.getStringOr("art", BLANK);
		art = valid(read) ? read : BLANK;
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
