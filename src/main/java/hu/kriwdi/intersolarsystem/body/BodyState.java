package hu.kriwdi.intersolarsystem.body;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;

/**
 * What the body has been through: radiation dose, core temperature, time spent weightless, a broken leg, and the
 * treatments still working. Kept on the player (and lost with them on death), synced to that player only for the
 * body panel.
 *
 * @param dose      accumulated radiation dose in millisieverts (6 000 is lethal)
 * @param temp      core body temperature in °C (37 is normal)
 * @param zeroG     seconds of weightlessness not yet recovered from
 * @param fracture  seconds until a broken leg has healed (0: none)
 * @param splinted  whether the break is splinted (healing faster, walking easier)
 * @param blocker   seconds left of a radioprotective tablet (less dose taken up)
 * @param purge     seconds left of a decorporation treatment (dose leaves faster)
 * @param trained   seconds left of an exercise session's protection against weightlessness
 * @param warmth    seconds left of a heat pack (positive) or a cooling pack (negative)
 * @param rate      the dose rate right now, mSv/s (for the display; not saved)
 * @param source    where the dose comes from right now (an {@link Exposure.Source} ordinal; not saved)
 * @param trend     how fast the core temperature changes, °C/s (for the display; not saved)
 * @param ambient   the felt temperature around the body, °C (for the display; not saved)
 * @param infection how far an infection has got, 0 to 100 (see {@link Infection})
 * @param germ      which infection it is (an {@link Infection.Germ} ordinal; 0 none)
 * @param cure      seconds left of an antibiotics course
 */
public record BodyState(float dose, float temp, int zeroG, int fracture, boolean splinted, int blocker, int purge,
		int trained, int warmth, float rate, byte source, float trend, float ambient, float infection, byte germ,
		int cure) {
	public static final float NORMAL_TEMP = 37.0F;
	public static final float LETHAL_DOSE = 6000.0F;
	/** Ten minutes weightless: mild deconditioning; forty: severe. */
	public static final int DECONDITION_MILD = 600;
	public static final int DECONDITION_SEVERE = 2400;
	public static final BodyState DEFAULT = new BodyState(0.0F, NORMAL_TEMP, 0, 0, false, 0, 0, 0, 0, 0.0F, (byte) 0,
			0.0F, 20.0F, 0.0F, (byte) 0, 0);

	public static final Codec<BodyState> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.FLOAT.optionalFieldOf("dose", 0.0F).forGetter(BodyState::dose),
			Codec.FLOAT.optionalFieldOf("temp", NORMAL_TEMP).forGetter(BodyState::temp),
			Codec.INT.optionalFieldOf("zero_g", 0).forGetter(BodyState::zeroG),
			Codec.INT.optionalFieldOf("fracture", 0).forGetter(BodyState::fracture),
			Codec.BOOL.optionalFieldOf("splinted", false).forGetter(BodyState::splinted),
			Codec.INT.optionalFieldOf("blocker", 0).forGetter(BodyState::blocker),
			Codec.INT.optionalFieldOf("purge", 0).forGetter(BodyState::purge),
			Codec.INT.optionalFieldOf("trained", 0).forGetter(BodyState::trained),
			Codec.INT.optionalFieldOf("warmth", 0).forGetter(BodyState::warmth),
			Codec.FLOAT.optionalFieldOf("infection", 0.0F).forGetter(BodyState::infection),
			Codec.BYTE.optionalFieldOf("germ", (byte) 0).forGetter(BodyState::germ),
			Codec.INT.optionalFieldOf("cure", 0).forGetter(BodyState::cure))
			.apply(i, (dose, temp, zeroG, fracture, splinted, blocker, purge, trained, warmth, infection, germ,
					cure) -> new BodyState(dose, temp, zeroG, fracture, splinted, blocker, purge, trained, warmth, 0.0F,
							(byte) 0, 0.0F, 20.0F, infection, germ, cure)));

	public static final StreamCodec<ByteBuf, BodyState> STREAM_CODEC = StreamCodec.of((buf, s) -> {
		buf.writeFloat(s.dose);
		buf.writeFloat(s.temp);
		buf.writeInt(s.zeroG);
		buf.writeInt(s.fracture);
		buf.writeBoolean(s.splinted);
		buf.writeInt(s.blocker);
		buf.writeInt(s.purge);
		buf.writeInt(s.trained);
		buf.writeInt(s.warmth);
		buf.writeFloat(s.rate);
		buf.writeByte(s.source);
		buf.writeFloat(s.trend);
		buf.writeFloat(s.ambient);
		buf.writeFloat(s.infection);
		buf.writeByte(s.germ);
		buf.writeInt(s.cure);
	}, buf -> new BodyState(buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readInt(), buf.readBoolean(),
			buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readByte(), buf.readFloat(),
			buf.readFloat(), buf.readFloat(), buf.readByte(), buf.readInt()));

	/** Radiation sickness stage: 0 none, 1 mild (1 Sv), 2 serious (2.5 Sv), 3 severe (4 Sv), 4 lethal (6 Sv). */
	public int doseStage() {
		return stage(dose);
	}

	public static int stage(float dose) {
		return dose >= LETHAL_DOSE ? 4 : dose >= 4000.0F ? 3 : dose >= 2500.0F ? 2 : dose >= 1000.0F ? 1 : 0;
	}

	/** Deconditioning after weightlessness: 0 none, 1 (10 minutes), 2 (40 minutes). */
	public int deconditioning() {
		return zeroG >= DECONDITION_SEVERE ? 2 : zeroG >= DECONDITION_MILD ? 1 : 0;
	}

	/** Whether anything is worth showing on the body panel. */
	public boolean notable() {
		return dose >= 20.0F || rate > 0.0F || Math.abs(temp - NORMAL_TEMP) >= 0.4F || Math.abs(trend) >= 0.004F
				|| zeroG >= 60 || fracture > 0 || blocker > 0 || purge > 0 || warmth != 0 || germ != 0 || cure > 0;
	}

	/** The same body with the infection fields replaced. */
	public BodyState withInfection(float infection, byte germ, int cure) {
		return new BodyState(dose, temp, zeroG, fracture, splinted, blocker, purge, trained, warmth, rate, source, trend,
				ambient, infection, germ, cure);
	}

	/** Infection stage: 0 none or incubating, 1 symptoms (15), 2 ill (40), 3 serious (70), 4 critical (95). */
	public int infectionStage() {
		return infectionStage(germ, infection);
	}

	public static int infectionStage(byte germ, float infection) {
		if (germ == 0) {
			return 0;
		}
		return infection >= 95.0F ? 4 : infection >= 70.0F ? 3 : infection >= 40.0F ? 2 : infection >= 15.0F ? 1 : 0;
	}
}
