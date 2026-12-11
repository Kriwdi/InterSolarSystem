# InterSolarSystem – Játékos útmutató

Ez az útmutató végigvezet a mod jelenlegi tartalmán: hogyan indulj, mit csinálj a halott Földön, hogyan tartsd életben a hajót, és hogyan juss el a pályára, az ISS-re és a Holdra. A mod fejlesztés alatt áll; ami itt le van írva, az a legutóbbi buildben működik. Amit még nem lehet megcsinálni, azt a végén külön jelöltük.

> **Röviden:** új világban a lezuhant hajód mellett kezdesz. Fosztogasd ki a romokat, bányássz űrérceket, javítsd a hajót, építs űrruhát, aztán a navigációs konzolról indulj a pályára vagy a Holdra. A hajtómű-fejlesztésekhez a Föld érceiből és a Hold hélium-3-jából kell alkatrészeket gyártani.

---

## Tartalom

1. [Telepítés](#1-telepítés)
2. [Az első percek](#2-az-első-percek)
3. [A hajó](#3-a-hajó)
4. [A halott Föld](#4-a-halott-föld) · [Test, időjárás, fertőzés](#4b-test-időjárás-fertőzés) · [Rover](#4c-a-rover) · [Túlélőtáborok és rádió](#4d-túlélőtáborok-és-rádió)
5. [Nyersanyagok és feldolgozás](#5-nyersanyagok-és-feldolgozás)
6. [Romok és zsákmány](#6-romok-és-zsákmány)
7. [Receptek](#7-receptek)
8. [Kopás, meghibásodás, javítás](#8-kopás-meghibásodás-javítás)
9. [Rejtett hibák, diagnosztika, tesztrepülés](#9-rejtett-hibák-diagnosztika-tesztrepülés)
10. [Navigáció és utazás](#10-navigáció-és-utazás)
11. [Űrruha és oxigén](#11-űrruha-és-oxigén)
12. [Föld körüli pálya és az ISS](#12-föld-körüli-pálya-és-az-iss) · [Lakómodulok és áramhálózat](#12b-lakómodulok-és-áramhálózat)
13. [A Hold](#13-a-hold) · [A Mars](#13b-a-mars) · [A Vénusz](#13c-a-vénusz) · [A Merkúr](#13d-a-merkúr) · [Kisbolygóöv és Ceres](#13e-a-kisbolygóöv-és-a-ceres) · [A Jupiter](#13f-a-jupiter) · [Io és Európa](#13g-az-io-és-az-európa) · [Űrruha-modulok](#13h-űrruha-modulok) · [Umbra és a vaelek](#13p-mellékküldetés-umbra-a-fekete-lyuk-és-a-vaelek) · [Vael hírnév és nyelv](#13q-a-vaelek-hírnév-és-nyelv) · [Óriások és égbolt-néző](#13z3-a-naprendszer-óriásai-és-az-égbolt-néző) · [Mélymező](#13z4-a-mélymező-generált-csillagrendszerek) · [Mélyűri állomások](#13z5-mélyűri-állomások) · [Az Ősök boltozatai](#13z6-az-ősök-boltozatai) · [Mars terraformálása](#13z7-a-mars-terraformálása) · [Asszisztens drón](#13z8-az-asszisztens-drón) · [Záró expedíció](#13z9-záró-expedíció-a-horizonthajó)
14. [Hajtómű-fejlesztés](#14-hajtómű-fejlesztés)
15. [Parancsok](#15-parancsok)
16. [Tippek és gyakori kérdések](#16-tippek-és-gyakori-kérdések)
17. [Ami még nincs kész](#17-ami-még-nincs-kész)

---

## 1. Telepítés

1. Telepítsd a **Fabric Loadert** (0.20.1 vagy újabb) a **Minecraft 26.3**-hoz.
2. Töltsd le a **Fabric API**-t (0.165.0+26.3 vagy újabb), és tedd a `mods` mappába.
3. A mod jar-ját a GitHubon a [`ci-builds` ág `jar` mappájából](https://github.com/Kriwdi/InterSolarSystem/tree/ci-builds/jar) töltheted le. A fájl nevében benne van a build száma (pl. `intersolarsystem-1.0.0+build.70.jar`). Ezt is a `mods` mappába tedd, és **a régi `intersolarsystem` jar-t töröld onnan**, hogy csak egy legyen.
4. Indítsd el a játékot a Fabric profillal, és hozz létre egy **új világot**. A „halott Föld” csak új világban generálódik; a régi világok Föld-része marad, ami volt.

A mod tárgyai kreatív módban az **InterSolarSystem** fülön vannak (sisak ikon). Ha nem fér ki az első oldalra, a fülsor végén lapozó nyilak jelennek meg.

---

## 2. Az első percek

Az új világ kezdőpontja mellett, kelet felé áll a **hajód**: félig betemetve, égésnyommal, roncsokkal körülötte. A hajóteste törhetetlen, a nyugat felé néző ajtaja (a **hajóajtó**) visz be.

**Az első lépések sorrendje:**

1. **Nyisd ki a hordót** a hajó mellett. Benne: **Dr. Elena Ward búcsúlevele** (olvasd el!), a hajó **kézikönyvei**, 2 javítókészlet, multiszerszám, kőcsákány, fáklyák, kenyér, egy vödör víz, fémhulladék, vetőmag, 2 tölgycsemete, gyapjú.
2. **Szállj be** a hajóba (jobb klikk az ajtóra). Nézz körül: a hídon van a navigációs konzol, oldalt a diagnosztikai konzolok, a középső részben az ágyak, a raktár és a javítóállomás, hátul a gépterem.
3. A bal felső sarokban a **hajó állapotjelzője** (HUD) látszik: a fázis (leszállt, visszaszámlálás, repülés) és a nyolc alrendszer állapota százalékban.
4. Menj ki, és **kezdd a fosztogatást**: a környéken romok, lezuhant kapszulák, műholdak, bunkerek vannak (lásd [6. fejezet](#6-romok-és-zsákmány)). A fémhulladékból vas, a mentett vezetékből réz olvasztható.
5. **Gyűjts fát**: a halott fákból (elhalt rönk) saját deszka készül, a rönkből faszén égethető. Élő fák csak az oázisban vannak. **A Föld talaja terméketlen:** kapálni, vetni és csemetét ültetni csak a hajó belsejében lehet.
6. Készíts **kőcsákányt** (a kő megvan a föld alatt), és bányássz bauxitot és spodumént. Vascsákánnyal már titán, uraninit és monazit is bányászható.

> A Földön kevés élőlény maradt, és azok sem barátságosak: vaddisznók, kosok, savas varangyok, megvadult őrdrónok, rothadt kutyák, roncsmászók, porlepkék, és néha egy túlélő. Lásd [A Föld élőlényei](#a-föld-élőlényei). Élelmet a romokból, az oázisból, a vadászatból és a saját farmodról szerezhetsz.

---

## 3. A hajó

### Kívülről

Ahol a hajó leszáll, ott **állva** áll a **kutatóhajó**, mint egy rakéta (a belseje ettől még egy kényelmes, vízszintes szint):

- fehér törzs kék-narancs csíkokkal és kerek ablakokkal;
- fent sötétített üvegű pilótafülke-gyűrű, a csúcson piros jelzőfény;
- alul a hajtóműgyűrű fúvókái;
- három nyilazott borda leszállólábakkal és helyzetjelző fényekkel (piros és zöld);
- az oldalán, a talajszinten a **2 blokk magas ajtó**.

**A hajótest törhetetlen.** Kreatív módban guggolva le lehet bontani, ha takarítani kell. Felszálláskor a hajótest eltűnik, és a célnál újra felépül: a Földön, a Holdon és az ISS-nél is. Az ISS-nél a hajó az állomás elülső dokkolóportjához kapcsolódik, az ajtaja egyenesen a dokkolóadapterbe nyílik.

**A beszállás nem indítja el a hajót.** Felszállni csak a navigációs konzolról lehet.

### Belül (9 × 7 × 21 blokk)

| Rész | Mi van ott |
|---|---|
| **Híd** (orr) | padlóig érő panorámaablak és tetőablak, navigációs konzol, két diagnosztikai konzol, két **űrhajós ülés** |
| **Lakórész** (közép) | két ágy, hordók és két láda (raktár), javítóállomás, kerek ablakok, bal oldalt a hajóajtó |
| **Gépterem** (far) | reaktoroszlop rácsban, hajtóműnyílások a hátsó falban |

A falak, az ablakok, a konzolok és az ajtó **belülről nem bonthatók** (kreatívban sem). A ládákba, hordókba nyugodtan pakolhatsz: ez a hajó raktára, és veled utazik. Ha valahogy mégis kikerülsz a hajó terén kívülre, a játék visszatesz.

### Hajóosztályok és bővítés

A mentőkapszulát egy **bővítőkészlettel** másik hajóosztállyá alakíthatod. A készlettel a hajó belsejében bárhol **jobb klikkelj**: a lakórész jobb oldali falán ajtó nyílik, mögötte egy új, 7 × 5 × 10-es szárny épül. Egy hajónak egy bővítése lehet (a második készletet a hajó visszautasítja), az anyahajót pedig továbbra is az űrdarunál, modulokkal bővíted.

| Készlet | Hajóosztály | A szárnyban | Hatás a kopásra |
|---|---|---|---|
| Raktérbővítő készlet | Teher-/bányászhajó | 4 dupla láda, hordók, szállítóládák, barkácsasztal | a megerősített raktér miatt a **hajótest** fele annyit kopik |
| Labormodul-készlet | Kutatóhajó | **laborpad** (kódex-kutatás), főzőállvány, könyvespolcok, öntözött üvegházi ágyások növénylámpával, komposztáló | a növények tartják a levegőt: az **életfenntartás** nem kopik |
| Megfigyelőfedélzet-készlet | Felderítő | üvegfal és üvegtető, űrhajós ülések, olvasópult, cserepes növények | a kilátás miatt a **navigáció** és a **stabilizátor** fele annyit kopik |

A szárny falai, padlója és teteje belülről nem bonthatók, a berendezést viszont átrendezheted. Javításkor a szárny és az ajtó is megmarad. A `/iss ship info` megmutatja a hajó osztályát.

### Ülés

Az űrhajós ülésbe **jobb klikkel ülsz le**, és **guggolással (Shift) állsz fel**, mint a csónakból. Az ülésből a konzolok felé nézel. Saját ülést is gyárthatsz (3 gyapjú, 1 bőr, 2 fémhulladék, 1 vasrúd), bárhová lerakhatod.

### Kilátás az ablakokon

Az ablakokon a valódi helyzet látszik:

- **a Földön:** poros, bézs ég, alatta annak a biome-nak a festett, részletes felszíne, ahol a hajó áll (dűnék, repedt sósíkság, városromok felülről, mezők, olajkutak stb.);
- **pályán:** elöl, lent kitölti a látványt a Föld;
- **a Holdon:** kráteres holdfelszín, fekete ég csillagokkal, fölötted a Föld;
- **utazás közben:** a talaj elmarad, a bolygó mögötted zsugorodik, a cél elöl nő, a csillagok úsznak.

Felszálláskor és leszálláskor a kabin remeg, a hajtómű zúg, a visszaszámlálás sípol.

### A HUD

A bal felső sarokban, csak a hajóban:

- **fázis:** leszállt / felszállás 0:04 múlva / érkezés 0:11 múlva / leszállás;
- **nyolc alrendszer:** hajtómű, üzemanyag és energia, burkolat és páncél, életfenntartás, navigáció és kommunikáció, stabilizátor, leszálló- és indítóegység, raktér. Zöld: 70% vagy több, sárga: 20–69%, piros: 20% alatt;
- **aktív incidensek** a hátralévő idővel (az utolsó 15 másodpercben villognak);
- **piros figyelmeztető jel** azoknál az alrendszereknél, amelyeknek ismert rejtett hibája van.

### Célok és napló

Hogy ne vessz el, a jobb felső sarokban mindig látszik a **célkártya**:

- fent a **fejezet** (például *A halott Föld*) és hogy a fő történetből hány cél van kész (pl. 5/24);
- alatta a **következő cél** címe és egy rövid leírás arról, **mit csinálj és hol**;
- ha a célnak több lépése van (pl. a mindkét jégóriás, a négy modul), egy **folyamatjelző** is látszik;
- egy vonal alatt a **mellékszálak** egy-egy sorban: *Az anyahajó* (sárga, az anyahajó indulása után nyílik meg) és *Umbra és a vaelek* (lila, a Proxima b után vagy ha rátalálsz az Umbrára).

A célok **maguktól teljesülnek**, ahogy játszol: a játék figyeli, hol jártál, mi van nálad, mit építettél meg és melyik hajtómű van beszerelve. Teljesítéskor felül egy **„CÉL TELJESÍTVE”** sáv csúszik be egy hanggal, a chatbe is kiíródik, és a kártya a következő célra lép. A célok a világhoz tartoznak, a csapat együtt halad.

**Napló (O gomb):** bal oldalt a fejezetek (kész/összes), jobb oldalt a kiválasztott fejezet összes célja leírással, pipával vagy folyamatjelzővel. A még meg nem nyílt fejezetek „???”-ként látszanak. Itt kapcsolhatod ki és be a célkártyát, és innen nyílik a HUD-szerkesztő is.

### A HUD szerkesztése

A **H gombbal** (vagy a naplóból) nyílik a **HUD-szerkesztő**. Minden HUD-elem körül keret látszik a nevével:

- **húzd** az egérrel, hogy máshová tedd (a képernyő szélére rápattan);
- **görgess** felette, hogy kisebb vagy nagyobb legyen (50–200%);
- **jobb klikk** rá: elrejtés vagy újra megjelenítés (a rejtett elem piros kerettel látszik);
- **Mind alaphelyzetbe**: minden vissza a helyére.

Szerkeszthető: a hajóállapot, a radar, a szalagfeliratok, a célkártya, a célértesítő, és a vanilla elemek is: gyorssáv (a tapasztalattal együtt), életerő (a páncéllal), éhség és levegő, hatások, főellenség-sáv, pontszámtábla. Ha egy elem épp nem látszik (például a radar csak manővernél), a helyén egy szürke doboz mutatja, hová kerül. A beállítás a `config/intersolarsystem-hud.json` fájlba mentődik. Mindkét gomb átállítható a Beállítások → Irányítás menüben, az *InterSolarSystem* csoportban.

### Előrelépések (advancementek)

A vanilla előrelépések ki vannak kapcsolva (egy halott Földön úgysem lehetne őket megszerezni, és nincs is közük a modhoz). Helyettük három fül van:

- **InterSolarSystem:** az egész út a hajótól az Umbráig, elágazva: a hajó és a hajtóművek, a Hold, az űrkikötő és az anyahajó, a bolygók sorban, a Proxima, oldalt a kutatókomp és a kerék bezárása. Ezek a célokkal együtt teljesülnek, és a világ minden játékosa megkapja őket (aki később csatlakozik, belépéskor). A fontosabbak tapasztalatot is adnak.
- **Földi lét** *(rejtett fül)*: akkor nyílik meg, ha **ágyban alszol a Proxima b-n**, vagyis Vöröskutat választod otthonnak. Benne: kereskedés egy lakossal, búzavetés, állattenyésztés, macska szelídítése, horgászat, kenyér a vörös nap alatt, a kapitány naplója a harangtoronyban, az alapítók archívuma a Magvetőben, és a kihívás: **Vöröskút polgára** (az első hat egyszerre).
- **Vael lét** *(rejtett fül)*: akkor nyílik meg, ha **lakosztályt foglalsz a Halón**. Benne: gravitonzseton, kereskedés egy vaellel, vael építőanyag, szingularitáslencse és az első ugrás vele, lumengyümölcs, fénypáfrány ültetése, az obszervatórium naplója, a hírnév szintjei (Látogató, Vendég, Barát, Rokon), harminc vael szó, a három nagy feladat (adatmagok, kollektor, Tessaral), a dupla ugrás gravitációs talppal, és két rejtett: mi történik, ha leesel a peremről, és ha kitaszítanak.

**Mindkettő is lehet:** aki ingázik a két hely között, mindkét fület megnyithatja, és jár neki a rejtett **Két világ polgára** kihívás is (ágy a Proxima b-n + lakosztály a Halón).

### A kódex és a hátizsák

Az eszköztárban a pajzsslot fölött két új hely van:

- **Kódex** (a felső): ez a könyv **mindig nálad van**, és nem lehet kivenni, eldobni vagy elveszíteni (halálkor is megmarad). Kattints rá, vagy nyomd meg a **K** gombot, és megnyílik. Három füle van: **Tárgyak**, **Világok**, **Lények**, mindegyiknél látszik, mennyit találtál meg az összesből. Amit még nem láttál, az „???”.
  - Egy tárgy akkor kerül a kódexbe (**felfedezve**), amikor először nálad van; egy lény, amikor először meglátod; egy világ, amikor rálépsz.
  - **Kikutatva** (✦): a világ azonnal az, amint rálépsz (gravitáció, levegő, méret, felfedezhető helyek). Egy lény akkor, ha legyőzöl egyet (életerő, támadás, ellenséges-e). Egy tárgyat **laborpadon** kell megvizsgálni: használd a padot a tárggyal a kezedben, vagy **guggolva, üres kézzel**, és akkor mindent megvizsgál, ami nálad van.
  - Egy kikutatott tárgynál látszik, **miből készül**, **mivé olvasztható** és **mibe használható fel**. Ezt a játék a receptekből olvassa ki, és ha az egeret egy ikon fölé viszed, látszik a neve.
- **Hátizsák** (az alsó): ide egy hátizsákot tehetsz (csak azt). **Jobb klikk** a slotra, és megnyílik, nem kell kézbe venni. Kézben jobb klikkel is nyílik. 27 helye van, a tartalma a táskában marad, ha kiveszed vagy átadod. Táskát táskába nem lehet tenni. A hordott hátizsák halálkor is megmarad. Recept: `S L S / L C L / L L L` (S: fonal, L: bőr, C: láda).

Kreatív módban az eszköztár fülén a két slot a páncél jobb oldalán van.

---

## 4. A halott Föld

A tengerek kiszáradtak, és nincs Nether és End (a portál nem visz sehová). Tizenkét biome van:

| Biome | Hogy néz ki | Mit érdemes ott keresni | Veszély |
|---|---|---|---|
| **Hamusivatag** | hamu, salakkő, kvarchomok | csonkok, salakszikla, kvarchomok (szilícium) | – |
| **Kiszáradt tengerfenék** | repedezett iszap, homok, sókéreg | halott korallok, csonthalmok, szárazra került hajóroncs, bálnacsontváz | – |
| **Megkövült erdő** | durva föld, kavics | megkövült fák, bunkerek, laktanya | – |
| **Sugárzó kráter** | sugárfertőzött talaj, izzó trinitit | robbanási kráterek, sok uraninit, mérgező hordók | **sugárzás** |
| **Befagyott megapolisz** | hó, tömör jég | holt város felhőkarcolókkal, magbank, metró, befagyott kolónia | hideg (még nincs hatása) |
| **Savas mocsár** | savas iszap, sár | savas tavak, elhalt fák, benőtt kolónia | **a víz mar** |
| **Szeméthegyek** | préselt hulladék | hulladékhalmok, elromlott bányászdrónok | – |
| **Sósivatag** | sókéreg, sótömb | lítiumos sókéreg, űrközpont, repülőtér, napelemfarm | – |
| **Mély kanyonok** | vörös homok, színes rétegzett falak | óriás kanyonok, gát | magas falak |
| **Oázis** (nagyon ritka, kicsi) | oázisfű, élő talaj, tiszta víz, fák | az utolsó élő hely: a túlélők menedéke, **élő talaj** és **tiszta víz** (ezek kellenek a hajó farmjához) | – |
| **Elhagyott farmvidék** | barna fű, durva föld | szalmabálák, tanya silóval, kiszáradt földek | – |
| **Olajmező** | kátrányos homok, olajpala | olajkutak tartállyal, kátránytócsák (lassítanak) | – |

**Hangulat:** minden biome-nak saját hangja van (szél a hamusivatagban és a sóban, jégrepedés és nyögő tornyok a megapoliszban, Geiger-ketyegés a kráterben, bugyogó sav a mocsárban, csúszó fémhulladék a szeméthegyeken, a szivattyúk dobbanása az olajmezőn, madárcsicsergés az oázisban), saját részecskéi (hamu, hópelyhek, szentjánosbogarak), és mindenfelé ott a régi világ: **elhagyott autók**, **halottak**, elszabadult **rakományládák**, a tengerfenéken és a megkövült erdőben **kövületek**, a megapoliszban **jégtüskék**.

**Veszélyek:**

- **Élőlények:** lásd lent, [A Föld élőlényei](#a-föld-élőlényei).
- **Savas mocsár:** a vízben sebződsz és megmérgeződsz.
- **Sugárzó kráter:** amíg a biome-ban vagy, lassan sebződsz és éhezel.
- **A teljes űrruha (mind a négy darab) mindkettő ellen véd.**

### A Föld élőlényei

Ami túlélte, az megtanult harcolni érte. Mindegyiknek saját mozgása, hangja és viselkedése van; a legtöbb jelez, mielőtt támad.

| Élőlény | Hol él | Hogyan viselkedik | Mit ad |
|---|---|---|---|
| **Rozsdahátú vaddisznó** | hamusivatag, megkövült erdő, farmvidék, kanyonok, oázis | csordában jár. Ha 4 blokkon belül mész hozzá (nem guggolva, kaja nélkül a kezedben), háromszor morog, aztán **kapar és nekiront**. A rohamot ki lehet kerülni: ha falnak megy, **megszédül** pár másodpercre. Megütve az egész csorda rád jön. Krumplival, répával, céklával szaporítható. | nyers vaddisznóhús (sütve 8 éhség), bőr |
| **Hamukos** | megapolisz, szeméthegyek, sósivatag, kanyonok, oázis | nyájban mászik a sziklákon (1 blokkot simán fellép, nagyot ugrik, nem sérül zuhanáskor). Félénk, de ha sarokba szorítod, **fejel** és ellök. **Nyírható** (1–3 szürke gyapjú, lassan visszanő). Búzával szaporítható. | nyers kosshús (sütve 6 éhség), szürke gyapjú, csont |
| **Savas varangy** | savas mocsár, olajmező, oázis | ugrálva jár, tartja a távolságot, **felfújja a torkát** (látszik, ha készül), és savgolyót köp: sebez és megmérgez. A sav nem fog rajta. | savmirigy, nyálkagolyó |
| **Őrdrón** | megapolisz, sósivatag, kráter, szeméthegyek, olajmező | egy ponthoz kötve **járőrözik** a levegőben. Ha meglát, a lencséje **gyorsan villog** (célzás), aztán **háromlövéses sorozatokat** ad le, és körözik körülötted. Sérülten füstöl és szikrázik. A túlélőkre is lő. | roncsfém, vezeték, áramkör |
| **Túlélő** | ritkán bárhol, gyakrabban az oázisban | ember baltával. Nem támad, de megvédi magát, és harcol a kutyákkal és a mászókkal; a drónok elől elfut. **Cserél:** ha a kezedben sült húst, kenyeret, almát, sült krumplit, répát, krumplit vagy tiszta vizes kannát tartasz és jobb klikkelsz, ad érte valamit (roncsfém, vezeték, áramkör, tömítő, javítókészlet, akkumulátorcella, oxigénpatron). Pár csere után ki kell várni, amíg újra van mit adnia. Üres kézzel beszélget. | roncsfém, fonal |
| **Rothadt kutya** | szinte mindenhol, éjjel és sötétben | **falkában** vadászik: előbb **körbejár** kb. 7 blokkra, aztán egyszerre rontanak rád, és rád ugranak. Éjszaka **vonyít**, a falka felel. A túlélőkre és a malacokra is vadászik. | csont, rothadt hús |
| **Roncsmászó** | szeméthegyek, kráter, olajmező, tengerfenék, kanyonok | háromlábú fémpók: **falon is felmászik**, fúróval támad, ami a **mellvértet és a lábvértet koptatja**. Nem ég, nem mérgezhető. | roncsfém, vezeték, néha áramkör vagy akkumulátorcella |
| **Porlepke** | oázis, megkövült erdő, farmvidék, mocsár | nappal pihen, éjjel repül, és **a fényhez gyűlik** (fáklya, lámpa). Ártalmatlan, halványan világít. | – |

**Tippek:**

- A vaddisznó elől **guggolva** el lehet osonni, vagy tarts a kezedben krumplit/répát.
- A drón ellen fedezék kell: a lövései egyenesen jönnek, a fal megállítja őket.
- A kutyafalkát **háttal a falnak** érdemes fogadni, hogy ne tudjanak körbevenni.
- A **savmirigyből** tömítő (savmirigy + nyálkagolyó + üvegpalack → 2 tömítő) és akkumulátorcella (középen savmirigy, két oldalt roncsfém, felül rézrúd) is készül.
- A húsok kemencében, füstölőben és tábortűzön is megsülnek.
- Ha egy túlélőt megtámadsz, visszaüt; ha megölöd, nincs többé, akitől cserélhetnél.

### Az oázis és a hajó farmja

A Föld talaja halott: kapálni, vetni, ültetni csak a **hajó belsejében** lehet, és ott is csak **élő talajon**.

- **Élő talaj:** az oázisban az oázisfű és az alatta lévő föld ásóval kiásva élő talajt ad. A menedéktelep ládáiban is van.
- **A hajóban** kapával az élő talajból termőföld lesz. Közönséges földet hiába viszel fel, az halott marad.
- **Tiszta víz:** az üres **vizeskannát** (3 alumíniumrúd + 1 üveglap a mintában, 2 db) az oázis vizébe mártva tiszta vizes kanna lesz. Máshol a víz **szennyezett**: a kanna **szennyezett vizes kanna** lesz, amit **fel kell forralni** (kemencében vagy tábortűzön), vagy **meg kell szűrni** (szennyezett kanna + légszűrő + faszén a barkácsasztalon).
- **Bányászdrón:** a szeméthegyeken elromlott bányászdrónok hevernek. **Javítókészlettel** megjavíthatod, **akkumulátorcellával** feltöltheted (cellánként 4 egység, legfeljebb 8). Feltöltve időnként kibányász egy ércet a közelében (7×7 blokkos területen, 6 blokk mélyen), és a mellette vagy alatta lévő ládába (tölcsérbe, hordóba) teszi, ha nincs ilyen, a tetejére. Minden érc egy egységnyi töltésbe kerül. Üres kézzel jobb klikk: megmutatja a töltöttséget. Szétszedni csak akkor érdemes, ha nem kell.
- **Menedéktelep:** minden oázisban áll egy kis telep: üvegházkupola terménnyel, víztisztító torony, lakómodul ágyakkal, ládákkal és terminállal, napelemek, és három sír. Itt éltek az utolsók, akik az oázist életben tartották.

---

## 4b. Test, időjárás, fertőzés

A testállapotot a saját HUD-panel mutatja (a **H** HUD-szerkesztőben áthelyezhető). A nehézség (`/iss difficulty`) mindezt skálázza.

- **Sugárdózis (mSv):** összeadódik, és csak lassan bomlik le. Források: a sugárzó kráter talaja és pora, napszél a belső bolygókon nappal, kozmikus sugárzás, a Jupiter övei, napkitörés. 1 Sv felett sugárbetegség (hányinger, gyengeség), 6 Sv felett halálos. **Doziméter** mutatja a pontos értéket. A **jódtabletta** megelőz, a **berlini kék** kiüríti a szervezetből a radioaktív anyag egy részét. (Recept: vasrúd + lazurit + üvegpalack; a lazurit a Földön nem bányászható, laborok és kórházak ládáiban találod.)
- **Testhő:** biomonként és napszakonként más a hőmérséklet. Tűz, menedék, bőrruha, melegítő- és hűtőtasak és a szkafander hőpajzsa segít.
- **Súlytalanság:** hosszú űrbeli tartózkodás alatt leépülnek az izmok. Utána gravitációban lassú és gyenge vagy, és könnyebben törik a csont. **Erősítő gumiszalaggal** edzhetsz.
- **Lábtörés** nagy esésből: **sín** kell rá, addig lassú vagy.
- **Szkafander-kopás:** 30% alatt magától kilyukad, és a modulok akadoznak.

**Földi időjárás.** Negyed-fél óránként jön egy front, és 5-10 percig tart. Egy perccel előtte jelet ad az ég, az **időjárás-állomás** (blokk, jobb klikk) pedig percre pontosan előre jelez.
- **Savas eső:** marja a páncélt, a szkafandert és a bőrt. Kiirtja a vetést, a füvet és a lombot, a termőföldből durva föld lesz, a réz oxidálódik. Tető alatt biztonságos.
- **Hamuvihar:** pár blokkos látótáv, fáradtság, kopó szkafander. A spórák hamutüdőt okozhatnak.
- **Hóvihar:** a szél 20+ fokkal hűti a hőérzetet, és lelassít.
- **Sugárzó porfelhő:** a kráterből sodródik, szabad ég alatt gyorsan nő a dózis.

**Fertőzés.**
- **Hamutüdő:** a spórák hamuviharban, a savas mocsárban, vagy köhögő társtól (4 blokkon belül) kerülnek a tüdőbe.
- **Sebláz:** rothadt kutya harapásából.
- A lefolyás szakaszai: lappangás → köhögés → láz → gyengeség → végül halálos. A jól táplált test (majdnem tele étel) néha eleve legyőzi.
- Kezelés: az **antibiotikum**-kúra (recept: barna gomba + cukor + üvegpalack; a gomba a halott Földön nem nő, bunkerek éléskamráiban, kolóniákban és a magbankban van) visszaszorítja és kiírtja, a hajó **gyógyszeres szekrénye** is kúrát indít, a **kórházi ágy** teljesen meggyógyít.
- Megelőzés: a **légzőmaszk** (fejre) vagy egy zárt szkafander véd. A maszk szűrője eltömődik; légszűrővel cserélhető.

Teszt: `/iss weather forecast`, `/iss weather <front> [perc]` (`clear`, `acid_rain`, `ash_storm`, `blizzard`, `fallout`).

## 4c. A rover

Két rover van:
- a **felderítő** (2 személyes);
- a **teherszállító** (4 személyes, napelemes tetővel).

Mindkettőnek akkuja, fényszórója és raktere van, és felszerelhető rá **fúró** és **csörlő**.
- Vezetés közben: **N** lámpa, **G** duda, **V** fúró, **B** vontatás (csörlő), **⇧ + jobb klikk** raktér.
- **Akku:** a sebesség, a lámpa és a fúró fogyasztja. Tölti az árammal ellátott **töltőállomás** 4 blokkon belül (napelem, RTG vagy akkubank kell rá, lásd [12b](#12b-lakómodulok-és-áramhálózat)), egy **akkucella**, vagy a teherszállító napelemes teteje.
- **Garázskapu:** felhúzható kapu, rovergarázshoz.
- A Holdon és a Marson csúszósabb, mert kisebb a gravitáció.
- **Hajóra rakodás:** az üres, a hajó mellett (12 blokkon belül) parkoló roverek felszálláskor a raktérbe kerülnek (legfeljebb 2), leszálláskor a hajó mellé gurulnak.

## 4d. Túlélőtáborok és rádió

**Táborok.** A halott Földön lakott túlélőtáborok állnak: palánk, őrtorony haranggal és időjárás-állomással, sátrak, víztorony, üvegház, piac rádióval. 16 féle nevük és mottójuk van; a rádió és a tábla ugyanazt a nevet használja. A lakók a tábor körül élnek, és ha valaki meghal, idővel új jön.

**A hirdetőtábla** (jobb klikk) a tábor szíve.
- **Hírnév** táboronként:

  | Szint | Hírnév |
  |---|---|
  | Ellenség | −20 alatt (látásra lőnek) |
  | Idegen | 0-tól |
  | Ismerős | 15-től |
  | Megbízható | 50-től |
  | Közénk tartozó | 120-tól |

  Csere +1, feladat +8 / +10 / +16, a tábor megvédése +2 ölésenként és +12 ha kitart. Egy lakó megölése −45.
- **Csere:** 16 ajánlat, a jobbak magasabb szinttől. A készlet fogy, félnaponta (12 000 tick) töltődik.
- **Feladatok** (egyszerre 3):
  - **szállítás:** tiszta víz, gyógyszer, alkatrészek;
  - **tisztogatás:** rothadt kutyák, roncsmászók vagy drónok a tábor 128 blokkos körzetében;
  - **az eltűnt felderítő:** a tábla megadja az irányt, a távolságot és a kerekített koordinátát. Ha 72 blokkon belül érsz, megtalálod a nyomát: jelzőtűz füstje, felborult tábor, a hordóban az **azonosító lapkák**, és a rothadt kutyák, amik végeztek vele. A lapkákat vidd vissza.
- **Támadások** pár naponta: éjjel kutyafalka, nappal roncsmászók vagy drónok. A táblán látszik, ha épp támadás van. Ha segítesz és a tábor kitart, nagyot nő a hírneved.

**Rádió.** **Kézi rádió** (receptből, vagy Megbízható szinten cserébe), vagy a **rádióállomás** blokk üres kézzel. A skála 88,0–108,0 MHz, ±1 és ±0,1 léptékkel, és van keresés is. Elhangolva (0,2 MHzen belül) recseg, és szavak esnek ki.

| MHz | Adó |
|---|---|
| 91.4 | Az Aurora Konzorcium régi vészhelyzeti adása, ami ismétlődik, és nem mindig igaz |
| 96.8 | Túlélők sávja: a hatótávon belüli tábor hív, koordinátával (kézi rádió 1500, állomás 4000 blokk) |
| 99.9 | Automata időjárás-szolgálat (ugyanaz, mint az időjárás-állomás) |
| 103.3 | **Számállomás:** a hozzád legközelebbi elásott rejtekhely két koordinátáját olvassa fel, számjegyenként. A helyet rozsdás vasrács-árboc jelöli villámhárítóval, alatta 3 blokkal egy láda. 24 rejtekhely van, 500 és 3000 blokk között |
| 107.1 | Ismeretlen jeladó, csak a Proxima-rendszerben fogható… |

Teszt: `/iss camp standing <érték>`, `/iss camp raid` (a legközelebbi táborban, 64 blokkon belül).

---

## 5. Nyersanyagok és feldolgozás

A vanilla ércek (vas, szén, gyémánt stb.) **nem generálódnak**. A barlangok és a mélypala megmaradtak, de bennük az űrprogram ércei vannak, mindegyik kő- és mélypala-változatban.

| Érc | Hol | Csákány | Mit ad | Feldolgozás |
|---|---|---|---|---|
| **Bauxitérc** (vörösbarna) | 0–140 magasságban, gyakori | kő | nyers bauxit | kemencében → **alumíniumrúd** |
| **Titánérc** (kékesszürke) | -40–70 között | vas | nyers titán | kemencében → **titánrúd** |
| **Uraninitérc** (zöld, halványan világít) | mélyen, a sugárzó kráterben bőven | vas | nyers urán | kemencében → **dúsított urán** |
| **Spodumenérc** (rózsaszín) | -16–96 között | kő | lítiumpor (2–4) | – |
| **Monazitérc** (narancssárga) | mélyen, -64–20 között | vas | ritkaföldfém-por (1–3) | – |
| **Olajpala** | föld alatt, az olajmezőn sok | kő | bitumen | finomítva üzemanyag és műanyag |
| **Lítiumos sókéreg** | a sósivatag felszínén | kézzel/ásóval | lítiumpor | – |
| **Kvarchomok** | a hamusivatagban | ásó | kvarchomok blokk | kemencében → **szilíciumlapka** |

A Szerencse varázslat növeli a hozamot. A Selyemérintés magát az érctömböt adja.

**Vas és réz csak kimentésből van:**

- fémhulladék → **vasrög** (kemence), 9 rögből vasrúd;
- mentett vezeték → **rézrúd** (kemence);
- rozsdás panel → 2 fémhulladék (kézzel).

**Egyéb hasznos átalakítások:**

- elhalt rönk → 4 elhalt fa deszka (ebből lap, lépcső, kerítés, és minden, amihez deszka kell);
- elhalt rönk → faszén (kemence);
- sókéreg → üveg (kemence).

---

## 6. Romok és zsákmány

A struktúrák ládáiban és hordóiban kimentett technológia, élelem és alapanyag van. Mindegyik típusnak saját zsákmánytáblája van.

| Struktúra | Hol | Jellemző zsákmány |
|---|---|---|
| **Kis bunker** (betonbódé homokzsákokkal; lent zsilip, nappali hálófülkével, konyha, rádiósarok, generátorterem, raktár, mosdó, szellőzőakna) | szinte mindenhol | fémhulladék, vezeték, áramkör, javítókészlet, gyapjú, élelem |
| **Nagy bunker** (kétszintes kormányzati óvóhely: parancsnoki terem térképasztallal, híradó, hálóterem, étkező, konyha, gyengélkedő; lent generátorcsarnok, víztisztító, fegyverraktár, archívum, műhely; felszíni blokkház) | hamusivatag, megkövült erdő, kanyon, farmvidék, szeméthegyek, megapolisz | katonai felszerelés, javítóállomás, élelem |
| **Űrközpont** (kilövőállás lángárokkal, 45 m-es szervizto­rony, három darabba tört rakéta, villámhárító-tornyok, víztorony, üzemanyaggömbök, kupolás irányítóbunker lépcsőzetes konzolsorokkal, lelátó, rakétakert) | sósivatag, hamusivatag | titánlemez, alumínium, űrruhadarabok, mágnes, akkumulátor, **ritkán ionhajtómű-készlet** |
| **Kutatólabor** (üvegfalú előcsarnok recepcióval és karanténkapuval, zsilipes BSL-3 labor, fülkék, mintatartályok, hibernációs kapszulák, emeleten irodák és pihenő, tetőgépház) | megkövült erdő, megapolisz, savas mocsár, sósivatag | áramkör, szilícium, ritkaföldfém, lítium, akkumulátor, napelem |
| **Kutatóállomás** (gólyalábas modulok fedett átjárókkal: lakómodul, labor, energiamodul, garázs a hójáróval, meteorológiai árboc, antenna, zászlósor) | sósivatag, megapolisz, sugárzó kráter, tengerfenék | titán, alumínium, űrsisak, javítókészlet |
| **Magbank** (Svalbard-szerű: ékportál fényművészeti panellel, föld- és jéghalom, hosszú alagút, irányítóterem, három trezor: egy lezárt, egy kifosztott, egy beomlott) | befagyott megapolisz | vetőmagok, csemeték, krumpli, répa, bogyó, csontliszt |
| **Terraformáló kísérlet** (gyűrűs légkörfeldolgozó torony, repedt biokupola halott kerttel, kondenzátortartályok, tükörsorok, vezérlőépület, mérgező túlfolyótó) | sugárzó kráter, savas mocsár, sósivatag, hamusivatag | laborzsákmány |
| **Napelemfarm** (panelsorok, inverterek, kerített alállomás transzformátorokkal, kidőlt távvezeték-oszlop, vezérlőépület, beragadt tisztítórobot) | sósivatag, hamusivatag, farmvidék | ipari zsákmány |
| **Gát** (íves gátfal koronaúttal és lámpákkal, árapasztó zsilipek, vízkivételi tornyok, szelepház, turbinacsarnok három generátorral, kiszáradt tározó egy hajóval) | mély kanyonok | ipari zsákmány |
| **Rádióállomás** (50 m-es rácsos árboc pihenőkkel, stúdió, adóterem, gépész szobája, generátorok, ledőlt parabolaantenna, drótkerítés) | szeméthegyek, megkövült erdő, megapolisz, farmvidék | áramkör, vezeték, mágnes, vörös por |
| **St. Raphael kórházkomplexum** (hatszintes L alakú épület, sürgősségi bejárat mentőautókkal, kórtermek, intenzív osztály, műtők, helikopter-leszálló a tetőn, hullaház a pincében, drótkerítéses karanténtábor sátrakkal) | megapolisz, hamusivatag, farmvidék, savas mocsár | orvosi zsákmány, aranyalma, feljegyzések |
| **Katonai tábor** (szögesdrót, kapu őrbódéval, két barakk, étkező konyhával, fegyverraktár, gépjárműszín teherautókkal és dzsippel, őrtornyok, helikopter-leszálló roncsolt helikopterrel) | hamusivatag, kanyon, megkövült erdő, szeméthegyek | fegyver, páncél, TNT, titánlemez |
| **Aurora International repülőtér** (220 blokkos kifutó a végén kiégett, három darabra tört géppel, gurulóút, betonplatform parkoló utasszállítóval, háromszintes terminál utasbeszálló hidakkal és tábori kórházzal, 44 m-es irányítótorony, hangár, üzemanyagtelep, parkoló autóroncsokkal) | sósivatag, kiszáradt tengerfenék (nagyon ritka) | városi, rakomány-, ipari és labor-zsákmány |
| **Olajkút** (valódi alakú himbás kút, tárolótartályok, csővezeték, kezelőfülke, kiömlött olaj) | olajmező | ipari zsákmány, bitumen |
| **Tanya** (kétszintes lakóház tornáccal, konyhával, nappalival és hálószobákkal; pajta istállóval, szénapadlással és traktorral; siló, szélkerekes kút, madárijesztő, karám) | farmvidék | vetőmag, bőr, gyapjú, eszközök |
| **Lezuhant teherkapszula** (kráterben, szétterült ejtőernyővel), **műhold** (széttört napelemszárnyak a csúszásnyom végén), **rakétafokozat** (orral a földbe fúródva, bejárható szerelvényrekesz) | mindenhol | élelem, fémhulladék, alumínium, napelem |
| **Automata bánya** (szállítótorony kötélkerékkel, akna, sínes táró drónokkal, drónhangár töltőállásokkal, szalagszállító, meddőhányók, vezérlőkonténer) | szeméthegyek, kanyon, olajmező | ipari zsákmány; a drónokból áramkör, vezeték, akkumulátor |
| **Kolóniák** (benőtt, leégett, befagyott; központi kupola közösségi térrel és hidropónikus gyűrűvel, öt modul csőfolyosókon: hálóterem, rendelő, műhely, rádió, raktár; leszállópálya egy kompronccsal, rover, napelemek) | oázis/savas mocsár, hamusivatag/kráter, megapolisz | élelem, titán, gyapjú, bőr, űrsisak |
| **Konténerszállító hajó** (dőlt testtel, konténerekkel, felépítménnyel, híddal és gépházzal), **kékbálna-csontváz** | kiszáradt tengerfenék | rakomány, iránytű, térkép, arany |
| **Holt megaváros** (kereszteződések közlekedési lámpákkal, sugárutak autóroncsokkal, katonai ellenőrzőpontok, leomlott épületek; 90–110 m-es üvegfelhőkarcolók szerverszinttel, irodaházak, panelházak, rendőrség cellákkal, természettudományi múzeum T-rex csontvázzal, üzletsor, park) | befagyott megapolisz, hamusivatag | városi, katonai és labor-zsákmány minden épületben |
| **Bunkerhálózat** (föld alatt: parancsnoki központ őrházzal és aknával a felszínre, sínes alagutak kábeltálcákkal, hálótermek emeletes ágyakkal, étkező, hibernációs terem, gyengélkedő, fegyverraktár, hidropónia, víztisztító, archívum, beomlott alagútvégek) | bármely szárazföldi biome, világonként legalább 3 | bunker-, katonai, orvosi, élelmiszer- és labor-zsákmány |
| **Verdant-laboratórium** (ahol a Szürke Virágzás kiszabadult: négy üvegházcsarnok, a 4-es betörve, háromszintes laborépület, elszigetelő blokk zsilippel, öntözőcsatorna, alatta mintatároló trezor) | savas mocsár, megkövült erdő, farmvidék, világonként legalább 2 | labor- és kutatóállomás-zsákmány, magok |
| **Metróhálózat** (állomás lépcsővel, alagutak) | megapolisz, hamusivatag, farmvidék, szeméthegyek | városi zsákmány, élelem |

**Roncsérzékelő.** Az első keresőeszköz a halott Földön: egy iránytű, egy mentett vezeték, két fémhulladék és egy akkucella (`" V "`, `"FIF"`, `" A "`). Jobb kattintásra kb. 640 blokkon belül megkeresi a legközelebbi romot (a fenti táblázat bármelyikét), kiírja a nevét, a távolságát és az irányát, és a képernyő tetején lévő iránytűsávot két percre rá állítja. Ha már egy rom mellett állsz (40 blokkon belül), megnevezi, és a következő, más fajtájú felé mutat. 5 másodperc a töltése, 64 használat után akkucellával újratölthető a barkácsasztalnál. A Földön kívül csak zúgást hall.

**A Föld 20 000 blokk széles** (világhatár ±10 000). A ritka nagy romokból (repülőtér, kórház, megaváros, űrközpont, magbank, gát, kolóniák, oázis-menedék, bunkerhálózat, Verdant-labor) minden világban garantáltan van legalább egy-kettő, a középponttól pár kilométerre, a legsíkabb közeli helyen.

### Történet: feljegyzések, adatszalagok, terminálok, kézikönyvek

A romokban megtudhatod, mi történt a Földdel (Halcyon, a Szürke Virágzás, a Hamutüdő, a Rövid Háború, az Exodus).

- **Feljegyzés** (kézírásos cetli): jobb klikk kézben → lapozható olvasó (nyilak, görgő, ←/→ billentyűk).
- **Adatszalag**: csak **adatterminálban vagy rádióban** játszható le: kézben a szalaggal kattints jobb gombbal a gépre. A gépből szól (a közelben mindenki hallja): kattanás, zúgás, a beszélők torzított rádióhangja és a helyszíni effektek. Közben felirat jelenik meg a képernyő alján. A kezdő hordóban van egy **rádió** és egy szalag.
- **Műszaki kézikönyv**: a hajó minden rendszeréhez (navigáció, indítási lista, kitérő manőverek, javítás, reaktor és
  hűtés, űrruha, diagnosztika, hajtómű-fejlesztés, farm). A kezdő hordóban nyolc van, a hajtómű-kézikönyv űrközpontokban.
- **Adatterminál**: a bunkerekben, laborokban, kórházban, rádiótoronyban, magbankban, kolóniákban, oázisban és
  űrközpontban egy-egy terminál a hely saját naplóját mutatja (jobb klikk).
- A tárgy nevén túl a leírásában (tooltip) a címe is látszik, így tudod, mit találtál.

Majdnem minden ládatípusban van esély egy, a helyhez illő feljegyzésre, szalagra vagy kézikönyvre (a kórházban az
ápolónő naplója, a rádiótoronyban a Bárka-2 utolsó adása, az oázisban a gondnok üzenete stb.).

**Városi berendezések:** az új romokban 49 új blokk van (repedt és kormos beton, aszfalt útburkolati jelekkel, üvegfal, csempék, irodai bútorok, kórházi ágyak, infúziós állványok, autó- és mentőautó-roncsok, sugárhajtómű, közlekedési lámpa, homokzsák, szögesdrót, karanténsorompó, plakátok). Kibányászva megkapod őket, így építhetsz is belőlük.

**Csontvázak:** a romokban emberi maradványok (fekvő, falnak dőlve ülő, összegömbölyödött, szkafanderes) és állatok
(kutya, tehén, ló) mesélik el az utolsó perceket. Csontot adnak, ha kibányászod őket.

**Elszórt törmelék:**

- **fémhulladék-kupac:** 1–3 fémhulladék, néha vezeték;
- **törmelék:** kavics, néha fémhulladék;
- **elromlott bányászdrón:** áramkör, vezeték, fémhulladék, néha akkumulátorcella.

---

### Energia, szétszerelés és bontás

**Áramhálózat.** A gépek kábellel (a hajós fekete-sárga kábel, 3 mentett vezeték = 6 kábel) kapcsolódnak az áramforrásokhoz; egymás mellett állva kábel nélkül is.

| Áramforrás | Teljesítmény | Mire figyelj |
|---|---|---|
| **Napelem** | 2 kW | csak nappal, szabad ég alatt |
| **Dízelaggregátor** | 8 kW | üzemanyag kell (jobb klikk vele): szén/faszén, bitumen, finomított üzemanyag (a legtovább ég), szénblokk, fa; csak akkor éget, ha kell az áram |
| **Akkumulátortelep** | tárol | a felesleges napenergiát eltárolja, és hiánykor visszaadja |

Jobb klikk üres kézzel bármelyikre: állapot (üzemanyag, töltöttség).

**Szétszerelés a helyszínen.** A roncsokat, gépeket és berendezéseket (autók, sugárhajtómű, szerverszekrény, italautomata, aggregátor, terminál, bányászdrón, közlekedési lámpa, hibernációs fülke stb.) **lépésenként** szedheted szét:
- **multiszerszám**: csavarok, burkolatok, áramköri lapok;
- **vágópisztoly**: fémvágás (recept: mentett vezeték + fémhulladék + akkumulátorcella).

Minden kattintás egy lépés, és mindegyik ad alkatrészeket. Ha rossz a szerszám, a kijelző megmondja, mi kell. Az utolsó lépés után a tárgy eltűnik.

**Bontógép.** Ami alkatrész vagy talált tárgy, azt nyersanyagra bontja: a fémhulladékból vasrög lesz, a vezetékből réz, az áramkörből szilícium, arany és réz, az üvegszilánkból üveg, a műanyagból és gumiból bitumen, és így tovább (kb. 100 féle tárgyat ismer).
- **Betöltés:** jobb klikk a tárggyal (egyszerre az egész köteg), legfeljebb 4 köteg fér bele.
- **Üres kézzel:** állapot (áram, sor, kihozatal, modulok). Guggolva üres kézzel visszakapod a sort.
- **Áram:** 4 kW kell, plusz 2 kW modulonként.
- **Kimenet:** a kész anyag a mellette álló ládába vagy hordóba megy, ha nincs ilyen, a tetején kiesik.
- **Kihozatal:** alapból 55–75%.
- **Modulok** (a bontógép mellé, bármelyik oldalára téve):
  - **daráló**: kétszer gyorsabb;
  - **olvasztó**: +15% kihozatal, a fémhulladék rögtön vasként jön ki;
  - **szétválogató**: +10% kihozatal, és kijönnek a ritka anyagok is (ritkaföldfém, arany, izzópor stb.).
- Mindhárom modullal közel 100% a kihozatal.

**Olajfinomítás.** A **finomítómodul** (2 vasrúd, 1 titánlemez, 2 vödör, 1 kohó, 1 áramkör, a bontógép mellé téve) a bontógépbe töltött **bitument**, **olajpalát** és **kátrányhomokot** lepárolja: bitumenenként fele eséllyel **finomított üzemanyag** és fele eséllyel **műanyag** jön ki (egy olajpala vagy kátrányhomok két bitumennek számít). Mellette az olvasztó több üzemanyagot, a szétválogató több műanyagot ad.

| Termék | Mire jó |
|---|---|
| **Finomított üzemanyag** | a hajó **javítóállomásán** jobb klikkel tankolsz vele: az üzemanyag- és energiarendszer +25%; a dízelaggregátorban a legtovább ég; az űrkikötő üzemanyagtelepén +8 hajtóanyag |
| **Műanyag** | 2 víztartály (7 műanyag, 1 üveglap), hátizsák (5 műanyag, 2 fonal, 1 láda), 2 légszűrő (2 műanyag, 1 faszén) |

### Kármán-űrkikötő és az anyahajó

Világonként 3 hatalmas űrkikötő van, a középponttól kb. 6–8 km-re (460 × 340 blokk). Itt indultak a Bárkák, és itt építheted meg a saját anyahajódat. Több űrkikötőt is helyreállíthatsz.

> **Régebbi világ?** Az űrkikötő (és a repülőtér) a korábbi verziókban csak a kezdősarkánál generálódott le: hiányzott a szerelőcsarnok nagy része, az erőmű, az üzemanyagtelep. Ez javítva van, de a már bejárt területen a hiányzó rész nem pótlódik. Új világban, vagy a világ egy még be nem járt űrkikötőjénél minden a helyén van (`/locate structure intersolarsystem:karman_spaceport`).

**Lépésről lépésre:**

1. **Keresd meg.** A kezdőhordóban van egy **térkép a Kármán-űrkikötőhöz** (piros X jelöli), és két kézikönyv: *Az űrkikötő* és *Az anyahajó*.
2. **Bárhol kezded, a kikötő elmondja, merre menj.** Kattints jobb klikkel bármelyik vezérlőszekrényre: az ellenőrzőlista megmutatja, melyik létesítmény jön, **és merre van** („Erőmű: 140 m, keletre”). Üres kézzel kattintva egy működő szekrény a következő lépést mondja.
3. **Takarítás:** minden szekrény körül **törmelék** (törmelék, törött beton) van; ezt el kell takarítani.
4. **Anyagok:** az ellenőrzőlista soronként mutatja, mi kell, mennyi van nálad, és **honnan szerezheted** (pl. „titánérc → rúd → lemez”, „a Hold felszíne”). A tárgyat kézben tartva kattints a szekrényre; leadja, amennyit kell.
5. **Kalibrálás:** ha minden anyag megvan, jön a minijáték (nyomás, vezetékezés vagy szelep).

**A létesítmények sorrendben** (mindegyikhez kell, hogy az előző működjön):

| # | Létesítmény | Hol? | Anyag | Honnan? |
|---|---|---|---|---|
| 1 | **Erőmű** (kupolás reaktor, hűtőtornyok) | a kikötő szélén, a két hűtőtorony mellett | 16 kábel, 4 áramkör, 6 titánlemez, 2 urán fűtőelem | kábel: recept; áramkör: romok, gépek szétszerelése; titán: titánérc → rúd → lemez; urán: uraninit a sugárzó kráterből |
| 2 | **Indítóközpont** | a szerelőcsarnokkal szemben, az út túloldalán | 8 áramkör, 8 vezeték, 8 üvegszilánk, 2 akkumulátor | romok, betört ablakok, gépek szétszerelése |
| 3 | **Gyártócsarnok** (benne a **gyártógép**) | az indítóközpont mellett, szintén az út túloldalán | 8 titánlemez, 4 ritkaföldfém-mágnes, 6 áramkör, 16 vas | mágnes: monacit érc → ritkaföldfém-por + vas |
| 4 | **Üzemanyagtelep** | a gyártócsarnok mögött, a nagy tartályoknál | 16 cső, 16 fémhulladék, 8 alumínium, 2 áramkör | alumínium: bauxit olvasztása |
| 5 | **Szerelődaru** (benne a **darukonzol**) | a nagy szerelőcsarnokban, középen | 8 kábel, 8 titánlemez, 4 akkumulátor, 2 mágnes | |

Az **erőmű** urán fűtőelemet éget (egy rúd kb. három napig tart), és időnként **meghibásodik**: ilyenkor javítókészlettel kattints a szekrényre, és jön egy szelepes minijáték. Ha az erőmű áll, az egész űrkikötő leáll. Az **üzemanyagtelep** a helyreállítás után **hajtóanyagot** tárol: bitumen +2, finomított üzemanyag +8, hélium-3 regolit +12 egység (a szekrényre kattintva adod le).

> A vezérlőszekrények máshol (bunkerekben, kolóniákon, az anyahajón) csak díszek; ott a szekrény ezt meg is mondja. Az anyahajó fedélzetén a szekrény az anyahajó állapotát mutatja.

**Az anyahajó felépítése:**

6. **Gyártógép:** guggolás + jobb klikk vált a szekciókészletek között; a gyártógép kiírja a kiválasztott készlet teljes anyaglistáját (forrásokkal), és jelzi, ha **épp ez a darunak következő** szekció. Utána a tárgyakat kézben tartva leadod az anyagokat, és kész a készlet.
   - A **hajtómű-, reaktor- és laborkészlethez holdi anyag kell** (hélium-3 regolit, ilmenit, mare bazalt): ehhez előbb a saját kutatóhajóddal el kell jutnod a Holdra.
   - A berendezéshez kellő tárgyak (rácsos tartó, darukampó, állomásüveg, állomásablak, labor­asztal, mintatartály, emeletes ágy, irodai íróasztal, italautomata) **receptből is elkészíthetők**, nem csak a romokból (lásd a [Receptek](#7-receptek) részt).
7. **Darukonzol:** sorban add a készleteket: gerinc, törzs, hajtóművek, reaktor, életfenntartás, farm, labor, szállás, hangár, híd. Üres kézzel kattintva megmondja, mi jön, és merre van a gyártógép. A daru látványosan, blokkról blokkra építi fel a csarnokban (a törzs a legnagyobb, néhány perc).
8. **Indulás:** ha mind a tíz kész, és a telepen legalább 600 hajtóanyag van: **guggolás + jobb klikk üres kézzel a darukonzolra**. A közelben állók a fedélzetre kerülnek.

**Az anyahajó** egy **kerék**, 120 blokk átmérőjű:
- középen a **központ** (hub) áll egy tengelyen: négyszintes dob, a tengelyben létra. A fő szint a küllők találkozása, ide érkezel a fedélzetre. Fölötte a raktár, legfelül egy üvegtetős társalgó, legalul a hajtóműterem;
- körülötte a **gyűrű 12 körcikkből** áll, és **mindegyik körcikket a saját küllője köti be a központba**;
- a gyűrű körcikkei két fedélzetesek, a fedélzetek között létra van. Egy folyosó fut körbe, a körcikkek határán ajtókkal;
- a daru a tíz szekcióból a központot, a hajtóművet és **8 körcikket** épít meg: kelet felé a híd, aztán a szállás, délen a kapu a dokkolóporttal, a farm, nyugaton az életfenntartás, a reaktor, északon a hangár, végül a labor;
- **a kerék 4 helyen nyitott**: ezekbe a résekbe kerülnek az űrdaru moduljai, és **ha mind a négy kész, a kör bezárul**. Amíg egy rés üres, a szomszédos körcikk ajtaja üveggel van lezárva.
- A **gyártógépen** készülnek a szekciókészletek: guggolás + jobb klikk vált a készletek között, utána leadod az anyagokat.
- A **hajtómű-, reaktor- és laborkészlethez holdi anyag kell** (hélium-3 regolit, ilmenit, mare bazalt).
- A **darukonzolnak** sorban add a készleteket: gerinc, törzs, hajtóművek, reaktor, életfenntartás, farm, labor, szállás, hangár, híd. A daru látványosan, blokkról blokkra építi fel a csarnokban (a törzs a legnagyobb, néhány perc).
- Ha mind a tíz kész, és a telepen legalább 600 hajtóanyag van: **guggolás + jobb klikk üres kézzel a darukonzolra = indulás**. A közelben állók a fedélzetre kerülnek.
- **A fedélzeten:**
  - A hídon áll a **kormányállás**: guggolva lapozod a célokat (Föld és Hold körüli pálya, majd a Merkúr, a Vénusz, a Mars, a kisbolygóöv és a Jupiter körüli pálya), és kiírja az út hosszát; sima kattintással indulsz. A Föld–Hold rendszeren belül kb. 10 perc az út, a távoli bolygókhoz a valódi átviteli idők szerint hosszabb; közben események történnek, néha **meghibásodás** (hűtőkör, energiabusz, légtisztítók): a hajó megáll, amíg valaki **javítókészlettel a kormányhoz** nem megy és meg nem oldja a javítótáblát.
  - **Az anyahajó a mozgó bázis.** A kishajó csak a Föld–Hold rendszerben repül (Föld, Föld körüli pálya, Hold). Minden, ami ennél távolabb van, az anyahajóval érhető el: az anyahajó leparkol a bolygó körüli pályán, a kishajó a navigációs konzolon a **„Anyahajó”** céllal **kiköt a kapu-körcikk dokkolóportján**: a gyűrű déli külső falából egy üvegfalú, kivilágított **beszállóhíd** nyúlik ki, a hajó ennek a végén áll, kilenc blokkra a keréktől. Ha a hajó elmegy, a híd marad, a végét üveg zárja le. Kívülről a hajó osztálya is látszik: a teherhajó oldalán konténer, a kutatóhajón üvegház, a felderítőn üvegbuborék, onnan pedig leszáll a bolygóra (vagy annak holdjára), és vissza.
  - **Hajtómű:** az anyahajó fúziós hajtóművel (3-as szint) indul; ezzel a Merkúr, a Vénusz, a Mars és a kisbolygóöv érhető el. A Jupiter rendszeréhez 4-es szint kell: a **plazmahajtómű-készletet** (irídium a kisbolygóövből) kézben tartva kattints a kormányra.
  - A hangárban a **hangárlift** levisz a pálya alatti égitestre. A **kutatókomppal** a holdakra is leszállhatsz (lásd [A kutatókomp](#a-kutatókomp)). Egy lerakott hangárlift (recept: titán, antenna, áramkör, mágnes, akkumulátor) bárhonnan visszavisz a hangárba.
  - **A körcikkek:**
    - **híd** (lent a kormányállás, állomások két ívben, hologram-asztal; fent eligazító és kapitányi kabin);
    - **szállás** (lent étkező konyhával; fent kabinok ággyal, szekrénnyel, íróasztallal);
    - **kapu** (lent a zsilip a dokkolóporttal, szkafanderszekrények, javítóállomás; fent gyengélkedő és társalgó);
    - **farm** (két szint termő ágyás);
    - **életfenntartás** (lent légtisztítók és vezérlés; fent víztartályok);
    - **reaktor** (két szint magas csarnok, középen az álló reaktorgyűrű);
    - **hangár** (két szint magas, a kutatókomp bölcsője, hangárlift);
    - **labor** (lent biológia és anyagvizsgálat; fent felmérőszoba és könyvtár).
  - **Régi mentés:** ha a hajód még a régi, cső alakú anyahajó volt, a következő indításkor kerékké épül át. A ládák tartalma a központ felső szintjén, a tengely körüli ládákba kerül, a kutatókomp és a kishajó pedig átkerül az új helyére.
  - A farmfedélzeten az élő talaj megművelhető.

### Az űrdaru és a modulok

Az anyahajó hangárjában, a hangár-vezérlőpult mellett áll az **űrdaru-konzol**. Ezzel a hajó saját darujával négy kiegészítő modult építhetsz. **Mindegyik egy körcikk**, ami a kerék egy-egy résébe kerül a saját küllőjével, és ha mind a négy kész, a gyűrű teljes kör lesz. Nem kell hozzá készlet, és vissza sem kell menni a Földre: az anyagot közvetlenül a konzolnak adod le, és a daru blokkról blokkra felépíti a modult, bárhol jár éppen a hajó.

1. Jobb klikk a konzolra: kiírja a kiválasztott modult, a hatását és az anyaglistát (honnan szerezhető).
2. **Guggolás + jobb klikk üres kézzel**: a következő modul. A leadott anyag modulonként megmarad.
3. A tárgyat kézben tartva kattints a konzolra: leadja, amennyi kell. Ha minden megvan, a daru nekilát (a burkolat kb. fél perc).

| Modul | Hol? | Anyag | Hatás |
|---|---|---|---|
| **Sugárvédő burkolat** (óvóhely-körcikk: árnyékolt falak, priccsek, terelőárboc a tetőn) | a reaktor és a hangár közötti rés | 32 titánlemez, 32 mare bazalt, 8 irídiumrúd, 16 rácsos tartó | a napkitörés és a mikrometeor-zápor többé nem okoz meghibásodást |
| **Extra tartályok és raktér** (raktér-körcikk, a tetején két tartály) | a labor és a híd közötti rés | 48 alumínium, 16 titánlemez, 24 cső, 8 vasblokk | minden út **negyedével rövidebb**; két szinten ládák és hordók sorai |
| **Megfigyelőkupola és labor** (üvegboltozatos körcikk, a tetején üvegkupola) | a szállás és a kapu közötti rés | 48 állomásüveg, 12 rácsos tartó, 2 laborasztal, 2 mintatartály, 12 áramkör | a **távcső** egy pilléren áll (létrán fel); kiírja az itteni égitesteket (gravitáció, ismert helyszínek), és minden útvonalat az idejével és a szükséges hajtómű-szinttel |
| **Napelem- és RTG-szárny** (energia-körcikk RTG-kkel, és egy 40 blokkos napelemszárny kifelé a gyűrűből) | a farm és az életfenntartás közötti rés | 24 napelemcella, 24 rácsos tartó, 32 kábel, 4 urán fűtőelem | az **energiabusz** többé nem hibásodik meg |

A fedélzeti vezérlőszekrények kiírják, hány modul kész.

### A kutatókomp

> Nem a saját (álló, rakéta alakú) kutatóhajód: a kutatókomp egy második, kisebb jármű, ami az anyahajóhoz tartozik.

A kutatókomp egy kis, belül körbejárható űrhajó, ami az **anyahajó hangárjában** lakik. Vele az anyahajó pályájáról leszállhatsz a bolygóra **és a holdjaira is** (a hangárlift csak a fő égitestre visz le), akár közvetlenül egy küldetés-helyszín mellé, aztán visszarepülsz és **dokkolsz a hangárban**.

1. **Készlet:** az űrkikötő **gyártógépén** guggolás + jobb klikkel válaszd ki a **kutatókomp-készletet** (az utolsó a sorban), és add le az anyagokat: 12 titánlemez, 8 áramkör, 6 akkumulátorcella, 2 javítókészlet.
2. **Összeszerelés:** az anyahajó hangár-körcikkében (északon), a bölcső előtti szervizsorban áll a **hangár-vezérlőpult**, a hangárlift közelében. Kattints rá a készlettel: a hangárdaru kb. 10 másodperc alatt összerakja a hajót a bölcsőben.
3. **Beszállás:** az ajtó a hajó jobb oldalán (a pult felé) van. Bent hátul két **raktárláda** és egy szekrény, középen a labor és az ülések, elöl a **felderítő szkenner** és a **kormány**.
4. **Repülés:** a kormányon **guggolás + jobb klikk** lapozza a célokat, **sima jobb klikk** indít. 5 másodperc a visszaszámlálás (maradj bent!), aztán a hajó mindenkivel együtt átrepül. A ládák tartalma veled jön.
   - **Célok:** az anyahajó állomásának minden szilárd égiteste: a Föld körüli pályáról a Föld, a Hold körüliről a Hold, a Mars körüliről a Mars, a kisbolygóövből a Ceres, a Jupiter körüliről az Io, az Európa, a Ganümédész és a Kallisztó, és így tovább. Mindegyiknél választhatod a **leszállózónát** vagy **valamelyik ismert helyszínt** (például Apollo 15, Viking 1, a JUICE lezuhanási helye). A hajó a helyszín mellé, egy sík részre száll le, nem rá.
   - A gázóriásokra és a lebegő mezőkre (kisbolygóöv, gyűrűk) nem száll le: oda a hangárlift visz.
   - Amíg az anyahajó úton van, csak a hangárba lehet visszarepülni.
5. **Dokkolás:** a kormányon válaszd az **„Az anyahajó hangárja (dokkolás)”** célt. A hajó visszaáll a bölcsőbe, és a dokkolókarok rögzítik.
6. **Robotpilóta:** ha a hajó lent maradt (vagy elromlott benne valami), a hangár-vezérlőpulton **guggolás + jobb klikk üres kézzel** hazahozza, ha senki sincs benne. Dokkoláskor a hajó minden része újraépül.
7. **Felderítő szkenner:** jobb klikk rá: kiírja az égitest gravitációját, és a legközelebbi tíz ismert helyszínt távolsággal és iránnyal („Viking 1: 2300 m, északnyugatra”). A hangárban azt mutatja, hol jár az anyahajó, és hány cél érhető el.

## 7. Receptek

A receptek a receptkönyvben is megjelennek. Az alábbi táblázatok a pontos hozzávalókat mutatják.

### A hajó felszerelése

| Tárgy | Hozzávalók |
|---|---|
| Javítókészlet | 2 fémhulladék, 1 mentett vezeték, 1 vasrúd, 1 mentett áramkör |
| Javítóállomás | 5 fémhulladék, 1 vasrúd, 2 vezeték, 1 áramkör |
| Diagnosztikai konzol | 5 fémhulladék, 1 üveglap, 2 áramkör, 1 vörös por |
| Navigációs konzol | 3 fémhulladék, 2 üveglap, 1 iránytű, 2 áramkör, 1 vezeték |
| Multiszerszám | 2 vasrúd, 1 áramkör, 1 vezeték, 3 fémhulladék |
| Roncsérzékelő | 1 iránytű, 1 vezeték, 2 fémhulladék, 1 akkucella (újratöltés: érzékelő + akkucella) |
| Rozsdás panel (2 db) | 4 fémhulladék |
| Raktérbővítő készlet | 4 titánlemez, 1 láda, 1 hordó, 2 alumíniumrúd, 1 javítókészlet |
| Labormodul-készlet | 4 titánlemez, 1 üveg, 1 áramkör, 1 főzőállvány, 1 búzamag, 1 javítókészlet |
| Megfigyelőfedélzet-készlet | 3 üveg, 4 titánlemez, 1 áramkör, 1 javítókészlet |

### Űrruha

| Darab | Hozzávalók |
|---|---|
| Űrsisak | 2 fémhulladék, 1 áramkör, 2 gyapjú, 1 üveglap |
| Űrruha (oxigéntartály) | 5 gyapjú, 2 vezeték, 1 vasrúd, 1 fémhulladék |
| Űrnadrág | 6 gyapjú, 1 fémhulladék |
| Űrcsizma | 2 gyapjú, 2 fémhulladék, 2 bőr |

Állatok nincsenek, ezért gyapjút és bőrt a romokban találsz: bunker, város, tanya, kolónia, kórház. A kezdőhordóban is van gyapjú.

### Űrséta és oxigén

| Tárgy | Hozzávalók |
|---|---|
| Biztosítókötél | 2 vasrúd, 4 gumihulladék |
| Kötéltekercs | 8 madzag, 1 vasrúd |
| Nitrogéntartály (2 db) | 4 alumínium, 1 üvegpalack |
| Manőverező egység (MMU) | 2 alumínium, 1 áramkör, 2 titánlemez, 1 akkumulátorcella, 2 nitrogéntartály |
| MMU utántöltés | MMU + 2 nitrogéntartály |
| Oxigénpalack (2 db) | 2 alumínium, 2 perklorátkéreg, 1 üvegpalack |
| Oxigénpalack | 2 alumínium, 2 ilmenit, 1 üvegpalack |
| Oxigénpalack (2 db) | 2 sarki jég, 1 üvegpalack, 1 akkumulátorcella |
| Oxigénpalack (2 db) | 2 ceresi jég (vagy 2 európai jég), 1 üvegpalack, 1 akkumulátorcella |

### A távoli világok

| Tárgy | Hozzávalók |
|---|---|
| Irídiumrúd | irídiumérc kemencében / kohóban |
| Vasrúd | nikkel-vas érc kemencében / kohóban |
| Plazmahajtómű-készlet | 4 titánlemez, 2 irídiumrúd, 2 mágnes, 1 fúziós hajtómű-készlet |
| Hőpajzs-modul | 4 titánlemez, 3 fehér gyapjú, 1 áramkör, 1 radiátor |
| Nyomásálló modul | 6 titánlemez, 2 mágnes, 1 áramkör |
| Sugárvédő modul | 4 irídiumrúd, 4 alumínium, 1 áramkör |
| Kiegészítő tartály | 4 alumínium, 4 oxigénpalack, 1 áramkör |
| Puskapor (2 db) | 1 kénkéreg, 1 faszén |
| Csontliszt (3 db) | 1 ammóniafelhő |
| Vízpalack | 2 vízfelhő, 1 üvegpalack |
| Urán fűtőelem (4 db) | 2 titánlemez, 1 fémes hidrogén |

A **hematitgömböcskék** kohóban vasrúddá olvaszthatók.

### Alkatrészek

| Alkatrész | Hozzávalók | Darab |
|---|---|---|
| Titánlemez | 2 titánrúd (formátlan) | 1 |
| Napelemcella | 3 üveglap, 3 szilíciumlapka, 2 alumíniumrúd, 1 vezeték | 2 |
| Akkumulátorcella | 1 rézrúd, 4 alumíniumrúd, 2 lítiumpor | 1 |
| Ritkaföldfém-mágnes | 5 ritkaföldfém-por, 1 vasrúd | 2 |
| Urán fűtőelem | 2 titánlemez, 1 dúsított urán | 1 |
| **Ionhajtómű-készlet** | 4 titánlemez, 1 mágnes, 2 akkumulátorcella, 1 áramkör, 1 napelemcella | 1 |
| **Fúziós hajtómű-készlet** | 4 titánlemez, 1 hélium-3 regolit (Hold), 2 urán fűtőelem, 1 áramkör, 1 mágnes | 1 |

### Az anyahajó berendezése

Ezek a romokban is megtalálhatók, de receptből is készülnek (a gyártógép ellenőrzőlistája megmondja, melyik szekcióhoz mi kell).

| Tárgy | Hozzávalók | Darab |
|---|---|---|
| Rácsos tartó | 5 alumíniumrúd (X alakban) | 4 |
| Darukampó | 1 vaslánc, 3 vasrúd, 1 titánlemez | 1 |
| Állomásüveg | 4 alumíniumrúd, 5 üveg | 4 |
| Állomásablak | 4 alumíniumrúd, 4 üveg, 1 titánlemez | 4 |
| Laborasztal | 3 kőlap (sima kő), 4 vasrúd, 1 áramkör | 1 |
| Mintatartály | 5 üveg, 2 vasrúd, 1 áramkör | 1 |
| Emeletes ágy | 6 vasrúd, 2 gyapjú | 1 |
| Irodai íróasztal | 3 deszka, 2 vasrúd | 1 |
| Italautomata | 6 vasrúd, 2 üveg, 1 áramkör | 1 |

### Titán szerszámok

Ugyanaz a minta, mint a vas szerszámoknál, titánrúddal: csákány, fejsze, ásó, kapa, kard. Valamivel jobbak a vasnál, és jóval tartósabbak (900 használat).

---

## 8. Kopás, meghibásodás, javítás

**Kopás:**

- Minden repülés koptatja az alrendszereket; a hajtómű repülésenként kb. 8%-ot veszít.
- Ha a **hajtómű** vagy a **leszálló- és indítóegység** 20% alá esik, a hajó nem tud felszállni.

**Incidensek repülés közben:**

- Repülés közben 10 másodpercenként esély van egy incidensre a sérült alrendszereken. Minél rosszabb az állapot, annál nagyobb az esély; 70% felett nincs esély.
- Az incidens típusai: rövidzárlat, túlmelegedés, szivárgás, nyomásvesztés, tűz.
- **60 másodperc** van a javításra, különben az alrendszer 25%-ot veszít.

**Hol jelenik meg a hiba?** Minden incidens a hajó egy konkrét pontján látszik, az alrendszer helyén:

| Incidens | Mit látsz | Mivel javítod a helyszínen | Minijáték |
|---|---|---|---|
| Rövidzárlat | **szikrázó panel** a falon (szikrák, sercegés) | **forrasztópáka** | vezetékezés |
| Túlmelegedés | **gőzölgő szellőző** a falon (gőz, sziszegés) | **multiszerszám** | szelep |
| Szivárgás, nyomásvesztés | **szivárgó cső** a mennyezeti hűtőcsövön | **tömítőhab** | nyomás |
| Tűz | **elektromos tűz** a padlón (láng, füst) | **poroltó** (vagy egy vödör víz) | nincs, azonnal elalszik |

- Kattints jobb gombbal a hibára a megfelelő szerszámmal. A **javítókészlet** mindenhol működik (helyette).
- Ha rossz eszköz van a kezedben, a chat megmondja, mi kell.
- A **javítóállomás** is megmaradt: oda vive a készletet a legsürgősebb hibát javítja, ugyanúgy, mint eddig.
- Ha a hibát megjavítottad (bárhogyan), a fal vagy a cső visszaáll.

**Szerszámok receptjei:**

| Szerszám | Hozzávalók | Tartósság |
|---|---|---|
| Forrasztópáka | 1 rézrúd, 1 vasrúd, 1 vezeték (átlósan) | 32 javítás |
| Tömítőhab (2 db) | 1 bitumen + 1 üvegpalack | elfogy |
| Poroltó | 1 vasrög, 5 alumíniumrúd, 1 vödör | 12 oltás |
| Légszűrő-patron | 2 gyapjú + 1 faszén | – |

A kezdőhordóban is van forrasztópáka, tömítőhab, poroltó, légszűrő, cső és kábel.

**Multiszerszám:**

- A második kézben tartva a 40% feletti könnyű hibákat minijáték nélkül javítod.
- A súlyosabb hibáknál kisebb táblát kapsz.
- 48 használatig bírja.

---

### A hajó rendszerei: reaktor, hűtés, életfenntartás, csövek, kábelek

A **gépteremben** (a hajó farában):

| Gép | Hol | Mennyi | Mivel töltöd |
|---|---|---|---|
| **Hajóreaktor** | középen, a rács mögött | 8 egység, repülésenként 1 | urán fűtőelem: +4 |
| **Hűtőfolyadék-tartály** | bal hátsó sarok | 4 egység, repülésenként 1 | tiszta vizes kanna vagy jégtömb (jég, tömör jég, kék jég, hótömb): +2 |
| **Életfenntartó egység** | jobb hátsó sarok | 4 egység, repülésenként 1 | légszűrő-patron: +4 |

Jobb klikk üres kézzel: kiírja, mennyi van benne, és mivel töltheted. A tesztrepülés nem fogyaszt.

**Csövek és kábelek.** A hűtőcsövek (rézszínűek) maguktól összeillenek egymással és a gépekkel. Kábelek (fekete-sárgák) ugyanígy.

- A **hűtőcsőnek** össze kell kötnie a reaktort **mindkét hajtóműcsatlakozóval** (a hátsó fal két fúvókája) és a **hűtőtartállyal**.
- A **tápkábelnek** a reaktortól el kell érnie a **hídig** (a mennyezeten fut végig, a válaszfalakon át).
- Csövet és kábelt ki lehet bontani és újra lerakni (hajón kívül is, bárhol). Ha megszakad a vezeték, a hajó nem indul, és az ellenőrzőlista megmondja, mi hiányzik.
- Recept: 3 fémhulladék → 6 cső; 3 mentett vezeték → 6 kábel.

**Az ellenőrzőlista** ezeket is nézi: üzemanyag, hűtőfolyadék, légszűrő, ép csővezeték és kábel.

---

### Nehézség és legénység

A nehézséget az operátor állítja: `/iss difficulty easy|normal|realistic` (paraméter nélkül kiírja a jelenlegit).

| Szint | Mit jelent |
|---|---|
| **Könnyű** | a kapcsolók maguktól bekapcsolnak, a robotpilóta magától kitér, kevesebb incidens, a készletek kétszer annyi ideig tartanak |
| **Normál** | az alap |
| **Realisztikus** | több incidens, egyszerre több, sűrűbb meteorraj, nagyobb találati sebzés; a robotpilóta csak a konzolról kapcsolható |

**A legénység mérete is számít** (akik a hajóban vannak):

- **Egyedül** a hajó többet intéz magától: ha nincs pilóta, a robotpilóta kitér (realisztikus szinten nem), és egyszerre legfeljebb 2 incidens lehet.
- **Többen** több minden romlik el, és egyszerre is: minden új ember +35% incidensesélyt hoz, és eggyel több párhuzamos hibát (legfeljebb 4). Érdemes felosztani a munkát: pilóta, gépész, javító.

---

## 9. Rejtett hibák, diagnosztika, tesztrepülés

**Rejtett hibák:**

- Egy kopott (70% alatti) alrendszer minden leszállásnál **rejtett hibát** kaphat.
- Ez sehol sem látszik, de növeli a **felszállási kockázatot**.
- Ha a felszállás sikertelen, robbanás van az indítóhelyen (blokkot nem tör, de élőlényeket sebez). A hajó a helyén marad, és súlyosan sérül.

**Diagnosztikai konzol** (jobb klikk, a hajóban):

- Átvizsgálja a hajót. Egy rejtett hibát 50% + a navigáció állapotának fele eséllyel talál meg.
- Kiírja az ismert hibákat, és megbecsüli a kockázatot, de csak abból, amit megtalált.
- Percenként egyszer használható.

**Tesztrepülés:**

- **Guggolva kattints kétszer a diagnosztikai konzolra 5 másodpercen belül.**
- A hajó felszáll, és ugyanott leszáll (kb. 30 másodperc).
- Minden rejtett hiba előjön incidensként, így otthon, biztonságban javíthatod őket.
- A tesztrepülés felszállási kockázata feleakkora, és a kopás is fele.

**Jó gyakorlat egy nagy út előtt:** diagnosztika → javítás → tesztrepülés → javítás → indulás.

---

## 10. Navigáció és utazás

Kattints jobb gombbal a **navigációs konzolra** (a hídon). Megnyílik a **csillagtérkép**:

- **felül:** a Naprendszer sávja (bal oldalt a Nap);
- **lista:** minden célpont az állapotával és az utazási idővel a hajód hajtóművével;
- **alul:** a kiválasztott célpont részletei (indítási ablak, időtartam);
- **IRÁNY BEÁLLÍTÁSA** gomb: csak akkor zöld, ha a hajó le van szállva és indítható.

### Indulás: az ellenőrzőlista

1. **Irány:** a navigációs konzolon kattints a célra, majd az **IRÁNY BEÁLLÍTÁSA** gombra (billentyűzettel: fel/le nyíl, Enter). Ha a hajó nem indulhat (sérült, már úton van stb.), piros szöveg írja ki, miért.
2. **Kapcsolók:** a pilótaülés bal oldalán álló **kapcsolótáblán** kapcsold be mind a négyet. Mindegyik oda kattintva vált, ahol a kapcsoló van, balról jobbra: fő áramellátás, üzemanyag-szivattyúk, avionika, életfenntartás. Zöld = be, piros = ki.
3. **Pilóta:** ülj be a **pilótaülésbe** (a középső ülés a navigációs konzol előtt).
4. **Tolóerő:** a jobb oldali **tolóerőkart** kattintásonként egy fokkal told előre. Teljes tolóerőnél indul a visszaszámlálás; ha valami hiányzik, a kar visszaugrik, és a chat felsorolja, mi van még hátra.

Leszállás után a kapcsolók kikapcsolnak, a kar visszaáll: minden útnak a lista az eleje.

Vészmegoldás parancsként, a hajóból: `/iss nav moon` (célok: `earth`, `earth_orbit`, `moon`) azonnal indít, a lista nélkül. A térkép jobb alsó sarkában a mod verziója látszik (pl. `v1.0.0+build.70`), így látod, melyik build van fent.

**Mi történik utána:**

| Fázis | Mennyi ideig | Mit látsz |
|---|---|---|
| Visszaszámlálás | 10 mp | sípolás, az utolsó 3 mp-ben a kabin rázkódik |
| Felszállás és repülés | a cél szerint | hajtóműzaj, a talaj elmarad, csillagok, a cél közeledik |
| Leszállás | 5 mp | rázkódás, feljön a talaj |
| Leszállt | – | üzenet a célról; a hajótest ott áll, ahol landoltál |

Repülés közben **nem lehet kiszállni**. Közben dolgozhatsz a hajóban: javíthatsz, pakolhatsz, figyelheted az ablakot.

**Utazási idők** az alap (1-es) hajtóművel, a Földről:

| Cél | Idő | Megjegyzés |
|---|---|---|
| Föld körüli pálya (ISS) | kb. 0:30 | dokkolás az ISS-hez |
| Hold | kb. 8–9 perc | leszállás a Nyugalom tengerén |
| Többi bolygó | órák, napok | **még zárva**, ezek a világok később jönnek |

Az idő a **játékidővel** telik: ha a szerver megáll, az út is. Az indítási ablakon kívül az út legfeljebb 50%-kal hosszabb, és a konzol mutatja, mikor lesz a következő jó ablak.

**Utazási események** (két percnél hosszabb utaknál, percenként esély):

| Esemény | Mi történik | Mit tehetsz |
|---|---|---|
| **Meteorraj** | 30 mp-ig sziklák zúdulnak a hajó felé; minden találat -5% burkolat, -1% navigáció | **kormányozz a pilótaülésből**: W fel, S le, A balra, D jobbra. A sziklákat látod az ablakon és a jobb felső **radaron** (piros: ütközőpályán). Pilóta nélkül a hajó sodródik; a navigációs konzolon a **robotpilóta** bekapcsolható (üzemanyagba kerül, és nem tér ki mindenből) |
| **Napkitörés** | sérül az elektronika és az életfenntartás | – |
| **Rendszerhiba** | incidens a legrosszabb alrendszeren | javítsd meg |
| **Sodródó roncs** | zsákmány érkezik a zsilipen át | szedd fel |
| **Furcsa jelek** | töredékek arról, mi történt a többi expedícióval | – |

---

## 11. Űrruha és oxigén

**Vákuum** van a pályán és a Holdon. Itt nincs vízalatti fulladás és nincsenek buborékok, helyette:

- **Hipoxia:** teljes ruhában, de üres tartállyal kb. 15 másodpercig bírod. A kép széle elsötétül és a szívveréssel együtt lüktet, zihálsz, lelassulsz, végül sebződsz („kifogyott az oxigénből”).
- **Dekompresszió:** ha hiányzik egy ruhadarab (pl. a sisak), pár másodperc alatt elfogy a levegőd. A kép bederesedik és villódzik, cseng a füled, és gyorsan sebződsz.
- Az **űrruha (mellrész) az oxigéntartály**: vákuumban másodpercenként egy pontot fogy, teli állapotban kb. 10 percig bírja. **A hajóban újratöltődik**, ha az életfenntartás legalább 20%-on van.
- **Sisak-kijelző:** sisakban a bal oldali ív az oxigén, a jobb oldali a ruha tömítése és nyomása. Lent figyelmeztetés jelenik meg (SZIVÁRGÁS, KEVÉS O2, HIPOXIA).
- **Sérülő ruha:** egy erősebb ütés (3+ sebzés) 30% eséllyel kilyukasztja a ruhát. Ilyenkor sziszeg, és négyszer olyan gyorsan fogy az oxigén. **Tömítőhabbal** (jobb klikk a kezedben) befoltozod.
- A teljes ruha a Földön **a sav és a sugárzás ellen is véd**.
- **Sisakban nem lehet enni és inni.** Előbb vedd le (a hajóban vagy ahol van levegő).
- **Hangok:** a ruhában hallod a saját légzésedet; ha 20% alá fogy az oxigén, a ruha sípolva riaszt.

---

## 12. Föld körüli pálya és az ISS

Válaszd a navigációs konzolon a **Föld körüli pálya (ISS)** célt. A hajó felmegy pályára, és dokkol a régi **Nemzetközi Űrállomáshoz**. A hajóajtó a dokkolóporton lesz; kilépve az állomáson vagy.

- **Súlytalanság:** pályán nincs gravitáció és esési sebzés. A hajóban a stabilizátor ad mesterséges gravitációt; ha 20% alá esik, a hajóban is csökken.
  - **Kapaszkodás:** ha egy blokk karnyújtásnyira van, a mozgásgombokkal húzod magad (előre a nézés irányába, ugrás fel, lopakodás le); ha elengeded, megállsz.
  - **Sodródás:** ha minden messze van, semmi nem lassít: amerre ellökted magad, arra mész tovább. A sisak kiírja: **SODRÓDSZ – NINCS KÖTÉL**.
  - **Biztosítókötél** (recept: vas + gumi): pályán egy blokkra használva rácsatolsz. 16 m kötél, minden nálad lévő **kötéltekercs** +16 m (legfeljebb 3, azaz 64 m). A kötél megállít és visszahúz; sárga vonal látszik. Lopakodás + használat: lecsatolás. Ha a rögzítési pontot kibontják, a kötél elszakad.
  - **Manőverező egység (MMU)** (recept: alumínium, áramkör, titánlemez, akkumulátor, két nitrogéntartály): ha nálad van, kapaszkodó nélkül a mozgásgombok a fúvókákat működtetik. Hajtógázt fogyaszt (a sisak mutatja), két **nitrogéntartállyal** utántölthető.
  - **Törmelékáram:** néhány percenként a pálya egy szétesett műholdak törmelékfelhőjét keresztezi. Előtte figyelmeztetés jön (sisak + chat), utána 20 másodpercig aki kint van, és nincs semmi takarásban a törmelék irányából, eltalálható: sebzés, és gyakran **kilyukad a ruha** (tömítőhab!). Bújj be az állomásba vagy egy roncs mögé.
- **Roncsmező az ISS körül** (külön repülés nélkül, kötéllel és MMU-val érhető el): öt **törmelékfelhő** lépcsőként az állomás körül (mindegyikre rá lehet csatolni), mögöttük:
  - a **HALCYON** régi orbitális labor (lakómodul, labormodul, letört napelemszárny; benne a parancsnok naplója és ellátmány),
  - egy **halott közvetítőműhold**, egy **kiégett felsőfokozat**, egy **nagy űrtávcső** (kinyitott fedéllel, műszerekkel), egy **sodródó személyszállító kapszula**.
- **Az ISS valódi méretben** (1 blokk = 1 méter, kb. 120 × 75 méter):
  - elöl a dokkolóadapter, ahová a hajód kapcsolódik, utána Harmony, Destiny, Unity, majd az aranyfóliás orosz szegmens (Zarja, Zvezda);
  - oldalt Columbus, Kibo a raktármodullal és a nyitott kísérleti platformmal, Tranquility az alatta lévő **Cupolával** (hét ablakos kilátókupola, lefelé a Földre), és a Quest zsilip;
  - fölül a Poisk, lent a Nauka és a Rasszvet;
  - fölötte a 109 méteres rácsos főtartó a forgócsuklókkal, a fehér hűtőpanelekkel és **nyolc darab 35 méteres napelemszárnnyal**.
- A modulok belül bejárhatók (3 × 3-as folyosó). **Tíz ellátmányhordó** van bennük: zsákmány, élelem, űrruhadarabok, multiszerszámok.
- Régi világban a kis állomást a következő indításkor lecseréli a valódi méretű; ha a hajód épp ott dokkolt, átkerül az új dokkolóporthoz.
- **Az állomás minden blokkja kibányászható** kimentett anyagnak.
- Pályáról a **Föld** cél visszavisz az utolsó földi leszállóhelyedre, a **Hold** cél pedig a Holdra.

---

**Az űr látványa:** pályán, a Holdon, az anyahajón és a hajó ablakain át a Tejút sávja, színes ködök és sűrű csillagmezők látszanak; utazás közben por és jégszemcsék suhannak el a hajó orra előtt.

---

## 12b. Lakómodulok és áramhálózat

Ahol nincs levegő (pálya, Hold, Mars, a legtöbb távoli világ), ott **nyomás alatti lakótérben** lehet sisak nélkül élni.

**Készletek** (sík, szilárd talajon jobb klikk; előtted, tőled elfelé nyílnak ki):

| Készlet | Mi lesz belőle |
|---|---|
| **Lakómodul-készlet** | 7×5×7-es modul (belül 5×3×5) egyszemélyes zsilippel, oxigéngenerátorral, két fénypanellel, ablakokkal, és a generátor melletti falban áramátvezetővel |
| **Üvegházmodul-készlet** | üvegmodul 8 hidropónikus tálcával, bekábelezve az áramátvezetőig, elöl egy ajtóval. Tedd a lakómodul mellé, és nyiss átjárót a kettő közé (bontsd ki a falat, tegyél zsilipajtót), vagy adj neki saját generátort |
| **Zsilipkészlet** | különálló zsilip két ajtóval, saját falakhoz |

Minden része külön is gyártható: lakómodul-panel, -ablak, -fénypanel, áramátvezető, zsilipajtó, oxigéngenerátor, hidropónikus tálca.

**Mi zár, mi nem.**
- Minden **teljes blokk** bent tartja a levegőt (kő, panel, üveg).
- Ajtó, csapóajtó, lap, lépcső, üvegtábla, kábel és nyitott zsilipajtó nem zár.
- Az áramot **áramátvezetőn** át vezesd be a falon.
- A **zsilipajtó** jobb klikkre nyílik, és 3 másodperc múlva magától csukódik. Két egymásra rakott ajtó együtt nyílik. Két ajtó, köztük egy kamra: így ki-be járhatsz anélkül, hogy a levegő kiszökne.

**Az oxigéngenerátor** (jobb klikk: panel; jéggel vagy vizeskannával a kezedben: tankolás).
- Másodpercenként felméri a helyiséget. Ha 1500 blokkon belül bezárul, a helyiség **zárt**.
- Vízből bont oxigént: 1 egység víz = 1 m³. A tartály 4000 egységes.

  | Vízforrás | Egység |
  |---|---|
  | tiszta vizeskanna | 250 |
  | szennyezett vizeskanna | 200 |
  | jég | 100 |
  | tömör jég | 300 |
  | kék jég | 900 |
  | hótömb | 40 |
  | a világok vízjegei (holdjég, marsjég, európai jég stb.) | 100 |

- Működés közben 3 kW-ot kér, készenlétben 0,4-et.
- A levegő **fogy**:
  - 0,08 m³/s szivárgás;
  - 0,03 m³/s fejenként;
  - minden növekvő növény a hidropónikus tálcán **visszaad** 0,03-at.
- Egy 75 m³-es modul nagyjából egy perc alatt telik meg, egy kanna víz egy embernek kb. fél óráig elég.
- **50% nyomás felett:**
  - sisak és szkafander nélkül is lélegzel;
  - a szkafander tartálya töltődik;
  - a tér fűtött (20 °C);
  - a burkolat a sugárzás 60%-át elnyeli.
- **Ha kitörik egy falblokk:** a levegő pár másodperc alatt kiszökik, és ami nincs rögzítve, a lyuk felé sodródik. Riasztás szól, a panel mutatja a szivárgás helyét. Foltozd be, és a generátor újra feltölti.

**Hidropónikus tálca.**
- Ültess bele magot, és kell fölé fény.
- Árammal (1 kW) és nyomás alatt gyorsan nő a növény.
- Ha a tálca vákuumba kerül, a növény elpusztul.

**Áramhálózat.** A gépek közvetlenül egymás mellett vagy kábellel kapcsolódnak.

| Elem | Mit tud |
|---|---|
| Napelem | 2 kW nappal, nyílt ég alatt (a Marson porviharban kevesebb) |
| **RTG** | 1,5 kW éjjel-nappal, bárhol. **Sugároz:** egy blokkról 0,4 mSv/s, a távolság négyzetével csökken. Tedd kívülre |
| Akkubank | 4000 egységet tárol, a többletből töltődik |
| Dízelgenerátor | 8 kW, de **égéshez levegő kell**: légüres világon csak nyomás alatti térben megy |
| Fogyasztók | újrahasznosító, oxigéngenerátor, hidropónikus tálca, **rover-töltőállomás** (3 kW, amíg rover töltődik; áram nélkül nem tölt) |

---

## 13. A Hold

Válaszd a **Hold** célt a Földről vagy pályáról. A hajó a **Nyugalom tengerén** száll le, az Apollo–11 és a Tranquility bázis romjai között.

- **A világ:** 5500 blokk széles. Szürke regolitfelföldek, sötét tengerek (mare), kráterek kiemelkedő peremmel (a fiatalok fényes kidobott anyaggal).
- **Nyersanyag:**
  - **hélium-3 tartalmú regolit** a felszín közelében: ez kell a fúziós hajtóműhöz;
  - **ilmenit** a mare bazaltban.
- **Ég:** fekete, mindig csillagos, és a Föld egy helyben áll rajta, fázisokkal. Egy holdi nap 2,95 Minecraft-nap, hosszú, sötét éjszakákkal.
- **Hatod gravitáció és vákuum:** kell az űrruha, és nagyokat lehet ugrani.
- **Relikviák:**
  - az Apollo–11, 12, 14, 15, 16 és 17 valódi leszállóhelyén leszállóegységek, kifakult zászlók, műszercsomagok, a 15–17-nél holdjárók;
  - a **Tranquility bázis** romjai ellátmánnyal, napelemmezővel és adatterminálokkal, amelyek a bázis utolsó napjait mesélik.
  - **további történelmi missziók** a valódi helyükön, táblával: Luna–9 (az első lágy leszállás), Surveyor–3 (az Apollo–12 mellett), Luna–17 a **Lunohod–1** holdjáróval és Luna–21 a **Lunohod–2**-vel (keréknyomokkal), Csang'o–3 a Jütu holdjáróval, Csang'o–4 a túlsó oldalon, Csandrajána–3 (Vikram és Pragján) a déli pólus közelében, SLIM (orral lefelé), Luna–24;
  - a **Bárka–1 kolónia** a déli póluson, a Shackleton-kráter peremén: a leszállólábain álló Bárka (bejárható híd és raktér), regolittal fedett lakókupolák alagutakkal (hálóterem, **hibernációs csarnok 380 alvó telepessel**, üvegház, műhely), jégbánya fúrótoronnyal, poláris naptornyok, leszállópályák, tömegkatapult-sín és a Föld felé forduló antennaárboc. A hibernációs csarnok **ébresztőkonzolja** elfogadja a kódokat, és elindítja az ébresztést. *Hogy mi lesz belőle, azt nézd meg magad.*

A Holdról a **Föld körüli pálya** vagy egyenesen a **Föld** felé indulhatsz vissza.

---

## 13b. A Mars

A Marsra az **anyahajóval** jutsz el: a kormányállásnál válaszd a Mars körüli pályát, utána a kishajóval kikötsz az anyahajón, és onnan választod a **Mars** célt. A kishajó a **Jezero-kráterben** száll le, a Bárka–2 kolóniától délre. A hangárlift is levisz a felszínre.

- **A világ:** 10 600 blokk körbe. Rozsdás regolitsíkságok sötét bazaltfoltokkal, narancssárga **dűnetengerek**, kráteres **felföldek** kanyonokkal, a sarkokon (kb. ±4250-től) réteges **sarki jégsapkák**.
- **Levegő és gravitáció:** a légkör a földinek századrésze, szén-dioxid: **űrruha kell**. A gravitáció 38%.
- **Porviharok:** két-négy naponta porvihar kel fel néhány percre (előtte figyelmeztetés): a szabad ég alatt lassabban haladsz, a por sodródik, és a **napelemek csak negyed teljesítményt** adnak.
- **Ég:** nappal vajkaramell színű, éjjel csillagos; a **Phobos** naponta háromszor átrohan az égen, a **Deimos** kis pont, a **Föld** kék esthajnalcsillag a nap közelében.
- **Nyersanyag:** marsi bazalt, regolit, por, **rétegzett homokkő**, **hematitgömböcskék** (kiolvasztva vas), **perklorátkéreg**, **sarki jég**.
- **Oxigén más világokon:** az **oxigénpalack** (perklorátból, holdi ilmenitből vagy sarki jégből + akkumulátor) felvett űrruhában használva a tartály harmadát tölti fel – így a hajótól távol is kitart a ruha.
- **Relikviák** a valódi helyükön, táblával: Viking–1 és –2, Pathfinder a Sojournerrel, a homokba ragadt **Spirit**, a porvihar elnémította **Opportunity**, a **Curiosity** a Sharp-hegy rétegein, a **Perseverance** mintacsövekkel és az **Ingenuity** helikopterrel, a Zhurong, az InSight.
- **A Bárka–2 kolónia:** a deltára leszállt, megdőlt Bárka (bejárható híd a hajónaplóval), lakómodulok, labor (a geológus naplója), halott üvegház, napelemek, antenna, leszállópálya – és északon a **feltárás**: lépcsőzetes gödör állvánnyal és daruval, az alján valami, amit nem ember épített. A szélén az oldalára borult kolóniarover, benne a **rover memóriamagja**. *A szalagok és a terminálok elmondják a többit.*
- **A fal:** ha közel mész, lüktetni kezd (minél közelebb vagy, annál sűrűbben), a réséből szürke por száll, és a talaj körülötte lassan elszürkül és elhal – egyre nagyobb körben. Éjjel valami kopog a túloldalon. Közvetlenül mellette a sisak rádiója töredékeket fog. A gödör alján Dr. Ferreira terepi terminálja áll. Ha a rover memóriamagja a kezedben van, a rés válaszol.

---

## 13c. A Vénusz

A Vénusz körüli pályáról a kishajó az **Aphrodite felhővárosnál** köt ki, 55 km-rel a felszín fölött.

- **A felhőváros:** acéllemez korong öt emelőballon alatt (az egyik kiszakadt és lóg), a közepén leszállópálya, a peremen üvegkupolás lakóházak, labor, savüzem, a felhőkbe lógó mintavevő kötelek. A terminál elmondja a város történetét.
- **Kénsavfelhők:** a felhőrétegben (150-es magasság fölött) a szabad ég alatt a sav **koptatja a ruhát** (gyorsabban fogy az oxigén). Ruha nélkül éget.
- **A felszín:** a felhőváros **liftje** leviszi a felszínre, a lift alsó végének óvóhelyére. Lent **460 °C és 92 bar** van: **hőpajzs- és nyomásálló modul nélkül** pár másodperc alatt meghalsz. Mindkét modullal is fogy a hűtés: **időkorlátos merülés**.
- **A felszínen:** bazalt, vénuszi regolit, **kénkéreg**, lávató; a **Venyera–13** és a **Venyera–9** szovjet leszállóegység a helyén, és Dr. Kowalczyk lezuhant mentőkapszulája a halott relé mellett.
- **Gravitáció:** a földi 90%-a. A világ 19 200 blokk széles.

## 13d. A Merkúr

A kishajó a **Sunshade bázisnál** száll le, egy kráterfal árnyékában.

- **Nappal 430 °C, éjjel −180 °C:** a szabad ég alatt **hőpajzs** nélkül éget, illetve fagyaszt. A hőpajzs nappal fogyasztja a ruhát.
- **Napkitörések:** menetrend szerint jönnek, előtte **figyelmeztetés** (a visor kiírja). Kitörés alatt a szabad ég alatt **sugárvédelem** kell, vagy menj fedél alá – a bázisnak saját **óvóhelye** van a csarnokok alatt, létrán.
- **A bázis:** regolittöltés alatti csarnokok (reaktor, szerverek, a bázis számítógépének naplója), hatalmas napellenző panelmezőn, radiátorbordák, jégtartályok; arrébb a **MESSENGER** szonda becsapódási krátere.
- **Ég:** fekete, csillagos; a Nap két és félszer akkora, koronával. A gravitáció 38%. A világ 7720 blokk széles; a sarkoknál jég van.

## 13e. A kisbolygóöv és a Ceres

**A kisbolygóöv** súlytalan űr-dimenzió, tele sodródó sziklákkal (kő-, széntartalmú és fémes kisbolygók; a fémesek magjában **irídium**).

- **Súlytalanság**, mint a Föld körüli pályán: kapaszkodás, **biztosítókötél**, **MMU**. Itt kint az elengedés örök zuhanás.
- **A Vesta bányászállomás:** egy lebegő sziklába ásva; leszállópálya, ércmalom, **kőfejtő**, ahol látszik az irídiummag, kötélpályák két kisebb sziklához, dokkolókar, legénységi modul a művezető naplójával. Arrébb a kettétört **Ingrid Bjørnstad** ércszállító és kiszóródott rakománya.
- **Nyersanyag:** kondrit, széntartalmú kőzet, **nikkel-vas érc** (vas), **irídiumérc** (irídiumrúd) – ebből készül a **plazmahajtómű** és a **sugárvédő modul**.

**A Ceres** (ugyanarról a pályáról): kicsi, de érdemes – 1490 blokk széles, alacsony gravitáció (3%).

- **Az Occator állomás** a fényes sólerakódások mellett: sólé-fúrótorony, **hideg archívum** mintatartályokkal, labor. A terminál elárul valamit, ami a Földnek még fontos lehet.
- Agyag, **ceresi jég** (oxigén), fényes **karbonátsó**; egy kis jégvulkán (Ahuna).

## 13f. A Jupiter

A Jupiterhez **4-es szintű anyahajó-hajtómű** kell. A kishajó a **Zephyr aeroszátnál** köt ki, az ammóniafelhők fölött. **Nincs talaj.**

- **Felhőrétegek** (rajtuk járni és bányászni lehet): fent a fehér **ammóniafelhők** (230 körül az aerosztát, 210-en a réteg), lejjebb a barna **ammónium-hidroszulfid** réteg (140), legalul a kék **vízfelhők** (70), amelyek alján ritka **fémes hidrogén** kristályok vannak.
- **Minél mélyebbre, annál értékesebb és veszélyesebb:** 120 alatt **zúzó nyomás** (nyomásálló modul kell), 60 alatt **nyomás és hőség** (hőpajzs is), 20 alatt nincs visszaút.
- **A Nagy Vörös Folt:** egy ovális vihar, ahol a középső réteg vörösre vált és toronnyá magasodik.
- **Szelek:** a világos sávokban kelet, a sötétekben nyugat felé sodornak (guggolva a talajon megállsz).
- **Gravitáció:** két és félszeres (a zuhanás nem sebez, de a mélység igen).
- **Mit adnak a felhők:** ammónia → **csontliszt** (trágya), vízfelhő → **vízpalack**, fémes hidrogén → **fűtőelem**.
- Arrébb a **Galileo szonda** hővédő pajzsa és ejtőernyője fekszik a barna felhőkön.

## 13g. Az Io és az Európa

A Jupiter körüli pályáról mindkét holdra le lehet szállni (és át is lehet repülni egyikről a másikra). Az égen ott áll a hatalmas Jupiter.

**Az Io** (5770 blokk): kénsíkságok, SO₂-dér, lávatavak.
- **Sugárzás:** a szabad ég alatt **sugárvédő modul** nélkül kevesebb mint egy perc alatt halálos. Fedél alatt biztonságban vagy.
- **A Loki obszervatórium:** vastag falú bunker a lávató mellett, periszkópkupolával; a bejárat melletti polcon sugárvédő modul.

**Az Európa** (4940 blokk): sima jégkéreg vörösesbarna sávokkal (lineae), sóval.
- **Sugárzás** a jégen (gyengébb, mint az Ión); a jég alatt menedék.
- **A jég alatt óceán**: kb. 24 blokk jég alatt víz, a fenekén só, meleg kürtők, és **világító mikrobatelepek**.
- **A Thera fúróállomás:** fúrótorony, akna létrával le egészen az óceánig, kupola mintatartályokkal. *Nézd meg.*

## 13i. A Ganümédész és a Kallisztó

Mindkettő a Jupiter körüli pályáról érhető el (4-es szintű anyahajó), egyikről a másikra át is lehet repülni.

**A Ganümédész** (8340 blokk): sötét, régi jég és világos, **barázdás jégmezők** (párhuzamos gerincek, foltonként más irányban); a sarkokon dér.
- **Saját mágneses tér:** az egyenlítőtől (z = 0) **1000 blokkon belül** véd a Jupiter sugárzásától. Ennél északabbra vagy délebbre sugárvédő modul kell. Az égen sarki fény jelzi, merre vékony a pajzs.
- **Uruk Sulcus tábor:** magnetométer-vonal, rádió, rovergarázs. Kicsit odébb a lezuhant **JUICE** szonda (ESA, 2035).

**A Kallisztó** (7630 blokk): a Naprendszer legkráteresebb teste, sötét regolit, **szublimációs jégtüskék**, nyugatra a **Valhalla** medence koncentrikus gyűrűi.
- **Nincs sugárzás** (a Jupiter sugárövein kívül van): a külső Naprendszer biztonságos pihenője.
- **HOPE bázis:** három kupola (szállás, üvegház, irányítás), reaktor. Nyugatra az **üzemanyagtelep**: oxigén, fűtőelemek, akkumulátorok, javítókészlet.

## 13j. A Szaturnusz, a gyűrűk, a Titán és az Enceladus

Ehhez **5-ös szintű anyahajó-hajtómű** kell (lásd a 14. fejezetet).

**A Szaturnusz:** halvány aranyszínű felhőrétegek, mint a Jupiteren (minél mélyebbre, annál értékesebb és halálosabb), erős szelek. A kishajó a **Kronos aerosztátnál** köt ki. 2,5 km-re északra a **sarki hatszög**: hatoldalú viharfal, a közepén a felhőkön átlátó örvény. A falon egy halott **viharbója** ül.

**A gyűrűk** (6000 blokk, súlytalan): vékony, sűrű jégmező. Kapaszkodás, kötél, MMU, mint a kisbolygóövben.
- **Gyűrűjég, poros jég és nehézvíz-jég** (kéken világít, a nagy rögök magjában): a 6-os hajtóműhöz kell.
- **Gyűrűviharok** menetrend szerint, előtte figyelmeztetés: menj fedél alá, vagy legyen **nyomásálló héjad**.
- **Daphnis raktár:** egy jégholdacskába vájt galéria, fabrikátorral és nehézvízzel.

**A Titán** (8150 blokk): narancssárga köd, metáneső, **folyékony metántengerek** (csónakkal járhatók), tolinhomok-dűnék.
- **Sűrű levegő és kis gravitáció:** ha leugrasz valahonnan, lassan lebegsz le.
- **Mélyhideg:** a szabad ég alatt hőpajzs kell.
- **Selk lakóállomás**, a **Huygens** leszállóegység (2005), a **Kraken-kikötő** (a csónakházban egy csónak), a **Sotra kriovulkán**.
- A **Dragonfly**: a fedélzeti számítógépét egy **javítókészlettel** megjavíthatod, utána minden használatkor átrepít a következő titáni helyszínre.
- A **tolinhomokot** kiégetve **tolingyanta** lesz: a 6-os hajtóműhöz kell.

**Az Enceladus** (2000 blokk): ragyogó gejzírhó, a **tigriscsíkok** mentén kék repedések, bennük **gejzírkürtők**. Ha egy kürtő fölött állsz, amikor kitör, magasra repít (a kis gravitáció miatt lassan érsz le).
- A jég alatt **tenger**, a fenekén **kürtőtelepek**: élet. Belőlük **biominta** lesz, amiből vízzel és földdel **élő talaj** készíthető.
- **Baghdad Sulcus labor** és a **2-es fúrólyuk**: harminc méter akna létrával le a tengerig.

## 13k. Az Uránusz, a Miranda és a Titánia

Ehhez **6-os szintű anyahajó-hajtómű** kell.

**Az Uránusz:** ciánkék felhők, és mivel a bolygó az oldalán fekszik, **a Nap nem mozdul az égen**. Mélyen lent **gyémántjégeső**: a felhők alján gyémántkristályok. A kishajó a **Meridian aerosztátnál** köt ki.

**A Miranda** (2000 blokk): különböző holdakból „összevarrt” foltos felszín, és a **Verona Rupes**, a Naprendszer legmagasabb szirtje. A leszállóhely a szirt tetején van, a pereme néhány tucat blokkra nyugatra. A szinte nulla gravitáció miatt **le lehet ugrani**: percekig zuhansz, és sértetlenül érsz földet. Lent egy lezuhant teherszállító.

**A Titánia** (2500 blokk): a **Messina-hasadékok**, hosszú, mély V alakú kanyonok, az aljukon dér. **Messina állomás** a perem mellett.

Mindhárom holdon **mélyhideg** van: hőpajzs kell.

## 13k2. Időjárás a gázóriásokon

A négy óriás felhőrétegei nem egyszínű lapok:
- A középső réteg **sávonként váltja a színét** (a Jupiteren krémszínű zónák, vörösesbarna és narancs övek, a Szaturnuszon arany és halvány sávok, az Uránuszon ciánkék és kékeszöld, a Neptunuszon kék és mélykék). A sávok szélei hullámosak, a felhőtetők hullámzanak.
- **Kisebb örvények:** fehér oválisok barna spirálkarral a Jupiteren, sötét foltok fehér pehelyfelhő-peremmel a Neptunuszon.
- **Zivatartornyok** nőnek fel a vízfelhőkből minden rétegen át, tetejükön lapos „üllővel”. A magjukban **villámfényű felhő** világít (Jupiter, ritkábban Szaturnusz, Neptunusz).
- Fent vékony **párafátylak** sodródnak.
- Az aerosztát körül kb. 300 blokkon belül nyugodt az idő.

## 13l. A Neptunusz és a Triton

**A Neptunusz:** mélykék felhők, és a **Naprendszer legerősebb szelei**, időnként lökésekkel. A fedélzeten guggolva kapaszkodhatsz meg. Valahol a felhőkben ott a **Nagy Sötét Folt**. A kishajó a **Le Verrier aerosztátnál** köt ki.

**A Triton** (4290 blokk): „sárgadinnyehéj”-terep (gödröcskés cellák), nitrogénjég, a sarkokon nitrogénsapka, és **nitrogéngejzírek**, amelyek szélirányban sötét csíkot hagynak. **Szélsőséges hideg** (-235 °C): a hőpajzs nagyon keményen dolgozik.
- **Hili előőrs:** az utolsó állomás. Olvasd el a terminálját.

## 13m. A Neptunuszon túl: Plútó, Kharón, Kuiper-öv, Oort-felhő

A Plútó, a Kharón és a Kuiper-öv **6-os**, az Oort-felhő **7-es (turbó) anyahajó-hajtóművet** kér. A négy hely mind **szélsőséges hideg**, ezért a hőpajzs nagyon keményen dolgozik. A naplók (40–44.) a **Magvető** útját követik: az Aurora bárkája a Proxima Centauri b felé indult, és elhallgatott.

**A Plútó** (3760 blokk, gyenge gravitáció):
- A leszállóhely a **Sputnik Planitián** van, a „szív” nitrogénjég-gleccserén. A felszíne lassan forrongó cellákból áll, köztük árkokkal.
- **Tombaugh raktár:** négy üzemanyaggömb, lakómodul (40. napló), garázs lánctalpassal és hangárlifttel.
- Északnyugatra a **Tenzing Montes** jéghegyei emelkednek, a csúcsukon metándér.
- Messze délkeletre (kb. 900, -850) a **Tartarus Dorsa** metánjég-pengéi állnak, köztük a **Magvető 3-as felderítőjének roncsa** a fekete dobozzal (44. napló).
- A felszín tolinos regolit, a sarki sapka metándér.
- Az égen mozdulatlanul, hatalmasan lóg a **Kharón**.

**A Kharón** (2000 blokk): szürke vízjég, az északi sarkon a vörös **Mordor Macula**, a közepén a **Serenity Chasma** kanyonja.
- **Kharón átjátszó:** három tányér kifelé fordítva, és egy kunyhó (41. napló).
- Az égen a Plútó áll.

**A Kuiper-öv** (súlytalanság, mint az aszteroidaövben): vörös jégvilágok, némelyik két összetapadt gömb.
- **Arrokoth őrhely:** a hóember alakú Arrokoth nagyobbik lebenyén áll. A darun a **New Horizons** szonda lóg (42. napló).

**Az Oort-felhő** (súlytalanság): ritka üstökösmagok, amorf jég alatt ősi, halványan derengő jéggel.
- **Magvető jeladó:** óriási tányér a Proxima felé fordítva, RTG-oszlop, menedék (43. napló) és egy láda a Magvető készleteiből.

**Hasznos:** két tömb amorf, Kuiper-, Kharón- vagy plútói vízjég, egy üvegpalack és egy akkumulátorcella 2 oxigénpalackot ad (a gyűrűjéghez hasonlóan).

## 13n. Ruhamodulok a külső Naprendszerben

| Veszély | Hol | Modul |
|---|---|---|
| Sugárzás | a Ganümédész sarki vidékei (1000 blokkon túl) | sugárvédelem |
| Mélyhideg | Titán, Enceladus, Miranda, Titánia | hőpajzs |
| Szélsőséges hideg | Triton, Plútó, Kharón, Kuiper-öv, Oort-felhő, Proxima c | hőpajzs (gyorsabban fogy) |
| Sugárzás (csillagkitörések) | Proxima d | sugárvédelem |
| Gyűrűvihar | a Szaturnusz gyűrűi | nyomásálló héj |
| Mélység | Szaturnusz, Uránusz, Neptunusz (mint a Jupiteren) | hőpajzs és nyomásálló héj |

## 13o. A Proxima-rendszer: Proxima b, c, d

**Hogyan jutsz el oda:** olvasd el a **Magvető jeladó** terminálját az Oort-felhőben (43. napló). Ez felfedi a három bolygót a konzolon. Az anyahajónak **7-es (turbó) hajtómű** kell. Az út a Földről kb. másfél óra valós időben, az Oort-felhőből kb. 20 perc.

**Proxima b** (16 000 blokk, Föld-gravitáció, **belélegezhető levegő**, nem kell űrruha):
- Igazi Minecraft-világ: erdők, síkságok, tengerek, hegyek, barlangok, falvak, állatok, éjjel szörnyek. Ez a Magvető könyvtárából kikelt élet.
- Az ég ibolyás, a nap egy **parázsvörös törpecsillag**, háromszor akkora, mint a mi Napunk. Éjjel az **Alfa Centauri A és B** fényes kettőscsillagként látszik.
- A leszállóhelyet a játék a világ legközelebbi nagy síkságán keresi meg. Ott áll **Vöröskút**, a Magvető népének városa. Két évszázad alatt kőből és fából építették, mint egy hatalmas falut. Fallal körülvett kör, 256 blokk átmérőjű:
  - középen az **Égi kör**: kerek tér, amelyet az alapítók a kísérőhajóknak tartottak szabadon (ide száll le a hajód). Négy kút és padok állnak körülötte;
  - északra, a főutca végén a **templom**: főhajó oszlopsorokkal és padokkal, kereszthajó, félkör alakú szentély oltárral, színes üvegablakok, csillárok. A keleti kereszthajóban az alapítók kápolnája a Magvető ereklyéivel. A templom előtt áll a 44 blokk magas **harangtorony**: létrán fel lehet mászni, fent a harang és a kapitány naplója (47. napló);
  - keletre a **piac** a névadó **vörös kúttal**, színes ponyvás standokkal és fedett vásárcsarnokkal;
  - a **városháza** (harangtoronnyal), a **kovácsműhely**, a **Lámpás fogadó** (söntés, asztalok, szobák az emeleten), a **magtár** és a **szélmalom**, a **gyümölcsös** méhkaptárakkal, a **földek** madárijesztőkkel, az **istálló** és három **karám**;
  - körút és rácsos mellékutcák, kutak és lámpaoszlopok mentén **110 ház** öt stílusban. Vannak földszintes kunyhók és kétszintes, gerendavázas emeletű polgárházak. Mindegyikben ágy, munkaállomás, asztal székekkel, polc és cserepes virág van, sokuk mögött kert. Közel 120 falusi lakik itt. A szakmájukat a házak munkaállomásairól veszik, ezért lehet velük kereskedni.
- A városon kívül, nyugatra (kb. 360 blokkra) a réten fekszik maga a **Magvető**, a lezuhant bárka benőtt törzse. Belül polcok, magtrezorok és az alapítók archívuma (45. napló). Keletre az **első kapszula** áll virággyűrű közepén (46. napló).

**Proxima d** (4000 blokk, gyenge gravitáció, nincs levegő): közel kering a csillaghoz. Perzselt rozsdaregolit, vörös bazalt, hasadékok, vas-oxid dűnék, és **flerüveg**, ahol a csillagkitörések megolvasztották a talajt. Sugárzás: **sugárvédelem** kell.
- Szétszórva **flerkristály** nő a talajból: csákánnyal 2-4 **flerszilánkot** ad (selyemérintéssel maga a kristály jön).
- A leszállóhely mellett a **vael flerkollektor** áll: 40 blokk magas torony, a tetején a csillag felé nyitott üvegszirmokkal, kristálytárolók, és egy üvegpavilon a 48. naplóval meg egy ládával. Egy vael mester őrzi.

**Proxima c** (9000 blokk, **nehéz**, erős gravitáció): fagyott szuperföld egy alkonyi ég alatt. Rozsdás permafroszt, okkerdűnék, egy hosszú, magas peremlejtő, és gleccserhegyek szén-dioxid-dérrel. **Szélsőséges hideg**: hőpajzs kell.
- A jégben **kriogyöngy-jég** csillog: csákánnyal 1-2 **kriogyöngyöt** ad.
- A leszállóhelyen a **vael lehallgató antennasor**: három óriási tányér a rendszeren kívülre fordítva, és egy reléház (49. napló). **Ennek a naplónak az elolvasása felfedi az Umbrát a konzolon.**

## 13p. Mellékküldetés: Umbra, a fekete lyuk és a vaelek

A Proxima-rendszer szélén egy **fekete lyuk** kering, amit a Földről sosem láttak, mert nem ad fényt: az **Umbra**. Körülötte él a **vael** nép, egy a Magvetőnél jóval régebbi, fejlett civilizáció, amely a fekete lyuk forgásából nyeri az energiáját.

**Hogyan jutsz el oda:** a Proxima d flerkollektora (48. napló) a hideg világra küld; a Proxima c antennasorának terminálja (49. napló) felfedi az **Umbrát**. Az anyahajóval (7-es hajtómű) repülsz oda, a lift a **Halo-állomás** dokkjára visz le.

**A Halo-állomás** (150 blokk átmérőjű korong a semmi fölött, rendes gravitáció, **belélegezhető levegő**):
- középen a **dokk** a leszállópaddal és négy fényoszloppal, körülötte a **sétány** padokkal és fénypáfrányokkal;
- keletre a **piac**: tíz kioszk, mindegyikben egy vael kereskedő;
- északon és délen **16 lakosztály** (ágy, láda, hordó, munkapad, virágláda, fény, ablak a feketeségre);
- nyugaton az **üvegkupolás kert**: lumenföld, lumenmoha, fénypáfrány, tavacska, öntözött parcellák búzával, répával, krumplival;
- az északi peremen az **obszervatórium**, ahonnan az Umbra fénygyűrűjét látod (50. napló, egy távcső és egy láda).
- Ha leesel a peremről, az állomás **vonósugara** elkap, és visszatesz a dokkra.

**A vaelek** magas, vékony, palástos alakok világító jelekkel. Jobb klikkre a **vael panel** nyílik meg (köszönés, hírnév, csere, beszéd, ajándék, teendők, lásd [13q](#13q-a-vaelek-hírnév-és-nyelv)). Öt szerep van, a nevük felett látszik, és ezek az árak a Látogató szintre vonatkoznak:

| Szerep | Mit ad | Mit vesz |
|---|---|---|
| **Ellátó** | lumengyümölcs (6 éhség), fénypáfrány, lumenföld és -moha, lazac | kenyér, alma, méz, biominták (1 minta = 3 zseton) |
| **Mester** | vas, gyémánt, oxigénpatron; Vendégnek **szingularitáslencse** (16), **gravitációs talp** (24), **vael szövet** (18); Barátnak **gravitációs emelő** (32), **szingularitáscella** (40) | flerszilánk (4 = 1 zseton), kriogyöngy (2 = 1), deutériumjég, gyémántjég, irídium |
| **Archivárius** | 1 zseton = 4 smaragd, tapasztalat, névcédula, **vael szótár** (2); napi lecke | 6 smaragd = 1 zseton, könyvek; Vendégtől adatmag (4 zseton) |
| **Építő** | vael blokkok: hajótestburkolat, panel, fényvarrat, fénylap, hatszögpadló, színezett üveg, oszlop | |
| **Portás** | **lakosztálykulcs** (20 zseton, Látogatótól), világoskék ágy, láda, lakosztálykonzol | |

A pénz a **gravitonzseton**. Smaragdból az archiváriusnál, vagy flerszilánkból és kriogyöngyből a mesternél lesz.

**Ott élni:** vegyél egy **lakosztálykulcsot** a portástól, és jobb klikkelj vele egy szabad lakosztály ajtaja melletti **lakosztálykonzolra**. A lakosztály a tiéd lesz, és **ott fogsz újraéledni**. Üres kézzel a konzol kinyitja és bezárja az ajtót (csak a tulajdonosnak). Belülről az ajtó melletti gombbal mész ki. Más konzolja megmutatja, kié a szoba. Ágyban aludni is lehet az Umbrán. Így választhatod a **„földi” életet** Vöröskútban, vagy a **vael életet** a Halón, és ingázhatsz is a kettő között.

**Szingularitáslencse:** jobb klikkre 10 blokkot ugrasz a nézésed irányába (2 mp töltés, 96 használat).

## 13q. A vaelek: hírnév és nyelv

A vaelek nem bíznak meg egy idegenben. Amit adnak, amit mondanak, és amit egyáltalán érthetsz belőle, az mind attól függ, mennyire ismernek. **A hírnév játékosonként** jár.

**Szintek**

| Szint | Hírnév | Mit hoz |
|---|---|---|
| **Kitaszított** | −30 alatt | nincs csere, őrök jönnek érted; csak a vezeklés segít |
| **Idegen** | 0 | +25% ár (negatív hírnévnél +50%), csak glifákat látsz |
| **Látogató** | 20 | a legegyszerűbb szavak, lakosztálykulcs, lecke, az első nagy feladat |
| **Vendég** | 60 | a szavak nagy része, −10% ár, gravitációs talp, vael szövet, szingularitáslencse, a kollektor feladata |
| **Barát** | 140 | szinte minden szó, −20% ár, gravitációs emelő, szingularitáscella, a Tessaral feladata |
| **Rokon (Vael'shi)** | 260 + a három feladat + a Tanács esküje | minden szó, −30% ár, penthouse |

**A vael panel** (jobb klikk egy vaelen):
- a köszönés úgy, ahogy érted;
- a hírneved csíkja a következő szintig, a napi plafonok (csere 6, ajándék 8), az áraid és hogy mit hoz a következő szint;
- **Csere**: a vanília kereskedőfelület, a szintednek megfelelő kínálattal és árakkal;
- **Beszéd**: amit a vael mond, plusz egy pletyka a nagy feladatokról. Ha már tudod a „sha” és a „ves” szót, **köszönhetsz a nyelvükön** (+2 hírnév naponta). Az archivistánál itt kérhetsz **leckét**;
- **Ajándék**: a kezedben lévő tárgyból egyet ad oda;
- **Teendők**: a napi kérések és a nagy feladatok.

**Hogyan nő a hírnév**
- **Csere**: +1 cserénként, naponta legfeljebb 6.
- **Ajándék**: tárgyanként 1–5, a kedvencekért dupla, naponta legfeljebb 8.
  - Ellátó: földi étel, biominta, virág.
  - Mester: lángszilánk, krioperla, irídium, gyémánt.
  - Archivista: könyv, adatszalag, jegyzet, térkép.
  - Építő: titánlemez, mágnes, réz.
  - Portás: földi zenelemez (mindenki szereti, ő duplán).
  - Amit ők maguk készítenek (zseton, lumengyümölcs, vael blokk), az nem ajándék.
- **Napi kérések**: minden nap 3 kérés (lángszilánk, krioperla, deutériumjég, irídium, adatszalag, titánlemez, kenyér, könyv…), egyenként +4–6 hírnév és 3–4 zseton. A *Teendők* gombnál egyszerre adod le, amire megvan az anyag.
- **Nagy feladatok**: +30, +40 és +60.

**Hogyan fogy**
- Egy ütés −15, egy vael megölése −60.
- **Lopás:** ha a Halón vagy a városban (a peremen belül) egy vael látja, hogy tárolót (−8) vagy vael építményt (−3) törsz fel. Az első alkalommal naponta csak figyelmeztetnek. A saját lakosztályodban és penthouse-odban nyugodtan bonthatsz.
- **Kitaszítva** egy vael sem kereskedik veled, a panelen csak a **vezeklés** marad (16 gravitonzseton, vagy 8 lángszilánk és 4 krioperla). Amíg a Halón vagy, percenként két **vael őr** lép ki a fényből, és rád támad. Vezeklés után újra Idegen vagy, és az őrök visszavonulnak.

**A nyelv: Vael'eth**
- 61 szó, öt nehézségi fokban, saját írással (egy glifa egy betű).
- Amit nem értesz, **lila glifaként** látod, amit értesz, **kékkel** a saját nyelveden. Ha egy mondat minden szavát érted, az egész mondatot látod.
- A szinted adja, meddig érted a szavakat: Látogató 1. fok, Vendég 3., Barát 4., Rokon 5.
- **Hallásból tanulsz:** a vaelek elhaladtodban beszélnek (a chatben látod). Egy szót ötször hallva megtanulsz, ha legfeljebb egy fokkal nehezebb annál, amit a szinted ért. Idegenként tehát már az 1. fok szavait is felszedheted.
- **Lecke:** az archivista naponta egyszer 3 zsetonért 3 új szót tanít.
- **Vael szótár** (az archivistától 2 zsetonért): fokonként minden szó. A megtanultakat jelentéssel mutatja, a többinél azt, hányszor hallottad.

**A három nagy feladat** (a *Teendők* gombnál vállalod, bármelyik vaelnél)
1. **Az elveszettek emléke** (Látogatótól): öt komp nem érte el a Halót, és most a **város peremén túl** sodródik (kb. 690–740 blokkra a középponttól, nem északon).
   - Mindegyikhez **törmeléksáv** vezet a peremtől (2 × 2-es darabok, egy ugrásnyira egymástól), és a korláton rés nyílik ott, ahol indul.
   - A még meg nem látogatott roncs fölött **fényoszlop** áll, a *Hol?* gomb pedig irányt és távolságot ad.
   - A roncs **emlékfoglalatából** (jobb klikk) egy **adatmagot** veszel ki (roncsonként egyet, játékosonként). A roncsban egy hordó is van: zseton, lángszilánk, lumengyümölcs.
   - Három mag kell: +30 hírnév, 6 zseton.
2. **A kollektor** (Vendégtől): a gém végén álló kollektor haldoklik. Az alkatrészeket a **gémen dolgozó mérnököknek** kell átadni (az erőműcsarnoktól északra): 4 ritkaföldfém-mágnes, 8 kiszerelt áramkör, 6 titánlemez, 2 urán-fűtőelem. Részletekben is leadhatod. Jutalom: +40, 8 zseton és egy **vael szövet**.
3. **A Tessaral** (Baráttól): az egy emberöltővel ezelőtt elveszett hosszú hajó **kb. 820–850 blokkra** sodródik.
   - A törmeléksáv itt hosszabb, és a darabok közt nagyobb a rés: **gravitációs talppal** sokkal könnyebb. Ha leesel, a vonósugár visszavisz a dokkra.
   - A **megrepedt reaktor** kb. 20 blokkon belül erősen sugároz: vael szövet vagy sugármodul, és légy gyors.
   - A repülésrögzítő a hajó hídján, az emlékfoglalatban van, és egy **archivistának** kell átadni. Jutalom: +60, 12 zseton és egy **szingularitáscella**.

**Rokonság és a Tanács.** A három feladat után, 260 hírnévvel egy **archivista vagy portás** a Tanács elé visz.
- Összegyűlnek a vaelek, elhangzik az eskü, és **Rokon (Vael'shi)** leszel.
- A Halo egy **penthouse-t** ad egy torony tetején: üvegfal és üvegtető, fénypáfrány-kert, ágy, láda, konzol.
- A torony előcsarnokában álló **vael lift** felvisz, a penthouse liftje visszahoz. Más liftje nem visz fel.

**Vael technológia**
- **Gravitációs talp**: jobb klikkel a viselt csizmádra szereled (a szkafander csizmájára is). A levegőben újra ugorhatsz. Ha 3 blokknál többet esel, lelassít, guggolva viszont zuhansz.
- **Vael szövet**: szkafander-modul, a hő- és a sugármodul egyben.
- **Gravitációs emelő**: jobb klikk egy blokkra (láda és más tároló nem, és nagyon kemény blokk sem), és az emelő maga előtt viszi. Jobb klikkre leteszi, guggolva elhajítja. Lopásnak számít, ha a Halón vael blokkot emelsz el.
- **Szingularitáscella**: generátor az áramhálózatra. 6 kW, éjjel-nappal, bárhol, levegő nélkül is.

## 13r. Felderítés: holotérkép, szkenner, eltűnt expedíciók

**Holotérkép** (recept: 4 titánlemez, 2 üveglap, 2 kibontott áramkör, vöröskő, akkucella)
- Amíg nálad van, a bejárt talajt térképezi: 2 chunk sugárban, chunkonként 4×4 mintával. A lejtők árnyékot vetnek, a víz a mélysége szerint sötétedik. A leszállt hajó körül magától is rajzol.
- A térkép világonként mentődik, és **közös**: amit a társad bejár, az a te térképeden is megjelenik.
- **M** (vagy jobb klikk a térképpel) nyitja a teljes nézetet:
  - **húzás**: mozgatás, **görgő**: nagyítás a kurzor körül (5 fokozat, 8 blokk/pixeltől 2 pixel/blokkig);
  - **jobb klikk**: útpont (A–L, világonként 12); jobb klikk egy meglévőre: törlés; **⇧ + jobb klikk**: követés;
  - oldalt a jelmagyarázat darabszámokkal, gombok: középre, színek (holo vagy terep), nagyítás.
- A jelölők: te (nyíl), a legénység, a **hajód** leszállóhelye, a **lelőhelyek** (roncsok, állomások), a **táborok** (csak ha ismernek: hírnév ≠ 0), a megtalált **vael roncsok**, a **halálod helye** (világonként az utolsó), a szkennerrel talált **ércek** (három játéknapig), az **expedíciós jelek** (kör, amiben a transzponder van) és a megtalált expedíciós helyszínek.
- A jobb alsó sarokban **minitérkép**, felül **iránytűsáv**: ha valamit követsz (útpont, ércér, transzponder), mutatja az irányt, a távolságot és hogy feljebb vagy lejjebb van. Odaérve magától eltűnik. A HUD-szerkesztőben (H) mindkettő áthelyezhető.
- Pályán és a hajó belsejében nincs térkép (nincs mit rajzolni), a gázóriásokon sem.
- 256 bejárt chunk: *Térképész*, 2048: *Világatlasz* advancement.

**Nyersanyag-szkenner** (recept: ametisztszilánk, 4 titánlemez, kibontott áramkör, akkucella)
- **Tartsd nyomva** a jobb klikket egy másodpercig: a szkenner impulzust küld, és 16 blokk sugárban kiolvassa a kőzetet. Minden ércet keres (a modét és a vanillát is), plusz a marsi és deutérium-jeget, a lángkristályt, a csendkristályt, a krioperla-jeget, az ősi törmeléket és a bimbózó ametisztet.
- Az egymástól legfeljebb 2 blokkra lévő azonos ércek (a mélypala-változat is) **egy lelőhelynek** számítanak. A panel a legfeljebb 8 legközelebbit listázza: fajta, mennyiség (a sima szkenner csak becsli: „néhány / egy ér / gazdag ér”), irány és mélység.
- A **Követés** gombbal az iránytűsáv az érhez vezet, a **Térkép** gombbal a holotérképen látod. 20 blokkon belül az érc fel is villan.
- 40 impulzus után lemerül: egy **akkucellával** a munkapadon újratöltöd. Két impulzus között 3 másodperc a szünet.
- **Vigyázz:** az impulzus hallatszik. A sugár kétszeresén belül minden ellenséges lény 50% eséllyel rád indul. Barlangban, éjjel ez egy egész fészek.

**Mélységi szkenner** (recept: nyersanyag-szkenner, 2 villámhárító, ritkaföldfém-mágnes, 2 kibontott áramkör, akkucella)
- 32 blokk sugár, **pontos** darabszám, 64 impulzus.
- **Jelkereső mód:** guggolva szkennelj. Ilyenkor nem a kőzetet olvassa, hanem az eltűnt expedíciók transzpondereit hallgatja: az első helyszínt 4000, a többit 900 blokkról. A holotérképen egy kör jelzi, merre van, 600 blokkon belül pedig az iránytűsáv pontosan odavezet.

**Az öt eltűnt expedíció**

| Expedíció | Világ | Jármű | Tábor |
|---|---|---|---|
| SELENE-4 | Hold | lezuhant rover | fúrótábor |
| ARES-7 | Mars | felborult rover | antennatábor |
| VEGA | Európa | leszállóegység | fúrólyuk a jégen |
| KRAKEN | Titan | gondola (a metántenger partján) | parti tábor |
| LONGNIGHT | Proxima d | mentőkabin | őrhely |

- Minden expedíció **három helyszín**: (1) a roncs, 380–520 blokkra a világ leszállóhelyétől; (2) a tábor, további 260–360 blokkra; (3) a **menedék**, további 200–300 blokkra. Ez utóbbi 8 blokkal a felszín alá van ásva, csapóajtó, létra és egy antenna jelzi.
- A helyszín akkor épül meg, amikor 200 blokkon belül jársz. 280 blokkról már látod a **vörös füstcsóvát**.
- Mindegyiken egy **transzponder** villog. Jobb klikkel letöltöd:
  - a roncsnál és a tábornál egy **naplót** (írott jegyzet), a menedékben egy **hangszalagot**, amit a mellette álló rádióban lejátszhatsz;
  - egy legénységtag **azonosítóját** (névvel és beosztással);
  - és a **nyomot**: merre ment tovább a csapat (a holotérképen kör jelzi).
- Mindhárom helyszín után jár a **missziós felvarró**, és kinyitható a menedék ládája (gravitonchip, akkuk, gyógyszer, ritka anyagok; expedíciónként más).
- Advancement: *Még ad* az első transzponderért, expedíciónként egy, és *Senkit sem hagyunk hátra* mind az ötért (a *Felderítők* fülön).

**Kopott épületek.** A romok nem egyetlen textúrából állnak. Elhelyezéskor minden épület máshogy kopik: mállott, csíkos (lefolyt víz és rozsda) és foltos beton, málló, kormos tégla, korhadt deszka, poros vagy kitört ablak, repedt vagy hiányzó csempe, kátyúfolt és olajfolt. A Holdon és a többi világon a bázisok hajótestének egy része megperzselődött. Ezek a blokkok kibányászhatók és építhetők (a poros üveg csak selyemérintéssel jön ki egészben).

## 13s. Zene és kommunikációs késés

**Zene világonként.** Minden világnak saját zenéje van, a mod generálta (nincs benne idegen felvétel). A *Zene* hangerő-csúszkán szabályozható, és nem szól folyamatosan: 3–8 percenként jön egy szám, mint a vanillában.

| Szám | Hol szól | Hangulat |
|---|---|---|
| *Hamuhullás*, *Ami megmaradt* | a halott Föld minden biomjában | moll zongora és vonós a szél fölött |
| *Alacsony pálya* | pályán, a hajóban, az anyahajón | fényes líd pad, harangarpeggio |
| *Nyugalom tengere* | Hold | üvegszerű, ritka harangok, hosszú zengés |
| *Rozsda* | Mars | fríg pengetés, mély dúdolás, porvihar, halk dob |
| *Kohó* | Vénusz, Merkúr | feszült, remegő, sötét bordúk |
| *Sodródás* | kisbolygóöv, Ceres | pulzáló pengetős ostinato |
| *Viharsávok* | a négy óriásbolygó, a gyűrűk | hatalmas mély padek, kórus, vonós dallam |
| *A jég alatt* | az óriások holdjai (Io, Európa, Titan…) | harangok és üveghangok egészhangú-líd színben |
| *Helioszféra* | Plútó, Kharón, Kuiper-öv, Oort-felhő | szinte semmi: egy-egy zongorahang, hosszú csend |
| *Redwell* | Proxima b (a földi erdőkben, réteken a földi dallamok is) | 3/4-es népies pengetős dal dobbal |
| *Vörös törpe* | Proxima c és d | reményteli, idegen mixolíd |
| *Vael'eth* | Umbra | tiszta hangolású akkordok 7. és 11. felhanggal, csúszó üveghangok, az állomás lélegzése |

**Kommunikációs késés.** A fény is időbe telik.
- Ha a társad másik világon van, a chatüzeneted a köztetek lévő **fénytávolsággal** késik. A bolygók a pályájukon haladnak (a játék utazási órájával), így a késés változik: a Mars hol közel van, hol a Nap túloldalán.
- A valódi késés (Mars 4–21 perc, Proxima 4,2 év) tömörítve van, hogy beszélgetni még lehessen: 4 másodpercig valós, fölötte logaritmikus.

| Honnan → hová | Valódi fényidő | Érzett késés |
|---|---|---|
| Föld → Hold | 1,3 mp | 1,3 mp |
| Jupiter holdjai egymás közt | 1–6 mp | 1–5 mp |
| Föld → Mars | 4–21 perc | 55–75 mp |
| Föld → Jupiter | 35–52 perc | 80–85 mp |
| Föld → Neptunusz | ~4 óra | ~105 mp |
| Naprendszer → Proxima | 4,2 év | ~3,5 perc |

- Ugyanazon a világon (vagy ugyanabban a hajóban) azonnal halljátok egymást. A hajó belsejéből ott beszélsz, ahol a hajó leszállt, az anyahajóról pedig ott, ahol parkol.
- Küldéskor megkapod, kihez mennyi idő alatt ér el az üzeneted. A címzettnél az üzenet a feladó helyével és a késéssel jelenik meg, egy halk csipogással.
- `/iss comms`: honnan adsz, mennyi a késés az egyes társakig, és néhány fő világig (érzett és valódi fényidő).
- Csak a sima chat késik, a `/msg` és a parancsok nem.

## 13t. A hajó mint élőhely: levegő, víz, energia

A hosszú utakon a hajó (és az anyahajó) saját háztartást visz. A HUD-on két új sor látszik: **CO₂** és **víz**.
- **Szén-dioxid.** Minden ember másodpercenként kb. 12 ppm-et termel. Az **életfenntartó egység** szűri, a légszűrő patronjai a szintjét adják.
  - A hidropónikus tálcákon nevelt növények is elnyelnek valamennyit, és közben nőnek.
  - Leszálláskor a hajó kiszellőzik.
  - Hatások: 5000 ppm fölött lassúság, 10 000 fölött gyengeség és hányinger, 20 000 fölött vakság és sebzés.
- **Víz.** A 120 literes tartályból fejenként másodpercenként 8 cl fogy, víz-újrahasznosító nélkül ez egyedül kb. 25 perc.
  - A **víz-újrahasznosító** a membránnal 85%-ot nyer vissza. A membrán 8 szintes, receptje PSP/SCS/PSP, és két darabot ad.
  - Tölteni kannával, vödörrel vagy jéggel lehet. Szennyezett víz csak a membránon át mehet be.
  - Üres tartálynál előbb kimerülés jön, aztán gyengeség.
- **Energiaelosztó pult** (a hídon). A keret 4 + 6 × az üzemanyag-%. Négy fogyasztó között osztod el:
  - **hajtómű:** az utazás tempója 0,8 + 0,1 × a részesedés, de 2 fölött kopik a reaktor;
  - **pajzs:** a beérkező sebzés 1,25 − 0,25 × a részesedés;
  - **életfenntartás;**
  - **labor.**

## 13u. Hintamanőver és a csillagok

**Gravitációs hintamanőver.** Az anyahajó egyes szakaszain hintamanőver-ablak nyílik:
- a Jupiter pályáját keresztezve a Jupiternél;
- a Szaturnusznál;
- a Merkúr felé a Vénusznál;
- csillagközi úton a Napnál.

Az ablak a szakasz 20–70%-a között van nyitva, és a kormánypulton gombbal indul. A minijátékban így irányítasz:
- fel/le célzol (Shifttel finoman);
- Enterrel indulsz;
- a Szóközt nyomva tartva gyújtasz.

Minél pontosabb a cél, mélyebb az áthaladás és jobb a gyújtás, annál többet nyersz: legfeljebb a hátralévő út kb. 40%-át. A veszélyek:
- **hő:** hűtőhibát okoz;
- **gyűrű:** levegőhibát okoz;
- **sugárzás:** a dózis a pajzsmodullal 0,4×;
- **becsapódás:** energiahibát és 150 mSv-et okoz.

**Napmintavevő.** Receptje RGR/TCT/ T. A Napnál 2,2 napsugáron belüli áthaladással **napplazma-kristályt** gyűjt, ami egyszerre feltölti a reaktort.

**A csillagok.**
- **A Nap.** A Héliosz obszervatórium súlytalan állomás:
  - megperzselt napvédő pajzs, koronográf-távcső, labor és heliosztát-tükrök;
  - kint erős hő és sugárzás vár;
  - az 51-es napló felfedi Rime-ot és Hollow-t.
- **Rime** (a Toliman jégholdja):
  - a felszínt zúzmarajég kéreg és sóeres hasadékok borítják;
  - alatta sötét tenger van, mélytengeri iszappal és világító zátonnyal;
  - a vaelek Jégkútja egy akna a tengerig, a hallgatózó haranggal.
- **Hollow** (az Alfa Centauri B körül):
  - üregbazalt és háromdimenziós barlangrendszer, három mélységben féregjáratokkal;
  - víznyelők, barlangi moha, fénykalap, éneklő kristály;
  - a vaelek Féregőrsége.

Mindkettő rejtett, és két módon nyílik meg: a Héliosz naplójából, vagy az anyahajó Proximához/Umbrához érkezésekor.

## 13v. Labor és távcső

**Spektrumillesztés.** A laborpadon nem elemzett mintából (14 féle van) színképet készítesz. 12 elem valódi színképvonalai közül kell kiválasztanod, melyek vannak benne (H, He, Na, Fe, Ca, Mg, O, N, C, Si, Ti és a vael Ψ).
- Irányítás:
  - az 1–0, -, = gombok kapcsolják az elemeket;
  - a ←/→ a vöröseltolódást állítja (Shifttel finoman);
  - az Enter beküldi az eredményt.
- A képen zaj és álvonalak vannak. Jobb laborban (a hajón) kevesebb a zaj.
- Telitalálatért kutatás, 30 XP és naplóbejegyzés jár. Részleges találatért 12 XP.

**Kristálynövesztés.** 3 kutatott éneklő kristályszilánkból:
- 30 másodpercig a ↑/↓ gombokkal tartod a hőt egy szűkülő sávban;
- 70% fölött **rezonátorkristály** lesz belőle (ez a hangriasztó szíve, lásd [13z2](#13z2-alfa-centauri-lényei-és-a-hajóvédelem));
- 40–69% között egy szilánkot visszakapsz;
- ez alatt a minta elveszik.

**Távcső** (a daru-modulon, vagy bárhol a hajón kívül). A menet: célzás, fókusz, expozíció, végül villogó összehasonlítás (két felvétel között keresed, mi mozdult). Módok:
- égbolt-felmérés: katalógusjelet ad, helyenként naponta egyszer;
- napfolt-koronográf a Napnál;
- a Neptunusznál egy névtelen hold felfedezése;
- a Proximánál az Alfa Centauri bolygóinak (Rime, Hollow) felfedezése, 60 XP-ért.

## 13w. Események útközben

Az útközbeni események gyakorisága helyfüggő. Percenként ennyi az esély:

| Régió | Esély |
|---|---|
| Belső Naprendszer | 8% |
| Kisbolygóöv | 30% |
| Óriások | 12% |
| Kuiper-öv | 25% |
| Csillagközi tér | 28% |

Régiónként más-más események a gyakoriak.
- **Napvihar.** 60 mp figyelmeztetés után 30 mp-ig 20 mSv/s sugárzás ér mindenkit, aki nem a hangár melletti árnyékolt magban van. Pajzsmodullal ez ×0,4.
- **Segélyhívó kabin.**
  - A hídról át lehet szállni hozzá.
  - Az utas mindig halott, de ott a naplója (öt féle történet), és egy csomag.
  - A visszatérő gallérral jössz vissza.
  - A kabin podjai szinte tönkrementek.
- **Szellőzőfertőzés.** Ilyenkor a mászók a csatornákban fészkelnek. A hídról **szellőző-drónt** küldhetsz be (recept: szenzor, vezeték, áramkör, akku, titán). Ez egy első személyű járatjáték:
  - W/S/A/D a mozgás, Szóköz a kábítólövés;
  - a drón akkuval megy, és 3 páncélja van;
  - minden mászót le kell szedni, aztán vissza kell érni a zöld panelhez;
  - kudarcnál a drón sérül, 3 elvesztett menet után tönkremegy.

## 13x. Hibernáció, edzés, rádió

**Krio-pod.** Recept: titán, üveg, áramkör, akku, légszűrő. A kis hajóban vagy az anyahajón jobb klikkel nyílik a panelje:
- állapot (%);
- alvás;
- ébresztés (ha valaki benne van);
- javítás javítókészlettel.

**Alvás.**
- Kell hozzá legalább 6 étel.
- Alvás közben sötét van, és egy helyben maradsz. A levegőből a tizedét, az ételből 4 percenként 1 pontot használsz. A súlytalanság közben is hat.
- Ha **mindenki alszik**, az út **háromszor gyorsabb**.
- Ébredés: lopakodással, sérüléskor, érkezéskor, vagy ha valaki felébreszt a podnál.
- A pod percenként 1%-ot kopik. 25% alatt meghibásodhat: ilyenkor betegen ébredsz (hányinger, gyengeség, lassúság, sebzés, éhség).
- Áramhibánál minden pod kidobja az alvókat.

**Edzőgépek.** Hevederes futópad és ellenállásos edzőgép, ritmusjátékkal:
- 28 ütem, gyorsuló tempóval;
- a futópadon A/D a lépés, a gépen Szóköz a húzás;
- legyengült testnél szűkebb az időablak.

Egy jó edzés akár 30 percig véd a súlytalanság ellen, és a már összeszedett leépülés egy részét is ledolgozza. Éhséget fogyaszt, utána 2 perc pihenő kell.

**Rádióforgalom.** Hosszú utakon régiónként öt üzenet jön, valódi fényidővel jelölve („3 órája küldték”):
- irányítás;
- táborok;
- övbányászok;
- régi szondák;
- otthoni üzenetek évekkel korábbról;
- a vaelek jele.

A **hajónapló** (a kódex 4. lapja) mindet megőrzi, az alvók lemaradnak róluk. Ugyanide kerülnek a többi bejegyzések is: indulás, érkezés, hintamanőver, napvihar, vészjelzés, csatornatisztítás, alvás és ébredés, pod-hiba, rekordok.

## 13y. Árkád

**Az árkádgép** alkatrészei:
- műanyag;
- CRT-képernyő (lootból, vagy barkácsolva üveglapból, áramkörből és vezetékből);
- joystick;
- áramkör.

**Kazetták.** Kazettával a kezedben a gépre kattintva teszed be. A panelen indítható és kivehető. Ha lebontod a gépet, a kazetták kiesnek. A három kazetta lootból jön (állomások, roncsok, táborok, Umbra):
- **Pályafutár:** valódi gravitációs pályán szállítasz csomagokat különböző magasságokba, fogyó üzemanyaggal.
- **Roncsfutó:** mentőszánnal haladsz egy forgó roncsban, réses válaszfalak, pörgő gerendák és roncsdarabok között.
- **Burokfoltozó:** mikrometeorit-lyukakat foltozol, mielőtt kitágulnak és elfogy a nyomás. Széles szakadáshoz két folt kell.

**Rekordtábla.** Világonként, játékonként 8 hely. Az új rekordot mindenki látja, és bekerül a hajónaplóba.

## 13z. Umbra: a Gyűrű

A vael város körül, 920–984 blokk sugárban, körbejárható **Dyson-gyűrű** fut.

A gyűrű sávjai belülről kifelé:
1. üvegkorlát, kilátással a városra és a fekete lyukra;
2. 17 blokkos promenád: világító középvonal, ültetők izzó fákkal, lámpák;
3. arkológia-sáv: 40 blokkonként épülettömbök 16–44 blokk magasan, homlokzattal, emeletekkel, létraaknával, köztük plazák;
4. 40 blokk magas sugárvédő külső fal, fénysávokkal.

48 blokkonként átívelő bordák kötik össze a sávokat.

A város pereméről **négy híd** visz ki a gyűrűre (57°, 185°, 245°, 300°), korláttal és lámpákkal. Az égen három ferde, kivilágított gyűrű kering a fekete lyuk körül, a hátsó felük az árnyék mögé bukik.

## 13z2. Alfa Centauri lényei és a hajóvédelem

Rime tengerében és Hollow barlangjaiban élet van, és ennek egy része nagyon nagy.

**Mély Kórus** (Rime, a jég alatti tenger):
- Kb. 13 blokk hosszú, páncélos leviatán, oldalán világító lámpasorral. 320 életerő, 14 páncél, egy ütése 15.
- A saját tengerszakaszát rója köröskörül, és **minden vízben úszót** levadász 40 blokkon belül. Nekiront, aztán hosszú ívben fordul a következő rohamra.
- 25–55 másodpercenként **énekel**. Ilyenkor 36 blokkon belül mindenki, aki vízben van, sötétséget és hányingert kap, a torka és a lámpái pedig lüktetnek.
- A vízből nem jön ki, és a jégen állókat nem érzékeli.
- Zsákmány: 4–7 leviatánpikkely és 1 **kórusgyöngy**.

**Mélyfúró** (Hollow):
- Óriásféreg, ami vízként úszik a kőzetben, mindig a játékos alatt.
- Előbb **remeg a föld**: por és morajlás, ami egyre hangosabb, 16 blokkon belül figyelmeztető üzenettel. Ilyenkor **mozogj**.
- Aztán kitör alólad: a négy rágója szétnyílik, egy harapása 16, és feldob. Utána visszamerül.
- A kőzetben **sebezhetetlen**. Csak kitörés és visszamerülés közben lehet megütni. 260 életerő.
- Zsákmány: 2–4 Mélyfúró-fog és 3–5 féregbőr.

**Kisebb lények:**
- **Sósangolna** (Rime-tenger): 2–3-asával jön. Harap, elúszik, visszajön. A szárazon elpusztul. Sütve jó étel.
- **Barlangi vitorlázó** (Hollow sötét barlangjai): a fényt gyűlöli. Arra csap le, aki lámpát vagy fáklyát visz a barlangjába, a sötétben hagyja az embert.

Óriás csak akkor jön, ha nincs a közelben másik. Rime-ben csak úszó játékoshoz jön. Átlagosan 4–5 percenként jelenik meg egy, békés módban soha.

**Védekezés.** Mindkét óriás elviselhetetlennek érzi a rezonátorkristály hangját.
- **Hangriasztó** (blokk). Recept: titánlemez, rezonátorkristály, vas, vezeték.
  - Bázis vagy leszállt hajó mellé tedd.
  - Tölteni rezonátorkristállyal (6 fok) vagy kórusgyönggyel (12 fok) lehet. Egy fok kb. 5 perc, a maximum 12 fok.
  - Töltve 2 másodpercenként impulzust ad: **48 blokkon belül az óriások elfordulnak**, **64 blokkon belül egyetlen lény sem születik**.
  - Jobb klikkel megmutatja a töltöttségét.
- **Kézi rezonátor**. Recept: éneklő kristályszilánk, titánrúd, bőr.
  - Egy impulzus 15 másodpercre elfordít minden óriást 20 blokkon belül, és 8 blokkon belül visszalöki és megsebzi az angolnákat és a vitorlázókat.
  - 30 mp pihenő kell utána, és 24 impulzust bír.

**Feldolgozás:**
- **Pikkelyburkolat:** 4 pikkelyből 4 blokk, nagyon robbanásálló.
- **Fogpenge:** fog, féregbőr és titán, erősebb a titánkardnál, foggal javítható.
- **Féregbőr:** 3 bőrt ad.
- **Vitorlázó-hártya:** fantomhártya lesz belőle.
- **Sósangolna:** sütve étel.

## 13z3. A Naprendszer óriásai és az égbolt-néző

**Óriások a Naprendszerben.** Mindegyik a saját világában él, és ritkán jön:
- **Égi bálna** (Jupiter): a felhőfedélzetek között úszik. Nem támad, de ha megsebzed, a farkával lesöpör a fedélzetről.
- **Kénkolosszus** (Io): lávából emelkedik ki, kénes köpettel és földrengető dobbantással támad. Hűtött páncél nélkül ne menj közel.
- **Jégmedúza** (Európa): rajban él a jég alatti tengerben. A fényt követi: lámpával a kezedben odajönnek, a csípésük bénít.
- **Dűnecsapda** (Titán): a homok alatt les. Ha a homok gyűrűzni kezd a lábad alatt, ugorj el.
- **Savraj** (Vénusz): savcseppek felhője a felhőrétegben. Marja a ruhát.
- A **Mély Kórus** (Rime) is új formát kapott.

**A gázóriások.** A Szaturnusz, az Uránusz és a Neptunusz felhőfedélzetei hatsávos időjárást és mély ködöt kaptak. A Szaturnusz gyűrűiből a bolygó betölti az égbolt felét.

**Égbolt-néző (a távcső).** A megfigyelőtávcső jobb klikkre égbolt-nézőt nyit:
- csillagok, galaxisok (Androméda és szomszédai), ködök és bolygók fázissal;
- **fotózás:** egy célt elég sokáig tarts a kereszt közepén, és a fotó az albumba kerül;
- a katalógus és a ritka célok advancementet adnak;
- a mélymező halvány csillagait csak **egy másik csillagtól** nézve lehet felfedezni.

**A Nap közelről (Héliosz).** Ahogy közeledsz, a korong nő, a vonzás a távolság négyzetével erősödik, és nő a hő és a sugárzás is. Van egy pont, ahonnan **nincs visszaút**.

## 13z4. A mélymező: generált csillagrendszerek

Négy csillagrendszer, amit a világ magja generál: a csillag neve, osztálya és a távolsága (5–13 fényév) minden világban más.
- **Felfedezés:** a távcsővel, a Proxima-rendszerből vagy az Alfa Centauri mellől nézve. Amíg nem fedezted fel, a navigáció nem mutatja.
- **Út:** csak anyahajóval, 7-es hajtóműszinttől. Hónapokig tart.
- **Veszélyek** világonként: perzselő hőség, napkitörések, erős sugárzás vagy halálos hideg éjszaka.
- Mindegyiken áll egy **Vető-szonda**: a hajó, amely a Proximához vitte a legénységet, évtizedekkel korábban ezeket a szondákat dobta le. Van köztük felborult, vízbe süllyedt, kráterperemen álló és benőtt is. A raktérben láda és napló van.

## 13z5. Mélyűri állomások

Állomást az anyahajóról lehet alapítani, ha **állomáshelyen parkol**: Föld-, Mars-, Jupiter- és Szaturnusz-pálya, illetve a Proxima b, c és d körül. A daru panelján megjelenik az **Állomás** gomb.

**Alapítás.** A mag: 24 titánlemez, 32 rácselem, 16 állomásüveg, 8 áramkör, 16 alumíniumrúd. A daru felépíti, a lift felvisz.

**Modulok** (a fő konzolról, mindegyik saját anyagigénnyel):

| Modul | Mit ad |
|---|---|
| Lakó | ágyak, újraéledési pont |
| Gyár | anyagot termel |
| Raktár | a raktér 384-ről 4096 tárgyra nő |
| Üvegház | élelem és oxigén |
| Napelem | áram (a Naptól távolodva egyre kevesebb: Föld 6, Mars 4, Jupiter 2, Szaturnusz 1, Proxima 3) |
| Reaktor | 8 áram, amíg van fűtőrúd (egy rúd 6 nap) |
| Labor | kutatási adat |
| Dokk | komp a többi állomásra, készlet |
| Védelem | lassabb kopás, kevesebb hiba, nincs meteortalálat |
| Gyengélkedő | teljes gyógyítás, elsősegély-csomagok |

- **Áram nélkül** az állomás áll.
- **Kopás:** naponta 2–5% (védelemmel 1–2%). 45% fölött jönnek a hibák, és védelem nélkül meteor is eltalálhatja.
- **Szerviz:**
  - javítás javítótáblával és javítókészlettel;
  - felújítás (−40% kopás);
  - tankolás;
  - pihenés.
- **Komp** (a dokkról): a Naprendszeren belül a távolság szerint fizetsz finomított üzemanyagot, a Proxima bolygói között 2-t, a két csillag között 24-et. Ha az anyahajó ott parkol, a lift ingyen visz.
- Az állomás akkor is dolgozik, amikor nem vagy ott (egyszerre legfeljebb 30 napot pótol be).

## 13z6. Az Ősök boltozatai

A vaeleknél is régebbi nép két csarnokot hagyott a Naprendszer peremén: egyet a **Kuiper-övben**, egyet az **Oort-felhőben**, a leszállóhelytől pár száz blokkra, egy-egy üstökösön.
- A csarnokban **van gravitáció**, a köve nem bontható.
- A magot kriptonsötét obszidiánajtó zárja. Fölötte három lámpa: zárnként egy.

**Fényzár** (nyugati fal): 3×3 lámpa. Egy érintés a lámpát és a szomszédait is átbillenti, az Oort-boltozatban az átlósakat is. Ha mind ég, nyitva.
**Hangzár** (keleti fal): kongasd meg a harangot, és figyeld a dallamot a négy csengőn. Aztán játszd vissza. Hamis hangra a csarnok visszasikolt (sebez és elsötétít), és elölről kell kezdeni. A dallam a Kuiperben 5, az Oortban 7 hang.
**Súlyzár** (középen, a mágneskő): a tömegeket egyenként a bal vagy a jobb karra teszed. Minden tömeg a saját karhosszán lóg: **tömeg × kar** húzza le az oldalát. Ha a végén nem vízszintes a mérleg, átbillen, és a csarnok vonzása meglódít mindenkit.

Ha mindhárom nyitva, leomlik az ajtó. Bent van az Ősök ládája, egy üzenet (ami a horizont-expedícióhoz vezet), és vael-hírnév is jár érte.

## 13z7. A Mars terraformálása

Ha az anyahajó **Mars-pályán** parkol, a daru panelján megjelenik a **Mars terraformálása** gomb.

| Szakasz | Anyag | Beálláshoz | Hatás |
|---|---|---|---|
| Melegítés | 8 hőmodul, 96 finomított üzemanyag, 24 titánlemez | 8 nap | melegebb éjszakák |
| Légkör | 64 oxigénpalack, 24 akkucella, 32 áramkör | 12 nap | a sugárzás jó része elnyelődik |
| Víz | 64 tiszta víz kanna, 128 tömörjég, 32 rácselem | 16 nap | a talaj sötétedik, nedves lesz |
| Élet | 24 biominta, 64 moha, 64 búzamag, 64 csontliszt | 20 nap | fű, moha, **belélegezhető levegő** |

- Leadni részletekben is lehet: a panel mutatja, mi van már meg.
- Ha minden megvan, a hatás a **külső órán** napról napra erősödik. A horizont-expedíció ideje is beleszámít.
- A végén a Marson nappal kb. 23 °C, éjjel −8 °C van, a sugárzás az eredeti 20%-a, és sisak nélkül is lehet lélegezni.

## 13z8. Az asszisztens drón

Recept: 2 áramkör, villámhárító, 2 titánlemez, adatmag, 2 akkucella és izzókőpor. Egy blokkra kattintva bekapcsol, és **hozzád kötődik**.
- **Követ** a vállad mellett. Ha 32 blokknál messzebb maradna, utánad ugrik, és világot vált veled (várakozó módban vagy lemerülve ott marad, ahol hagytad).
- Sötétben a lámpája **éjjellátást** ad.
- **Figyelmeztet** (fajtánként legfeljebb percenként):
  - erős sugárzás;
  - túlhevülés vagy kihűlés;
  - fogyó levegő;
  - súlyos sérülés;
  - a halálos dózis fele.
- **Jobb klikkre** panelt nyit:
  - akku és burkolat;
  - mód: követ, vár vagy gyűjt;
  - jelentés a testedről (dózisteljesítmény, összdózis, testhő, külső hőmérséklet).
- **Gyűjtő módban** 8 blokkon belül behozza a heverő tárgyakat. Ha tele a zsebed, szól, és tíz másodpercig pihen.
- **Akku:** félpercenként 1%. Egy akkucella a kezedben 50%-ot tölt. Lemerülve leszáll és vár.
- **Elrakás:** guggolva jobb klikk. Az akku és a sérülés megmarad.
- Nem fullad meg, és nem szorul be a falba; de ha szétlövik, elveszett.

## 13z9. Záró expedíció: a horizonthajó

**Rokon** szinten a vaelek paneljén megjelenik a **Horizonthajó** gomb. A Tanács kölcsönadja a hajót; az ereszkedés **egy szingularitáscellába** kerül.

| Mélység | Idő odakint fedélzeti másodpercenként | Veszély a kupolán kívül |
|---|---|---|
| Fotongyűrű | 6 másodperc | halálos sugárzás |
| Lencsézett mélység | 1 perc | hányinger és sugárzás |
| A horizont pereme | 10 perc | árapály: széttép |

- A fedélzet közepén a **kormánykonzol** visz lejjebb vagy vissza. A képernyő alján két óra fut: a fedélzeti idő és a kinti.
- **Odakint megy tovább az idő:**
  - a Földön forog a nap;
  - az állomások termelnek és kopnak;
  - a terraformálás halad.
- Hazatérve a hajó megmondja, mennyi idő telt el.
- A **peremen** két választás van:
  - **Átlépés:** az utazóért lámpát gyújtanak a Halón.
  - **Visszafordulás** az Ősök kapszulájával, a hazahozott üzenettel. Ez +40 vael-hírnévvel is jár.
  - Mindkettő után a Halón ébredsz, és a lore elmondja a többit.
- Ha lent meghalsz, otthon ébredsz, és megtudod, mennyi idő telt el.

## 13h. Űrruha-modulok

Egy ruha, amit a világok egyre keményebb körülményeihez szerelsz fel. A modult **felvett űrruhában jobb klikkel** szereled be; végleg a ruhán marad (a ruha adataiban), és a visor a nyomásjelző alatt listázza.

| Modul | Mire jó |
|---|---|
| **Hőpajzs** | Vénusz felszíne, Merkúr nappal és éjjel, Jupiter mélye |
| **Nyomásálló héj** | Vénusz felszíne, Jupiter a felhők alatt |
| **Sugárvédelem** | Io, Európa, a Merkúr napkitörései |
| **Kiegészítő tartály** | másfélszer tovább tart az oxigén |

A visor alján a hely veszélye: **zölden**, ha a ruhád kezeli, **pirosan villogva**, ha nem.

---

## 14. Hajtómű-fejlesztés

A hajtómű szintje osztja az utazási időt:

| Szint | Szorzó | Hogyan |
|---|---|---|
| 1 | ×1 | alap |
| 2 | ×3 | **ionhajtómű-készlet** (Föld érceiből) |
| 3 | ×10 | **fúziós hajtómű-készlet** (urán a Földről + hélium-3 a Holdról) |
| 4 | ×30 | **plazmahajtómű-készlet** (irídium a kisbolygóövből): az **anyahajó** kormányára, a Jupiterhez |
| 5 | ×60 | **fémeshidrogén-hajtómű készlet** (a plazmakészlet köré fémes hidrogén a Jupiterről): a Szaturnuszhoz |
| 6 | ×100 | **deutériumfáklya-készlet** (nehézvíz-jég a gyűrűkből, tolingyanta a Titánról): az Uránuszhoz és a Neptunuszhoz |
| 7 | ×300 | ? |

A Föld–Hold rendszeren túl az **anyahajó hajtóműve** számít (alapból 3-as szint); a kishajóé csak a Föld és a Hold között. Az anyahajó készleteit **kézben tartva a kormányra** kattintva szereled be; mindegyik az előző készlet köré épül.

**Beszerelés:**

- Fogd a készletet a kezedbe, és kattints jobb gombbal a **navigációs konzolra**, miközben a hajó **le van szállva**.
- A szinteket sorban kell beszerelni: a fúziós előtt az ionhajtóművet.
- A készlet elfogy, és a konzol fejlécében az új szint látszik.

**Az ionhajtóműhöz vezető út röviden:**

1. bauxit → alumínium;
2. titán → titánrúd → titánlemez;
3. spodumen → lítium;
4. kvarchomok → szilícium;
5. monazit → ritkaföldfém;
6. ezekből akkumulátorcella, napelemcella és mágnes;
7. végül az **ionhajtómű-készlet**.

---

## 15. Parancsok

| Parancs | Ki használhatja | Mire jó |
|---|---|---|
| `/iss nav <cél>` | mindenki (a hajóban) | indulás a célhoz, mint a navigációs konzolról (`earth`, `earth_orbit`, `moon`) |
| `/iss ship info` | mindenki | a hajó osztálya, az alrendszerek állapota, aktív incidensek |
| `/iss ship set <alrendszer> <érték>` | operátor | alrendszer állapotának beállítása (tesztelésre) |
| `/iss ship fly <x> <z>` | operátor | repülés egy földi koordinátára (a hajóból) |
| `/iss ship engine <1-4>` | operátor | hajtómű-szint beállítása (tesztelésre) |
| `/iss ship meteors` | operátor | meteorraj indítása repülés közben (tesztelésre) |
| `/iss goto <égitest>` | operátor | azonnal az égitest leszállóhelyére visz, hajó és utazás nélkül (tesztelésre); a célokat a Tab kiegészíti |
| `/iss difficulty [szint]` | mindenki megnézheti, operátor állíthatja | nehézség: `easy`, `normal`, `realistic` |
| `/iss mothership summon <állomás> [szint 3-7] [felszereltség]` | operátor | lehívja és megépíti az anyahajót az állomásra, és felvisz rá. Alapból 7-es hajtómű és minden modul. Felszereltség: `all`, `none`, vagy `+`-szal összefűzve `shielding`, `tanks`, `dome`, `wing`, `shuttle` (pl. `tanks+dome+shuttle`). A rejtett állomások égitestjei is felfedeződnek |
| `/iss mothership tier <1-7>` | operátor | az anyahajó hajtóműszintje |
| `/iss mothership board` | operátor | felvisz az anyahajóra |
| `/iss unlock` | operátor | minden rejtett égitest felfedezése (Proxima, Umbra…) |
| `/iss objectives complete <cél / all>` | operátor | cél (vagy minden cél) teljesítése |
| `/iss objectives reset` | operátor | a célok elfelejtése |
| `/iss kit <suit / tools / drives / materials / vael / all>` | operátor | felszerelés-csomag: űrruha és modulok, szerszámok, hajtóművek, alapanyagok, vael cuccok |
| `/iss codex <research / discover / reset>` | operátor | a kódexben minden kikutatva / felfedezve / elfelejtve |
| `/iss wing <cargo / lab / observation>` | operátor | a hajó szárnyának megépítése (a régi osztályt lecseréli): raktér, labor, megfigyelőfedélzet |
| `/iss weather forecast` | mindenki | a földi időjárás előrejelzése |
| `/iss weather <front> [perc]` | operátor | front indítása most: `clear`, `acid_rain`, `ash_storm`, `blizzard`, `fallout` |
| `/iss camp standing <érték>` | operátor | a hírneved beállítása a legközelebbi túlélőtáborban |
| `/iss camp raid` | operátor | támadás indítása a legközelebbi túlélőtábor ellen |
| `/iss vael standing <érték>` | operátor | a vael hírneved beállítása (−100…400) |
| `/iss vael stage <0-7>` | operátor | a nagy feladatok állása (1 magok, 3 kollektor, 5 Tessaral, 6 kész, 7 Rokon) |
| `/iss vael wreck <0-5>` | operátor | elvisz egy roncshoz (5 a Tessaral); ha kell, előbb megépíti |
| `/iss vael forget` | operátor | a vaelek elfelejtenek (hírnév, szavak, feladatok) |
| `/iss comms` | mindenki | a kommunikációs késés a társaidig és a fő világokig |
| `/iss survey chart <sugár>` | operátor | a holotérkép feltöltése körülötted (chunkban) |
| `/iss survey expedition list` | operátor | az öt expedíció helyszínei, és mit találtál meg |
| `/iss survey expedition goto <expedíció> <0-2>` | operátor | elvisz egy expedíciós helyszínhez (ha kell, megépíti) |
| `/iss survey expedition reset` | operátor | elfelejted, mit találtál meg az expedíciókból |

Bármelyik világba a `/iss goto <égitest>` visz el (a Tab kiegészíti, a rejtetteket is).

Alrendszer nevek: `engine`, `fuel_energy`, `hull_armor`, `life_support`, `navigation_comms`, `stabilizer`, `landing_launch`, `cargo`.

---

## 16. Tippek és gyakori kérdések

**Nem találom a mod tárgyait kreatívban.**
Az InterSolarSystem fülön vannak (sisak ikon), szükség esetén lapozz a fülsoron.

**Régi világban vagyok, és nincs halott Föld.**
A világgenerálás csak új világban működik. A régi világban a hajó, a pálya és a Hold működik. A régi egyszobás kabin a következő beszálláskor lecserélődik az új hajóra (ami a régi kabinban volt, elvész).

**Nem tudok felszállni.**
Nézd meg a HUD-ot: a hajtómű vagy a leszálló- és indítóegység 20% alatt van? Javítsd meg. Repülés vagy visszaszámlálás közben új utat nem lehet indítani.

**Felszállás közben felrobbant a hajó.**
Rejtett hibád volt. Legközelebb diagnosztizálj és tesztrepülj (lásd [9. fejezet](#9-rejtett-hibák-diagnosztika-tesztrepülés)).

**Fulladok a pályán vagy a Holdon.**
Mind a négy űrruhadarab kell, és az oxigén a hajóban töltődik.

**Honnan szerezzek vasat?**
Fémhulladékból kemencében vasrög lesz. Fémhulladék van a romokban, a fémhulladék-kupacokban, és a rozsdás panelekből is.

**Honnan szerezzek gyapjút, bőrt?**
Bunkerekből, városból, tanyákból, kolóniákból, kórházakból.

**Hol van élelem?**
A romokban (bunkerek, kapszulák, metró, kolóniák), és az oázisban (tök, cukornád). A magbankban és a tanyákon vetőmagot találsz, abból farmolhatsz.

**Éjszaka jönnek a kutyák.**
A rothadt kutyák falkában vadásznak, éjjel üvöltenek. Egy túlélőtábor palánkja mögött biztonságosabb (amíg meg nem támadják).

**Köhögök, és lázas vagyok.**
Hamutüdő vagy sebláz: antibiotikum vagy kórházi ágy kell. Hamuviharban hordj légzőmaszkot (lásd [4b](#4b-test-időjárás-fertőzés)).

**Kiszabadultam a hajóból, és a semmiben lebegek.**
Ha a hajó terén kívülre kerülsz, a játék fél másodpercen belül visszatesz a beszállási pontra.

**A vaelek csak glifákat mondanak, nem értem őket.**
Idegenként senki nem érti őket. Kereskedj, ajándékozz, és teljesítsd a napi kéréseket. A vaelek közelében maradva hallásból is tanulsz, és az archivista leckét ad. Látogató szinttől (20) már tisztulnak a szavak, Vendégként (60) a többségüket érted (lásd [13q](#13q-a-vaelek-hírnév-és-nyelv)).

**Őrök támadnak meg az Umbrán.**
Kitaszított lettél (ütés, gyilkosság vagy lopás miatt). Bármelyik vael paneljén vezekelhetsz: 16 zseton, vagy 8 lángszilánk és 4 krioperla.

---

## 17. Ami még nincs kész

- Kézi próba után finomhangolás: nehézség, ritkaság, a struktúrák elhelyezése.

A fejlesztés állapota a [`docs/roadmap.md`](docs/roadmap.md)-ben követhető.

## Függelék: a világok térképe

<!-- site-map:start -->

A helyszínek pontos helye, ahogy a játék lerakja őket (a füstteszt naplójából generálva: `tools/docs/site_map.py`). Irány: É = -Z, K = +X. A távolság blokkban (1 blokk = 1 méter) értendő, a leszállóhelytől. A Hold és a Mars helyszínei a világ közepétől (0, 0) mérve. A Proxima b leszállóhelye a világ magjától függ: a táblázat egy példavilágot mutat, a város mindig a leszállóhelyen áll.

| Világ | Méret (határ) | Gravitáció | Leszállóhely |
|---|---|---|---|
| Vénusz | 19200 blokk | 0.90 g | 1200, -400 |
| Merkúr | 7720 blokk | 0.38 g | -600, 900 |
| Ceres | 2000 blokk | 0.03 g | 300, 200 |
| Aszteroidaöv | 6000 blokk | súlytalanság | 0, 0 |
| Jupiter | 20000 blokk | 2.50 g | 0, 0 |
| Ió | 5770 blokk | 0.18 g | 400, -300 |
| Európa | 4940 blokk | 0.13 g | -200, 500 |
| Ganümédész | 8340 blokk | 0.15 g | 300, -200 |
| Kallisztó | 7630 blokk | 0.13 g | -400, 300 |
| Szaturnusz | 20000 blokk | 1.07 g | 0, 0 |
| Szaturnusz gyűrűi | 6000 blokk | súlytalanság | 0, 0 |
| Titán | 8150 blokk | 0.14 g | 500, 400 |
| Enceladus | 2000 blokk | 0.01 g | 0, -300 |
| Uránusz | 20000 blokk | 0.89 g | 0, 0 |
| Miranda | 2000 blokk | 0.01 g | 160, 0 |
| Titánia | 2500 blokk | 0.04 g | 200, -120 |
| Neptunusz | 20000 blokk | 1.14 g | 0, 0 |
| Triton | 4290 blokk | 0.08 g | -250, 350 |
| Névtelen hold | 2000 blokk | 0.01 g | 0, 0 |
| Plútó | 3760 blokk | 0.06 g | 0, 200 |
| Kharón | 2000 blokk | 0.03 g | 200, 300 |
| Kuiper-öv | 6000 blokk | súlytalanság | 0, 0 |
| Oort-felhő | 6000 blokk | súlytalanság | 0, 0 |
| Proxima b | 16000 blokk | 1.00 g | 576, -1536 |
| Proxima c | 9000 blokk | 1.60 g | 0, 0 |
| Proxima d | 4000 blokk | 0.40 g | 0, 0 |
| umbra | 2000 blokk | 1.00 g | 0, 0 |

| Világ | Helyszín | Koordináta (X, Y, Z) | Irány | Távolság |
|---|---|---|---|---|
| Vénusz | Aphrodité felhőváros | 1200, 200, -400 | – | 0 |
| Vénusz | Leszállókapszula | 1260, 65, -570 | É | 180 |
| Vénusz | Az Aphrodité-lift alja | 1214, 62, -400 | K | 14 |
| Vénusz | Venyera–13 | 1360, 62, -310 | DK | 184 |
| Vénusz | Venyera–9 | 1060, 63, -340 | DNy | 152 |
| Merkúr | A MESSENGER becsapódási krátere | -420, 77, 780 | ÉK | 216 |
| Merkúr | Napernyő-bázis | -600, 77, 900 | – | 0 |
| Ceres | Ahuna Mons | 390, 74, 140 | ÉK | 108 |
| Ceres | Occator-állomás | 300, 77, 200 | – | 0 |
| Aszteroidaöv | Bányász-előőrs | 0, 120, 0 | – | 0 |
| Aszteroidaöv | Ércszállító roncsa | 60, 140, 40 | DK | 72 |
| Jupiter | Jupiter-léghajóbázis | 0, 230, 0 | – | 0 |
| Jupiter | Galileo-szonda | 220, 146, 140 | DK | 261 |
| Ió | Vulkánobszervatórium | 400, 67, -300 | – | 0 |
| Európa | Jégfúró-állomás | -200, 82, 500 | – | 0 |
| Ganümédész | A JUICE lezuhanási helye | 470, 69, -90 | DK | 202 |
| Ganümédész | Uruk Sulcus-tábor | 300, 67, -200 | – | 0 |
| Kallisztó | Üzemanyagraktár | -460, 79, 340 | DNy | 72 |
| Kallisztó | HOPE-bázis | -400, 78, 300 | – | 0 |
| Szaturnusz | Kronosz léghajóbázis | 0, 230, 0 | – | 0 |
| Szaturnusz | Viharbója | 0, 190, -1900 | É | 1900 |
| Szaturnusz gyűrűi | Daphnisz-raktár | 0, 120, 0 | – | 0 |
| Szaturnusz gyűrűi | Jégszállító roncsa | -70, 128, 50 | DNy | 86 |
| Titán | a Dragonfly leszállóhelye | 390, 71, 340 | ÉNy | 125 |
| Titán | a Huygens leszállóegység | 650, 71, 310 | ÉK | 175 |
| Titán | a Kraken-kikötő | 500, 72, 660 | D | 260 |
| Titán | a Selk lakóállomás | 500, 71, 400 | – | 0 |
| Titán | a Sotra kriovulkán | 200, 71, 580 | DNy | 350 |
| Enceladus | Baghdad Sulcus-labor | 0, 82, -300 | – | 0 |
| Enceladus | Óceánfúrás | 50, 83, -210 | DK | 103 |
| Uránusz | Meridián léghajóbázis | 0, 230, 0 | – | 0 |
| Miranda | Lezuhant leszállóegység | 10, 79, 30 | Ny | 153 |
| Miranda | Verona Rupes-tábor | 160, 224, 0 | – | 0 |
| Titánia | Messina-állomás | 200, 69, -120 | – | 0 |
| Neptunusz | Le Verrier léghajóbázis | 0, 230, 0 | – | 0 |
| Triton | Gejzírmezei tábor | -130, 83, 270 | ÉK | 144 |
| Triton | Hili-előőrs | -250, 83, 350 | – | 0 |
| Névtelen hold | Felmérő állvány | 0, 62, 0 | – | 0 |
| Plútó | Magvető-felderítő roncsa | 900, 74, -850 | ÉK | 1383 |
| Plútó | Tombaugh raktár | 0, 70, 200 | – | 0 |
| Kharón | Kharón átjátszó | 200, 78, 300 | – | 0 |
| Kuiper-öv | Arrokoth őrhely | 0, 120, 0 | – | 0 |
| Oort-felhő | Magvető jeladó | 0, 120, 0 | – | 0 |
| Proxima b | Az első kapszula | 776, 76, -1466 | K | 212 |
| Proxima b | Vöröskút | 576, 63, -1536 | – | 0 |
| Proxima b | A Magvető | 246, 93, -1396 | DNy | 358 |
| Proxima c | Vael lehallgató antennasor | 0, 60, 0 | – | 0 |
| Proxima d | Vael flerkollektor | 0, 59, 0 | – | 0 |
| Hold | Bárka–1 kolónia | 0, 69, 1363 | D | 1363 |
| Hold | Csandrajána–3 | 494, 69, 1060 | DK | 1169 |
| Hold | Csang-o 3 | -298, 71, -674 | ÉNy | 737 |
| Hold | Csang-o 4 | 2713, 68, 694 | K | 2800 |
| Hold | Luna 24 | 950, 70, -194 | K | 970 |
| Hold | Luna 9 | -983, 70, -108 | Ny | 989 |
| Hold | Luna 17 / Lunohod 1 | -535, 68, -585 | ÉNy | 793 |
| Hold | Luna 21 / Lunohod 2 | 465, 69, -395 | ÉK | 610 |
| Hold | SLIM | 386, 71, 204 | DK | 437 |
| Hold | Surveyor 3 | -344, 66, 40 | Ny | 346 |
| Mars | Bárka–2 kolónia | 2284, 82, -541 | K | 2347 |
| Mars | Curiosity | 4047, 106, 135 | K | 4049 |
| Mars | InSight | 3993, 110, -132 | K | 3995 |
| Mars | Opportunity | -163, 70, 57 | Ny | 173 |
| Mars | Mars Pathfinder | -978, 71, -563 | ÉNy | 1128 |
| Mars | Perseverance | 2350, 88, -503 | K | 2403 |
| Mars | Spirit | 5167, 103, 429 | K | 5185 |
| Mars | Viking–1 | -1412, 15, -656 | ÉNy | 1557 |
| Mars | Viking–2 | -3954, 93, -1403 | Ny | 4196 |
| Mars | Csu-zsung | 3237, 97, -738 | K | 3320 |
| umbra | Halo-állomás | 0, 100, 0 | – | 0 |

<!-- site-map:end -->
