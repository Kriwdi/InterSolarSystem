# InterSolarSystem – ütemterv

Az eredeti ütemterv a 0–12. fázisra, az aktuális állapottal (frissítve: 2026-12-11). Az időbecslések **egy főre, heti 10–15 órás hobbi-fejlesztésre** szólnak, ±50%. Mindig csak az aktuális fázist építjük; minden fázis elején rövid összefoglaló és "kész, ha" feltétel készül.

| Fázis | Tartalom | Becslés | Állapot |
|---|---|---|---|
| 0. Előkészítés | döntések, repo, Fabric környezet, datagen alap | 1–3 hét | **kész** |
| 1. Alaprendszerek és tartalom-váz | alaprendszerek, mentés, tartalom-váz | 3–5 hét | **kész**: mentésformátum (v5), receptek, zsákmány, nyelvi tábla |
| 2. A hajó magja | hajótest, mozgás, belső tér, alrendszerek, alap sérülésmodell, HUD | 6–10 hét | **kész** (2a–2d). Kész, ha: vanilla világban felszáll, repül, leszáll, és a meghibásodás működik. Azóta: hajóosztályok bővítőkészletekkel (raktér, labor, megfigyelőfedélzet; `ship/ShipWing`) |
| 3. Tesztfelszállás, hibák, minigame-ek | tesztfelszállás robbanással, a javítás minigame-ekkel | 4–6 hét | **kész** (3a kimentés és gyártás, 3b rejtett hibák, diagnosztika, tesztfelszállás, sikertelen felszállás, 3c–3d három javító minigame és a multiszerszám, formás modellek). Hátra: kézi próba |
| 4. Időrendszer és utazás | időkonverzió, útszámító, eseményrendszer, offline szimuláció | 3–5 hét | **kész** (4a útszámító és v6 mentés, 4b navigációs konzol csillagtérképpel és Hold-megkerüléssel, 4c utazási események). Spec: `specs/2026-11-02-phase4-design.md` |
| 5. Orbit dimenzió és ISS | közös űr-dimenzió, állomások, roncsmezők | 5–8 hét | **kész** (5a orbit, mikrogravitáció, vákuum, dokkolás; 5b űrruha oxigénnel; 5c az ISS). Spec: `specs/2026-11-02-phase5-design.md`. Azóta: saját égbolt a Földdel. Hátra: roncsmezők |
| 6. Hold | első más égitest | 4–6 hét | **kész** (6a égbolt-renderelő a Földdel, 6b Hold-dimenzió kráterekkel és tengerekkel, 6c utazás és leszállás, 6d Apollo-helyszínek és a Tranquility bázis). Spec: `specs/2026-11-02-phase6-design.md`. **Itt dől el, hogy a mag-hurok szórakoztató-e: kézi próba kell.** |
| 7. A halott Föld világgen | saját chunk generator, biome-ok (legalább 10), struktúrák, kezdő élmény | 8–14 hét | **első változat kész** (12 biome, vanilla mob/érc/Nether/End nélkül, 7 űrérc, alkatrészek, hajtómű-készletek, titán szerszámok, 26 struktúra + holt város + metró, kezdőhely). Spec: `specs/2026-11-03-phase7-design.md`. Azóta: saját élőlények, olajfinomítás, bányászdrón, víztisztítás, testállapot (dózis, hő, súlytalanság, törés), rover, földi időjárás és fertőzés, túlélőtáborok és rádió, lakómodulok (valódi zárt tér, nyomás, sérülés) és áramhálózat (RTG, töltőállomás). Hátra: finomhangolás kézi próba után |
| 8. Mars és a külső rendszer kapuja | Mars, meghibásodott rover mint kulcs | 6–10 hét | **kész**: Mars, Kármán-űrkikötő, űrdaru, anyahajó (kerék, körcikkek, 4 modul, beszállóhíd), kutatókomp |
| 9. Aszteroidaöv, üstökösök, megújuló források | generált célpontok, drónok, bányaállomások | 4–7 hét | **kész**: kisbolygóöv, Ceres, bányászdrón |
| 10. Külső bolygók | Jupiter, Szaturnusz/Titán, Uránusz, Neptunusz (és Vénusz, Merkúr) | bolygónként 3–6 hét | **kész**, és azon túl: Plútó, Kuiper-öv, Oort-felhő, Proxima-rendszer, Umbra (fekete lyuk), a vael hírnév és nyelv (6 szint, 61 szavas nyelv, roncsok, Tessaral, Tanács, penthouse, vael technológia), felderítés (holotérkép, két szkenner, öt eltűnt expedíció), zene világonként (13 generált szám) és fénykésés a chatben; a hosszú út (hajó-élőhely CO₂-vel, vízzel és energiaelosztással, gravitációs hintamanőver, a Nap, Rime és Hollow, labor és távcső minijátékok, útközbeni események szellőző-drónnal, hibernáció, edzőgépek, rádióforgalom, hajónapló, árkád), Umbra Dyson-gyűrűje, az Alfa Centauri lényei (Mély Kórus, Mélyfúró, sósangolna, barlangi vitorlázó) hangriasztóval és kézi rezonátorral; a Naprendszer öt óriása, égbolt-néző fotókkal, a Nap megközelítése; a mélymező négy generált csillagrendszere; moduláris mélyűri állomások; az Ősök boltozatai fény-, hang- és súlyzárral; a Mars terraformálása; asszisztens drón; és a záró expedíció a horizonthajóval (idődilatáció, két befejezés) |
| 11. Multiplayer finomítás, balansz, polish | | 6–10 hét | nincs elkezdve |
| 12. Kiadás és fenntartás | | | nincs elkezdve |

## Tervek és specek

- **Megvan** (a `docs/superpowers/` alatt): spec és terv a 0., 1., 2a, 2b, 2c, 2d szeletre, és a 3. fázis terve (`specs/2026-11-02-phase3-design.md`).
- **Nincs meg:** spec vagy terv a 3–12. fázisra. Ezek a fázisok csak a fenti egysoros leírással és a `docs/project-brief.md` tartalmával rendelkeznek; minden fázis elején a szokásos folyamat indul (összefoglaló, kérdések ajánlással, spec, terv, végrehajtás, review).

## Következő lépések (2026-12-11)

1. **Kézi próba** egy új világban, a teljes ívre: kezdőhely, halott Föld, hajó, Hold, Mars, anyahajó, külső bolygók, Proxima. A tesztparancsok (`/iss goto`, `/iss mothership summon`, `/iss kit`, `/iss wing`; TUTORIAL 15. fejezet) gyorsítják.
2. **Finomhangolás a próba alapján:** nehézség, ritkaság, a struktúrák elhelyezése.
3. **11. fázis:** multiplayer finomítás és balansz.
4. **Folyamatban lévő bővítések** (sorrendben): ~~a Naprendszer óriásai, égbolt-néző, mélymező, mélyűri állomások, záró expedíció, Ősök boltozatai, Mars-terraformálás, asszisztens drón~~ (kész), ~~hosszú út, csillagok, árkád, Umbra Gyűrűje, óriáslények és hajóvédelem~~ (kész), ~~Vael-hírnév és nyelvtanulás~~ (kész), ~~holotérkép, nyersanyag-szkenner és eltűnt expedíciók~~ (kész), ~~zene világonként és kommunikációs késés~~ (kész), ~~struktúra-textúrák~~ (kész: kopott anyagok processzorokkal), hibavadászat (folyamatban; eddig: a kezdőcsomag térképe üres volt 26.3 alatt, a roncsérzékelőnek nem volt funkciója, 39 zsákmánytábla régi formátumú feltételeit és darabszámait a 26.3 csendben eldobta (selyemérintés, robbanás, mennyiségek), a gyémántjég megszerezhetetlen volt, a holotérkép textúrája képkockánként újraépült, halott játékosok testszinkronja, gépek áramjelzése világváltás után; új smoke-ellenőrzések: minden ládatábla gurul és ad darabszámot, a kezdőcsomag térképe jelöl, a blokkok selyemérintés- és robbanásfeltételei hatnak).

A 2026-11-02-i munka összefoglalója: `docs/status/2026-11-02-helyzetjelentes.md`.
