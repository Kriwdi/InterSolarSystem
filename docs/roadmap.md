# InterSolarSystem – ütemterv

Az eredeti ütemterv a 0–12. fázisra, az aktuális állapottal (2026-10-29). Az időbecslések **egy főre, heti 10–15 órás hobbi-fejlesztésre** szólnak, ±50%. Mindig csak az aktuális fázist építjük; minden fázis elején rövid összefoglaló és "kész, ha" feltétel készül.

| Fázis | Tartalom | Becslés | Állapot |
|---|---|---|---|
| 0. Előkészítés | döntések, repo, Fabric környezet, datagen alap | 1–3 hét | **kész** |
| 1. Alaprendszerek és tartalom-váz | alaprendszerek, mentés, tartalom-váz | 3–5 hét | **kész**: mentésformátum (v5), receptek, zsákmány, nyelvi tábla |
| 2. A hajó magja | hajótest, mozgás, belső tér, alrendszerek, alap sérülésmodell, HUD | 6–10 hét | **kész** (2a–2d). Kész, ha: vanilla világban felszáll, repül, leszáll, és a meghibásodás működik. Hiányzik: több hajótest-osztály, bővíthető belső tér |
| 3. Tesztfelszállás, hibák, minigame-ek | tesztfelszállás robbanással, a javítás minigame-ekkel | 4–6 hét | **kész** (3a kimentés és gyártás, 3b rejtett hibák, diagnosztika, tesztfelszállás, sikertelen felszállás, 3c–3d három javító minigame és a multiszerszám, formás modellek). Hátra: kézi próba |
| 4. Időrendszer és utazás | időkonverzió, útszámító, eseményrendszer, offline szimuláció | 3–5 hét | **kész** (4a útszámító és v6 mentés, 4b navigációs konzol csillagtérképpel és Hold-megkerüléssel, 4c utazási események). Spec: `specs/2026-11-02-phase4-design.md` |
| 5. Orbit dimenzió és ISS | közös űr-dimenzió, állomások, roncsmezők | 5–8 hét | **kész** (5a orbit, mikrogravitáció, vákuum, dokkolás; 5b űrruha oxigénnel; 5c az ISS). Spec: `specs/2026-11-02-phase5-design.md`. Hátra: saját égbolt a Földdel, roncsmezők |
| 6. Hold | első más égitest | 4–6 hét | **kész** (6a égbolt-renderelő a Földdel, 6b Hold-dimenzió kráterekkel és tengerekkel, 6c utazás és leszállás, 6d Apollo-helyszínek és a Tranquility bázis). Spec: `specs/2026-11-02-phase6-design.md`. **Itt dől el, hogy a mag-hurok szórakoztató-e: kézi próba kell.** |
| 7. A halott Föld világgen | saját chunk generator, biome-ok (legalább 10), struktúrák, kezdő élmény | 8–14 hét | **első változat kész** (12 biome, vanilla mob/érc/Nether/End nélkül, 7 űrérc, alkatrészek, hajtómű-készletek, titán szerszámok, 26 struktúra + holt város + metró, kezdőhely). Spec: `specs/2026-11-03-phase7-design.md`. Hátra: saját mobok, finomhangolás kézi próba után |
| 8. Mars és a külső rendszer kapuja | Mars, meghibásodott rover mint kulcs | 6–10 hét | nincs elkezdve |
| 9. Aszteroidaöv, üstökösök, megújuló források | generált célpontok, drónok, bányaállomások | 4–7 hét | nincs elkezdve |
| 10. Külső bolygók | Jupiter, Szaturnusz/Titán, Uránusz, Neptunusz (és Vénusz, Merkúr) | bolygónként 3–6 hét | nincs elkezdve |
| 11. Multiplayer finomítás, balansz, polish | | 6–10 hét | nincs elkezdve |
| 12. Kiadás és fenntartás | | | nincs elkezdve |

## Tervek és specek

- **Megvan** (a `docs/superpowers/` alatt): spec és terv a 0., 1., 2a, 2b, 2c, 2d szeletre, és a 3. fázis terve (`specs/2026-11-02-phase3-design.md`).
- **Nincs meg:** spec vagy terv a 3–12. fázisra. Ezek a fázisok csak a fenti egysoros leírással és a `docs/project-brief.md` tartalmával rendelkeznek; minden fázis elején a szokásos folyamat indul (összefoglaló, kérdések ajánlással, spec, terv, végrehajtás, review).

## Következő lépések (2026-11-02)

1. **Kézi próba** a 3. fázisra (`runClient`): kimentés a ládákból, receptek, diagnosztika, tesztfelszállás, sikertelen felszállás, vezetékezés.
2. **A 2. fázis maradéka:** több hajótest-osztály, bővíthető belső tér.
3. **Kézi próba a mag-hurokra és a halott Földre** (új világban): kezdőhely, biome-ok, struktúrák, ércek, hajtómű-készletek.
4. A 7. fázis második köre: ~~saját élőlények~~ (kész, 2026-12-08: nyolc lény, lásd TUTORIAL 4. fejezet), a struktúrák finomítása a próba alapján.

A 2026-11-02-i munka összefoglalója: `docs/status/2026-11-02-helyzetjelentes.md`.
