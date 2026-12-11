# InterSolarSystem

**Player guide (Hungarian): [TUTORIAL.md](TUTORIAL.md)** — how to start, what to do, every recipe and system.

Post-apocalyptic space survival mod for Minecraft 26.3 (Fabric). Salvage a dead Earth, keep a ship alive, and fly towards Proxima.

## Download (dev builds)

Every push is built by GitHub Actions. The latest jar is on the [`ci-builds` branch](../../tree/ci-builds/jar) (with `build.log` and `BUILD_INFO.txt`), and also as an artifact on each run under the **Actions** tab. Put the jar in `.minecraft/mods` next to Fabric API (Minecraft 26.3, Fabric Loader 0.20.1+, Java 25).

## Project layout

| Path | Contents |
|---|---|
| `src/main/java` | Common/server code (`core`, `ship`, `travel`, `space`, `worldgen`, `survival`, `content`) |
| `src/main/resources` | `fabric.mod.json`, hand-made assets (models, textures, blockstates) |
| `src/main/generated` | Datagen output (lang files, loot tables) – committed |
| `src/client/java` | Client-only code (HUD, client state) and datagen providers |
| `src/test/java` | Unit tests |
| `docs/` | Project brief, roadmap, status reports, phase specs and plans |
| `.github/workflows` | CI build |

## Requirements

- JDK 25
- Fabric toolchain via the included Gradle wrapper (no separate Gradle install needed)

## Commands

| Command | What it does |
|---|---|
| `./gradlew runClient` | Starts Minecraft with the mod (dev client) |
| `./gradlew runServer` | Starts a dedicated dev server (first run: accept the EULA in `run/eula.txt`) |
| `./gradlew runDatagen` | Regenerates lang files and loot tables into `src/main/generated` |
| `./gradlew test` | Runs the unit tests |
| `./gradlew build` | Compiles, tests and builds the jar |

Generated files in `src/main/generated` are committed; run `runDatagen` after changing a provider and commit the result.

## Ship state (debug commands)

The world has one persistent ship (`ShipState`, saved in the world as `data/intersolarsystem/ship_state.dat`).

| Command | Who | What it does |
|---|---|---|
| `/iss ship info` | everyone | Shows the hull class and the condition (0-100%) of the eight subsystems |
| `/iss ship set <subsystem> <value>` | OP (level 2) | Sets a subsystem condition; `set` is a development tool and may become debug-only in phase 2 |
| `/iss goto <body>` | OP (level 2) | Testing: teleports straight to a body's landing site (Earth, Earth orbit, Moon, mothership, Mars and every far world), no ship or travel |

Subsystems: `engine`, `fuel_energy`, `hull_armor`, `life_support`, `navigation_comms`, `stabilizer`, `landing_launch`, `cargo`.

## Ship hatch and interior

Where the ship stands, its **hull** stands in the world: indestructible plating with portholes, a cockpit windshield, thrusters at the stern and four landing legs, built around the hatch when the ship lands and taken away when it takes off (only creative players can remove plating by hand, while sneaking). Right-click the hatch to board. Boarding never launches the ship: only the navigation console does.

Inside is the **standard ship** (9 x 7 x 21, in the `intersolarsystem:ship_interior` dimension): the bridge in the bow behind a panoramic viewport and a skylight, with the navigation console, two diagnostic consoles and two seats; the living section with bunks, cargo barrels and chests, the repair station and portholes; the engine room with the reactor column. The walls, viewports, consoles and the hatch cannot be broken from inside (not even in creative), and anyone who ends up outside the room is put back. Interiors from older versions (the one-room capsule) are rebuilt as the standard ship the next time someone boards (what was inside the old capsule is lost).

**The view out of the windows** follows the ship: dusty sky and ground on Earth, the Earth filling the view in orbit, the grey Moon with the Earth above it. During a journey the countdown beeps, the cabin shakes, the engines roar, the ground falls away, the planet shrinks behind and the destination grows ahead while the stars drift past.

Placing a `ship_hatch` block (creative: the InterSolarSystem tab) still works to move the ship's door by hand.

## Flight

From inside the ship (OP): `/iss ship fly <x> <z>` flies the ship to an Overworld coordinate. Phases: takeoff countdown (10 s), flight (60 s), landing (5 s), shown on the action bar. The ship's hatch is its door: it disappears at liftoff and a new one is placed on the surface near the target when the ship lands. While the ship is not landed nobody can board or leave, and a hatch that is not the ship's own does not connect (it only re-docks the ship if the ship's own hatch was destroyed). If no dry landing spot is found within 32 blocks, the ship lands near the world spawn. Flight state is saved, so a flight resumes after a restart.

## Wear, incidents and repair

Every flight wears the subsystems out (about -8 on the engine per flight). Below 20% the engine or the landing/launch unit blocks takeoff. During flight, every 10 s a roll may cause an **incident** on a damaged subsystem (more likely the worse it is; nothing happens at 70% and above). An incident has a 60 s deadline: fix it with a **Repair Kit** at the **Repair Station** inside the ship (right-click the station with the kit), or the subsystem loses 25%. Without an incident, a kit restores the worst subsystem by 25%. The rolls come from a seed saved at takeoff, so reloading does not change the outcome. `/iss ship info` shows active incidents.

## Salvage and crafting

The technology is salvaged, not invented. On the dead Earth the ruins' chests and barrels (bunkers, labs, the space centre, cities, crashed capsules...) carry **Scrap Metal**, **Salvaged Wiring**, **Salvaged Circuits**, repair kits, food, wool and leather; scrap piles and broken mining drones drop salvage too. Scrap metal smelts into iron nuggets and salvaged wiring into copper (no vanilla ore generates).

| Recipe | Ingredients |
|---|---|
| Repair Kit | 2 scrap metal, 1 salvaged wiring, 1 iron ingot, 1 salvaged circuit |
| Diagnostic Console | 5 scrap metal, 1 glass pane, 2 salvaged circuits, 1 redstone |
| Repair Station | 5 scrap metal, 1 iron ingot, 2 salvaged wiring, 1 salvaged circuit |
| Rusted Panel (x2) | 4 scrap metal; a panel breaks back down into 2 scrap metal |
| Multitool | 2 iron ingots, 1 salvaged circuit, 1 salvaged wiring, 3 scrap metal |
| Navigation Console | 2 glass panes, 1 compass, 2 salvaged circuits, 1 salvaged wiring, 3 scrap metal |
| Scrap Sensor | 1 compass, 1 salvaged wiring, 2 scrap metal, 1 battery cell (recharge: sensor + battery cell) |

The **Scrap Sensor** is the first finder on the dead Earth: a click names the nearest ruin of the mod within about 640 blocks (40 chunks), with its distance and bearing, and sets the compass strip on it for two minutes. Standing at one (within 40 blocks) it names it and points on to the nearest ruin of another kind. 5 s cooldown, 64 uses. Code: `salvage/ScrapSensor` (one `findNearestMapStructure` over every structure of the mod).

## Hidden faults, diagnostics and test hops

A worn subsystem (below 70%) can pick up a **hidden fault** at every landing (up to 50% chance at 0%). Hidden faults show nowhere, but they add to the **takeoff risk**: a fault in the engine, fuel/energy or landing/launch unit, or one of those below 40%, can make a takeoff fail. A failed takeoff is an explosion at the launch site (it hurts creatures but breaks no blocks), the ship stays where it is and takes heavy damage (engine and landing unit -30, hull -20, everything else -10).

- **Diagnostic Console** (inside the ship): right-click to scan. Each hidden fault is found with 50% + half the navigation/comms condition. The scan lists the known faults and estimates the takeoff risk, but only from what it found. One scan per minute.
- **Test hop**: sneak + right-click the console twice within 5 seconds. The ship lifts off and lands back on the spot (10 s + 15 s + 5 s). Every hidden fault breaks out as an incident (as many as the incident limit allows), the takeoff risk is halved and the ship wears half as much.
- Known faults are marked with a red warning sign on the HUD. A repair kit at the station fixes, in this order: the most urgent incident, a known hidden fault, the worst subsystem.

## Repair minigames

Using a repair kit on an incident opens a minigame; the server checks the answer, and only a correct one fixes the incident and uses up the kit. A failed repair costs the subsystem 5% and the incident stays. The game does not pause, and the kit must stay in the main hand. The worse the damaged subsystem, the bigger the board.

| Incident | Minigame |
|---|---|
| Short circuit | **Wiring**: join each coloured terminal on the left to the same colour on the right |
| Overheating | **Valve**: close the valve (button or space) while the sweeping needle is in the green band, once per round |
| Leak, pressure loss | **Pressure**: move units through the valves until every tank sits on the yellow line, within a move limit |
| Fire | none: the kit puts it out |

**Multitool** (craftable, 48 uses): held in the off hand during a repair, a light fault (subsystem at 40% or above) is fixed without a minigame, and harder ones get a smaller board.

## Navigation and travel

The **Navigation Console** (inside the ship; craftable: glass panes, a compass, salvaged circuits, wiring and scrap) opens the star chart: the Solar System as an orrery strip, every destination with its travel time for this ship's engine, the current launch window and a launch button.

- **Time:** one real day of travel is 2400 ticks (the agreed 10x speed-up). The engine tier divides it (x1, x3, x10, x30, x60, x100, x300; `/iss ship engine <1-7>` for testing; tiers 4-7 are the mothership's drive kits). Outside the launch window the trip takes up to 50% longer; the console counts down to the next best window. With the first engine the Moon is ~6 minutes away, Mars ~7 hours.
- **Destinations now:** surface flights on Earth (`/iss ship fly <x> <z>`) and a **free-return loop around the Moon** (out, around and back home, ~12 minutes with the first engine). The other bodies are listed with their times but locked until their worlds exist.
- **Travel events** (flights over two minutes, rolled once a minute from the flight's seed): **meteor shower** (right-click the navigation console within 30 s to steer clear, costs a little fuel; otherwise the hull and sensors take hits), **solar flare** (electronics and life support damaged), **system failure** (an incident on the worst subsystem), **drifting wreck** (salvage drifts in through the airlock), **strange signals** (fragments of what happened to the other expeditions).
- Time follows the world's game time: if the server pauses, so does the journey.

The ship save is format version 6 (adds the engine tier, the flight plan, the landing dimension and the last surface site).

## Earth orbit and the ISS

Choose **Earth Orbit (ISS)** on the navigation console: the ship climbs to orbit (30 s with the first engine) and docks at the derelict International Space Station in the orbit dimension. From orbit, choose **Earth** to come back down to the last landing site; the Moon loop returns to where it started.

- **Orbit:** black sky with the sun, moon and stars, a day-night cycle, no mobs. **Microgravity:** gravity at 15% and no fall damage. Inside the ship the stabiliser gives artificial gravity; below 20% the ship's gravity drops too.
- **Vacuum:** without all four space suit pieces and oxygen, the air runs out in about 15 seconds, then you drown.
- **Space suit** (helmet, suit, trousers, boots; craftable, or found on the ISS): the suit is the oxygen tank, one point per second in vacuum, about ten minutes full. Inside the ship, with life support at 20% or more, it refills quickly. An O₂ gauge shows above the hotbar; in orbit without a sealed suit the HUD flashes a vacuum warning.
- **The ISS:** built on the first docking. Harmony with the docking port and platform, then Destiny, Unity and the gold-foil Russian segment (Zarya, Zvezda); windows with the Earth's limb, ceiling lights, breached hull plates, the main truss with two masts and four solar wings with missing cells. Six supply containers hold salvage, food, suit parts and multitools. Every station block can be mined for salvage.

| Recipe | Ingredients |
|---|---|
| Space Helmet | 2 scrap metal, 1 salvaged circuit, 2 wool, 1 glass pane |
| Space Suit | 5 wool, 2 salvaged wiring, 1 iron ingot, 1 scrap metal |
| Space Suit Trousers | 6 wool, 1 scrap metal |
| Space Boots | 2 wool, 2 scrap metal, 2 leather |

## The Moon

Choose **Moon** on the navigation console (from Earth or from orbit): the ship lands in the Sea of Tranquility, between Apollo 11 and the ruins of Tranquility Base. From the Moon you can fly to Earth orbit or straight back to Earth. A leg takes as long as the distance between the two places (surface 0, orbit 0.25, Moon 3 real days), with the Moon's launch window.

- **World:** 5500 blocks across. Rolling grey regolith highlands and dark maria (mare regolith over basalt), impact craters with raised rims (young ones with bright ejecta and rays), helium-3 rich regolith near the surface, ilmenite (titanium ore) in the mare basalt.
- **Sky:** black, the stars always out, and the dead Earth hanging at a fixed point (the Moon is tidally locked), going through its phases. A lunar day lasts 2.95 Minecraft days, with long, dark nights.
- **One-sixth gravity, vacuum:** the space suit is needed.
- **Relics** at the real Apollo landing sites (11, 12, 14, 15, 16, 17, at their selenographic coordinates): descent stages with legs, ladder and engine bell, faded flags, experiment packages, lunar rovers on 15–17. **Tranquility Base:** half-buried habitat ruins east of Apollo 11, with supplies, a solar field, and data terminals telling the base's last days.

## The Earth in the sky

A mixin into vanilla's sky renderer draws the dead Earth (dust storms drifting over brown continents and dark oceans, eight lighting phases) with vanilla's own celestial pipeline: in orbit it fills the sky below, on the Moon it hangs in the sky and vanilla's moon is hidden.

## The dead Earth

A new world is the dead Earth: only the Overworld exists (no Nether, no End), the seas have dried out, and all vanilla biomes are replaced by twelve of the mod's own: ash desert, dried seabed, petrified forest, irradiated crater, frozen megalopolis, acid swamp, junk mountains, salt flats, deep canyons, oasis (the last living place), abandoned farmland and oil field. No vanilla animals, monsters, patrols, traders or phantoms spawn (the Earth has its own creatures, below), and no vanilla ore generates: the caves and deepslate stay, the ores are the space programme's (bauxite, titanium, uraninite, spodumene, monazite, oil shale; silica sand and lithium salts on the surface). Iron and copper come only from salvage (smelt scrap metal and salvaged wiring). The acid swamp's water burns and the irradiated crater makes you sick unless you wear the full space suit.

Materials make components (titanium plate, solar cell, battery cell, rare earth magnet, uranium fuel rod), titanium tools, and the engine upgrades: right-click the navigation console with an **Ion Drive Kit** (tier 2) or a **Fusion Drive Kit** (tier 3, needs helium-3 regolith from the Moon) while the ship is landed.

Structures: small and large bunkers, a space centre, research lab and station, seed bank, terraformer, solar farm, dam, radio tower, hospital, barracks, airport, oil pumpjacks, farmhouses, crashed cargo capsules, satellites and rocket stages, mining drone sites, three failed colonies, dry shipwrecks, whale skeletons, a dead city and a metro network (jigsaw). A new world starts next to the ship, half buried where it came down, with a supply barrel; its hatch is already the ship's landing site.

Existing worlds keep their old terrain; only new worlds get the dead Earth.

## Kármán spaceport and big structures

The start barrel holds an explorer map to the nearest Kármán spaceport and the two manuals. The facility cabinets work only inside a Kármán spaceport (`spaceport/SpaceportGuide.java` finds the structure's piece, its origin and rotation, and turns template positions into world positions): each checklist says which facility is next and how far and in which direction its cabinet is, and every material line names where to get it. Elsewhere (bunkers, colonies, mothership blueprints) the cabinets are decoration; aboard the mothership they show its status. The mothership's furnishings (truss, crane hook, station glass and windows, lab bench, specimen tank, bunk bed, office desk, vending machine) also have recipes.

Vanilla places a structure only in chunks at most 8 chunks from its start chunk (`ChunkGenerator.createReferences`), so the 460 x 340 spaceport and the 235 x 144 airport were cut off. `worldgen/BigStructures.java` (with `mixin/ChunkGeneratorMixin.java`, after `applyBiomeDecoration`) works the start out for chunks further away (the same pure calculation the start chunk makes, cached), places their share and adds the structure reference. Chunks generated before this fix stay as they were.

## Space crane and mothership modules

The mothership is a wheel 120 blocks across (`tools/worldgen/wheel_ship.py` writes every section's and module's blueprint): a hub on an axle (keel), the drive under it (engines), and a ring of twelve two-deck sectors, each with its own spoke into the hub. The ten sections build the hub and eight sectors (bridge, quarters, gateway with the docking port, farm, life support, reactor, hangar, laboratory); the four modules fill the ring's last gaps, and with all four the ring is whole. A doorway to an empty gap is glazed until its module is built. A mothership launched as the old tube hull is rebuilt as the wheel at the next start (`Mothership.migrate`: chest contents go to chests on the hub's upper deck; the research ship and the docked small ship are moved).

The space crane console in the mothership's hangar (`spaceport/SpaceCrane.java`, placed beside the hangar console, also in ships launched before it existed) takes the materials for the four modules directly and builds them, 40 blocks a tick, wherever the mothership is. Radiation shielding (the storm shelter sector): solar flares and micrometeor showers cause no faults. Extra tanks and cargo hold (the cargo sector, tanks on its roof): journeys a quarter shorter. Observation dome and lab (a glass-vaulted sector with a dome): the telescope lists the bodies at the station and every route with its time and engine tier. Solar and RTG wing (the power sector, a solar wing reaching out of the ring): no power bus faults.

## Beyond Neptune

Pluto, Charon, the Kuiper belt (mothership tier 6) and the Oort cloud (tier 7), from `tools/worldgen/make_outer_planets.py` (terrain styles `glacier_plain`, `ice_mountains` and `blades` in `MoonTerrainFeature`, the `icy_field` feature for the floating ice worlds) and `tools/worldgen/kuiper_sites.py` (Tombaugh depot, a scout wreck in Tartarus Dorsa, Charon relay, Arrokoth watch with New Horizons, the Seed Sower beacon). Pluto and Charon hang fixed in each other's sky. All four are extremely cold. Logs 40-44 (`tools/lore/kuiper_logs.py`) follow the Seed Sower towards Proxima Centauri.

## The Proxima Centauri system

Revealed on the console by the Seed Sower beacon's log in the Oort cloud (log 43, `Discoveries`); the mothership's turbo drive (tier 7) reaches it. Proxima b (`tools/worldgen/make_proxima.py`) uses the vanilla overworld generator and biomes under a red dwarf (the vanilla sun and moon are hidden by `SkyRendererMixin`), with breathable air (`Worlds.breathable`). Its landing is found at server start on the nearest open plains or savanna from the biome source alone (`space/ProximaLanding.java`; `World.landX/landZ` are overridden for it), and Redwell, a walled village-style city 256 blocks across (`tools/worldgen/proxima_city.py`: the Sky Circle the shuttle lands on, a temple with a bell tower, the market round the red well, town hall, smithy, inn, granary and windmill, orchard, fields, stables and paddocks, a ring street and a grid of lanes lined with 110 furnished houses in five styles), is placed there and peopled with villagers, golems, cats and penned animals (`space/ProximaCity.java`). The Seed Sower's hull lies in the meadows west of it (`tools/worldgen/proxima_sites.py`). Proxima d (scorched, airless, radiation; flare crystal) and Proxima c (a heavy frozen super-Earth; cryo pearl ice) each carry a Vael outpost (`tools/worldgen/vael_sites.py`: the flare harvester, the listening array). Logs 45-47 end the Seed Sower story.

## Umbra and the Vael (side quest)

Log 49 on Proxima c's listening array reveals Umbra, a black hole at the edge of the system (`umbra` dimension: a void world from `make_proxima.py`, the black hole drawn by `SkyRendererMixin`). The Vael's Halo station rides it: a deck 150 blocks across with a dock, a market of kiosks, 16 suites, a garden dome and an observatory (log 50). The Vael (`creature/Vael.java`, five roles: provisioner, artificer, archivist, builder, concierge) trade in graviton chips; a habitat key claims a suite at its habitat console (`content/HabitatConsoleBlock.java`, `vael/UmbraHomes.java`), which sets your respawn there. People and the void rescue: `vael/UmbraStation.java`. Items: graviton chip, flare shard, cryo pearl, lumen fruit, singularity lens (a short blink); blocks: the Vael building set, lumen soil and moss, glow frond, flare crystal, cryo pearl ice (`content/VaelBlocks.java`, art from `tools/art/make_vael_assets.py`).

## Vael standing and their tongue

Every player has a standing with the Vael (`vael/VaelStanding.java`, saved data): Outcast below -30, Stranger, Visitor 20, Guest 60, Friend 140, and Kin (Vael'shi) once the Council has sworn them in (260 and the three tasks). Right-clicking a Vael opens its panel (`vael/VaelPanels.java`): the greeting as the player reads it, the standing bar, today's caps, the price for this tier and what the next tier brings; Trade (the vanilla merchant screen, offers drawn up for the tier and priced through the special price diff: +25%/+50% for strangers, -10/-20/-30% for Guests, Friends, Kin), Talk, Gift, Tasks.

- **Gains:** a trade +1 (six a day), gifts from the hand by worth and the role's taste (eight a day), three requests a day (`VaelPanels.REQUESTS`, standing and chips), the long tasks +30/+40/+60, greeting them in their tongue +2 a day.
- **Offences** (`vael/VaelRelations.java`): a blow -15, a killing -60; breaking a container (-8) or Vael-made block (-3) on the station or in the city when a Vael within 24 blocks sees it (the first time a day a warning; one's own suite and penthouse excepted). An Outcast is refused and hunted by wardens (a sixth, non-trading role with a melee goal, `Vael.WARDEN`), two at a time while on the deck; penance (16 chips, or 8 flare shards and 4 cryo pearls) makes them a Stranger again.
- **Vael'eth** (`vael/VaelTongue.java`): 61 words in five grades, written one glyph per letter; 37 phrases (greetings by tier, market calls by role, ambient talk, the tasks, the Council). A word is clear if its grade is within the tier's understanding (Visitor 1, Guest 3, Friend 4, Kin 5) or learnt; unknown words render as glyphs, a fully understood phrase as its sentence. Five hearings teach a word at most one grade above the tier; the Vael speak to passing players; archivists give a daily lesson; the primer lists every word.
- **Tasks:** data cores from five shuttle wrecks past the city's rim (`vael/VaelWrecks.java`: built when a player comes near, with a debris trail from a gap in the railing, a light plume, a memory socket that gives each player one core); the collector's parts to the engineers on the boom; the flight recorder of the Tessaral, a long wreck further out whose cracked reactor leaks radiation (`Exposure.Source.REACTOR`). The Council builds a Kin a penthouse on a tower roof with a lift from the lobby (`vael/VaelPenthouse.java`).
- **Tech** (`vael/VaelTech.java`): gravity soles (fitted to worn boots; an air jump by a client payload, a soft fall), the Vael weave (a suit module that is thermal and radiation in one), the gravity lifter (carries a block as a floating falling-block entity; set down or thrown), the singularity cell (a 6 kW grid generator, `PowerGrid.Role.SINGULARITY`). Art: `tools/art/make_vael_standing_assets.py`.
- Test commands: `/iss vael standing|stage|wreck|forget`. Smoke test: `vael/VaelChecks.java`.

## Survey: holomap, scanners, lost expeditions

- **Holomap** (`survey/HoloMap.java`, `survey/Charts.java`): charts the ground a player carrying it walks over (4×4 samples a chunk, shaded by slope and water depth; per-level saved data, shared by the crew), also round the landed ship and each scanner pulse. M opens a full-screen map (`client/survey/HoloMapScreen.java`: pan, zoom about the cursor, waypoints A–L, tracking) with markers for the crew, the ship, sites, known camps, found Vael wrecks, the last death, scanned deposits and the expeditions' signal circles. A minimap and a compass strip for the tracked target are HUD slots (`client/survey/SurveyHud.java`). Player marks: `survey/SurveyMarks.java`.
- **Scanners** (`survey/Scanner.java`): hold to pulse; reads every ore and the `scanner_targets` tag in a ball (16 or 32 blocks), groups one resource within two blocks into a deposit, lists them on a console panel with Follow buttons. Recharged with a battery cell; every pulse may wake hostile mobs within twice its range. The deep scanner's crouching pulse listens for transponders.
- **Lost expeditions** (`survey/Expeditions.java`): SELENE-4 (Moon), ARES-7 (Mars), VEGA (Europa), KRAKEN (Titan), LONGNIGHT (Proxima d); three sites each (craft, camp, a dug-in shelter), planned from the seed in legs off the landing zone, built when a player comes within 200 blocks, marked by a red plume. Transponders give logs (`tools/lore/expedition_lore.py`), crew tags, the lead to the next site, and the mission patch. Art and recipes: `tools/art/make_survey_assets.py`.
- Commands: `/iss survey chart <r>`, `/iss survey expedition list|goto|reset`. Smoke test: `survey/SurveyChecks.java`.

## Weathered structures

`tools/art/make_weathering_assets.py`: the mod's building blocks (floor and wall tiles, asphalt, office carpet, terminal floor, cracked and sooty concrete) get random texture variants derived from their own textures (a cracked or missing tile, a tar patch, an oil stain, a water-stained carpet); eight worn blocks (`content/WeatheredBlocks.java`: weathered, streaked, worn grey and stained white concrete, weathered bricks, rotten planks, dusty glass, scorched hull) are mixed in by rule processors when structures are placed: `processor_list/earth_weathering` on every dead-Earth template pool (glass also knocked out), `space_wear` on the sites of the other worlds (`space/SiteTemplates`). Smoke test: `WeatheredBlocks.check`.

## Music and the light delay

- **Music** (`tools/audio/make_music.py`): thirteen generative pieces composed and synthesised in numpy/scipy (additive and glass pads, FM bells, Karplus-Strong plucks, a soft piano, a bowed voice, a formant choir, drones, a frame drum, a stereo convolution reverb), each with its scale, progression, tempo and arc; the Vael's piece is just-intoned (7th and 11th harmonics) with glides. Stereo Ogg, ~12 MB. Every world's dimension type (and the dead Earth's twelve biomes) sets `minecraft:audio/background_music` to its event (`ModSounds.MUSIC`); Proxima b's vanilla biomes keep their own tunes where they have one.
- **Light delay** (`comms/CommsDelay.java`): chat between players on different worlds is held back by the light time between them, the planets on circular orbits advancing with the travel clock (Moon 1.3 s, Mars 261-1259 light-seconds, Proxima 4.25 years), compressed above 4 s as `4 + 12 ln(s/4)` (Mars about a minute, Proxima 212 s). The ship's interior speaks from its landing site, the mothership from its station. `/iss comms` lists the delays. Smoke test: `comms/CommsChecks.java` (the delays and that every world names music whose tracks are in the jar).

## Gas giant weather and ground patches

`GasDecksFeature` (all four giants, Jupiter included; configured in `tools/worldgen/make_outer_planets.py`) has an optional `weather`: the middle deck's block changes band by band (wavy edges), deck tops billow, small oval vortices with spiral arms, thunderheads with lightning-lit cores and anvils, haze wisps above; calm round the aerostat. `PlanetSurfaceFeature` takes an optional `patch` (block, scale, cut): wide noise-shaped regions of a second ground, used on eleven worlds (tessera on Venus, bright ray ejecta on Mercury, red sulfur on Io, chaos ice on Europa, pink frost on Triton...). The TUTORIAL's map of the worlds is generated from a smoke test log by `tools/docs/site_map.py`.

## Research shuttle

A small walk-in craft that lives in berth 2 of the mothership's hangar (`spaceport/ResearchShip.java`). The fabricator makes its kit; the hangar console (beside the berth) has the hangar crane assemble it. Its helm (sneak: next destination, click: lift off after a 5 s countdown) flies everybody aboard, and its two cargo chests, to any solid body at the mothership's station: the landing zone or beside a known site (`SurveySite`), on flat ground found around it. Choosing the hangar docks it back in its berth. Sneak-clicking the hangar console with an empty hand recalls it empty on autopilot. The survey scanner aboard lists the body's sites with distance and compass direction.

## Creatures of the dead Earth

Eight creatures of the mod's own, each with its own model, animation, sounds and behaviour (`creature/`, client models in `client/creature/`):

- **Rustback boar** – herds; grunts three warnings at a player who comes close (not sneaking, no food in hand), paws the ground and charges; a charge into a wall stuns it. Breeds on potatoes, carrots and beetroot.
- **Ash ram** – flocks on cliffs (steps up a block, jumps high, no fall damage), headbutts when cornered, can be sheared (gray wool, regrows). Breeds on wheat.
- **Acid toad** – hops, keeps its distance, inflates its throat and spits acid globs (damage + poison). Drops acid glands (sealant and battery cell recipes).
- **Sentry drone** – patrols around its post, blinks while locking on, fires three-shot hitscan bursts and orbits its target; smokes when damaged.
- **Survivor** – a person with an axe; fights hounds and crawlers, flees drones, barters food and clean water for salvage, talks.
- **Rot hound** – packs that circle, then rush and leap; howl at night.
- **Scrap crawler** – a three-legged scrap spider that climbs walls and drills armour.
- **Dust moth** – ambient; rests by day, gathers at block light at night.

Biome spawn lists: `tools/creatures/make_creature_data.py` (also writes loot tables, recipes, item models); textures: `tools/art/make_creature_textures.py`; sounds: `tools/audio/make_creature_sounds.py`.

## The long voyage: ship habitat, flybys, events, rest, arcade

- **Habitat** (`ship/ShipLife.java`): CO₂ from every person aboard, scrubbed by the life support unit (its air filter cartridge is its level) and by plants on hydroponic trays; a 120 L water tank drawn on by the crew and refilled through the water recycler's membrane; the power panel on the bridge splits a fuel-sized budget between engine pace, shield, life support and lab. HUD rows for CO₂ and water.
- **Gravity assists** (`client/game/FlybyScreen.java`, server resimulation): Jupiter, Saturn, Venus or the Sun on the mothership's legs, worth up to about 40% of the rest of the leg; the corona sampler brings back solar plasma crystals from a close Sun pass.
- **Stars**: the Sun (the weightless Helios observatory), Rime (Toliman's ice moon with a subsurface sea) and Hollow (the cave world of Alpha Centauri B); `worldgen/SubsurfaceOceanFeature`, `worldgen/HollowCavernsFeature`, `tools/worldgen/make_alpha.py`.
- **Lab and telescope** (`science/`): spectrum matching against twelve elements' real lines, crystal growing (resonator crystal), blink comparison at the telescope (sky survey, coronagraph, discoveries).
- **Voyage events** (`spaceport/VoyageEvents.java`): region-weighted rates, solar storms, derelict distress cabins with logs, vent infestations cleared with the vent drone (`client/game/VentDroneScreen.java`, a raycaster).
- **Rest** (`ship/Hibernation.java`, `ship/Exercise.java`): cryo pods with wear and faults (the whole crew asleep speeds travel ×3), treadmill and exercise rig rhythm games against deconditioning, radio traffic with light-time stamps (`spaceport/RadioTraffic.java`), the ship log in the codex.
- **Arcade** (`arcade/Arcade.java`): a cabinet built from parts, three cartridges (Orbit Courier, Wreck Runner, Hull Patcher; `client/game/*Screen.java`) and a per-world high-score table.
- **Umbra's Ring** (`worldgen/UmbraCityFeature.java`): a walkable Dyson ring round the city at r 920-984 (promenade, arcology band, shield wall, ribs), four bridges, three lit rings in the sky.
- Smoke test: `ship/VoyageChecks.java`.

## Creatures of Alpha Centauri and the sonic deterrent

`creature/AlienSpawns.java` brings them near players (none on peaceful, none near a singing deterrent):
- **Deep Choir** (`creature/DeepChoir.java`, Rime's sea): a ~13-block armoured leviathan (320 hp) that circles its home, rams swimmers and sings (darkness and nausea within 36 blocks of the water).
- **Burrower** (`creature/Burrower.java`, Hollow): swims through rock under its prey with tremors, erupts mouth first (16 damage, thrown up) and dives back; only hurt while out of the rock.
- **Brine eel** and **cave glider**: small hunters of swimmers and of light-carriers.
- **Defence**: the **sonic deterrent** block (`creature/SonicDeterrentBlock.java`), charged with a resonator crystal (6 steps) or a choir pearl (12), pulses every 2 s: giants within 48 blocks turn away, nothing spawns within 64. The **hand resonator** turns giants within 20 blocks for 15 s. Drops make scale plating, the tooth blade, leather and phantom membrane.
- Models: `client/creature/ChoirModel`, `BurrowerModel`, `EelModel`, `GliderModel` (segmented, drawn at 2.5× for the giants); textures: `tools/art/make_alien_creatures.py`.

## Solar giants and the telescope sky viewer

- **Giants** (`creature/AlienSpawns.java`): the sky whale (Jupiter's decks), sulfur colossus (Io), ice medusa swarms (Europa's sea), dune trap (Titan's sand), acid swarm (Venus' clouds); the Deep Choir reworked.
- **Gas giants**: twelve new cloud blocks, six-belt weather with volume and deep haze on Saturn, Uranus and Neptune; Saturn looms overhead from the rings.
- **Sky viewer** (`science/SkyCatalog.java`, `science/SkyView.java`, `client/game/SkyViewerScreen.java`): stars, galaxies (Andromeda and neighbours), nebulae, planets with phases; photos into an album; catalogue advancements.
- **Helios approach** (`space/StarWell.java`): the Sun grows as 1/distance, pulls by the inverse square, heat and radiation rise, and there is a point of no return.

## The deep field: seeded star systems

- `space/DeepSystems.java`: four systems generated from the world seed (names, class, 5-13 light-years, a hazard: heat, flares, radiation or killing cold), synced to clients (`client/DeepNames.java` overlays their names).
- `tools/worldgen/make_deep.py` (dimensions, noise, biomes), `tools/worldgen/deep_sites.py` (a Sower probe on each: fallen, drowned, on a crater rim, overgrown).
- Discovered with the telescope from another star; reached only by the mothership at tier 7. The navigation list shows only visited, reachable or discovered destinations.

## Deep-space stations

- `spaceport/Stations.java` (SavedData, the `outpost` dimension), blueprints from `tools/worldgen/station_modules.py`.
- Seven sites (Earth, Mars, Jupiter and Saturn orbit; Proxima b, c, d). Founded from the mothership's crane panel; ten modules (living, factory, storage, greenhouse, solar, reactor, lab, dock, defence, medbay).
- Power by distance from the Sun plus reactor rods; daily production, wear, faults, meteor hits; service (repair board, overhaul, refuel, rest); a shuttle between stations for refined fuel; catch-up of up to 30 days.

## The Elders' vaults

- `ruins/ElderVaults.java`, `tools/worldgen/elder_vaults.py`: two halls older than the Vael, in the Kuiper belt and the Oort cloud.
- Three locks round a sealed core: lights-out lamps (diagonals too in the Oort vault), a bell tune played back on four chimes (5 / 7 notes, wrong notes shriek), and a torque balance (mass x arm, 5 / 7 masses; always solvable).
- Earth gravity inside the hall, unbreakable stone, a rich cache, Vael standing and the lore that points to the horizon expedition.

## Terraforming Mars

- `spaceport/Terraforming.java`: four stages (warming, atmosphere, water, life) run from the mothership in Mars orbit; partial deliveries, then 8-20 days of the outside clock to take hold.
- Mars' temperature (`body/Climate.java`), radiation (`body/Exposure.java`) and air (`space/SpaceEnvironment.java`) follow the level; from the water stage the soil darkens and greens round players; at the end the air is breathable.

## Assistant drone

- `creature/AssistantDrone.java`: crafted, bound to its owner; follows, follows across dimensions (on the level-change event; not in stay mode or flat), night vision in the dark, warnings for radiation, heat, cold, air, wounds and dose; collect mode fetches items (rests when the pockets are full); immune to suffocation and drowning; battery charged with battery cells; packs away with its charge.

## The final expedition: the horizon ship

- `vael/HorizonExpedition.java`, the `horizon` dimension, deck blueprint `station_horizon_deck`.
- Lent by the Vael Council at Kin (one singularity cell). Three zones down Umbra's well (photon ring x6, lensed deep x60, horizon's edge x600 time dilation) with their own skies (`client/mixin/SkyRendererMixin.java`).
- The outside clock runs on: the overworld clock advances, the stations and terraforming count by it (`HorizonExpedition.offset`). An overlay shows both clocks; the return reports the time gone by.
- Two endings at the edge (cross over / turn back with the Elders' message): lore terminals `horizon_cross`, `horizon_return`, advancements, ship log.

## Body, Earth weather and infection

`body/`: a per-player `BodyState` attachment (dose in mSv, core temperature, weightlessness, broken leg, infection with germ and course), stepped once a second by `Body`, drawn by the client `BodyHudElement`.
- Sources: radiation from the crater ground, fallout, solar wind, cosmic rays, Jupiter's belts and flares; climate from `Climate`; suit wear from `SuitWear`.
- Medicine is in `MedicalItems`, and the ship has a hospital bed and a medicine cabinet.
- `Infection`: ashlung from spores (ash storms, the acid swamp, a coughing player within 4 blocks) and wound fever from rot hound bites. Stages at 15/40/70/95; antibiotics start a course; the respirator (head slot, clogging filter) or a sealed suit protects.

`weather/EarthWeather` (SavedData) runs overworld-only fronts with a ramp, an omen and a planned next front. The fronts (`Front`) are acid rain, ash storm, blizzard and fallout, each scaled by difficulty.
- Acid rain wears armour and suits, spoils crops, grass, leaves and soil, and ages copper.
- Ash wears suits and can start ashlung.
- Blizzard adds a wind chill.
- Fallout adds dose.

The client adds particles, sounds and fog (`FogRendererMixin`). The `weather_station` block and the 99.9 MHz radio station give the forecast. Command: `/iss weather forecast|<front> [minutes]`. Smoke test: `WeatherChecks`.

## Rovers

`vehicle/`: the 2-seat scout and the 4-seat hauler (solar roof).
- Each has a battery, headlights and cargo, and takes drill and winch attachments.
- `RoverCharger` charges rovers within 4 blocks, drawing 3 kW from its power grid.
- `RoverBay` loads up to two empty rovers parked within 12 blocks into the ship at take-off, and rolls them out on landing.
- Keys: N lights, G horn, V drill, B tow, shift+right click cargo.

Client: `client/vehicle/`. Smoke test: `RoverChecks`.

## Habitats and the power grid

`habitat/`: hull panels, windows, light panels, power ports (a full block the grid passes through), airlock hatches (shut themselves after 3 s; stacked hatches open together), oxygen generators and hydroponic trays, and three kits (`HabitatKit`: habitat with airlock, greenhouse, airlock) that unfold a planned build in front of the player.

`Habitats` floods each oxygen generator's room once a second: every block that is not a full block lets air through, and the room is sealed if it closes within 1500 cells. Generators sharing a room share its pressure.
- **Pressure:** a powered generator makes 2 m³/s of oxygen from water (one unit per m³). Losses are 0.08 m³/s seepage and 0.03 m³/s per person; each crop on a hydroponic tray in the room gives 0.03 back.
- **Breach:** a breached room vents 34% a second. Alarm, a vapour jet at the hole (found as the first cell outside the old walls), and a pull on nearby players.
- **Storage:** pressure and water live in the generator's `MachineStore` entry.
- **Inside a room at 50% pressure or more:**
  - `SpaceEnvironment` lets players breathe and refills suits;
  - `Climate` gives 20 °C;
  - `Exposure` multiplies the dose by 0.4;
  - `Infection.airSealed` is true.
- **Trays:** crops on a tray in a vacuum die.

`salvage/PowerGrid` now also has the RTG (`UrbanBlocks.RTG`, 1.5 kW, and a dose of 0.4/d² mSv/s within 3 blocks via `Habitats.rtgDose`), and consumers beyond the recycler: oxygen generator, hydroponic tray and rover charger. Any registered consumer gets its grid solved every 10 ticks (`Machines.solve`, `Machines.supplied`). Diesel only burns where there is air (`PowerGrid.breathes`). The rover charger only charges with power.

Assets: `tools/art/make_habitat_assets.py`. Smoke test: `HabitatChecks` pressurises a kit habitat on the Moon on two RTGs, then knocks out a wall and checks that the leak is found.

## Survivor camps and radio

`camp/`: the `survivor_camp` structure (`tools/worldgen/make_structures.py`) has a `camp_board`. Its block entity ticks the camp kept in the `survivor_camps` SavedData:
- 16 names and mottos;
- per-player reputation in five tiers (enemy < −20, stranger, known 15, trusted 50, one of us 120);
- 16 tiered trade offers with stock and a restock;
- three jobs: deliver, cull near the camp, and find the missing scout (a site generated when a player comes within 72 blocks);
- four resident survivors with a home, and replacements;
- raids by hounds (night), crawlers or drones (day), with credit for helping.

Killing a resident costs −45, and below −20 the camp's survivors attack. The board pages are `ConsolePanel`s (`CampPanels`).

`Radio` (field radio item, radio set block) has a dial from 88.0 to 108.0 MHz. Stations:
- 91.4 emergency loop;
- 96.8 camp call (range 1500 handheld / 4000 set);
- 99.9 weather;
- 103.3 numbers station, which reads the nearest of 24 seed-placed caches and buries it on first reading, under an iron-bar mast with a lightning rod (`chests/number_cache`);
- 107.1 Vael, only around Proxima/Umbra.

Within 0.2 MHz the signal is garbled. Commands: `/iss camp standing <n>|raid`. Smoke test: `CampChecks`.

## Ship HUD

Inside the ship a panel in the top-left corner shows the flight phase and countdown, the condition of the eight subsystems (green at 70% and above, amber 20-69%, red below 20%, with the percentage) and the active incidents with their time left (they blink in the last 15 seconds). The server sends the status once per second, immediately when something changes, and as soon as a player enters the ship; the client only draws it. The old action bar countdown is gone.

## Objectives and the HUD editor

- An objective card (top right) shows the current chapter, the next goal with a short "what and where", a progress bar for multi-step goals, and one line for each open side track (mothership, Umbra/Vael). Objectives complete by themselves from world state (places visited, items held, spaceport/mothership progress, drive tiers, discoveries) and are shared by the whole world; a banner and a sound celebrate each one.
- **O** opens the journal: chapters on the left, every objective with its description and progress on the right; it can hide the card and opens the HUD editor.
- **H** opens the HUD editor: drag to move, scroll to scale, right-click to hide. It covers the mod's HUD pieces and the vanilla hotbar, health, food/air, effects, boss bar and scoreboard. Saved to `config/intersolarsystem-hud.json`.

## Codex and backpack

Two slots above the offhand in the inventory (beside the armour in the creative inventory tab): the **codex**, a book that cannot leave its slot (click it or press K), and a **backpack** slot (right click it to open the backpack without holding it). The codex lists the mod's items, worlds and creatures: discovered when first carried, visited or seen; researched at a lab bench (items), by landing (worlds) or by a kill (creatures). A researched item shows what it is made from, smelts into and goes into, read from the server's recipes. Code: `gear/` (attachments `codex` and `backpack`, both kept on death), `mixin/InventoryMenuMixin` (slots 46 and 47), client `gear/`. Test command: `/iss codex research|discover|reset`.

## Ship classes

An expansion kit, used anywhere inside the ship, opens a doorway in the right wall of the living section and builds a wing (7 × 5 × 10 inside) that also changes the ship's class: the **cargo bay kit** (cargo/mining ship: double chests, barrels, crates; hull wear halved), the **lab module kit** (research vessel: a lab bench, a brewing stand and greenhouse beds under grow lights; no life-support wear) or the **observation deck kit** (scout: a glass wall and roof with seats; navigation and stabilizer wear halved). One wing per ship; the shell is protected and comes back with the doorway after a repair. Code: `ship/ShipWing`, `ShipWear.forTransition(to, kind, hull)`. Test command: `/iss wing cargo|lab|observation`.

## Oil refining

A **refinery module** beside a recycler distils bitumen, oil shale and tar sand fed to it into **refined fuel** (refuels the ship at the repair station, +25 fuel/energy; burns longest in a diesel generator; +8 propellant at a spaceport) and **plastic** (water canisters, a backpack, air filters). Code: `salvage/Machines#refine`; art and recipes: `tools/art/make_refinery_assets.py`.

## Advancements

Vanilla's advancement tabs are switched off (overridden with impossible, display-less entries; recipe unlocks stay). The mod has four tabs, generated by `tools/progress/make_advancements.py`: **InterSolarSystem** (one advancement per story objective, granted to everyone when the world finishes it), **Earthly Life** (hidden until you sleep in a bed on Proxima b; trading, farming, breeding, fishing in Redwell, the city's logs) and **Vael Life** (hidden until you claim a Halo suite; tokens, trade, lens, lumen fruit, garden, observatory, the standing tiers up to Kin, thirty words, the three tasks, gravity soles). Doing both unlocks the hidden *Citizen of Two Worlds* challenge. **Pathfinders** (holomap, charting, scanners, rich veins, the transponder signal, each lost expedition and all five).

## Development notes

- **Art standard:** every block, item, structure and mob is detailed and shaped where it can be: models built from elements instead of plain cubes, facing directions, random texture variants, animated textures, shading and outlines in the pixel art. Textures come from `tools/art/make_textures.py`, block models and blockstates from `tools/art/make_models.py`, and `tools/art/render_model.py <model> <out.png> [facing]` renders an isometric preview without the game. `AssetsTest` validates all models, blockstates, item definitions and textures.
- **Translations** live in one table, `ModLangTable` (all three languages per key). After editing it run `python3 tools/sync_lang.py` (or `./gradlew runDatagen`); `LangTableTest` fails if the committed lang files are out of date.
- **Recipes** are plain data files in `src/main/resources/data/intersolarsystem/recipe`.
- **CI** (`.github/workflows/build.yml`) builds, runs the unit tests and a dedicated-server smoke test that loads all recipes, loot and models and fails on any error from the mod.
- **Client screenshots** (`.github/workflows/client-test.yml`, `src/gametest`): on every push a real client starts in a virtual display, builds the ship interior, the ISS and the Moon sites, opens every screen, and takes screenshots; they are published to the `ci-screens` branch.
- **API probe** (`.github/workflows/api-probe.yml`, run manually): prints the real 26.3 signatures of the classes listed in `tools/api-probe.txt` to the `ci-probe` branch, so code is written against the actual API.
