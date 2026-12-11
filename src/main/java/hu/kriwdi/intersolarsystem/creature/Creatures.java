package hu.kriwdi.intersolarsystem.creature;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

import hu.kriwdi.intersolarsystem.core.ModIds;

/**
 * The dead Earth's own creatures: what survived (boars, rams, toads, moths), what went feral (sentry drones, scrap
 * crawlers, rot hounds) and the last people (survivors). Registers their entity types, attributes and spawn rules; the
 * biomes list them in their natural_mob_spawns (tools/worldgen/creature_spawns.py).
 */
public final class Creatures {
	public static final EntityType<RustbackBoar> RUSTBACK_BOAR = register("rustback_boar",
			EntityType.Builder.of(RustbackBoar::new, MobCategory.CREATURE).sized(0.95F, 0.9F).eyeHeight(0.6F)
					.clientTrackingRange(10));
	public static final EntityType<AshRam> ASH_RAM = register("ash_ram",
			EntityType.Builder.of(AshRam::new, MobCategory.CREATURE).sized(0.9F, 1.4F).eyeHeight(1.25F)
					.clientTrackingRange(10));
	public static final EntityType<AcidToad> ACID_TOAD = register("acid_toad",
			EntityType.Builder.of(AcidToad::new, MobCategory.MONSTER).sized(0.7F, 0.5F).eyeHeight(0.4F)
					.clientTrackingRange(8));
	public static final EntityType<AcidGlob> ACID_GLOB = register("acid_glob",
			EntityType.Builder.<AcidGlob>of(AcidGlob::new, MobCategory.MISC).sized(0.3F, 0.3F)
					.clientTrackingRange(4).updateInterval(10).noLootTable());
	public static final EntityType<SentryDrone> SENTRY_DRONE = register("sentry_drone",
			EntityType.Builder.of(SentryDrone::new, MobCategory.MONSTER).sized(0.8F, 0.6F).eyeHeight(0.3F)
					.fireImmune().clientTrackingRange(10));
	public static final EntityType<AssistantDrone> ASSISTANT_DRONE = register("assistant_drone",
			EntityType.Builder.of(AssistantDrone::new, MobCategory.MISC).sized(0.5F, 0.4F).eyeHeight(0.2F)
					.fireImmune().clientTrackingRange(10).noLootTable());
	public static final net.minecraft.world.item.Item ASSISTANT_DRONE_ITEM = registerItem("assistant_drone",
			AssistantDrone.DroneItem::new, new net.minecraft.world.item.Item.Properties().stacksTo(1));
	public static final EntityType<Survivor> SURVIVOR = register("survivor",
			EntityType.Builder.of(Survivor::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F)
					.clientTrackingRange(10));
	public static final EntityType<RotHound> ROT_HOUND = register("rot_hound",
			EntityType.Builder.of(RotHound::new, MobCategory.MONSTER).sized(0.7F, 0.85F).eyeHeight(0.7F)
					.clientTrackingRange(10));
	public static final EntityType<ScrapCrawler> SCRAP_CRAWLER = register("scrap_crawler",
			EntityType.Builder.of(ScrapCrawler::new, MobCategory.MONSTER).sized(1.2F, 0.7F).eyeHeight(0.45F)
					.fireImmune().clientTrackingRange(8));
	public static final EntityType<DustMoth> DUST_MOTH = register("dust_moth",
			EntityType.Builder.of(DustMoth::new, MobCategory.AMBIENT).sized(0.5F, 0.4F).eyeHeight(0.2F)
					.clientTrackingRange(5));

	// ---- Round Alpha Centauri (creature.AlienSpawns): under Rime's ice and in Hollow's caverns.
	public static final EntityType<DeepChoir> DEEP_CHOIR = register("deep_choir",
			EntityType.Builder.of(DeepChoir::new, MobCategory.MONSTER).sized(4.0F, 3.0F).eyeHeight(1.6F)
					.clientTrackingRange(16).updateInterval(2));
	public static final EntityType<Burrower> BURROWER = register("burrower",
			EntityType.Builder.of(Burrower::new, MobCategory.MONSTER).sized(2.6F, 4.5F).eyeHeight(3.8F)
					.fireImmune().clientTrackingRange(16).updateInterval(2));
	public static final EntityType<BrineEel> BRINE_EEL = register("brine_eel",
			EntityType.Builder.of(BrineEel::new, MobCategory.WATER_CREATURE).sized(0.6F, 0.45F).eyeHeight(0.25F)
					.clientTrackingRange(8));
	public static final EntityType<CaveGlider> CAVE_GLIDER = register("cave_glider",
			EntityType.Builder.of(CaveGlider::new, MobCategory.MONSTER).sized(1.4F, 0.5F).eyeHeight(0.3F)
					.clientTrackingRange(10));

	// ---- The Solar System's giants (creature.SolarGiants).
	public static final EntityType<SkyWhale> SKY_WHALE = register("sky_whale",
			EntityType.Builder.of(SkyWhale::new, MobCategory.CREATURE).sized(6.5F, 4.0F).eyeHeight(2.0F)
					.clientTrackingRange(16).updateInterval(2));
	public static final EntityType<SulfurColossus> SULFUR_COLOSSUS = register("sulfur_colossus",
			EntityType.Builder.of(SulfurColossus::new, MobCategory.MONSTER).sized(3.6F, 6.0F).eyeHeight(4.8F)
					.fireImmune().clientTrackingRange(16).updateInterval(2));
	public static final EntityType<IceMedusa> ICE_MEDUSA = register("ice_medusa",
			EntityType.Builder.of(IceMedusa::new, MobCategory.MONSTER).sized(1.1F, 1.2F).eyeHeight(0.6F)
					.clientTrackingRange(10));
	public static final EntityType<DuneTrap> DUNE_TRAP = register("dune_trap",
			EntityType.Builder.of(DuneTrap::new, MobCategory.MONSTER).sized(2.6F, 1.6F).eyeHeight(1.2F)
					.clientTrackingRange(10));
	public static final EntityType<AcidSwarm> ACID_SWARM = register("acid_swarm",
			EntityType.Builder.of(AcidSwarm::new, MobCategory.MONSTER).sized(3.5F, 3.5F).eyeHeight(1.75F)
					.fireImmune().clientTrackingRange(12).updateInterval(2));

	/** The Vael of Umbra's station (tall: the renderer draws them a fifth taller than a player). */
	public static final EntityType<Vael> VAEL = register("vael",
			EntityType.Builder.of(Vael::new, MobCategory.MISC).sized(0.6F, 2.3F).eyeHeight(2.05F)
					.clientTrackingRange(10));

	private Creatures() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, ModIds.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static net.minecraft.world.item.Item registerItem(String name,
			java.util.function.Function<net.minecraft.world.item.Item.Properties, net.minecraft.world.item.Item> factory,
			net.minecraft.world.item.Item.Properties properties) {
		ResourceKey<net.minecraft.world.item.Item> key = ResourceKey.create(Registries.ITEM,
				hu.kriwdi.intersolarsystem.core.ModIds.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void initialize() {
		CreatureItems.initialize();
		hu.kriwdi.intersolarsystem.vael.VaelItems.initialize();
		FabricDefaultAttributeRegistry.register(VAEL, Vael.createAttributes());
		FabricDefaultAttributeRegistry.register(RUSTBACK_BOAR, RustbackBoar.createAttributes());
		FabricDefaultAttributeRegistry.register(ASH_RAM, AshRam.createAttributes());
		FabricDefaultAttributeRegistry.register(ACID_TOAD, AcidToad.createAttributes());
		FabricDefaultAttributeRegistry.register(SENTRY_DRONE, SentryDrone.createAttributes());
		FabricDefaultAttributeRegistry.register(ASSISTANT_DRONE, AssistantDrone.createAttributes());
		FabricDefaultAttributeRegistry.register(SURVIVOR, Survivor.createAttributes());
		FabricDefaultAttributeRegistry.register(ROT_HOUND, RotHound.createAttributes());
		FabricDefaultAttributeRegistry.register(SCRAP_CRAWLER, ScrapCrawler.createAttributes());
		FabricDefaultAttributeRegistry.register(DUST_MOTH, DustMoth.createAttributes());
		FabricDefaultAttributeRegistry.register(DEEP_CHOIR, DeepChoir.createAttributes());
		FabricDefaultAttributeRegistry.register(BURROWER, Burrower.createAttributes());
		FabricDefaultAttributeRegistry.register(BRINE_EEL, BrineEel.createAttributes());
		FabricDefaultAttributeRegistry.register(CAVE_GLIDER, CaveGlider.createAttributes());
		FabricDefaultAttributeRegistry.register(SKY_WHALE, SkyWhale.createAttributes());
		FabricDefaultAttributeRegistry.register(SULFUR_COLOSSUS, SulfurColossus.createAttributes());
		FabricDefaultAttributeRegistry.register(ICE_MEDUSA, IceMedusa.createAttributes());
		FabricDefaultAttributeRegistry.register(DUNE_TRAP, DuneTrap.createAttributes());
		FabricDefaultAttributeRegistry.register(ACID_SWARM, AcidSwarm.createAttributes());
		AssistantDrone.registerFollow();
		AlienSpawns.register();
		SolarGiants.register();
		hu.kriwdi.intersolarsystem.space.StarWell.register();

		Heightmap.Types ground = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
		SpawnPlacements.register(RUSTBACK_BOAR, SpawnPlacementTypes.ON_GROUND, ground, Creatures::daylightGround);
		SpawnPlacements.register(ASH_RAM, SpawnPlacementTypes.ON_GROUND, ground, Creatures::daylightGround);
		SpawnPlacements.register(SURVIVOR, SpawnPlacementTypes.ON_GROUND, ground, Creatures::daylightGround);
		SpawnPlacements.register(ACID_TOAD, SpawnPlacementTypes.ON_GROUND, ground, Creatures::anyLightHostile);
		SpawnPlacements.register(SENTRY_DRONE, SpawnPlacementTypes.ON_GROUND, ground, Creatures::anyLightHostile);
		SpawnPlacements.register(ROT_HOUND, SpawnPlacementTypes.ON_GROUND, ground, Monster::checkMonsterSpawnRules);
		SpawnPlacements.register(SCRAP_CRAWLER, SpawnPlacementTypes.ON_GROUND, ground, Creatures::crawlerSpawn);
		SpawnPlacements.register(DUST_MOTH, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
				DustMoth::checkMothSpawnRules);
	}

	/** Animals and people: on solid ground under open sky, in daylight (a herd does not appear out of the dark). */
	private static <T extends Mob> boolean daylightGround(EntityType<T> type, LevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.canSeeSky(pos)
				&& level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
				&& level.getRawBrightness(pos, 0) > 8;
	}

	/** Toads in their swamp and drones over their ruins do not care about light, but stay under the open sky. */
	private static <T extends Mob> boolean anyLightHostile(EntityType<T> type, LevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getDifficulty() != Difficulty.PEACEFUL && level.canSeeSky(pos)
				&& level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
	}

	/** Crawlers: in the dark like any monster, but also by day on the surface of the junk they feed on (1 in 3). */
	private static boolean crawlerSpawn(EntityType<ScrapCrawler> type, ServerLevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			return false;
		}
		if (Monster.checkMonsterSpawnRules(type, level, reason, pos, random)) {
			return true;
		}
		return level.getBrightness(LightLayer.BLOCK, pos) < 8 && random.nextInt(3) == 0
				&& Mob.checkMobSpawnRules(type, level, reason, pos, random);
	}
}
