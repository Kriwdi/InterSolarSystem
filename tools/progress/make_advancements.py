"""Writes the mod's advancements, and hides vanilla's (a dead Earth has no use for them).

Three tabs:
  story/   the journey; one advancement per main-story objective (granted by progress.Objectives when the world
           finishes the objective), plus the two side tracks' first steps.
  redwell/ "Earthly life" on Proxima b: hidden until the player sleeps in a bed there. Vanilla triggers, all limited
           to Proxima b, plus logs read in the city (granted by code).
  vael/    "Vael life" on the Halo: hidden until the player claims a suite. Mostly granted by code.
Run: python3 tools/progress/make_advancements.py  (also writes rows.txt: lang rows for tools/add_lang_rows.py; feed
them in once, then delete it)
"""
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "src/main/resources/data/intersolarsystem/advancement"
VANILLA_OUT = ROOT / "src/main/resources/data/minecraft/advancement"
MC_JAR = Path.home() / ".gradle/caches/fabric-loom/26.3/minecraft-common.jar"
NS = "intersolarsystem"

IMPOSSIBLE = {"done": {"trigger": "minecraft:impossible"}}


def where(dim):
    return {"type": "minecraft:entity_properties", "entity": "this",
            "predicate": {"minecraft:location": {"dimension": f"{NS}:{dim}"}}}


VANILLA_ITEMS = {"bell", "bread", "wheat", "string", "fishing_rod", "red_bed", "wheat_seeds", "emerald", "oak_sapling",
                 "filled_map", "compass", "lead", "ender_pearl", "spyglass", "snowball"}


def item(i):
    if ":" in i:
        return i
    return f"minecraft:{i}" if i in VANILLA_ITEMS else f"{NS}:{i}"


def write(path, parent, icon, criteria, frame="task", hidden=False, background=None, desc_key=None,
          requirements=None, xp=0, toast=True):
    display = {
        "icon": {"id": item(icon)},
        "title": {"translate": f"advancement.{NS}.{path.replace('/', '.')}"},
        "description": {"translate": desc_key or f"advancement.{NS}.{path.replace('/', '.')}.desc"},
        "frame": frame,
        "show_toast": toast,
        "announce_to_chat": toast,
        "hidden": hidden,
    }
    if background:
        display["background"] = background
    a = {}
    if parent:
        a["parent"] = f"{NS}:{parent}"
    a["criteria"] = criteria
    a["display"] = display
    a["requirements"] = requirements or [[k] for k in criteria]
    if xp:
        a["rewards"] = {"experience": xp}
    f = OUT / f"{path}.json"
    f.parent.mkdir(parents=True, exist_ok=True)
    f.write_text(json.dumps(a, indent=2) + "\n", encoding="utf-8")


ROWS = []


def lang(path, en, de, hu, den=None, dde=None, dhu=None):
    key = f"advancement.{NS}.{path.replace('/', '.')}"
    ROWS.append(f"{key}|{en}|{de}|{hu}")
    if den:
        ROWS.append(f"{key}.desc|{den}|{dde}|{dhu}")


# ------------------------------------------------------------------------------------------------ story
# (objective id, parent objective, icon, frame, en, de, hu)
STORY = [
    ("board_ship", "root", "ship_hatch", "task", "All Aboard", "Alle an Bord", "Fedélzeten"),
    ("aluminium", "board_ship", "aluminium_ingot", "task", "Light Metal", "Leichtmetall", "Könnyűfém"),
    ("titanium", "aluminium", "titanium_plate", "task", "Hard Shell", "Harte Schale", "Kemény héj"),
    ("ion_drive", "titanium", "ion_drive_kit", "goal", "Ion Wind", "Ionenwind", "Ionszél"),
    ("orbit", "board_ship", "station_hull", "task", "Above the Ash", "Über der Asche", "A hamu fölött"),
    ("moon", "orbit", "lunar_flag", "goal", "Second Footprints", "Zweite Fußspuren", "Második lábnyomok"),
    ("fusion_drive", "moon", "fusion_drive_kit", "goal", "A Small Sun", "Eine kleine Sonne", "Egy kis nap"),
    ("spaceport", "board_ship", "filled_map", "task", "X Marks the Spot", "X markiert die Stelle",
     "Ahol az X van"),
    ("facilities", "spaceport", "control_cabinet", "goal", "Lights On", "Licht an", "Felkapcsolt fények"),
    ("sections", "facilities", "crane_hook", "goal", "The Wheel Takes Shape", "Das Rad nimmt Gestalt an",
     "Formát ölt a kerék"),
    ("launch", "sections", "mothership_helm", "challenge", "Exodus", "Exodus", "Kivonulás"),
    ("mars", "launch", "mars_regolith", "task", "Red Dust", "Roter Staub", "Vörös por"),
    ("belt", "mars", "iridium_ore", "task", "Rubble Field", "Trümmerfeld", "Törmelékmező"),
    ("plasma_drive", "belt", "plasma_drive_kit", "goal", "Plasma", "Plasma", "Plazma"),
    ("jupiter", "plasma_drive", "jupiter_orange_cloud", "task", "King of Planets", "König der Planeten",
     "A bolygók királya"),
    ("hydrogen_drive", "jupiter", "metallic_hydrogen_drive_kit", "goal", "Metal from Gas", "Metall aus Gas",
     "Fém a gázból"),
    ("saturn", "hydrogen_drive", "saturn_gold_cloud", "task", "Lord of the Rings", "Herr der Ringe",
     "A gyűrűk ura"),
    ("deuterium_drive", "saturn", "deuterium_drive_kit", "goal", "Heavy Water", "Schweres Wasser", "Nehézvíz"),
    ("ice_giants", "deuterium_drive", "neptune_methane_cloud", "task", "Blue and Bluer", "Blau und blauer",
     "Kék és még kékebb"),
    ("pluto", "deuterium_drive", "pluto_water_ice", "task", "Not a Planet", "Kein Planet", "Nem bolygó"),
    ("turbo_drive", "pluto", "turbo_drive_kit", "goal", "Silence Speaks", "Die Stille spricht",
     "Megszólal a csend"),
    ("oort", "turbo_drive", "primordial_ice", "task", "The Last Shore", "Das letzte Ufer", "Az utolsó part"),
    ("proxima_found", "oort", "data_terminal", "goal", "The Seeder's Trail", "Die Spur des Säers",
     "A Magvető nyomában"),
    ("proxima_b", "proxima_found", "oak_sapling", "challenge", "A Living World", "Eine lebende Welt",
     "Élő világ"),
    ("proxima_cd", "proxima_b", "flare_crystal", "task", "Older Than the Seeder", "Älter als der Säer",
     "A Magvetőnél is régebbi"),
    ("umbra_found", "proxima_cd", "graviton_chip", "goal", "Darkness Has a Name", "Die Dunkelheit hat einen Namen",
     "A sötétnek neve van"),
    ("umbra_visit", "umbra_found", "vael_light", "challenge", "Event Horizon", "Ereignishorizont",
     "Eseményhorizont"),
    ("research_ship", "launch", "shuttle_helm", "goal", "Little Sister", "Kleine Schwester", "A kishúg"),
    ("modules", "research_ship", "observatory_telescope", "challenge", "Full Circle", "Der Kreis schließt sich",
     "Bezárul a kör"),
]


def story():
    write("story/root", None, "space_helmet", {"tick": {"trigger": "minecraft:tick"}},
          background=f"{NS}:block/ash", toast=False)
    lang("story/root", "InterSolarSystem", "InterSolarSystem", "InterSolarSystem",
         "The Earth is dead. The way out is up.", "Die Erde ist tot. Der Ausweg führt nach oben.",
         "A Föld halott. A kiút felfelé vezet.")
    for oid, parent, icon, frame, en, de, hu in STORY:
        xp = {"goal": 20, "challenge": 60}.get(frame, 0)
        write(f"story/{oid}", f"story/{parent}", icon, dict(IMPOSSIBLE), frame=frame, xp=xp,
              desc_key=f"objective.{NS}.{oid}")
        lang(f"story/{oid}", en, de, hu)
    # Both lives at once: a bed in Redwell and a suite on the Halo (the second criterion granted by code).
    write("story/two_worlds", "story/proxima_b", "compass",
          {"redwell": {"trigger": "minecraft:slept_in_bed", "conditions": {"player": where("proxima_b")}},
           "halo": {"trigger": "minecraft:impossible"}},
          frame="challenge", hidden=True, xp=100)
    lang("story/two_worlds", "Citizen of Two Worlds", "Bürger zweier Welten", "Két világ polgára",
         "Sleep in a bed on Proxima b and claim a suite on the Halo",
         "Schlafe in einem Bett auf Proxima b und beziehe eine Suite auf dem Halo",
         "Aludj ágyban a Proxima b-n, és foglalj lakosztályt a Halón")


# ------------------------------------------------------------------------------------------------ redwell
def redwell():
    here = where("proxima_b")
    write("redwell/root", None, "red_bed",
          {"slept": {"trigger": "minecraft:slept_in_bed", "conditions": {"player": here}}},
          hidden=True, background="minecraft:block/stripped_spruce_log", frame="goal")
    lang("redwell/root", "Earthly Life", "Irdisches Leben", "Földi lét",
         "Sleep in a bed on Proxima b: Redwell is your home now",
         "Schlafe in einem Bett auf Proxima b: Rotbrunn ist jetzt dein Zuhause",
         "Aludj ágyban a Proxima b-n: mostantól Vöröskút az otthonod")
    rows = [
        ("trade", "emerald", {"traded": {"trigger": "minecraft:villager_trade", "conditions": {"player": here}}},
         "Market Day", "Markttag", "Vásárnap",
         "Trade with a Redwell local", "Handle mit einem Einwohner von Rotbrunn", "Kereskedj egy vöröskúti lakossal"),
        ("sow", "wheat_seeds", {"wheat": {"trigger": "minecraft:placed_block", "conditions": {
            "player": here, "location": {"type": "minecraft:match_block", "blocks": "minecraft:wheat"}}}},
         "First Sowing", "Erste Aussaat", "Első vetés",
         "Sow wheat in the soil of Proxima b", "Säe Weizen in den Boden von Proxima b",
         "Vess búzát a Proxima b földjébe"),
        ("breed", "wheat", {"bred": {"trigger": "minecraft:bred_animals", "conditions": {"player": here}}},
         "Farmstead", "Hof", "Tanya",
         "Breed two animals on Proxima b", "Züchte zwei Tiere auf Proxima b", "Szaporíts két állatot a Proxima b-n"),
        ("cat", "string", {"tamed": {"trigger": "minecraft:tame_animal", "conditions": {
            "player": here, "entity": {"type": "minecraft:entity_properties", "entity": "this",
                                    "predicate": {"minecraft:entity_type": "minecraft:cat"}}}}},
         "House Cat", "Hauskatze", "Házi macska",
         "Tame one of Redwell's cats", "Zähme eine der Katzen von Rotbrunn", "Szelídíts meg egy vöröskúti macskát"),
        ("fish", "fishing_rod", {"hooked": {"trigger": "minecraft:fishing_rod_hooked", "conditions": {"player": here}}},
         "Quiet Water", "Stilles Wasser", "Csendes víz",
         "Catch something on Proxima b", "Fange etwas auf Proxima b", "Fogj ki valamit a Proxima b-n"),
        ("bread", "bread", {"ate": {"trigger": "minecraft:consume_item", "conditions": {
            "player": here, "item": {"items": "minecraft:bread"}}}},
         "Daily Bread", "Täglich Brot", "Mindennapi kenyér",
         "Eat bread under the red sun", "Iss Brot unter der roten Sonne", "Egyél kenyeret a vörös nap alatt"),
        ("bell_tower", "bell", dict(IMPOSSIBLE),
         "The Captain's Log", "Das Logbuch des Kapitäns", "A kapitány naplója",
         "Climb the bell tower and read the captain's log", "Erklimme den Glockenturm und lies das Logbuch des Kapitäns",
         "Mássz fel a harangtoronyba, és olvasd el a kapitány naplóját"),
        ("seeder", "data_terminal", dict(IMPOSSIBLE),
         "The Founders' Archive", "Das Archiv der Gründer", "Az alapítók archívuma",
         "Read the archive in the wreck of the Seeder", "Lies das Archiv im Wrack des Säers",
         "Olvasd el az archívumot a Magvető roncsában"),
    ]
    for name, icon, crit, en, de, hu, den, dde, dhu in rows:
        write(f"redwell/{name}", "redwell/root", icon, crit)
        lang(f"redwell/{name}", en, de, hu, den, dde, dhu)
    # Everything a citizen does, in one go.
    citizen = {}
    for name, icon, crit, *_ in rows[:6]:
        for k, v in crit.items():
            citizen[name] = v
    write("redwell/citizen", "redwell/trade", "bell", citizen, frame="challenge", xp=100)
    lang("redwell/citizen", "Citizen of Redwell", "Bürger von Rotbrunn", "Vöröskút polgára",
         "Trade, sow, breed, tame a cat, fish and eat bread on Proxima b",
         "Handle, säe, züchte, zähme eine Katze, angle und iss Brot auf Proxima b",
         "Kereskedj, vess, tenyéssz, szelídíts macskát, horgássz és egyél kenyeret a Proxima b-n")


# ------------------------------------------------------------------------------------------------ vael
def vael():
    write("vael/root", None, "habitat_key", dict(IMPOSSIBLE), hidden=True, frame="goal",
          background=f"{NS}:block/vael_panel")
    lang("vael/root", "Vael Life", "Vael-Leben", "Vael lét",
         "Claim a suite on the Halo station: you wake up above the black hole now",
         "Beziehe eine Suite auf der Halo-Station: Du wachst jetzt über dem Schwarzen Loch auf",
         "Foglalj lakosztályt a Halo-állomáson: mostantól a fekete lyuk fölött ébredsz")
    rows = [
        ("chips", "graviton_chip", {"chip": {"trigger": "minecraft:inventory_changed", "conditions": {
            "items": [{"items": f"{NS}:graviton_chip"}]}}},
         "Hard Currency", "Harte Währung", "Kemény valuta",
         "Get a graviton token", "Besorge dir eine Gravitonmarke", "Szerezz egy gravitonzsetont"),
        ("trade", "flare_shard", dict(IMPOSSIBLE),
         "Between the Stars", "Zwischen den Sternen", "A csillagok között",
         "Trade with a Vael", "Handle mit einem Vael", "Kereskedj egy vaellel"),
        ("fruit", "lumen_fruit", {"ate": {"trigger": "minecraft:consume_item", "conditions": {
            "item": {"items": f"{NS}:lumen_fruit"}}}},
         "Glowing Supper", "Leuchtendes Abendbrot", "Világító vacsora",
         "Eat a lumen fruit", "Iss eine Lumenfrucht", "Egyél egy lumengyümölcsöt"),
        ("garden", "glow_frond", {"planted": {"trigger": "minecraft:placed_block", "conditions": {
            "location": {"type": "minecraft:match_block", "blocks": f"{NS}:glow_frond"}}}},
         "Light Garden", "Lichtgarten", "Fénykert",
         "Plant a glow frond", "Pflanze einen Leuchtfarn", "Ültess el egy fénypáfrányt"),
        ("builder", "vael_hull", {"hull": {"trigger": "minecraft:inventory_changed", "conditions": {
            "items": [{"items": f"{NS}:vael_hull"}]}}},
         "Borrowed Architecture", "Geliehene Architektur", "Kölcsönvett építészet",
         "Get some Vael hull plating from a builder", "Besorge dir Vael-Rumpfplatten bei einem Bauer",
         "Szerezz vael hajótestburkolatot egy építőtől"),
        ("lens", "singularity_lens", {"lens": {"trigger": "minecraft:inventory_changed", "conditions": {
            "items": [{"items": f"{NS}:singularity_lens"}]}}},
         "Folded Space", "Gefalteter Raum", "Hajtogatott tér",
         "Buy a singularity lens from a master", "Kaufe bei einem Meister eine Singularitätslinse",
         "Vegyél szingularitáslencsét egy mestertől"),
        ("jump", "ender_pearl", dict(IMPOSSIBLE),
         "Ten Blocks at Once", "Zehn Blöcke auf einmal", "Tíz blokk egyszerre",
         "Jump with the singularity lens", "Springe mit der Singularitätslinse", "Ugorj a szingularitáslencsével"),
        ("observatory", "spyglass", dict(IMPOSSIBLE),
         "The Ring of Light", "Der Lichtring", "A fénygyűrű",
         "Read the log in the Halo's observatory", "Lies das Logbuch in der Sternwarte des Halo",
         "Olvasd el a naplót a Halo obszervatóriumában"),
        ("visitor", "graviton_chip", dict(IMPOSSIBLE),
         "A Known Face", "Ein bekanntes Gesicht", "Ismerős arc",
         "Become a Visitor of the Vael", "Werde ein Besucher der Vael", "Légy a vaelek látogatója"),
        ("guest", "habitat_key", dict(IMPOSSIBLE),
         "Guest of the Halo", "Gast des Halo", "A Halo vendége",
         "Become a Guest of the Vael: most of their words become clear",
         "Werde ein Gast der Vael: die meisten ihrer Worte werden klar",
         "Légy a vaelek vendége: a szavaik nagy része érthetővé válik"),
        ("friend", "lumen_fruit", dict(IMPOSSIBLE),
         "Naeth", "Naeth", "Naeth",
         "Become a Friend of the Vael", "Werde ein Freund der Vael", "Légy a vaelek barátja"),
        ("kin", "singularity_cell", dict(IMPOSSIBLE),
         "Vael'shi", "Vael'shi", "Vael'shi",
         "Be sworn in as Kin by the Council of the Halo", "Lass dich vom Rat des Halo als Verwandter vereidigen",
         "Esküdj fel rokonként a Halo Tanácsa előtt"),
        ("tongue", "vael_primer", dict(IMPOSSIBLE),
         "Vael'eth", "Vael'eth", "Vael'eth",
         "Learn thirty words of the Vael tongue", "Lerne dreißig Wörter der Vael-Sprache",
         "Tanulj meg harminc szót a vael nyelvből"),
        ("cores", "data_core", dict(IMPOSSIBLE),
         "Memory of the Fallen", "Erinnerung der Gefallenen", "Az elveszettek emléke",
         "Bring the archivists three data cores from the wrecks beyond the rim",
         "Bringe den Archivaren drei Datenkerne aus den Wracks jenseits des Randes",
         "Vigyél az archivistáknak három adatmagot a peremen túli roncsokból"),
        ("collector", "rare_earth_magnet", dict(IMPOSSIBLE),
         "Out on the Boom", "Draußen auf dem Ausleger", "Kint a gémen",
         "Help the engineers mend the collector", "Hilf den Ingenieuren, den Kollektor zu reparieren",
         "Segíts a mérnököknek megjavítani a kollektort"),
        ("ship", "flight_recorder", dict(IMPOSSIBLE),
         "The Tessaral", "Die Tessaral", "A Tessaral",
         "Bring home the lost ship's flight recorder", "Bringe den Flugschreiber des verlorenen Schiffs heim",
         "Hozd haza az elveszett hajó repülésrögzítőjét"),
        ("boots", "gravity_soles", dict(IMPOSSIBLE),
         "Light on Your Feet", "Leichtfüßig", "Könnyű léptek",
         "Jump twice with gravity boots", "Springe zweimal mit Gravitationsstiefeln",
         "Ugorj kettőt gravitációs csizmában"),
        ("outcast", "minecraft:barrier", dict(IMPOSSIBLE),
         "Keth", "Keth", "Keth",
         "Be cast out by the Vael", "Werde von den Vael verstoßen", "Légy kitaszított a vaelek között"),
        ("caught", "lead", dict(IMPOSSIBLE),
         "Caught", "Aufgefangen", "Elkapva",
         "Fall off the Halo and get caught by its tractor field",
         "Falle vom Halo und lass dich von seinem Traktorfeld auffangen",
         "Ess le a Halóról, és hagyd, hogy a vonósugár elkapjon"),
    ]
    parents = {"lens": "vael/chips", "jump": "vael/lens", "trade": "vael/chips", "builder": "vael/trade",
               "visitor": "vael/trade", "guest": "vael/visitor", "friend": "vael/guest", "kin": "vael/friend",
               "tongue": "vael/visitor", "cores": "vael/visitor", "collector": "vael/cores",
               "ship": "vael/collector", "boots": "vael/guest", "outcast": "vael/root"}
    for name, icon, crit, en, de, hu, den, dde, dhu in rows:
        frame = "challenge" if name in ("caught", "kin", "ship") else "goal" if name in ("friend", "tongue") else "task"
        write(f"vael/{name}", parents.get(name, "vael/root"), icon, crit, frame=frame,
              hidden=name in ("caught", "outcast"), xp=40 if name in ("caught", "ship") else 100 if name == "kin" else 0)
        lang(f"vael/{name}", en, de, hu, den, dde, dhu)


# ------------------------------------------------------------------------------------------------ ship life
def shiplife():
    write("shiplife/root", None, "status_display", {
        "aboard": {"trigger": "minecraft:changed_dimension", "conditions": {"to": f"{NS}:mothership"}}},
        frame="goal", background=f"{NS}:block/station_hull")
    lang("shiplife/root", "Ship Life", "Bordleben", "Hajóélet",
         "Step aboard the mothership: a home that travels", "Betritt das Mutterschiff: ein Zuhause, das reist",
         "Lépj az anyahajó fedélzetére: egy otthon, ami utazik")
    write("shiplife/sleep_aboard", "shiplife/root", "bunk_bed", {
        "slept": {"trigger": "minecraft:slept_in_bed", "conditions": {"player": where("mothership")}}})
    lang("shiplife/sleep_aboard", "Lights Out", "Licht aus", "Villanyoltás",
         "Sleep in a bunk aboard the mothership", "Schlafe in einer Koje an Bord des Mutterschiffs",
         "Aludj egy priccsen az anyahajón")
    rows = [
        ("shiplife/sit", "shiplife/root", "office_chair", "task", "Take a Seat", "Nimm Platz", "Foglalj helyet",
         "Sit down on a chair, bench or seat", "Setz dich auf einen Stuhl, eine Bank oder einen Sitz",
         "Ülj le egy székre, padra vagy ülésre"),
        ("shiplife/storage", "shiplife/root", "locker", "task", "A Place for Everything", "Alles an seinem Platz",
         "Mindennek megvan a helye",
         "Open a locker, cabinet or crate aboard", "Öffne einen Spind, Schrank oder eine Kiste an Bord",
         "Nyiss ki egy szekrényt, iratszekrényt vagy ládát"),
        ("shiplife/fix_fault", "shiplife/root", "repair_kit", "task", "Duct Tape and Hope", "Klebeband und Hoffnung",
         "Szigetelőszalag és remény",
         "Fix a fault aboard the mothership", "Behebe einen Defekt an Bord des Mutterschiffs",
         "Háríts el egy hibát az anyahajón"),
        ("shiplife/coop", "shiplife/fix_fault", "reactor", "challenge", "Two Hands on the Valve",
         "Zwei Hände am Ventil", "Két kéz a szelepen",
         "Seal a reactor coolant breach together, at two stations at once",
         "Dichtet gemeinsam einen Reaktorkühlbruch ab, an zwei Stationen zugleich",
         "Zárjatok el együtt egy reaktorhűtés-szakadást, két állomáson egyszerre"),
        ("shiplife/bestiary", "shiplife/root", "spyglass", "task", "Field Notes", "Feldnotizen", "Terepjegyzetek",
         "Watch a creature long enough to fill its whole bestiary entry",
         "Beobachte ein Wesen lange genug, um seinen ganzen Bestiariumseintrag zu füllen",
         "Figyelj meg egy lényt elég sokáig, hogy a teljes bestiárium-bejegyzése megteljen"),
        ("shiplife/bestiary_all", "shiplife/bestiary", "codex", "challenge", "Naturalist", "Naturforscher",
         "Természettudós",
         "Fill the bestiary entry of every creature", "Fülle den Bestiariumseintrag jedes Wesens",
         "Töltsd ki minden lény bestiárium-bejegyzését"),
        ("shiplife/station_aboard", "shiplife/root", "space_crane_console", "task", "Outpost", "Außenposten",
         "Előőrs", "Step aboard a deep-space station of your own",
         "Betritt eine eigene Tiefraumstation", "Lépj a fedélzetére egy saját mélyűri állomásnak"),
        ("shiplife/station_repair", "shiplife/station_aboard", "repair_kit", "task", "Station Keeping",
         "Stationswartung", "Állomásfenntartás", "Repair a failed module of a station",
         "Repariere ein ausgefallenes Modul einer Station", "Javíts meg egy állomás meghibásodott modulját"),
        ("shiplife/station_shuttle", "shiplife/station_aboard", "refined_fuel", "task", "Commuter",
         "Pendler", "Ingázó", "Take the shuttle from one station to another",
         "Nimm die Fähre von einer Station zur anderen", "Utazz komppal egyik állomásról a másikra"),
        ("shiplife/station_complete", "shiplife/station_aboard", "solar_panel", "challenge", "Ten Spokes",
         "Zehn Speichen", "Tíz küllő", "Complete a station with all ten modules",
         "Vervollständige eine Station mit allen zehn Modulen", "Építs fel egy állomást mind a tíz modullal"),
    ]
    for path, parent, icon, frame, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, xp=50 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


# ------------------------------------------------------------------------------------------------ giants
GIANTS = ["deep_choir", "burrower", "sky_whale", "sulfur_colossus", "dune_trap", "acid_swarm"]


def is_type(t):
    return {"type": "minecraft:entity_properties", "entity": "this", "predicate": {"minecraft:entity_type": t}}


def giants():
    tag = is_type(f"#{NS}:giants")
    write("giants/root", None, "hand_resonator", {
        "hurt": {"trigger": "minecraft:player_hurt_entity", "conditions": {"entity": tag}}},
        frame="goal", background=f"{NS}:block/scale_plating")
    lang("giants/root", "Here Be Giants", "Hier sind Riesen", "Itt óriások élnek",
         "Strike one of the giants of the worlds", "Triff einen der Riesen der Welten",
         "Sebezz meg egyet a világok óriásai közül")
    write("giants/slayer", "giants/root", "tooth_blade", {
        "killed": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": tag}}})
    lang("giants/slayer", "Giant Slayer", "Riesentöter", "Óriásölő",
         "Bring down a giant", "Fälle einen Riesen", "Ejts el egy óriást")
    write("giants/all", "giants/slayer", "choir_pearl", {
        g: {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": is_type(f"{NS}:{g}")}}
        for g in GIANTS}, frame="challenge", xp=100)
    lang("giants/all", "Bigger They Come", "Je größer sie sind", "Minél nagyobb",
         "Bring down every kind of giant: the Choir, the Burrower, the sky whale, the colossus, the dune trap and the acid swarm",
         "Fälle jede Art Riese: Chor, Bohrwurm, Himmelswal, Koloss, Dünenfalle und Säureschwarm",
         "Ejts el minden óriásfajt: a Kórust, a Mélyfúrót, az égbálnát, a kolosszust, a dűnecsapdát és a savköd-rajt")
    write("giants/cold_shoulder", "giants/root", "snowball", {
        "cold": {"trigger": "minecraft:player_hurt_entity", "conditions": {
            "entity": is_type(f"{NS}:sulfur_colossus"),
            "damage": {"type": {"direct_entity": {"minecraft:entity_type": "minecraft:snowball"}}}}}})
    lang("giants/cold_shoulder", "Cold Shoulder", "Kalte Schulter", "Hidegzuhany",
         "Crack a sulphur colossus's crust with a snowball", "Sprenge die Kruste eines Schwefelkolosses mit einem Schneeball",
         "Repeszd meg egy kénkolosszus kérgét hógolyóval")
    rows = [
        ("giants/whale_rider", "giants/root", "bottled_lightning", "task", "Whale Rider", "Walreiter", "Bálnalovas",
         "Climb onto a sky whale's back", "Klettere auf den Rücken eines Himmelswals", "Mássz fel egy égbálna hátára"),
        ("giants/dodge", "giants/root", "leviathan_scale", "challenge", "Matador", "Matador", "Matador",
         "Swim aside from a Deep Choir's charge at the last moment",
         "Weiche im letzten Moment dem Angriff eines Tiefenchors aus",
         "Az utolsó pillanatban ússz félre egy Mély Kórus rohama elől"),
    ]
    for path, parent, icon, frame, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, xp=50 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


# ------------------------------------------------------------------------------------------------ survey
def survey():
    write("survey/root", None, "holomap", {
        "map": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{NS}:holomap"}]}},
        "scanner": {"trigger": "minecraft:inventory_changed", "conditions": {
            "items": [{"items": f"{NS}:resource_scanner"}]}}},
        frame="goal", background=f"{NS}:block/expedition_transponder", requirements=[["map", "scanner"]])
    lang("survey/root", "Pathfinders", "Pfadfinder", "Felderítők",
         "Make a holomap or a resource scanner: find your way, and what is out there",
         "Baue eine Holokarte oder einen Ressourcenscanner: finde deinen Weg und was da draußen ist",
         "Készíts holotérképet vagy nyersanyag-szkennert: találd meg az utad, és ami odakint van")
    rows = [
        ("survey/holomap", "survey/root", "holomap", "Here Be Dragons", "Hier seien Drachen", "Itt sárkányok laknak",
         "Open the holomap", "Öffne die Holokarte", "Nyisd meg a holotérképet"),
        ("survey/cartographer", "survey/holomap", "holomap", "Cartographer", "Kartograf", "Térképész",
         "Chart 256 chunks of ground", "Kartiere 256 Chunks Boden", "Térképezz fel 256 chunknyi területet"),
        ("survey/atlas", "survey/cartographer", "holomap", "World Atlas", "Weltatlas", "Világatlasz",
         "Chart 2048 chunks of ground", "Kartiere 2048 Chunks Boden", "Térképezz fel 2048 chunknyi területet"),
        ("survey/scanner", "survey/root", "resource_scanner", "Ping", "Ping", "Ping",
         "Send out a scanner pulse", "Sende einen Scannerimpuls aus", "Küldj ki egy szkennerimpulzust"),
        ("survey/rich_vein", "survey/scanner", "titanium_ore", "Mother Lode", "Hauptader", "Főér",
         "Find a deposit of sixteen blocks or more", "Finde eine Lagerstätte aus sechzehn oder mehr Blöcken",
         "Találj legalább tizenhat blokkos lelőhelyet"),
        ("survey/signal", "survey/scanner", "deep_scanner", "Is Anyone Out There?", "Ist da draußen jemand?",
         "Van ott valaki?",
         "Hear a lost expedition's transponder with the deep scanner",
         "Höre mit dem Tiefenscanner den Transponder einer verschollenen Expedition",
         "Fogd egy eltűnt expedíció jeladóját a mélységi szkennerrel"),
        ("expedition/first", "survey/signal", "crew_tag", "Still Transmitting", "Sendet noch", "Még ad",
         "Download a lost expedition's transponder", "Lade den Transponder einer verschollenen Expedition herunter",
         "Töltsd le egy eltűnt expedíció jeladóját"),
        ("expedition/selene4", "expedition/first", "mission_patch", "The Ice Is Real", "Das Eis ist echt",
         "A jég valódi",
         "Find all three sites of SELENE-4 on the Moon", "Finde alle drei Orte von SELENE-4 auf dem Mond",
         "Találd meg a SELENE-4 mindhárom helyszínét a Holdon"),
        ("expedition/ares7", "expedition/first", "mission_patch", "Never Dead", "Niemals tot", "Sosem volt halott",
         "Find all three sites of ARES-7 on Mars", "Finde alle drei Orte von ARES-7 auf dem Mars",
         "Találd meg az ARES-7 mindhárom helyszínét a Marson"),
        ("expedition/vega", "expedition/first", "mission_patch", "Someone Down There", "Jemand dort unten",
         "Valaki odalent",
         "Find all three sites of Cryobot Vega on Europa", "Finde alle drei Orte von Cryobot Vega auf Europa",
         "Találd meg a Cryobot Vega mindhárom helyszínét az Európán"),
        ("expedition/kraken", "expedition/first", "mission_patch", "Titan Keeps Everything",
         "Titan bewahrt alles", "A Titán mindent megőriz",
         "Find all three sites of Kraken Shore on Titan", "Finde alle drei Orte von Kraken Shore auf Titan",
         "Találd meg a Kraken-part mindhárom helyszínét a Titánon"),
        ("expedition/longnight", "expedition/first", "mission_patch", "Sha Ren", "Sha Ren", "Sha ren",
         "Find all three sites of Long Night on Proxima d", "Finde alle drei Orte von Long Night auf Proxima d",
         "Találd meg a Hosszú Éj mindhárom helyszínét a Proxima d-n"),
        ("expedition/all", "expedition/first", "mission_patch", "No One Left Behind", "Niemand bleibt zurück",
         "Senkit sem hagyunk hátra",
         "Bring home the story of all five lost expeditions",
         "Bringe die Geschichte aller fünf verschollenen Expeditionen heim",
         "Hozd haza mind az öt eltűnt expedíció történetét"),
    ]
    for path, parent, icon, en, de, hu, den, dde, dhu in rows:
        name = path.split("/")[1]
        frame = "challenge" if name in ("all", "atlas") else "goal" if path.startswith("expedition/") \
            and name != "first" else "task"
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame,
              xp=200 if name == "all" else 60 if frame == "goal" else 0)
        lang(path, en, de, hu, den, dde, dhu)


def hide_vanilla():
    """Vanilla's tabs go: every displayed advancement becomes an impossible one with no display (recipes stay)."""
    with zipfile.ZipFile(MC_JAR) as jar:
        names = [n for n in jar.namelist() if n.startswith("data/minecraft/advancement/") and n.endswith(".json")
                 and "/recipes/" not in n]
    for n in names:
        f = VANILLA_OUT / n[len("data/minecraft/advancement/"):]
        f.parent.mkdir(parents=True, exist_ok=True)
        f.write_text(json.dumps({"criteria": {"never": {"trigger": "minecraft:impossible"}}}) + "\n")
    return len(names)


# ------------------------------------------------------------------------------------------------ sky
def sky():
    write("sky/first_photo", None, "observatory_telescope", dict(IMPOSSIBLE), frame="goal",
          background=f"{NS}:block/station_glass")
    lang("sky/first_photo", "Plate One", "Platte eins", "Első lemez",
         "Photograph something in the telescope's sky viewer", "Fotografiere etwas im Himmelsbetrachter des Teleskops",
         "Fotózz le valamit a távcső égbolt-nézőjében")
    rows = [
        ("sky/andromeda", "sky/first_photo", "data_tape", "task", "Two and a Half Million Years",
         "Zweieinhalb Millionen Jahre", "Két és fél millió év",
         "Photograph the Andromeda Galaxy", "Fotografiere die Andromedagalaxie", "Fotózd le az Androméda-galaxist"),
        ("sky/galaxies", "sky/andromeda", "data_tape", "challenge", "Island Universes", "Welteninseln",
         "Világszigetek", "Photograph every galaxy in the catalogue", "Fotografiere jede Galaxie des Katalogs",
         "Fotózd le a katalógus összes galaxisát"),
        ("sky/dark_lens", "sky/first_photo", "singularity_cell", "challenge", "Bent Light", "Gebeugtes Licht",
         "Elhajlott fény", "Photograph the ring of bent starlight round Umbra",
         "Fotografiere den Ring gebeugten Sternenlichts um Umbra",
         "Fotózd le az elhajlott csillagfény gyűrűjét Umbra körül"),
        ("sky/catalogue", "sky/first_photo", "observatory_telescope", "goal", "Star Catalogue", "Sternkatalog",
         "Csillagkatalógus", "Have thirty different targets in the sky album",
         "Habe dreißig verschiedene Ziele im Himmelsalbum", "Legyen harminc különböző célpont az égbolt-albumban"),
        ("sky/deep_field", "sky/dark_lens", "navigation_console", "challenge", "Past the Last Light",
         "Hinter dem letzten Licht", "Az utolsó fényen túl",
         "From another star, photograph one of the faint stars of the deep field",
         "Fotografiere von einem anderen Stern aus einen der schwachen Sterne des tiefen Feldes",
         "Egy másik csillagtól fotózd le a mélymező egyik halvány csillagát"),
        ("sky/deep_landfall", "sky/deep_field", "observatory_telescope", "challenge", "Seed Ground", "Saatgrund",
         "Vetőföld", "Stand on a world of the deep field, by a Sower probe",
         "Stehe auf einer Welt des tiefen Feldes, bei einer Sämann-Sonde",
         "Állj a mélymező egyik világán, egy Vető-szonda mellett"),
    ]
    for path, parent, icon, frame, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, xp=60 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


def horizon():
    rows = [
        ("vael/horizon_ring", "vael/kin", "singularity_cell", "goal", False, "Where Light Orbits",
         "Wo das Licht kreist", "Ahol a fény kering",
         "Take the Council's horizon ship down to the photon ring",
         "Fliege mit dem Horizontschiff des Rates zum Photonenring",
         "Vidd le a Tanács horizonthajóját a fotongyűrűig"),
        ("vael/horizon_lens", "vael/horizon_ring", "singularity_lens", "challenge", False, "The Sky Folded Over",
         "Der umgeschlagene Himmel", "Az átfordult ég",
         "Go deeper, to where the whole sky wraps round the dark",
         "Fliege tiefer, dorthin, wo sich der ganze Himmel um das Dunkel legt",
         "Menj mélyebbre, oda, ahol az egész ég a sötétség köré tekeredik"),
        ("vael/horizon_edge", "vael/horizon_lens", "navigation_console", "challenge", False, "The Last Step",
         "Der letzte Schritt", "Az utolsó lépés",
         "Reach the edge of the horizon", "Erreiche den Rand des Horizonts", "Érd el az eseményhorizont szélét"),
        ("vael/horizon_years", "vael/horizon_ring", "minecraft:clock", "challenge", True, "Rip Van Voyager",
         "Rip van Reisender", "Csipkerózsika-utazó",
         "Come back up the well to find a year gone by outside",
         "Kehre aus dem Schacht zurück und finde draußen ein Jahr vergangen",
         "Térj vissza a kútból, és tudd meg, hogy odakint egy év telt el"),
        ("vael/ending_return", "vael/horizon_edge", "data_core", "challenge", True, "The Message Brought Home",
         "Die heimgebrachte Botschaft", "A hazahozott üzenet",
         "Turn back at the edge and bring the Vael's old message home",
         "Kehre am Rand um und bringe die alte Botschaft der Vael heim",
         "Fordulj vissza a szélen, és hozd haza a vaelek régi üzenetét"),
        ("vael/ending_cross", "vael/horizon_edge", "minecraft:ender_eye", "challenge", True, "Beyond the Horizon",
         "Jenseits des Horizonts", "A horizonton túl",
         "Cross over", "Überschreite ihn", "Lépj át"),
    ]
    for path, parent, icon, frame, hidden, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, hidden=hidden, xp=100 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


def elders():
    rows = [
        ("survey/elder_found", "survey/root", "minecraft:chiseled_tuff", "task", False, "Older Than the Vael",
         "Älter als die Vael", "Régebbi a vaeleknél",
         "Touch a lock in one of the Elders' vaults at the Sun's edge",
         "Berühre ein Schloss in einem der Gewölbe der Alten am Rand der Sonne",
         "Érints meg egy zárat az Ősök egyik boltozatában, a Nap peremén"),
        ("survey/elder_light", "survey/elder_found", "minecraft:waxed_copper_bulb", "goal", False, "All Lamps Lit",
         "Alle Lampen an", "Minden lámpa ég",
         "Open the light lock of an Elder vault", "Öffne das Lichtschloss eines Gewölbes der Alten",
         "Nyisd ki egy ősi boltozat fényzárát"),
        ("survey/elder_sound", "survey/elder_found", "minecraft:amethyst_block", "goal", False, "Play It Back",
         "Nachgespielt", "Visszajátszva",
         "Open the sound lock of an Elder vault", "Öffne das Klangschloss eines Gewölbes der Alten",
         "Nyisd ki egy ősi boltozat hangzárát"),
        ("survey/elder_weight", "survey/elder_found", "minecraft:heavy_core", "goal", False, "Level Beam",
         "Waagerechter Balken", "Vízszintes mérleg",
         "Open the weight lock of an Elder vault", "Öffne das Gewichtsschloss eines Gewölbes der Alten",
         "Nyisd ki egy ősi boltozat súlyzárát"),
        ("survey/elder_vault", "survey/elder_found", "minecraft:crying_obsidian", "challenge", False, "The Core",
         "Der Kern", "A mag",
         "Open the core of an Elder vault", "Öffne den Kern eines Gewölbes der Alten", "Nyisd ki egy ősi boltozat magját"),
        ("survey/elder_both", "survey/elder_vault", "minecraft:echo_shard", "challenge", False, "Both Halves",
         "Beide Hälften", "Mindkét fél",
         "Open both Elder vaults, in the Kuiper belt and in the Oort cloud",
         "Öffne beide Gewölbe der Alten, im Kuipergürtel und in der Oortschen Wolke",
         "Nyisd ki mindkét ősi boltozatot, a Kuiper-övben és az Oort-felhőben"),
    ]
    for path, parent, icon, frame, hidden, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, hidden=hidden, xp=100 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


def terraform():
    rows = [
        ("shiplife/assistant", "shiplife/root", "assistant_drone", "task", "A Little Help", "Ein bisschen Hilfe",
         "Egy kis segítség", "Build an assistant drone and switch it on",
         "Baue eine Assistenzdrohne und schalte sie ein", "Építs egy asszisztens drónt, és kapcsold be"),
        ("shiplife/terraform_begun", "shiplife/root", "thermal_module", "goal", "First Spadework", "Erster Spatenstich",
         "Első kapavágás", "Start terraforming Mars from the mothership in Mars orbit",
         "Beginne vom Mutterschiff im Marsorbit aus, den Mars zu terraformen",
         "Kezdd el a Mars terraformálását az anyahajóról, Mars-pályáról"),
        ("shiplife/terraform_warming", "shiplife/terraform_begun", "minecraft:magma_block", "task", "A Warmer Red",
         "Ein wärmeres Rot", "Melegebb vörös", "Let the warming take hold on Mars",
         "Lass die Erwärmung auf dem Mars wirken", "Várd ki, hogy a melegítés hatni kezdjen a Marson"),
        ("shiplife/terraform_atmosphere", "shiplife/terraform_warming", "oxygen_canister", "task", "Something to Breathe Into",
         "Etwas zum Hineinatmen", "Valami, amibe lélegezni lehet", "Give Mars an atmosphere",
         "Gib dem Mars eine Atmosphäre", "Adj légkört a Marsnak"),
        ("shiplife/terraform_water", "shiplife/terraform_atmosphere", "clean_water_canister", "goal", "Rain on Mars",
         "Regen auf dem Mars", "Eső a Marson", "Bring water back to Mars", "Bringe Wasser zurück auf den Mars",
         "Hozz vissza vizet a Marsra"),
        ("shiplife/terraform_life", "shiplife/terraform_water", "minecraft:grass_block", "challenge", "A Second Earth",
         "Eine zweite Erde", "Második Föld", "Finish terraforming Mars: breathe its air without a helmet",
         "Schließe das Terraforming des Mars ab: Atme seine Luft ohne Helm",
         "Fejezd be a Mars terraformálását: lélegezd a levegőjét sisak nélkül"),
    ]
    for path, parent, icon, frame, en, de, hu, den, dde, dhu in rows:
        write(path, parent, icon, dict(IMPOSSIBLE), frame=frame, xp=150 if frame == "challenge" else 0)
        lang(path, en, de, hu, den, dde, dhu)


if __name__ == "__main__":
    story()
    redwell()
    vael()
    survey()
    shiplife()
    giants()
    sky()
    horizon()
    elders()
    terraform()
    n = hide_vanilla()
    (Path(__file__).parent / "rows.txt").write_text("\n".join(ROWS) + "\n", encoding="utf-8")
    print(f"advancements written; {n} vanilla hidden; {len(ROWS)} lang rows in rows.txt")
