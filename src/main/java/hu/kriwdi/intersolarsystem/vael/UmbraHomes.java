package hu.kriwdi.intersolarsystem.vael;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** Who lives where on the Vael station: each claimed habitat console's position and its owner. */
public final class UmbraHomes extends SavedData {
	public record Owner(UUID uuid, String name) {
	}

	public static final Codec<UmbraHomes> CODEC = CompoundTag.CODEC.xmap(UmbraHomes::load, UmbraHomes::save);
	public static final SavedDataType<UmbraHomes> TYPE = new SavedDataType<>(ModIds.id("umbra_homes"), UmbraHomes::new,
			CODEC, null);

	private final Map<String, Owner> owners = new HashMap<>();

	public static UmbraHomes get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	private static String key(ServerLevel level, BlockPos pos) {
		return level.dimension().identifier() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
	}

	public Optional<Owner> owner(ServerLevel level, BlockPos pos) {
		return Optional.ofNullable(owners.get(key(level, pos)));
	}

	public void claim(ServerLevel level, BlockPos pos, ServerPlayer player) {
		owners.put(key(level, pos), new Owner(player.getUUID(), player.getGameProfile().name()));
		setDirty();
		hu.kriwdi.intersolarsystem.progress.ModAdvancements.claimedSuite(player);
	}

	/** Whether the player holds a suite whose console is within {@code radius} blocks of this spot. */
	public boolean ownsNear(ServerLevel level, BlockPos pos, UUID player, int radius) {
		String dim = level.dimension().identifier() + "|";
		for (var e : owners.entrySet()) {
			if (!e.getValue().uuid().equals(player) || !e.getKey().startsWith(dim)) {
				continue;
			}
			String[] p = e.getKey().substring(dim.length()).split("\\|");
			if (p.length == 3) {
				BlockPos at = new BlockPos(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
				if (at.distSqr(pos) <= (double) radius * radius) {
					return true;
				}
			}
		}
		return false;
	}

	/** How many suites are claimed (anyone's). */
	public int total() {
		return owners.size();
	}

	/** How many suites a player holds. */
	public int count(UUID player) {
		return (int) owners.values().stream().filter(o -> o.uuid().equals(player)).count();
	}

	private static UmbraHomes load(CompoundTag t) {
		UmbraHomes h = new UmbraHomes();
		for (var e : t.getListOrEmpty("homes")) {
			if (e instanceof CompoundTag c) {
				String k = c.getStringOr("at", "");
				String id = c.getStringOr("uuid", "");
				if (!k.isEmpty() && !id.isEmpty()) {
					h.owners.put(k, new Owner(UUID.fromString(id), c.getStringOr("name", "?")));
				}
			}
		}
		return h;
	}

	private CompoundTag save() {
		CompoundTag t = new CompoundTag();
		ListTag list = new ListTag();
		owners.forEach((k, o) -> {
			CompoundTag c = new CompoundTag();
			c.putString("at", k);
			c.putString("uuid", o.uuid().toString());
			c.putString("name", o.name());
			list.add(c);
		});
		t.put("homes", list);
		return t;
	}
}
