# InterSolarSystem – mod összegző

Minecraft 26.3 (Fabric) mod. Egy halott Földről indulsz, roncsokból rakod össze az első hajódat, aztán végigjárod a Naprendszert, és a végén eljutsz a Proxima Centauri rendszerig, egy fekete lyuk melletti idegen civilizációhoz.

## Számokban

| | |
|---|---|
| Itemek és blokk-itemek | ~504 |
| Blokkok | ~345 |
| Dimenziók (világok) | 41: 31 bejárható égitest (köztük a Nap, Rime, Hollow és a mélymező négy generált világa), plusz pálya, hajóbelső, anyahajó, mélyűri állomások, a horizonthajó fedélzetei és társai |
| Biomok | 43 (ebből 12 a halott Földön) |
| Generált struktúrák a Földön | 31 fajta (136 építmény-darab), köztük lakott túlélőtáborok |
| Fix helyszínek a bolygókon | ISS, holdbázis, Mars-helyszínek, Umbra-állomás és -város, Redwell falu stb. |
| Receptek | ~185 |
| Loot táblák | ~390 |
| Advancementek | 118 |
| Célok (objectives) | 81 (4 sávban: fő, anyahajó, felszerelés, Vael) |
| Saját élőlények | 20 (vaddisznó, kos, savas varangy, drón, túlélő, rothadt kutya, roncsmászó, porlepke, Vael; a Naprendszer óriásai: égi bálna, kénkolosszus, jégmedúza, dűnecsapda, savraj; az Alfa Centauri körül: Mély Kórus, Mélyfúró, sósangolna, barlangi vitorlázó; és a segítő asszisztens drón) |
| Járművek | 2 rover (2 és 4 személyes: akku, fényszóró, raktér, fúró és csörlő csatolmány), töltőállomás, garázskapu, saját hajó, anyahajó, kutatóhajó |
| Nyelvek | angol, német, magyar (~3400 szöveg), plusz a Vael nyelv: 61 szó, 37 mondat, saját írás |
| Kód | ~73 000 sor Java |

## Tartalom röviden

**A halott Föld.** Hamusivatag, kiszáradt tengerfenék, megkövült erdő, sugárzó kráter, fagyott megalopolisz, savas mocsár, roncshegyek, sósivatag, kanyonok, oázis, elhagyott farmok, olajmezők. 30 féle rom:
- bunkerek és bunkerhálózat, metró
- kórház, repülőtér, gát, holt város
- űrközpont, Kármán-űrkikötő, magbank, laborok
- roncsok: hajó, bálna, rakétafokozat, műhold
- farmok, olajkutak, rádiótorony, napfarm stb.

A legközelebbi romot a **roncsérzékelő** keresi meg (kb. 640 blokkon belül, iránytűsávval). A romok be vannak bútorozva, és lootot tartalmaznak. Roncsokból szerszámmal szerelsz ki alkatrészt, és van újrahasznosító és olajfinomító is.

**Túlélés.**
- Szennyezett víz és levegő, sugárzás.
- Szkafander modulokkal (hő, nyomás, sugárzás), sisak-HUD, oxigén, szivárgás, dekompresszió.
- Biztonsági kötél és MMU-hátizsák űrsétához.
- Testállapot, saját HUD-panellel:
  - **Sugárdózis (mSv)**, ami összeadódik. Források: napszél a belső bolygókon nappal, kozmikus sugárzás, Jupiter-övek, napkitörés, radioaktív por. 1 Sv-tól sugárbetegség, 6 Sv halálos.
  - **Testhő**: biomonként és napszakonként más a hőmérséklet. Hűl és túlmelegszik a test; tűz, menedék, bőrruha és a szkafander hőpajzsa segít.
  - **Súlytalanság**: leépülnek az izmok, gravitációban lassú és gyenge leszel, könnyebben törik a csont.
  - **Lábtörés** esésből.
  - **Szkafander-kopás**: 30% alatt magától kilyukad, a modulok akadoznak.
  - **Fertőzés**: a hamutüdő (spórák hamuviharban, a savas mocsárban, vagy köhögő társtól) és a sebláz (rothadt kutya harapása). Lappangás, aztán köhögés, láz, gyengeség, végül halálos. Antibiotikum-kúra, kórházi ágy; légzőmaszk vagy szkafander véd.
- **Földi időjárás** (negyed-fél óránként egy front, 5-10 percig, egy perccel előtte jel az égen, az időjárás-állomás percre pontosan előre jelzi):
  - **Savas eső**: marja a páncélt és a bőrt, kiirtja a vetést, a füvet és a lombot, oxidálja a rezet. Tető alatt biztonságos.
  - **Hamuvihar**: pár blokk látótáv, a szkafander kopik, a spórák hamutüdőt okozhatnak.
  - **Hóvihar**: a szél 20+ fokkal hűti a hőérzetet és kétszer gyorsabban viszi a test hőjét.
  - **Sugárzó porfelhő**: a kráterből sodródik, szabad ég alatt gyorsan nő a dózis.
  - Mind köddel, részecskékkel és hanggal; a rendszer figyeli, van-e tető a fejed felett.
- Orvosi rendszer:
  - elsősegélycsomag, sín, jódtabletta, berlini kék, autoinjektor, antibiotikum, légzőmaszk
  - melegítő- és hűtőtasak, erősítő gumiszalag, doziméter
  - a hajóban kórházi ágy és gyógyszeres szekrény
- A nehézség mindezt skálázza.

**Túlélőtáborok és rádió.**
- **Táborok** a halott Földön: palánk, őrtorony harang­gal és időjárás-állomással, sátrak, víztorony, üvegház, piac. 16 féle névvel és mottóval; a lakók a tábor körül élnek, és idővel újak érkeznek.
- **Hirdetőtábla**: a tábor szíve.
  - **Hírnév** táboronként: Idegen → Ismerős → Megbízható → Közénk tartozó. Ha megölöd a lakókat, Ellenség leszel, és látásra lőnek.
  - **Csere**: 16 ajánlat, a jobbak csak nagyobb bizalommal érhetők el; a készlet fogy, félnaponta töltődik.
  - **Feladatok**: szállítás (víz, gyógyszer, alkatrész), a környék megtisztítása (rothadt kutyák, roncsmászók, drónok), és az eltűnt felderítő megkeresése. A felderítőt irány és távolság alapján kell megtalálni: jelzőtűz, felborult tábor, a táskájában az azonosító lapkák, és ami végzett vele.
  - **Támadások** pár naponta: éjjel kutyafalka, nappal roncsmászók vagy drónok. Ha segítesz és a tábor kitart, nagyot nő a hírneved.
- **Rádió** (kézi rádió vagy a rádióállomás blokk, 88–108 MHz, finomhangolással; elhangolva recseg és szavak esnek ki):
  - 91.4 az Aurora Konzorcium régi vészhelyzeti adása, ami ismétlődik, és nem mindig igaz;
  - 96.8 a túlélők sávja: a hatótávon (kézi 1500, állomás 4000 blokk) belüli tábor hívja, koordinátával;
  - 99.9 automata időjárás-szolgálat;
  - 103.3 **számállomás**: a hozzád legközelebbi elásott rejtekhely két koordinátáját olvassa fel számjegyenként; vasrács-árboc villámhárítóval jelöli a ládát. 24 rejtekhely, a világ magjából;
  - 107.1 ismeretlen jeladó, csak a Proxima-rendszerben…

**Lakómodulok és áramhálózat** (Hold, Mars, bárhol, ahol nincs levegő).
- **Telepíthető készletek:** lakómodul zsiliphez kapcsolva, oxigéngenerátorral; üvegház 8 hidropónikus tálcával; különálló zsilip. Sík talajon egy kattintással kinyílnak.
- **Valódi zárt tér:** a mod másodpercenként feltölti a teret a generátortól; minden teljes blokk zár, ajtó, lap, üvegtábla és kábel nem. A zsilipajtó magától csukódik, két ajtó között kamra: zsilip.
- **Nyomás:** az oxigéngenerátor vízből és jégből bont oxigént (3 kW). A levegő lassan szivárog, mindenki lélegzik, a tálcák növényei visszaadnak. 50% felett **sisak nélkül** is lélegezhetsz, a szkafander töltődik, a tér fűtött, és a burkolat a sugárzást is jobban fogja.
- **Sérülés:** ha kitörik egy falblokk, néhány másodperc alatt kiszökik a levegő, a lyuk felé ránt, riasztás szól, és a panel mutatja a lyuk helyét.
- **Növények:** a hidropónikus tálcán áram és nyomás mellett gyorsan nőnek, vákuumban elpusztulnak.
- **Áramhálózat:** napelem, **RTG** (1,5 kW éjjel-nappal, de közelről sugároz), akkubank, dízelgenerátor (csak levegőben ég!), kábel és falon átvezető áramport. A rover-töltőállomás is a hálózatról tölt.

**A hajó.**
- Javítás minijátékokkal (vezetékezés, szelep, nyomás).
- Navigációs konzol, indulási checklist.
- Meghajtás-fokozatok: kémiai → ion → fúziós.
- Repülés közben meteorrajok és hibák.

**Kármán-űrkikötő és anyahajó.**
- Üzemek kalibrálása, az anyahajó szekcióinak legyártása.
- A kerék alakú anyahajó modulokkal: pajzs, tartályok, kupola stb. Az űrdaruval rakod fel őket.
- Hajtóművek: plazma → hidrogén → deutérium → turbó.
- Kutatóhajó dokkolással.

**Naprendszer.**
- Pálya és ISS, Hold, Mars (porviharok, Jezero-fal).
- Merkúr, Vénusz, kisbolygóöv, Ceres.
- Jupiter (felhőfedélzetek) és holdjai: Io, Európa, Ganymedes, Callisto.
- Szaturnusz, gyűrűk, Titan, Enceladus; Uránusz, Titania, Miranda; Neptunusz, Triton.
- Plútó, Charon, Kuiper-öv, Oort-felhő.

**Proxima-rendszer.**
- Proxima b és a Redwell nevű falusi város.
- Proxima c és d.
- Umbra: egy fekete lyuk melletti hatalmas város a Vael civilizációval (kereskedés, lakhatás).

A romok anyaga kopott és változatos: mállott, csíkos és foltos beton, málló tégla, korhadt deszka, poros vagy kitört üveg, repedt és hiányzó csempe, kátyúfolt és olajfolt az aszfalton. Az űrbeli bázisokon a hajótest lemezei helyenként megperzselődtek. Minden épület máshogy kopik.

**A Vael: hírnév és nyelv.**
- **Hírnév** játékosonként, hat szinten: Kitaszított (−30 alatt) → Idegen → Látogató (20) → Vendég (60) → Barát (140) → Rokon (Vael'shi, a Tanács esküjével, 260-tól).
- **Lassan nő, gyorsan fogy:**
  - cserénként +1, napi 6;
  - ajándék a kézből (kinek mi tetszik: a mester kristályt, az archivista könyvet, a portás földi zenét), napi 8;
  - napi 3 kérés (anyag, adat), egyenként +4–6 és zseton.
  - Egy ütés −15, egy vael megölése −60. Ha a Halón vagy a városban látják, hogy tárolót vagy vael építményt törsz fel, −8 / −3 (az első alkalommal naponta csak figyelmeztetnek).
- **Nyelv (Vael'eth):** 61 szó öt nehézségi fokban, saját glifákkal.
  - Amit nem értesz, glifaként látod, amit értesz, a saját nyelveden; ha minden szót értesz, az egész mondatot.
  - A Látogató a legegyszerűbb szavakat érti, a Vendég a többségüket, a Barát szinte mindet, a Rokon az összeset.
  - Egy szót ötször hallva megtanulsz, ha legfeljebb egy fokkal nehezebb annál, amit a szinted ért. A vaelek elhaladtodban beszélnek hozzád.
  - Az archivista napi egy leckét ad (3 zseton, 3 szó). A **vael szótár** (item) mutatja, mit tudsz, és mit hallottál félig.
- **Árak és áruk szintenként:** Idegennek +25% (bizalmatlanságnál +50%), Vendégnek −10%, Barátnak −20%, Rokonnak −30%. A jobb holmi csak bizalommal érhető el:
  - Vendégnek: **gravitációs talp** (dupla ugrás, puha esés; guggolva zuhansz), **vael szövet** (hő- és sugármodul egyben), szingularitáslencse;
  - Barátnak: **gravitációs emelő** (blokkot emel, cipel, letesz vagy elhajít), **szingularitáscella** (6 kW a hálózatra, éjjel-nappal, bárhol).
- **A három nagy feladat:**
  1. *Az elveszettek emléke* (Látogatótól): öt komproncs sodródik a város peremén túl. Törmeléksáv vezet ki hozzájuk, fényoszlop jelzi őket, az emlékfoglalatból adatmagot veszel ki. Három kell.
  2. *A kollektor* (Vendégtől): alkatrészek a kollektor gémjén dolgozó mérnököknek (mágnes, áramkör, titánlemez, fűtőelem). A jutalom egy vael szövet.
  3. *A Tessaral* (Baráttól): az egy emberöltővel ezelőtt elveszett hosszú hajó messze kint sodródik. Hosszú ugrások vezetnek oda, és a megrepedt reaktora sugároz. A repülésrögzítőt egy archivistának kell vinni. A jutalom szingularitáscella.
- **Rokonság:** 260 hírnév és a három feladat után egy archivista vagy portás a **Tanács** elé visz. Eskü, ünnepség, és **penthouse** egy torony tetején: üvegfalak, kert, ágy, lift az előcsarnokból.
- **Kitaszítva** senki nem kereskedik veled, és **őrök** jönnek érted (kettesével, amíg a Halón vagy). Vezekléssel (16 zseton, vagy 8 lángszilánk és 4 krioperla) újra Idegen leszel.

**Felderítés: holotérkép, szkenner, eltűnt expedíciók.**
- **Holotérkép** (item, **M** gomb): a bejárt talajt térképezi, chunkonként 4×4 mintával, lejtős árnyékolással és vízmélységgel.
  - Felszínen járva 2 chunk sugárban rajzol. A leszállt hajó körül is rajzol, a szkenner-impulzus 3 chunkot fed le.
  - Világonként és játékosonként megmarad, a csapat közösen rajzolja.
  - A teljes képernyős nézetben a térkép húzással mozgatható, görgővel nagyítható (5 fokozat).
  - Jelölők: te és a legénység, a hajó, a lelőhelyek, a táborok (ha ismernek), a vael roncsok, a halálod helye, a talált lelőhelyek és az expedíciós jelek.
  - Jobb klikkel útpontot raksz le (A–L, világonként 12), újabb jobb klikkel törlöd, ⇧+jobb klikkel követed.
  - A jobb alsó sarokban **minitérkép** van, felül iránytűsáv a követett célhoz, távolsággal és mélységgel.
  - Pályán és a hajó belsejében nem működik.
- **Nyersanyag-szkenner** (16 blokk, 40 impulzus) és **mélységi szkenner** (32 blokk, pontos darabszám, 64 impulzus).
  - Egy másodpercig nyomva tartva impulzust küld, ami kiolvassa a kőzetet. Az egymáshoz közeli, azonos fajta érceket egy lelőhellyé vonja össze.
  - Panelen listázza a lelőhelyeket iránnyal és mélységgel, a választotthoz pedig irányt mutat.
  - Akkucellával újratölthető.
  - **Hangos:** a sugara kétszeresén belül minden ellenséges lény 50% eséllyel rád indul.
- **Öt eltűnt expedíció**:
  - SELENE-4 a Holdon, ARES-7 a Marson, VEGA az Európán, KRAKEN a Titanon, LONGNIGHT a Proxima d-n.
  - Mindegyik 3 helyszín: roncs, tábor, és egy 8 blokkal a felszín alá ásott menedék. Ezek 400–500, 260–360, majd 200–300 blokkonként követik egymást.
  - Minden helyszínt vörös füstcsóva jelöl. A transzponderből letöltöd a naplót (két írott, a menedékben egy hangszalag a rádióhoz), egy legénységi azonosítót, és a nyomot a következő helyszínhez.
  - A mélységi szkenner jelkereső módja (guggolva szkennelni) 4000 blokkról hallja az első helyszínt. A teljes expedíció jutalma a missziós felvarró és a menedék ládája.

**Zene és fénykésés.**
- 13 saját, generált zeneszám világonként: a halott Föld, a pálya, a Hold, a Mars, a belső bolygók, a kisbolygóöv, az óriások, a jeges holdak, a Naprendszer pereme, Redwell, a Proxima c–d, és a vaelek tiszta hangolású zenéje az Umbrán.
- A más világon lévő társakhoz a chat a valódi fénytávolsággal késik, a bolygók aktuális helyzete szerint, tömörítve: a Hold 1,3 mp, a Mars kb. egy perc, a Proxima 3,5 perc. Az `/iss comms` megmutatja.

**A hosszú út: élet a hajón.**
- **Élőhely:** CO₂ (szűrő, légszűrő patron, hidropónia), 120 literes víztartály víz-újrahasznosítóval és membránnal, energiaelosztó pult a hídon (hajtómű, pajzs, életfenntartás, labor).
- **Gravitációs hintamanőver** a Jupiternél, a Szaturnusznál, a Vénusznál és a Napnál: célzás és gyújtás, a hátralévő út akár 40%-a megspórolható. A **napmintavevő** egy közeli Nap-áthaladásból napplazma-kristályt hoz, ami teljesen feltölti a reaktort.
- **Csillagok:** a Nap (Héliosz obszervatórium), **Rime** (jéghold felszín alatti tengerrel), **Hollow** (barlangvilág).
- **Labor és távcső:** spektrumillesztés 12 elem valódi színképvonalaival, kristálynövesztés (rezonátorkristály), villogó összehasonlítás a távcsővel (felfedezések).
- **Események útközben**, régiónként más gyakorisággal:
  - napvihar;
  - halott segélyhívó kabinok naplóval;
  - szellőzőfertőzés, amit egy háromdimenziós drón-minijátékkal tisztítasz ki.
- **Hibernáció:** krio-pod kopással és hibával; ha mindenki alszik, háromszor gyorsabb az út. **Edzőgépek** ritmusjátékkal a súlytalanság ellen. **Rádióforgalom** fényidővel. **Hajónapló** a kódexben.
- **Árkád:** gép alkatrészekből, 3 kazetta (Pályafutár, Roncsfutó, Burokfoltozó), világonkénti rekordtábla.
- **Umbra Gyűrűje:** körbejárható Dyson-gyűrű a város körül, promenáddal, arkológiákkal, sugárvédő fallal és négy híddal.

**Alfa Centauri lényei és a hajóvédelem.**
- **Mély Kórus:** 13 blokkos leviatán Rime jég alatti tengerében. Az úszókat támadja, és az éneke elvakít.
- **Mélyfúró:** óriásféreg Hollow kőzetében. Remegés jelzi, aztán kitör a játékos alól. Csak a kőzeten kívül sebezhető.
- **Kisebb lények:** sósangolnák és a fényt gyűlölő barlangi vitorlázók.
- **Hangriasztó blokk** (rezonátorkristállyal vagy kórusgyönggyel töltve): 48 blokkon belül elűzi az óriásokat, 64 blokkon belül semmi nem születik. **Kézi rezonátor** szükség esetére.
- **Zsákmányból készül:** pikkelyburkolat, fogpenge, bőr, fantomhártya, étel.

**A Naprendszer óriásai és az ég.**
- Öt új óriás: **égi bálna** a Jupiter felhői közt, **kénkolosszus** az Io-n, **jégmedúza**-rajok az Európa jég alatti tengerében, **dűnecsapda** a Titán homokjában, **savraj** a Vénusz felhőiben. A Mély Kórust is újraterveztük.
- Szaturnusz, Uránusz és Neptunusz: 12 új felhőblokk, hatsávos időjárás, mély köd. A Szaturnusz gyűrűiből a bolygó betölti az eget.
- **Távcső égbolt-néző:** csillagok, galaxisok (Androméda és szomszédai), ködök, fázisos bolygók. Fotózás, album, katalógus-advancementek.
- **A Nap közelről:** a korongja a távolsággal nő, fordított négyzettel vonz, és van egy pont, ahonnan nincs visszaút.

**A mélymező: négy generált csillagrendszer.**
- A világ magjából generált név, csillagosztály, távolság (5–13 fényév) és veszély: hőség, napkitörések, sugárzás vagy halálos hideg.
- Mindegyiken áll egy **Vető-szonda** (ledőlt, vízbe süllyedt, kráterperemen álló vagy benőtt), naplóval és ládával.
- Csak az anyahajóval, 7-es hajtómű-szinttől érhetők el. A navigáció csak a felfedezett, meglátogatott vagy elérhető célokat mutatja; a mélymező csillagait a távcsővel kell felfedezni, egy másik csillagtól.

**Moduláris mélyűri állomások.**
- Hét helyszín: Föld-, Mars-, Jupiter- és Szaturnusz-pálya, és a Proxima b, c, d körül. Az anyahajóról alapítod, a daru építi fel.
- Tíz modul: lakó, gyár, raktár, üvegház, napelem, reaktor, labor, dokk, védelem, gyengélkedő. Az áram a Naptól való távolságtól függ; a reaktorhoz fűtőrúd kell.
- Az állomás magától dolgozik: élelmet, oxigént, anyagot, kutatási adatot, készletet és elsősegélyt termel. Közben kopik, meghibásodik, és meteor is eltalálhatja: javítani, felújítani, tankolni kell.
- A dokkról **komp** visz a többi állomásra üzemanyagért; a lakómodulban újraéledési pont állítható, a gyengélkedő gyógyít.

**Záró expedíció: a horizonthajó.**
- Rokon szinten a Vael Tanács kölcsönadja a **horizonthajót** (egy szingularitáscellába kerül). Három mélység van Umbra kútjában: **fotongyűrű**, **lencsézett mélység** és a **horizont pereme**, mindegyik saját éggel.
- **Idődilatáció:** a fedélzeten töltött másodpercekre kint 6, 60, majd 600 másodperc jut. Közben odakint megy tovább az idő: forog a Föld napja, dolgoznak az állomások, és halad a terraformálás. A képernyőn két óra mutatja a fedélzeti és a külső időt.
- A kupolán kívül halálos a sugárzás, az elhajlott fény és az árapály.
- **Két befejezés** a peremen: **átlépés** (a Halón lámpát gyújtanak érted) vagy **visszafordulás** az Ősök üzenetével. Mindkettőhöz lore és advancement tartozik.

**Az Ősök boltozatai.**
- Két ősi csarnok, a vaeleknél is régebbi: egy a **Kuiper-övben**, egy az **Oort-felhőben**. Mindegyikben három zár őrzi a lezárt magot:
  - **fény:** 3×3 lámparács, minden érintés a szomszédokat is billenti;
  - **hang:** a harang dallamát kell visszajátszani négy csengőn; a hamis hang sikolt és sebez;
  - **súly:** gravitációs mérleg, a tömegeket a kar hosszával együtt kell kiegyensúlyozni.
- Az Oort-boltozat nehezebb: átlós lámpák, hétlépéses dallam, hét tömeg. A csarnokban az Ősök padlója még vonz, a köve nem törhető.
- A mag jutalma gazdag láda, Vael-hírnév és a lore, ami a horizont-expedícióhoz vezet.

**A Mars terraformálása.**
- Négy szakasz az anyahajóról, Mars-pályáról: **melegítés, légkör, víz, élet**. Mindegyik szakasznál hatalmas anyagigény van, részletekben is leadható, utána 8–20 napnak kell eltelnie a külső órán, mire a hatás beáll.
- A Mars fokozatosan melegszik, és a sugárzás csökken. A víz szakasztól a talaj a játékosok körül sötétedik, majd kizöldül. A végén a levegő **sisak nélkül belélegezhető**.

**Asszisztens drón (Pip).**
- Roncsból épített kis segítő, ami a vállad mellett lebeg. Sötétben világít (éjjellátás), és figyelmeztet a sugárzásra, a túlhevülésre és a kihűlésre, a fogyó levegőre és a súlyos sérülésre.
- Gyűjtő módban 8 blokkról behozza a tárgyakat. Világváltáskor veled jön.
- Akkuval megy (akkucellával tölthető). Ha lemerül, leszáll a földre. Ha megsemmisül, elveszett.

**Egyéb.** Kódex könyv, táska, graffiti rajzpanellel, szerkeszthető HUD, célpanel, rover, rádió.

## Várható játékidő

A becslés átlagos tempót feltételez, túlélő módban, normál nehézségen, wiki és csalás nélkül.

| Szakasz | Egyedül | 2 fő | 3–4 fő |
|---|---|---|---|
| Halott Föld: túlélés, roncsok, első hajó, ion- és fúziós hajtás, pálya, Hold | 10–14 ó | 7–9 ó | 5–7 ó |
| Űrkikötő és anyahajó (üzemek, szekciók, indítás) | 8–12 ó | 5–8 ó | 4–6 ó |
| Belső bolygók (Mars, kisbolygóöv, irídium, plazmahajtás) | 4–6 ó | 3–4 ó | 2–3 ó |
| Óriásbolygók (Jupiter, Szaturnusz, jégóriások, 2 hajtómű) | 8–12 ó | 5–8 ó | 4–6 ó |
| A Naprendszer pereme (Plútó, Oort, turbóhajtás) | 4–6 ó | 3–4 ó | 2–3 ó |
| Proxima és Umbra (Vael-szál a Vendég szintig) | 6–9 ó | 4–6 ó | 3–5 ó |
| Záró expedíció (Rokon szint, horizonthajó, két befejezés) | 2–4 ó | 2–3 ó | 1–2 ó |
| **Fő szál összesen** | **≈ 44–61 ó** | **≈ 29–42 ó** | **≈ 21–32 ó** |
| Mellékszálak: kutatóhajó, anyahajó-modulok, felszerelés, minden bolygó, táborok és rejtekhelyek, Vael-rokonság (roncsok, kollektor, Tessaral, nyelv), öt eltűnt expedíció, a Nap, Rime és Hollow az óriásokkal, labor és távcső, árkád, Umbra Gyűrűje, a Naprendszer óriásai, égbolt-album, mélymező, mélyűri állomások, Ősök boltozatai, Mars-terraformálás, 118 advancement | +75–110 ó | +46–68 ó | +33–50 ó |
| **Teljes kijátszás (100%)** | **≈ 119–171 ó** | **≈ 75–110 ó** | **≈ 54–82 ó** |

Miért nem osztódik egyenesen a létszámmal:
- A hajó és az anyahajó állapota a szerveren közös.
- A gyűjtögetés (anyagok, alkatrészek) jól párhuzamosítható. Az utazás, a felszállás és a közös javítások viszont nem.
- Az advancementek és a célpanel játékosonként haladnak.
- A Vael-hírnév és a nyelvtudás is játékosonként jár, és a napi plafonok miatt (csere, ajándék, kérések, lecke) nem gyorsul a létszámmal: a Rokon szint egyedül is, csapatban is legalább 7–10 játéknap.

## Tippek az induláshoz

- A **célpanel** (Objectives) végigvezet, a **H** gombbal a HUD átrendezhető.
- A Kódex könyv tud mindent az itemekről és a világokról.
- A rover a Holdon és a Marson csúszósabb, mert kisebb a gravitáció.
- A rover akkuja fogy (sebesség, lámpa, fúró): árammal ellátott töltőállomás 4 blokkon belül, akkucella, vagy a 4 személyes napelemes teteje tölti. Vezetés közben N lámpa, G duda, V fúró, B vontatás, ⇧+jobb klikk raktér.
- Az üres, a hajó mellett (12 blokkon belül) parkoló roverek felszálláskor a raktérbe kerülnek (max. 2), leszálláskor a hajó mellé gurulnak.
- A **túlélőtábor** jó első cél: víz, gyógyszer és csere. A hirdetőtábla feladataiból gyorsan lesz hírneved, és a **kézi rádió** (Megbízható szinten cserébe, vagy receptből) a 96.8-on megmutatja a közeli táborokat.
- A **Holdon** egy lakómodul a legjobb bázis: két RTG az áramportra, egy kanna víz a generátorba, és bent levehető a sisak. A generátor panelje (jobb klikk) megmutatja a nyomást, a vizet, az áramot és a szivárgást.
- A **holotérkép** az első napoktól hasznos: titánlemezből, üvegből, áramkörből és akkucellából készül, és az M gombbal nyílik. A **nyersanyag-szkennerrel** ne pulzálj barlangban éjjel: amit felébreszt, odajön.
- Rime tengerében és Hollow barlangjaiban **legyen nálad kézi rezonátor**, a bázis vagy a leszállt hajó mellett pedig egy feltöltött **hangriasztó**. Ha remeg a föld Hollow-ban, mozdulj el.
- A hosszú utakon figyeld a CO₂-t és a vizet. Edzz a súlytalanság ellen, és ha mindenki alszik a podban, az út háromszor gyorsabb.
- Az **Umbrán** jobb klikkel beszélj a vaelekkel. Az első napokban vigyél nekik ajándékot (a mesternek lángszilánkot, az archivistának könyvet), és teljesítsd a napi kéréseket. Az archivista leckéje és a vael szótár gyorsítja a nyelvet. Soha ne törj fel ládát, ha vael van a közelben.
- Az **Ősök boltozatában** a lámparácsnál a sarkokkal kezdj; a harangot annyiszor kongathatod meg, ahányszor kell. A mérlegnél számold ki előre: tömeg × kar, a két oldal összege egyezzen.
- A **horizonthajóval** csak akkor menj le, ha az állomásaid el vannak látva: a peremen töltött egy perc odakint tíz napba kerülhet.
- Az **asszisztens drónt** érdemes korán megépíteni: a figyelmeztetései sok halált megelőznek.
