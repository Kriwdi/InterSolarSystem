"""Terminal logs 54-58: the derelict cabins the mothership meets on its long legs (merged into TERMINALS).

Each cabin's passenger is long dead; its controller never stopped calling. The logs are what they left: none of them
asks to be saved, each one leaves something for whoever comes.
"""

DISTRESS_TERMINALS = {
    "terminal_54": {
        "en": {"title": "CABIN 7-KESTREL", "subtitle": "escape cabin, beacon on since 2082", "pages": [
            "> log day 1\nThe tender broke up past Ceres. I got the cabin clear. Air for a year if I sit still, water "
            "for longer. Beacon on. Somebody will come; people always came.",
            "> log day 190\nI have planted the seed packet from the emergency kit in the filter tray. Four beans came "
            "up. I talk to them. They are doing better than I am.",
            "> log day 340\nIf you are reading this I did not make it, and that is fine. Take the beans. They are "
            "the hardiest thing I ever met. Grow them somewhere with a sky."]},
        "hu": {"title": "7-KESTREL KABIN", "subtitle": "mentőkabin, jeladó 2082 óta", "pages": [
            "> naplo 1. nap\nA tender a Ceres után széttört. Kijutottam a kabinnal. Egy évre elég levegő, ha "
            "nyugton ülök, víz még tovább. Jeladó bekapcsolva. Valaki jönni fog; az emberek mindig jöttek.",
            "> naplo 190. nap\nElültettem a vészkészlet magcsomagját a szűrőtálcába. Négy bab kikelt. Beszélek "
            "hozzájuk. Jobban vannak, mint én.",
            "> naplo 340. nap\nHa ezt olvasod, nem jutottam el, és ez így rendben van. Vidd a babot. Ez a "
            "legszívósabb dolog, amivel valaha találkoztam. Neveld fel valahol, ahol van ég."]}},
    "terminal_55": {
        "en": {"title": "CABIN ORPHEUS-2", "subtitle": "survey pod, automatic beacon", "pages": [
            "> log\nThe main ship went on to the Kuiper belt without us when the reactor scrammed. Captain's orders: "
            "save the many. She was right. We waved.",
            "> log\nMarta and I mapped thirty-one comets from this window. Their orbits are in the cabin's memory, "
            "corrected to the day. They were going to be the first map of the dark.",
            "> log\nMarta went first, peacefully. I finished the map for both of us. It is yours now; the next "
            "ship to come this way will not have to fly blind. That was the whole point."]},
        "hu": {"title": "ORPHEUS-2 KABIN", "subtitle": "felderítő pod, automata jeladó", "pages": [
            "> naplo\nA fő hajó nélkülünk ment tovább a Kuiper-övbe, amikor a reaktor leállt. A kapitány parancsa: "
            "mentsd a többséget. Igaza volt. Integettünk.",
            "> naplo\nMartával harmincegy üstököst térképeztünk fel ebből az ablakból. A pályáik a kabin "
            "memóriájában vannak, napra pontosan. Ez lett volna a sötét első térképe.",
            "> naplo\nMarta ment el először, békésen. Befejeztem a térképet kettőnk helyett. Most a tiéd; a "
            "következő hajó, amelyik erre jár, már nem vakon repül. Ez volt az egész lényege."]}},
    "terminal_56": {
        "en": {"title": "CABIN LULLABY", "subtitle": "family cabin, beacon looping a recording", "pages": [
            "> recording\n(a child's voice) Hello ship! This is Pip. Mum says I should record a message for whoever "
            "finds us, so: hello. We have a game where we count stars. I got to nine thousand.",
            "> log\nPip is asleep. The children's ark made it through the gate; we saw its engines from here. "
            "Three hundred kids, going to a green world. We stayed so the cabin's spare air could go with them.",
            "> log\nWe are not sad. Tell anyone at Proxima that the Liu family sends their love, and that Pip "
            "counted to nine thousand and four."]},
        "hu": {"title": "ALTATÓ KABIN", "subtitle": "családi kabin, a jeladó felvételt ismétel", "pages": [
            "> felvetel\n(gyerekhang) Szia, hajó! Itt Pip. Anya szerint mondjak üzenetet annak, aki megtalál "
            "minket, szóval: szia. Van egy játékunk, csillagokat számolunk. Kilencezerig jutottam.",
            "> naplo\nPip alszik. A gyerekek bárkája átjutott a kapun; innen láttuk a hajtóműveit. Háromszáz "
            "gyerek, úton egy zöld világ felé. Mi maradtunk, hogy a kabin tartaléklevegője velük mehessen.",
            "> naplo\nNem vagyunk szomorúak. Mondd meg bárkinek a Proximán, hogy a Liu család szeretettel üdvözli "
            "őket, és hogy Pip kilencezer-négyig számolt."]}},
    "terminal_57": {
        "en": {"title": "CABIN HALCYON", "subtitle": "maintenance cabin, beacon on low power", "pages": [
            "> log\nI was fixing the relay at the edge of the belt when the Fall came. The relay still works. I "
            "made sure of that before anything else.",
            "> log\nThe relay talks to the cabin. Every week it says the same thing: somewhere out there a few "
            "stations are still answering. Mars. A camp on Earth. Not many, but not none.",
            "> log\nSo it was worth it. If you are out here, you are proof. Keep the relays running, keep "
            "answering. The locker has the spares I did not get to use."]},
        "hu": {"title": "HALCYON KABIN", "subtitle": "karbantartó kabin, jeladó takarékon", "pages": [
            "> naplo\nAz öv szélén a relét javítottam, amikor jött a Bukás. A relé még működik. Mindenekelőtt erről "
            "gondoskodtam.",
            "> naplo\nA relé beszél a kabinnal. Minden héten ugyanazt mondja: odakint néhány állomás még válaszol. "
            "A Mars. Egy tábor a Földön. Nem sok, de nem is semmi.",
            "> naplo\nSzóval megérte. Ha idekint vagy, te vagy a bizonyíték. Tartsd üzemben a reléket, válaszolj. "
            "A szekrényben ott vannak a tartalékalkatrészek, amiket nem volt időm felhasználni."]}},
    "terminal_58": {
        "en": {"title": "CABIN WAYFARER", "subtitle": "courier cabin, beacon and letters", "pages": [
            "> log\nCourier run, Earth orbit to the outer stations. Forty-one letters aboard when the drive "
            "failed. I could not deliver them. I read none of them; that is the courier's oath.",
            "> log\nI have copied every letter into the cabin's memory, with the addresses. Some of those people "
            "may still be out there. Some letters are just to the future, to whoever.",
            "> log\nThe last one is mine, to you: thank you for stopping. Nobody stops for a beacon unless they "
            "still believe in something. Carry the letters on. Courier's oath."]},
        "hu": {"title": "WAYFARER KABIN", "subtitle": "futárkabin, jeladó és levelek", "pages": [
            "> naplo\nFutárút a földi pályáról a külső állomásokra. Negyvenegy levél volt a fedélzeten, amikor a "
            "hajtómű felmondta. Nem tudtam kézbesíteni őket. Egyet sem olvastam el; ez a futáresküje.",
            "> naplo\nMinden levelet bemásoltam a kabin memóriájába, a címekkel együtt. Lehet, hogy azok közül "
            "néhányan még élnek odakint. Néhány levél csak a jövőnek szól, bárkinek.",
            "> naplo\nAz utolsó az enyém, neked: köszönöm, hogy megálltál. Senki sem áll meg egy jeladóért, ha "
            "már semmiben sem hisz. Vidd tovább a leveleket. Futáreskü."]}},
}
