package hu.kriwdi.intersolarsystem.creature;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import hu.kriwdi.intersolarsystem.core.ModIds;

/** The creatures' voices and machine noises (synthesised by tools/audio/make_creature_sounds.py). */
public final class CreatureSounds {
	public static final SoundEvent BOAR_AMBIENT = register("creature.boar.ambient");
	public static final SoundEvent BOAR_HURT = register("creature.boar.hurt");
	public static final SoundEvent BOAR_DEATH = register("creature.boar.death");
	public static final SoundEvent BOAR_CHARGE = register("creature.boar.charge");
	public static final SoundEvent RAM_AMBIENT = register("creature.ram.ambient");
	public static final SoundEvent RAM_HURT = register("creature.ram.hurt");
	public static final SoundEvent RAM_DEATH = register("creature.ram.death");
	public static final SoundEvent RAM_HEADBUTT = register("creature.ram.headbutt");
	public static final SoundEvent TOAD_AMBIENT = register("creature.toad.ambient");
	public static final SoundEvent TOAD_HURT = register("creature.toad.hurt");
	public static final SoundEvent TOAD_DEATH = register("creature.toad.death");
	public static final SoundEvent TOAD_SPIT = register("creature.toad.spit");
	public static final SoundEvent DRONE_AMBIENT = register("creature.drone.ambient");
	public static final SoundEvent DRONE_ALERT = register("creature.drone.alert");
	public static final SoundEvent DRONE_SHOT = register("creature.drone.shot");
	public static final SoundEvent DRONE_HURT = register("creature.drone.hurt");
	public static final SoundEvent DRONE_DEATH = register("creature.drone.death");
	public static final SoundEvent SURVIVOR_TALK = register("creature.survivor.talk");
	public static final SoundEvent SURVIVOR_HURT = register("creature.survivor.hurt");
	public static final SoundEvent SURVIVOR_DEATH = register("creature.survivor.death");
	public static final SoundEvent HOUND_AMBIENT = register("creature.hound.ambient");
	public static final SoundEvent HOUND_HOWL = register("creature.hound.howl");
	public static final SoundEvent HOUND_HURT = register("creature.hound.hurt");
	public static final SoundEvent HOUND_DEATH = register("creature.hound.death");
	public static final SoundEvent CRAWLER_AMBIENT = register("creature.crawler.ambient");
	public static final SoundEvent CRAWLER_DRILL = register("creature.crawler.drill");
	public static final SoundEvent CRAWLER_HURT = register("creature.crawler.hurt");
	public static final SoundEvent CRAWLER_DEATH = register("creature.crawler.death");
	public static final SoundEvent MOTH_FLUTTER = register("creature.moth.flutter");

	private CreatureSounds() {
	}

	private static SoundEvent register(String name) {
		Identifier id = ModIds.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
	}
}
