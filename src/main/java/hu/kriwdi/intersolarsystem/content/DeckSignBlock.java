package hu.kriwdi.intersolarsystem.content;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * A wayfinding sign on a wall: a lit plate (two blocks wide) with a place's name and an arrow, drawn as text by
 * its block entity's renderer in the player's language. The mothership's decks are signposted with them.
 */
public class DeckSignBlock extends ShipFacingBlock implements EntityBlock {
	/** The places a sign can name. */
	public enum Label implements StringRepresentable {
		BRIDGE, QUARTERS, OBSERVATORY, GATEWAY, HYDROPONICS, POWER, LIFE_SUPPORT, REACTOR, SHELTER, HANGAR, LABORATORY,
		CARGO, HUB, WORKSHOP, INFIRMARY, MESS, LIBRARY, CABINS, ENGINES, LOUNGE, STORES;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** The text colour of the label: command blue, living green, engineering amber, the rest white. */
		public int colour() {
			return switch (this) {
				case BRIDGE, OBSERVATORY, LABORATORY, LIBRARY -> 0xFF7FD8FF;
				case QUARTERS, HYDROPONICS, INFIRMARY, MESS, CABINS, LOUNGE -> 0xFF9CF0A0;
				case POWER, LIFE_SUPPORT, REACTOR, ENGINES, WORKSHOP -> 0xFFFFC857;
				case SHELTER, GATEWAY -> 0xFFFF8A6B;
				default -> 0xFFF0F0F0;
			};
		}
	}

	public enum Arrow implements StringRepresentable {
		NONE, LEFT, RIGHT, UP, DOWN;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Label> LABEL = EnumProperty.create("label", Label.class);
	public static final EnumProperty<Arrow> ARROW = EnumProperty.create("arrow", Arrow.class);

	public DeckSignBlock(Properties properties) {
		super(properties, new double[] {0, 3, 15, 16, 13, 16});
		registerDefaultState(defaultBlockState().setValue(LABEL, Label.HUB).setValue(ARROW, Arrow.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(LABEL, ARROW);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DeckSignBlockEntity(pos, state);
	}
}
