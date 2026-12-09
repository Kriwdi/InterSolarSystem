"""The lost expeditions' logs: two written logs and a last recording per expedition, in English and Hungarian.
Merged into assets/intersolarsystem/lore/<lang>.json (notes: exp_<id>_0, exp_<id>_1; tapes: exp_<id>_2).
Run from the repository root: python3 tools/lore/expedition_lore.py
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LORE = ROOT / "src/main/resources/assets/intersolarsystem/lore"

# (id, [note0, note1, tape]) per language; a note: (title, subtitle, [pages]); a tape: (title, subtitle, [(at, who, text)])
EN = {
    "selene4": [
        ("SELENE-4 - mission log, day 3", "Cmdr. Ilse Brandt", [
            "Landed 0412 UTC on the rim, as planned. Then the ground gave. The left rear leg went through a crust "
            "over a lava-tube skylight nobody had mapped. We are tipped fourteen degrees and the ascent stage will "
            "not arm on a slope like this.",
            "Aurora control has been silent for thirty-one hours. Nkem says the relay is fine; they are simply not "
            "answering. The Exodus launches have priority, they told us before we left. I did not think it meant "
            "this.",
            "The robotic precursor set up a drill camp four hundred metres on, with a pressurised tent and an oxygen "
            "cache. We walk there tomorrow. I am leaving this log and the transponder running in the lander, so "
            "whoever comes will know which way we went.",
        ]),
        ("SELENE-4 - core 17", "Tomás Ortega, geologist", [
            "Nine metres down the drill hit ice. Clean water ice, metres of it, more than the orbital radar ever "
            "promised. A whole lake frozen under the regolith. We did it. The Moon can be lived on.",
            "Two things I cannot explain. The cores come up warm, a few degrees above what the rock should be. And "
            "every forty minutes the ground hums, a low steady note through the drill string, like a machine "
            "somewhere below. Nkem says it is thermal cycling. Nkem does not believe that either.",
            "The cache held two oxygen bottles of six. Someone was here before us and took the rest. There is an "
            "older Aurora shelter down in the lava tube, on the survey. We are going down to it.",
        ]),
        ("Tape: SELENE-4, the tube shelter", "Last recording", [
            (0, "", "[the hiss of a sealed room; a fan]"),
            (40, "Brandt", "Tube shelter, day nine. The RTG still runs. Someone stocked this place and left."),
            (130, "Adeyemi", "Earth broadcast came through the surface relay. The lunar programme is cancelled."),
            (220, "Adeyemi", "Cancelled. Like a train."),
            (300, "Ortega", "Then nobody is coming. We have air for thirty days if we sleep most of it."),
            (390, "Brandt", "We seal the door and we wait. Someone will come back for the ice. They have to."),
            (480, "Ortega", "Whoever hears this: the ice is real. Tell them the ice is real."),
            (570, "", "[a long, low hum through the walls]"),
            (660, "Adeyemi", "...There. Forty minutes. It is closer this time."),
            (750, "Brandt", "Log off. Save the battery."),
            (820, "", "[static]"),
        ]),
    ],
    "ares7": [
        ("ARES-7 - scout log, sol 212", "Cmdr. Yusuf Kaya", [
            "Ark-2 sent us out to scout the delta for a second settlement. Nine sols ago the colony stopped "
            "answering. Not a fault message, not a beacon. Nothing.",
            "Then the storm caught us in the dunes. A gust lifted the rover's nose and put it on its back. Rafael "
            "has a cut on his visor seal; Mei glued it. The rover will not right itself and the batteries are "
            "under the sand.",
            "There is a weather station and a supply cache three hundred metres on, on the old Jezero survey. We "
            "walk at first light, if there is light. Transponder left running.",
        ]),
        ("ARES-7 - medical notes", "Dr. Mei Lin", [
            "Rafael's leak is holding with tape and stubbornness. The station's barometer says the storm will last "
            "forty sols. The cache has oxygen candles, food for two weeks, and a radio that hears only Ark-2's "
            "carrier tone. No voices.",
            "Before the storm, in a seep at the foot of the canyon wall, I sampled dark mats on the wet rock. Under "
            "the field scope they divide. I have been careful. I do not think they are ours.",
            "The old survey marks a dry cave in the canyon wall, sheltered from the wind. We will wait out the storm "
            "there. If Ark-2 calls, we will hear it from the ridge.",
        ]),
        ("Tape: ARES-7, the canyon cave", "Last recording", [
            (0, "", "[wind, far off, through rock]"),
            (40, "Duarte", "Got something. Ark-2 frequency. It is a recording."),
            (120, "Ark-2 (automated)", "Ark-2 is under quarantine. Do not return. Do not approach. Ark-2 is under"),
            (210, "Kaya", "Turn it off."),
            (270, "Lin", "Quarantine. From what? We have no pathogen on Mars. We had none."),
            (360, "Lin", "Unless something here was waiting for us to bring it warmth and water."),
            (450, "Kaya", "We stay. We do not carry it back to anyone. That is the decision."),
            (540, "Lin", "Whoever finds this: my samples are in the case. Keep them sealed."),
            (620, "Lin", "The mats are not ours. Mars was never dead. It was only waiting."),
            (720, "", "[static]"),
        ]),
    ],
    "vega": [
        ("CRYOBOT VEGA - surface log", "Dr. Anja Petrova, principal investigator", [
            "The melt probe is away. Three kilometres of ice above the ocean, a fibre tether behind it, and a "
            "hydrophone in its nose. At the current rate it reaches liquid water in eleven days.",
            "Jupiter fills half the sky here. The radiation clicks in the dosimeters all day; we sleep behind the "
            "water tanks. Hana keeps the uplink to the relay at Ganymede. Kofi talks to the winch like a horse.",
            "Beacon running. If the camp is empty when you come, we are at the borehole.",
        ]),
        ("CRYOBOT VEGA - borehole notes", "Kofi Mensah, drill engineer", [
            "Day 11: through. The probe is in the ocean. Pressure and salt exactly as predicted. Then the "
            "hydrophone. Clicks. Rhythmic, falling and rising, not ice cracking, not vents.",
            "Day 12: Anja pinged with the probe's sonar. Three pings. Something answered with three clicks. We "
            "did it again with five. Five came back.",
            "Day 13: the tether snapped at nine hundred metres. Not worn. Cut clean. The probe's emergency buoy "
            "should melt up through the thin ice in the cave to the south. Hana says we go and get it. We go.",
        ]),
        ("Tape: VEGA, the ice cave", "Last recording", [
            (0, "", "[clicks, slow, under the ice]"),
            (50, "Sato", "Buoy's here. It is still recording. Playing back the last hour."),
            (140, "", "[clicks: one, two, three... answered: one, two, three]"),
            (230, "Petrova", "It is repeating our pings. It is learning them."),
            (320, "Mensah", "The ice is groaning. The cave was not this narrow yesterday."),
            (410, "Sato", "Relay window in forty minutes. I can send everything."),
            (500, "Petrova", "Send it. Send all of it. Someone has to know there is someone down there."),
            (590, "", "[a deep crack; ice shifting]"),
            (650, "Petrova", "We stay and listen. It is the best thing we have ever heard."),
            (740, "", "[clicks, closer. Then nothing.]"),
        ]),
    ],
    "kraken": [
        ("KRAKEN SHORE - aerostat log", "Jun Park, balloonist", [
            "The aerostat was the safest way to cross Titan, they said. Lift is easy in air four times thicker than "
            "Earth's. Then a methane squall tore the envelope from the bow and we came down like a leaf.",
            "The gondola is broken but the hull held. Lars got the heaters running on the backup cell. Amara got "
            "her sample nets out before I could stop her.",
            "Kraken Mare is close; the shore camp the lander dropped is within walking distance. We take the boat "
            "kit and the heaters. Transponder left on.",
        ]),
        ("KRAKEN SHORE - chemistry notes", "Dr. Amara Okafor", [
            "The sea fizzes. Nitrogen comes out of the methane as it warms by a fraction of a degree; whole patches "
            "of the surface boil and vanish. The 'magic islands' from the old radar. We sailed through one.",
            "In the nets: films. Membranes, but not of fat. Acrylonitrile, I think, curled into hollow spheres the "
            "size of bacteria. The models said life here would look like this. The models were right.",
            "The boat capsized in the second squall. Most of the samples are safe. The hill to the west has a "
            "pre-dropped shelter. We go there and keep warm.",
        ]),
        ("Tape: KRAKEN SHORE, the hill shelter", "Last recording", [
            (0, "", "[a heater's tick; wind, thick and slow]"),
            (40, "Ekdahl", "Cell is at twelve percent. The heaters will last four days."),
            (120, "Okafor", "Then we put the samples outside. In the cold they keep forever."),
            (200, "Park", "Titan keeps everything. Ice, rain, us."),
            (290, "Okafor", "Whoever finds the case: do not warm it. They live at minus one hundred and eighty."),
            (380, "Ekdahl", "Jun, play that song again. The one about the sea."),
            (450, "Park", "[humming]"),
            (560, "Ekdahl", "Log the time. Log that we were here. Log that it was beautiful."),
            (650, "", "[static]"),
        ]),
    ],
    "longnight": [
        ("LONG NIGHT - pod log", "Cmdr. Odile Marchand", [
            "We came out on the Sower's scout pod, three of us, a decade before the Sower itself. Proxima d is "
            "locked: one face to the star, this one to the dark. The skid broke on landing. The pod will not fly.",
            "On the horizon there are lights. Not stars. A machine the size of a city crawls along the terminator, "
            "cutting the rock and taking it in. It does not notice us.",
            "Ravi wants to get closer. I want to get closer. We take the survey kit. Transponder on.",
        ]),
        ("LONG NIGHT - observation notes", "Dr. Ravi Iyer, linguist", [
            "The harvester's lights are not random. They repeat in groups. I have written eighteen of them down as "
            "shapes; some recur often enough to be words.",
            "One group always comes when the machine turns toward our camp. I have started calling it by how it "
            "looks: two hooks and a bar. Senna says it sounds like 'sha'. I do not know how she can hear a light.",
            "Last night something walked past the camp. Tall. Quiet. It looked at the notebook in my hands for a "
            "long time. We are moving to the shelter in the ridge.",
        ]),
        ("Tape: LONG NIGHT, the ridge shelter", "Last recording", [
            (0, "", "[a soft, rising tone, not human]"),
            (40, "Holt", "They came in. Three of them. They are taller than the door."),
            (120, "Iyer", "Sha ren. Sha ren. I think it means... hello. Well met."),
            (210, "", "[the tone again: 'sha ren']"),
            (290, "Iyer", "It took my notebook. It gave me this: a sphere, warm, full of light."),
            (380, "Marchand", "They are pointing up. Out. Toward the black star at the edge."),
            (460, "Holt", "They want us to come with them."),
            (540, "Marchand", "Log this. Contact made, Proxima d. Crew going willingly."),
            (620, "Iyer", "Whoever follows: learn the words. They listen to those who learn the words."),
            (720, "", "[the tone, fading]"),
        ]),
    ],
}

HU = {
    "selene4": [
        ("SELENE-4 - küldetésnapló, 3. nap", "Ilse Brandt parancsnok", [
            "0412 UTC-kor leszálltunk a peremen, ahogy terveztük. Aztán megnyílt a talaj. A bal hátsó láb átszakította "
            "egy lávacső-tetőablak kérgét, amit senki sem térképezett fel. Tizennégy fokban dőlünk, és az "
            "emelkedőfokozat ilyen lejtőn nem élesíthető.",
            "Az Aurora irányítás harmincegy órája hallgat. Nkem szerint a relé rendben van; egyszerűen nem válaszolnak. "
            "Az Exodus-startok elsőbbséget élveznek, mondták indulás előtt. Nem hittem, hogy ezt jelenti.",
            "A robotelőőrs négyszáz méterrel arrébb fúrótábort állított fel, nyomás alatti sátorral és "
            "oxigénraktárral. Holnap átgyalogolunk. A naplót és a jeladót bekapcsolva hagyom a leszállóegységben, hogy "
            "aki jön, tudja, merre mentünk.",
        ]),
        ("SELENE-4 - 17. fúrómag", "Tomás Ortega, geológus", [
            "Kilenc méteren jégbe ért a fúró. Tiszta vízjég, méterszám, több, mint amit az orbitális radar ígért. Egy "
            "egész tó a regolit alatt. Megcsináltuk. A Holdon lehet élni.",
            "Két dolgot nem tudok megmagyarázni. A fúrómagok melegen jönnek fel, néhány fokkal melegebben, mint "
            "amilyen a kőzet lehetne. És negyvenpercenként zúg a talaj, egy mély, egyenletes hang a fúrószáron át, "
            "mintha valahol lent egy gép járna. Nkem szerint hőciklus. Nkem sem hiszi el.",
            "A raktárban hat oxigénpalackból kettő volt. Valaki járt itt előttünk, és elvitte a többit. A felmérés "
            "szerint lent a lávacsőben van egy régebbi Aurora-menedék. Lemegyünk.",
        ]),
        ("Szalag: SELENE-4, a csőbeli menedék", "Utolsó felvétel", [
            (0, "", "[egy lezárt szoba sziszegése; ventilátor]"),
            (40, "Brandt", "Csőbeli menedék, kilencedik nap. Az RTG még megy. Valaki feltöltötte ezt a helyet, aztán elment."),
            (130, "Adeyemi", "A felszíni relén bejött egy földi adás. A holdprogramot törölték."),
            (220, "Adeyemi", "Törölték. Mint egy vonatot."),
            (300, "Ortega", "Akkor senki sem jön. Harminc napra van levegőnk, ha átalusszuk a nagyját."),
            (390, "Brandt", "Lezárjuk az ajtót és várunk. Valaki visszajön a jégért. Muszáj nekik."),
            (480, "Ortega", "Aki ezt hallja: a jég valódi. Mondd meg nekik, hogy a jég valódi."),
            (570, "", "[hosszú, mély zúgás a falakon át]"),
            (660, "Adeyemi", "...Tessék. Negyven perc. Most közelebb van."),
            (750, "Brandt", "Napló ki. Kíméljük az akkut."),
            (820, "", "[zúgás]"),
        ]),
    ],
    "ares7": [
        ("ARES-7 - felderítőnapló, 212. szol", "Yusuf Kaya parancsnok", [
            "A Bárka-2 küldött ki minket, hogy felderítsük a deltát egy második településhez. Kilenc szollal ezelőtt a "
            "kolónia elhallgatott. Se hibaüzenet, se jeladó. Semmi.",
            "Aztán a dűnéken elkapott a vihar. Egy lökés megemelte a rover orrát és a hátára fordította. Rafael "
            "sisakjának tömítése megrepedt; Mei leragasztotta. A rover nem áll vissza, az akkuk a homok alatt vannak.",
            "A régi Jezero-felmérés szerint háromszáz méterrel arrébb van egy meteorológiai állomás és egy "
            "ellátmányraktár. Pirkadatkor indulunk, ha lesz pirkadat. A jeladót bekapcsolva hagytuk.",
        ]),
        ("ARES-7 - orvosi feljegyzések", "Dr. Mei Lin", [
            "Rafael szivárgását a ragasztószalag és a makacsság tartja. Az állomás barométere szerint a vihar negyven "
            "szolig tart. A raktárban oxigéngyertyák, kéthétnyi élelem és egy rádió van, amely csak a Bárka-2 "
            "vivőhangját fogja. Hangokat nem.",
            "A vihar előtt a kanyonfal tövében, egy szivárgásnál sötét gyepeket mintáztam a nedves sziklán. A "
            "terepmikroszkóp alatt osztódnak. Óvatos voltam. Nem hiszem, hogy tőlünk származnak.",
            "A régi felmérés egy száraz barlangot jelöl a kanyonfalban, széltől védve. Ott várjuk ki a vihart. Ha a "
            "Bárka-2 hív, a gerincről halljuk.",
        ]),
        ("Szalag: ARES-7, a kanyonbarlang", "Utolsó felvétel", [
            (0, "", "[szél, messze, a sziklán át]"),
            (40, "Duarte", "Fogtam valamit. A Bárka-2 frekvenciája. Egy felvétel."),
            (120, "Bárka-2 (automata)", "A Bárka-2 karantén alatt áll. Ne térjenek vissza. Ne közelítsenek. A Bárka-2 karantén"),
            (210, "Kaya", "Kapcsold ki."),
            (270, "Lin", "Karantén. Mitől? Nincs kórokozó a Marson. Nem volt."),
            (360, "Lin", "Hacsak nem várt itt valami arra, hogy meleget és vizet hozzunk neki."),
            (450, "Kaya", "Maradunk. Senkihez sem visszük vissza. Ez a döntés."),
            (540, "Lin", "Aki megtalálja: a mintáim a tokban vannak. Tartsátok lezárva."),
            (620, "Lin", "A gyepek nem tőlünk vannak. A Mars sosem volt halott. Csak várt."),
            (720, "", "[zúgás]"),
        ]),
    ],
    "vega": [
        ("CRYOBOT VEGA - felszíni napló", "Dr. Anja Petrova, vezető kutató", [
            "Az olvasztószonda elindult. Három kilométer jég az óceán fölött, mögötte üvegszálas kötél, az orrában "
            "hidrofon. A mostani ütemben tizenegy nap múlva ér folyékony vízhez.",
            "Itt a Jupiter betölti az ég felét. A doziméterek egész nap kattognak; a víztartályok mögött alszunk. Hana "
            "tartja a kapcsolatot a ganümédészi relével. Kofi úgy beszél a csörlőhöz, mint egy lóhoz.",
            "A jeladó megy. Ha üres a tábor, mire ideérsz, a fúrólyuknál vagyunk.",
        ]),
        ("CRYOBOT VEGA - fúrólyuk-jegyzetek", "Kofi Mensah, fúrómérnök", [
            "11. nap: átjutottunk. A szonda az óceánban van. Nyomás és sótartalom pont, ahogy előre jeleztük. Aztán a "
            "hidrofon. Kattogás. Ritmikus, ereszkedő és emelkedő, nem jégrepedés, nem kürtő.",
            "12. nap: Anja a szonda szonárjával pingelt. Három ping. Valami három kattanással válaszolt. Megismételtük "
            "öttel. Öt jött vissza.",
            "13. nap: kilencszáz méteren elszakadt a kötél. Nem kopott el. Simán elvágták. A szonda vészbójájának át "
            "kell olvadnia a vékony jégen a déli barlangban. Hana szerint elmegyünk érte. Megyünk.",
        ]),
        ("Szalag: VEGA, a jégbarlang", "Utolsó felvétel", [
            (0, "", "[kattogás, lassú, a jég alatt]"),
            (50, "Sato", "Itt a bója. Még mindig rögzít. Lejátszom az utolsó órát."),
            (140, "", "[kattanások: egy, kettő, három... válasz: egy, kettő, három]"),
            (230, "Petrova", "Megismétli a pingjeinket. Megtanulja őket."),
            (320, "Mensah", "Nyög a jég. Tegnap nem volt ilyen szűk a barlang."),
            (410, "Sato", "Negyven perc múlva nyílik a reléablak. Mindent el tudok küldeni."),
            (500, "Petrova", "Küldd el. Az egészet. Valakinek tudnia kell, hogy van ott lent valaki."),
            (590, "", "[mély reccsenés; elmozduló jég]"),
            (650, "Petrova", "Maradunk és hallgatjuk. Ez a legszebb, amit valaha hallottunk."),
            (740, "", "[kattogás, közelebb. Aztán semmi.]"),
        ]),
    ],
    "kraken": [
        ("KRAKEN-PART - léggömbnapló", "Jun Park, léggömbös", [
            "Azt mondták, a léghajó a legbiztonságosabb módja a Titán átszelésének. A Földénél négyszer sűrűbb "
            "levegőben könnyű a felhajtóerő. Aztán egy metánzivatar leszakította a burkot az orrnál, és lehulltunk, "
            "mint egy falevél.",
            "A gondola összetört, de a héj kitartott. Lars beindította a fűtést a tartalék cellával. Amara kihozta a "
            "mintahálóit, mielőtt megállíthattam volna.",
            "A Kraken-tenger közel van; a leszállóegység által ledobott parti tábor gyalog elérhető. Visszük a "
            "csónakkészletet és a fűtőket. A jeladó bekapcsolva.",
        ]),
        ("KRAKEN-PART - kémiai jegyzetek", "Dr. Amara Okafor", [
            "A tenger pezseg. Ahogy egy tört fokkal melegszik, nitrogén válik ki a metánból; a felszín egész foltjai "
            "felforrnak és eltűnnek. A régi radar „varázsszigetei”. Áthajóztunk az egyiken.",
            "A hálókban: hártyák. Membránok, de nem zsírból. Akrilnitril, azt hiszem, baktériumnyi üreges gömbökké "
            "görbülve. A modellek szerint az itteni élet így nézne ki. A modelleknek igazuk volt.",
            "A második zivatarban felborult a csónak. A minták nagy része megmaradt. A nyugati dombon van egy előre "
            "ledobott menedék. Odamegyünk, és melegen tartjuk magunkat.",
        ]),
        ("Szalag: KRAKEN-PART, a dombi menedék", "Utolsó felvétel", [
            (0, "", "[egy fűtő kattogása; sűrű, lassú szél]"),
            (40, "Ekdahl", "A cella tizenkét százalékon. A fűtők négy napig bírják."),
            (120, "Okafor", "Akkor kitesszük a mintákat. A hidegben örökké elállnak."),
            (200, "Park", "A Titán mindent megőriz. Jeget, esőt, minket."),
            (290, "Okafor", "Aki megtalálja a tokot: ne melegítse fel. Mínusz száznyolcvan fokon élnek."),
            (380, "Ekdahl", "Jun, játszd el megint azt a dalt. Amelyik a tengerről szól."),
            (450, "Park", "[dúdolás]"),
            (560, "Ekdahl", "Rögzítsd az időt. Rögzítsd, hogy itt voltunk. Rögzítsd, hogy gyönyörű volt."),
            (650, "", "[zúgás]"),
        ]),
    ],
    "longnight": [
        ("HOSSZÚ ÉJ - kapszulanapló", "Odile Marchand parancsnok", [
            "A Magvető felderítőkapszulájával jöttünk, hárman, egy évtizeddel maga a Magvető előtt. A Proxima d kötött "
            "forgású: egyik arca a csillag felé néz, ez a sötétbe. Leszálláskor eltört a talp. A kapszula nem repül "
            "többé.",
            "A láthatáron fények vannak. Nem csillagok. Egy városnyi gép mászik a terminátor mentén, vágja a sziklát és "
            "elnyeli. Nem vesz észre minket.",
            "Ravi közelebb akar menni. Én is. Visszük a felmérőkészletet. A jeladó bekapcsolva.",
        ]),
        ("HOSSZÚ ÉJ - megfigyelési jegyzetek", "Dr. Ravi Iyer, nyelvész", [
            "Az aratógép fényei nem véletlenszerűek. Csoportokban ismétlődnek. Tizennyolcat már lerajzoltam alakzatként; "
            "némelyik elég gyakran tér vissza ahhoz, hogy szó legyen.",
            "Egy csoport mindig akkor jön, amikor a gép a tábor felé fordul. Az alakja után nevezem el: két horog és egy "
            "vonal. Senna szerint úgy hangzik, mint „sha”. Nem tudom, hogyan hall egy fényt.",
            "Tegnap éjjel valami elsétált a tábor mellett. Magas. Csendes. Sokáig nézte a jegyzetfüzetet a kezemben. "
            "Átköltözünk a gerincbeli menedékbe.",
        ]),
        ("Szalag: HOSSZÚ ÉJ, a gerinc menedéke", "Utolsó felvétel", [
            (0, "", "[halk, emelkedő hang, nem emberi]"),
            (40, "Holt", "Bejöttek. Hárman. Magasabbak az ajtónál."),
            (120, "Iyer", "Sha ren. Sha ren. Azt hiszem, azt jelenti... üdv. Jó találkozást."),
            (210, "", "[megint a hang: „sha ren”]"),
            (290, "Iyer", "Elvette a füzetemet. Ezt adta érte: egy gömböt, meleg, csupa fény."),
            (380, "Marchand", "Felfelé mutatnak. Kifelé. A peremen lévő fekete csillag felé."),
            (460, "Holt", "Azt akarják, hogy menjünk velük."),
            (540, "Marchand", "Rögzítsd. Kapcsolatfelvétel, Proxima d. A legénység önként tart velük."),
            (620, "Iyer", "Aki utánunk jön: tanulja meg a szavakat. Arra figyelnek, aki megtanulja a szavakat."),
            (720, "", "[a hang, elhalkulva]"),
        ]),
    ],
}


def merge(lang, data):
    path = LORE / f"{lang}.json"
    lore = json.loads(path.read_text(encoding="utf-8"))
    for exp, (n0, n1, tape) in data.items():
        for i, note in enumerate((n0, n1)):
            title, subtitle, pages = note
            lore["notes"][f"exp_{exp}_{i}"] = {"title": title, "subtitle": subtitle, "pages": pages}
        title, subtitle, lines = tape
        lore["tapes"][f"exp_{exp}_2"] = {"title": title, "subtitle": subtitle,
                                          "lines": [{"at": at, "who": who, "text": text} for at, who, text in lines]}
    path.write_text(json.dumps(lore, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")


assert EN.keys() == HU.keys()
merge("en_us", EN)
merge("hu_hu", HU)
print("expedition lore:", len(EN), "expeditions")
