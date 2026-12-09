# InterSolarSystem – mod összegző

Minecraft 26.3 (Fabric) mod. Egy halott Földről indulsz, roncsokból rakod össze az első hajódat, aztán végigjárod a Naprendszert, és a végén eljutsz a Proxima Centauri rendszerig, egy fekete lyuk melletti idegen civilizációhoz.

## Számokban

| | |
|---|---|
| Itemek és blokk-itemek | ~420 |
| Blokkok | ~300 |
| Dimenziók (világok) | 32: 24 bejárható égitest, plusz pálya, hajóbelső, anyahajó és társai |
| Biomok | 43 (ebből 12 a halott Földön) |
| Generált struktúrák a Földön | 30 fajta (135 építmény-darab) |
| Fix helyszínek a bolygókon | ISS, holdbázis, Mars-helyszínek, Umbra-állomás és -város, Redwell falu stb. |
| Receptek | ~142 |
| Loot táblák | ~210 |
| Advancementek | 51 |
| Célok (objectives) | 47 (4 sávban: fő, anyahajó, felszerelés, Vael) |
| Saját élőlények | 10 (vaddisznó, kos, savas varangy, drón, túlélő, rothadt kutya, roncsmászó, porlepke, Vael…) |
| Járművek | 2 rover (2 és 4 személyes: akku, fényszóró, raktér, fúró és csörlő csatolmány), töltőállomás, garázskapu, saját hajó, anyahajó, kutatóhajó |
| Nyelvek | angol, német, magyar (~1625 szöveg) |
| Kód | ~45 000 sor Java |

## Tartalom röviden

**A halott Föld.** Hamusivatag, kiszáradt tengerfenék, megkövült erdő, sugárzó kráter, fagyott megalopolisz, savas mocsár, roncshegyek, sósivatag, kanyonok, oázis, elhagyott farmok, olajmezők. 30 féle rom:
- bunkerek és bunkerhálózat, metró
- kórház, repülőtér, gát, holt város
- űrközpont, Kármán-űrkikötő, magbank, laborok
- roncsok: hajó, bálna, rakétafokozat, műhold
- farmok, olajkutak, rádiótorony, napfarm stb.

A romok be vannak bútorozva, és lootot tartalmaznak. Roncsokból szerszámmal szerelsz ki alkatrészt, és van újrahasznosító és olajfinomító is.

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

**Egyéb.** Kódex könyv, táska, graffiti rajzpanellel, szerkeszthető HUD, célpanel, rover.

## Várható játékidő

A becslés átlagos tempót feltételez, túlélő módban, normál nehézségen, wiki és csalás nélkül.

| Szakasz | Egyedül | 2 fő | 3–4 fő |
|---|---|---|---|
| Halott Föld: túlélés, roncsok, első hajó, ion- és fúziós hajtás, pálya, Hold | 10–14 ó | 7–9 ó | 5–7 ó |
| Űrkikötő és anyahajó (üzemek, szekciók, indítás) | 8–12 ó | 5–8 ó | 4–6 ó |
| Belső bolygók (Mars, kisbolygóöv, irídium, plazmahajtás) | 4–6 ó | 3–4 ó | 2–3 ó |
| Óriásbolygók (Jupiter, Szaturnusz, jégóriások, 2 hajtómű) | 8–12 ó | 5–8 ó | 4–6 ó |
| A Naprendszer pereme (Plútó, Oort, turbóhajtás) | 4–6 ó | 3–4 ó | 2–3 ó |
| Proxima és Umbra (Vael-szál) | 4–7 ó | 3–5 ó | 3–4 ó |
| **Fő szál összesen** | **≈ 40–55 ó** | **≈ 26–38 ó** | **≈ 20–29 ó** |
| Mellékszálak: kutatóhajó, anyahajó-modulok, felszerelés, minden bolygó, 51 advancement | +25–40 ó | +15–25 ó | +10–18 ó |
| **Teljes kijátszás (100%)** | **≈ 65–95 ó** | **≈ 40–60 ó** | **≈ 30–45 ó** |

Miért nem osztódik egyenesen a létszámmal:
- A hajó és az anyahajó állapota a szerveren közös.
- A gyűjtögetés (anyagok, alkatrészek) jól párhuzamosítható. Az utazás, a felszállás és a közös javítások viszont nem.
- Az advancementek és a célpanel játékosonként haladnak.

## Tippek az induláshoz

- A **célpanel** (Objectives) végigvezet, a **H** gombbal a HUD átrendezhető.
- A Kódex könyv tud mindent az itemekről és a világokról.
- A rover a Holdon és a Marson csúszósabb, mert kisebb a gravitáció.
- A rover akkuja fogy (sebesség, lámpa, fúró): töltőállomás 4 blokkon belül, akkucella, vagy a 4 személyes napelemes teteje tölti. Vezetés közben N lámpa, G duda, V fúró, B vontatás, ⇧+jobb klikk raktér.
- Az üres, a hajó mellett (12 blokkon belül) parkoló roverek felszálláskor a raktérbe kerülnek (max. 2), leszálláskor a hajó mellé gurulnak.
