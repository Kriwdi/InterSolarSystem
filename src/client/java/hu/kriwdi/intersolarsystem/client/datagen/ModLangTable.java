package hu.kriwdi.intersolarsystem.client.datagen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import hu.kriwdi.intersolarsystem.ship.ShipCommands;
import hu.kriwdi.intersolarsystem.ship.ShipFlightPhase;
import hu.kriwdi.intersolarsystem.ship.ShipHullClass;
import hu.kriwdi.intersolarsystem.ship.ShipIncidentType;
import hu.kriwdi.intersolarsystem.ship.ShipSubsystem;

/**
 * Every translatable string of the mod, one row per key with all three languages side by side. Enum texts are keyed by
 * the enum constant (not by position), and {@link #rows()} fails datagen if an enum value has no text, so adding or
 * reordering enum values cannot pair a key with the wrong text.
 */
public final class ModLangTable {
	public enum Language {
		ENGLISH("en_us"), GERMAN("de_de"), HUNGARIAN("hu_hu");

		private final String code;

		Language(String code) {
			this.code = code;
		}

		public String code() {
			return code;
		}
	}

	public record Row(String key, String en, String de, String hu) {
		public String text(Language language) {
			return switch (language) {
				case ENGLISH -> en;
				case GERMAN -> de;
				case HUNGARIAN -> hu;
			};
		}
	}

	private ModLangTable() {
	}

	private static void add(List<Row> rows, String key, String en, String de, String hu) {
		rows.add(new Row(key, en, de, hu));
	}

	public static List<Row> rows() {
		List<Row> rows = new ArrayList<>();
		add(rows, "block.intersolarsystem.repair_station",
				"Repair Station",
				"Reparaturstation",
				"Javítóállomás");
		add(rows, "block.intersolarsystem.rusted_panel",
				"Rusted Panel",
				"Rostige Platte",
				"Rozsdás panel");
		add(rows, "block.intersolarsystem.ship_hatch",
				"Ship Hatch",
				"Schiffsluke",
				"Hajónyílás");
		add(rows, "command.intersolarsystem.ship.destination",
				"Destination: %s, %s",
				"Ziel: %s, %s",
				"Cél: %s, %s");
		add(rows, "command.intersolarsystem.ship.fly_not_inside",
				"You must be inside the ship to fly it",
				"Du musst im Schiff sein, um es zu fliegen",
				"A hajó belsejében kell lenned a repüléshez");
		add(rows, "command.intersolarsystem.ship.fly_not_landed",
				"The ship is not ready to take off",
				"Das Schiff ist nicht startbereit",
				"A hajó nem áll készen a felszállásra");
		add(rows, "command.intersolarsystem.ship.fly_out_of_border",
				"That destination is outside the world border",
				"Dieses Ziel liegt außerhalb der Weltgrenze",
				"Ez a cél a világhatáron kívül van");
		add(rows, "command.intersolarsystem.ship.fly_started",
				"Takeoff sequence started. Destination: %s, %s",
				"Startsequenz eingeleitet. Ziel: %s, %s",
				"A felszállási sorozat elindult. Cél: %s, %s");
		add(rows, "command.intersolarsystem.ship.fly_too_damaged",
				"The engine or the landing gear is too damaged to take off (below 20%%)",
				"Das Triebwerk oder das Landegestell ist zu stark beschädigt für den Start (unter 20 %%)",
				"A hajtómű vagy a leszállóegység túl sérült a felszálláshoz (20%% alatt)");
		add(rows, "command.intersolarsystem.ship.incident_line",
				"Incident: %s, %s (%s left)",
				"Störung: %s, %s (noch %s)",
				"Incidens: %s, %s (még %s)");
		add(rows, "command.intersolarsystem.ship.info",
				"Hull: %s",
				"Rumpf: %s",
				"Hajótest: %s");
		add(rows, "command.intersolarsystem.ship.phase",
				"Phase: %s",
				"Phase: %s",
				"Fázis: %s");
		add(rows, "command.intersolarsystem.ship.phase_remaining",
				"Time left: %s",
				"Verbleibende Zeit: %s",
				"Hátralévő idő: %s");
		add(rows, "command.intersolarsystem.ship.read_only",
				"Ship data was saved by a newer version and is read-only",
				"Die Schiffsdaten stammen von einer neueren Version und sind schreibgeschützt",
				"A hajó adatait egy újabb verzió mentette, ezért csak olvashatók");
		add(rows, "command.intersolarsystem.ship.set",
				"Set %s to %s%%",
				"%s auf %s%% gesetzt",
				"%s beállítva: %s%%");
		add(rows, "command.intersolarsystem.ship.subsystem_line",
				"%s: %s%%",
				"%s: %s%%",
				"%s: %s%%");
		add(rows, "command.intersolarsystem.ship.unknown_subsystem",
				"Unknown subsystem: %s",
				"Unbekanntes Subsystem: %s",
				"Ismeretlen alrendszer: %s");
		add(rows, "item.intersolarsystem.repair_kit",
				"Repair Kit",
				"Reparaturset",
				"Javítókészlet");
		add(rows, "item.intersolarsystem.scrap_sensor",
				"Scrap Sensor",
				"Schrottsensor",
				"Roncsérzékelő");
		add(rows, "message.intersolarsystem.ship.alert_line",
				"%s: %s (%s)",
				"%s: %s (%s)",
				"%s: %s (%s)");
		add(rows, "message.intersolarsystem.ship.boarded",
				"You board the ship",
				"Du betrittst das Schiff",
				"Beszállsz a hajóba");
		add(rows, "message.intersolarsystem.ship.busy",
				"The ship is away or busy",
				"Das Schiff ist abwesend oder beschäftigt",
				"A hajó távol van vagy foglalt");
		add(rows, "message.intersolarsystem.ship.cannot_leave",
				"You cannot leave the ship right now",
				"Du kannst das Schiff gerade nicht verlassen",
				"Most nem tudsz kiszállni a hajóból");
		add(rows, "message.intersolarsystem.ship.countdown.flight",
				"Arrival in %s",
				"Ankunft in %s",
				"Érkezés: %s");
		add(rows, "message.intersolarsystem.ship.countdown.landing",
				"Landing in %s",
				"Landung in %s",
				"Leszállás: %s");
		add(rows, "message.intersolarsystem.ship.countdown.takeoff",
				"Takeoff in %s",
				"Start in %s",
				"Felszállás: %s");
		add(rows, "message.intersolarsystem.ship.exit_fallback",
				"The landing site is gone; you were put at the world spawn",
				"Der Landeplatz existiert nicht mehr; du wurdest zum Weltspawn gesetzt",
				"A leszállóhely megszűnt; a világ spawnjára kerültél");
		add(rows, "message.intersolarsystem.ship.exited",
				"You leave the ship",
				"Du verlässt das Schiff",
				"Kiszállsz a hajóból");
		add(rows, "message.intersolarsystem.ship.incident",
				"ALERT: %s in %s! Fix it with a repair kit at the repair station",
				"ALARM: %s bei %s! Mit einem Reparaturset an der Reparaturstation beheben",
				"RIASZTÁS: %s itt: %s! Javítsd javítókészlettel a javítóállomáson");
		add(rows, "message.intersolarsystem.ship.incident_expired",
				"The %s failure damaged %s",
				"Der Ausfall (%s) hat %s beschädigt",
				"A(z) %s hiba megrongálta ezt: %s");
		add(rows, "message.intersolarsystem.ship.interior_missing",
				"The ship interior is not available",
				"Das Schiffsinnere ist nicht verfügbar",
				"A hajó belső tere nem érhető el");
		add(rows, "message.intersolarsystem.ship.landed",
				"The ship has landed at %s, %s",
				"Das Schiff ist bei %s, %s gelandet",
				"A hajó leszállt itt: %s, %s");
		add(rows, "message.intersolarsystem.ship.landed_spawn",
				"No dry landing site nearby; the ship landed near the world spawn at %s, %s",
				"Kein trockener Landeplatz in der Nähe; das Schiff landete nahe dem Weltspawn bei %s, %s",
				"Nincs száraz leszállóhely a közelben; a hajó a világ spawnja közelében szállt le: %s, %s");
		add(rows, "message.intersolarsystem.ship.not_connected",
				"This hatch is not connected to the ship",
				"Diese Luke ist nicht mit dem Schiff verbunden",
				"Ez a nyílás nincs a hajóhoz kötve");
		add(rows, "message.intersolarsystem.ship.redocked",
				"The ship docks at this hatch",
				"Das Schiff dockt an dieser Luke an",
				"A hajó ehhez a nyíláshoz dokkol");
		add(rows, "message.intersolarsystem.ship.repair_incident",
				"You fixed the %s on %s",
				"Du hast %s bei %s behoben",
				"Kijavítottad: %s itt: %s");
		add(rows, "message.intersolarsystem.ship.repair_nothing",
				"Nothing needs repair",
				"Nichts muss repariert werden",
				"Nincs mit javítani");
		add(rows, "message.intersolarsystem.ship.repair_subsystem",
				"%s restored by %s%%",
				"%s um %s%% wiederhergestellt",
				"%s helyreállítva: %s%%");
		add(rows, "message.intersolarsystem.ship.station_needs_kit",
				"Use a repair kit here. Worst subsystem: %s",
				"Benutze hier ein Reparaturset. Schlechtestes Subsystem: %s",
				"Használj itt javítókészletet. Legrosszabb alrendszer: %s");
		add(rows, ShipCommands.hullKey(ShipHullClass.CARGO_MINER),
				"Cargo/Mining Ship",
				"Fracht-/Bergbauschiff",
				"Teher-/bányászhajó");
		add(rows, ShipCommands.hullKey(ShipHullClass.MOTHERSHIP),
				"Mothership",
				"Mutterschiff",
				"Anyahajó");
		add(rows, ShipCommands.hullKey(ShipHullClass.RESCUE_CAPSULE),
				"Rescue Capsule",
				"Rettungskapsel",
				"Mentőkapszula");
		add(rows, ShipCommands.hullKey(ShipHullClass.RESEARCH_VESSEL),
				"Research Vessel",
				"Forschungsschiff",
				"Kutatóhajó");
		add(rows, ShipCommands.hullKey(ShipHullClass.SCOUT),
				"Scout",
				"Aufklärer",
				"Felderítő");
		add(rows, ShipCommands.incidentKey(ShipIncidentType.FIRE),
				"Fire",
				"Feuer",
				"Tűz");
		add(rows, ShipCommands.incidentKey(ShipIncidentType.LEAK),
				"Leak",
				"Leck",
				"Szivárgás");
		add(rows, ShipCommands.incidentKey(ShipIncidentType.OVERHEAT),
				"Overheating",
				"Überhitzung",
				"Túlmelegedés");
		add(rows, ShipCommands.incidentKey(ShipIncidentType.PRESSURE_LOSS),
				"Pressure loss",
				"Druckverlust",
				"Nyomásvesztés");
		add(rows, ShipCommands.incidentKey(ShipIncidentType.SHORT_CIRCUIT),
				"Short circuit",
				"Kurzschluss",
				"Rövidzárlat");
		add(rows, ShipCommands.phaseKey(ShipFlightPhase.FLIGHT),
				"In flight",
				"Im Flug",
				"Repülés");
		add(rows, ShipCommands.phaseKey(ShipFlightPhase.LANDED),
				"Landed",
				"Gelandet",
				"Leszállva");
		add(rows, ShipCommands.phaseKey(ShipFlightPhase.LANDING),
				"Landing",
				"Landet",
				"Leszállás");
		add(rows, ShipCommands.phaseKey(ShipFlightPhase.TAKEOFF),
				"Taking off",
				"Startet",
				"Felszállás");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.CARGO),
				"Cargo Hold",
				"Laderaum",
				"Raktér");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.ENGINE),
				"Engine",
				"Antrieb",
				"Hajtómű");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.FUEL_ENERGY),
				"Fuel & Energy",
				"Treibstoff & Energie",
				"Üzemanyag és energia");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.HULL_ARMOR),
				"Hull Armor",
				"Rumpfpanzerung",
				"Burkolat és páncél");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.LANDING_LAUNCH),
				"Landing & Launch",
				"Landung & Start",
				"Leszálló- és kilövőegység");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.LIFE_SUPPORT),
				"Life Support",
				"Lebenserhaltung",
				"Életfenntartás");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.NAVIGATION_COMMS),
				"Navigation & Comms",
				"Navigation & Kommunikation",
				"Navigáció és kommunikáció");
		add(rows, ShipCommands.subsystemKey(ShipSubsystem.STABILIZER),
				"Stabilizer",
				"Stabilisator",
				"Stabilizáló egység");
		add(rows, "message.intersolarsystem.ship.station_needs_kit_incident",
				"Use a repair kit here. Urgent: %s in %s",
				"Benutze hier ein Reparaturset. Dringend: %s bei %s",
				"Használj itt javítókészletet. Sürgős: %s itt: %s");
		add(rows, "message.intersolarsystem.ship.station_outside",
				"The repair station only works aboard the ship or the mothership",
				"Die Reparaturstation funktioniert nur im Schiff oder im Mutterschiff",
				"A javítóállomás csak a hajón vagy az anyahajón működik");
		add(rows, "block.intersolarsystem.diagnostic_console",
				"Diagnostic Console",
				"Diagnosekonsole",
				"Diagnosztikai konzol");
		add(rows, "item.intersolarsystem.scrap_metal",
				"Scrap Metal",
				"Altmetall",
				"Fémhulladék");
		add(rows, "item.intersolarsystem.salvaged_wiring",
				"Salvaged Wiring",
				"Geborgene Verkabelung",
				"Kimentett vezeték");
		add(rows, "item.intersolarsystem.salvaged_circuit",
				"Salvaged Circuit",
				"Geborgener Schaltkreis",
				"Kimentett áramkör");
		add(rows, "message.intersolarsystem.ship.repair_fault",
				"You fixed the hidden fault in %s",
				"Du hast den versteckten Fehler in %s behoben",
				"Kijavítottad a rejtett hibát: %s");
		add(rows, "message.intersolarsystem.ship.station_needs_kit_fault",
				"Use a repair kit here. Known hidden fault: %s",
				"Benutze hier ein Reparaturset. Bekannter versteckter Fehler: %s",
				"Használj itt javítókészletet. Ismert rejtett hiba: %s");
		add(rows, "message.intersolarsystem.ship.scan_cooldown",
				"The diagnostic scan is still recalibrating (%s)",
				"Der Diagnosescan kalibriert sich noch (%s)",
				"A diagnosztika még kalibrál (%s)");
		add(rows, "message.intersolarsystem.ship.scan_done",
				"Scan complete: %s known hidden fault(s), %s new",
				"Scan abgeschlossen: %s bekannte versteckte Fehler, %s neu",
				"Vizsgálat kész: %s ismert rejtett hiba, ebből %s új");
		add(rows, "message.intersolarsystem.ship.scan_fault_line",
				" - hidden fault: %s",
				" - versteckter Fehler: %s",
				" - rejtett hiba: %s");
		add(rows, "message.intersolarsystem.ship.scan_risk",
				"Estimated takeoff risk: %s%% (only what the scan could see)",
				"Geschätztes Startrisiko: %s%% (nur was der Scan sehen konnte)",
				"Becsült felszállási kockázat: %s%% (csak amit a vizsgálat látott)");
		add(rows, "message.intersolarsystem.ship.test_confirm",
				"Test hop: sneak and use the console again within 5 seconds to confirm",
				"Testsprung: zum Bestätigen innerhalb von 5 Sekunden erneut schleichend benutzen",
				"Tesztfelszállás: a megerősítéshez 5 másodpercen belül guggolva használd újra a konzolt");
		add(rows, "message.intersolarsystem.ship.test_started",
				"Test hop started: the ship lifts off and lands back here",
				"Testsprung gestartet: das Schiff hebt ab und landet wieder hier",
				"Tesztfelszállás indul: a hajó felemelkedik, majd ugyanide száll vissza");
		add(rows, "message.intersolarsystem.ship.test_found",
				"Test hop: %s hidden fault(s) broke out, %s of them unknown before",
				"Testsprung: %s versteckte Fehler sind aufgetreten, %s davon waren unbekannt",
				"Tesztfelszállás: %s rejtett hiba jött elő, ebből %s eddig ismeretlen volt");
		add(rows, "message.intersolarsystem.ship.test_clean",
				"Test hop: no hidden faults found",
				"Testsprung: keine versteckten Fehler gefunden",
				"Tesztfelszállás: nem jött elő rejtett hiba");
		add(rows, "message.intersolarsystem.ship.takeoff_failed",
				"TAKEOFF FAILED! An explosion at the launch site, the ship is badly damaged",
				"START FEHLGESCHLAGEN! Eine Explosion am Startplatz, das Schiff ist schwer beschädigt",
				"SIKERTELEN FELSZÁLLÁS! Robbanás a kilövőhelyen, a hajó súlyosan megsérült");
		add(rows, "screen.intersolarsystem.wiring.title",
				"Short Circuit: Rewire the Panel",
				"Kurzschluss: Verkabelung erneuern",
				"Rövidzárlat: vezetékezd újra a panelt");
		add(rows, "screen.intersolarsystem.wiring.hint",
				"Click a wire on the left, then the same colour on the right",
				"Klicke links ein Kabel, dann rechts die gleiche Farbe",
				"Kattints egy bal oldali vezetékre, majd jobbra az azonos színűre");
		add(rows, "message.intersolarsystem.ship.board_expired",
				"The repair board is no longer valid",
				"Die Reparaturtafel ist nicht mehr gültig",
				"A javítópanel már nem érvényes");
		add(rows, "message.intersolarsystem.ship.board_no_kit",
				"Hold the repair kit in your main hand while repairing",
				"Halte beim Reparieren das Reparaturset in der Haupthand",
				"Javítás közben tartsd a javítókészletet a fő kezedben");
		add(rows, "message.intersolarsystem.ship.board_failed.wiring",
				"Sparks fly! Wrong wiring damaged %s by %s%%",
				"Funken sprühen! Falsche Verkabelung hat %s um %s%% beschädigt",
				"Szikrák! A rossz bekötés megrongálta ezt: %s (−%s%%)");
		add(rows, "message.intersolarsystem.ship.board_failed.valve",
				"The valve slipped and the temperature spiked: %s lost %s%%",
				"Das Ventil rutschte ab, die Temperatur schoss hoch: %s verlor %s%%",
				"Megcsúszott a szelep, felszökött a hő: %s −%s%%");
		add(rows, "message.intersolarsystem.ship.board_failed.pressure",
				"The pressure surged through the seals: %s lost %s%%",
				"Der Druck schlug durch die Dichtungen: %s verlor %s%%",
				"A nyomás áttörte a tömítéseket: %s −%s%%");
		add(rows, "screen.intersolarsystem.valve.title",
				"Overheating: Close the Cooling Valve",
				"Überhitzung: Kühlventil schließen",
				"Túlmelegedés: zárd el a hűtőszelepet");
		add(rows, "screen.intersolarsystem.valve.hint",
				"Close the valve while the needle is in the green band (space)",
				"Schließe das Ventil, wenn die Nadel im grünen Bereich ist (Leertaste)",
				"Zárd el, amikor a mutató a zöld sávban van (szóköz)");
		add(rows, "screen.intersolarsystem.valve.close",
				"CLOSE VALVE",
				"VENTIL ZU",
				"SZELEP ZÁR");
		add(rows, "screen.intersolarsystem.pressure.title",
				"Pressure Loss: Equalise the Tanks",
				"Druckverlust: Tanks ausgleichen",
				"Nyomásvesztés: egyenlítsd ki a tartályokat");
		add(rows, "screen.intersolarsystem.pressure.hint",
				"Use the valves to bring every tank to the yellow line",
				"Bringe mit den Ventilen jeden Tank auf die gelbe Linie",
				"A szelepekkel hozz minden tartályt a sárga vonalig");
		add(rows, "screen.intersolarsystem.pressure.moves",
				"Valve operations left: %s",
				"Verbleibende Ventilbetätigungen: %s",
				"Hátralévő szelepműveletek: %s");
		add(rows, "item.intersolarsystem.multitool",
				"Multitool",
				"Multiwerkzeug",
				"Multiszerszám");
		add(rows, "block.intersolarsystem.navigation_console",
				"Navigation Console",
				"Navigationskonsole",
				"Navigációs konzol");
		add(rows, "body.intersolarsystem.earth",
				"Earth",
				"Erde",
				"Föld");
		add(rows, "body.intersolarsystem.moon",
				"Moon",
				"Mond",
				"Hold");
		add(rows, "body.intersolarsystem.venus",
				"Venus",
				"Venus",
				"Vénusz");
		add(rows, "body.intersolarsystem.mercury",
				"Mercury",
				"Merkur",
				"Merkúr");
		add(rows, "body.intersolarsystem.mars",
				"Mars",
				"Mars",
				"Mars");
		add(rows, "body.intersolarsystem.ceres",
				"Ceres",
				"Ceres",
				"Ceres");
		add(rows, "body.intersolarsystem.jupiter",
				"Jupiter",
				"Jupiter",
				"Jupiter");
		add(rows, "body.intersolarsystem.saturn",
				"Saturn",
				"Saturn",
				"Szaturnusz");
		add(rows, "body.intersolarsystem.uranus",
				"Uranus",
				"Uranus",
				"Uránusz");
		add(rows, "body.intersolarsystem.neptune",
				"Neptune",
				"Neptun",
				"Neptunusz");
		add(rows, "screen.intersolarsystem.nav.title",
				"Navigation: Star Chart",
				"Navigation: Sternkarte",
				"Navigáció: csillagtérkép");
		add(rows, "screen.intersolarsystem.nav.engine",
				"Engine tier %s (x%s speed)",
				"Antriebsstufe %s (x%s Tempo)",
				"Hajtómű %s. szint (x%s sebesség)");
		add(rows, "screen.intersolarsystem.nav.status.surface",
				"home",
				"Heimat",
				"otthon");
		add(rows, "screen.intersolarsystem.nav.status.flyby",
				"flyby loop",
				"Vorbeiflug",
				"megkerülés");
		add(rows, "screen.intersolarsystem.nav.status.locked",
				"out of reach",
				"unerreichbar",
				"elérhetetlen");
		add(rows, "screen.intersolarsystem.nav.surface_hint",
				"Surface flights on Earth: /iss ship fly <x> <z>",
				"Flüge auf der Erde: /iss ship fly <x> <z>",
				"Repülés a Földön: /iss ship fly <x> <z>");
		add(rows, "screen.intersolarsystem.nav.window_open",
				"Launch window: open",
				"Startfenster: offen",
				"Indulási ablak: nyitva");
		add(rows, "screen.intersolarsystem.nav.window_next",
				"Launch window: +%s%% travel time now, best in %s",
				"Startfenster: jetzt +%s%% Reisezeit, am besten in %s",
				"Indulási ablak: most +%s%% út, a legjobb %s múlva");
		add(rows, "screen.intersolarsystem.nav.flyby",
				"Free-return loop and back home: %s",
				"Rundflug mit freier Rückkehr bis nach Hause: %s",
				"Megkerülés szabad visszatérési pályán, haza: %s");
		add(rows, "screen.intersolarsystem.nav.locked",
				"No landing data yet: the ship cannot go there",
				"Noch keine Landedaten: das Schiff kann nicht dorthin",
				"Még nincs leszállási adat: a hajó nem mehet oda");
		add(rows, "screen.intersolarsystem.nav.locked_assist",
				"No landing data yet (route via a %s swing-by)",
				"Noch keine Landedaten (Route über Swing-by an %s)",
				"Még nincs leszállási adat (útvonal: hintamanőver ennél: %s)");
		add(rows, "screen.intersolarsystem.nav.launch",
				"LAUNCH",
				"START",
				"INDÍTÁS");
		add(rows, "message.intersolarsystem.nav.unreachable",
				"That destination is out of reach",
				"Dieses Ziel ist unerreichbar",
				"Ez a cél elérhetetlen");
		add(rows, "message.intersolarsystem.nav.launch",
				"Course set: %s. Journey time %s. Takeoff sequence started",
				"Kurs gesetzt: %s. Reisezeit %s. Startsequenz eingeleitet",
				"Irány beállítva: %s. Az út hossza %s. A felszállási sorozat elindult");
		add(rows, "command.intersolarsystem.ship.engine",
				"Engine set to tier %s (x%s speed)",
				"Antrieb auf Stufe %s gesetzt (x%s Tempo)",
				"Hajtómű beállítva: %s. szint (x%s sebesség)");
		add(rows, "command.intersolarsystem.ship.engine_line",
				"Engine: tier %s (x%s speed)",
				"Antrieb: Stufe %s (x%s Tempo)",
				"Hajtómű: %s. szint (x%s sebesség)");
		add(rows, "command.intersolarsystem.ship.journey",
				"Journey: loop around %s",
				"Reise: Rundflug um %s",
				"Út: %s megkerülése");
		add(rows, "message.intersolarsystem.travel.meteor_warning",
				"PROXIMITY ALERT: meteor shower ahead! Pilot: steer through it from the pilot's seat (W/A/S/D). No pilot? Engage the autopilot at the navigation console",
				"ANNÄHERUNGSALARM: Meteoritenschauer voraus! Pilot: vom Pilotensitz aus hindurchsteuern (W/A/S/D). Kein Pilot? Autopilot an der Navigationskonsole einschalten",
				"KÖZELSÉGI RIASZTÁS: meteorraj előttünk! Pilóta: a pilótaülésből kormányozz át rajta (W/A/S/D). Nincs pilóta? Kapcsold be a robotpilótát a navigációs konzolnál");
		add(rows, "message.intersolarsystem.travel.evading",
				"%s fires the thrusters: evasive course",
				"%s zündet die Triebwerke: Ausweichkurs",
				"%s begyújtja a manőverhajtóműveket: kitérő pálya");
		add(rows, "message.intersolarsystem.travel.meteor_evaded",
				"The meteor shower passes harmlessly behind the ship",
				"Der Meteoritenschauer zieht harmlos hinter dem Schiff vorbei",
				"A meteorraj ártalmatlanul elhalad a hajó mögött");
		add(rows, "message.intersolarsystem.travel.meteor_hit",
				"Impacts on the hull! The hull and the sensors are damaged",
				"Einschläge am Rumpf! Rumpf und Sensoren sind beschädigt",
				"Becsapódások a hajótesten! A burkolat és az érzékelők megsérültek");
		add(rows, "message.intersolarsystem.travel.solar_flare",
				"Solar flare! Radiation surges through the electronics and life support",
				"Sonneneruption! Strahlung jagt durch Elektronik und Lebenserhaltung",
				"Napkitörés! Sugárzás söpör végig az elektronikán és az életfenntartáson");
		add(rows, "message.intersolarsystem.travel.wreck",
				"A drifting wreck within reach: salvage tumbles in through the airlock",
				"Ein treibendes Wrack in Reichweite: Bergegut poltert durch die Luftschleuse",
				"Sodródó roncs a közelben: kimentett alkatrészek bukdácsolnak be a zsilipen");
		add(rows, "message.intersolarsystem.travel.signal",
				"Signal received: \"%s\"",
				"Signal empfangen: „%s“",
				"Jel érkezett: „%s”");
		add(rows, "message.intersolarsystem.travel.signal.0",
				"...Ark-3 to any station. Proxima burn complete. Crew in cold sleep. We will call when we wake...",
				"...Arche-3 an alle Stationen. Proxima-Zündung beendet. Crew im Kälteschlaf. Wir melden uns, wenn wir aufwachen...",
				"...Bárka-3 minden állomásnak. Proxima-gyorsítás kész. A legénység hibernálva. Jelentkezünk, ha felébredtünk...");
		add(rows, "message.intersolarsystem.travel.signal.1",
				"...the seed vaults are sealed. If anyone hears this, the codes are in the Svalbard log...",
				"...die Saatgutbunker sind versiegelt. Wer das hört: die Codes stehen im Svalbard-Logbuch...",
				"...a magbankok lezárva. Ha valaki hallja: a kódok a svalbardi naplóban vannak...");
		add(rows, "message.intersolarsystem.travel.signal.2",
				"...it is not the dust. Repeat, it is not the dust. Do not open the...",
				"...es ist nicht der Staub. Wiederhole, es ist nicht der Staub. Öffnet nicht die...",
				"...nem a por az oka. Ismétlem, nem a por. Ne nyissátok ki a...");
		add(rows, "message.intersolarsystem.travel.signal.3",
				"...Lunar Base Tranquility, day 412. Hydroponics failing. Three of us left...",
				"...Mondbasis Tranquility, Tag 412. Hydrokultur fällt aus. Wir sind noch drei...",
				"...Tranquility holdbázis, 412. nap. A hidrokultúra leáll. Hárman maradtunk...");
		add(rows, "message.intersolarsystem.travel.signal.4",
				"...a carrier tone from beyond Neptune, repeating every 4.2 hours. It is not ours...",
				"...ein Trägerton von jenseits des Neptun, alle 4,2 Stunden. Er ist nicht von uns...",
				"...vivőhang a Neptunuszon túlról, 4,2 óránként ismétlődik. Nem a miénk...");
		add(rows, "message.intersolarsystem.travel.signal.5",
				"...to whoever kept the lights on down there: thank you. Ark-1 is leaving orbit...",
				"...an alle, die dort unten das Licht anließen: danke. Arche-1 verlässt den Orbit...",
				"...annak, aki odalent égve hagyta a lámpákat: köszönjük. A Bárka-1 elhagyja a pályát...");
		add(rows, "message.intersolarsystem.travel.signal.6",
				"...Proxima b, twilight belt. Water confirmed. Air... we are not sure about the air...",
				"...Proxima b, Dämmerungsgürtel. Wasser bestätigt. Luft... bei der Luft sind wir unsicher...",
				"...Proxima b, szürkületi sáv. Víz megerősítve. A levegő... a levegőben nem vagyunk biztosak...");
		add(rows, "message.intersolarsystem.travel.signal.7",
				"...this is an automated beacon. The station is empty. Take what you need...",
				"...dies ist ein automatisches Leuchtfeuer. Die Station ist leer. Nehmt, was ihr braucht...",
				"...ez egy automata jeladó. Az állomás üres. Vigyétek, amire szükségetek van...");
		add(rows, "body.intersolarsystem.earth_orbit",
				"Earth Orbit (ISS)",
				"Erdumlaufbahn (ISS)",
				"Föld körüli pálya (ISS)");
		add(rows, "screen.intersolarsystem.nav.status.orbit",
				"dock at ISS",
				"ISS-Andockung",
				"dokkolás az ISS-en");
		add(rows, "screen.intersolarsystem.nav.to_orbit",
				"Climb to orbit and dock at the ISS: %s",
				"Aufstieg in den Orbit und Andocken an der ISS: %s",
				"Felszállás pályára és dokkolás az ISS-en: %s");
		add(rows, "screen.intersolarsystem.nav.in_orbit",
				"The ship is docked at the ISS (%s from the surface)",
				"Das Schiff ist an der ISS angedockt (%s von der Oberfläche)",
				"A hajó az ISS-en dokkol (%s a felszíntől)");
		add(rows, "message.intersolarsystem.orbit.docked",
				"Docking complete. Welcome aboard what is left of the ISS. Suit up before you open the hatch",
				"Andocken abgeschlossen. Willkommen auf dem, was von der ISS übrig ist. Raumanzug anlegen, bevor du die Luke öffnest",
				"Dokkolás kész. Üdv azon, ami az ISS-ből megmaradt. Vedd fel az űrruhát, mielőtt kinyitod a zsilipet");
		add(rows, "hud.intersolarsystem.vacuum",
				"VACUUM - NO SUIT SEAL",
				"VAKUUM - ANZUG NICHT DICHT",
				"VÁKUUM - NINCS ZÁRT RUHA");
		add(rows, "item.intersolarsystem.space_helmet",
				"Space Helmet",
				"Raumhelm",
				"Űrsisak");
		add(rows, "item.intersolarsystem.space_suit",
				"Space Suit (Oxygen Tank)",
				"Raumanzug (Sauerstofftank)",
				"Űrruha (oxigéntartály)");
		add(rows, "item.intersolarsystem.space_pants",
				"Space Suit Trousers",
				"Raumanzughose",
				"Űrruha-nadrág");
		add(rows, "item.intersolarsystem.space_boots",
				"Space Boots",
				"Raumstiefel",
				"Űrcsizma");
		add(rows, "block.intersolarsystem.station_hull",
				"Station Hull Panel",
				"Stationsrumpfplatte",
				"Állomás burkolatpanel");
		add(rows, "block.intersolarsystem.station_foil",
				"Insulated Hull (Gold Foil)",
				"Isolierter Rumpf (Goldfolie)",
				"Szigetelt burkolat (aranyfólia)");
		add(rows, "block.intersolarsystem.station_window",
				"Station Window",
				"Stationsfenster",
				"Állomásablak");
		add(rows, "block.intersolarsystem.station_light",
				"Station Light Panel",
				"Stationsleuchtpaneel",
				"Állomás fénypanel");
		add(rows, "block.intersolarsystem.truss",
				"Station Truss",
				"Stationsgitterträger",
				"Rácsos főtartó");
		add(rows, "block.intersolarsystem.solar_panel",
				"Solar Array Cell",
				"Solarzellenfeld",
				"Napelemcella");
		add(rows, "screen.intersolarsystem.nav.deorbit",
				"Back down to Earth, to the last landing site: %s",
				"Zurück zur Erde, zum letzten Landeplatz: %s",
				"Vissza a Földre, az utolsó leszállóhelyre: %s");
		add(rows, "screen.intersolarsystem.nav.status.landing",
				"landing",
				"Landung",
				"leszállás");
		add(rows, "screen.intersolarsystem.nav.landing",
				"Land on the %s near Tranquility Base: %s",
				"Landung auf dem %s bei der Tranquility-Basis: %s",
				"Leszállás itt: %s, a Tranquility bázis mellett: %s");
		add(rows, "screen.intersolarsystem.nav.landed_here",
				"The ship stands on the %s (%s to here)",
				"Das Schiff steht auf dem %s (%s bis hierher)",
				"A hajó itt áll: %s (%s ide)");
		add(rows, "message.intersolarsystem.moon.landed",
				"Touchdown on the Moon, Sea of Tranquility. Apollo 11 is just to the west. Suit up: there is no air out there",
				"Aufsetzen auf dem Mond, Meer der Ruhe. Apollo 11 liegt westlich. Raumanzug anlegen: draußen gibt es keine Luft",
				"Leszállás a Holdon, a Nyugalom tengerén. Az Apollo 11 nyugatra van. Vedd fel a ruhát: odakint nincs levegő");
		add(rows, "block.intersolarsystem.lunar_rock",
				"Lunar Rock (Anorthosite)",
				"Mondgestein (Anorthosit)",
				"Holdkőzet (anortozit)");
		add(rows, "block.intersolarsystem.lunar_regolith",
				"Lunar Regolith",
				"Mondregolith",
				"Holdi regolit");
		add(rows, "block.intersolarsystem.mare_regolith",
				"Mare Regolith",
				"Mare-Regolith",
				"Mare-regolit");
		add(rows, "block.intersolarsystem.fresh_regolith",
				"Fresh Ejecta",
				"Frisches Auswurfmaterial",
				"Friss becsapódási törmelék");
		add(rows, "block.intersolarsystem.mare_basalt",
				"Mare Basalt",
				"Mare-Basalt",
				"Mare-bazalt");
		add(rows, "block.intersolarsystem.helium3_regolith",
				"Helium-3 Rich Regolith",
				"Helium-3-reiches Regolith",
				"Hélium-3-ban gazdag regolit");
		add(rows, "block.intersolarsystem.ilmenite_ore",
				"Ilmenite Ore",
				"Ilmeniterz",
				"Ilmenitérc");
		add(rows, "block.intersolarsystem.lander_engine",
				"Descent Engine Bell",
				"Abstiegstriebwerk",
				"Leszállóhajtómű-fúvóka");
		add(rows, "block.intersolarsystem.lunar_flag",
				"Faded Flag",
				"Verblichene Flagge",
				"Kifakult zászló");
		add(rows, "block.intersolarsystem.rover_wheel",
				"Rover Wheel (Wire Mesh)",
				"Roverrad (Drahtgeflecht)",
				"Holdjáró-kerék (drótháló)");
		add(rows, "block.intersolarsystem.antenna_dish",
				"High-Gain Antenna",
				"Richtantenne",
				"Nagy nyereségű antenna");
		add(rows, "block.intersolarsystem.data_terminal",
				"Data Terminal",
				"Datenterminal",
				"Adatterminál");
		add(rows, "lore.intersolarsystem.terminal.header",
				"[Tranquility Base - log %s]",
				"[Tranquility-Basis - Protokoll %s]",
				"[Tranquility bázis - %s. napló]");
		add(rows, "lore.intersolarsystem.terminal.0",
				"Day 1. The last supply flight is down. Twelve of us. The view of Earth is the worst part: it used to be blue.",
				"Tag 1. Der letzte Versorgungsflug ist gelandet. Wir sind zwölf. Der Blick auf die Erde ist das Schlimmste: sie war einmal blau.",
				"1. nap. Leszállt az utolsó ellátmányjárat. Tizenketten vagyunk. A Föld látványa a legrosszabb: valaha kék volt.");
		add(rows, "lore.intersolarsystem.terminal.1",
				"Day 212. The Ark ships need helium-3. We are mining the regolith around the clock. The ilmenite gives us oxygen.",
				"Tag 212. Die Archen brauchen Helium-3. Wir fördern rund um die Uhr Regolith. Das Ilmenit liefert uns Sauerstoff.",
				"212. nap. A Bárkáknak hélium-3 kell. Éjjel-nappal bányásszuk a regolitot. Az ilmenitből nyerjük az oxigént.");
		add(rows, "lore.intersolarsystem.terminal.2",
				"Day 390. Ark-3 left orbit today. There was no seat for us. They said the next ship would come back for the base.",
				"Tag 390. Arche-3 hat heute den Orbit verlassen. Für uns war kein Platz. Sie sagten, das nächste Schiff holt die Basis ab.",
				"390. nap. A Bárka-3 ma elhagyta a pályát. Nekünk nem jutott hely. Azt mondták, a következő hajó visszajön a bázisért.");
		add(rows, "lore.intersolarsystem.terminal.3",
				"Day 412. Hydroponics failing. Three of us left. If you are reading this, the codes for the seed vault are in the Svalbard log. Take the helium. Go.",
				"Tag 412. Hydrokultur fällt aus. Wir sind noch drei. Wer das liest: die Codes für den Saatgutbunker stehen im Svalbard-Logbuch. Nimm das Helium. Flieg.",
				"412. nap. Leáll a hidrokultúra. Hárman maradtunk. Ha ezt olvasod: a magbank kódjai a svalbardi naplóban vannak. Vidd a héliumot. Indulj.");
		add(rows, "itemGroup.intersolarsystem",
				"InterSolarSystem: Materials",
				"InterSolarSystem: Materialien",
				"InterSolarSystem: Anyagok");
		add(rows, "block.intersolarsystem.ash",
				"Ash",
				"Asche",
				"Hamu");
		add(rows, "block.intersolarsystem.cinder_rock",
				"Cinder Rock",
				"Schlackengestein",
				"Salakkő");
		add(rows, "block.intersolarsystem.dried_silt",
				"Dried Silt",
				"Getrockneter Schlick",
				"Kiszáradt iszap");
		add(rows, "block.intersolarsystem.salt_crust",
				"Salt Crust",
				"Salzkruste",
				"Sókéreg");
		add(rows, "block.intersolarsystem.salt_block",
				"Salt Block",
				"Salzblock",
				"Sótömb");
		add(rows, "block.intersolarsystem.lithium_brine_crust",
				"Lithium Brine Crust",
				"Lithiumsole-Kruste",
				"Lítiumos sókéreg");
		add(rows, "block.intersolarsystem.irradiated_soil",
				"Irradiated Soil",
				"Verstrahlte Erde",
				"Sugárfertőzött talaj");
		add(rows, "block.intersolarsystem.trinitite",
				"Trinitite",
				"Trinitit",
				"Trinitit");
		add(rows, "block.intersolarsystem.acidic_mud",
				"Acidic Mud",
				"Saurer Schlamm",
				"Savas iszap");
		add(rows, "block.intersolarsystem.compacted_junk",
				"Compacted Junk",
				"Gepresster Schrott",
				"Préselt hulladék");
		add(rows, "block.intersolarsystem.tar_sand",
				"Tar Sand",
				"Teersand",
				"Kátrányos homok");
		add(rows, "block.intersolarsystem.oil_shale",
				"Oil Shale",
				"Ölschiefer",
				"Olajpala");
		add(rows, "block.intersolarsystem.silica_sand",
				"Silica Sand",
				"Quarzsand",
				"Kvarchomok");
		add(rows, "block.intersolarsystem.petrified_log",
				"Petrified Log",
				"Versteinerter Stamm",
				"Megkövült rönk");
		add(rows, "block.intersolarsystem.petrified_wood",
				"Petrified Wood",
				"Versteinertes Holz",
				"Megkövült fa");
		add(rows, "block.intersolarsystem.dead_log",
				"Dead Log",
				"Toter Stamm",
				"Elhalt rönk");
		add(rows, "block.intersolarsystem.bauxite_ore",
				"Bauxite Ore",
				"Bauxiterz",
				"Bauxitérc");
		add(rows, "block.intersolarsystem.deepslate_bauxite_ore",
				"Deepslate Bauxite Ore",
				"Tiefenschiefer-Bauxiterz",
				"Mélypala bauxitérc");
		add(rows, "block.intersolarsystem.titanium_ore",
				"Titanium Ore",
				"Titanerz",
				"Titánérc");
		add(rows, "block.intersolarsystem.deepslate_titanium_ore",
				"Deepslate Titanium Ore",
				"Tiefenschiefer-Titanerz",
				"Mélypala titánérc");
		add(rows, "block.intersolarsystem.uraninite_ore",
				"Uraninite Ore",
				"Uraniniterz",
				"Uraninitérc");
		add(rows, "block.intersolarsystem.deepslate_uraninite_ore",
				"Deepslate Uraninite Ore",
				"Tiefenschiefer-Uraniniterz",
				"Mélypala uraninitérc");
		add(rows, "block.intersolarsystem.spodumene_ore",
				"Spodumene Ore",
				"Spodumenerz",
				"Spodumenérc");
		add(rows, "block.intersolarsystem.deepslate_spodumene_ore",
				"Deepslate Spodumene Ore",
				"Tiefenschiefer-Spodumenerz",
				"Mélypala spodumenérc");
		add(rows, "block.intersolarsystem.monazite_ore",
				"Monazite Ore",
				"Monaziterz",
				"Monazitérc");
		add(rows, "block.intersolarsystem.deepslate_monazite_ore",
				"Deepslate Monazite Ore",
				"Tiefenschiefer-Monaziterz",
				"Mélypala monazitérc");
		add(rows, "block.intersolarsystem.scrap_pile",
				"Scrap Pile",
				"Schrotthaufen",
				"Fémhulladék-kupac");
		add(rows, "block.intersolarsystem.rubble",
				"Rubble",
				"Trümmer",
				"Törmelék");
		add(rows, "block.intersolarsystem.toxic_barrel",
				"Toxic Waste Barrel",
				"Giftmüllfass",
				"Mérgezőhulladék-hordó");
		add(rows, "block.intersolarsystem.mining_drone",
				"Broken Mining Drone",
				"Defekte Bergbaudrohne",
				"Elromlott bányászdrón");
		add(rows, "block.intersolarsystem.tar_puddle",
				"Tar Puddle",
				"Teerpfütze",
				"Kátránytócsa");
		add(rows, "item.intersolarsystem.raw_bauxite",
				"Raw Bauxite",
				"Rohbauxit",
				"Nyers bauxit");
		add(rows, "item.intersolarsystem.aluminium_ingot",
				"Aluminium Ingot",
				"Aluminiumbarren",
				"Alumíniumrúd");
		add(rows, "item.intersolarsystem.raw_titanium",
				"Raw Titanium",
				"Rohtitan",
				"Nyers titán");
		add(rows, "item.intersolarsystem.titanium_ingot",
				"Titanium Ingot",
				"Titanbarren",
				"Titánrúd");
		add(rows, "item.intersolarsystem.raw_uranium",
				"Raw Uranium",
				"Roh-Uran",
				"Nyers urán");
		add(rows, "item.intersolarsystem.uranium_ingot",
				"Enriched Uranium",
				"Angereichertes Uran",
				"Dúsított urán");
		add(rows, "item.intersolarsystem.lithium_dust",
				"Lithium Dust",
				"Lithiumstaub",
				"Lítiumpor");
		add(rows, "item.intersolarsystem.rare_earth_dust",
				"Rare Earth Dust",
				"Seltenerdstaub",
				"Ritkaföldfém-por");
		add(rows, "item.intersolarsystem.silicon",
				"Silicon Wafer",
				"Siliziumscheibe",
				"Szilíciumlapka");
		add(rows, "item.intersolarsystem.bitumen",
				"Bitumen",
				"Bitumen",
				"Bitumen");
		add(rows, "item.intersolarsystem.titanium_plate",
				"Titanium Plate",
				"Titanplatte",
				"Titánlemez");
		add(rows, "item.intersolarsystem.solar_cell",
				"Solar Cell",
				"Solarzelle",
				"Napelemcella");
		add(rows, "item.intersolarsystem.battery_cell",
				"Battery Cell",
				"Akkuzelle",
				"Akkumulátorcella");
		add(rows, "item.intersolarsystem.rare_earth_magnet",
				"Rare Earth Magnet",
				"Seltenerdmagnet",
				"Ritkaföldfém-mágnes");
		add(rows, "item.intersolarsystem.uranium_fuel_rod",
				"Uranium Fuel Rod",
				"Uran-Brennstab",
				"Urán fűtőelem");
		add(rows, "item.intersolarsystem.ion_drive_kit",
				"Ion Drive Kit",
				"Ionenantrieb-Bausatz",
				"Ionhajtómű-készlet");
		add(rows, "item.intersolarsystem.fusion_drive_kit",
				"Fusion Drive Kit",
				"Fusionsantrieb-Bausatz",
				"Fúziós hajtómű-készlet");
		add(rows, "item.intersolarsystem.titanium_pickaxe",
				"Titanium Pickaxe",
				"Titanspitzhacke",
				"Titán csákány");
		add(rows, "item.intersolarsystem.titanium_axe",
				"Titanium Axe",
				"Titanaxt",
				"Titán fejsze");
		add(rows, "item.intersolarsystem.titanium_shovel",
				"Titanium Shovel",
				"Titanschaufel",
				"Titán ásó");
		add(rows, "item.intersolarsystem.titanium_hoe",
				"Titanium Hoe",
				"Titanhacke",
				"Titán kapa");
		add(rows, "item.intersolarsystem.titanium_sword",
				"Titanium Sword",
				"Titanschwert",
				"Titán kard");
		add(rows, "message.intersolarsystem.engine.installed",
				"Engine upgraded to tier %s (x%s speed).",
				"Antrieb auf Stufe %s aufgerüstet (x%s Geschwindigkeit).",
				"A hajtómű %s. szintre fejlesztve (x%s sebesség).");
		add(rows, "message.intersolarsystem.engine.already",
				"The engine is already tier %s.",
				"Der Antrieb ist bereits Stufe %s.",
				"A hajtómű már %s. szintű.");
		add(rows, "message.intersolarsystem.engine.needs_previous",
				"Install the tier %s engine first.",
				"Zuerst den Antrieb der Stufe %s einbauen.",
				"Előbb a %s. szintű hajtóművet kell beszerelni.");
		add(rows, "message.intersolarsystem.engine.not_landed",
				"The engine can only be swapped while the ship is landed.",
				"Der Antrieb kann nur nach der Landung getauscht werden.",
				"A hajtóművet csak leszállt hajón lehet cserélni.");
		add(rows, "message.intersolarsystem.hazard.acid",
				"The acid burns through your clothes!",
				"Die Säure frisst sich durch die Kleidung!",
				"A sav átmarja a ruhádat!");
		add(rows, "message.intersolarsystem.hazard.radiation",
				"Radiation! Your Geiger counter is screaming.",
				"Strahlung! Der Geigerzähler kreischt.",
				"Sugárzás! A Geiger-számláló vijjog.");
		add(rows, "biome.intersolarsystem.ash_desert",
				"Ash Desert",
				"Aschewüste",
				"Hamusivatag");
		add(rows, "biome.intersolarsystem.dried_seabed",
				"Dried Seabed",
				"Ausgetrockneter Meeresgrund",
				"Kiszáradt tengerfenék");
		add(rows, "biome.intersolarsystem.petrified_forest",
				"Petrified Forest",
				"Versteinerter Wald",
				"Megkövült erdő");
		add(rows, "biome.intersolarsystem.irradiated_crater",
				"Irradiated Crater",
				"Verstrahlter Krater",
				"Sugárzó kráter");
		add(rows, "biome.intersolarsystem.frozen_megalopolis",
				"Frozen Megalopolis",
				"Gefrorene Megastadt",
				"Befagyott megapolisz");
		add(rows, "biome.intersolarsystem.acid_swamp",
				"Acid Swamp",
				"Säuresumpf",
				"Savas mocsár");
		add(rows, "biome.intersolarsystem.junk_mountains",
				"Junk Mountains",
				"Schrottberge",
				"Szeméthegyek");
		add(rows, "biome.intersolarsystem.salt_flats",
				"Salt Flats",
				"Salzwüste",
				"Sósivatag");
		add(rows, "biome.intersolarsystem.deep_canyons",
				"Deep Canyons",
				"Tiefe Schluchten",
				"Mély kanyonok");
		add(rows, "biome.intersolarsystem.oasis",
				"Oasis",
				"Oase",
				"Oázis");
		add(rows, "biome.intersolarsystem.abandoned_farmland",
				"Abandoned Farmland",
				"Verlassenes Ackerland",
				"Elhagyott farmvidék");
		add(rows, "biome.intersolarsystem.oil_field",
				"Oil Field",
				"Ölfeld",
				"Olajmező");
		add(rows, "biome.intersolarsystem.lunar_surface",
				"Lunar Surface",
				"Mondoberfläche",
				"Holdfelszín");
		add(rows, "biome.intersolarsystem.orbital_void",
				"Earth Orbit",
				"Erdumlaufbahn",
				"Föld körüli pálya");
		add(rows, "block.intersolarsystem.ship_plating",
				"Ship Plating",
				"Schiffspanzerung",
				"Hajóburkolat");
		add(rows, "block.intersolarsystem.ship_porthole",
				"Ship Porthole",
				"Bullauge",
				"Hajóablak");
		add(rows, "block.intersolarsystem.ship_thruster",
				"Ship Thruster",
				"Schiffstriebwerk",
				"Hajtóműfúvóka");
		add(rows, "block.intersolarsystem.ship_viewport",
				"Viewport",
				"Sichtfenster",
				"Kilátóablak");
		add(rows, "block.intersolarsystem.dead_planks",
				"Dead Planks",
				"Totholzbretter",
				"Elhalt fa deszka");
		add(rows, "block.intersolarsystem.dead_slab",
				"Dead Slab",
				"Totholzstufe",
				"Elhalt fa lap");
		add(rows, "block.intersolarsystem.dead_stairs",
				"Dead Stairs",
				"Totholztreppe",
				"Elhalt fa lépcső");
		add(rows, "block.intersolarsystem.dead_fence",
				"Dead Fence",
				"Totholzzaun",
				"Elhalt fa kerítés");
		add(rows, "message.intersolarsystem.nav.blocked.read_only",
				"The ship's save could not be read, so it stays grounded (see the log)",
				"Der Schiffsspeicherstand konnte nicht gelesen werden, das Schiff bleibt am Boden (siehe Log)",
				"A hajó mentése nem olvasható, ezért nem szállhat fel (lásd a naplót)");
		add(rows, "message.intersolarsystem.nav.blocked.flying",
				"The ship is already under way: wait until it has landed",
				"Das Schiff ist schon unterwegs: warte, bis es gelandet ist",
				"A hajó már úton van: várd meg, amíg leszáll");
		add(rows, "message.intersolarsystem.nav.blocked.no_site",
				"The ship has no landing site: leave and board again through its hatch",
				"Das Schiff hat keinen Landeplatz: steig aus und durch die Luke wieder ein",
				"A hajónak nincs leszállóhelye: szállj ki, és szállj be újra az ajtaján");
		add(rows, "message.intersolarsystem.nav.blocked.not_aboard",
				"You can only launch from inside the ship",
				"Starten geht nur von Bord des Schiffes",
				"Indítani csak a hajó belsejéből lehet");
		add(rows, "screen.intersolarsystem.nav.already_here",
				"The ship is already here: choose another destination",
				"Das Schiff ist schon hier: wähle ein anderes Ziel",
				"A hajó már itt van: válassz másik célt");
		add(rows, "block.intersolarsystem.ship_plating_stairs",
				"Ship Plating Stairs",
				"Schiffsbeplankungstreppe",
				"Hajóburkolat-lépcső");
		add(rows, "block.intersolarsystem.ship_plating_slab",
				"Ship Plating Slab",
				"Schiffsbeplankungsstufe",
				"Hajóburkolat-lap");
		add(rows, "block.intersolarsystem.ship_stripe",
				"Ship Livery Plating",
				"Schiffsbeplankung mit Zierstreifen",
				"Csíkos hajóburkolat");
		add(rows, "block.intersolarsystem.ship_light_red",
				"Port Navigation Light",
				"Backbord-Positionslicht",
				"Bal oldali helyzetjelző fény");
		add(rows, "block.intersolarsystem.ship_light_green",
				"Starboard Navigation Light",
				"Steuerbord-Positionslicht",
				"Jobb oldali helyzetjelző fény");
		add(rows, "block.intersolarsystem.ship_hatch_top",
				"Ship Hatch (Upper Half)",
				"Schiffsluke (obere Hälfte)",
				"Hajóajtó (felső fele)");
		add(rows, "block.intersolarsystem.astronaut_seat",
				"Astronaut Seat",
				"Astronautensitz",
				"Űrhajós ülés");
		add(rows, "entity.intersolarsystem.seat",
				"Seat",
				"Sitz",
				"Ülés");
		add(rows, "block.intersolarsystem.station_radiator",
				"Station Radiator",
				"Stationsradiator",
				"Állomás-hőleadó panel");
		add(rows, "block.intersolarsystem.station_glass",
				"Station Glass",
				"Stationsglas",
				"Állomásüveg");
		add(rows, "message.intersolarsystem.barren_soil",
				"The dead soil is barren: plants only grow in a ship's farm",
				"Der tote Boden ist unfruchtbar: Pflanzen wachsen nur in der Schiffsfarm",
				"A halott talaj terméketlen: növény csak a hajó farmján nő");
		add(rows, "message.intersolarsystem.helmet_blocks_food",
				"You can't eat or drink with the helmet on",
				"Mit aufgesetztem Helm kannst du nicht essen oder trinken",
				"Sisakban nem tudsz enni vagy inni");
		add(rows, "subtitles.intersolarsystem.suit_breath",
				"Breathing in the suit",
				"Atmen im Anzug",
				"Légzés a szkafanderben");
		add(rows, "subtitles.intersolarsystem.oxygen_alarm",
				"Low oxygen alarm",
				"Sauerstoffalarm",
				"Oxigénriasztás");
		add(rows, "subtitles.intersolarsystem.suffocate",
				"Gasping for air",
				"Nach Luft schnappen",
				"Fulladozás");
		add(rows, "subtitles.intersolarsystem.helmet_blocked",
				"Food bumps the visor",
				"Essen stößt an das Visier",
				"Az étel a sisakrostélynak ütközik");
		add(rows, "block.intersolarsystem.ship_window",
				"Tinted Cockpit Window",
				"Getöntes Cockpitfenster",
				"Sötétített pilótafülke-ablak");
		add(rows, "block.intersolarsystem.oasis_grass",
				"Oasis Grass",
				"Oasengras",
				"Oázisfű");
		add(rows, "block.intersolarsystem.living_soil",
				"Living Soil",
				"Lebendiger Boden",
				"Élő talaj");
		add(rows, "item.intersolarsystem.water_canister",
				"Water Canister",
				"Wasserkanister",
				"Vizeskanna");
		add(rows, "item.intersolarsystem.clean_water_canister",
				"Clean Water Canister",
				"Kanister mit sauberem Wasser",
				"Tiszta vizes kanna");
		add(rows, "message.intersolarsystem.dead_soil",
				"This soil is dead: a ship's farm needs living soil from an oasis",
				"Dieser Boden ist tot: die Schiffsfarm braucht lebendigen Boden aus einer Oase",
				"Ez a talaj halott: a hajó farmjához élő talaj kell egy oázisból");
		add(rows, "message.intersolarsystem.water_polluted",
				"Polluted water: boil it (furnace, campfire) or filter it (air filter + charcoal); clean water only at an oasis",
				"Verseuchtes Wasser: abkochen (Ofen, Lagerfeuer) oder filtern (Luftfilter + Holzkohle); sauberes Wasser nur in einer Oase",
				"Szennyezett víz: forrald fel (kemence, tábortűz) vagy szűrd meg (légszűrő + faszén); tiszta víz csak az oázisban van");
		add(rows, "message.intersolarsystem.water_filled",
				"You fill the canister with clean water",
				"Du füllst den Kanister mit sauberem Wasser",
				"Megtöltöd a kannát tiszta vízzel");
		add(rows, "message.intersolarsystem.travel.autopilot",
				"%s engages the autopilot: it will dodge what it can (fuel cost)",
				"%s schaltet den Autopiloten ein: er weicht aus, so gut er kann (kostet Treibstoff)",
				"%s bekapcsolja a robotpilótát: kitér, amit tud (üzemanyagba kerül)");
		add(rows, "message.intersolarsystem.travel.meteor_hits",
				"The meteor shower is behind us: %s hits, hull -%s%%",
				"Der Meteoritenschauer liegt hinter uns: %s Treffer, Hülle -%s%%",
				"A meteorraj mögöttünk: %s találat, burkolat -%s%%");
		add(rows, "message.intersolarsystem.nav.course_set",
				"Course set: %s. Pilot to the seat: switches on, then push the throttle to full",
				"Kurs gesetzt: %s. Pilot an den Sitz: Schalter ein, dann den Schubhebel ganz nach vorn",
				"Irány beállítva: %s. Pilóta az ülésbe: kapcsolók be, aztán told előre teljesen a tolóerőkart");
		add(rows, "message.intersolarsystem.checklist.header",
				"Launch checklist, still to do:",
				"Startcheckliste, noch offen:",
				"Indítási ellenőrzőlista, még hátra van:");
		add(rows, "message.intersolarsystem.checklist.course",
				"choose a destination at the navigation console",
				"ein Ziel an der Navigationskonsole wählen",
				"válassz célt a navigációs konzolon");
		add(rows, "message.intersolarsystem.checklist.switch",
				"switch on: %s (switch panel left of the pilot's seat)",
				"einschalten: %s (Schalttafel links vom Pilotensitz)",
				"kapcsold be: %s (kapcsolótábla a pilótaülés bal oldalán)");
		add(rows, "message.intersolarsystem.checklist.seat",
				"push the throttle from the pilot's seat",
				"den Schubhebel vom Pilotensitz aus bedienen",
				"a tolóerőkart a pilótaülésből told előre");
		add(rows, "message.intersolarsystem.switch.name.power",
				"main power",
				"Hauptstrom",
				"fő áramellátás");
		add(rows, "message.intersolarsystem.switch.name.fuel",
				"fuel pumps",
				"Treibstoffpumpen",
				"üzemanyag-szivattyúk");
		add(rows, "message.intersolarsystem.switch.name.avionics",
				"avionics",
				"Avionik",
				"avionika");
		add(rows, "message.intersolarsystem.switch.name.life",
				"life support",
				"Lebenserhaltung",
				"életfenntartás");
		add(rows, "message.intersolarsystem.switch.power",
				"Main power: %s",
				"Hauptstrom: %s",
				"Fő áramellátás: %s");
		add(rows, "message.intersolarsystem.switch.fuel",
				"Fuel pumps: %s",
				"Treibstoffpumpen: %s",
				"Üzemanyag-szivattyúk: %s");
		add(rows, "message.intersolarsystem.switch.avionics",
				"Avionics: %s",
				"Avionik: %s",
				"Avionika: %s");
		add(rows, "message.intersolarsystem.switch.life",
				"Life support: %s",
				"Lebenserhaltung: %s",
				"Életfenntartás: %s");
		add(rows, "message.intersolarsystem.switch.on",
				"ON",
				"EIN",
				"BE");
		add(rows, "message.intersolarsystem.switch.off",
				"OFF",
				"AUS",
				"KI");
		add(rows, "block.intersolarsystem.flight_panel",
				"Flight Switch Panel",
				"Flugschalttafel",
				"Repülési kapcsolótábla");
		add(rows, "block.intersolarsystem.throttle",
				"Throttle",
				"Schubhebel",
				"Tolóerőkar");
		add(rows, "screen.intersolarsystem.nav.set_course",
				"SET COURSE",
				"KURS SETZEN",
				"IRÁNY BEÁLLÍTÁSA");
		add(rows, "hud.intersolarsystem.radar.title",
				"METEOR SHOWER",
				"METEORITENSCHAUER",
				"METEORRAJ");
		add(rows, "hud.intersolarsystem.radar.steer",
				"Steer: W/A/S/D",
				"Steuern: W/A/S/D",
				"Kormányzás: W/A/S/D");
		add(rows, "hud.intersolarsystem.radar.no_pilot",
				"No pilot! Sit in the pilot's seat",
				"Kein Pilot! Setz dich auf den Pilotensitz",
				"Nincs pilóta! Ülj a pilótaülésbe");
		add(rows, "hud.intersolarsystem.radar.hits",
				"Hits: %s",
				"Treffer: %s",
				"Találat: %s");
		add(rows, "command.intersolarsystem.ship.meteors_failed",
				"No meteor shower: the ship is not in flight, or another event is under way",
				"Kein Meteoritenschauer: das Schiff fliegt nicht, oder ein anderes Ereignis läuft",
				"Nincs meteorraj: a hajó nem repül, vagy már zajlik egy esemény");
		add(rows, "block.intersolarsystem.pipe",
				"Coolant Pipe",
				"Kühlmittelrohr",
				"Hűtőcső");
		add(rows, "block.intersolarsystem.cable",
				"Power Cable",
				"Stromkabel",
				"Tápkábel");
		add(rows, "block.intersolarsystem.reactor",
				"Ship Reactor",
				"Schiffsreaktor",
				"Hajóreaktor");
		add(rows, "block.intersolarsystem.coolant_tank",
				"Coolant Tank",
				"Kühlmitteltank",
				"Hűtőfolyadék-tartály");
		add(rows, "block.intersolarsystem.life_support_unit",
				"Life Support Unit",
				"Lebenserhaltungseinheit",
				"Életfenntartó egység");
		add(rows, "block.intersolarsystem.sparking_panel",
				"Sparking Panel",
				"Funkende Verkleidung",
				"Szikrázó panel");
		add(rows, "block.intersolarsystem.steam_vent",
				"Steam Vent",
				"Dampfauslass",
				"Gőzölgő szellőző");
		add(rows, "block.intersolarsystem.leaking_pipe",
				"Leaking Pipe",
				"Leckendes Rohr",
				"Szivárgó cső");
		add(rows, "block.intersolarsystem.ship_fire",
				"Electrical Fire",
				"Kabelbrand",
				"Elektromos tűz");
		add(rows, "item.intersolarsystem.soldering_iron",
				"Soldering Iron",
				"Lötkolben",
				"Forrasztópáka");
		add(rows, "item.intersolarsystem.sealant",
				"Sealant Foam",
				"Dichtschaum",
				"Tömítőhab");
		add(rows, "item.intersolarsystem.fire_extinguisher",
				"Fire Extinguisher",
				"Feuerlöscher",
				"Poroltó");
		add(rows, "item.intersolarsystem.air_filter",
				"Air Filter Cartridge",
				"Luftfilterpatrone",
				"Légszűrő-patron");
		add(rows, "message.intersolarsystem.fault.needs",
				"%s here: fix it with a %s (or a %s)",
				"%s hier: reparieren mit %s (oder %s)",
				"%s itt: javítsd meg ezzel: %s (vagy: %s)");
		add(rows, "message.intersolarsystem.machine.full",
				"%s is full",
				"%s ist voll",
				"%s tele van");
		add(rows, "message.intersolarsystem.machine.level",
				"%s: %s / %s",
				"%s: %s / %s",
				"%s: %s / %s");
		add(rows, "message.intersolarsystem.machine.hint.reactor",
				"Each flight burns one unit; a uranium fuel rod adds four.",
				"Jeder Flug verbraucht eine Einheit; ein Uran-Brennstab bringt vier.",
				"Minden repülés egy egységet éget el; egy urán fűtőelem négyet ad.");
		add(rows, "message.intersolarsystem.machine.hint.coolant_tank",
				"Each flight uses one unit; a clean water canister or a block of ice adds two.",
				"Jeder Flug verbraucht eine Einheit; ein Kanister sauberes Wasser oder ein Eisblock bringt zwei.",
				"Minden repülés egy egységet használ; egy tiszta vizes kanna vagy egy jégtömb kettőt ad.");
		add(rows, "message.intersolarsystem.machine.hint.life_support_unit",
				"The crew's breath wears the CO2 scrubber: each level lasts about 25 minutes of one person's breathing in flight. A new air filter cartridge restores four.",
				"Der Atem der Crew nutzt den CO2-Wäscher ab: jede Stufe hält etwa 25 Minuten Atem einer Person im Flug. Eine neue Luftfilterpatrone stellt vier her.",
				"A legénység lélegzete koptatja a CO2-elnyelőt: egy fokozat nagyjából egy ember 25 percnyi lélegzetét bírja repülés közben. Egy új légszűrő-patron négyet ad vissza.");
		add(rows, "message.intersolarsystem.checklist.pipes_engine",
				"lay the coolant pipe from the reactor to both engine ports",
				"das Kühlmittelrohr vom Reaktor zu beiden Triebwerksanschlüssen verlegen",
				"vezesd a hűtőcsövet a reaktortól mindkét hajtóműcsatlakozóig");
		add(rows, "message.intersolarsystem.checklist.pipes_coolant",
				"connect the coolant tank to the reactor's pipes",
				"den Kühlmitteltank an die Rohre des Reaktors anschließen",
				"kösd rá a hűtőfolyadék-tartályt a reaktor csöveire");
		add(rows, "message.intersolarsystem.checklist.cable_bridge",
				"lay the power cable from the reactor to the bridge",
				"das Stromkabel vom Reaktor zur Brücke verlegen",
				"vezesd a tápkábelt a reaktortól a hídig");
		add(rows, "message.intersolarsystem.checklist.empty.reactor",
				"refuel the reactor (uranium fuel rod)",
				"den Reaktor nachladen (Uran-Brennstab)",
				"töltsd fel a reaktort (urán fűtőelem)");
		add(rows, "message.intersolarsystem.checklist.empty.coolant_tank",
				"fill the coolant tank (clean water or ice)",
				"den Kühlmitteltank füllen (sauberes Wasser oder Eis)",
				"töltsd fel a hűtőfolyadék-tartályt (tiszta víz vagy jég)");
		add(rows, "message.intersolarsystem.checklist.empty.life_support_unit",
				"put a new air filter into the life support unit",
				"eine neue Luftfilterpatrone in die Lebenserhaltung setzen",
				"tegyél új légszűrő-patront az életfenntartó egységbe");
		add(rows, "difficulty.intersolarsystem.easy",
				"easy",
				"leicht",
				"könnyű");
		add(rows, "difficulty.intersolarsystem.normal",
				"normal",
				"normal",
				"normál");
		add(rows, "difficulty.intersolarsystem.realistic",
				"realistic",
				"realistisch",
				"realisztikus");
		add(rows, "command.intersolarsystem.difficulty.info",
				"Difficulty: %s. Crew aboard: %s, so up to %s incidents at once",
				"Schwierigkeit: %s. Besatzung an Bord: %s, also bis zu %s Störungen gleichzeitig",
				"Nehézség: %s. Legénység a hajón: %s, így egyszerre legfeljebb %s incidens");
		add(rows, "command.intersolarsystem.difficulty.set",
				"Difficulty set to %s",
				"Schwierigkeit auf %s gesetzt",
				"Nehézség beállítva: %s");
		add(rows, "command.intersolarsystem.difficulty.unknown",
				"Unknown difficulty: %s (easy, normal, realistic)",
				"Unbekannte Schwierigkeit: %s (easy, normal, realistic)",
				"Ismeretlen nehézség: %s (easy, normal, realistic)");
		add(rows, "item.intersolarsystem.note",
				"Note",
				"Notiz",
				"Feljegyzés");
		add(rows, "item.intersolarsystem.data_tape",
				"Data Tape",
				"Datenband",
				"Adatszalag");
		add(rows, "item.intersolarsystem.manual",
				"Technical Manual",
				"Technisches Handbuch",
				"Műszaki kézikönyv");
		add(rows, "subtitles.intersolarsystem.tape_start",
				"Tape clicks into place",
				"Band rastet ein",
				"Szalag bekattan");
		add(rows, "subtitles.intersolarsystem.tape_static",
				"Tape hisses",
				"Band rauscht",
				"Szalag sistereg");
		add(rows, "lore.intersolarsystem.use_hint",
				"Right click to read",
				"Rechtsklick zum Lesen",
				"Jobb klikk: elolvasás");
		add(rows, "lore.intersolarsystem.play_hint",
				"Play it in a data terminal or a radio set (right click the deck with the tape)",
				"In einem Datenterminal oder Funkgerät abspielen (mit dem Band auf das Gerät rechtsklicken)",
				"Adatterminálban vagy rádióban játszható le (jobb klikk a géppel, kézben a szalaggal)");
		add(rows, "block.intersolarsystem.skeleton_lying",
				"Skeleton (Lying)",
				"Skelett (liegend)",
				"Csontváz (fekvő)");
		add(rows, "block.intersolarsystem.skeleton_sitting",
				"Skeleton (Sitting)",
				"Skelett (sitzend)",
				"Csontváz (ülő)");
		add(rows, "block.intersolarsystem.skeleton_curled",
				"Skeleton (Curled Up)",
				"Skelett (zusammengerollt)",
				"Csontváz (összegömbölyödött)");
		add(rows, "block.intersolarsystem.skeleton_suited",
				"Astronaut's Remains",
				"Überreste eines Astronauten",
				"Űrhajós maradványai");
		add(rows, "block.intersolarsystem.dog_skeleton",
				"Dog Skeleton",
				"Hundeskelett",
				"Kutyacsontváz");
		add(rows, "block.intersolarsystem.cow_skeleton",
				"Cow Skeleton",
				"Kuhskelett",
				"Tehéncsontváz");
		add(rows, "block.intersolarsystem.horse_skeleton",
				"Horse Skeleton",
				"Pferdeskelett",
				"Lócsontváz");
		add(rows, "block.intersolarsystem.cracked_concrete",
				"Cracked Concrete",
				"Rissiger Beton",
				"Repedt beton");
		add(rows, "block.intersolarsystem.sooty_concrete",
				"Sooty Concrete",
				"Verrußter Beton",
				"Kormos beton");
		add(rows, "block.intersolarsystem.rebar_concrete",
				"Broken Concrete",
				"Gebrochener Stahlbeton",
				"Törött vasbeton");
		add(rows, "block.intersolarsystem.asphalt",
				"Asphalt",
				"Asphalt",
				"Aszfalt");
		add(rows, "block.intersolarsystem.cracked_asphalt",
				"Cracked Asphalt",
				"Rissiger Asphalt",
				"Repedt aszfalt");
		add(rows, "block.intersolarsystem.road_marking",
				"Road Marking",
				"Fahrbahnmarkierung",
				"Útburkolati jel");
		add(rows, "block.intersolarsystem.runway_marking",
				"Runway Marking",
				"Pistenmarkierung",
				"Kifutópálya-jelölés");
		add(rows, "block.intersolarsystem.hazard_concrete",
				"Hazard Stripe Concrete",
				"Warnstreifen-Beton",
				"Figyelmeztető csíkos beton");
		add(rows, "block.intersolarsystem.floor_tiles",
				"Floor Tiles",
				"Bodenfliesen",
				"Padlócsempe");
		add(rows, "block.intersolarsystem.wall_tiles",
				"Hospital Wall Tiles",
				"Krankenhaus-Wandfliesen",
				"Kórházi falicsempe");
		add(rows, "block.intersolarsystem.office_carpet",
				"Office Carpet",
				"Büroteppich",
				"Irodai padlószőnyeg");
		add(rows, "block.intersolarsystem.curtain_wall",
				"Curtain Wall",
				"Glasfassade",
				"Üvegfal");
		add(rows, "block.intersolarsystem.broken_curtain_wall",
				"Shattered Curtain Wall",
				"Zersplitterte Glasfassade",
				"Betört üvegfal");
		add(rows, "block.intersolarsystem.metal_grating",
				"Metal Grating",
				"Gitterrost",
				"Fémrács");
		add(rows, "block.intersolarsystem.ceiling_light",
				"Emergency Ceiling Light",
				"Notbeleuchtung",
				"Vészvilágítás");
		add(rows, "block.intersolarsystem.terminal_floor",
				"Terminal Floor",
				"Terminalboden",
				"Terminálpadló");
		add(rows, "block.intersolarsystem.shipping_crate",
				"Shipping Crate",
				"Frachtkiste",
				"Szállítóláda");
		add(rows, "block.intersolarsystem.office_desk",
				"Office Desk",
				"Schreibtisch",
				"Irodai íróasztal");
		add(rows, "block.intersolarsystem.office_chair",
				"Office Chair",
				"Bürostuhl",
				"Irodai szék");
		add(rows, "block.intersolarsystem.filing_cabinet",
				"Filing Cabinet",
				"Aktenschrank",
				"Iratszekrény");
		add(rows, "block.intersolarsystem.server_rack",
				"Server Rack",
				"Serverschrank",
				"Szerverszekrény");
		add(rows, "block.intersolarsystem.locker",
				"Locker",
				"Spind",
				"Öltözőszekrény");
		add(rows, "block.intersolarsystem.hospital_bed",
				"Hospital Bed",
				"Krankenhausbett",
				"Kórházi ágy");
		add(rows, "block.intersolarsystem.iv_stand",
				"IV Stand",
				"Infusionsständer",
				"Infúziós állvány");
		add(rows, "block.intersolarsystem.medical_cabinet",
				"Medical Cabinet",
				"Medizinschrank",
				"Gyógyszerszekrény");
		add(rows, "block.intersolarsystem.wheelchair",
				"Wheelchair",
				"Rollstuhl",
				"Kerekesszék");
		add(rows, "block.intersolarsystem.vending_machine",
				"Vending Machine",
				"Verkaufsautomat",
				"Italautomata");
		add(rows, "block.intersolarsystem.airport_seats",
				"Airport Seats",
				"Wartebank",
				"Váróterem-ülések");
		add(rows, "block.intersolarsystem.departure_board",
				"Departure Board",
				"Abflugtafel",
				"Indulási tábla");
		add(rows, "block.intersolarsystem.sandbags",
				"Sandbags",
				"Sandsäcke",
				"Homokzsákok");
		add(rows, "block.intersolarsystem.barbed_wire",
				"Barbed Wire",
				"Stacheldraht",
				"Szögesdrót");
		add(rows, "block.intersolarsystem.quarantine_barrier",
				"Quarantine Barrier",
				"Quarantäne-Absperrung",
				"Karantén-sorompó");
		add(rows, "block.intersolarsystem.warning_sign",
				"Biohazard Sign",
				"Biogefährdungsschild",
				"Biológiai veszély tábla");
		add(rows, "block.intersolarsystem.poster_exodus",
				"Exodus Poster",
				"Exodus-Plakat",
				"Exodus plakát");
		add(rows, "block.intersolarsystem.poster_quarantine",
				"Quarantine Notice",
				"Quarantäne-Aushang",
				"Karantén-hirdetmény");
		add(rows, "block.intersolarsystem.traffic_light",
				"Traffic Light",
				"Ampel",
				"Közlekedési lámpa");
		add(rows, "block.intersolarsystem.street_lamp",
				"Street Lamp",
				"Straßenlaterne",
				"Utcai lámpa");
		add(rows, "block.intersolarsystem.fire_hydrant",
				"Fire Hydrant",
				"Hydrant",
				"Tűzcsap");
		add(rows, "block.intersolarsystem.park_bench",
				"Park Bench",
				"Parkbank",
				"Pad");
		add(rows, "block.intersolarsystem.car_wreck_red",
				"Car Wreck",
				"Autowrack",
				"Autóroncs");
		add(rows, "block.intersolarsystem.car_wreck_blue",
				"Car Wreck (Blue)",
				"Autowrack (blau)",
				"Autóroncs (kék)");
		add(rows, "block.intersolarsystem.car_wreck_white",
				"Car Wreck (White)",
				"Autowrack (weiß)",
				"Autóroncs (fehér)");
		add(rows, "block.intersolarsystem.taxi_wreck",
				"Taxi Wreck",
				"Taxiwrack",
				"Taxironcs");
		add(rows, "block.intersolarsystem.police_car_wreck",
				"Police Car Wreck",
				"Polizeiwagenwrack",
				"Rendőrautó-roncs");
		add(rows, "block.intersolarsystem.ambulance_wreck",
				"Ambulance Wreck",
				"Krankenwagenwrack",
				"Mentőautó-roncs");
		add(rows, "block.intersolarsystem.jet_engine",
				"Jet Engine",
				"Strahltriebwerk",
				"Sugárhajtómű");
		add(rows, "block.intersolarsystem.runway_light",
				"Runway Light",
				"Pistenfeuer",
				"Kifutófény");
		add(rows, "block.intersolarsystem.runway_bollard",
				"Bollard",
				"Poller",
				"Terelőoszlop");
		add(rows, "block.intersolarsystem.dino_skull",
				"Tyrannosaurus Skull",
				"Tyrannosaurus-Schädel",
				"Tyrannosaurus-koponya");
		add(rows, "block.intersolarsystem.cryo_pod",
				"Cryo Pod",
				"Kryokapsel",
				"Hibernációs fülke");
		add(rows, "block.intersolarsystem.lab_bench",
				"Lab Bench",
				"Labortisch",
				"Laborasztal");
		add(rows, "block.intersolarsystem.fume_hood",
				"Fume Hood",
				"Abzug",
				"Vegyifülke");
		add(rows, "block.intersolarsystem.specimen_tank",
				"Specimen Tank",
				"Probentank",
				"Mintatartály");
		add(rows, "block.intersolarsystem.bunk_bed",
				"Bunk Bed",
				"Etagenbett",
				"Emeletes ágy");
		add(rows, "block.intersolarsystem.diesel_generator",
				"Diesel Generator",
				"Dieselgenerator",
				"Dízelaggregátor");
		add(rows, "block.intersolarsystem.blast_door",
				"Blast Door",
				"Druckschutztür",
				"Robbanásbiztos ajtó");
		add(rows, "death.attack.intersolarsystem.hypoxia",
				"%1$s ran out of oxygen",
				"%1$s ging der Sauerstoff aus",
				"%1$s kifogyott az oxigénből");
		add(rows, "death.attack.intersolarsystem.hypoxia.player",
				"%1$s ran out of oxygen whilst fighting %2$s",
				"%1$s ging im Kampf gegen %2$s der Sauerstoff aus",
				"%1$s kifogyott az oxigénből %2$s ellen harcolva");
		add(rows, "death.attack.intersolarsystem.decompression",
				"%1$s was exposed to the vacuum",
				"%1$s war dem Vakuum ausgesetzt",
				"%1$s a vákuumnak volt kitéve");
		add(rows, "death.attack.intersolarsystem.decompression.player",
				"%1$s was exposed to the vacuum whilst fighting %2$s",
				"%1$s war im Kampf gegen %2$s dem Vakuum ausgesetzt",
				"%1$s a vákuumnak volt kitéve %2$s ellen harcolva");
		add(rows, "message.intersolarsystem.suit_punctured",
				"Suit punctured! Seal it with sealant foam",
				"Anzug durchlöchert! Mit Dichtschaum abdichten",
				"Kilyukadt a ruha! Tömítőhabbal foltozd be");
		add(rows, "message.intersolarsystem.suit_sealed",
				"Suit sealed",
				"Anzug abgedichtet",
				"A ruha befoltozva");
		add(rows, "subtitles.intersolarsystem.suit_leak",
				"Suit hisses",
				"Anzug zischt",
				"A ruha sziszeg");
		add(rows, "subtitles.intersolarsystem.heartbeat",
				"Heart pounds",
				"Herz pocht",
				"Szívverés");
		add(rows, "subtitles.intersolarsystem.ear_ring",
				"Ears ring",
				"Ohren klingeln",
				"Cseng a fül");
		add(rows, "subtitles.intersolarsystem.tape_voice",
				"Voice on the tape",
				"Stimme auf dem Band",
				"Hang a szalagon");
		add(rows, "hud.intersolarsystem.helmet.oxygen",
				"O2",
				"O2",
				"O2");
		add(rows, "hud.intersolarsystem.helmet.suit",
				"SUIT",
				"ANZUG",
				"RUHA");
		add(rows, "hud.intersolarsystem.helmet.leak",
				"LEAK",
				"LECK",
				"SZIVÁRGÁS");
		add(rows, "hud.intersolarsystem.helmet.low",
				"O2 LOW",
				"O2 NIEDRIG",
				"KEVÉS O2");
		add(rows, "hud.intersolarsystem.helmet.hypoxia",
				"HYPOXIA",
				"HYPOXIE",
				"HIPOXIA");
		add(rows, "hud.intersolarsystem.helmet.decompression",
				"NO SEAL - VACUUM",
				"NICHT DICHT - VAKUUM",
				"NEM ZÁR - VÁKUUM");
		add(rows, "hud.intersolarsystem.helmet.pressure",
				"PRESS",
				"DRUCK",
				"NYOMÁS");
		add(rows, "block.intersolarsystem.radio_set",
				"Radio Set",
				"Funkgerät",
				"Rádió");
		add(rows, "message.intersolarsystem.tape_blank",
				"The tape is blank",
				"Das Band ist leer",
				"A szalag üres");
		add(rows, "message.intersolarsystem.radio_silence",
				"Only static. Nobody is broadcasting.",
				"Nur Rauschen. Niemand sendet.",
				"Csak zúgás. Senki nem ad.");
		add(rows, "block.intersolarsystem.recycler",
				"Recycler",
				"Recycler",
				"Bontógép");
		add(rows, "block.intersolarsystem.shredder_module",
				"Shredder Module",
				"Schreddermodul",
				"Darálómodul");
		add(rows, "block.intersolarsystem.smelter_module",
				"Smelter Module",
				"Schmelzmodul",
				"Olvasztómodul");
		add(rows, "block.intersolarsystem.sorter_module",
				"Sorter Module",
				"Sortiermodul",
				"Szétválogató modul");
		add(rows, "block.intersolarsystem.battery_bank",
				"Battery Bank",
				"Batteriebank",
				"Akkumulátortelep");
		add(rows, "item.intersolarsystem.plastic_scrap",
				"Plastic Scrap",
				"Plastikschrott",
				"Műanyaghulladék");
		add(rows, "item.intersolarsystem.rubber_scrap",
				"Rubber Scrap",
				"Gummireste",
				"Gumihulladék");
		add(rows, "item.intersolarsystem.glass_shards",
				"Glass Shards",
				"Glasscherben",
				"Üvegszilánkok");
		add(rows, "item.intersolarsystem.cutting_torch",
				"Cutting Torch",
				"Schneidbrenner",
				"Vágópisztoly");
		add(rows, "machine.intersolarsystem.recycler.status",
				"Recycler: power %1$s/%2$s kW, %3$s items queued, yield %4$s-%5$s%%, modules [%6$s] (S shredder, M smelter, R sorter, F refinery)",
				"Recycler: Strom %1$s/%2$s kW, %3$s Teile in der Warteschlange, Ausbeute %4$s-%5$s%%, Module [%6$s] (S Schredder, M Schmelze, R Sortierer, F Raffinerie)",
				"Bontógép: áram %1$s/%2$s kW, %3$s tárgy sorban, kihozatal %4$s-%5$s%%, modulok [%6$s] (S daráló, M olvasztó, R szétválogató, F finomító)");
		add(rows, "machine.intersolarsystem.recycler.no_power",
				"No power: run a cable from a generator, solar panel or battery bank.",
				"Kein Strom: Kabel von einem Generator, Solarpanel oder einer Batteriebank verlegen.",
				"Nincs áram: vezess kábelt egy aggregátortól, napelemtől vagy akkumulátortelepről.");
		add(rows, "machine.intersolarsystem.recycler.cannot",
				"%s cannot be recycled",
				"%s kann nicht recycelt werden",
				"%s nem bontható");
		add(rows, "machine.intersolarsystem.recycler.full",
				"The recycler's hopper is full",
				"Der Trichter des Recyclers ist voll",
				"A bontógép tölcsére tele van");
		add(rows, "machine.intersolarsystem.recycler.loaded",
				"Loaded (%s/%s)",
				"Eingelegt (%s/%s)",
				"Betöltve (%s/%s)");
		add(rows, "machine.intersolarsystem.generator.status",
				"Fuel for %s min, %s kW when running",
				"Treibstoff für %s min, %s kW im Betrieb",
				"Üzemanyag %s percre, működés közben %s kW");
		add(rows, "machine.intersolarsystem.generator.full",
				"The tank is full",
				"Der Tank ist voll",
				"A tartály tele van");
		add(rows, "machine.intersolarsystem.battery.status",
				"Charge %s%%",
				"Ladung %s%%",
				"Töltöttség %s%%");
		add(rows, "machine.intersolarsystem.module.shredder_module",
				"Shredder: twice as fast for the recycler it touches",
				"Schredder: doppelt so schnell für den angrenzenden Recycler",
				"Daráló: kétszer gyorsabb a mellette álló bontógép");
		add(rows, "machine.intersolarsystem.module.smelter_module",
				"Smelter: +15%% yield, scrap metal comes out as iron",
				"Schmelze: +15%% Ausbeute, Schrott kommt als Eisen heraus",
				"Olvasztó: +15%% kihozatal, a fémhulladék vasként jön ki");
		add(rows, "machine.intersolarsystem.module.sorter_module",
				"Sorter: +10%% yield and rare materials",
				"Sortierer: +10%% Ausbeute und seltene Stoffe",
				"Szétválogató: +10%% kihozatal és ritka anyagok");
		add(rows, "salvage.intersolarsystem.needs_tool",
				"Step %s/%s: %s - needs %s",
				"Schritt %s/%s: %s - braucht %s",
				"%s/%s. lépés: %s - ehhez kell: %s");
		add(rows, "salvage.intersolarsystem.progress",
				"Step %s/%s done (%s). Next: %s with %s",
				"Schritt %s/%s erledigt (%s). Weiter: %s mit %s",
				"%s/%s. lépés kész (%s). Következik: %s, ehhez: %s");
		add(rows, "salvage.intersolarsystem.done",
				"Taken apart",
				"Zerlegt",
				"Szétszerelve");
		add(rows, "salvage.intersolarsystem.step.wheels",
				"Unbolt the wheels",
				"Räder abschrauben",
				"Kerekek lecsavarozása");
		add(rows, "salvage.intersolarsystem.step.battery",
				"Pull the battery",
				"Batterie ausbauen",
				"Akkumulátor kiszerelése");
		add(rows, "salvage.intersolarsystem.step.body",
				"Cut up the body",
				"Karosserie zerschneiden",
				"Karosszéria szétvágása");
		add(rows, "salvage.intersolarsystem.step.engine",
				"Strip the engine",
				"Motor zerlegen",
				"Motor szétszedése");
		add(rows, "salvage.intersolarsystem.step.cowling",
				"Unbolt the cowling",
				"Verkleidung abschrauben",
				"Burkolat lecsavarozása");
		add(rows, "salvage.intersolarsystem.step.fan",
				"Cut out the fan",
				"Fan herausschneiden",
				"Ventilátor kivágása");
		add(rows, "salvage.intersolarsystem.step.core",
				"Strip the core",
				"Kerntriebwerk zerlegen",
				"Mag szétszedése");
		add(rows, "salvage.intersolarsystem.step.panels",
				"Take off the panels",
				"Abdeckungen abnehmen",
				"Burkolatlemezek leszedése");
		add(rows, "salvage.intersolarsystem.step.boards",
				"Pull the boards",
				"Platinen ziehen",
				"Áramköri lapok kihúzása");
		add(rows, "salvage.intersolarsystem.step.frame",
				"Cut up the frame",
				"Rahmen zerschneiden",
				"Váz szétvágása");
		add(rows, "salvage.intersolarsystem.step.front",
				"Remove the front",
				"Front abnehmen",
				"Előlap leszedése");
		add(rows, "salvage.intersolarsystem.step.electronics",
				"Pull the electronics",
				"Elektronik ausbauen",
				"Elektronika kiszerelése");
		add(rows, "salvage.intersolarsystem.step.cabinet",
				"Cut up the cabinet",
				"Gehäuse zerschneiden",
				"Szekrény szétvágása");
		add(rows, "salvage.intersolarsystem.step.panel",
				"Remove the control panel",
				"Bedienfeld ausbauen",
				"Kezelőpanel kiszerelése");
		add(rows, "salvage.intersolarsystem.step.wiring",
				"Pull the wiring",
				"Verkabelung ziehen",
				"Vezetékek kihúzása");
		add(rows, "salvage.intersolarsystem.step.display",
				"Remove the display",
				"Anzeige ausbauen",
				"Kijelző kiszerelése");
		add(rows, "salvage.intersolarsystem.step.control",
				"Remove the control unit",
				"Steuereinheit ausbauen",
				"Vezérlőegység kiszerelése");
		add(rows, "salvage.intersolarsystem.step.canopy",
				"Lift off the canopy",
				"Haube abnehmen",
				"Fedél leemelése");
		add(rows, "salvage.intersolarsystem.step.shell",
				"Cut up the shell",
				"Hülle zerschneiden",
				"Héj szétvágása");
		add(rows, "salvage.intersolarsystem.step.screen",
				"Remove the screen",
				"Bildschirm ausbauen",
				"Képernyő kiszerelése");
		add(rows, "salvage.intersolarsystem.step.board",
				"Pull the main board",
				"Hauptplatine ziehen",
				"Alaplap kihúzása");
		add(rows, "salvage.intersolarsystem.step.case",
				"Open the case",
				"Gehäuse öffnen",
				"Ház szétszedése");
		add(rows, "salvage.intersolarsystem.step.cells",
				"Pull the cells",
				"Zellen ausbauen",
				"Cellák kiszerelése");
		add(rows, "salvage.intersolarsystem.step.chassis",
				"Cut up the chassis",
				"Fahrgestell zerschneiden",
				"Alváz szétvágása");
		add(rows, "salvage.intersolarsystem.step.lines",
				"Disconnect the lines",
				"Leitungen trennen",
				"Vezetékek leválasztása");
		add(rows, "salvage.intersolarsystem.step.bell",
				"Cut up the nozzle",
				"Düse zerschneiden",
				"Fúvóka szétvágása");
		add(rows, "salvage.intersolarsystem.step.lamps",
				"Take out the lamps",
				"Lampen ausbauen",
				"Lámpák kiszerelése");
		add(rows, "salvage.intersolarsystem.step.pole",
				"Cut down the pole",
				"Mast absägen",
				"Oszlop levágása");
		add(rows, "salvage.intersolarsystem.step.lamp",
				"Take out the lamp",
				"Lampe ausbauen",
				"Lámpa kiszerelése");
		add(rows, "salvage.intersolarsystem.step.sash",
				"Lift out the sash",
				"Frontscheibe ausbauen",
				"Tolóablak kiemelése");
		add(rows, "salvage.intersolarsystem.step.doors",
				"Take off the doors",
				"Türen abnehmen",
				"Ajtók leszedése");
		add(rows, "salvage.intersolarsystem.step.mattress",
				"Take off the mattress",
				"Matratze abnehmen",
				"Matrac leszedése");
		add(rows, "salvage.intersolarsystem.step.bolts",
				"Undo the bolts",
				"Bolzen lösen",
				"Csavarok kioldása");
		add(rows, "salvage.intersolarsystem.step.leaf",
				"Cut up the door leaf",
				"Türblatt zerschneiden",
				"Ajtólap szétvágása");
		add(rows, "salvage.intersolarsystem.step.feed",
				"Remove the feed horn",
				"Speisehorn ausbauen",
				"Tápfej kiszerelése");
		add(rows, "salvage.intersolarsystem.step.dish",
				"Cut up the dish",
				"Schüssel zerschneiden",
				"Tányér szétvágása");
		add(rows, "salvage.intersolarsystem.step.cell",
				"Lift out the cell",
				"Zelle ausbauen",
				"Cella kiemelése");
		add(rows, "salvage.intersolarsystem.step.seats",
				"Unbolt the seats",
				"Sitze abschrauben",
				"Ülések lecsavarozása");
		add(rows, "salvage.intersolarsystem.step.beam",
				"Cut the beam",
				"Träger schneiden",
				"Tartógerenda elvágása");
		add(rows, "salvage.intersolarsystem.step.locker",
				"Cut open the locker",
				"Spind aufschneiden",
				"Szekrény felvágása");
		add(rows, "salvage.intersolarsystem.step.drawers",
				"Empty the drawers",
				"Schubladen leeren",
				"Fiókok kiürítése");
		add(rows, "block.intersolarsystem.power_cabinet",
				"Power Plant Control Cabinet",
				"Kraftwerks-Schaltschrank",
				"Erőmű vezérlőszekrény");
		add(rows, "block.intersolarsystem.control_cabinet",
				"Launch Control Cabinet",
				"Startkontroll-Schaltschrank",
				"Indítóközpont vezérlőszekrény");
		add(rows, "block.intersolarsystem.fabrication_cabinet",
				"Fabrication Hall Control Cabinet",
				"Fertigungshallen-Schaltschrank",
				"Gyártócsarnok vezérlőszekrény");
		add(rows, "block.intersolarsystem.fuel_cabinet",
				"Fuel Depot Control Cabinet",
				"Treibstofflager-Schaltschrank",
				"Üzemanyagtelep vezérlőszekrény");
		add(rows, "block.intersolarsystem.crane_cabinet",
				"Assembly Crane Control Cabinet",
				"Montagekran-Schaltschrank",
				"Szerelődaru vezérlőszekrény");
		add(rows, "block.intersolarsystem.fabricator",
				"Fabricator",
				"Fertigungsmaschine",
				"Gyártógép");
		add(rows, "block.intersolarsystem.crane_console",
				"Crane Console",
				"Kranpult",
				"Darukonzol");
		add(rows, "block.intersolarsystem.manual_printer",
				"Manual Printer",
				"Handbuchdrucker",
				"Kézikönyv-nyomtató");
		add(rows, "block.intersolarsystem.crane_hook",
				"Crane Hook",
				"Kranhaken",
				"Darukampó");
		add(rows, "item.intersolarsystem.keel_kit",
				"Mothership Keel Kit",
				"Kielbausatz (Mutterschiff)",
				"Anyahajó-gerinc készlet");
		add(rows, "item.intersolarsystem.hull_kit",
				"Mothership Hull Kit",
				"Rumpfbausatz (Mutterschiff)",
				"Anyahajó-törzs készlet");
		add(rows, "item.intersolarsystem.engine_kit",
				"Mothership Engine Kit",
				"Triebwerksbausatz (Mutterschiff)",
				"Anyahajó-hajtómű készlet");
		add(rows, "item.intersolarsystem.reactor_kit",
				"Mothership Reactor Kit",
				"Reaktorbausatz (Mutterschiff)",
				"Anyahajó-reaktor készlet");
		add(rows, "item.intersolarsystem.life_support_kit",
				"Mothership Life Support Kit",
				"Lebenserhaltungsbausatz (Mutterschiff)",
				"Anyahajó-életfenntartó készlet");
		add(rows, "item.intersolarsystem.hydroponics_kit",
				"Mothership Hydroponics Kit",
				"Hydrokulturbausatz (Mutterschiff)",
				"Anyahajó-farm készlet");
		add(rows, "item.intersolarsystem.laboratory_kit",
				"Mothership Laboratory Kit",
				"Laborbausatz (Mutterschiff)",
				"Anyahajó-labor készlet");
		add(rows, "item.intersolarsystem.quarters_kit",
				"Mothership Quarters Kit",
				"Quartierbausatz (Mutterschiff)",
				"Anyahajó-szállás készlet");
		add(rows, "item.intersolarsystem.hangar_kit",
				"Mothership Hangar Kit",
				"Hangarbausatz (Mutterschiff)",
				"Anyahajó-hangár készlet");
		add(rows, "item.intersolarsystem.bridge_kit",
				"Mothership Bridge Kit",
				"Brückenbausatz (Mutterschiff)",
				"Anyahajó-híd készlet");
		add(rows, "item.intersolarsystem.research_ship_kit",
				"Research Shuttle Kit",
				"Forschungsfähren-Bausatz",
				"Kutatókomp-készlet");
		add(rows, "spaceport.intersolarsystem.facility.power",
				"Power Plant",
				"Kraftwerk",
				"Erőmű");
		add(rows, "spaceport.intersolarsystem.facility.control",
				"Launch Control",
				"Startkontrolle",
				"Indítóközpont");
		add(rows, "spaceport.intersolarsystem.facility.fabrication",
				"Fabrication Hall",
				"Fertigungshalle",
				"Gyártócsarnok");
		add(rows, "spaceport.intersolarsystem.facility.fuel",
				"Fuel Depot",
				"Treibstofflager",
				"Üzemanyagtelep");
		add(rows, "spaceport.intersolarsystem.facility.crane",
				"Assembly Crane",
				"Montagekran",
				"Szerelődaru");
		add(rows, "spaceport.intersolarsystem.checklist",
				"%s - restoration checklist",
				"%s - Wiederherstellungsliste",
				"%s - helyreállítási lista");
		add(rows, "spaceport.intersolarsystem.needs_previous",
				"%s must be working first",
				"%s muss zuerst laufen",
				"Előbb a(z) %s működjön");
		add(rows, "spaceport.intersolarsystem.debris",
				"Debris near the cabinet: %s blocks left (rubble and broken concrete within %s blocks)",
				"Schutt am Schrank: noch %s Blöcke (Schutt und Bruchbeton im Umkreis von %s)",
				"Törmelék a szekrény körül: még %s blokk (törmelék és törött beton %s blokkon belül)");
		add(rows, "spaceport.intersolarsystem.material",
				"%s: %s/%s",
				"%s: %s/%s",
				"%s: %s/%s");
		add(rows, "spaceport.intersolarsystem.calibrate_now",
				"Everything is in place: calibrating now",
				"Alles bereit: Kalibrierung beginnt",
				"Minden a helyén: indul a kalibrálás");
		add(rows, "spaceport.intersolarsystem.calibrate_later",
				"Calibration: once everything above is done (right click with an empty hand)",
				"Kalibrierung: wenn alles oben erledigt ist (Rechtsklick mit leerer Hand)",
				"Kalibrálás: ha a fentiek megvannak (jobb klikk üres kézzel)");
		add(rows, "spaceport.intersolarsystem.delivered",
				"%s delivered (%s/%s)",
				"%s geliefert (%s/%s)",
				"%s leadva (%s/%s)");
		add(rows, "spaceport.intersolarsystem.enough",
				"Enough %s",
				"Genug %s",
				"Elég %s");
		add(rows, "spaceport.intersolarsystem.not_needed",
				"%s does not need that",
				"%s braucht das nicht",
				"A(z) %s ezt nem kéri");
		add(rows, "spaceport.intersolarsystem.online",
				"%s is back online!",
				"%s läuft wieder!",
				"A(z) %s újra működik!");
		add(rows, "spaceport.intersolarsystem.calibration_failed",
				"Calibration failed. Try again.",
				"Kalibrierung fehlgeschlagen. Nochmal versuchen.",
				"A kalibrálás nem sikerült. Próbáld újra.");
		add(rows, "spaceport.intersolarsystem.reactor_status",
				"Reactor running: fuel for %s min (uranium fuel rods top it up)",
				"Reaktor läuft: Brennstoff für %s min (Uranbrennstäbe nachlegen)",
				"A reaktor működik: üzemanyag %s percre (urán fűtőelemmel tölthető)");
		add(rows, "spaceport.intersolarsystem.reactor_fault",
				"Reactor fault! The spaceport is down: repair it with a repair kit at the power plant cabinet",
				"Reaktorstörung! Der Raumhafen steht: mit einem Reparaturset am Kraftwerksschrank reparieren",
				"Reaktorhiba! Az űrkikötő leállt: javítókészlettel javítsd az erőmű szekrényénél");
		add(rows, "spaceport.intersolarsystem.reactor_repaired",
				"Reactor repaired",
				"Reaktor repariert",
				"Reaktor megjavítva");
		add(rows, "spaceport.intersolarsystem.reactor_empty",
				"The reactor is out of fuel: the spaceport is down",
				"Der Reaktor hat keinen Brennstoff mehr: der Raumhafen steht",
				"A reaktor kifogyott: az űrkikötő leállt");
		add(rows, "spaceport.intersolarsystem.propellant",
				"Propellant %s/%s (the mothership needs %s; bitumen +2, helium-3 regolith +12)",
				"Treibstoff %s/%s (das Mutterschiff braucht %s; Bitumen +2, Helium-3-Regolith +12)",
				"Hajtóanyag %s/%s (az anyahajónak %s kell; bitumen +2, hélium-3 regolit +12)");
		add(rows, "spaceport.intersolarsystem.working",
				"%s is working",
				"%s läuft",
				"A(z) %s működik");
		add(rows, "spaceport.intersolarsystem.no_power",
				"%s has no power (the power plant is down)",
				"%s hat keinen Strom (das Kraftwerk steht)",
				"A(z) %s nem kap áramot (az erőmű áll)");
		add(rows, "spaceport.intersolarsystem.needs_working",
				"The %s must be restored and powered first",
				"Zuerst %s wiederherstellen und mit Strom versorgen",
				"Előbb a(z) %s legyen helyreállítva és áram alatt");
		add(rows, "spaceport.intersolarsystem.recipe",
				"Fabricating: %s (sneak + right click: next recipe)",
				"Fertigung: %s (Schleichen + Rechtsklick: nächstes Rezept)",
				"Gyártás: %s (guggolás + jobb klikk: következő recept)");
		add(rows, "spaceport.intersolarsystem.made",
				"%s fabricated",
				"%s gefertigt",
				"%s elkészült");
		add(rows, "spaceport.intersolarsystem.crane_building",
				"The crane is building: %s, %s%%",
				"Der Kran baut: %s, %s%%",
				"A daru épít: %s, %s%%");
		add(rows, "spaceport.intersolarsystem.crane_next",
				"Mothership: %s of %s sections built. Next: %s",
				"Mutterschiff: %s von %s Sektionen gebaut. Als Nächstes: %s",
				"Anyahajó: %s/%s szekció kész. Következik: %s");
		add(rows, "spaceport.intersolarsystem.crane_started",
				"The crane starts building: %s",
				"Der Kran beginnt: %s",
				"A daru nekiáll: %s");
		add(rows, "spaceport.intersolarsystem.section_done",
				"Section built: %s (%s/%s)",
				"Sektion fertig: %s (%s/%s)",
				"Szekció kész: %s (%s/%s)");
		add(rows, "spaceport.intersolarsystem.mothership_complete",
				"The mothership is complete. Propellant %s/%s for launch.",
				"Das Mutterschiff ist fertig. Treibstoff %s/%s für den Start.",
				"Az anyahajó kész. Hajtóanyag %s/%s az indításhoz.");
		add(rows, "spaceport.intersolarsystem.printer_paper",
				"The printer needs paper (right click with paper)",
				"Der Drucker braucht Papier (Rechtsklick mit Papier)",
				"A nyomtatónak papír kell (jobb klikk papírral)");
		add(rows, "block.intersolarsystem.mothership_helm",
				"Mothership Helm",
				"Steuerstand des Mutterschiffs",
				"Anyahajó-kormányállás");
		add(rows, "block.intersolarsystem.hangar_lift",
				"Hangar Lift",
				"Hangarlift",
				"Hangárlift");
		add(rows, "spaceport.intersolarsystem.mothership_exists",
				"This world already has a mothership",
				"Diese Welt hat schon ein Mutterschiff",
				"Ebben a világban már van anyahajó");
		add(rows, "mothership.intersolarsystem.aboard",
				"You are aboard the mothership. The helm is on the bridge: follow the lights in the floor east; the boards here show every deck.",
				"Du bist an Bord des Mutterschiffs. Das Steuer ist auf der Brücke: folge den Lichtern im Boden nach Osten; die Tafeln hier zeigen jedes Deck.",
				"Az anyahajó fedélzetén vagy. A kormány a hídon van: kövesd a padló fényeit keletre; az itteni táblák minden szintet megmutatnak.");
		add(rows, "mothership.intersolarsystem.place.earth_orbit",
				"Earth orbit",
				"Erdorbit",
				"Föld körüli pálya");
		add(rows, "mothership.intersolarsystem.place.moon_orbit",
				"Lunar orbit",
				"Mondorbit",
				"Hold körüli pálya");
		add(rows, "mothership.intersolarsystem.travelling",
				"Under way to %s, %s min left",
				"Unterwegs nach %s, noch %s min",
				"Úton: %s, még %s perc");
		add(rows, "mothership.intersolarsystem.course",
				"Course: %s (right click to set off)",
				"Kurs: %s (Rechtsklick zum Aufbruch)",
				"Irány: %s (jobb klikk: indulás)");
		add(rows, "mothership.intersolarsystem.here",
				"We are already in %s (sneak + right click: choose a course)",
				"Wir sind schon im %s (Schleichen + Rechtsklick: Kurs wählen)",
				"Már itt vagyunk: %s (guggolás + jobb klikk: irányválasztás)");
		add(rows, "mothership.intersolarsystem.departing",
				"The mothership sets off for %s (%s min)",
				"Das Mutterschiff bricht auf nach %s (%s min)",
				"Az anyahajó elindul: %s (%s perc)");
		add(rows, "mothership.intersolarsystem.arrived",
				"The mothership has arrived: %s",
				"Das Mutterschiff ist angekommen: %s",
				"Az anyahajó megérkezett: %s");
		add(rows, "mothership.intersolarsystem.event.micrometeors",
				"Micrometeors rattle on the hull",
				"Mikrometeoriten prasseln auf den Rumpf",
				"Mikrometeoritok kopognak a törzsön");
		add(rows, "mothership.intersolarsystem.event.solar_flare",
				"Solar flare: stay away from the windows",
				"Sonneneruption: weg von den Fenstern",
				"Napkitörés: maradj távol az ablakoktól");
		add(rows, "mothership.intersolarsystem.event.drift",
				"Course drift corrected",
				"Kursabweichung korrigiert",
				"Pályaeltérés korrigálva");
		add(rows, "mothership.intersolarsystem.event.systems",
				"All systems nominal",
				"Alle Systeme normal",
				"Minden rendszer rendben");
		add(rows, "mothership.intersolarsystem.lift_travelling",
				"The lift is locked while the ship is under way",
				"Der Lift ist während der Fahrt gesperrt",
				"Utazás közben a lift zárva");
		add(rows, "mothership.intersolarsystem.lift_down",
				"The lift takes you down",
				"Der Lift bringt dich hinunter",
				"A lift levisz");
		add(rows, "subtitles.intersolarsystem.ambient.ash_desert",
				"Ash gust / metal groans",
				"Aschebö / Metall ächzt",
				"Hamuroham / fém nyikorog");
		add(rows, "subtitles.intersolarsystem.ambient.dried_seabed",
				"Sand hisses / salt cracks",
				"Sand zischt / Salz knackt",
				"Homok sziszeg / só reped");
		add(rows, "subtitles.intersolarsystem.ambient.petrified_forest",
				"Stone trunk cracks",
				"Steinstamm knackt",
				"Kőtörzs reccsen");
		add(rows, "subtitles.intersolarsystem.ambient.irradiated_crater",
				"Geiger counter crackles",
				"Geigerzähler knistert",
				"Geiger-számláló pattog");
		add(rows, "subtitles.intersolarsystem.ambient.frozen_megalopolis",
				"Ice cracks / tower groans",
				"Eis knackt / Turm ächzt",
				"Jég reped / torony nyög");
		add(rows, "subtitles.intersolarsystem.ambient.acid_swamp",
				"Acid bubbles",
				"Säure blubbert",
				"Sav bugyog");
		add(rows, "subtitles.intersolarsystem.ambient.junk_mountains",
				"Scrap slides",
				"Schrott rutscht",
				"Hulladék csúszik");
		add(rows, "subtitles.intersolarsystem.ambient.salt_flats",
				"Salt crust cracks",
				"Salzkruste knackt",
				"Sókéreg pattan");
		add(rows, "subtitles.intersolarsystem.ambient.deep_canyons",
				"Rockfall",
				"Steinschlag",
				"Kőomlás");
		add(rows, "subtitles.intersolarsystem.ambient.oasis",
				"Bird sings",
				"Vogel singt",
				"Madár csiripel");
		add(rows, "subtitles.intersolarsystem.ambient.abandoned_farmland",
				"Barn door creaks",
				"Scheunentor knarrt",
				"Pajtaajtó nyikorog");
		add(rows, "subtitles.intersolarsystem.ambient.oil_field",
				"Oil gurgles / pump clanks",
				"Öl gluckert / Pumpe klappert",
				"Olaj bugyog / szivattyú csattog");
		add(rows, "item.intersolarsystem.safety_tether",
				"Safety Tether",
				"Sicherungsleine",
				"Biztosítókötél");
		add(rows, "item.intersolarsystem.tether_spool",
				"Tether Spool",
				"Leinenspule",
				"Kötéltekercs");
		add(rows, "item.intersolarsystem.mmu_pack",
				"Manned Maneuvering Unit",
				"Bemannte Manövriereinheit",
				"Manőverező egység (MMU)");
		add(rows, "item.intersolarsystem.nitrogen_tank",
				"Nitrogen Tank",
				"Stickstofftank",
				"Nitrogéntartály");
		add(rows, "tooltip.intersolarsystem.safety_tether",
				"In orbit: use on a block to clip on (16 m of line, +16 m per spool carried). Sneak + use to unclip.",
				"Im Orbit: an einem Block benutzen zum Einklinken (16 m Leine, +16 m je mitgeführter Spule). Schleichen + benutzen zum Lösen.",
				"Pályán: blokkra használva rácsatolsz (16 m kötél, +16 m minden nálad lévő tekercsért). Lopakodás + használat: lecsatolás.");
		add(rows, "tooltip.intersolarsystem.tether_spool",
				"Extra line for the safety tether (up to 3 spools).",
				"Zusätzliche Leine für die Sicherungsleine (bis zu 3 Spulen).",
				"Plusz kötél a biztosítókötélhez (legfeljebb 3 tekercs).");
		add(rows, "tooltip.intersolarsystem.mmu_pack",
				"In orbit, away from handholds: the movement keys fire its jets (jump up, sneak down). Refill: with two nitrogen tanks.",
				"Im Orbit, fern von Haltegriffen: die Bewegungstasten zünden die Düsen (Springen hoch, Schleichen runter). Nachfüllen: mit zwei Stickstofftanks.",
				"Pályán, kapaszkodóktól távol: a mozgásgombok a fúvókákat működtetik (ugrás fel, lopakodás le). Utántöltés: két nitrogéntartállyal.");
		add(rows, "tooltip.intersolarsystem.nitrogen_tank",
				"Propellant for the manoeuvring unit.",
				"Treibgas für die Manövriereinheit.",
				"Hajtógáz a manőverező egységhez.");
		add(rows, "eva.intersolarsystem.tether_clipped",
				"Tether clipped on: %s m of line",
				"Leine eingeklinkt: %s m",
				"Kötél rácsatolva: %s m");
		add(rows, "eva.intersolarsystem.tether_unclipped",
				"Tether unclipped",
				"Leine gelöst",
				"Kötél lecsatolva");
		add(rows, "eva.intersolarsystem.tether_hint",
				"Use the tether on a block to clip on",
				"Die Leine an einem Block benutzen, um einzuklinken",
				"Használd a kötelet egy blokkon a rácsatoláshoz");
		add(rows, "eva.intersolarsystem.tether_snapped",
				"The anchor broke away: tether lost!",
				"Der Ankerpunkt ist abgerissen: Leine verloren!",
				"A rögzítési pont leszakadt: a kötél elveszett!");
		add(rows, "eva.intersolarsystem.mmu_empty",
				"Manoeuvring unit: propellant exhausted",
				"Manövriereinheit: Treibgas verbraucht",
				"Manőverező egység: kifogyott a hajtógáz");
		add(rows, "eva.intersolarsystem.debris_warning",
				"DEBRIS STREAM in %s s. Get inside or behind the station!",
				"TRÜMMERSTROM in %s s. Hinein oder hinter die Station!",
				"TÖRMELÉKÁRAM %s mp múlva. Menj be, vagy húzódj az állomás mögé!");
		add(rows, "eva.intersolarsystem.debris_clear",
				"Debris stream passed",
				"Trümmerstrom vorüber",
				"A törmelékáram elvonult");
		add(rows, "hud.intersolarsystem.eva.tether",
				"TETHER %s / %s m",
				"LEINE %s / %s m",
				"KÖTÉL %s / %s m");
		add(rows, "hud.intersolarsystem.eva.drift",
				"ADRIFT - NO TETHER",
				"TREIBEND - KEINE LEINE",
				"SODRÓDSZ - NINCS KÖTÉL");
		add(rows, "hud.intersolarsystem.eva.mmu",
				"MMU %s%%",
				"MMU %s%%",
				"MMU %s%%");
		add(rows, "hud.intersolarsystem.eva.mmu_firing",
				"MMU %s%% >>",
				"MMU %s%% >>",
				"MMU %s%% >>");
		add(rows, "hud.intersolarsystem.eva.debris_in",
				"DEBRIS IN %s s",
				"TRÜMMER IN %s s",
				"TÖRMELÉK %s mp MÚLVA");
		add(rows, "hud.intersolarsystem.eva.debris_now",
				"DEBRIS STREAM - TAKE COVER",
				"TRÜMMERSTROM - DECKUNG!",
				"TÖRMELÉKÁRAM - FEDEZÉKBE!");
		add(rows, "death.attack.intersolarsystem.orbital_debris",
				"%1$s was shredded by orbital debris",
				"%1$s wurde von Weltraumschrott zerfetzt",
				"%1$s-t szétszaggatta az űrszemét");
		add(rows, "death.attack.intersolarsystem.orbital_debris.player",
				"%1$s was shredded by orbital debris whilst fighting %2$s",
				"%1$s wurde im Kampf gegen %2$s von Weltraumschrott zerfetzt",
				"%1$s-t szétszaggatta az űrszemét %2$s ellen harcolva");
		add(rows, "mothership.intersolarsystem.fault.coolant",
				"reactor coolant leak",
				"Kühlmittelleck am Reaktor",
				"szivárog a reaktor hűtőköre");
		add(rows, "mothership.intersolarsystem.fault.power",
				"power bus burnt out",
				"Energiebus durchgebrannt",
				"kiégett az energiabusz");
		add(rows, "mothership.intersolarsystem.fault.air",
				"air scrubbers losing pressure",
				"Luftwäscher verlieren Druck",
				"a légtisztítók veszítik a nyomást");
		add(rows, "mothership.intersolarsystem.fault_new",
				"FAULT ABOARD: %s. The ship holds course until it is fixed: repair kit, at the helm.",
				"STÖRUNG AN BORD: %s. Das Schiff hält an, bis sie behoben ist: Reparaturset, am Steuer.",
				"HIBA A FEDÉLZETEN: %s. A hajó megáll, amíg meg nem javítják: javítókészlettel, a kormánynál.");
		add(rows, "mothership.intersolarsystem.fault_reminder",
				"Still holding course: %s. Repair kit at the helm.",
				"Hält immer noch an: %s. Reparaturset am Steuer.",
				"Még mindig áll a hajó: %s. Javítókészlet a kormánynál.");
		add(rows, "mothership.intersolarsystem.fault_need_kit",
				"%s: bring a repair kit to the helm",
				"%s: ein Reparaturset zum Steuer bringen",
				"%s: hozz javítókészletet a kormányhoz");
		add(rows, "mothership.intersolarsystem.fault_fixed",
				"Fixed: %s. Back on course.",
				"Behoben: %s. Wieder auf Kurs.",
				"Megjavítva: %s. Folytatjuk az utat.");
		add(rows, "block.intersolarsystem.mars_rock",
				"Martian Basalt",
				"Marsbasalt",
				"Marsi bazalt");
		add(rows, "block.intersolarsystem.mars_regolith",
				"Martian Regolith",
				"Mars-Regolith",
				"Marsi regolit");
		add(rows, "block.intersolarsystem.mars_dust",
				"Martian Dust",
				"Marsstaub",
				"Marsi por");
		add(rows, "block.intersolarsystem.mars_sandstone",
				"Layered Martian Sandstone",
				"Geschichteter Mars-Sandstein",
				"Rétegzett marsi homokkő");
		add(rows, "block.intersolarsystem.hematite_ore",
				"Hematite Spherules",
				"Hämatit-Kügelchen",
				"Hematitgömböcskék");
		add(rows, "block.intersolarsystem.perchlorate_crust",
				"Perchlorate Crust",
				"Perchloratkruste",
				"Perklorátkéreg");
		add(rows, "block.intersolarsystem.mars_ice",
				"Polar Ice",
				"Polareis",
				"Sarki jég");
		add(rows, "subtitles.intersolarsystem.ambient.mars",
				"Dust devil whistles",
				"Staubteufel pfeift",
				"Porördög süvít");
		add(rows, "message.intersolarsystem.mars.landed",
				"Touchdown on Mars, Jezero crater. The Ark-2 colony is just to the north. Suit up: the air is a hundredth of Earth's, and carbon dioxide",
				"Aufsetzen auf dem Mars, Jezero-Krater. Die Ark-2-Kolonie liegt nördlich. Raumanzug anlegen: die Luft ist ein Hundertstel der irdischen, und Kohlendioxid",
				"Leszállás a Marson, a Jezero-kráterben. A Bárka-2 kolónia északra van. Vedd fel a ruhát: a levegő a földinek századrésze, és szén-dioxid");
		add(rows, "message.intersolarsystem.nav.blocked.engine_tier",
				"The ship's engines cannot make that journey: Mars needs the fusion drive (engine tier 3)",
				"Die Triebwerke schaffen diese Reise nicht: Für den Mars braucht es den Fusionsantrieb (Triebwerksstufe 3)",
				"A hajtóművek ezt az utat nem bírják: a Marshoz fúziós hajtómű kell (3-as szint)");
		add(rows, "item.intersolarsystem.oxygen_canister",
				"Oxygen Canister",
				"Sauerstoffkanister",
				"Oxigénpalack");
		add(rows, "item.intersolarsystem.rover_memory_core",
				"Rover Memory Core",
				"Rover-Speicherkern",
				"Rover-memóriamag");
		add(rows, "tooltip.intersolarsystem.oxygen_canister",
				"Use while wearing the space suit: refills a third of its tank. Made from perchlorate (Mars), ilmenite (the Moon) or polar ice.",
				"Mit angelegtem Raumanzug benutzen: füllt ein Drittel des Tanks. Aus Perchlorat (Mars), Ilmenit (Mond) oder Polareis.",
				"Felvett űrruhában használd: a tartály harmadát tölti fel. Perklorátból (Mars), ilmenitből (Hold) vagy sarki jégből készül.");
		add(rows, "tooltip.intersolarsystem.rover_memory_core",
				"2.1 GB that nobody wrote. Warm to the touch. \"Take it to Earth, not to the wall.\"",
				"2,1 GB, die niemand geschrieben hat. Fühlt sich warm an. „Bring ihn zur Erde, nicht zur Wand.“",
				"2,1 GB, amit senki nem írt. Meleg tapintású. „A Földre vidd, ne a falhoz.”");
		add(rows, "message.intersolarsystem.oxygen_refilled",
				"Suit oxygen: %s%%",
				"Anzugsauerstoff: %s%%",
				"Ruha oxigénje: %s%%");
		add(rows, "weather.intersolarsystem.mars.storm_coming",
				"A dust storm is coming in %s s. Solar power will drop to a quarter.",
				"Ein Staubsturm zieht in %s s auf. Solarstrom sinkt auf ein Viertel.",
				"%s mp múlva porvihar érkezik. A napelemek a negyedére esnek vissza.");
		add(rows, "weather.intersolarsystem.mars.storm",
				"DUST STORM. Outside you are slowed and the panels give little power.",
				"STAUBSTURM. Draußen bist du langsamer und die Paneele liefern kaum Strom.",
				"PORVIHAR. Odakint lassabb vagy, és a napelemek alig termelnek.");
		add(rows, "weather.intersolarsystem.mars.storm_over",
				"The dust storm has passed.",
				"Der Staubsturm ist vorüber.",
				"A porvihar elvonult.");
		add(rows, "body.intersolarsystem.mothership",
				"Mothership (hangar)",
				"Mutterschiff (Hangar)",
				"Anyahajó (hangár)");
		add(rows, "screen.intersolarsystem.nav.status.dock",
				"dock",
				"andocken",
				"dokkolás");
		add(rows, "screen.intersolarsystem.nav.dock",
				"Dock at the mothership's side port: %s",
				"Am Seitenport des Mutterschiffs andocken: %s",
				"Dokkolás az anyahajó oldalsó dokkolóportján: %s");
		add(rows, "screen.intersolarsystem.nav.docked_here",
				"Docked at the mothership. Below: the body it orbits.",
				"Am Mutterschiff angedockt. Darunter: der Himmelskörper, den es umkreist.",
				"Az anyahajóhoz dokkolva. Alattad: az égitest, amely körül kering.");
		add(rows, "screen.intersolarsystem.nav.no_mothership",
				"No mothership in reach (not built, or under way).",
				"Kein Mutterschiff in Reichweite (nicht gebaut oder unterwegs).",
				"Nincs elérhető anyahajó (nincs megépítve, vagy úton van).");
		add(rows, "screen.intersolarsystem.nav.mothership_elsewhere",
				"The mothership orbits another body.",
				"Das Mutterschiff umkreist einen anderen Himmelskörper.",
				"Az anyahajó egy másik égitest körül kering.");
		add(rows, "screen.intersolarsystem.nav.needs_mothership",
				"Beyond the Moon the small ship only flies from the mothership: bring it into orbit of %s, dock, and land from there.",
				"Jenseits des Mondes fliegt das kleine Schiff nur vom Mutterschiff aus: bring es in die Umlaufbahn von %s, docke an und lande von dort.",
				"A Holdon túl a kishajó csak az anyahajóról repül: vidd az anyahajót %s pályájára, dokkolj, és onnan szállj le.");
		add(rows, "message.intersolarsystem.mothership.docked",
				"Docked at the mothership's side port. The gangway leads into the lower deck.",
				"Am Seitenport des Mutterschiffs angedockt. Der Gang führt aufs Unterdeck.",
				"Dokkoltunk az anyahajó oldalsó portjánál. Az átjáró az alsó fedélzetre vezet.");
		add(rows, "mothership.intersolarsystem.place.mars_orbit",
				"Mars orbit",
				"Marsumlaufbahn",
				"Mars körüli pálya");
		add(rows, "mothership.intersolarsystem.course_time",
				"Course: %s (%s)",
				"Kurs: %s (%s)",
				"Irány: %s (%s)");
		add(rows, "mothership.intersolarsystem.needs_tier",
				"The engines are not up to it: tier %s drive needed (install a drive kit at the helm)",
				"Die Triebwerke schaffen das nicht: Antriebsstufe %s nötig (Antriebsset am Steuer einbauen)",
				"A hajtóművek ezt nem bírják: %s. szintű hajtás kell (szereld be a készletet a kormánynál)");
		add(rows, "mothership.intersolarsystem.drive_upgraded",
				"Mothership drive upgraded to tier %s",
				"Antrieb des Mutterschiffs auf Stufe %s verbessert",
				"Az anyahajó hajtása %s. szintre fejlesztve");
		add(rows, "item.intersolarsystem.plasma_drive_kit",
				"Plasma Drive Kit (tier 4, mothership)",
				"Plasmaantriebsset (Stufe 4, Mutterschiff)",
				"Plazmahajtómű-készlet (4. szint, anyahajó)");
		add(rows, "block.intersolarsystem.venus_basalt",
				"Venusian Basalt",
				"Venusbasalt",
				"Vénuszi bazalt");
		add(rows, "block.intersolarsystem.venus_regolith",
				"Venusian Regolith",
				"Venus-Regolith",
				"Vénuszi regolit");
		add(rows, "block.intersolarsystem.sulfur_crust",
				"Sulfur Crust",
				"Schwefelkruste",
				"Kénkéreg");
		add(rows, "block.intersolarsystem.mercury_rock",
				"Mercurian Rock",
				"Merkurgestein",
				"Merkúri kőzet");
		add(rows, "block.intersolarsystem.mercury_regolith",
				"Mercurian Regolith",
				"Merkur-Regolith",
				"Merkúri regolit");
		add(rows, "block.intersolarsystem.hollow_crust",
				"Hollows Crust",
				"Mulden-Kruste",
				"Mélyedéskéreg");
		add(rows, "block.intersolarsystem.ceres_clay",
				"Cerean Clay",
				"Ceres-Ton",
				"Ceresi agyag");
		add(rows, "block.intersolarsystem.ceres_ice",
				"Cerean Ice",
				"Ceres-Eis",
				"Ceresi jég");
		add(rows, "block.intersolarsystem.carbonate_salt",
				"Carbonate Salt",
				"Karbonatsalz",
				"Karbonátsó");
		add(rows, "block.intersolarsystem.chondrite",
				"Chondrite",
				"Chondrit",
				"Kondrit");
		add(rows, "block.intersolarsystem.carbonaceous_rock",
				"Carbonaceous Rock",
				"Kohliges Gestein",
				"Széntartalmú kőzet");
		add(rows, "block.intersolarsystem.nickel_iron_ore",
				"Nickel-Iron Ore",
				"Nickel-Eisen-Erz",
				"Nikkel-vas érc");
		add(rows, "block.intersolarsystem.iridium_ore",
				"Iridium Ore",
				"Iridiumerz",
				"Irídiumérc");
		add(rows, "block.intersolarsystem.ammonia_cloud",
				"Ammonia Cloud",
				"Ammoniakwolke",
				"Ammóniafelhő");
		add(rows, "block.intersolarsystem.sulfide_cloud",
				"Hydrosulfide Cloud",
				"Hydrosulfidwolke",
				"Hidroszulfid-felhő");
		add(rows, "block.intersolarsystem.water_cloud",
				"Water Cloud",
				"Wasserwolke",
				"Vízfelhő");
		add(rows, "block.intersolarsystem.storm_cloud",
				"Great Red Spot Cloud",
				"Wolke des Großen Roten Flecks",
				"A Nagy Vörös Folt felhője");
		add(rows, "block.intersolarsystem.metallic_hydrogen",
				"Metallic Hydrogen Crystal",
				"Metallischer Wasserstoff",
				"Fémes hidrogén kristály");
		add(rows, "block.intersolarsystem.sulfur_plain",
				"Ionian Sulfur",
				"Io-Schwefel",
				"Iói kén");
		add(rows, "block.intersolarsystem.io_silicate",
				"Ionian Silicate Rock",
				"Io-Silikatgestein",
				"Iói szilikátkőzet");
		add(rows, "block.intersolarsystem.so2_frost",
				"Sulfur Dioxide Frost",
				"Schwefeldioxid-Reif",
				"Kén-dioxid dér");
		add(rows, "block.intersolarsystem.europa_ice",
				"Europan Ice",
				"Europa-Eis",
				"Európai jég");
		add(rows, "block.intersolarsystem.lineae_ice",
				"Lineae Ice",
				"Lineae-Eis",
				"Vonalas jég");
		add(rows, "block.intersolarsystem.europa_salt",
				"Europan Salt",
				"Europa-Salz",
				"Európai só");
		add(rows, "block.intersolarsystem.microbial_mat",
				"Microbial Mat",
				"Mikrobenmatte",
				"Mikrobaszőnyeg");
		add(rows, "item.intersolarsystem.iridium_ingot",
				"Iridium Ingot",
				"Iridiumbarren",
				"Irídiumrúd");
		add(rows, "item.intersolarsystem.thermal_module",
				"Suit Module: Heat Shield",
				"Anzugmodul: Hitzeschild",
				"Ruhamodul: hőpajzs");
		add(rows, "item.intersolarsystem.pressure_module",
				"Suit Module: Pressure Shell",
				"Anzugmodul: Druckhülle",
				"Ruhamodul: nyomásálló réteg");
		add(rows, "item.intersolarsystem.radiation_module",
				"Suit Module: Radiation Shielding",
				"Anzugmodul: Strahlenschutz",
				"Ruhamodul: sugárvédelem");
		add(rows, "item.intersolarsystem.tank_module",
				"Suit Module: Extended Tank",
				"Anzugmodul: Großer Tank",
				"Ruhamodul: nagy tartály");
		add(rows, "body.intersolarsystem.asteroid_belt",
				"Asteroid Belt",
				"Asteroidengürtel",
				"Kisbolygóöv");
		add(rows, "body.intersolarsystem.io",
				"Io",
				"Io",
				"Io");
		add(rows, "body.intersolarsystem.europa",
				"Europa",
				"Europa",
				"Európa");
		add(rows, "mothership.intersolarsystem.place.mercury_orbit",
				"Mercury orbit",
				"Merkurumlaufbahn",
				"Merkúr körüli pálya");
		add(rows, "mothership.intersolarsystem.place.venus_orbit",
				"Venus orbit",
				"Venusumlaufbahn",
				"Vénusz körüli pálya");
		add(rows, "mothership.intersolarsystem.place.asteroid_belt_orbit",
				"Asteroid Belt (Ceres)",
				"Asteroidengürtel (Ceres)",
				"Kisbolygóöv (Ceres)");
		add(rows, "mothership.intersolarsystem.place.jupiter_orbit",
				"Jupiter orbit",
				"Jupiterumlaufbahn",
				"Jupiter körüli pálya");
		add(rows, "message.intersolarsystem.landed.venus",
				"Docked at the Aphrodite cloud city, 55 km above the surface of Venus (%s, %s). Below the clouds: 460 °C and 92 bar.",
				"An der Wolkenstadt Aphrodite angelegt, 55 km über der Venusoberfläche (%s, %s). Unter den Wolken: 460 °C und 92 bar.",
				"Kikötöttünk az Aphrodite felhővárosnál, 55 km-rel a Vénusz felszíne fölött (%s, %s). A felhők alatt: 460 °C és 92 bar.");
		add(rows, "message.intersolarsystem.landed.mercury",
				"Landed in the shadow of Sunshade Base on Mercury (%s, %s). Mind the sun and the flare warnings.",
				"Im Schatten der Sunshade-Basis auf dem Merkur gelandet (%s, %s). Achte auf die Sonne und die Flare-Warnungen.",
				"Leszálltunk a Merkúron, a Sunshade bázis árnyékában (%s, %s). Vigyázz a napra és a napkitörés-figyelmeztetésekre.");
		add(rows, "message.intersolarsystem.landed.ceres",
				"Landed by Occator crater on Ceres (%s, %s).",
				"Am Krater Occator auf Ceres gelandet (%s, %s).",
				"Leszálltunk a Ceresen, az Occator-kráter mellett (%s, %s).");
		add(rows, "message.intersolarsystem.landed.asteroid_belt",
				"Docked at the Vesta Mining Outpost in the asteroid belt (%s, %s). Weightless: clip your tether.",
				"An der Bergbaustation Vesta im Asteroidengürtel angedockt (%s, %s). Schwerelos: Sicherungsleine einklinken.",
				"Kikötöttünk a Vesta bányászállomásnál a kisbolygóövben (%s, %s). Súlytalanság: akaszd be a biztosítókötelet.");
		add(rows, "message.intersolarsystem.landed.jupiter",
				"Docked at the Zephyr aerostat above Jupiter's ammonia clouds (%s, %s). There is no ground. The deeper, the richer, and the deadlier.",
				"Am Aerostat Zephyr über Jupiters Ammoniakwolken angedockt (%s, %s). Es gibt keinen Boden. Je tiefer, desto reicher und tödlicher.",
				"Kikötöttünk a Zephyr aerosztátnál a Jupiter ammóniafelhői fölött (%s, %s). Nincs talaj. Minél mélyebbre, annál értékesebb és halálosabb.");
		add(rows, "message.intersolarsystem.landed.io",
				"Landed on Io by the Loki observatory (%s, %s). Jupiter's radiation: stay under cover without shielding.",
				"Auf Io beim Loki-Observatorium gelandet (%s, %s). Jupiters Strahlung: ohne Abschirmung in Deckung bleiben.",
				"Leszálltunk az Ión, a Loki obszervatóriumnál (%s, %s). Jupiter sugárzása: árnyékolás nélkül maradj fedezékben.");
		add(rows, "message.intersolarsystem.landed.europa",
				"Landed on Europa by the Thera drill station (%s, %s). Under the ice: an ocean.",
				"Auf Europa bei der Bohrstation Thera gelandet (%s, %s). Unter dem Eis: ein Ozean.",
				"Leszálltunk az Európán, a Thera fúróállomásnál (%s, %s). A jég alatt: óceán.");
		add(rows, "suit.intersolarsystem.module.wear_suit",
				"Put on the space suit to fit a module.",
				"Zieh den Raumanzug an, um ein Modul einzubauen.",
				"Vedd fel az űrruhát a modul beszereléséhez.");
		add(rows, "suit.intersolarsystem.module.already",
				"The suit already has the %s.",
				"Der Anzug hat bereits: %s.",
				"A ruhán már van: %s.");
		add(rows, "suit.intersolarsystem.module.fitted",
				"Fitted: %s.",
				"Eingebaut: %s.",
				"Beszerelve: %s.");
		add(rows, "suit.intersolarsystem.module.thermal",
				"heat shield",
				"Hitzeschild",
				"hőpajzs");
		add(rows, "suit.intersolarsystem.module.pressure",
				"pressure shell",
				"Druckhülle",
				"nyomásálló héj");
		add(rows, "suit.intersolarsystem.module.radiation",
				"radiation shielding",
				"Strahlenschutz",
				"sugárvédelem");
		add(rows, "suit.intersolarsystem.module.tank",
				"extended tank",
				"Zusatztank",
				"kiegészítő tartály");
		add(rows, "hud.intersolarsystem.module.thermal",
				"◆ THERMAL",
				"◆ THERMO",
				"◆ HŐ");
		add(rows, "hud.intersolarsystem.module.pressure",
				"◆ PRESSURE",
				"◆ DRUCK",
				"◆ NYOMÁS");
		add(rows, "hud.intersolarsystem.module.radiation",
				"◆ RAD",
				"◆ STRAHL",
				"◆ SUGÁR");
		add(rows, "hud.intersolarsystem.module.tank",
				"◆ TANK+",
				"◆ TANK+",
				"◆ TARTÁLY+");
		add(rows, "hazard.intersolarsystem.none",
				"-",
				"-",
				"-");
		add(rows, "hazard.intersolarsystem.acid",
				"SULPHURIC ACID: SUIT CORRODING",
				"SCHWEFELSÄURE: ANZUG KORRODIERT",
				"KÉNSAV: A RUHA KORRODÁL");
		add(rows, "hazard.intersolarsystem.venus_surface",
				"460 °C · 92 BAR",
				"460 °C · 92 BAR",
				"460 °C · 92 BAR");
		add(rows, "hazard.intersolarsystem.sun_heat",
				"SUNLIT SIDE: 430 °C",
				"SONNENSEITE: 430 °C",
				"NAPOS OLDAL: 430 °C");
		add(rows, "hazard.intersolarsystem.night_cold",
				"NIGHT SIDE: -180 °C",
				"NACHTSEITE: -180 °C",
				"ÉJSZAKAI OLDAL: -180 °C");
		add(rows, "hazard.intersolarsystem.flare_warning",
				"SOLAR FLARE INCOMING: TAKE COVER",
				"SONNENERUPTION NAHT: IN DECKUNG",
				"NAPKITÖRÉS ÉRKEZIK: FEDEZÉKBE");
		add(rows, "hazard.intersolarsystem.flare",
				"SOLAR FLARE",
				"SONNENERUPTION",
				"NAPKITÖRÉS");
		add(rows, "hazard.intersolarsystem.radiation",
				"RADIATION: NO SHIELDING",
				"STRAHLUNG: KEINE ABSCHIRMUNG",
				"SUGÁRZÁS: NINCS ÁRNYÉKOLÁS");
		add(rows, "hazard.intersolarsystem.jupiter_pressure",
				"CRUSHING PRESSURE",
				"ERDRÜCKENDER DRUCK",
				"ZÚZÓ NYOMÁS");
		add(rows, "hazard.intersolarsystem.jupiter_heat",
				"PRESSURE AND HEAT",
				"DRUCK UND HITZE",
				"NYOMÁS ÉS HŐSÉG");
		add(rows, "hazard.intersolarsystem.jupiter_death",
				"NO RETURN",
				"KEINE RÜCKKEHR",
				"NINCS VISSZAÚT");
		add(rows, "death.attack.intersolarsystem.heat",
				"%1$s was cooked alive",
				"%1$s wurde lebendig gegart",
				"%1$s élve megfőtt");
		add(rows, "death.attack.intersolarsystem.heat.player",
				"%1$s was cooked alive whilst fighting %2$s",
				"%1$s wurde im Kampf mit %2$s lebendig gegart",
				"%1$s élve megfőtt, miközben %2$s ellen harcolt");
		add(rows, "death.attack.intersolarsystem.crushing",
				"%1$s was crushed by the atmosphere",
				"%1$s wurde von der Atmosphäre zerquetscht",
				"%1$s-t összeroppantotta a légkör");
		add(rows, "death.attack.intersolarsystem.crushing.player",
				"%1$s was crushed by the atmosphere whilst fighting %2$s",
				"%1$s wurde im Kampf mit %2$s von der Atmosphäre zerquetscht",
				"%1$s-t összeroppantotta a légkör, miközben %2$s ellen harcolt");
		add(rows, "death.attack.intersolarsystem.radiation",
				"%1$s received a lethal dose",
				"%1$s erhielt eine tödliche Dosis",
				"%1$s halálos dózist kapott");
		add(rows, "death.attack.intersolarsystem.radiation.player",
				"%1$s received a lethal dose whilst fighting %2$s",
				"%1$s erhielt im Kampf mit %2$s eine tödliche Dosis",
				"%1$s halálos dózist kapott, miközben %2$s ellen harcolt");
		add(rows, "venus.intersolarsystem.lift_down",
				"The lift drops through the clouds: 55 km, eleven minutes. The hull groans as the pressure builds.",
				"Der Aufzug fällt durch die Wolken: 55 km, elf Minuten. Die Hülle ächzt unter dem steigenden Druck.",
				"A lift lezuhan a felhőkön át: 55 km, tizenegy perc. A burkolat nyög, ahogy nő a nyomás.");
		add(rows, "venus.intersolarsystem.lift_up",
				"The lift climbs back up to Aphrodite.",
				"Der Aufzug steigt zurück nach Aphrodite.",
				"A lift visszakapaszkodik az Aphroditéhoz.");
		add(rows, "wake.intersolarsystem.ark1.accepted",
				"> WAKE CODES ACCEPTED. Colony wake sequence started.",
				"> WECKCODES AKZEPTIERT. Weckablauf der Kolonie gestartet.",
				"> ÉBRESZTŐKÓDOK ELFOGADVA. A kolónia ébresztési sorozata elindult.");
		add(rows, "wake.intersolarsystem.ark1.thawing",
				"> Thawing... pod heaters on... circulation priming...",
				"> Auftauen... Kapselheizungen an... Kreislauf wird vorbereitet...",
				"> Kiolvasztás... kapszulafűtés be... keringés indítása...");
		add(rows, "wake.intersolarsystem.ark1.pod",
				"> POD %s ........ NO LIFE SIGNS",
				"> KAPSEL %s ...... KEINE LEBENSZEICHEN",
				"> KAPSZULA %s .... NINCS ÉLETJEL");
		add(rows, "wake.intersolarsystem.ark1.all",
				"> PODS 001-380 ... NO LIFE SIGNS. Wake sequence aborted.",
				"> KAPSELN 001-380 . KEINE LEBENSZEICHEN. Weckablauf abgebrochen.",
				"> KAPSZULÁK 001-380  NINCS ÉLETJEL. Az ébresztés megszakítva.");
		add(rows, "wake.intersolarsystem.ark1.message",
				"One stored message from the watch officer.",
				"Eine gespeicherte Nachricht des Wachoffiziers.",
				"Egy tárolt üzenet az ügyeletes tiszttől.");
		add(rows, "jezero.intersolarsystem.whisper.0",
				"...open...",
				"...öffne...",
				"...nyisd...");
		add(rows, "jezero.intersolarsystem.whisper.1",
				"...you came on a ship...",
				"...du kamst mit einem Schiff...",
				"...hajóval jöttél...");
		add(rows, "jezero.intersolarsystem.whisper.2",
				"...the soil was ours first...",
				"...der Boden war zuerst unser...",
				"...a talaj előbb a miénk volt...");
		add(rows, "jezero.intersolarsystem.whisper.3",
				"[signal on the suit channel: no source]",
				"[Signal auf dem Anzugkanal: keine Quelle]",
				"[jel a ruha csatornáján: nincs forrás]");
		add(rows, "jezero.intersolarsystem.whisper.4",
				"...grey... grey... grey...",
				"...grau... grau... grau...",
				"...szürke... szürke... szürke...");
		add(rows, "jezero.intersolarsystem.core_answers",
				"The memory core grows warm in your hand. The seam answers it.",
				"Der Speicherkern wird warm in deiner Hand. Der Spalt antwortet ihm.",
				"A memóriamag felmelegszik a kezedben. A rés válaszol neki.");
		add(rows, "block.intersolarsystem.ganymede_dark_ice",
				"Dark Ganymedean Ice",
				"Dunkles Ganymed-Eis",
				"Sötét ganümédészi jég");
		add(rows, "block.intersolarsystem.grooved_ice",
				"Grooved Ice",
				"Rilleneis",
				"Barázdás jég");
		add(rows, "block.intersolarsystem.ganymede_frost",
				"Polar Frost",
				"Polarreif",
				"Sarki dér");
		add(rows, "block.intersolarsystem.callisto_regolith",
				"Callistoan Regolith",
				"Kallisto-Regolith",
				"Kallisztói regolit");
		add(rows, "block.intersolarsystem.callisto_ice",
				"Callistoan Ice",
				"Kallisto-Eis",
				"Kallisztói jég");
		add(rows, "block.intersolarsystem.pinnacle_frost",
				"Pinnacle Frost",
				"Zinnenreif",
				"Tüskedér");
		add(rows, "block.intersolarsystem.saturn_haze",
				"Saturnian Haze",
				"Saturn-Dunst",
				"Szaturnuszi pára");
		add(rows, "block.intersolarsystem.saturn_belt_cloud",
				"Saturnian Belt Cloud",
				"Saturn-Bandwolke",
				"Szaturnuszi sávfelhő");
		add(rows, "block.intersolarsystem.hexagon_storm_cloud",
				"Hexagon Storm Cloud",
				"Hexagon-Sturmwolke",
				"Hatszögvihar-felhő");
		add(rows, "block.intersolarsystem.ring_ice",
				"Ring Ice",
				"Ringeis",
				"Gyűrűjég");
		add(rows, "block.intersolarsystem.dusty_ring_ice",
				"Dusty Ring Ice",
				"Staubiges Ringeis",
				"Poros gyűrűjég");
		add(rows, "block.intersolarsystem.deuterium_ice",
				"Heavy-Water Ice",
				"Schwerwassereis",
				"Nehézvízjég");
		add(rows, "block.intersolarsystem.tholin_sand",
				"Tholin Sand",
				"Tholin-Sand",
				"Tolinhomok");
		add(rows, "block.intersolarsystem.titan_bedrock_ice",
				"Titanian Ice Bedrock",
				"Titan-Eisgestein",
				"Titáni jég-alapkőzet");
		add(rows, "block.intersolarsystem.hydrocarbon_sludge",
				"Hydrocarbon Sludge",
				"Kohlenwasserstoffschlamm",
				"Szénhidrogén-iszap");
		add(rows, "block.intersolarsystem.cryolava_ice",
				"Cryolava Ice",
				"Kryolava-Eis",
				"Krioláva-jég");
		add(rows, "block.intersolarsystem.enceladus_snow",
				"Geyser Snow",
				"Geysirschnee",
				"Gejzírhó");
		add(rows, "block.intersolarsystem.enceladus_ice",
				"Enceladan Ice",
				"Enceladus-Eis",
				"Enceladusi jég");
		add(rows, "block.intersolarsystem.fissure_ice",
				"Tiger Stripe Ice",
				"Tigerstreifen-Eis",
				"Tigriscsík-jég");
		add(rows, "block.intersolarsystem.vent_colony",
				"Vent Colony",
				"Schlotkolonie",
				"Kürtőtelep");
		add(rows, "block.intersolarsystem.uranus_methane_cloud",
				"Uranian Methane Cloud",
				"Uranus-Methanwolke",
				"Uránuszi metánfelhő");
		add(rows, "block.intersolarsystem.deep_sulfide_cloud",
				"Hydrogen Sulfide Cloud",
				"Schwefelwasserstoffwolke",
				"Kén-hidrogén-felhő");
		add(rows, "block.intersolarsystem.diamond_hail",
				"Diamond Hail",
				"Diamantenhagel",
				"Gyémántjégeső");
		add(rows, "block.intersolarsystem.miranda_ice",
				"Mirandan Ice",
				"Miranda-Eis",
				"Mirandai jég");
		add(rows, "block.intersolarsystem.corona_ice",
				"Corona Ice",
				"Koronaeis",
				"Koronajég");
		add(rows, "block.intersolarsystem.scarp_ice",
				"Scarp Ice",
				"Steilwandeis",
				"Szirtjég");
		add(rows, "block.intersolarsystem.titania_ice",
				"Titania Ice",
				"Titania-Eis",
				"Titániai jég");
		add(rows, "block.intersolarsystem.titania_frost",
				"Carbon Dioxide Frost",
				"Kohlendioxidreif",
				"Szén-dioxid dér");
		add(rows, "block.intersolarsystem.neptune_methane_cloud",
				"Neptunian Methane Cloud",
				"Neptun-Methanwolke",
				"Neptunuszi metánfelhő");
		add(rows, "block.intersolarsystem.dark_spot_cloud",
				"Dark Spot Cloud",
				"Wolke des Dunklen Flecks",
				"A Sötét Folt felhője");
		add(rows, "block.intersolarsystem.nitrogen_ice",
				"Nitrogen Ice",
				"Stickstoffeis",
				"Nitrogénjég");
		add(rows, "block.intersolarsystem.cantaloupe_ice",
				"Cantaloupe Terrain Ice",
				"Kantalupen-Eis",
				"Sárgadinnyehéj-jég");
		add(rows, "block.intersolarsystem.geyser_soot",
				"Geyser Soot",
				"Geysirruß",
				"Gejzírkorom");
		add(rows, "block.intersolarsystem.nameless_rock",
				"Dark Moon Rock",
				"Dunkles Mondgestein",
				"Sötét holdkőzet");
		add(rows, "block.intersolarsystem.silent_crystal",
				"Silent Crystal",
				"Stummer Kristall",
				"Néma kristály");
		add(rows, "block.intersolarsystem.geyser_vent",
				"Geyser Vent",
				"Geysirschlot",
				"Gejzírkürtő");
		add(rows, "block.intersolarsystem.nitrogen_geyser",
				"Nitrogen Geyser",
				"Stickstoffgeysir",
				"Nitrogéngejzír");
		add(rows, "block.intersolarsystem.dragonfly_flight_computer",
				"Dragonfly Flight Computer",
				"Dragonfly-Flugrechner",
				"Dragonfly fedélzeti számítógép");
		add(rows, "item.intersolarsystem.biosample",
				"Enceladan Biosample",
				"Enceladus-Bioprobe",
				"Enceladusi biominta");
		add(rows, "item.intersolarsystem.tholin_resin",
				"Tholin Resin",
				"Tholin-Harz",
				"Tolingyanta");
		add(rows, "item.intersolarsystem.metallic_hydrogen_drive_kit",
				"Metallic Hydrogen Drive Kit (tier 5, mothership)",
				"Metallwasserstoff-Antriebsset (Stufe 5, Mutterschiff)",
				"Fémeshidrogén-hajtómű készlet (5. szint, anyahajó)");
		add(rows, "item.intersolarsystem.deuterium_drive_kit",
				"Deuterium Torch Drive Kit (tier 6, mothership)",
				"Deuterium-Fackelantriebsset (Stufe 6, Mutterschiff)",
				"Deutérium-fáklyahajtómű készlet (6. szint, anyahajó)");
		add(rows, "item.intersolarsystem.turbo_drive_kit",
				"Turbo Drive Kit (tier 7, mothership)",
				"Turboantriebsset (Stufe 7, Mutterschiff)",
				"Turbóhajtómű-készlet (7. szint, anyahajó)");
		add(rows, "body.intersolarsystem.ganymede",
				"Ganymede",
				"Ganymed",
				"Ganümédész");
		add(rows, "body.intersolarsystem.callisto",
				"Callisto",
				"Kallisto",
				"Kallisztó");
		add(rows, "body.intersolarsystem.saturn_rings",
				"Saturn's Rings",
				"Saturnringe",
				"A Szaturnusz gyűrűi");
		add(rows, "body.intersolarsystem.titan",
				"Titan",
				"Titan",
				"Titán");
		add(rows, "body.intersolarsystem.enceladus",
				"Enceladus",
				"Enceladus",
				"Enceladus");
		add(rows, "body.intersolarsystem.miranda",
				"Miranda",
				"Miranda",
				"Miranda");
		add(rows, "body.intersolarsystem.titania",
				"Titania",
				"Titania",
				"Titánia");
		add(rows, "body.intersolarsystem.triton",
				"Triton",
				"Triton",
				"Triton");
		add(rows, "body.intersolarsystem.nameless",
				"S/2041 N 1 (no name)",
				"S/2041 N 1 (ohne Namen)",
				"S/2041 N 1 (névtelen)");
		add(rows, "mothership.intersolarsystem.place.saturn_orbit",
				"Saturn orbit",
				"Saturnumlaufbahn",
				"Szaturnusz-pálya");
		add(rows, "mothership.intersolarsystem.place.uranus_orbit",
				"Uranus orbit",
				"Uranusumlaufbahn",
				"Uránusz-pálya");
		add(rows, "mothership.intersolarsystem.place.neptune_orbit",
				"Neptune orbit",
				"Neptunumlaufbahn",
				"Neptunusz-pálya");
		add(rows, "mothership.intersolarsystem.turbo_installed",
				"The turbo drive is in. It hums at a pitch nobody can hear. It was built for the Oort cloud, and for what lies past it.",
				"Der Turboantrieb ist eingebaut. Er summt in einer Tonhöhe, die niemand hört. Er wurde für die Oortsche Wolke gebaut und für das, was dahinter liegt.",
				"A turbóhajtómű a helyén van. Olyan hangon zümmög, amit senki sem hall. Az Oort-felhőhöz építették, és ahhoz, ami azon túl van.");
		add(rows, "nav.intersolarsystem.discovered",
				"New entry on the navigation console: %s (from Neptune's orbit)",
				"Neuer Eintrag in der Navigationskonsole: %s (von der Neptunumlaufbahn)",
				"Új bejegyzés a navigációs konzolon: %s (a Neptunusz pályájáról)");
		add(rows, "hazard.intersolarsystem.cryo_cold",
				"DEEP COLD: -180 °C AND BELOW",
				"TIEFKÄLTE: -180 °C UND KÄLTER",
				"MÉLYHIDEG: -180 °C ÉS ALATTA");
		add(rows, "hazard.intersolarsystem.extreme_cold",
				"EXTREME COLD: -235 °C",
				"EXTREME KÄLTE: -235 °C",
				"SZÉLSŐSÉGES HIDEG: -235 °C");
		add(rows, "hazard.intersolarsystem.ring_storm_warning",
				"RING STORM COMING: GET INSIDE",
				"RINGSTURM NAHT: HINEIN",
				"GYŰRŰVIHAR ÉRKEZIK: BE A FEDEZÉKBE");
		add(rows, "hazard.intersolarsystem.ring_storm",
				"RING STORM: ICE AND DUST",
				"RINGSTURM: EIS UND STAUB",
				"GYŰRŰVIHAR: JÉG ÉS POR");
		add(rows, "death.attack.intersolarsystem.frostbite",
				"%1$s froze solid",
				"%1$s ist steif gefroren",
				"%1$s csonttá fagyott");
		add(rows, "death.attack.intersolarsystem.frostbite.player",
				"%1$s froze solid whilst fighting %2$s",
				"%1$s ist im Kampf mit %2$s steif gefroren",
				"%1$s csonttá fagyott, miközben %2$s ellen harcolt");
		add(rows, "titan.intersolarsystem.dragonfly_repaired",
				"Dragonfly's flight computer wakes up: the rotors spin up for a test, then idle. It will hop you between Titan's sites.",
				"Dragonflys Flugrechner erwacht: die Rotoren drehen zum Test hoch, dann im Leerlauf. Er fliegt dich zwischen Titans Orten.",
				"A Dragonfly fedélzeti számítógépe magához tér: a rotorok tesztre felpörögnek, aztán alapjáraton járnak. Átrepít a Titán helyszínei között.");
		add(rows, "titan.intersolarsystem.dragonfly_dead",
				"The flight computer is dead. A repair kit might wake it.",
				"Der Flugrechner ist tot. Ein Reparaturset könnte ihn wecken.",
				"A fedélzeti számítógép halott. Egy javítókészlet talán felébreszti.");
		add(rows, "titan.intersolarsystem.dragonfly_hop",
				"Dragonfly lifts you off through the haze to %s and lets you drift down.",
				"Dragonfly trägt dich durch den Dunst zu %s und lässt dich hinabschweben.",
				"A Dragonfly a ködön át elvisz ide: %s, és lassan leereszt.");
		add(rows, "site.intersolarsystem.titan.selk_habitat",
				"the Selk habitat",
				"die Selk-Station",
				"a Selk lakóállomás");
		add(rows, "site.intersolarsystem.titan.huygens",
				"the Huygens lander",
				"den Huygens-Lander",
				"a Huygens leszállóegység");
		add(rows, "site.intersolarsystem.titan.dragonfly",
				"Dragonfly's landing site",
				"Dragonflys Landeplatz",
				"a Dragonfly leszállóhelye");
		add(rows, "site.intersolarsystem.titan.kraken_harbour",
				"Kraken harbour",
				"den Kraken-Hafen",
				"a Kraken-kikötő");
		add(rows, "site.intersolarsystem.titan.sotra_vent",
				"the Sotra cryovolcano",
				"den Kryovulkan Sotra",
				"a Sotra kriovulkán");
		add(rows, "message.intersolarsystem.landed.ganymede",
				"Landed on Ganymede at the Uruk Sulcus camp (%s, %s). Its own magnetic field shields the equator: stay within a thousand blocks of it without radiation shielding.",
				"Auf Ganymed beim Lager Uruk Sulcus gelandet (%s, %s). Sein eigenes Magnetfeld schützt den Äquator: ohne Strahlenschutz bleib innerhalb von tausend Blöcken davon.",
				"Leszálltunk a Ganümédészen, az Uruk Sulcus tábornál (%s, %s). A saját mágneses tere védi az egyenlítőt: sugárvédelem nélkül maradj tőle ezer blokkon belül.");
		add(rows, "message.intersolarsystem.landed.callisto",
				"Landed on Callisto at HOPE base (%s, %s). Outside Jupiter's belts: no radiation here. The fuel depot is west of the pad.",
				"Auf Kallisto bei der HOPE-Basis gelandet (%s, %s). Außerhalb von Jupiters Gürteln: hier keine Strahlung. Das Treibstofflager liegt westlich der Plattform.",
				"Leszálltunk a Kallisztón, a HOPE bázisnál (%s, %s). A Jupiter sugárövein kívül: itt nincs sugárzás. Az üzemanyagtelep a padtól nyugatra van.");
		add(rows, "message.intersolarsystem.landed.saturn",
				"Docked at the Kronos aerostat above Saturn's haze (%s, %s). The polar hexagon is 2.5 km north.",
				"Am Aerostat Kronos über Saturns Dunst angedockt (%s, %s). Das Polarhexagon liegt 2,5 km nördlich.",
				"Kikötöttünk a Kronos aerosztátnál a Szaturnusz párája fölött (%s, %s). A sarki hatszög 2,5 km-re északra van.");
		add(rows, "message.intersolarsystem.landed.saturn_rings",
				"Docked at the Daphnis depot inside Saturn's rings (%s, %s). Weightless. Ring storms come on a schedule: watch the warning.",
				"Am Depot Daphnis in Saturns Ringen angedockt (%s, %s). Schwerelos. Ringstürme kommen nach Plan: achte auf die Warnung.",
				"Kikötöttünk a Daphnis raktárnál a Szaturnusz gyűrűiben (%s, %s). Súlytalanság. A gyűrűviharok menetrend szerint jönnek: figyeld a figyelmeztetést.");
		add(rows, "message.intersolarsystem.landed.titan",
				"Landed on Titan by the Selk habitat (%s, %s). Thick air, a seventh of Earth's gravity: falls are slow. -179 °C.",
				"Auf Titan bei der Selk-Station gelandet (%s, %s). Dichte Luft, ein Siebtel der Erdschwere: Stürze sind langsam. -179 °C.",
				"Leszálltunk a Titánon, a Selk lakóállomásnál (%s, %s). Sűrű levegő, a földi gravitáció hetede: lassan esel. -179 °C.");
		add(rows, "message.intersolarsystem.landed.enceladus",
				"Landed on Enceladus by the Baghdad Sulcus lab (%s, %s). The geysers along the tiger stripes will throw you high.",
				"Auf Enceladus beim Labor Baghdad Sulcus gelandet (%s, %s). Die Geysire an den Tigerstreifen schleudern dich hoch.",
				"Leszálltunk az Enceladuson, a Baghdad Sulcus labornál (%s, %s). A tigriscsíkok gejzírjei magasra repítenek.");
		add(rows, "message.intersolarsystem.landed.uranus",
				"Docked at the Meridian aerostat above Uranus' cyan clouds (%s, %s). The sun here does not move. Diamonds hail far below.",
				"Am Aerostat Meridian über Uranus' cyanfarbenen Wolken angedockt (%s, %s). Die Sonne bewegt sich hier nicht. Tief unten hagelt es Diamanten.",
				"Kikötöttünk a Meridian aerosztátnál az Uránusz ciánkék felhői fölött (%s, %s). A Nap itt nem mozdul. Mélyen lent gyémánt hullik.");
		add(rows, "message.intersolarsystem.landed.miranda",
				"Landed on Miranda on top of Verona Rupes (%s, %s). The tallest cliff in the solar system is a few dozen blocks west.",
				"Auf Miranda oben auf Verona Rupes gelandet (%s, %s). Die höchste Klippe des Sonnensystems ist ein paar Dutzend Blöcke westlich.",
				"Leszálltunk a Mirandán, a Verona Rupes tetején (%s, %s). A Naprendszer legmagasabb szirtje néhány tucat blokkra nyugatra van.");
		add(rows, "message.intersolarsystem.landed.titania",
				"Landed on Titania by Messina station (%s, %s). The rift runs north of here.",
				"Auf Titania bei der Station Messina gelandet (%s, %s). Der Graben verläuft nördlich von hier.",
				"Leszálltunk a Titánián, a Messina állomásnál (%s, %s). A hasadék innen északra fut.");
		add(rows, "message.intersolarsystem.landed.neptune",
				"Docked at the Le Verrier aerostat in Neptune's winds (%s, %s). Crouch to hold on.",
				"Am Aerostat Le Verrier in Neptuns Winden angedockt (%s, %s). Duck dich, um dich festzuhalten.",
				"Kikötöttünk a Le Verrier aerosztátnál a Neptunusz szelében (%s, %s). Guggolj le, hogy megkapaszkodj.");
		add(rows, "message.intersolarsystem.landed.triton",
				"Landed on Triton at Hili outpost (%s, %s). -235 °C: the coldest place we know.",
				"Auf Triton beim Außenposten Hili gelandet (%s, %s). -235 °C: der kälteste Ort, den wir kennen.",
				"Leszálltunk a Tritonon, a Hili előőrsnél (%s, %s). -235 °C: a leghidegebb hely, amit ismerünk.");
		add(rows, "message.intersolarsystem.landed.nameless",
				"Landed on the moon with no name (%s, %s). A beacon is still on. It has not moved in years.",
				"Auf dem Mond ohne Namen gelandet (%s, %s). Ein Peilsender läuft noch. Er hat sich seit Jahren nicht bewegt.",
				"Leszálltunk a névtelen holdon (%s, %s). Egy jeladó még szól. Évek óta nem mozdult.");
		add(rows, "entity.intersolarsystem.rustback_boar",
				"Rustback Boar",
				"Rostrücken-Keiler",
				"Rozsdahátú vaddisznó");
		add(rows, "entity.intersolarsystem.ash_ram",
				"Ash Ram",
				"Aschewidder",
				"Hamugyapjas kos");
		add(rows, "entity.intersolarsystem.acid_toad",
				"Acid Toad",
				"Säurekröte",
				"Savbéka");
		add(rows, "entity.intersolarsystem.acid_glob",
				"Acid Glob",
				"Säureklumpen",
				"Savköpet");
		add(rows, "entity.intersolarsystem.sentry_drone",
				"Sentry Drone",
				"Wachdrohne",
				"Őrdrón");
		add(rows, "entity.intersolarsystem.survivor",
				"Survivor",
				"Überlebender",
				"Túlélő");
		add(rows, "entity.intersolarsystem.rot_hound",
				"Rot Hound",
				"Moderhund",
				"Dögkutya");
		add(rows, "entity.intersolarsystem.scrap_crawler",
				"Scrap Crawler",
				"Schrottkrabbler",
				"Roncsrágó");
		add(rows, "entity.intersolarsystem.dust_moth",
				"Dust Moth",
				"Staubmotte",
				"Pormoly");
		add(rows, "item.intersolarsystem.raw_boar_meat",
				"Raw Boar Meat",
				"Rohes Keilerfleisch",
				"Nyers vaddisznóhús");
		add(rows, "item.intersolarsystem.cooked_boar_meat",
				"Roast Boar Meat",
				"Gebratenes Keilerfleisch",
				"Sült vaddisznóhús");
		add(rows, "item.intersolarsystem.raw_ram_meat",
				"Raw Ram Meat",
				"Rohes Widderfleisch",
				"Nyers kosszelet");
		add(rows, "item.intersolarsystem.cooked_ram_meat",
				"Cooked Ram Meat",
				"Gebratenes Widderfleisch",
				"Sült kosszelet");
		add(rows, "item.intersolarsystem.acid_gland",
				"Acid Gland",
				"Säuredrüse",
				"Savmirigy");
		add(rows, "item.intersolarsystem.acid_glob",
				"Acid Glob",
				"Säureklumpen",
				"Savköpet");
		add(rows, "item.intersolarsystem.rustback_boar_spawn_egg",
				"Rustback Boar Spawn Egg",
				"Rostrücken-Keiler-Spawn-Ei",
				"Rozsdahátú vaddisznó idézőtojás");
		add(rows, "item.intersolarsystem.ash_ram_spawn_egg",
				"Ash Ram Spawn Egg",
				"Aschewidder-Spawn-Ei",
				"Hamugyapjas kos idézőtojás");
		add(rows, "item.intersolarsystem.acid_toad_spawn_egg",
				"Acid Toad Spawn Egg",
				"Säurekröten-Spawn-Ei",
				"Savbéka idézőtojás");
		add(rows, "item.intersolarsystem.sentry_drone_spawn_egg",
				"Sentry Drone Spawn Egg",
				"Wachdrohnen-Spawn-Ei",
				"Őrdrón idézőtojás");
		add(rows, "item.intersolarsystem.survivor_spawn_egg",
				"Survivor Spawn Egg",
				"Überlebenden-Spawn-Ei",
				"Túlélő idézőtojás");
		add(rows, "item.intersolarsystem.rot_hound_spawn_egg",
				"Rot Hound Spawn Egg",
				"Moderhund-Spawn-Ei",
				"Dögkutya idézőtojás");
		add(rows, "item.intersolarsystem.scrap_crawler_spawn_egg",
				"Scrap Crawler Spawn Egg",
				"Schrottkrabbler-Spawn-Ei",
				"Roncsrágó idézőtojás");
		add(rows, "item.intersolarsystem.dust_moth_spawn_egg",
				"Dust Moth Spawn Egg",
				"Staubmotten-Spawn-Ei",
				"Pormoly idézőtojás");
		add(rows, "subtitles.intersolarsystem.creature.boar.ambient",
				"Boar grunts",
				"Keiler grunzt",
				"Vaddisznó röfög");
		add(rows, "subtitles.intersolarsystem.creature.boar.hurt",
				"Boar squeals",
				"Keiler quiekt",
				"Vaddisznó visít");
		add(rows, "subtitles.intersolarsystem.creature.boar.death",
				"Boar dies",
				"Keiler stirbt",
				"Vaddisznó elpusztul");
		add(rows, "subtitles.intersolarsystem.creature.boar.charge",
				"Boar charges",
				"Keiler greift an",
				"Vaddisznó rohamoz");
		add(rows, "subtitles.intersolarsystem.creature.ram.ambient",
				"Ram bleats",
				"Widder blökt",
				"Kos béget");
		add(rows, "subtitles.intersolarsystem.creature.ram.hurt",
				"Ram hurts",
				"Widder wird verletzt",
				"Kos megsérül");
		add(rows, "subtitles.intersolarsystem.creature.ram.death",
				"Ram dies",
				"Widder stirbt",
				"Kos elpusztul");
		add(rows, "subtitles.intersolarsystem.creature.ram.headbutt",
				"Ram butts",
				"Widder stößt zu",
				"Kos öklel");
		add(rows, "subtitles.intersolarsystem.creature.toad.ambient",
				"Toad croaks",
				"Kröte quakt",
				"Béka brekeg");
		add(rows, "subtitles.intersolarsystem.creature.toad.hurt",
				"Toad squeaks",
				"Kröte quiekt",
				"Béka cincog");
		add(rows, "subtitles.intersolarsystem.creature.toad.death",
				"Toad dies",
				"Kröte stirbt",
				"Béka elpusztul");
		add(rows, "subtitles.intersolarsystem.creature.toad.spit",
				"Toad spits acid",
				"Kröte spuckt Säure",
				"Béka savat köp");
		add(rows, "subtitles.intersolarsystem.creature.drone.ambient",
				"Drone hums",
				"Drohne brummt",
				"Drón zúg");
		add(rows, "subtitles.intersolarsystem.creature.drone.alert",
				"Drone locks on",
				"Drohne erfasst Ziel",
				"Drón célra áll");
		add(rows, "subtitles.intersolarsystem.creature.drone.shot",
				"Drone fires",
				"Drohne feuert",
				"Drón tüzel");
		add(rows, "subtitles.intersolarsystem.creature.drone.hurt",
				"Drone clanks",
				"Drohne scheppert",
				"Drón csörren");
		add(rows, "subtitles.intersolarsystem.creature.drone.death",
				"Drone breaks apart",
				"Drohne zerfällt",
				"Drón szétesik");
		add(rows, "subtitles.intersolarsystem.creature.survivor.talk",
				"Survivor talks",
				"Überlebender spricht",
				"Túlélő beszél");
		add(rows, "subtitles.intersolarsystem.creature.survivor.hurt",
				"Survivor hurts",
				"Überlebender wird verletzt",
				"Túlélő megsérül");
		add(rows, "subtitles.intersolarsystem.creature.survivor.death",
				"Survivor dies",
				"Überlebender stirbt",
				"Túlélő meghal");
		add(rows, "subtitles.intersolarsystem.creature.hound.ambient",
				"Hound growls",
				"Hund knurrt",
				"Kutya morog");
		add(rows, "subtitles.intersolarsystem.creature.hound.howl",
				"Hound howls",
				"Hund heult",
				"Kutya vonyít");
		add(rows, "subtitles.intersolarsystem.creature.hound.hurt",
				"Hound yelps",
				"Hund jault",
				"Kutya vakkant");
		add(rows, "subtitles.intersolarsystem.creature.hound.death",
				"Hound dies",
				"Hund stirbt",
				"Kutya elpusztul");
		add(rows, "subtitles.intersolarsystem.creature.crawler.ambient",
				"Crawler clicks",
				"Krabbler klickt",
				"Roncsrágó kattog");
		add(rows, "subtitles.intersolarsystem.creature.crawler.drill",
				"Crawler drills",
				"Krabbler bohrt",
				"Roncsrágó fúr");
		add(rows, "subtitles.intersolarsystem.creature.crawler.hurt",
				"Crawler clanks",
				"Krabbler scheppert",
				"Roncsrágó csörren");
		add(rows, "subtitles.intersolarsystem.creature.crawler.death",
				"Crawler falls apart",
				"Krabbler zerfällt",
				"Roncsrágó szétesik");
		add(rows, "subtitles.intersolarsystem.creature.moth.flutter",
				"Moth flutters",
				"Motte flattert",
				"Moly verdes");
		add(rows, "creature.intersolarsystem.survivor.name0",
				"Mara",
				"Mara",
				"Mara");
		add(rows, "creature.intersolarsystem.survivor.name1",
				"Kovács",
				"Kovács",
				"Kovács");
		add(rows, "creature.intersolarsystem.survivor.name2",
				"Jonas",
				"Jonas",
				"Jonas");
		add(rows, "creature.intersolarsystem.survivor.name3",
				"Ilse",
				"Ilse",
				"Ilse");
		add(rows, "creature.intersolarsystem.survivor.name4",
				"Teo",
				"Teo",
				"Teo");
		add(rows, "creature.intersolarsystem.survivor.name5",
				"Bence",
				"Bence",
				"Bence");
		add(rows, "creature.intersolarsystem.survivor.name6",
				"Yara",
				"Yara",
				"Yara");
		add(rows, "creature.intersolarsystem.survivor.name7",
				"Okafor",
				"Okafor",
				"Okafor");
		add(rows, "creature.intersolarsystem.survivor.name8",
				"Lin",
				"Lin",
				"Lin");
		add(rows, "creature.intersolarsystem.survivor.name9",
				"Petra",
				"Petra",
				"Petra");
		add(rows, "creature.intersolarsystem.survivor.name10",
				"Ruben",
				"Ruben",
				"Ruben");
		add(rows, "creature.intersolarsystem.survivor.name11",
				"Szonja",
				"Szonja",
				"Szonja");
		add(rows, "creature.intersolarsystem.survivor.line0",
				"Keep your voice down. The drones hear further than they see.",
				"Sprich leise. Die Drohnen hören weiter, als sie sehen.",
				"Halkabban. A drónok messzebbre hallanak, mint ahová látnak.");
		add(rows, "creature.intersolarsystem.survivor.line1",
				"You came down from the sky in that thing? Then you know where they all went.",
				"Du bist mit dem Ding vom Himmel gekommen? Dann weißt du, wohin sie alle gegangen sind.",
				"Abban a vasban jöttél le az égből? Akkor tudod, hová mentek mind.");
		add(rows, "creature.intersolarsystem.survivor.line2",
				"The hounds circle first. When they stop circling, you run. Or you don't.",
				"Die Hunde kreisen zuerst. Wenn sie aufhören, rennst du. Oder auch nicht.",
				"A kutyák előbb köröznek. Amikor abbahagyják, futsz. Vagy nem.");
		add(rows, "creature.intersolarsystem.survivor.line3",
				"Boars give you three grunts. Nobody else on this planet is that polite.",
				"Keiler grunzen dreimal. Sonst ist niemand auf diesem Planeten so höflich.",
				"A vaddisznó háromszor röffent, mielőtt nekiront. Senki más nem ilyen udvarias ezen a bolygón.");
		add(rows, "creature.intersolarsystem.survivor.line4",
				"Got food? I trade fair. Mostly.",
				"Hast du Essen? Ich handle fair. Meistens.",
				"Van kajád? Becsületesen cserélek. Többnyire.");
		add(rows, "creature.intersolarsystem.survivor.line5",
				"The crawlers used to dig for us. Now they dig into us.",
				"Die Krabbler haben früher für uns gegraben. Jetzt graben sie in uns.",
				"A roncsrágók régen nekünk ástak. Most belénk.");
		add(rows, "creature.intersolarsystem.survivor.line6",
				"There was a garden past the salt. Green, I swear. Find it before the toads do.",
				"Hinter dem Salz gab es einen Garten. Grün, ich schwöre. Finde ihn vor den Kröten.",
				"A sómezőn túl volt egy kert. Zöld, esküszöm. Találd meg a békák előtt.");
		add(rows, "creature.intersolarsystem.survivor.line7",
				"My filter's on its last week. Then I find out what the air really tastes like.",
				"Mein Filter hat noch eine Woche. Dann weiß ich, wie die Luft wirklich schmeckt.",
				"A szűrőm még egy hétig bírja. Utána megtudom, milyen íze van valójában a levegőnek.");
		add(rows, "creature.intersolarsystem.survivor.line8",
				"Lights draw the moths. Moths draw everything else. Mind your lamps.",
				"Licht lockt die Motten. Motten locken alles andere. Pass auf deine Lampen auf.",
				"A fény odahúzza a molyokat. A molyok meg mindent mást. Vigyázz a lámpáiddal.");
		add(rows, "creature.intersolarsystem.survivor.line9",
				"If you're going up there, take me. No? Didn't think so.",
				"Wenn du da hochfliegst, nimm mich mit. Nein? Dachte ich mir.",
				"Ha felmész oda, vigyél magaddal. Nem? Gondoltam.");
		add(rows, "creature.intersolarsystem.survivor.line10",
				"Shear a ram, don't kill it. Wool grows back. Rams don't.",
				"Schere einen Widder, töte ihn nicht. Wolle wächst nach. Widder nicht.",
				"A kost nyírd, ne öld meg. A gyapjú visszanő, a kos nem.");
		add(rows, "creature.intersolarsystem.survivor.line11",
				"The radio still talks at night. Numbers. Always the same numbers.",
				"Das Funkgerät spricht nachts noch. Zahlen. Immer dieselben Zahlen.",
				"A rádió éjjel még beszél. Számok. Mindig ugyanazok a számok.");
		add(rows, "creature.intersolarsystem.survivor.trade",
				"Fair. Here, %s. Don't tell the others where you got it.",
				"Fair. Hier, %s. Sag den anderen nicht, woher du es hast.",
				"Rendben. Tessék, %s. Ne mondd el senkinek, honnan van.");
		add(rows, "creature.intersolarsystem.survivor.no_trade",
				"I've nothing left to give. Come back in a while.",
				"Ich habe nichts mehr. Komm später wieder.",
				"Nincs már mit adnom. Gyere vissza később.");
		add(rows, "block.intersolarsystem.hangar_console",
				"Hangar Console",
				"Hangarpult",
				"Hangár-vezérlőpult");
		add(rows, "block.intersolarsystem.shuttle_helm",
				"Research Shuttle Helm",
				"Steuer der Forschungsfähre",
				"Kutatókomp-kormány");
		add(rows, "block.intersolarsystem.survey_scanner",
				"Deep Scanner",
				"Vermessungsscanner",
				"Felderítő szkenner");
		add(rows, "research_ship.intersolarsystem.hangar.no_mothership",
				"The hangar console works only aboard the launched mothership.",
				"Das Hangarpult arbeitet nur an Bord des gestarteten Mutterschiffs.",
				"A hangár-vezérlőpult csak az elindított anyahajó fedélzetén működik.");
		add(rows, "research_ship.intersolarsystem.hangar.need_kit",
				"Berth 2 is empty. Bring a Research Shuttle Kit (the spaceport's fabricator makes it) and right-click the console with it: the hangar crane will assemble the ship.",
				"Liegeplatz 2 ist leer. Bring einen Forschungsfähren-Bausatz (die Fertigungsmaschine des Raumhafens stellt ihn her) und klicke damit auf das Pult: der Hangarkran baut die Fähre zusammen.",
				"A 2. bölcső üres. Hozz egy kutatókomp-készletet (az űrkikötő gyártógépe készíti), és kattints vele a pultra: a hangárdaru összeszereli a kompot.");
		add(rows, "research_ship.intersolarsystem.hangar.started",
				"The hangar crane starts assembling the research shuttle in berth 2.",
				"Der Hangarkran beginnt, die Forschungsfähre auf Liegeplatz 2 zusammenzubauen.",
				"A hangárdaru megkezdi a kutatókomp összeszerelését a 2. bölcsőben.");
		add(rows, "research_ship.intersolarsystem.hangar.building",
				"Assembling the research shuttle: %s%%",
				"Forschungsfähre im Bau: %s%%",
				"A kutatókomp épül: %s%%");
		add(rows, "research_ship.intersolarsystem.hangar.done",
				"The research shuttle is built and docked in berth 2. The door is on its starboard side, the helm in the bow.",
				"Die Forschungsfähre ist fertig und liegt auf Liegeplatz 2. Die Tür ist an Steuerbord, das Steuer im Bug.",
				"A kutatókomp elkészült, és a 2. bölcsőben dokkol. Az ajtaja a jobb oldalán, a kormánya az orrában van.");
		add(rows, "research_ship.intersolarsystem.hangar.docked",
				"The research shuttle is docked in berth 2.",
				"Die Forschungsfähre liegt auf Liegeplatz 2.",
				"A kutatókomp a 2. bölcsőben dokkol.");
		add(rows, "research_ship.intersolarsystem.hangar.away",
				"The research shuttle is down at: %s. Sneak + right-click with an empty hand to recall it on autopilot.",
				"Die Forschungsfähre ist unten bei: %s. Schleichen + Rechtsklick mit leerer Hand holt sie per Autopilot zurück.",
				"A kutatókomp lent van: %s. Guggolás + jobb klikk üres kézzel: robotpilóta hozza vissza.");
		add(rows, "research_ship.intersolarsystem.hangar.crew_aboard",
				"Someone is aboard the research shuttle: the autopilot does not fly with people. Fly it back from its helm.",
				"Jemand ist an Bord der Forschungsfähre: der Autopilot fliegt nicht mit Menschen. Flieg sie vom Steuer aus zurück.",
				"Valaki a kutatókompban van: a robotpilóta nem repül emberekkel. A kormányról kell visszahozni.");
		add(rows, "research_ship.intersolarsystem.hangar.recalled",
				"Autopilot engaged: the research shuttle is coming back to the hangar.",
				"Autopilot aktiv: die Forschungsfähre kehrt in den Hangar zurück.",
				"Robotpilóta bekapcsolva: a kutatókomp visszajön a hangárba.");
		add(rows, "research_ship.intersolarsystem.helm.not_ready",
				"The research shuttle is not ready to fly.",
				"Die Forschungsfähre ist nicht startbereit.",
				"A kutatókomp nem áll készen a repülésre.");
		add(rows, "research_ship.intersolarsystem.helm.busy",
				"The engines are already running.",
				"Die Triebwerke laufen bereits.",
				"A hajtóművek már járnak.");
		add(rows, "research_ship.intersolarsystem.helm.no_targets",
				"Nowhere to fly: the mothership is travelling, or no solid body lies below it. Wait until it parks in orbit.",
				"Kein Ziel: das Mutterschiff ist unterwegs, oder unter ihm liegt kein fester Himmelskörper. Warte, bis es in einer Umlaufbahn parkt.",
				"Nincs hová repülni: az anyahajó úton van, vagy nincs alatta szilárd égitest. Várd meg, amíg pályára áll.");
		add(rows, "research_ship.intersolarsystem.helm.course",
				"Course (%2$s/%3$s): %1$s. Right-click to lift off.",
				"Kurs (%2$s/%3$s): %1$s. Rechtsklick zum Start.",
				"Úti cél (%2$s/%3$s): %1$s. Jobb klikk: felszállás.");
		add(rows, "research_ship.intersolarsystem.helm.countdown",
				"Engines starting: lift-off in %s seconds. Destination: %s. Stay inside!",
				"Triebwerke starten: Abheben in %s Sekunden. Ziel: %s. Bleibt drinnen!",
				"Hajtóművek indulnak: felszállás %s másodperc múlva. Cél: %s. Maradjatok bent!");
		add(rows, "research_ship.intersolarsystem.helm.t_minus",
				"Lift-off in %s...",
				"Abheben in %s...",
				"Felszállás: %s...");
		add(rows, "research_ship.intersolarsystem.helm.no_spot",
				"No flat ground to land on there. The research shuttle stays where it is.",
				"Dort gibt es keinen ebenen Landeplatz. Die Forschungsfähre bleibt, wo es ist.",
				"Ott nincs sík leszállóhely. A kutatókomp marad, ahol van.");
		add(rows, "research_ship.intersolarsystem.helm.docked",
				"Docking clamps engaged: the research shuttle is docked in the hangar.",
				"Andockklammern geschlossen: die Forschungsfähre liegt im Hangar.",
				"A dokkolókarok rögzítettek: a kutatókomp a hangárban dokkol.");
		add(rows, "research_ship.intersolarsystem.helm.landed",
				"Touchdown: %s.",
				"Aufgesetzt: %s.",
				"Leszálltunk: %s.");
		add(rows, "research_ship.intersolarsystem.dest.hangar",
				"Mothership hangar (docking)",
				"Hangar des Mutterschiffs (Andocken)",
				"Az anyahajó hangárja (dokkolás)");
		add(rows, "research_ship.intersolarsystem.dest.landing",
				"%s – landing zone",
				"%s – Landezone",
				"%s – leszállózóna");
		add(rows, "research_ship.intersolarsystem.dest.site",
				"%s – %s",
				"%s – %s",
				"%s – %s");
		add(rows, "research_ship.intersolarsystem.scan.aboard",
				"The mothership is at: %s. The research shuttle can fly to %s places from here.",
				"Das Mutterschiff ist bei: %s. Die Forschungsfähre kann von hier %s Ziele anfliegen.",
				"Az anyahajó itt van: %s. A kutatókomp innen %s helyre tud repülni.");
		add(rows, "research_ship.intersolarsystem.scan.in_transit",
				"in transit",
				"unterwegs",
				"úton");
		add(rows, "research_ship.intersolarsystem.scan.title",
				"Survey of %s (surface gravity %s g):",
				"Vermessung: %s (Schwerkraft %s g):",
				"Felmérés – %s (gravitáció: %s g):");
		add(rows, "research_ship.intersolarsystem.scan.none",
				"No known sites on this world.",
				"Keine bekannten Orte auf dieser Welt.",
				"Ezen a világon nincs ismert helyszín.");
		add(rows, "research_ship.intersolarsystem.scan.line",
				"%s: %s m, %s",
				"%s: %s m, %s",
				"%s: %s m, %s");
		add(rows, "research_ship.intersolarsystem.dir.n",
				"north",
				"Norden",
				"északra");
		add(rows, "research_ship.intersolarsystem.dir.ne",
				"north-east",
				"Nordosten",
				"északkeletre");
		add(rows, "research_ship.intersolarsystem.dir.e",
				"east",
				"Osten",
				"keletre");
		add(rows, "research_ship.intersolarsystem.dir.se",
				"south-east",
				"Südosten",
				"délkeletre");
		add(rows, "research_ship.intersolarsystem.dir.s",
				"south",
				"Süden",
				"délre");
		add(rows, "research_ship.intersolarsystem.dir.sw",
				"south-west",
				"Südwesten",
				"délnyugatra");
		add(rows, "research_ship.intersolarsystem.dir.w",
				"west",
				"Westen",
				"nyugatra");
		add(rows, "research_ship.intersolarsystem.dir.nw",
				"north-west",
				"Nordwesten",
				"északnyugatra");
		add(rows, "research_ship.intersolarsystem.dir.here",
				"right here",
				"genau hier",
				"pont itt");
		add(rows, "site.intersolarsystem.apollo",
				"Apollo %s",
				"Apollo %s",
				"Apollo %s");
		add(rows, "site.intersolarsystem.moon.luna9",
				"Luna 9",
				"Luna 9",
				"Luna 9");
		add(rows, "site.intersolarsystem.moon.surveyor3",
				"Surveyor 3",
				"Surveyor 3",
				"Surveyor 3");
		add(rows, "site.intersolarsystem.moon.lunokhod1",
				"Luna 17 / Lunokhod 1",
				"Luna 17 / Lunochod 1",
				"Luna 17 / Lunohod 1");
		add(rows, "site.intersolarsystem.moon.lunokhod2",
				"Luna 21 / Lunokhod 2",
				"Luna 21 / Lunochod 2",
				"Luna 21 / Lunohod 2");
		add(rows, "site.intersolarsystem.moon.change3",
				"Chang'e 3",
				"Chang'e 3",
				"Csang-o 3");
		add(rows, "site.intersolarsystem.moon.change4",
				"Chang'e 4",
				"Chang'e 4",
				"Csang-o 4");
		add(rows, "site.intersolarsystem.moon.chandrayaan3",
				"Chandrayaan-3",
				"Chandrayaan-3",
				"Csandrajána–3");
		add(rows, "site.intersolarsystem.moon.slim",
				"SLIM",
				"SLIM",
				"SLIM");
		add(rows, "site.intersolarsystem.moon.luna24",
				"Luna 24",
				"Luna 24",
				"Luna 24");
		add(rows, "site.intersolarsystem.moon.ark1_colony",
				"Ark-1 colony",
				"Ark-1-Kolonie",
				"Bárka–1 kolónia");
		add(rows, "site.intersolarsystem.mars.viking1",
				"Viking 1",
				"Viking 1",
				"Viking–1");
		add(rows, "site.intersolarsystem.mars.viking2",
				"Viking 2",
				"Viking 2",
				"Viking–2");
		add(rows, "site.intersolarsystem.mars.pathfinder",
				"Mars Pathfinder",
				"Mars Pathfinder",
				"Mars Pathfinder");
		add(rows, "site.intersolarsystem.mars.spirit",
				"Spirit",
				"Spirit",
				"Spirit");
		add(rows, "site.intersolarsystem.mars.opportunity",
				"Opportunity",
				"Opportunity",
				"Opportunity");
		add(rows, "site.intersolarsystem.mars.curiosity",
				"Curiosity",
				"Curiosity",
				"Curiosity");
		add(rows, "site.intersolarsystem.mars.perseverance",
				"Perseverance",
				"Perseverance",
				"Perseverance");
		add(rows, "site.intersolarsystem.mars.zhurong",
				"Zhurong",
				"Zhurong",
				"Csu-zsung");
		add(rows, "site.intersolarsystem.mars.insight",
				"InSight",
				"InSight",
				"InSight");
		add(rows, "site.intersolarsystem.mars.ark2_colony",
				"Ark-2 colony",
				"Ark-2-Kolonie",
				"Bárka–2 kolónia");
		add(rows, "site.intersolarsystem.venus.cloud_city",
				"Aphrodite cloud city",
				"Wolkenstadt Aphrodite",
				"Aphrodité felhőváros");
		add(rows, "site.intersolarsystem.venus.descent_capsule",
				"Descent capsule",
				"Landekapsel",
				"Leszállókapszula");
		add(rows, "site.intersolarsystem.venus.lift_foot",
				"Foot of Aphrodite's lift",
				"Fuß des Aphrodite-Aufzugs",
				"Az Aphrodité-lift alja");
		add(rows, "site.intersolarsystem.venus.venera9",
				"Venera 9",
				"Venera 9",
				"Venyera–9");
		add(rows, "site.intersolarsystem.venus.venera13",
				"Venera 13",
				"Venera 13",
				"Venyera–13");
		add(rows, "site.intersolarsystem.mercury.messenger_impact",
				"MESSENGER impact crater",
				"MESSENGER-Einschlagkrater",
				"A MESSENGER becsapódási krátere");
		add(rows, "site.intersolarsystem.mercury.sunshade_base",
				"Sunshade base",
				"Sonnenschild-Basis",
				"Napernyő-bázis");
		add(rows, "site.intersolarsystem.ceres.occator_station",
				"Occator station",
				"Occator-Station",
				"Occator-állomás");
		add(rows, "site.intersolarsystem.ceres.ahuna_cone",
				"Ahuna Mons",
				"Ahuna Mons",
				"Ahuna Mons");
		add(rows, "site.intersolarsystem.belt.mining_outpost",
				"Mining outpost",
				"Bergbau-Außenposten",
				"Bányász-előőrs");
		add(rows, "site.intersolarsystem.belt.ore_hauler_wreck",
				"Ore hauler wreck",
				"Wrack eines Erzfrachters",
				"Ércszállító roncsa");
		add(rows, "site.intersolarsystem.jupiter.aerostat",
				"Jupiter aerostat",
				"Jupiter-Aerostat",
				"Jupiter-léghajóbázis");
		add(rows, "site.intersolarsystem.jupiter.galileo_probe",
				"Galileo probe",
				"Galileo-Sonde",
				"Galileo-szonda");
		add(rows, "site.intersolarsystem.io.volcano_observatory",
				"Volcano observatory",
				"Vulkanobservatorium",
				"Vulkánobszervatórium");
		add(rows, "site.intersolarsystem.europa.drill_station",
				"Ice drill station",
				"Eisbohrstation",
				"Jégfúró-állomás");
		add(rows, "site.intersolarsystem.ganymede.uruk_camp",
				"Uruk Sulcus camp",
				"Lager am Uruk Sulcus",
				"Uruk Sulcus-tábor");
		add(rows, "site.intersolarsystem.ganymede.juice_crash",
				"JUICE crash site",
				"Absturzstelle von JUICE",
				"A JUICE lezuhanási helye");
		add(rows, "site.intersolarsystem.callisto.hope_base",
				"HOPE base",
				"HOPE-Basis",
				"HOPE-bázis");
		add(rows, "site.intersolarsystem.callisto.fuel_depot",
				"Fuel depot",
				"Treibstofflager",
				"Üzemanyagraktár");
		add(rows, "site.intersolarsystem.saturn.kronos_aerostat",
				"Kronos aerostat",
				"Aerostat Kronos",
				"Kronosz léghajóbázis");
		add(rows, "site.intersolarsystem.saturn.storm_buoy",
				"Storm buoy",
				"Sturmboje",
				"Viharbója");
		add(rows, "site.intersolarsystem.rings.daphnis_depot",
				"Daphnis depot",
				"Daphnis-Depot",
				"Daphnisz-raktár");
		add(rows, "site.intersolarsystem.rings.ice_hauler_wreck",
				"Ice hauler wreck",
				"Wrack eines Eisfrachters",
				"Jégszállító roncsa");
		add(rows, "site.intersolarsystem.enceladus.baghdad_lab",
				"Baghdad Sulcus lab",
				"Labor am Baghdad Sulcus",
				"Baghdad Sulcus-labor");
		add(rows, "site.intersolarsystem.enceladus.ocean_borehole",
				"Ocean borehole",
				"Ozeanbohrloch",
				"Óceánfúrás");
		add(rows, "site.intersolarsystem.uranus.meridian_aerostat",
				"Meridian aerostat",
				"Aerostat Meridian",
				"Meridián léghajóbázis");
		add(rows, "site.intersolarsystem.miranda.rupes_camp",
				"Verona Rupes camp",
				"Lager an der Verona Rupes",
				"Verona Rupes-tábor");
		add(rows, "site.intersolarsystem.miranda.fallen_lander",
				"Fallen lander",
				"Abgestürzter Lander",
				"Lezuhant leszállóegység");
		add(rows, "site.intersolarsystem.titania.messina_station",
				"Messina station",
				"Messina-Station",
				"Messina-állomás");
		add(rows, "site.intersolarsystem.neptune.le_verrier_aerostat",
				"Le Verrier aerostat",
				"Aerostat Le Verrier",
				"Le Verrier léghajóbázis");
		add(rows, "site.intersolarsystem.triton.hili_outpost",
				"Hili outpost",
				"Außenposten Hili",
				"Hili-előőrs");
		add(rows, "site.intersolarsystem.triton.geyser_field_camp",
				"Geyser field camp",
				"Lager im Geysirfeld",
				"Gejzírmezei tábor");
		add(rows, "site.intersolarsystem.nameless.survey_rig",
				"Survey rig",
				"Vermessungsplattform",
				"Felmérő állvány");
		add(rows, "spaceport.intersolarsystem.aboard_status",
				"Ship's systems: nominal. The mothership is at: %s. Engines: tier %s. Modules: %s/%s (space crane in the hangar).",
				"Bordsysteme: in Ordnung. Das Mutterschiff ist bei: %s. Triebwerke: Stufe %s. Module: %s/%s (Weltraumkran im Hangar).",
				"Fedélzeti rendszerek: rendben. Az anyahajó itt van: %s. Hajtómű: %s. szint. Modulok: %s/%s (űrdaru a hangárban).");
		add(rows, "spaceport.intersolarsystem.not_spaceport",
				"A dead control cabinet. It is not part of a Kármán spaceport: there is nothing to restore here.",
				"Ein toter Steuerschrank. Er gehört zu keinem Kármán-Raumhafen: hier gibt es nichts instand zu setzen.",
				"Halott vezérlőszekrény. Nem egy Kármán-űrkikötő része: itt nincs mit helyreállítani.");
		add(rows, "spaceport.intersolarsystem.guide.here",
				"right here",
				"genau hier",
				"itt van");
		add(rows, "spaceport.intersolarsystem.guide.distance",
				"%s m %s",
				"%s m %s",
				"%s m-re %s");
		add(rows, "spaceport.intersolarsystem.next_facility",
				"Next step: %s – its cabinet is %s.",
				"Nächster Schritt: %s – der Schrank ist %s.",
				"Következő lépés: %s – a szekrénye: %s.");
		add(rows, "spaceport.intersolarsystem.next_build",
				"Every facility works. The fabricator (%s) makes the section kits; the crane console (%s) builds the mothership from them.",
				"Alle Anlagen laufen. Die Fertigungsmaschine (%s) baut die Sektionsbausätze, das Kranpult (%s) baut daraus das Mutterschiff.",
				"Minden létesítmény működik. A gyártógép (%s) készíti a szekciókészleteket, a darukonzol (%s) építi belőlük az anyahajót.");
		add(rows, "spaceport.intersolarsystem.recipe_next_for_crane",
				" – the crane needs this one now",
				" – diesen braucht der Kran jetzt",
				" – most ez kell a darunak");
		add(rows, "spaceport.intersolarsystem.crane_next_where",
				"The fabricator makes the kits: %s.",
				"Die Fertigungsmaschine baut die Bausätze: %s.",
				"A készleteket a gyártógép készíti: %s.");
		add(rows, "spaceport.intersolarsystem.source.salvaged_circuit",
				"chests in ruins; take machines apart with the multitool",
				"Kisten in Ruinen; Maschinen mit dem Multitool zerlegen",
				"romok ládái; gépek szétszerelése multiszerszámmal");
		add(rows, "spaceport.intersolarsystem.source.salvaged_wiring",
				"chests in ruins; take wrecks and machines apart",
				"Kisten in Ruinen; Wracks und Maschinen zerlegen",
				"romok ládái; roncsok és gépek szétszerelése");
		add(rows, "spaceport.intersolarsystem.source.glass_shards",
				"break broken windows; take wrecks apart",
				"zerbrochene Fenster abbauen; Wracks zerlegen",
				"betört ablakok kibányászása; roncsok szétszerelése");
		add(rows, "spaceport.intersolarsystem.source.scrap_metal",
				"wrecks, cars, chests; rusted panels in the crafting grid",
				"Wracks, Autos, Kisten; rostige Platten in der Werkbank",
				"roncsok, autók, ládák; rozsdás panel a barkácsasztalon");
		add(rows, "spaceport.intersolarsystem.source.helium3_regolith",
				"the Moon's surface",
				"die Mondoberfläche",
				"a Hold felszíne");
		add(rows, "spaceport.intersolarsystem.source.ilmenite_ore",
				"the Moon (ilmenite ore)",
				"der Mond (Ilmeniterz)",
				"a Hold (ilmenit érc)");
		add(rows, "spaceport.intersolarsystem.source.mare_basalt",
				"the Moon's dark seas",
				"die dunklen Meere des Mondes",
				"a Hold sötét tengerei");
		add(rows, "spaceport.intersolarsystem.source.living_soil",
				"the oasis (dig it with a shovel), the refuge's chests",
				"die Oase (mit der Schaufel graben), die Kisten der Zuflucht",
				"az oázis (ásóval), a menedéktelep ládái");
		add(rows, "spaceport.intersolarsystem.source.clean_water_canister",
				"dip an empty water canister in the oasis",
				"einen leeren Wasserkanister in die Oase tauchen",
				"üres vizeskanna az oázis vizébe mártva");
		add(rows, "spaceport.intersolarsystem.source.white_wool",
				"shear ash rams; chests",
				"Aschewidder scheren; Kisten",
				"hamukos nyírása; ládák");
		add(rows, "spaceport.intersolarsystem.source.iron_block",
				"smelt scrap metal, 9 ingots a block",
				"Schrott schmelzen, 9 Barren je Block",
				"roncsfém olvasztása, 9 rúd egy blokk");
		add(rows, "spaceport.intersolarsystem.source.iron_ingot",
				"smelt scrap metal (iron nuggets)",
				"Schrott schmelzen (Eisenklumpen)",
				"roncsfém olvasztása (vasrögök)");
		add(rows, "spaceport.intersolarsystem.source.aluminium_ingot",
				"smelt bauxite",
				"Bauxit schmelzen",
				"bauxit olvasztása");
		add(rows, "spaceport.intersolarsystem.source.titanium_plate",
				"titanium ore → ingot → plate",
				"Titanerz → Barren → Platte",
				"titánérc → rúd → lemez");
		add(rows, "spaceport.intersolarsystem.source.uranium_fuel_rod",
				"uraninite from the irradiated crater, then the recipe",
				"Uraninit aus dem verstrahlten Krater, dann das Rezept",
				"uraninit a sugárzó kráterből, aztán recept");
		add(rows, "spaceport.intersolarsystem.source.rare_earth_magnet",
				"monazite ore (rare earth dust) + iron",
				"Monaziterz (Seltenerdstaub) + Eisen",
				"monacit érc (ritkaföldfém-por) + vas");
		add(rows, "spaceport.intersolarsystem.source.crane_hook",
				"recipe; or the spaceport's halls",
				"Rezept; oder die Hallen des Raumhafens",
				"recept; vagy az űrkikötő csarnokai");
		add(rows, "spaceport.intersolarsystem.source.truss",
				"recipe (aluminium); or ruins",
				"Rezept (Aluminium); oder Ruinen",
				"recept (alumínium); vagy romok");
		add(rows, "spaceport.intersolarsystem.source.station_glass",
				"recipe (aluminium + glass); or the colonies",
				"Rezept (Aluminium + Glas); oder die Kolonien",
				"recept (alumínium + üveg); vagy a kolóniák");
		add(rows, "spaceport.intersolarsystem.source.station_window",
				"recipe (aluminium, glass, titanium); or the research station",
				"Rezept (Aluminium, Glas, Titan); oder die Forschungsstation",
				"recept (alumínium, üveg, titán); vagy a kutatóállomás");
		add(rows, "spaceport.intersolarsystem.source.lab_bench",
				"recipe; or the research lab and station",
				"Rezept; oder Forschungslabor und -station",
				"recept; vagy a kutatólabor és -állomás");
		add(rows, "spaceport.intersolarsystem.source.specimen_tank",
				"recipe; or the research lab, the terraformer",
				"Rezept; oder das Forschungslabor, der Terraformer",
				"recept; vagy a kutatólabor, a terraformáló");
		add(rows, "spaceport.intersolarsystem.source.bunk_bed",
				"recipe; or bunkers and barracks",
				"Rezept; oder Bunker und Kasernen",
				"recept; vagy bunkerek és laktanyák");
		add(rows, "spaceport.intersolarsystem.source.office_desk",
				"recipe; or offices, the spaceport's control centre",
				"Rezept; oder Büros, das Kontrollzentrum des Raumhafens",
				"recept; vagy irodák, az űrkikötő indítóközpontja");
		add(rows, "spaceport.intersolarsystem.source.vending_machine",
				"recipe; or the spaceport's housing, airports",
				"Rezept; oder die Wohnblöcke des Raumhafens, Flughäfen",
				"recept; vagy az űrkikötő lakóépületei, repülőterek");
		add(rows, "spaceport.intersolarsystem.source.navigation_console",
				"recipe (see the recipe book)",
				"Rezept (siehe Rezeptbuch)",
				"recept (lásd a receptkönyvet)");
		add(rows, "spaceport.intersolarsystem.source.diagnostic_console",
				"recipe (see the recipe book)",
				"Rezept (siehe Rezeptbuch)",
				"recept (lásd a receptkönyvet)");
		add(rows, "spaceport.intersolarsystem.source.air_filter",
				"recipe (wool and charcoal)",
				"Rezept (Wolle und Holzkohle)",
				"recept (gyapjú és faszén)");
		add(rows, "spaceport.intersolarsystem.source.glass",
				"smelt sand or glass shards",
				"Sand oder Glasscherben schmelzen",
				"homok vagy üvegszilánk olvasztása");
		add(rows, "item.intersolarsystem.spaceport_map",
				"Map to the Kármán Spaceport",
				"Karte zum Kármán-Raumhafen",
				"Térkép a Kármán-űrkikötőhöz");
		add(rows, "block.intersolarsystem.space_crane_console",
				"Space Crane Console",
				"Weltraumkran-Pult",
				"Űrdaru-konzol");
		add(rows, "block.intersolarsystem.observatory_telescope",
				"Observatory Telescope",
				"Observatoriumsteleskop",
				"Megfigyelő távcső");
		add(rows, "block.intersolarsystem.rtg",
				"Radioisotope Generator",
				"Radionuklidbatterie",
				"Radioizotópos generátor (RTG)");
		add(rows, "block.intersolarsystem.radiation_shielding",
				"Radiation Shielding",
				"Strahlenschild",
				"Sugárvédő burkolat");
		add(rows, "space_crane.intersolarsystem.module.shielding",
				"Radiation Shielding",
				"Strahlenschild",
				"Sugárvédő burkolat");
		add(rows, "space_crane.intersolarsystem.module.tanks",
				"Extra Tanks and Cargo Hold",
				"Zusatztanks und Laderaum",
				"Extra tartályok és raktér");
		add(rows, "space_crane.intersolarsystem.module.dome",
				"Observation Dome and Lab",
				"Beobachtungskuppel mit Labor",
				"Megfigyelőkupola és labor");
		add(rows, "space_crane.intersolarsystem.module.wing",
				"Solar and RTG Wing",
				"Solar- und RTG-Flügel",
				"Napelem- és RTG-szárny");
		add(rows, "space_crane.intersolarsystem.effect.shielding",
				"Effect: solar flares and micrometeor showers no longer break anything aboard. The storm shelter sector: shielded walls, bunks, stores, the deflector mast on its roof.",
				"Wirkung: Sonneneruptionen und Mikrometeoritenschauer beschädigen an Bord nichts mehr. Der Schutzraum-Sektor: abgeschirmte Wände, Kojen, Vorräte, der Deflektormast auf dem Dach.",
				"Hatás: a napkitörések és mikrometeor-záporok többé nem rongálnak meg semmit a fedélzeten. Az óvóhely-körcikk: árnyékolt falak, priccsek, készletek, a tetején a terelőárboc.");
		add(rows, "space_crane.intersolarsystem.effect.tanks",
				"Effect: every journey takes a quarter less time. The cargo sector: two decks of chests and barrels, and the propellant tanks on its roof.",
				"Wirkung: jede Reise dauert ein Viertel kürzer. Der Frachtsektor: zwei Decks voller Truhen und Fässer, die Treibstofftanks auf dem Dach.",
				"Hatás: minden út negyedével rövidebb. A raktér-körcikk: két fedélzetnyi láda és hordó, a tetején a hajtóanyag-tartályok.");
		add(rows, "space_crane.intersolarsystem.effect.dome",
				"Effect: the observation sector, a hall under a glass vault and a glass dome, with the telescope on its pier and a small lab. The telescope shows the bodies here and every route with its time and engine tier.",
				"Wirkung: der Beobachtungssektor, eine Halle unter einem Glasgewölbe und einer Glaskuppel, mit dem Teleskop auf seinem Pfeiler und einem kleinen Labor. Das Teleskop zeigt die Himmelskörper hier und jede Route mit Dauer und Triebwerksstufe.",
				"Hatás: a megfigyelő körcikk, csarnok üvegboltozat és üvegkupola alatt, a pilléren a távcső, mellette kis labor. A távcső megmutatja az itteni égitesteket, és minden útvonalat az idejével és a szükséges hajtómű-szinttel.");
		add(rows, "space_crane.intersolarsystem.effect.wing",
				"Effect: the power bus no longer fails. The power sector: RTGs and radiators, and a solar wing reaching 40 blocks out of the ring with an RTG pod at its tip.",
				"Wirkung: der Energiebus fällt nicht mehr aus. Der Energiesektor: RTGs und Radiatoren, ein Solarflügel, der 40 Blöcke aus dem Ring ragt, mit einer RTG-Kapsel an der Spitze.",
				"Hatás: az energiabusz többé nem hibásodik meg. Az energia-körcikk: RTG-k és radiátorok, és egy napelemszárny, ami 40 blokkra kinyúlik a gyűrűből, a végén RTG-egységgel.");
		add(rows, "space_crane.intersolarsystem.header",
				"Space crane: %s (modules built: %s/%s)",
				"Weltraumkran: %s (Module gebaut: %s/%s)",
				"Űrdaru: %s (kész modulok: %s/%s)");
		add(rows, "space_crane.intersolarsystem.hint",
				"Hold the material and click the console to hand it over. Sneak + click with an empty hand: next module.",
				"Material in der Hand halten und auf das Pult klicken. Schleichen + Klick mit leerer Hand: nächstes Modul.",
				"Tartsd kézben az anyagot, és kattints a konzolra a leadáshoz. Guggolás + kattintás üres kézzel: következő modul.");
		add(rows, "space_crane.intersolarsystem.building",
				"The space crane is building: %s (%s%%)",
				"Der Weltraumkran baut: %s (%s%%)",
				"Az űrdaru építi: %s (%s%%)");
		add(rows, "space_crane.intersolarsystem.started",
				"The space crane starts on the %s: %s",
				"Der Weltraumkran beginnt mit: %s – %s",
				"Az űrdaru nekilát: %s – %s");
		add(rows, "space_crane.intersolarsystem.done",
				"Module finished: %s.",
				"Modul fertig: %s.",
				"Elkészült a modul: %s.");
		add(rows, "space_crane.intersolarsystem.all_built",
				"All four modules are built: the wheel is whole. The Ark-5 is complete.",
				"Alle vier Module sind gebaut: das Rad ist geschlossen. Die Ark-5 ist vollständig.",
				"Mind a négy modul kész: a kerék bezárult. Az Ark-5 teljes.");
		add(rows, "space_crane.intersolarsystem.not_aboard",
				"The space crane works only aboard the mothership.",
				"Der Weltraumkran arbeitet nur an Bord des Mutterschiffs.",
				"Az űrdaru csak az anyahajó fedélzetén működik.");
		add(rows, "space_crane.intersolarsystem.where.shielding",
				"the ring's gap between the reactor and the hangar.",
				"die Lücke im Ring zwischen Reaktor und Hangar.",
				"a gyűrű rése a reaktor és a hangár között.");
		add(rows, "space_crane.intersolarsystem.where.tanks",
				"the ring's gap between the laboratory and the bridge.",
				"die Lücke im Ring zwischen Labor und Brücke.",
				"a gyűrű rése a labor és a híd között.");
		add(rows, "space_crane.intersolarsystem.where.dome",
				"the ring's gap between the quarters and the gateway.",
				"die Lücke im Ring zwischen den Quartieren und der Schleuse.",
				"a gyűrű rése a szállások és a zsilip között.");
		add(rows, "space_crane.intersolarsystem.where.wing",
				"the ring's gap between the farm and life support.",
				"die Lücke im Ring zwischen Farm und Lebenserhaltung.",
				"a gyűrű rése a farm és az életfenntartás között.");
		add(rows, "space_crane.intersolarsystem.shielded",
				"The radiation shielding took it: nothing aboard was harmed.",
				"Der Strahlenschild hat es abgefangen: an Bord ist nichts beschädigt.",
				"A sugárvédő burkolat felfogta: a fedélzeten semmi sem sérült.");
		add(rows, "space_crane.intersolarsystem.scope.header",
				"Telescope – the mothership is at: %s",
				"Teleskop – das Mutterschiff ist bei: %s",
				"Távcső – az anyahajó itt van: %s");
		add(rows, "space_crane.intersolarsystem.scope.body",
				"%s: gravity %s g, known sites: %s",
				"%s: Schwerkraft %s g, bekannte Orte: %s",
				"%s: gravitáció %s g, ismert helyszínek: %s");
		add(rows, "space_crane.intersolarsystem.scope.routes",
				"Routes from here:",
				"Routen von hier:",
				"Útvonalak innen:");
		add(rows, "space_crane.intersolarsystem.scope.route",
				"%s – %s (engine tier %s)",
				"%s – %s (Triebwerksstufe %s)",
				"%s – %s (hajtómű: %s. szint)");
		add(rows, "space_crane.intersolarsystem.scope.travelling",
				"Telescope: %s grows in the eyepiece. Arrival in about %s minutes.",
				"Teleskop: %s wächst im Okular. Ankunft in etwa %s Minuten.",
				"Távcső: %s egyre nagyobb a látómezőben. Érkezés kb. %s perc múlva.");
		add(rows, "spaceport.intersolarsystem.source.iridium_ingot",
				"the asteroid belt (iridium ore), smelted",
				"der Asteroidengürtel (Iridiumerz), geschmolzen",
				"a kisbolygóöv (irídiumérc), olvasztva");
		add(rows, "spaceport.intersolarsystem.source.solar_cell",
				"recipe (glass, silicon wafers, aluminium, wiring)",
				"Rezept (Glas, Siliziumwafer, Aluminium, Kabel)",
				"recept (üveg, szilíciumlapka, alumínium, vezeték)");
		add(rows, "spaceport.intersolarsystem.source.pipe",
				"recipe (see the recipe book)",
				"Rezept (siehe Rezeptbuch)",
				"recept (lásd a receptkönyvet)");
		add(rows, "spaceport.intersolarsystem.source.cable",
				"recipe (see the recipe book)",
				"Rezept (siehe Rezeptbuch)",
				"recept (lásd a receptkönyvet)");
		add(rows, "block.intersolarsystem.pluto_water_ice",
				"Plutonian Water Ice",
				"Plutonisches Wassereis",
				"Plútói vízjég");
		add(rows, "block.intersolarsystem.methane_frost",
				"Methane Frost",
				"Methanreif",
				"Metándér");
		add(rows, "block.intersolarsystem.tholin_regolith",
				"Tholin Regolith",
				"Tholin-Regolith",
				"Tolinregolit");
		add(rows, "block.intersolarsystem.convection_ice",
				"Convection Cell Ice",
				"Konvektionszellen-Eis",
				"Konvekciós cellajég");
		add(rows, "block.intersolarsystem.blade_ice",
				"Bladed Methane Ice",
				"Klingen-Methaneis",
				"Pengés metánjég");
		add(rows, "block.intersolarsystem.charon_ice",
				"Charonian Ice",
				"Charon-Eis",
				"Kháróni jég");
		add(rows, "block.intersolarsystem.mordor_tholin",
				"Mordor Tholin Frost",
				"Mordor-Tholinreif",
				"Mordor-tolindér");
		add(rows, "block.intersolarsystem.kbo_ice",
				"Ultra-Red Ice",
				"Ultrarotes Eis",
				"Ultravörös jég");
		add(rows, "block.intersolarsystem.amorphous_ice",
				"Amorphous Ice",
				"Amorphes Eis",
				"Amorf jég");
		add(rows, "block.intersolarsystem.comet_crust",
				"Comet Crust",
				"Kometenkruste",
				"Üstököskéreg");
		add(rows, "block.intersolarsystem.primordial_ice",
				"Primordial Ice",
				"Ur-Eis",
				"Ősjég");
		add(rows, "body.intersolarsystem.pluto",
				"Pluto",
				"Pluto",
				"Plútó");
		add(rows, "body.intersolarsystem.charon",
				"Charon",
				"Charon",
				"Kharón");
		add(rows, "body.intersolarsystem.kuiper_belt",
				"Kuiper belt",
				"Kuipergürtel",
				"Kuiper-öv");
		add(rows, "body.intersolarsystem.oort_cloud",
				"Oort cloud",
				"Oortsche Wolke",
				"Oort-felhő");
		add(rows, "mothership.intersolarsystem.place.pluto_orbit",
				"Pluto orbit",
				"Plutoumlaufbahn",
				"Plútó-pálya");
		add(rows, "mothership.intersolarsystem.place.kuiper_belt_orbit",
				"Kuiper belt (Arrokoth)",
				"Kuipergürtel (Arrokoth)",
				"Kuiper-öv (Arrokoth)");
		add(rows, "mothership.intersolarsystem.place.oort_cloud_orbit",
				"Oort cloud (beacon)",
				"Oortsche Wolke (Leuchtfeuer)",
				"Oort-felhő (jeladó)");
		add(rows, "site.intersolarsystem.pluto.tombaugh_depot",
				"Tombaugh depot",
				"Tombaugh-Depot",
				"Tombaugh raktár");
		add(rows, "site.intersolarsystem.pluto.scout_wreck",
				"Seed Sower scout wreck",
				"Wrack der Sämann-Sonde",
				"Magvető-felderítő roncsa");
		add(rows, "site.intersolarsystem.charon.relay_station",
				"Charon relay",
				"Charon-Relais",
				"Kharón átjátszó");
		add(rows, "site.intersolarsystem.kuiper.arrokoth_watch",
				"Arrokoth watch",
				"Arrokoth-Wache",
				"Arrokoth őrhely");
		add(rows, "site.intersolarsystem.oort.seedship_beacon",
				"Seed Sower beacon",
				"Sämann-Leuchtfeuer",
				"Magvető jeladó");
		add(rows, "block.intersolarsystem.scorched_regolith",
				"Scorched Regolith",
				"Versengter Regolith",
				"Perzselt regolit");
		add(rows, "block.intersolarsystem.iron_oxide_dust",
				"Iron Oxide Dust",
				"Eisenoxidstaub",
				"Vas-oxid por");
		add(rows, "block.intersolarsystem.flare_glass",
				"Flare Glass",
				"Flare-Glas",
				"Flerüveg");
		add(rows, "block.intersolarsystem.red_basalt",
				"Red Basalt",
				"Roter Basalt",
				"Vörös bazalt");
		add(rows, "block.intersolarsystem.rust_permafrost",
				"Rust Permafrost",
				"Rost-Permafrost",
				"Rozsdás permafroszt");
		add(rows, "block.intersolarsystem.ochre_sand",
				"Ochre Sand",
				"Ockersand",
				"Okkerhomok");
		add(rows, "block.intersolarsystem.carbon_dioxide_frost",
				"Carbon Dioxide Frost",
				"Kohlendioxidreif",
				"Szén-dioxid-dér");
		add(rows, "block.intersolarsystem.deep_glacier_ice",
				"Deep Glacier Ice",
				"Tiefes Gletschereis",
				"Mélygleccserjég");
		add(rows, "body.intersolarsystem.proxima_b",
				"Proxima b",
				"Proxima b",
				"Proxima b");
		add(rows, "body.intersolarsystem.proxima_c",
				"Proxima c",
				"Proxima c",
				"Proxima c");
		add(rows, "body.intersolarsystem.proxima_d",
				"Proxima d",
				"Proxima d",
				"Proxima d");
		add(rows, "mothership.intersolarsystem.place.proxima_b_orbit",
				"Proxima b orbit",
				"Proxima-b-Umlaufbahn",
				"Proxima b pálya");
		add(rows, "mothership.intersolarsystem.place.proxima_c_orbit",
				"Proxima c orbit",
				"Proxima-c-Umlaufbahn",
				"Proxima c pálya");
		add(rows, "mothership.intersolarsystem.place.proxima_d_orbit",
				"Proxima d orbit",
				"Proxima-d-Umlaufbahn",
				"Proxima d pálya");
		add(rows, "site.intersolarsystem.proxima_b.redwell",
				"Redwell",
				"Rotbrunn",
				"Vöröskút");
		add(rows, "site.intersolarsystem.proxima_b.sower_hull",
				"The Seed Sower",
				"Der Sämann",
				"A Magvető");
		add(rows, "site.intersolarsystem.proxima_b.first_pod",
				"The first pod",
				"Die erste Kapsel",
				"Az első kapszula");
		add(rows, "block.intersolarsystem.jupiter_zone_cloud",
				"Jovian Zone Cloud",
				"Jupiter-Zonenwolke",
				"Jupiter-zónafelhő");
		add(rows, "block.intersolarsystem.jupiter_belt_cloud",
				"Jovian Belt Cloud",
				"Jupiter-Gürtelwolke",
				"Jupiter-övfelhő");
		add(rows, "block.intersolarsystem.jupiter_orange_cloud",
				"Jovian Orange Cloud",
				"Orange Jupiterwolke",
				"Narancs Jupiter-felhő");
		add(rows, "block.intersolarsystem.white_oval_cloud",
				"White Oval Cloud",
				"Weiße Ovalwolke",
				"Fehér ovális felhő");
		add(rows, "block.intersolarsystem.brown_barge_cloud",
				"Brown Barge Cloud",
				"Braune Barkenwolke",
				"Barna bárkafelhő");
		add(rows, "block.intersolarsystem.saturn_gold_cloud",
				"Saturnian Gold Cloud",
				"Goldene Saturnwolke",
				"Arany szaturnuszi felhő");
		add(rows, "block.intersolarsystem.saturn_pale_cloud",
				"Saturnian Pale Cloud",
				"Blasse Saturnwolke",
				"Halvány szaturnuszi felhő");
		add(rows, "block.intersolarsystem.uranus_teal_cloud",
				"Uranian Teal Cloud",
				"Blaugrüne Uranuswolke",
				"Kékeszöld uránuszi felhő");
		add(rows, "block.intersolarsystem.uranus_bright_cloud",
				"Uranian Bright Cloud",
				"Helle Uranuswolke",
				"Fényes uránuszi felhő");
		add(rows, "block.intersolarsystem.neptune_deep_cloud",
				"Neptunian Deep Cloud",
				"Tiefe Neptunwolke",
				"Mély neptunuszi felhő");
		add(rows, "block.intersolarsystem.cirrus_cloud",
				"Methane Cirrus",
				"Methan-Zirrus",
				"Metán pehelyfelhő");
		add(rows, "block.intersolarsystem.thunderhead_cloud",
				"Thunderhead Cloud",
				"Gewitterturm-Wolke",
				"Zivatartorony-felhő");
		add(rows, "block.intersolarsystem.lightning_cloud",
				"Lightning-Lit Cloud",
				"Blitzerhellte Wolke",
				"Villámfényű felhő");
		add(rows, "block.intersolarsystem.haze_wisp",
				"Haze Wisp",
				"Dunstschleier",
				"Párafátyol");
		add(rows, "block.intersolarsystem.venus_tessera",
				"Venusian Tessera",
				"Venus-Tessera",
				"Vénuszi tesszera");
		add(rows, "block.intersolarsystem.mercury_bright_ray",
				"Bright Ray Ejecta",
				"Helle Strahlenauswurf",
				"Fényes sugársáv-törmelék");
		add(rows, "block.intersolarsystem.ceres_dark_regolith",
				"Dark Cererian Regolith",
				"Dunkler Ceres-Regolith",
				"Sötét Ceres-regolit");
		add(rows, "block.intersolarsystem.io_red_sulfur",
				"Red Sulfur",
				"Roter Schwefel",
				"Vörös kén");
		add(rows, "block.intersolarsystem.europa_chaos_ice",
				"Chaos Terrain Ice",
				"Chaos-Eis",
				"Káoszterep-jég");
		add(rows, "block.intersolarsystem.titan_organic_plain",
				"Titan Organic Plain",
				"Titan-Organikebene",
				"Titáni szerves síkság");
		add(rows, "block.intersolarsystem.enceladus_blue_ice",
				"Fresh Blue Ice",
				"Frisches Blaueis",
				"Friss kék jég");
		add(rows, "block.intersolarsystem.miranda_grey_regolith",
				"Mirandan Grey Regolith",
				"Grauer Miranda-Regolith",
				"Szürke mirandai regolit");
		add(rows, "block.intersolarsystem.titania_dark_regolith",
				"Dark Titanian Regolith",
				"Dunkler Titania-Regolith",
				"Sötét titániai regolit");
		add(rows, "block.intersolarsystem.triton_pink_frost",
				"Pink Nitrogen Frost",
				"Rosa Stickstoffreif",
				"Rózsaszín nitrogéndér");
		add(rows, "block.intersolarsystem.vael_hull",
				"Vael Hull Plating",
				"Vael-Rumpfpanzerung",
				"Vael hajótestburkolat");
		add(rows, "block.intersolarsystem.vael_panel",
				"Vael Panel",
				"Vael-Paneel",
				"Vael panel");
		add(rows, "block.intersolarsystem.vael_trim",
				"Vael Glow Seam",
				"Vael-Leuchtnaht",
				"Vael fényvarrat");
		add(rows, "block.intersolarsystem.vael_light",
				"Vael Light Tile",
				"Vael-Leuchtfliese",
				"Vael fénylap");
		add(rows, "block.intersolarsystem.vael_floor",
				"Vael Hex Floor",
				"Vael-Sechseckboden",
				"Vael hatszögpadló");
		add(rows, "block.intersolarsystem.vael_glass",
				"Vael Tinted Glass",
				"Vael-Tönungsglas",
				"Vael színezett üveg");
		add(rows, "block.intersolarsystem.vael_pillar",
				"Vael Pillar",
				"Vael-Säule",
				"Vael oszlop");
		add(rows, "block.intersolarsystem.lumen_soil",
				"Lumen Soil",
				"Lumenerde",
				"Lumenföld");
		add(rows, "block.intersolarsystem.lumen_moss",
				"Lumen Moss",
				"Lumenmoos",
				"Lumenmoha");
		add(rows, "block.intersolarsystem.flare_crystal",
				"Flare Crystal",
				"Flare-Kristall",
				"Flerkristály");
		add(rows, "block.intersolarsystem.cryo_pearl_ice",
				"Cryo Pearl Ice",
				"Kryoperlen-Eis",
				"Kriogyöngyös jég");
		add(rows, "block.intersolarsystem.glow_frond",
				"Glow Frond",
				"Leuchtwedel",
				"Fénypáfrány");
		add(rows, "block.intersolarsystem.habitat_console",
				"Habitat Console",
				"Habitatkonsole",
				"Lakosztálykonzol");
		add(rows, "item.intersolarsystem.graviton_chip",
				"Graviton Chip",
				"Gravitonchip",
				"Gravitonzseton");
		add(rows, "item.intersolarsystem.flare_shard",
				"Flare Shard",
				"Flare-Splitter",
				"Flerszilánk");
		add(rows, "item.intersolarsystem.cryo_pearl",
				"Cryo Pearl",
				"Kryoperle",
				"Kriogyöngy");
		add(rows, "item.intersolarsystem.habitat_key",
				"Habitat Key",
				"Habitatschlüssel",
				"Lakosztálykulcs");
		add(rows, "item.intersolarsystem.lumen_fruit",
				"Lumen Fruit",
				"Lumenfrucht",
				"Lumengyümölcs");
		add(rows, "item.intersolarsystem.singularity_lens",
				"Singularity Lens",
				"Singularitätslinse",
				"Szingularitáslencse");
		add(rows, "item.intersolarsystem.vael_spawn_egg",
				"Vael Spawn Egg",
				"Vael-Spawn-Ei",
				"Vael idézőtojás");
		add(rows, "entity.intersolarsystem.vael",
				"Vael",
				"Vael",
				"Vael");
		add(rows, "entity.intersolarsystem.vael.provisioner",
				"Vael Provisioner",
				"Vael-Versorger",
				"Vael ellátó");
		add(rows, "entity.intersolarsystem.vael.artificer",
				"Vael Artificer",
				"Vael-Kunstschmied",
				"Vael mester");
		add(rows, "entity.intersolarsystem.vael.archivist",
				"Vael Archivist",
				"Vael-Archivar",
				"Vael archivárius");
		add(rows, "entity.intersolarsystem.vael.builder",
				"Vael Builder",
				"Vael-Baumeister",
				"Vael építő");
		add(rows, "entity.intersolarsystem.vael.concierge",
				"Vael Concierge",
				"Vael-Concierge",
				"Vael portás");
		add(rows, "body.intersolarsystem.umbra",
				"Umbra (black hole)",
				"Umbra (Schwarzes Loch)",
				"Umbra (fekete lyuk)");
		add(rows, "mothership.intersolarsystem.place.umbra_orbit",
				"Umbra, Halo station",
				"Umbra, Halo-Station",
				"Umbra, Halo-állomás");
		add(rows, "site.intersolarsystem.umbra.halo_station",
				"Halo Station",
				"Halo-Station",
				"Halo-állomás");
		add(rows, "site.intersolarsystem.proxima_d.vael_harvester",
				"Vael Flare Harvester",
				"Vael-Flare-Sammler",
				"Vael flerkollektor");
		add(rows, "site.intersolarsystem.proxima_c.vael_array",
				"Vael Listening Array",
				"Vael-Lauschantennen",
				"Vael lehallgató antennasor");
		add(rows, "message.intersolarsystem.habitat.claimed",
				"This suite is yours now. You will wake here.",
				"Diese Suite gehört jetzt dir. Hier wirst du erwachen.",
				"Ez a lakosztály most már a tiéd. Itt fogsz ébredni.");
		add(rows, "message.intersolarsystem.habitat.opened",
				"Doors opened.",
				"Türen geöffnet.",
				"Ajtók kinyitva.");
		add(rows, "message.intersolarsystem.habitat.closed",
				"Doors closed.",
				"Türen geschlossen.",
				"Ajtók bezárva.");
		add(rows, "message.intersolarsystem.habitat.taken",
				"This suite belongs to %s.",
				"Diese Suite gehört %s.",
				"Ez a lakosztály %s tulajdona.");
		add(rows, "message.intersolarsystem.habitat.free",
				"A free suite: a habitat key from the concierge makes it yours.",
				"Eine freie Suite: ein Habitatschlüssel vom Concierge macht sie zu deiner.",
				"Szabad lakosztály: a portástól kapott lakosztálykulcs a tiéddé teszi.");
		add(rows, "message.intersolarsystem.umbra.caught",
				"The station's tractor field caught you and set you down on the dock.",
				"Das Traktorfeld der Station hat dich aufgefangen und am Dock abgesetzt.",
				"Az állomás vonósugara elkapott, és letett a dokkon.");
		add(rows, "objective.intersolarsystem.chapter.earth",
				"The Dead Earth",
				"Die tote Erde",
				"A halott Föld");
		add(rows, "objective.intersolarsystem.chapter.spaceport",
				"The Kármán Spaceport",
				"Der Kármán-Raumhafen",
				"A Kármán-űrkikötő");
		add(rows, "objective.intersolarsystem.chapter.inner",
				"The Inner System",
				"Das innere System",
				"A belső Naprendszer");
		add(rows, "objective.intersolarsystem.chapter.giants",
				"The Giants",
				"Die Riesen",
				"Az óriásbolygók");
		add(rows, "objective.intersolarsystem.chapter.edge",
				"The Edge",
				"Der Rand",
				"A Naprendszer pereme");
		add(rows, "objective.intersolarsystem.chapter.proxima",
				"Proxima Centauri",
				"Proxima Centauri",
				"Proxima Centauri");
		add(rows, "objective.intersolarsystem.chapter.ship",
				"Side: The Mothership",
				"Neben: Das Mutterschiff",
				"Mellék: Az anyahajó");
		add(rows, "objective.intersolarsystem.chapter.vael",
				"Side: Umbra and the Vael",
				"Neben: Umbra und die Vael",
				"Mellék: Umbra és a vaelek");
		add(rows, "objective.intersolarsystem.chapter.free",
				"Free Roam",
				"Freies Spiel",
				"Szabad játék");
		add(rows, "objective.intersolarsystem.chapter.locked",
				"???",
				"???",
				"???");
		add(rows, "objective.intersolarsystem.board_ship",
				"Board your ship",
				"Betritt dein Schiff",
				"Szállj be a hajódba");
		add(rows, "objective.intersolarsystem.board_ship.desc",
				"Your half-buried ship stands east of the spawn point. Open the barrel beside it, then right-click the ship door.",
				"Dein halb verschüttetes Schiff steht östlich des Startpunkts. Öffne das Fass daneben und klicke dann rechts auf die Schiffstür.",
				"A félig betemetett hajód a kezdőponttól keletre áll. Nyisd ki a mellette lévő hordót, aztán jobb klikk a hajóajtóra.");
		add(rows, "objective.intersolarsystem.aluminium",
				"Smelt aluminium",
				"Schmilz Aluminium",
				"Olvassz alumíniumot");
		add(rows, "objective.intersolarsystem.aluminium.desc",
				"Mine bauxite (red-brown ore, a stone pickaxe is enough) and smelt it into an aluminium ingot.",
				"Baue Bauxit ab (rotbraunes Erz, eine Steinspitzhacke reicht) und schmilz es zu einem Aluminiumbarren.",
				"Bányássz bauxitot (vörösbarna érc, elég a kőcsákány), és olvaszd alumíniumrúddá.");
		add(rows, "objective.intersolarsystem.titanium",
				"Make a titanium plate",
				"Stelle eine Titanplatte her",
				"Készíts titánlemezt");
		add(rows, "objective.intersolarsystem.titanium.desc",
				"Titanium ore lies between -40 and 70 and needs an iron pickaxe. Smelt it into ingots and press them into plates.",
				"Titanerz liegt zwischen -40 und 70 und braucht eine Eisenspitzhacke. Schmilz es zu Barren und presse daraus Platten.",
				"A titánérc -40 és 70 között van, vascsákány kell hozzá. Olvaszd rúddá, abból készül a lemez.");
		add(rows, "objective.intersolarsystem.ion_drive",
				"Install the ion drive",
				"Baue den Ionenantrieb ein",
				"Szereld be az ionhajtóművet");
		add(rows, "objective.intersolarsystem.ion_drive.desc",
				"Craft the ion drive kit and right-click the navigation console with it while the ship is landed. Travel gets three times faster.",
				"Stelle das Ionenantrieb-Set her und klicke damit bei gelandetem Schiff auf die Navigationskonsole. Reisen werden dreimal so schnell.",
				"Készítsd el az ionhajtómű-készletet, és leszállt hajónál kattints vele a navigációs konzolra. Az utak háromszor gyorsabbak lesznek.");
		add(rows, "objective.intersolarsystem.orbit",
				"Reach Earth orbit",
				"Erreiche die Erdumlaufbahn",
				"Juss fel a Föld körüli pályára");
		add(rows, "objective.intersolarsystem.orbit.desc",
				"Pick Earth orbit on the navigation console, go through the launch checklist and lift off. The ISS waits up there.",
				"Wähle an der Navigationskonsole die Erdumlaufbahn, gehe die Startcheckliste durch und starte. Oben wartet die ISS.",
				"Válaszd a navigációs konzolon a Föld körüli pályát, menj végig az indulási ellenőrzőlistán, és szállj fel. Fent az ISS vár.");
		add(rows, "objective.intersolarsystem.moon",
				"Land on the Moon",
				"Lande auf dem Mond",
				"Szállj le a Holdra");
		add(rows, "objective.intersolarsystem.moon.desc",
				"Fly on to the Moon. Bring a spacesuit and oxygen: helium-3 regolith, ilmenite and mare basalt are waiting there.",
				"Fliege weiter zum Mond. Nimm Raumanzug und Sauerstoff mit: dort warten Helium-3-Regolith, Ilmenit und Mare-Basalt.",
				"Repülj tovább a Holdra. Űrruha és oxigén kell: ott van a hélium-3 regolit, az ilmenit és a mare bazalt.");
		add(rows, "objective.intersolarsystem.fusion_drive",
				"Install the fusion drive",
				"Baue den Fusionsantrieb ein",
				"Szereld be a fúziós hajtóművet");
		add(rows, "objective.intersolarsystem.fusion_drive.desc",
				"The fusion drive kit needs uranium from Earth and helium-3 from the Moon. Install it at the navigation console.",
				"Das Fusionsantrieb-Set braucht Uran von der Erde und Helium-3 vom Mond. Baue es an der Navigationskonsole ein.",
				"A fúziós hajtómű-készlethez urán kell a Földről és hélium-3 a Holdról. A navigációs konzolon szereled be.");
		add(rows, "objective.intersolarsystem.spaceport",
				"Find the Kármán Spaceport",
				"Finde den Kármán-Raumhafen",
				"Találd meg a Kármán-űrkikötőt");
		add(rows, "objective.intersolarsystem.spaceport.desc",
				"The starting barrel holds a map with a red X. Right-click any control cabinet there: it tells you what comes next and which way.",
				"Im Startfass liegt eine Karte mit rotem X. Klicke dort rechts auf einen Schaltschrank: Er sagt dir, was als Nächstes kommt und wohin.",
				"A kezdőhordóban van egy térkép piros X-szel. Ott jobb klikk bármelyik vezérlőszekrényre: megmondja, mi jön és merre.");
		add(rows, "objective.intersolarsystem.facilities",
				"Restore the spaceport",
				"Stelle den Raumhafen wieder her",
				"Állítsd helyre az űrkikötőt");
		add(rows, "objective.intersolarsystem.facilities.desc",
				"Clear the rubble, hand in the materials and calibrate: power plant, launch centre, fabrication hall, fuel depot, assembly crane.",
				"Räume den Schutt weg, liefere das Material ab und kalibriere: Kraftwerk, Startzentrum, Fertigungshalle, Treibstofflager, Montagekran.",
				"Takarítsd el a törmeléket, add le az anyagot és kalibrálj: erőmű, indítóközpont, gyártócsarnok, üzemanyagtelep, szerelődaru.");
		add(rows, "objective.intersolarsystem.sections",
				"Build the mothership",
				"Baue das Mutterschiff",
				"Építsd meg az anyahajót");
		add(rows, "objective.intersolarsystem.sections.desc",
				"Make the section kits at the fabricator and hand them to the crane console in order. The crane builds the wheel block by block.",
				"Stelle die Sektionssätze am Fertiger her und gib sie der Reihe nach an die Kran-Konsole. Der Kran baut das Rad Block für Block.",
				"A gyártógépen készülnek a szekciókészletek; sorban add őket a darukonzolnak. A daru blokkról blokkra építi fel a kereket.");
		add(rows, "objective.intersolarsystem.launch",
				"Launch the mothership",
				"Starte das Mutterschiff",
				"Indítsd el az anyahajót");
		add(rows, "objective.intersolarsystem.launch.desc",
				"With all ten sections done and 600 propellant in the depot, sneak + right-click the crane console with an empty hand.",
				"Wenn alle zehn Sektionen fertig sind und 600 Treibstoff im Lager liegen: Schleichen + Rechtsklick mit leerer Hand auf die Kran-Konsole.",
				"Ha mind a tíz szekció kész, és 600 hajtóanyag van a telepen: guggolás + jobb klikk üres kézzel a darukonzolra.");
		add(rows, "objective.intersolarsystem.mars",
				"Land on Mars",
				"Lande auf dem Mars",
				"Szállj le a Marsra");
		add(rows, "objective.intersolarsystem.mars.desc",
				"Fly the mothership to Mars orbit from the helm, then take the hangar lift down.",
				"Fliege das Mutterschiff vom Steuer aus in die Marsumlaufbahn und nimm dann den Hangarlift nach unten.",
				"Vidd az anyahajót a kormányállásról a Mars körüli pályára, aztán a hangárlifttel le.");
		add(rows, "objective.intersolarsystem.belt",
				"Visit the asteroid belt",
				"Besuche den Asteroidengürtel",
				"Látogass el a kisbolygóövbe");
		add(rows, "objective.intersolarsystem.belt.desc",
				"Iridium hides in the asteroid belt and on Ceres. You need it for the plasma drive.",
				"Im Asteroidengürtel und auf Ceres steckt Iridium. Du brauchst es für den Plasmaantrieb.",
				"A kisbolygóövben és a Ceresen irídium van. A plazmahajtóműhöz kell.");
		add(rows, "objective.intersolarsystem.plasma_drive",
				"Fit the plasma drive",
				"Rüste den Plasmaantrieb nach",
				"Szereld fel a plazmahajtóművet");
		add(rows, "objective.intersolarsystem.plasma_drive.desc",
				"Hold the plasma drive kit and right-click the mothership's helm. Tier 4 opens the Jupiter system.",
				"Halte das Plasmaantrieb-Set und klicke rechts auf das Steuer des Mutterschiffs. Stufe 4 öffnet das Jupitersystem.",
				"A plazmahajtómű-készletet kézben tartva kattints az anyahajó kormányára. A 4-es szint megnyitja a Jupiter rendszerét.");
		add(rows, "objective.intersolarsystem.jupiter",
				"Reach Jupiter",
				"Erreiche Jupiter",
				"Juss el a Jupiterhez");
		add(rows, "objective.intersolarsystem.jupiter.desc",
				"Take the mothership to Jupiter. Metallic hydrogen floats in its clouds; Io, Europa, Ganymede and Callisto circle it.",
				"Bringe das Mutterschiff zum Jupiter. In seinen Wolken schwebt metallischer Wasserstoff; Io, Europa, Ganymed und Kallisto umkreisen ihn.",
				"Vidd az anyahajót a Jupiterhez. A felhőiben fémes hidrogén lebeg; körülötte az Io, az Európa, a Ganümédész és a Kallisztó.");
		add(rows, "objective.intersolarsystem.hydrogen_drive",
				"Fit the metallic hydrogen drive",
				"Rüste den Metallwasserstoff-Antrieb nach",
				"Szereld fel a fémeshidrogén-hajtóművet");
		add(rows, "objective.intersolarsystem.hydrogen_drive.desc",
				"Build the kit around the plasma kit with metallic hydrogen from Jupiter and fit it at the helm. Tier 5 reaches Saturn.",
				"Baue das Set um das Plasma-Set mit metallischem Wasserstoff vom Jupiter und rüste es am Steuer nach. Stufe 5 erreicht Saturn.",
				"A készlet a plazmakészlet köré épül, fémes hidrogénnel a Jupiterről; a kormánynál szereled fel. Az 5-ös szint eléri a Szaturnuszt.");
		add(rows, "objective.intersolarsystem.saturn",
				"Reach Saturn",
				"Erreiche Saturn",
				"Juss el a Szaturnuszhoz");
		add(rows, "objective.intersolarsystem.saturn.desc",
				"The rings hold heavy-water ice, Titan holds tholin resin: both go into the deuterium torch.",
				"Die Ringe enthalten Schwerwassereis, Titan enthält Tholinharz: beides kommt in die Deuteriumfackel.",
				"A gyűrűkben nehézvíz-jég, a Titánon tolingyanta van: mindkettő a deutériumfáklyába kell.");
		add(rows, "objective.intersolarsystem.deuterium_drive",
				"Fit the deuterium torch",
				"Rüste die Deuteriumfackel nach",
				"Szereld fel a deutériumfáklyát");
		add(rows, "objective.intersolarsystem.deuterium_drive.desc",
				"Fit the deuterium torch kit at the helm. Tier 6 reaches Uranus, Neptune and Pluto.",
				"Rüste das Deuteriumfackel-Set am Steuer nach. Stufe 6 erreicht Uranus, Neptun und Pluto.",
				"Szereld fel a deutériumfáklya-készletet a kormánynál. A 6-os szint eléri az Uránuszt, a Neptunuszt és a Plútót.");
		add(rows, "objective.intersolarsystem.ice_giants",
				"Visit both ice giants",
				"Besuche beide Eisriesen",
				"Látogasd meg mindkét jégóriást");
		add(rows, "objective.intersolarsystem.ice_giants.desc",
				"Go to Uranus and to Neptune. A log at Triton's outpost names a moon no console knows about.",
				"Fliege zu Uranus und zu Neptun. Ein Logbuch im Außenposten auf Triton nennt einen Mond, den keine Konsole kennt.",
				"Menj el az Uránuszhoz és a Neptunuszhoz. A Triton bázisán egy napló olyan holdat nevez meg, amit egy konzol sem ismer.");
		add(rows, "objective.intersolarsystem.pluto",
				"Reach Pluto",
				"Erreiche Pluto",
				"Juss el a Plútóig");
		add(rows, "objective.intersolarsystem.pluto.desc",
				"Pluto, Charon and the Kuiper belt are at the edge of what tier 6 can reach. Pack for extreme cold.",
				"Pluto, Charon und der Kuipergürtel liegen am Rand dessen, was Stufe 6 erreicht. Pack für extreme Kälte.",
				"A Plútó, a Kharón és a Kuiper-öv a 6-os szint határán van. Készülj a szélsőséges hidegre.");
		add(rows, "objective.intersolarsystem.turbo_drive",
				"Fit the turbo drive",
				"Rüste den Turboantrieb nach",
				"Szereld fel a turbóhajtóművet");
		add(rows, "objective.intersolarsystem.turbo_drive.desc",
				"Silent crystals grow under the nameless moon's survey rig. With diamonds and deuterium ice they make the tier 7 kit.",
				"Unter dem Vermessungsturm des namenlosen Mondes wachsen stumme Kristalle. Mit Diamanten und Deuteriumeis ergeben sie das Stufe-7-Set.",
				"A névtelen hold felmérő állványa alatt néma kristályok nőnek. Gyémánttal és deutériumjéggel ezekből lesz a 7-es készlet.");
		add(rows, "objective.intersolarsystem.oort",
				"Reach the Oort cloud",
				"Erreiche die Oortsche Wolke",
				"Juss el az Oort-felhőig");
		add(rows, "objective.intersolarsystem.oort.desc",
				"The last stop of the Solar System. The Seeder beacon's terminal is somewhere out there.",
				"Die letzte Station des Sonnensystems. Irgendwo dort draußen ist das Terminal des Säer-Leuchtfeuers.",
				"A Naprendszer utolsó állomása. Valahol odakint van a Magvető jeladójának terminálja.");
		add(rows, "objective.intersolarsystem.proxima_found",
				"Find the way to Proxima",
				"Finde den Weg nach Proxima",
				"Találd meg az utat a Proximához");
		add(rows, "objective.intersolarsystem.proxima_found.desc",
				"Read the Seeder beacon's terminal in the Oort cloud (log 43). It puts the three Proxima worlds on the console.",
				"Lies das Terminal des Säer-Leuchtfeuers in der Oortschen Wolke (Log 43). Es setzt die drei Proxima-Welten auf die Konsole.",
				"Olvasd el a Magvető jeladójának terminálját az Oort-felhőben (43. napló). Ez felteszi a három Proxima-világot a konzolra.");
		add(rows, "objective.intersolarsystem.proxima_b",
				"Land on Proxima b",
				"Lande auf Proxima b",
				"Szállj le a Proxima b-re");
		add(rows, "objective.intersolarsystem.proxima_b.desc",
				"A living world, breathable air, and Redwell: the city of the Seeder's people. Trade with them, or settle down.",
				"Eine lebende Welt, atembare Luft und Rotbrunn: die Stadt des Säer-Volkes. Handle mit ihnen oder lass dich nieder.",
				"Élő világ, belélegezhető levegő, és Vöröskút: a Magvető népének városa. Kereskedj velük, vagy telepedj le.");
		add(rows, "objective.intersolarsystem.proxima_cd",
				"Explore Proxima c and d",
				"Erkunde Proxima c und d",
				"Fedezd fel a Proxima c-t és d-t");
		add(rows, "objective.intersolarsystem.proxima_cd.desc",
				"Something older than the Seeder left machines on both: a flare harvester on d, an antenna array on c.",
				"Etwas Älteres als der Säer hat auf beiden Maschinen hinterlassen: einen Fackelsammler auf d, eine Antennenreihe auf c.",
				"Valami, ami a Magvetőnél régebbi, gépeket hagyott mindkettőn: a d-n flerkollektort, a c-n antennasort.");
		add(rows, "objective.intersolarsystem.research_ship",
				"Assemble the research shuttle",
				"Baue die Forschungsfähre",
				"Szereld össze a kutatókompot");
		add(rows, "objective.intersolarsystem.research_ship.desc",
				"Make the shuttle kit at the fabricator and right-click the hangar control desk with it. The shuttle lands on moons too.",
				"Stelle das Fähren-Set am Fertiger her und klicke damit auf das Hangar-Steuerpult. Die Fähre landet auch auf Monden.",
				"Készítsd el a kompkészletet a gyártógépen, és kattints vele a hangár-vezérlőpultra. A komp a holdakra is leszáll.");
		add(rows, "objective.intersolarsystem.modules",
				"Close the wheel",
				"Schließe das Rad",
				"Zárd be a kereket");
		add(rows, "objective.intersolarsystem.modules.desc",
				"Build the four modules with the space crane console in the hangar. Each fills a gap in the ring; all four make it whole.",
				"Baue die vier Module mit der Raumkran-Konsole im Hangar. Jedes füllt eine Lücke im Ring; alle vier schließen ihn.",
				"Építsd meg a négy modult a hangár űrdaru-konzoljával. Mindegyik egy rést tölt ki a gyűrűben; a négy együtt bezárja.");
		add(rows, "objective.intersolarsystem.umbra_found",
				"Find what Proxima hides",
				"Finde, was Proxima verbirgt",
				"Fedezd fel, mit rejt a Proxima");
		add(rows, "objective.intersolarsystem.umbra_found.desc",
				"Read the flare harvester on Proxima d (log 48), then the antenna array's terminal on Proxima c (log 49).",
				"Lies den Fackelsammler auf Proxima d (Log 48), dann das Terminal der Antennenreihe auf Proxima c (Log 49).",
				"Olvasd el a Proxima d flerkollektorát (48. napló), aztán a Proxima c antennasorának terminálját (49. napló).");
		add(rows, "objective.intersolarsystem.umbra_visit",
				"Go to Umbra",
				"Fliege zu Umbra",
				"Repülj az Umbrához");
		add(rows, "objective.intersolarsystem.umbra_visit.desc",
				"Take the mothership to the black hole. The lift sets you down on the Halo station.",
				"Bringe das Mutterschiff zum Schwarzen Loch. Der Lift setzt dich auf der Halo-Station ab.",
				"Vidd az anyahajót a fekete lyukhoz. A lift a Halo-állomásra tesz le.");
		add(rows, "objective.intersolarsystem.vael_trade",
				"Trade with the Vael",
				"Handle mit den Vael",
				"Kereskedj a vaelekkel");
		add(rows, "objective.intersolarsystem.vael_trade.desc",
				"The archivist swaps emeralds for graviton tokens. The market sells what no other world has.",
				"Der Archivar tauscht Smaragde gegen Gravitonmarken. Der Markt verkauft, was keine andere Welt hat.",
				"Az archivárius smaragdot vált gravitonzsetonra. A piacon olyat kapsz, amit máshol sehol.");
		add(rows, "objective.intersolarsystem.vael_home",
				"Make a home on the Halo",
				"Richte dich auf dem Halo ein",
				"Költözz be a Halóra");
		add(rows, "objective.intersolarsystem.vael_home.desc",
				"Buy a suite key from the concierge and use it on a free suite's console. You will wake up there from now on.",
				"Kaufe beim Portier einen Suitenschlüssel und benutze ihn an der Konsole einer freien Suite. Ab dann wachst du dort auf.",
				"Vegyél lakosztálykulcsot a portástól, és használd egy szabad lakosztály konzolján. Ezentúl ott ébredsz.");
		add(rows, "objective.intersolarsystem.all_done",
				"Everything is done",
				"Alles erledigt",
				"Minden kész");
		add(rows, "objective.intersolarsystem.all_done.desc",
				"The story is told. Live in Redwell, on the Halo, or anywhere between.",
				"Die Geschichte ist erzählt. Lebe in Rotbrunn, auf dem Halo oder irgendwo dazwischen.",
				"A történet véget ért. Élj Vöröskútban, a Halón, vagy valahol a kettő között.");
		add(rows, "objective.intersolarsystem.completed",
				"Objective complete: %s",
				"Ziel erreicht: %s",
				"Cél teljesítve: %s");
		add(rows, "objective.intersolarsystem.banner",
				"OBJECTIVE COMPLETE",
				"ZIEL ERREICHT",
				"CÉL TELJESÍTVE");
		add(rows, "objective.intersolarsystem.unknown",
				"???",
				"???",
				"???");
		add(rows, "objective.intersolarsystem.journal",
				"Journal",
				"Tagebuch",
				"Napló");
		add(rows, "objective.intersolarsystem.journal.total",
				"Main story %s",
				"Hauptgeschichte %s",
				"Fő történet %s");
		add(rows, "objective.intersolarsystem.journal.empty",
				"Waiting for the server…",
				"Warte auf den Server…",
				"Várakozás a szerverre…");
		add(rows, "objective.intersolarsystem.hud_editor",
				"Edit HUD…",
				"HUD bearbeiten…",
				"HUD szerkesztése…");
		add(rows, "objective.intersolarsystem.panel_on",
				"Panel: shown",
				"Panel: sichtbar",
				"Panel: látszik");
		add(rows, "objective.intersolarsystem.panel_off",
				"Panel: hidden",
				"Panel: verborgen",
				"Panel: rejtve");
		add(rows, "key.intersolarsystem.objectives",
				"Objectives journal",
				"Zieltagebuch",
				"Célok naplója");
		add(rows, "key.intersolarsystem.hud_editor",
				"HUD editor",
				"HUD-Editor",
				"HUD-szerkesztő");
		add(rows, "key.category.intersolarsystem.main",
				"InterSolarSystem",
				"InterSolarSystem",
				"InterSolarSystem");
		add(rows, "hud.intersolarsystem.editor",
				"HUD editor",
				"HUD-Editor",
				"HUD-szerkesztő");
		add(rows, "hud.intersolarsystem.reset",
				"Reset all",
				"Alles zurücksetzen",
				"Mind alaphelyzetbe");
		add(rows, "hud.intersolarsystem.help1",
				"Drag to move · scroll to resize",
				"Ziehen zum Verschieben · Scrollen zum Skalieren",
				"Húzd a mozgatáshoz · görgess az átméretezéshez");
		add(rows, "hud.intersolarsystem.help2",
				"Right-click to hide or show",
				"Rechtsklick zum Aus- oder Einblenden",
				"Jobb klikk: elrejtés vagy megjelenítés");
		add(rows, "hud.intersolarsystem.hidden",
				"%s (hidden)",
				"%s (verborgen)",
				"%s (rejtve)");
		add(rows, "hud.intersolarsystem.slot.ship_status",
				"Ship status",
				"Schiffsstatus",
				"Hajóállapot");
		add(rows, "hud.intersolarsystem.slot.radar",
				"Radar",
				"Radar",
				"Radar");
		add(rows, "hud.intersolarsystem.slot.tape",
				"Tape captions",
				"Band-Untertitel",
				"Szalagfeliratok");
		add(rows, "hud.intersolarsystem.slot.objectives",
				"Objectives",
				"Ziele",
				"Célok");
		add(rows, "hud.intersolarsystem.slot.objective_banner",
				"Objective banner",
				"Ziel-Banner",
				"Célértesítő");
		add(rows, "hud.intersolarsystem.slot.hotbar",
				"Hotbar",
				"Schnellleiste",
				"Gyorssáv");
		add(rows, "hud.intersolarsystem.slot.health",
				"Health",
				"Gesundheit",
				"Életerő");
		add(rows, "hud.intersolarsystem.slot.food",
				"Food and air",
				"Hunger und Luft",
				"Éhség és levegő");
		add(rows, "hud.intersolarsystem.slot.effects",
				"Effects",
				"Effekte",
				"Hatások");
		add(rows, "hud.intersolarsystem.slot.boss",
				"Boss bar",
				"Bossleiste",
				"Főellenség-sáv");
		add(rows, "hud.intersolarsystem.slot.scoreboard",
				"Scoreboard",
				"Anzeigetafel",
				"Pontszámtábla");
		add(rows, "advancement.intersolarsystem.story.root",
				"InterSolarSystem",
				"InterSolarSystem",
				"InterSolarSystem");
		add(rows, "advancement.intersolarsystem.story.root.desc",
				"The Earth is dead. The way out is up.",
				"Die Erde ist tot. Der Ausweg führt nach oben.",
				"A Föld halott. A kiút felfelé vezet.");
		add(rows, "advancement.intersolarsystem.story.board_ship",
				"All Aboard",
				"Alle an Bord",
				"Fedélzeten");
		add(rows, "advancement.intersolarsystem.story.aluminium",
				"Light Metal",
				"Leichtmetall",
				"Könnyűfém");
		add(rows, "advancement.intersolarsystem.story.titanium",
				"Hard Shell",
				"Harte Schale",
				"Kemény héj");
		add(rows, "advancement.intersolarsystem.story.ion_drive",
				"Ion Wind",
				"Ionenwind",
				"Ionszél");
		add(rows, "advancement.intersolarsystem.story.orbit",
				"Above the Ash",
				"Über der Asche",
				"A hamu fölött");
		add(rows, "advancement.intersolarsystem.story.moon",
				"Second Footprints",
				"Zweite Fußspuren",
				"Második lábnyomok");
		add(rows, "advancement.intersolarsystem.story.fusion_drive",
				"A Small Sun",
				"Eine kleine Sonne",
				"Egy kis nap");
		add(rows, "advancement.intersolarsystem.story.spaceport",
				"X Marks the Spot",
				"X markiert die Stelle",
				"Ahol az X van");
		add(rows, "advancement.intersolarsystem.story.facilities",
				"Lights On",
				"Licht an",
				"Felkapcsolt fények");
		add(rows, "advancement.intersolarsystem.story.sections",
				"The Wheel Takes Shape",
				"Das Rad nimmt Gestalt an",
				"Formát ölt a kerék");
		add(rows, "advancement.intersolarsystem.story.launch",
				"Exodus",
				"Exodus",
				"Kivonulás");
		add(rows, "advancement.intersolarsystem.story.mars",
				"Red Dust",
				"Roter Staub",
				"Vörös por");
		add(rows, "advancement.intersolarsystem.story.belt",
				"Rubble Field",
				"Trümmerfeld",
				"Törmelékmező");
		add(rows, "advancement.intersolarsystem.story.plasma_drive",
				"Plasma",
				"Plasma",
				"Plazma");
		add(rows, "advancement.intersolarsystem.story.jupiter",
				"King of Planets",
				"König der Planeten",
				"A bolygók királya");
		add(rows, "advancement.intersolarsystem.story.hydrogen_drive",
				"Metal from Gas",
				"Metall aus Gas",
				"Fém a gázból");
		add(rows, "advancement.intersolarsystem.story.saturn",
				"Lord of the Rings",
				"Herr der Ringe",
				"A gyűrűk ura");
		add(rows, "advancement.intersolarsystem.story.deuterium_drive",
				"Heavy Water",
				"Schweres Wasser",
				"Nehézvíz");
		add(rows, "advancement.intersolarsystem.story.ice_giants",
				"Blue and Bluer",
				"Blau und blauer",
				"Kék és még kékebb");
		add(rows, "advancement.intersolarsystem.story.pluto",
				"Not a Planet",
				"Kein Planet",
				"Nem bolygó");
		add(rows, "advancement.intersolarsystem.story.turbo_drive",
				"Silence Speaks",
				"Die Stille spricht",
				"Megszólal a csend");
		add(rows, "advancement.intersolarsystem.story.oort",
				"The Last Shore",
				"Das letzte Ufer",
				"Az utolsó part");
		add(rows, "advancement.intersolarsystem.story.proxima_found",
				"The Seeder's Trail",
				"Die Spur des Säers",
				"A Magvető nyomában");
		add(rows, "advancement.intersolarsystem.story.proxima_b",
				"A Living World",
				"Eine lebende Welt",
				"Élő világ");
		add(rows, "advancement.intersolarsystem.story.proxima_cd",
				"Older Than the Seeder",
				"Älter als der Säer",
				"A Magvetőnél is régebbi");
		add(rows, "advancement.intersolarsystem.story.umbra_found",
				"Darkness Has a Name",
				"Die Dunkelheit hat einen Namen",
				"A sötétnek neve van");
		add(rows, "advancement.intersolarsystem.story.umbra_visit",
				"Event Horizon",
				"Ereignishorizont",
				"Eseményhorizont");
		add(rows, "advancement.intersolarsystem.story.research_ship",
				"Little Sister",
				"Kleine Schwester",
				"A kishúg");
		add(rows, "advancement.intersolarsystem.story.modules",
				"Full Circle",
				"Der Kreis schließt sich",
				"Bezárul a kör");
		add(rows, "advancement.intersolarsystem.story.two_worlds",
				"Citizen of Two Worlds",
				"Bürger zweier Welten",
				"Két világ polgára");
		add(rows, "advancement.intersolarsystem.story.two_worlds.desc",
				"Sleep in a bed on Proxima b and claim a suite on the Halo",
				"Schlafe in einem Bett auf Proxima b und beziehe eine Suite auf dem Halo",
				"Aludj ágyban a Proxima b-n, és foglalj lakosztályt a Halón");
		add(rows, "advancement.intersolarsystem.redwell.root",
				"Earthly Life",
				"Irdisches Leben",
				"Földi lét");
		add(rows, "advancement.intersolarsystem.redwell.root.desc",
				"Sleep in a bed on Proxima b: Redwell is your home now",
				"Schlafe in einem Bett auf Proxima b: Rotbrunn ist jetzt dein Zuhause",
				"Aludj ágyban a Proxima b-n: mostantól Vöröskút az otthonod");
		add(rows, "advancement.intersolarsystem.redwell.trade",
				"Market Day",
				"Markttag",
				"Vásárnap");
		add(rows, "advancement.intersolarsystem.redwell.trade.desc",
				"Trade with a Redwell local",
				"Handle mit einem Einwohner von Rotbrunn",
				"Kereskedj egy vöröskúti lakossal");
		add(rows, "advancement.intersolarsystem.redwell.sow",
				"First Sowing",
				"Erste Aussaat",
				"Első vetés");
		add(rows, "advancement.intersolarsystem.redwell.sow.desc",
				"Sow wheat in the soil of Proxima b",
				"Säe Weizen in den Boden von Proxima b",
				"Vess búzát a Proxima b földjébe");
		add(rows, "advancement.intersolarsystem.redwell.breed",
				"Farmstead",
				"Hof",
				"Tanya");
		add(rows, "advancement.intersolarsystem.redwell.breed.desc",
				"Breed two animals on Proxima b",
				"Züchte zwei Tiere auf Proxima b",
				"Szaporíts két állatot a Proxima b-n");
		add(rows, "advancement.intersolarsystem.redwell.cat",
				"House Cat",
				"Hauskatze",
				"Házi macska");
		add(rows, "advancement.intersolarsystem.redwell.cat.desc",
				"Tame one of Redwell's cats",
				"Zähme eine der Katzen von Rotbrunn",
				"Szelídíts meg egy vöröskúti macskát");
		add(rows, "advancement.intersolarsystem.redwell.fish",
				"Quiet Water",
				"Stilles Wasser",
				"Csendes víz");
		add(rows, "advancement.intersolarsystem.redwell.fish.desc",
				"Catch something on Proxima b",
				"Fange etwas auf Proxima b",
				"Fogj ki valamit a Proxima b-n");
		add(rows, "advancement.intersolarsystem.redwell.bread",
				"Daily Bread",
				"Täglich Brot",
				"Mindennapi kenyér");
		add(rows, "advancement.intersolarsystem.redwell.bread.desc",
				"Eat bread under the red sun",
				"Iss Brot unter der roten Sonne",
				"Egyél kenyeret a vörös nap alatt");
		add(rows, "advancement.intersolarsystem.redwell.bell_tower",
				"The Captain's Log",
				"Das Logbuch des Kapitäns",
				"A kapitány naplója");
		add(rows, "advancement.intersolarsystem.redwell.bell_tower.desc",
				"Climb the bell tower and read the captain's log",
				"Erklimme den Glockenturm und lies das Logbuch des Kapitäns",
				"Mássz fel a harangtoronyba, és olvasd el a kapitány naplóját");
		add(rows, "advancement.intersolarsystem.redwell.seeder",
				"The Founders' Archive",
				"Das Archiv der Gründer",
				"Az alapítók archívuma");
		add(rows, "advancement.intersolarsystem.redwell.seeder.desc",
				"Read the archive in the wreck of the Seeder",
				"Lies das Archiv im Wrack des Säers",
				"Olvasd el az archívumot a Magvető roncsában");
		add(rows, "advancement.intersolarsystem.redwell.citizen",
				"Citizen of Redwell",
				"Bürger von Rotbrunn",
				"Vöröskút polgára");
		add(rows, "advancement.intersolarsystem.redwell.citizen.desc",
				"Trade, sow, breed, tame a cat, fish and eat bread on Proxima b",
				"Handle, säe, züchte, zähme eine Katze, angle und iss Brot auf Proxima b",
				"Kereskedj, vess, tenyéssz, szelídíts macskát, horgássz és egyél kenyeret a Proxima b-n");
		add(rows, "advancement.intersolarsystem.vael.root",
				"Vael Life",
				"Vael-Leben",
				"Vael lét");
		add(rows, "advancement.intersolarsystem.vael.root.desc",
				"Claim a suite on the Halo station: you wake up above the black hole now",
				"Beziehe eine Suite auf der Halo-Station: Du wachst jetzt über dem Schwarzen Loch auf",
				"Foglalj lakosztályt a Halo-állomáson: mostantól a fekete lyuk fölött ébredsz");
		add(rows, "advancement.intersolarsystem.vael.chips",
				"Hard Currency",
				"Harte Währung",
				"Kemény valuta");
		add(rows, "advancement.intersolarsystem.vael.chips.desc",
				"Get a graviton token",
				"Besorge dir eine Gravitonmarke",
				"Szerezz egy gravitonzsetont");
		add(rows, "advancement.intersolarsystem.vael.trade",
				"Between the Stars",
				"Zwischen den Sternen",
				"A csillagok között");
		add(rows, "advancement.intersolarsystem.vael.trade.desc",
				"Trade with a Vael",
				"Handle mit einem Vael",
				"Kereskedj egy vaellel");
		add(rows, "advancement.intersolarsystem.vael.fruit",
				"Glowing Supper",
				"Leuchtendes Abendbrot",
				"Világító vacsora");
		add(rows, "advancement.intersolarsystem.vael.fruit.desc",
				"Eat a lumen fruit",
				"Iss eine Lumenfrucht",
				"Egyél egy lumengyümölcsöt");
		add(rows, "advancement.intersolarsystem.vael.garden",
				"Light Garden",
				"Lichtgarten",
				"Fénykert");
		add(rows, "advancement.intersolarsystem.vael.garden.desc",
				"Plant a glow frond",
				"Pflanze einen Leuchtfarn",
				"Ültess el egy fénypáfrányt");
		add(rows, "advancement.intersolarsystem.vael.builder",
				"Borrowed Architecture",
				"Geliehene Architektur",
				"Kölcsönvett építészet");
		add(rows, "advancement.intersolarsystem.vael.builder.desc",
				"Get some Vael hull plating from a builder",
				"Besorge dir Vael-Rumpfplatten bei einem Bauer",
				"Szerezz vael hajótestburkolatot egy építőtől");
		add(rows, "advancement.intersolarsystem.vael.lens",
				"Folded Space",
				"Gefalteter Raum",
				"Hajtogatott tér");
		add(rows, "advancement.intersolarsystem.vael.lens.desc",
				"Buy a singularity lens from a master",
				"Kaufe bei einem Meister eine Singularitätslinse",
				"Vegyél szingularitáslencsét egy mestertől");
		add(rows, "advancement.intersolarsystem.vael.jump",
				"Ten Blocks at Once",
				"Zehn Blöcke auf einmal",
				"Tíz blokk egyszerre");
		add(rows, "advancement.intersolarsystem.vael.jump.desc",
				"Jump with the singularity lens",
				"Springe mit der Singularitätslinse",
				"Ugorj a szingularitáslencsével");
		add(rows, "advancement.intersolarsystem.vael.observatory",
				"The Ring of Light",
				"Der Lichtring",
				"A fénygyűrű");
		add(rows, "advancement.intersolarsystem.vael.observatory.desc",
				"Read the log in the Halo's observatory",
				"Lies das Logbuch in der Sternwarte des Halo",
				"Olvasd el a naplót a Halo obszervatóriumában");
		add(rows, "advancement.intersolarsystem.vael.caught",
				"Caught",
				"Aufgefangen",
				"Elkapva");
		add(rows, "advancement.intersolarsystem.vael.caught.desc",
				"Fall off the Halo and get caught by its tractor field",
				"Falle vom Halo und lass dich von seinem Traktorfeld auffangen",
				"Ess le a Halóról, és hagyd, hogy a vonósugár elkapjon");
		add(rows, "item.intersolarsystem.codex",
				"Codex",
				"Kodex",
				"Kódex");
		add(rows, "item.intersolarsystem.backpack",
				"Backpack",
				"Rucksack",
				"Hátizsák");
		add(rows, "key.intersolarsystem.codex",
				"Open the codex",
				"Kodex öffnen",
				"Kódex megnyitása");
		add(rows, "codex.intersolarsystem.new_entry",
				"New in the codex: %s",
				"Neu im Kodex: %s",
				"Új a kódexben: %s");
		add(rows, "codex.intersolarsystem.researched",
				"Researched: %s",
				"Erforscht: %s",
				"Kikutatva: %s");
		add(rows, "codex.intersolarsystem.studied",
				"Studied at the lab bench: %s new entries in the codex",
				"Am Labortisch untersucht: %s neue Kodex-Einträge",
				"Megvizsgálva a laborpadon: %s új kódex-bejegyzés");
		add(rows, "codex.intersolarsystem.nothing_new",
				"The lab bench has nothing new to tell about this",
				"Der Labortisch weiß dazu nichts Neues",
				"A laborpad nem tud erről újat mondani");
		add(rows, "codex.intersolarsystem.gravity",
				"Gravity: %s g",
				"Schwerkraft: %s g",
				"Gravitáció: %s g");
		add(rows, "codex.intersolarsystem.air_yes",
				"Breathable air",
				"Atembare Luft",
				"Belélegezhető levegő");
		add(rows, "codex.intersolarsystem.air_no",
				"No air: a sealed suit is needed",
				"Keine Luft: ein dichter Anzug ist nötig",
				"Nincs levegő: zárt űrruha kell");
		add(rows, "codex.intersolarsystem.size",
				"World size: %s blocks",
				"Weltgröße: %s Blöcke",
				"A világ mérete: %s blokk");
		add(rows, "codex.intersolarsystem.sites",
				"Places to explore: %s",
				"Orte zu erkunden: %s",
				"Felfedezhető helyek: %s");
		add(rows, "codex.intersolarsystem.health",
				"Health: %s",
				"Lebenspunkte: %s",
				"Életerő: %s");
		add(rows, "codex.intersolarsystem.attack",
				"Attack: %s",
				"Angriff: %s",
				"Támadás: %s");
		add(rows, "codex.intersolarsystem.hostile",
				"Hostile",
				"Feindlich",
				"Ellenséges");
		add(rows, "codex.intersolarsystem.peaceful",
				"Peaceful",
				"Friedlich",
				"Békés");
		add(rows, "codex.intersolarsystem.tab.item",
				"Items %s/%s",
				"Gegenstände %s/%s",
				"Tárgyak %s/%s");
		add(rows, "codex.intersolarsystem.tab.world",
				"Worlds %s/%s",
				"Welten %s/%s",
				"Világok %s/%s");
		add(rows, "codex.intersolarsystem.tab.creature",
				"Creatures %s/%s",
				"Lebewesen %s/%s",
				"Lények %s/%s");
		add(rows, "codex.intersolarsystem.pick",
				"Choose an entry on the left",
				"Wähle links einen Eintrag",
				"Válassz egy bejegyzést a bal oldalon");
		add(rows, "codex.intersolarsystem.state.researched",
				"Researched",
				"Erforscht",
				"Kikutatva");
		add(rows, "codex.intersolarsystem.state.discovered",
				"Discovered, not yet researched",
				"Entdeckt, noch nicht erforscht",
				"Felfedezve, még nincs kikutatva");
		add(rows, "codex.intersolarsystem.hint.item",
				"Study it at a lab bench (use the bench with the item in hand; sneak with an empty hand to study everything you carry) to learn what it is made from and what it goes into.",
				"Untersuche es an einem Labortisch (mit dem Gegenstand in der Hand benutzen; schleichend mit leerer Hand wird alles Getragene untersucht), um zu erfahren, woraus es besteht und wofür es gebraucht wird.",
				"Vizsgáld meg egy laborpadon (használd a padot a tárggyal a kezedben; guggolva, üres kézzel mindent megvizsgál, ami nálad van), hogy megtudd, miből készül és mire használható.");
		add(rows, "codex.intersolarsystem.hint.world",
				"Set foot on it to learn more.",
				"Betritt sie, um mehr zu erfahren.",
				"Lépj rá, hogy többet megtudj róla.");
		add(rows, "codex.intersolarsystem.hint.creature",
				"Defeat one to learn more about it.",
				"Besiege eines, um mehr zu erfahren.",
				"Győzz le egyet, hogy többet megtudj róla.");
		add(rows, "codex.intersolarsystem.made_from",
				"Made from",
				"Hergestellt aus",
				"Miből készül");
		add(rows, "codex.intersolarsystem.smelts",
				"Smelts into",
				"Wird geschmolzen zu",
				"Olvasztva");
		add(rows, "codex.intersolarsystem.used_in",
				"Used in",
				"Verwendet für",
				"Mire használható");
		add(rows, "codex.intersolarsystem.no_recipes",
				"Found, not made: no recipe uses it.",
				"Gefunden, nicht hergestellt: kein Rezept verwendet es.",
				"Találni kell, nem gyártani: egy recept sem használja.");
		add(rows, "message.intersolarsystem.drone.broken",
				"The mining drone is broken: a repair kit would put it right.",
				"Die Bergbaudrohne ist kaputt: ein Reparaturset würde sie richten.",
				"A bányászdrón rossz: egy javítókészlet rendbe hozná.");
		add(rows, "message.intersolarsystem.drone.repaired",
				"Mining drone repaired: charge it with battery cells.",
				"Bergbaudrohne repariert: lade sie mit Batteriezellen.",
				"Bányászdrón megjavítva: tölts bele akkumulátorcellát.");
		add(rows, "message.intersolarsystem.drone.already_repaired",
				"The drone is already working.",
				"Die Drohne arbeitet schon.",
				"A drón már működik.");
		add(rows, "message.intersolarsystem.drone.status",
				"Mining drone charge: %s/%s (it digs ores nearby into a chest beside or under it)",
				"Ladung der Bergbaudrohne: %s/%s (sie gräbt Erze in der Nähe in eine Truhe neben oder unter ihr)",
				"Bányászdrón töltöttsége: %s/%s (a közeli érceket kibányássza egy mellette vagy alatta lévő ládába)");
		add(rows, "item.intersolarsystem.polluted_water_canister",
				"Polluted Water Canister",
				"Kanister mit verseuchtem Wasser",
				"Szennyezett vizes kanna");
		add(rows, "item.intersolarsystem.cargo_bay_kit",
				"Cargo Bay Kit",
				"Frachtraum-Bausatz",
				"Raktérbővítő készlet");
		add(rows, "item.intersolarsystem.lab_module_kit",
				"Lab Module Kit",
				"Labormodul-Bausatz",
				"Labormodul-készlet");
		add(rows, "item.intersolarsystem.observation_deck_kit",
				"Observation Deck Kit",
				"Beobachtungsdeck-Bausatz",
				"Megfigyelőfedélzet-készlet");
		add(rows, "message.intersolarsystem.wing.built",
				"%s installed: the ship is now a %s. The new wing is through the doorway in the right wall.",
				"%s eingebaut: das Schiff ist jetzt ein %s. Der neue Flügel liegt hinter der Tür in der rechten Wand.",
				"%s beépítve: a hajó mostantól %s. Az új szárny a jobb oldali falon nyíló ajtón át érhető el.");
		add(rows, "message.intersolarsystem.wing.has_one",
				"The ship already has a wing (%s).",
				"Das Schiff hat schon einen Flügel (%s).",
				"A hajónak már van bővítése (%s).");
		add(rows, "message.intersolarsystem.wing.mothership",
				"The mothership is expanded with modules at the space crane, not with kits.",
				"Das Mutterschiff wird am Weltraumkran mit Modulen erweitert, nicht mit Bausätzen.",
				"Az anyahajót az űrdarunál, modulokkal lehet bővíteni, nem készletekkel.");
		add(rows, "block.intersolarsystem.refinery_module",
				"Refinery Module",
				"Raffineriemodul",
				"Finomítómodul");
		add(rows, "item.intersolarsystem.refined_fuel",
				"Refined Fuel",
				"Raffinierter Treibstoff",
				"Finomított üzemanyag");
		add(rows, "item.intersolarsystem.plastic",
				"Plastic Sheets",
				"Kunststoffplatten",
				"Műanyaglapok");
		add(rows, "machine.intersolarsystem.module.refinery_module",
				"Refinery: bitumen, oil shale and tar sand fed to the recycler come out as fuel and plastic",
				"Raffinerie: Bitumen, Ölschiefer und Teersand im Recycler werden zu Treibstoff und Kunststoff",
				"Finomító: a bontógépbe tett bitumenből, olajpalából és kátrányhomokból üzemanyag és műanyag lesz");
		add(rows, "message.intersolarsystem.ship.refueled",
				"Refuelled: fuel and energy at %s%%.",
				"Aufgetankt: Treibstoff und Energie bei %s%%.",
				"Tankolva: üzemanyag és energia %s%%.");
		add(rows, "message.intersolarsystem.ship.fuel_full",
				"The tanks are full.",
				"Die Tanks sind voll.",
				"A tankok tele vannak.");
		add(rows, "codex.intersolarsystem.use",
				"What it is for",
				"Wofür",
				"Mire jó");
		add(rows, "codex.intersolarsystem.use.repair_kit",
				"At the ship's repair station: fixes the worst fault, incident or subsystem. Also repairs a broken mining drone.",
				"An der Reparaturstation des Schiffs: behebt den schlimmsten Fehler, Vorfall oder das schwächste Subsystem. Repariert auch eine kaputte Bergbaudrohne.",
				"A hajó javítóállomásán: a legrosszabb hibát, incidenst vagy alrendszert javítja. Elromlott bányászdrónt is megjavít.");
		add(rows, "codex.intersolarsystem.use.refined_fuel",
				"Right click the ship's repair station to refuel (+25%% fuel and energy). Burns longest in a diesel generator; +8 propellant at a spaceport's fuel depot.",
				"Rechtsklick auf die Reparaturstation des Schiffs zum Tanken (+25 %% Treibstoff und Energie). Brennt im Dieselgenerator am längsten; +8 Treibstoff im Tanklager eines Raumhafens.",
				"Jobb klikk a hajó javítóállomására: tankolás (+25%% üzemanyag és energia). A dízelaggregátorban a legtovább ég; az űrkikötő üzemanyagtelepén +8 hajtóanyag.");
		add(rows, "codex.intersolarsystem.use.bitumen",
				"Fuel for the diesel generator and the spaceport's fuel depot. In a recycler with a refinery module it is distilled into refined fuel and plastic.",
				"Treibstoff für den Dieselgenerator und das Tanklager des Raumhafens. Im Recycler mit Raffineriemodul wird er zu Treibstoff und Kunststoff destilliert.",
				"Üzemanyag a dízelaggregátorba és az űrkikötő üzemanyagtelepére. Finomítómodulos bontógépben üzemanyaggá és műanyaggá párolható le.");
		add(rows, "codex.intersolarsystem.use.refinery_module",
				"Place it beside a recycler: bitumen, oil shale and tar sand loaded into the recycler come out as refined fuel and plastic. Needs 2 kW.",
				"Neben einen Recycler stellen: Bitumen, Ölschiefer und Teersand im Recycler kommen als Treibstoff und Kunststoff heraus. Braucht 2 kW.",
				"A bontógép mellé téve: a bontógépbe töltött bitumen, olajpala és kátrányhomok finomított üzemanyagként és műanyagként jön ki. 2 kW kell neki.");
		add(rows, "codex.intersolarsystem.use.cargo_bay_kit",
				"Right click with it inside the ship: builds a cargo bay wing (chests, barrels, crates) and makes the ship a cargo/mining ship, whose hull wears half as fast.",
				"Im Schiff rechtsklicken: baut einen Frachtraum-Flügel (Truhen, Fässer, Kisten) und macht das Schiff zum Fracht-/Bergbauschiff, dessen Rumpf halb so schnell verschleißt.",
				"A hajóban jobb klikkelj vele: raktérszárnyat épít (ládák, hordók, szállítóládák), és a hajóból teher-/bányászhajó lesz, amelynek a hajóteste fele olyan gyorsan kopik.");
		add(rows, "codex.intersolarsystem.use.lab_module_kit",
				"Right click with it inside the ship: builds a lab with a greenhouse (lab bench, brewing stand, watered beds under grow lights) and makes the ship a research vessel, whose life support does not wear.",
				"Im Schiff rechtsklicken: baut ein Labor mit Gewächshaus (Labortisch, Braustand, bewässerte Beete unter Pflanzenlampen) und macht das Schiff zum Forschungsschiff, dessen Lebenserhaltung nicht verschleißt.",
				"A hajóban jobb klikkelj vele: labort épít üvegházzal (laborasztal, főzőállvány, öntözött ágyások növénylámpával), és a hajóból kutatóhajó lesz, amelynek az életfenntartása nem kopik.");
		add(rows, "codex.intersolarsystem.use.observation_deck_kit",
				"Right click with it inside the ship: builds an observation deck (glass wall and roof, seats) and makes the ship a scout, whose navigation and stabilizer wear half as fast.",
				"Im Schiff rechtsklicken: baut ein Beobachtungsdeck (Glaswand und -dach, Sitze) und macht das Schiff zum Aufklärer, dessen Navigation und Stabilisator halb so schnell verschleißen.",
				"A hajóban jobb klikkelj vele: megfigyelőfedélzetet épít (üvegfal és üvegtető, ülések), és a hajóból felderítő lesz, amelynek a navigációja és stabilizátora fele olyan gyorsan kopik.");
		add(rows, "codex.intersolarsystem.use.mining_drone",
				"Repair it with a repair kit and charge it with battery cells: it then digs ores within 3 blocks around and 6 below, into a container beside it or on top.",
				"Mit einem Reparaturset reparieren und mit Batteriezellen laden: dann gräbt es Erze bis 3 Blöcke daneben und 6 darunter ab, in einen Behälter daneben oder obendrauf.",
				"Javítókészlettel javítsd meg, akkumulátorcellával töltsd fel: ezután 3 blokkon belül körben és 6 blokk mélyen kibányássza az érceket a mellette álló tárolóba, vagy a tetejére.");
		add(rows, "codex.intersolarsystem.use.backpack",
				"Right click with it in hand to open it, or put it in the backpack slot of the inventory and right click the slot.",
				"Mit der Hand rechtsklicken zum Öffnen, oder in den Rucksack-Platz des Inventars legen und den Platz rechtsklicken.",
				"Kézben jobb klikkel nyílik, vagy tedd az inventory táska helyére, és jobb klikkelj a helyre.");
		add(rows, "codex.intersolarsystem.use.ion_drive_kit",
				"Install it on the ship's navigation console: engine tier 2, shorter journeys.",
				"Auf der Navigationskonsole des Schiffs einbauen: Antriebsstufe 2, kürzere Reisen.",
				"A hajó navigációs konzolján építsd be: 2-es hajtómű-szint, rövidebb utak.");
		add(rows, "codex.intersolarsystem.use.fusion_drive_kit",
				"Install it on the ship's navigation console: engine tier 3, shorter journeys still.",
				"Auf der Navigationskonsole des Schiffs einbauen: Antriebsstufe 3, noch kürzere Reisen.",
				"A hajó navigációs konzolján építsd be: 3-as hajtómű-szint, még rövidebb utak.");
		add(rows, "panel.intersolarsystem.close",
				"Close",
				"Schließen",
				"Bezárás");
		add(rows, "spaceport.intersolarsystem.panel.status",
				"Ship's systems",
				"Schiffssysteme",
				"Hajórendszerek");
		add(rows, "spaceport.intersolarsystem.panel.nominal",
				"All systems nominal",
				"Alle Systeme normal",
				"Minden rendszer rendben");
		add(rows, "spaceport.intersolarsystem.panel.location",
				"Location: %s",
				"Position: %s",
				"Hely: %s");
		add(rows, "spaceport.intersolarsystem.panel.drive",
				"Engines: tier %s",
				"Triebwerke: Stufe %s",
				"Hajtómű: %s. szint");
		add(rows, "spaceport.intersolarsystem.panel.modules",
				"Crane modules",
				"Kranmodule",
				"Darumodulok");
		add(rows, "spaceport.intersolarsystem.panel.modules_hint",
				"The space crane console in the hangar builds the rest.",
				"Die Raumkran-Konsole im Hangar baut den Rest.",
				"A többit a hangár űrdaru-konzolja építi meg.");
		add(rows, "spaceport.intersolarsystem.panel.checklist",
				"Restoration checklist",
				"Wiederherstellungs-Checkliste",
				"Helyreállítási ellenőrzőlista");
		add(rows, "spaceport.intersolarsystem.panel.materials",
				"Materials (hold one and right click the cabinet)",
				"Materialien (in der Hand halten und Schrank rechtsklicken)",
				"Anyagok (vedd kézbe, és jobb klikk a szekrényre)");
		add(rows, "spaceport.intersolarsystem.panel.ready",
				"Everything is in place: the facility can be calibrated.",
				"Alles bereit: die Anlage kann kalibriert werden.",
				"Minden a helyén: a létesítmény kalibrálható.");
		add(rows, "spaceport.intersolarsystem.panel.not_ready",
				"Calibration unlocks once every line above is ticked.",
				"Die Kalibrierung wird frei, sobald alles oben abgehakt ist.",
				"A kalibrálás akkor indítható, ha minden fenti sor ki van pipálva.");
		add(rows, "spaceport.intersolarsystem.panel.calibrate",
				"Calibrate",
				"Kalibrieren",
				"Kalibrálás");
		add(rows, "spaceport.intersolarsystem.panel.online",
				"Online",
				"In Betrieb",
				"Üzemel");
		add(rows, "spaceport.intersolarsystem.panel.offline",
				"Offline",
				"Außer Betrieb",
				"Nem üzemel");
		add(rows, "spaceport.intersolarsystem.panel.reactor_fuel",
				"Reactor fuel (minutes)",
				"Reaktorbrennstoff (Minuten)",
				"Reaktorüzemanyag (perc)");
		add(rows, "spaceport.intersolarsystem.panel.reactor_hint",
				"Uranium fuel rods top it up; a fault takes a repair kit.",
				"Uran-Brennstäbe füllen nach; eine Störung braucht ein Reparaturset.",
				"Urán fűtőelemmel tölthető; hibánál javítókészlet kell.");
		add(rows, "spaceport.intersolarsystem.panel.propellant",
				"Propellant (launch needs %s)",
				"Treibstoff (Start braucht %s)",
				"Hajtóanyag (indításhoz %s kell)");
		add(rows, "spaceport.intersolarsystem.panel.propellant_hint",
				"Refined fuel +8, helium-3 regolith +12, bitumen +2 at the fuel depot cabinet.",
				"Raffinierter Treibstoff +8, Helium-3-Regolith +12, Bitumen +2 am Tanklager-Schrank.",
				"Finomított üzemanyag +8, hélium-3 regolit +12, bitumen +2 az üzemanyagraktár szekrényénél.");
		add(rows, "spaceport.intersolarsystem.panel.next",
				"Next step",
				"Nächster Schritt",
				"Következő lépés");
		add(rows, "spaceport.intersolarsystem.panel.fabricator",
				"Fabricator",
				"Fertiger",
				"Gyártó");
		add(rows, "spaceport.intersolarsystem.panel.crane_needs",
				"The crane needs this section next.",
				"Der Kran braucht diese Sektion als Nächstes.",
				"A darunak most ez a szekció kell.");
		add(rows, "spaceport.intersolarsystem.panel.fabricator_hint",
				"Hold a material and right click the fabricator to load it.",
				"Material in die Hand nehmen und den Fertiger rechtsklicken.",
				"Vedd kézbe az anyagot, és jobb klikkel töltsd a gyártóba.");
		add(rows, "spaceport.intersolarsystem.panel.next_recipe",
				"Next recipe",
				"Nächstes Rezept",
				"Következő recept");
		add(rows, "spaceport.intersolarsystem.panel.crane",
				"Crane console",
				"Kran-Konsole",
				"Darukonzol");
		add(rows, "spaceport.intersolarsystem.panel.sections",
				"Mothership sections",
				"Mutterschiff-Sektionen",
				"Anyahajó-szekciók");
		add(rows, "spaceport.intersolarsystem.panel.crane_hint",
				"Right click the console holding this kit to start building.",
				"Mit diesem Bausatz in der Hand die Konsole rechtsklicken, um zu bauen.",
				"Ezzel a készlettel a kezedben kattints a konzolra az építéshez.");
		add(rows, "spaceport.intersolarsystem.panel.complete",
				"The mothership is complete",
				"Das Mutterschiff ist fertig",
				"Az anyahajó elkészült");
		add(rows, "spaceport.intersolarsystem.panel.launched",
				"The mothership has launched.",
				"Das Mutterschiff ist gestartet.",
				"Az anyahajó elindult.");
		add(rows, "spaceport.intersolarsystem.panel.launch_ready",
				"Propellant is loaded: ready for launch.",
				"Treibstoff geladen: startbereit.",
				"A hajtóanyag betöltve: indításra kész.");
		add(rows, "spaceport.intersolarsystem.panel.launch",
				"Launch",
				"Starten",
				"Indítás");
		add(rows, "space_crane.intersolarsystem.panel.title",
				"Space crane",
				"Raumkran",
				"Űrdaru");
		add(rows, "space_crane.intersolarsystem.panel.next_module",
				"Next module",
				"Nächstes Modul",
				"Következő modul");
		add(rows, "space_crane.intersolarsystem.scope.title",
				"Telescope",
				"Teleskop",
				"Távcső");
		add(rows, "research_ship.intersolarsystem.panel.hangar",
				"Research ship hangar",
				"Forschungsschiff-Hangar",
				"Kutatóhajó-hangár");
		add(rows, "research_ship.intersolarsystem.panel.empty_berth",
				"The berth is empty",
				"Der Liegeplatz ist leer",
				"A dokkhely üres");
		add(rows, "research_ship.intersolarsystem.panel.docked",
				"Docked in the hangar",
				"Im Hangar angedockt",
				"A hangárban dokkol");
		add(rows, "research_ship.intersolarsystem.panel.destinations",
				"Destinations within reach: %s",
				"Erreichbare Ziele: %s",
				"Elérhető célpontok: %s");
		add(rows, "research_ship.intersolarsystem.panel.away",
				"Away from the hangar",
				"Nicht im Hangar",
				"Távol a hangártól");
		add(rows, "research_ship.intersolarsystem.panel.recall",
				"Recall",
				"Zurückrufen",
				"Visszahívás");
		add(rows, "research_ship.intersolarsystem.panel.helm",
				"Research ship helm",
				"Steuer des Forschungsschiffs",
				"Kutatóhajó kormánya");
		add(rows, "research_ship.intersolarsystem.panel.helm_hint",
				"Lift off counts down; everyone in the cabin goes along.",
				"Der Start zählt herunter; alle in der Kabine fliegen mit.",
				"Felszállás előtt visszaszámlálás; aki a kabinban van, vele megy.");
		add(rows, "research_ship.intersolarsystem.panel.next_course",
				"Next course",
				"Nächster Kurs",
				"Következő irány");
		add(rows, "research_ship.intersolarsystem.panel.lift_off",
				"Lift off",
				"Abheben",
				"Felszállás");
		add(rows, "research_ship.intersolarsystem.panel.scanner",
				"Survey scanner",
				"Vermessungsscanner",
				"Felmérő szkenner");
		add(rows, "message.intersolarsystem.ship.panel.condition",
				"Condition of the ship's systems",
				"Zustand der Schiffssysteme",
				"A hajórendszerek állapota");
		add(rows, "message.intersolarsystem.ship.panel.station_hint",
				"Use a repair kit here to repair, refined fuel to refuel.",
				"Hier ein Reparaturset zum Reparieren, raffinierten Treibstoff zum Tanken benutzen.",
				"Javítókészlettel itt javíthatsz, finomított üzemanyaggal tankolhatsz.");
		add(rows, "message.intersolarsystem.ship.panel.no_faults",
				"No hidden faults found",
				"Keine versteckten Fehler gefunden",
				"Nincs rejtett hiba");
		add(rows, "message.intersolarsystem.ship.panel.scan_hint",
				"Fix the faults at the repair station before a long flight.",
				"Fehler vor einem langen Flug an der Reparaturstation beheben.",
				"Hosszú út előtt javítsd ki a hibákat a javítóállomásnál.");
		add(rows, "block.intersolarsystem.deck_sign",
				"Deck Sign",
				"Decksschild",
				"Fedélzeti tábla");
		add(rows, "sign.intersolarsystem.deck.bridge",
				"BRIDGE · HELM",
				"BRÜCKE · STEUER",
				"HÍD · KORMÁNY");
		add(rows, "sign.intersolarsystem.deck.quarters",
				"QUARTERS",
				"QUARTIERE",
				"LAKÓTÉR");
		add(rows, "sign.intersolarsystem.deck.observatory",
				"OBSERVATORY",
				"OBSERVATORIUM",
				"OBSZERVATÓRIUM");
		add(rows, "sign.intersolarsystem.deck.gateway",
				"GATEWAY · AIRLOCK",
				"SCHLEUSE · DOCK",
				"ZSILIP · DOKK");
		add(rows, "sign.intersolarsystem.deck.hydroponics",
				"HYDROPONICS",
				"HYDROPONIK",
				"HIDROPÓNIA");
		add(rows, "sign.intersolarsystem.deck.power",
				"POWER",
				"ENERGIE",
				"ENERGIA");
		add(rows, "sign.intersolarsystem.deck.life_support",
				"LIFE SUPPORT",
				"LEBENSERHALTUNG",
				"ÉLETFENNTARTÁS");
		add(rows, "sign.intersolarsystem.deck.reactor",
				"REACTOR",
				"REAKTOR",
				"REAKTOR");
		add(rows, "sign.intersolarsystem.deck.shelter",
				"STORM SHELTER",
				"STURMBUNKER",
				"VIHAROVÓHELY");
		add(rows, "sign.intersolarsystem.deck.hangar",
				"HANGAR",
				"HANGAR",
				"HANGÁR");
		add(rows, "sign.intersolarsystem.deck.laboratory",
				"LABORATORY",
				"LABOR",
				"LABORATÓRIUM");
		add(rows, "sign.intersolarsystem.deck.cargo",
				"CARGO HOLD",
				"FRACHTRAUM",
				"RAKTÉR");
		add(rows, "sign.intersolarsystem.deck.hub",
				"HUB",
				"NABE",
				"KÖZPONT");
		add(rows, "sign.intersolarsystem.deck.workshop",
				"WORKSHOP",
				"WERKSTATT",
				"MŰHELY");
		add(rows, "sign.intersolarsystem.deck.infirmary",
				"INFIRMARY",
				"KRANKENSTATION",
				"GYENGÉLKEDŐ");
		add(rows, "sign.intersolarsystem.deck.mess",
				"MESS · GALLEY",
				"MESSE · KOMBÜSE",
				"ÉTKEZDE · KONYHA");
		add(rows, "sign.intersolarsystem.deck.library",
				"LIBRARY",
				"BIBLIOTHEK",
				"KÖNYVTÁR");
		add(rows, "sign.intersolarsystem.deck.cabins",
				"CABINS",
				"KABINEN",
				"KABINOK");
		add(rows, "sign.intersolarsystem.deck.engines",
				"ENGINE ROOM",
				"MASCHINENRAUM",
				"GÉPTÉR");
		add(rows, "sign.intersolarsystem.deck.lounge",
				"LOUNGE",
				"LOUNGE",
				"PIHENŐ");
		add(rows, "sign.intersolarsystem.deck.stores",
				"STORES",
				"VORRÄTE",
				"KÉSZLETEK");
		add(rows, "mothership.intersolarsystem.service.bunk",
				"Bunk claimed: you will wake up here.",
				"Koje belegt: hier wachst du wieder auf.",
				"Ágy lefoglalva: itt fogsz felébredni.");
		add(rows, "mothership.intersolarsystem.service.wait",
				"Not yet: ready again in %s s.",
				"Noch nicht: wieder bereit in %s s.",
				"Még nem: %s mp múlva újra használható.");
		add(rows, "mothership.intersolarsystem.service.healthy",
				"You are in good health: nothing to treat.",
				"Du bist gesund: nichts zu behandeln.",
				"Egészséges vagy: nincs mit kezelni.");
		add(rows, "mothership.intersolarsystem.service.healed",
				"The infirmary patched you up: full health, toxins flushed.",
				"Die Krankenstation hat dich versorgt: volle Gesundheit, Gifte ausgespült.",
				"A gyengélkedő rendbe hozott: teljes életerő, a mérgek kiürültek.");
		add(rows, "mothership.intersolarsystem.service.dressed",
				"Wounds dressed (+3 hearts).",
				"Wunden verbunden (+3 Herzen).",
				"Sebek bekötözve (+3 szív).");
		add(rows, "mothership.intersolarsystem.service.vend",
				"Today's rations: two loaves and two baked potatoes.",
				"Heutige Rationen: zwei Brote und zwei Ofenkartoffeln.",
				"A mai fejadag: két kenyér és két sült krumpli.");
		add(rows, "mothership.intersolarsystem.service.vend_empty",
				"You have had today's rations. Come back tomorrow.",
				"Du hast deine Rationen für heute. Komm morgen wieder.",
				"A mai fejadagodat már megkaptad. Gyere vissza holnap.");
		add(rows, "mothership.intersolarsystem.service.locker",
				"Personal locker",
				"Persönlicher Spind",
				"Személyes szekrény");
		add(rows, "mothership.intersolarsystem.directory.title",
				"Deck directory",
				"Deckverzeichnis",
				"Fedélzeti eligazító");
		add(rows, "mothership.intersolarsystem.directory.here",
				"You are here: %s",
				"Du bist hier: %s",
				"Itt vagy: %s");
		add(rows, "mothership.intersolarsystem.directory.bridge_way",
				"The helm is on the BRIDGE: from the hub follow the lights in the floor east.",
				"Das Steuer ist auf der BRÜCKE: von der Nabe den Lichtern im Boden nach Osten folgen.",
				"A kormány a HÍDON van: a központból kövesd a padló fényeit keletre.");
		add(rows, "mothership.intersolarsystem.directory.ring",
				"The ring (each sector has its own spoke from the hub)",
				"Der Ring (jeder Sektor hat eine eigene Speiche zur Nabe)",
				"A gyűrű (minden szektorhoz saját küllő vezet a központból)");
		add(rows, "mothership.intersolarsystem.directory.sector",
				"%s – %s: %s",
				"%s – %s: %s",
				"%s – %s: %s");
		add(rows, "mothership.intersolarsystem.directory.not_built",
				" (not built yet: the space crane adds it)",
				" (noch nicht gebaut: der Raumkran fügt es hinzu)",
				" (még nincs kész: az űrdaru építi meg)");
		add(rows, "mothership.intersolarsystem.directory.hub",
				"The hub (ladder up the axle)",
				"Die Nabe (Leiter an der Achse)",
				"A központ (létra a tengely mentén)");
		add(rows, "mothership.intersolarsystem.directory.hub_decks",
				"Lowest deck: engine room. Main deck: junction, boarding point. Upper deck: workshop and stores. Top deck: lounge under the glass roof.",
				"Unterstes Deck: Maschinenraum. Hauptdeck: Kreuzung, Einstieg. Oberes Deck: Werkstatt und Vorräte. Oberstes Deck: Lounge unter dem Glasdach.",
				"Legalsó szint: géptér. Fő szint: csomópont, beszállás. Felső szint: műhely és készletek. Legfelső szint: pihenő az üvegtető alatt.");
		add(rows, "mothership.intersolarsystem.directory.has.bridge",
				"helm, navigation, briefing room",
				"Steuer, Navigation, Besprechungsraum",
				"kormány, navigáció, eligazító");
		add(rows, "mothership.intersolarsystem.directory.has.quarters",
				"mess with rations, cabins with bunks",
				"Messe mit Rationen, Kabinen mit Kojen",
				"étkezde fejadaggal, kabinok ágyakkal");
		add(rows, "mothership.intersolarsystem.directory.has.observatory",
				"telescope",
				"Teleskop",
				"távcső");
		add(rows, "mothership.intersolarsystem.directory.has.gateway",
				"airlock to the docked ship, repair station, infirmary",
				"Schleuse zum angedockten Schiff, Reparaturstation, Krankenstation",
				"zsilip a dokkolt hajóhoz, javítóállomás, gyengélkedő");
		add(rows, "mothership.intersolarsystem.directory.has.hydroponics",
				"farm beds under grow lights",
				"Beete unter Pflanzenlampen",
				"ágyások növénylámpák alatt");
		add(rows, "mothership.intersolarsystem.directory.has.power",
				"solar wing, RTGs",
				"Solarflügel, RTGs",
				"napelemszárny, RTG-k");
		add(rows, "mothership.intersolarsystem.directory.has.life_support",
				"air and water plant",
				"Luft- und Wasseranlage",
				"levegő- és vízüzem");
		add(rows, "mothership.intersolarsystem.directory.has.reactor",
				"the reactor ring",
				"der Reaktorring",
				"a reaktorgyűrű");
		add(rows, "mothership.intersolarsystem.directory.has.shelter",
				"storm shelter, bunks, lockers",
				"Sturmbunker, Kojen, Spinde",
				"viharóvóhely, ágyak, szekrények");
		add(rows, "mothership.intersolarsystem.directory.has.hangar",
				"research ship, space crane, hangar lift down",
				"Forschungsschiff, Raumkran, Hangarlift nach unten",
				"kutatóhajó, űrdaru, hangárlift le");
		add(rows, "mothership.intersolarsystem.directory.has.laboratory",
				"lab benches, brewing, library with enchanting",
				"Laborbänke, Brauen, Bibliothek mit Verzauberung",
				"laborpultok, bájitalfőzés, könyvtár varázslással");
		add(rows, "mothership.intersolarsystem.directory.has.cargo",
				"cargo hold, propellant tanks",
				"Frachtraum, Treibstofftanks",
				"raktér, hajtóanyag-tartályok");
		add(rows, "mothership.intersolarsystem.helm.title",
				"Mothership helm",
				"Steuer des Mutterschiffs",
				"Anyahajó kormánya");
		add(rows, "mothership.intersolarsystem.helm.status",
				"In orbit: %s · engines tier %s",
				"Im Orbit: %s · Triebwerke Stufe %s",
				"Pályán: %s · hajtómű %s. szint");
		add(rows, "mothership.intersolarsystem.helm.row",
				"%s – %s (tier %s)",
				"%s – %s (Stufe %s)",
				"%s – %s (%s. szint)");
		add(rows, "mothership.intersolarsystem.helm.row_here",
				"%s – here",
				"%s – hier",
				"%s – itt vagyunk");
		add(rows, "mothership.intersolarsystem.helm.hint",
				"Red courses need stronger engines: hold a drive kit and right click the helm.",
				"Rote Kurse brauchen stärkere Triebwerke: Antriebsbausatz halten und das Steuer rechtsklicken.",
				"A piros célokhoz erősebb hajtómű kell: hajtómű-készlettel a kezedben kattints a kormányra.");
		add(rows, "mothership.intersolarsystem.helm.next",
				"Next ▼",
				"Nächster ▼",
				"Következő ▼");
		add(rows, "mothership.intersolarsystem.helm.previous",
				"Previous ▲",
				"Vorheriger ▲",
				"Előző ▲");
		add(rows, "mothership.intersolarsystem.helm.engage",
				"Engage",
				"Los",
				"Indulás");
		add(rows, "item.intersolarsystem.spray_can",
				"Spray Can",
				"Sprühdose",
				"Festékszóró");
		add(rows, "block.intersolarsystem.graffiti",
				"Graffiti",
				"Graffiti",
				"Graffiti");
		add(rows, "screen.intersolarsystem.graffiti",
				"Graffiti",
				"Graffiti",
				"Graffiti");
		add(rows, "screen.intersolarsystem.graffiti.hint",
				"Left: paint · right: erase · Enter: spray",
				"Links: malen · rechts: radieren · Enter: sprühen",
				"Bal: festés · jobb: radír · Enter: fújás");
		add(rows, "screen.intersolarsystem.graffiti.brush",
				"Brush %s",
				"Pinsel %s",
				"Ecset %s");
		add(rows, "screen.intersolarsystem.graffiti.clear",
				"Clear",
				"Leeren",
				"Törlés");
		add(rows, "screen.intersolarsystem.graffiti.cancel",
				"Cancel",
				"Abbrechen",
				"Mégse");
		add(rows, "screen.intersolarsystem.graffiti.spray",
				"Spray",
				"Sprühen",
				"Fújás");
		add(rows, "message.intersolarsystem.graffiti.no_surface",
				"Nothing to spray on here: it needs a solid, clear face.",
				"Hier kann nicht gesprüht werden: es braucht eine feste, freie Fläche.",
				"Ide nem lehet fújni: szilárd, szabad felület kell.");
		add(rows, "codex.intersolarsystem.use.spray_can",
				"Right click a wall, floor or ceiling: a drawing panel opens; what you draw is sprayed there and stays. Spray a blank picture to wash a face clean. 24 pictures per can.",
				"Rechtsklick auf eine Wand, einen Boden oder eine Decke: ein Zeichenfeld öffnet sich; was du zeichnest, wird dort aufgesprüht und bleibt. Ein leeres Bild wäscht die Fläche sauber. 24 Bilder pro Dose.",
				"Jobb klikk falra, padlóra vagy mennyezetre: megnyílik egy rajzpanel; amit rajzolsz, oda kerül és ott marad. Üres képpel lemoshatod a felületet. Egy doboz 24 képre elég.");
		add(rows, "objective.intersolarsystem.chapter.gear",
				"Side: Survival Gear",
				"Neben: Überlebensausrüstung",
				"Mellék: Túlélőfelszerelés");
		add(rows, "objective.intersolarsystem.salvage",
				"Salvage the dead world",
				"Plündere die tote Welt",
				"Gyűjts roncsanyagot a halott világból");
		add(rows, "objective.intersolarsystem.salvage.desc",
				"Break into wrecked cars, ruins and dead machines for scrap metal, salvaged wiring and circuits: the ship, the suit and every drive are built from them.",
				"Brich Autowracks, Ruinen und tote Maschinen auf: Schrott, Kabel und Schaltkreise. Schiff, Anzug und jeder Antrieb werden daraus gebaut.",
				"Törj fel autóroncsokat, romokat és halott gépeket fémhulladékért, kábelért és áramkörért: ezekből épül a hajó, a szkafander és minden hajtómű.");
		add(rows, "objective.intersolarsystem.suit",
				"Make a space suit",
				"Baue einen Raumanzug",
				"Készíts szkafandert");
		add(rows, "objective.intersolarsystem.suit.desc",
				"Craft the helmet (scrap, a circuit, wool, glass) and the suit (scrap, wiring, iron, wool). Without them orbit is death; the oxygen bar shows how long you last.",
				"Stelle Helm (Schrott, Schaltkreis, Wolle, Glas) und Anzug (Schrott, Kabel, Eisen, Wolle) her. Ohne sie ist der Orbit tödlich; die Sauerstoffleiste zeigt, wie lange du durchhältst.",
				"Készítsd el a sisakot (fémhulladék, áramkör, gyapjú, üveg) és a ruhát (fémhulladék, kábel, vas, gyapjú). Nélkülük a pálya halálos; az oxigénsáv mutatja, meddig bírod.");
		add(rows, "objective.intersolarsystem.ion_parts",
				"Gather the ion drive's parts",
				"Sammle die Teile des Ionenantriebs",
				"Gyűjtsd össze az ionhajtómű alkatrészeit");
		add(rows, "objective.intersolarsystem.ion_parts.desc",
				"A rare-earth magnet (rare-earth dust and iron), a battery cell (copper, aluminium, lithium from the salt flats) and a solar cell (silicon, aluminium, wiring, glass).",
				"Ein Seltenerdmagnet (Seltenerdstaub und Eisen), eine Batteriezelle (Kupfer, Aluminium, Lithium aus den Salzebenen) und eine Solarzelle (Silizium, Aluminium, Kabel, Glas).",
				"Egy ritkaföldfém mágnes (ritkaföldfém por és vas), egy akkucella (réz, alumínium, lítium a sósivatagból) és egy napelemcella (szilícium, alumínium, kábel, üveg).");
		add(rows, "objective.intersolarsystem.fusion_parts",
				"Fuel for a small sun",
				"Brennstoff für eine kleine Sonne",
				"Üzemanyag egy kis naphoz");
		add(rows, "objective.intersolarsystem.fusion_parts.desc",
				"Dig helium-3 regolith on the Moon and make a uranium fuel rod (a titanium plate round uranium ingots): with a circuit and a magnet they make the fusion drive.",
				"Grabe Helium-3-Regolith auf dem Mond und baue einen Uran-Brennstab (Titanplatte um Uranbarren): mit Schaltkreis und Magnet ergeben sie den Fusionsantrieb.",
				"Bányássz hélium-3 regolitot a Holdon, és készíts urán fűtőelemet (titánlemez az uránrudak körül): áramkörrel és mágnessel ezekből lesz a fúziós hajtómű.");
		add(rows, "objective.intersolarsystem.iridium",
				"Smelt iridium",
				"Schmilz Iridium",
				"Olvassz irídiumot");
		add(rows, "objective.intersolarsystem.iridium.desc",
				"Iridium ore glows faintly in the asteroids of the belt. Every drive from the plasma drive on needs it, and so does the radiation module.",
				"Iridiumerz glimmt schwach in den Asteroiden des Gürtels. Jeder Antrieb ab dem Plasmaantrieb braucht es, ebenso das Strahlungsmodul.",
				"Az irídiumérc halványan dereng a kisbolygóövben. A plazmahajtóműtől kezdve minden hajtóműhöz kell, és a sugárzásvédő modulhoz is.");
		add(rows, "objective.intersolarsystem.pressure_suit",
				"Ready for the crush",
				"Bereit für den Druck",
				"Készülj a nyomásra");
		add(rows, "objective.intersolarsystem.pressure_suit.desc",
				"Below Jupiter's middle cloud deck the pressure kills. Make a pressure module (titanium plate, magnet, circuit) and fit it to the suit before you dive.",
				"Unter Jupiters mittlerer Wolkendecke tötet der Druck. Baue ein Druckmodul (Titanplatte, Magnet, Schaltkreis) und setze es in den Anzug, bevor du tauchst.",
				"A Jupiter középső felhőrétege alatt megöl a nyomás. Készíts nyomásmodult (titánlemez, mágnes, áramkör), és tedd a szkafanderbe, mielőtt lemerülsz.");
		add(rows, "objective.intersolarsystem.metallic_hydrogen",
				"Mine metallic hydrogen",
				"Baue metallischen Wasserstoff ab",
				"Bányássz fémes hidrogént");
		add(rows, "objective.intersolarsystem.metallic_hydrogen.desc",
				"Glowing crystals grow under the water clouds and in the deep murk beneath them. Go down with the pressure and thermal modules, and do not go below the murk.",
				"Leuchtende Kristalle wachsen unter den Wasserwolken und im tiefen Dunst darunter. Steig mit Druck- und Hitzemodul hinab, und nicht tiefer als der Dunst.",
				"Világító kristályok nőnek a vízfelhők alján és az alattuk lévő mély ködben. Nyomás- és hővédő modullal ereszkedj le, és a ködnél mélyebbre ne menj.");
		add(rows, "objective.intersolarsystem.deuterium",
				"Heavy water and tholins",
				"Schweres Wasser und Tholine",
				"Nehézvíz és tolinok");
		add(rows, "objective.intersolarsystem.deuterium.desc",
				"Cut deuterium ice from Saturn's rings and smelt tholin resin from Titan's orange dunes.",
				"Schneide Deuteriumeis aus Saturns Ringen und schmilz Tholinharz aus Titans orangen Dünen.",
				"Vágj deutériumjeget a Szaturnusz gyűrűiből, és olvassz tolingyantát a Titán narancs dűnéiből.");
		add(rows, "objective.intersolarsystem.silent_crystal",
				"Find the silent crystal",
				"Finde den stillen Kristall",
				"Találd meg a néma kristályt");
		add(rows, "objective.intersolarsystem.silent_crystal.desc",
				"In the craters of Pluto and on Charon lie crystals that hum with nothing at all. With deuterium ice and a diamond one becomes the turbo drive.",
				"In Plutos Kratern und auf Charon liegen Kristalle, die von nichts summen. Mit Deuteriumeis und einem Diamanten wird einer zum Turboantrieb.",
				"A Plútó krátereiben és a Charonon kristályok hevernek, amelyek a semmitől zümmögnek. Deutériumjéggel és gyémánttal egyikből turbóhajtómű lesz.");
		add(rows, "objective.intersolarsystem.titanium_tools",
				"Titanium tools",
				"Titanwerkzeug",
				"Titán szerszámok");
		add(rows, "objective.intersolarsystem.titanium_tools.desc",
				"A titanium pickaxe digs faster and lasts longer than iron, and it cuts the harder ores of the outer worlds.",
				"Eine Titanspitzhacke gräbt schneller und hält länger als Eisen und schafft die härteren Erze der äußeren Welten.",
				"A titáncsákány gyorsabban ás és tovább bírja, mint a vas, és elbírja a külső világok keményebb érceit.");
		add(rows, "objective.intersolarsystem.multitool",
				"The multitool",
				"Das Multitool",
				"A multitool");
		add(rows, "objective.intersolarsystem.multitool.desc",
				"One tool for wiring, panels and machines: most ship and station repairs ask for it.",
				"Ein Werkzeug für Kabel, Paneele und Maschinen: die meisten Reparaturen an Schiff und Station brauchen es.",
				"Egy szerszám kábelekhez, panelekhez és gépekhez: a hajó és az állomás legtöbb javításához kell.");
		add(rows, "objective.intersolarsystem.repair_kit",
				"A repair kit",
				"Ein Reparaturset",
				"Javítókészlet");
		add(rows, "objective.intersolarsystem.repair_kit.desc",
				"Keep one aboard: damaged ship systems are mended with it at the repair station.",
				"Hab eins an Bord: beschädigte Schiffssysteme werden damit an der Reparaturstation instand gesetzt.",
				"Tarts egyet a fedélzeten: a sérült hajórendszereket ezzel javítod meg a javítóállomáson.");
		add(rows, "objective.intersolarsystem.suit_modules",
				"Every suit module",
				"Alle Anzugmodule",
				"Minden szkafandermodul");
		add(rows, "objective.intersolarsystem.suit_modules.desc",
				"Thermal for Venus and Mercury, pressure for the giants, radiation for Jupiter's moons. The HUD says which one a world asks for.",
				"Hitze für Venus und Merkur, Druck für die Riesen, Strahlung für Jupiters Monde. Das HUD sagt, welches eine Welt verlangt.",
				"Hővédő a Vénuszhoz és a Merkúrhoz, nyomásálló az óriásokhoz, sugárzásvédő a Jupiter holdjaihoz. A HUD megmondja, melyik világ melyiket kéri.");
		add(rows, "objective.intersolarsystem.eva",
				"Spacewalk kit",
				"Weltraumspaziergang",
				"Űrséta-felszerelés");
		add(rows, "objective.intersolarsystem.eva.desc",
				"A safety tether keeps you on the hull; an MMU pack lets you fly free in orbit.",
				"Ein Sicherungsseil hält dich am Rumpf; ein MMU-Rucksack lässt dich frei im Orbit fliegen.",
				"A biztosítókötél a hajótesten tart; az MMU-hátizsákkal szabadon repülhetsz a pályán.");
		add(rows, "objective.intersolarsystem.graffiti",
				"Leave your mark",
				"Hinterlasse deine Spur",
				"Hagyd ott a nyomod");
		add(rows, "objective.intersolarsystem.graffiti.desc",
				"Craft a spray can and paint on any wall: the picture you draw stays where you sprayed it.",
				"Stelle eine Sprühdose her und male auf jede Wand: das Bild bleibt, wo du es gesprüht hast.",
				"Készíts festékszórót, és fess bármelyik falra: a rajzod ott marad, ahova fújtad.");
		add(rows, "item.intersolarsystem.scout_rover",
				"Scout Rover",
				"Erkundungsrover",
				"Felderítő rover");
		add(rows, "item.intersolarsystem.hauler_rover",
				"Hauler Rover",
				"Transportrover",
				"Szállító rover");
		add(rows, "entity.intersolarsystem.scout_rover",
				"Scout Rover",
				"Erkundungsrover",
				"Felderítő rover");
		add(rows, "entity.intersolarsystem.hauler_rover",
				"Hauler Rover",
				"Transportrover",
				"Szállító rover");
		add(rows, "tag.item.intersolarsystem.titanium_tool_materials",
				"Titanium Tool Materials",
				"Titan-Werkzeugmaterialien",
				"Titán szerszám-alapanyagok");
		add(rows, "tag.item.intersolarsystem.repairs_space_suit",
				"Space Suit Repair Materials",
				"Raumanzug-Reparaturmaterialien",
				"Szkafander-javító anyagok");
		add(rows, "objective.intersolarsystem.rover",
				"Wheels under you",
				"Räder unter dir",
				"Kerék alád");
		add(rows, "objective.intersolarsystem.rover.desc",
				"Build a scout rover (titanium plates, a battery cell, circuits and salvaged tyres): W/S drive, A/D steer, space brakes, sneak to get out. Four crew? Upgrade it to a hauler.",
				"Baue einen Erkundungsrover (Titanplatten, eine Batteriezelle, Schaltkreise, geborgene Reifen): W/S fahren, A/D lenken, Leertaste bremst, Schleichen zum Aussteigen. Vier Leute? Rüste ihn zum Transportrover auf.",
				"Építs felderítő rovert (titánlemezek, akkucella, áramkörök, kibontott gumi): W/S menet, A/D kormány, szóköz fék, lopakodással szállsz ki. Négyen vagytok? Fejleszd szállító roverré.");
		add(rows, "itemGroup.intersolarsystem.gear",
				"InterSolarSystem: Gear",
				"InterSolarSystem: Ausrüstung",
				"InterSolarSystem: Felszerelés");
		add(rows, "itemGroup.intersolarsystem.ship",
				"InterSolarSystem: Ship & Technology",
				"InterSolarSystem: Schiff & Technik",
				"InterSolarSystem: Hajó és technika");
		add(rows, "itemGroup.intersolarsystem.earth",
				"InterSolarSystem: The Dead Earth",
				"InterSolarSystem: Die tote Erde",
				"InterSolarSystem: A halott Föld");
		add(rows, "itemGroup.intersolarsystem.worlds",
				"InterSolarSystem: Planets & Moons",
				"InterSolarSystem: Planeten & Monde",
				"InterSolarSystem: Bolygók és holdak");
		add(rows, "itemGroup.intersolarsystem.life",
				"InterSolarSystem: Life & Civilisations",
				"InterSolarSystem: Leben & Zivilisationen",
				"InterSolarSystem: Élet és civilizációk");
		add(rows, "item.intersolarsystem.medkit",
				"First Aid Kit",
				"Erste-Hilfe-Set",
				"Elsősegélycsomag");
		add(rows, "item.intersolarsystem.splint",
				"Splint",
				"Schiene",
				"Sín");
		add(rows, "item.intersolarsystem.iodine_tablets",
				"Iodine Tablets",
				"Jodtabletten",
				"Jódtabletta");
		add(rows, "item.intersolarsystem.prussian_blue",
				"Prussian Blue Capsules",
				"Berliner-Blau-Kapseln",
				"Berlini kék kapszula");
		add(rows, "item.intersolarsystem.rad_injector",
				"Anti-Radiation Auto-Injector",
				"Strahlenschutz-Autoinjektor",
				"Sugárvédő autoinjektor");
		add(rows, "item.intersolarsystem.antibiotics",
				"Antibiotics",
				"Antibiotika",
				"Antibiotikum");
		add(rows, "item.intersolarsystem.heat_pack",
				"Heat Pack",
				"Wärmepad",
				"Melegítőtasak");
		add(rows, "item.intersolarsystem.cooling_pack",
				"Cooling Pack",
				"Kühlpad",
				"Hűtőtasak");
		add(rows, "item.intersolarsystem.exercise_band",
				"Resistance Band",
				"Trainingsband",
				"Erősítő gumiszalag");
		add(rows, "item.intersolarsystem.dosimeter",
				"Dosimeter",
				"Dosimeter",
				"Doziméter");
		add(rows, "tooltip.intersolarsystem.medkit",
				"Heals and keeps healing. Helmet off.",
				"Heilt und heilt weiter. Helm ab.",
				"Gyógyít, és még egy ideig gyógyít. Sisak le.");
		add(rows, "tooltip.intersolarsystem.splint",
				"Holds a broken leg: walk again, heal four times as fast. Works through the suit.",
				"Stützt ein gebrochenes Bein: wieder gehen, viermal so schnell heilen. Wirkt durch den Anzug.",
				"Megtartja a törött lábat: újra lehet járni, négyszer gyorsabban gyógyul. Ruhán át is.");
		add(rows, "tooltip.intersolarsystem.iodine_tablets",
				"10 minutes: half the radiation is taken up. Helmet off.",
				"10 Minuten: nur die Hälfte der Strahlung wird aufgenommen. Helm ab.",
				"10 percig: a sugárzásnak csak a fele épül be. Sisak le.");
		add(rows, "tooltip.intersolarsystem.prussian_blue",
				"Flushes the dose out of the body (90 s, about 2.2 Sv). Helmet off.",
				"Spült die Dosis aus dem Körper (90 s, etwa 2,2 Sv). Helm ab.",
				"Kimossa a dózist a szervezetből (90 mp, kb. 2,2 Sv). Sisak le.");
		add(rows, "tooltip.intersolarsystem.rad_injector",
				"Emergency: a short flush and 3 minutes of cover. Through the suit port.",
				"Notfall: kurze Ausleitung und 3 Minuten Schutz. Über den Anzugport.",
				"Vészhelyzetre: rövid kimosás és 3 perc védelem. A ruha portján át.");
		add(rows, "tooltip.intersolarsystem.antibiotics",
				"A 5-minute course against infections (ashlung, wound fever); clears poison and nausea. Helmet off.",
				"5-Minuten-Kur gegen Infektionen (Aschenlunge, Wundfieber); gegen Gift und Übelkeit. Helm ab.",
				"5 perces kúra fertőzések (hamutüdő, sebláz) ellen; méreg és hányinger ellen is. Sisak le.");
		add(rows, "tooltip.intersolarsystem.heat_pack",
				"Two minutes of warmth, inside the suit too.",
				"Zwei Minuten Wärme, auch im Anzug.",
				"Két perc meleg, a ruhában is.");
		add(rows, "tooltip.intersolarsystem.cooling_pack",
				"Two minutes of cool, inside the suit too.",
				"Zwei Minuten Kühle, auch im Anzug.",
				"Két perc hűsítés, a ruhában is.");
		add(rows, "tooltip.intersolarsystem.exercise_band",
				"A hard workout: for 20 minutes weightlessness wastes the body four times slower.",
				"Hartes Training: 20 Minuten lang zehrt die Schwerelosigkeit viermal langsamer.",
				"Kemény edzés: 20 percig a súlytalanság négyszer lassabban sorvaszt.");
		add(rows, "tooltip.intersolarsystem.dosimeter",
				"Carried: the exact dose and rate on the body panel. Right click: full reading.",
				"Dabei: genaue Dosis und Rate in der Körperanzeige. Rechtsklick: volle Messung.",
				"Ha nálad van: pontos dózis és dózisteljesítmény a testpanelen. Jobb klikk: teljes mérés.");
		add(rows, "tooltip.intersolarsystem.suit_integrity",
				"Integrity: %s%%",
				"Zustand: %s%%",
				"Épség: %s%%");
		add(rows, "body.intersolarsystem.source.none",
				"nothing",
				"nichts",
				"semmi");
		add(rows, "body.intersolarsystem.source.solar_wind",
				"Solar wind",
				"Sonnenwind",
				"Napszél");
		add(rows, "body.intersolarsystem.source.cosmic",
				"Cosmic rays",
				"Kosmische Strahlung",
				"Kozmikus sugárzás");
		add(rows, "body.intersolarsystem.source.belts",
				"Radiation belts",
				"Strahlungsgürtel",
				"Sugárzási öv");
		add(rows, "body.intersolarsystem.source.flare",
				"Solar flare",
				"Sonneneruption",
				"Napkitörés");
		add(rows, "body.intersolarsystem.source.fallout",
				"Fallout",
				"Fallout",
				"Radioaktív por");
		add(rows, "body.intersolarsystem.stage.0",
				"normal",
				"normal",
				"normál");
		add(rows, "body.intersolarsystem.stage.1",
				"elevated",
				"erhöht",
				"emelkedett");
		add(rows, "body.intersolarsystem.stage.2",
				"high",
				"hoch",
				"magas");
		add(rows, "body.intersolarsystem.stage.3",
				"severe",
				"schwer",
				"súlyos");
		add(rows, "body.intersolarsystem.stage.4",
				"lethal",
				"tödlich",
				"halálos");
		add(rows, "body.intersolarsystem.dose.1",
				"Your skin tingles and food turns your stomach: radiation sickness (over 1 Sv). Get under a roof.",
				"Die Haut kribbelt, Essen dreht dir den Magen um: Strahlenkrankheit (über 1 Sv). Unter ein Dach!",
				"Bizsereg a bőröd, az étel felfordítja a gyomrod: sugárbetegség (1 Sv fölött). Menj fedél alá!");
		add(rows, "body.intersolarsystem.dose.2",
				"Your hands shake and your strength is going: serious radiation sickness (over 2.5 Sv).",
				"Die Hände zittern, die Kraft schwindet: schwere Strahlenkrankheit (über 2,5 Sv).",
				"Remeg a kezed, fogy az erőd: komoly sugárbetegség (2,5 Sv fölött).");
		add(rows, "body.intersolarsystem.dose.3",
				"Your body is breaking down (over 4 Sv). Prussian blue or the infirmary, now.",
				"Dein Körper versagt (über 4 Sv). Berliner Blau oder die Krankenstation, sofort.",
				"A szervezeted összeomlik (4 Sv fölött). Berlini kék vagy a gyengélkedő, azonnal!");
		add(rows, "body.intersolarsystem.dose.4",
				"A lethal dose (over 6 Sv).",
				"Eine tödliche Dosis (über 6 Sv).",
				"Halálos dózis (6 Sv fölött).");
		add(rows, "body.intersolarsystem.dose.over",
				"The radiation sickness is passing.",
				"Die Strahlenkrankheit klingt ab.",
				"Múlik a sugárbetegség.");
		add(rows, "body.intersolarsystem.cold.1",
				"You are shivering: hypothermia (below 35 °C). Find warmth: a fire, shelter, clothes.",
				"Du zitterst: Unterkühlung (unter 35 °C). Wärme suchen: Feuer, Unterschlupf, Kleidung.",
				"Reszketsz: kihűlés (35 °C alatt). Keress meleget: tűz, menedék, ruha.");
		add(rows, "body.intersolarsystem.cold.2",
				"Your fingers will not work any more (below 33 °C).",
				"Die Finger gehorchen nicht mehr (unter 33 °C).",
				"Nem engedelmeskednek az ujjaid (33 °C alatt).");
		add(rows, "body.intersolarsystem.cold.3",
				"You are freezing to death (below 31 °C).",
				"Du erfrierst (unter 31 °C).",
				"Halálra fagysz (31 °C alatt).");
		add(rows, "body.intersolarsystem.cold.4",
				"Your heart stumbles in the cold (below 28 °C).",
				"Dein Herz stolpert in der Kälte (unter 28 °C).",
				"Kihagy a szíved a hidegben (28 °C alatt).");
		add(rows, "body.intersolarsystem.cold.over",
				"The warmth is coming back.",
				"Die Wärme kehrt zurück.",
				"Visszatér a meleg.");
		add(rows, "body.intersolarsystem.hot.1",
				"You are sweating it out (above 38.5 °C): you get hungry and thirsty faster. Find shade or water.",
				"Du schwitzt (über 38,5 °C): schneller hungrig und durstig. Schatten oder Wasser suchen.",
				"Ömlik rólad a víz (38,5 °C fölött): gyorsabban éhezel és szomjazol. Keress árnyékot vagy vizet.");
		add(rows, "body.intersolarsystem.hot.2",
				"Heat exhaustion (above 39.5 °C): weak and dizzy.",
				"Hitzeerschöpfung (über 39,5 °C): schwach und schwindlig.",
				"Hőkimerülés (39,5 °C fölött): gyengeség, szédülés.");
		add(rows, "body.intersolarsystem.hot.3",
				"Heat stroke (above 41 °C).",
				"Hitzschlag (über 41 °C).",
				"Hőguta (41 °C fölött).");
		add(rows, "body.intersolarsystem.hot.4",
				"Your body is cooking (above 43 °C).",
				"Dein Körper kocht (über 43 °C).",
				"Fő a tested (43 °C fölött).");
		add(rows, "body.intersolarsystem.hot.over",
				"You have cooled down.",
				"Du hast dich abgekühlt.",
				"Lehűltél.");
		add(rows, "body.intersolarsystem.atrophy.1",
				"Gravity drags at you: your muscles wasted while weightless. It wears off three times as fast as it came.",
				"Die Schwerkraft zerrt an dir: deine Muskeln sind in der Schwerelosigkeit geschwunden. Es vergeht dreimal so schnell, wie es kam.",
				"Húz a gravitáció: a súlytalanságban leépültek az izmaid. Háromszor gyorsabban múlik el, mint ahogy jött.");
		add(rows, "body.intersolarsystem.atrophy.2",
				"Weeks afloat: weak, slow, and the bones are brittle. Take it easy.",
				"Wochen im Schweben: schwach, langsam, die Knochen spröde. Langsam angehen.",
				"Hetek lebegés után: gyenge, lassú vagy, a csontjaid törékenyek. Óvatosan!");
		add(rows, "body.intersolarsystem.atrophy.over",
				"Your body is used to gravity again.",
				"Dein Körper hat sich wieder an die Schwerkraft gewöhnt.",
				"A tested újra hozzászokott a gravitációhoz.");
		add(rows, "body.intersolarsystem.fracture",
				"Something cracked: a broken leg. A splint helps; the infirmary sets it.",
				"Etwas hat geknackt: ein gebrochenes Bein. Eine Schiene hilft, die Krankenstation richtet es.",
				"Valami reccsent: eltört a lábad. Sín segít, a gyengélkedőn helyre teszik.");
		add(rows, "body.intersolarsystem.suit_failing",
				"The suit's seams are giving: below 30%% integrity it springs leaks and its modules falter. Repair kit (right click while wearing it).",
				"Die Nähte des Anzugs geben nach: unter 30 %% Zustand bekommt er Lecks und die Module versagen. Reparaturset (Rechtsklick, während du ihn trägst).",
				"Engednek a ruha varratai: 30%% épség alatt magától lyukad ki, és a modulok akadoznak. Javítókészlet (jobb klikk, miközben viseled).");
		add(rows, "body.intersolarsystem.suit_repaired",
				"Suit patched up: %s%%",
				"Anzug geflickt: %s%%",
				"Ruha megfoltozva: %s%%");
		add(rows, "body.intersolarsystem.helmet_blocks_medicine",
				"Not through a sealed helmet.",
				"Nicht durch einen versiegelten Helm.",
				"Lezárt sisakon át nem lehet.");
		add(rows, "body.intersolarsystem.no_need.medkit",
				"You are not hurt.",
				"Du bist nicht verletzt.",
				"Nem vagy sérült.");
		add(rows, "body.intersolarsystem.no_need.splint",
				"Nothing to splint.",
				"Nichts zu schienen.",
				"Nincs mit sínbe tenni.");
		add(rows, "body.intersolarsystem.no_need.antibiotics",
				"Nothing to treat.",
				"Nichts zu behandeln.",
				"Nincs mit kezelni.");
		add(rows, "body.intersolarsystem.used.medkit",
				"Wound dressed.",
				"Wunde versorgt.",
				"Seb ellátva.");
		add(rows, "body.intersolarsystem.used.splint",
				"Leg splinted.",
				"Bein geschient.",
				"Láb sínbe téve.");
		add(rows, "body.intersolarsystem.used.iodine_tablets",
				"Iodine taken: 10 minutes of cover.",
				"Jod genommen: 10 Minuten Schutz.",
				"Jód bevéve: 10 perc védelem.");
		add(rows, "body.intersolarsystem.used.prussian_blue",
				"Prussian blue taken: the dose is being flushed.",
				"Berliner Blau genommen: die Dosis wird ausgeleitet.",
				"Berlini kék bevéve: ürül a dózis.");
		add(rows, "body.intersolarsystem.used.rad_injector",
				"Injected: flushing, and 3 minutes of cover.",
				"Injiziert: Ausleitung und 3 Minuten Schutz.",
				"Beadva: kimosás és 3 perc védelem.");
		add(rows, "body.intersolarsystem.used.antibiotics",
				"Antibiotics taken.",
				"Antibiotika genommen.",
				"Antibiotikum bevéve.");
		add(rows, "body.intersolarsystem.used.heat_pack",
				"The heat pack warms up.",
				"Das Wärmepad wird warm.",
				"Melegszik a tasak.");
		add(rows, "body.intersolarsystem.used.cooling_pack",
				"The cooling pack goes cold.",
				"Das Kühlpad wird kalt.",
				"Lehűl a tasak.");
		add(rows, "body.intersolarsystem.used.exercise_band",
				"Workout done: 20 minutes of protection against weightlessness.",
				"Training geschafft: 20 Minuten Schutz vor der Schwerelosigkeit.",
				"Edzés kész: 20 perc védelem a súlytalanság ellen.");
		add(rows, "body.intersolarsystem.dosimeter",
				"Dosimeter: %s mSv total, %s mSv/s now (%s). Condition: %s.",
				"Dosimeter: %s mSv gesamt, %s mSv/s jetzt (%s). Zustand: %s.",
				"Doziméter: összesen %s mSv, most %s mSv/s (%s). Állapot: %s.");
		add(rows, "body.intersolarsystem.treated.bed",
				"The infirmary takes you in: a decorporation course is flushing the dose, the leg is set, the weightless months are worked out of your body.",
				"Die Krankenstation nimmt dich auf: eine Ausleitungskur läuft, das Bein ist gerichtet, die schwerelosen Monate sind aus dem Körper trainiert.",
				"A gyengélkedő ellát: kimosó kúra üríti a dózist, a lábad helyre téve, a súlytalan hónapokat kitornáztatták belőled.");
		add(rows, "body.intersolarsystem.treated.cabinet",
				"Treated: temperature back to normal, any break splinted.",
				"Behandelt: Temperatur normal, Brüche geschient.",
				"Ellátva: testhő rendben, a törés sínben.");
		add(rows, "hud.intersolarsystem.slot.body",
				"Body",
				"Körper",
				"Test");
		add(rows, "hud.intersolarsystem.body.dose_exact",
				"☢ %s mSv  %s/s",
				"☢ %s mSv  %s/s",
				"☢ %s mSv  %s/s");
		add(rows, "hud.intersolarsystem.body.dose_rough",
				"☢ Dose: %s %s",
				"☢ Dosis: %s %s",
				"☢ Dózis: %s %s");
		add(rows, "hud.intersolarsystem.body.wind",
				"%s (%s)",
				"%s (%s)",
				"%s (%s)");
		add(rows, "hud.intersolarsystem.body.wind.strong",
				"strong",
				"stark",
				"erős");
		add(rows, "hud.intersolarsystem.body.wind.moderate",
				"moderate",
				"mäßig",
				"mérsékelt");
		add(rows, "hud.intersolarsystem.body.wind.calm",
				"calm",
				"ruhig",
				"gyenge");
		add(rows, "hud.intersolarsystem.body.temp",
				"Core %s °C %s  (feels %s °C)",
				"Kern %s °C %s  (gefühlt %s °C)",
				"Testhő %s °C %s  (érzet %s °C)");
		add(rows, "hud.intersolarsystem.body.zero_g",
				"Weightless %s min %s",
				"Schwerelos %s min %s",
				"Súlytalan %s perc %s");
		add(rows, "hud.intersolarsystem.body.trained",
				"trained %s",
				"trainiert %s",
				"edzett %s");
		add(rows, "hud.intersolarsystem.body.fracture",
				"Broken leg %s",
				"Gebrochenes Bein %s",
				"Törött láb %s");
		add(rows, "hud.intersolarsystem.body.splinted",
				"Splinted leg %s",
				"Geschientes Bein %s",
				"Sínezett láb %s");
		add(rows, "hud.intersolarsystem.body.blocker",
				"KI %s",
				"KI %s",
				"KI %s");
		add(rows, "hud.intersolarsystem.body.purge",
				"Flush %s",
				"Ausleitung %s",
				"Kimosás %s");
		add(rows, "hud.intersolarsystem.body.heat_pack",
				"Heat %s",
				"Wärme %s",
				"Meleg %s");
		add(rows, "hud.intersolarsystem.body.cool_pack",
				"Cool %s",
				"Kühle %s",
				"Hűtés %s");
		add(rows, "hud.intersolarsystem.body.suit",
				"Suit integrity %s%%",
				"Anzugzustand %s%%",
				"Ruha épsége %s%%");
		add(rows, "block.intersolarsystem.rover_charger",
				"Rover Charging Station",
				"Rover-Ladestation",
				"Rover-töltőállomás");
		add(rows, "block.intersolarsystem.garage_door",
				"Roller Garage Door",
				"Rolltor",
				"Redőnyös garázskapu");
		add(rows, "rover.intersolarsystem.charged",
				"Battery: %s%%",
				"Akku: %s%%",
				"Akkumulátor: %s%%");
		add(rows, "rover.intersolarsystem.flat",
				"The rover's battery is flat. Plug in a battery cell, park it by a charging station, or (the hauler) leave it in the sun.",
				"Der Akku des Rovers ist leer. Batteriezelle einsetzen, an einer Ladestation parken oder (Transporter) in die Sonne stellen.",
				"Lemerült a rover akkumulátora. Tegyél bele akkucellát, állj meg töltőállomás mellett, vagy (a teherrovert) hagyd a napon.");
		add(rows, "rover.intersolarsystem.cargo.scout",
				"Scout Rover Locker",
				"Spähroverfach",
				"Felderítő rover csomagtartója");
		add(rows, "rover.intersolarsystem.cargo.hauler",
				"Hauler Cargo Bed",
				"Transporter-Ladefläche",
				"Teherrover platója");
		add(rows, "rover.intersolarsystem.charger.none",
				"No rover within %s blocks.",
				"Kein Rover im Umkreis von %s Blöcken.",
				"Nincs rover %s blokkon belül.");
		add(rows, "rover.intersolarsystem.charger.state",
				"%s: %s%% charged",
				"%s: %s%% geladen",
				"%s: %s%% töltve");
		add(rows, "rover.intersolarsystem.bay.stowed",
				"%s rover(s) winched into the vehicle hold.",
				"%s Rover in den Fahrzeugraum gezogen.",
				"%s rover a járműtérbe csörlőzve.");
		add(rows, "rover.intersolarsystem.bay.unloaded",
				"%s rover(s) rolled out beside the ship.",
				"%s Rover neben dem Schiff abgesetzt.",
				"%s rover kigördítve a hajó mellé.");
		add(rows, "key.intersolarsystem.rover_lights",
				"Rover headlights",
				"Rover-Scheinwerfer",
				"Rover fényszóró");
		add(rows, "key.intersolarsystem.rover_horn",
				"Rover horn",
				"Rover-Hupe",
				"Rover duda");
		add(rows, "hud.intersolarsystem.slot.rover",
				"Rover dashboard",
				"Rover-Armaturen",
				"Rover műszerfal");
		add(rows, "hud.intersolarsystem.rover.kmh",
				"km/h",
				"km/h",
				"km/h");
		add(rows, "hud.intersolarsystem.rover.lights",
				"◉ Lights",
				"◉ Licht",
				"◉ Lámpa");
		add(rows, "hud.intersolarsystem.rover.cargo",
				"Cargo %s/%s",
				"Ladung %s/%s",
				"Rakomány %s/%s");
		add(rows, "hud.intersolarsystem.rover.keys",
				"N lights · G horn · V drill · B tow · ⇧+RMB cargo",
				"N Licht · G Hupe · V Bohrer · B Schlepp · ⇧+RK Ladung",
				"N lámpa · G duda · V fúró · B vontatás · ⇧+jobb klikk: raktér");
		add(rows, "item.intersolarsystem.rover_drill",
				"Rover Drill",
				"Rover-Bohrer",
				"Rover fúrófej");
		add(rows, "item.intersolarsystem.rover_winch",
				"Rover Winch",
				"Rover-Seilwinde",
				"Rover csörlő");
		add(rows, "tooltip.intersolarsystem.rover_drill",
				"Right click a rover to fit it. V while driving: bores through what is ahead, into the cargo.",
				"Rechtsklick auf einen Rover zum Anbauen. V beim Fahren: bohrt sich durch, was vorne ist, in die Ladung.",
				"Jobb klikk a roverre: felszerelés. Vezetés közben V: átfúrja, ami előtte van, a raktérbe.");
		add(rows, "tooltip.intersolarsystem.rover_winch",
				"Right click a rover to fit it. B while driving: tows the nearest rover.",
				"Rechtsklick auf einen Rover zum Anbauen. B beim Fahren: schleppt den nächsten Rover.",
				"Jobb klikk a roverre: felszerelés. Vezetés közben B: elvontatja a legközelebbi rovert.");
		add(rows, "rover.intersolarsystem.gear.already",
				"Already fitted.",
				"Schon angebaut.",
				"Már fel van szerelve.");
		add(rows, "rover.intersolarsystem.gear.fitted.drill",
				"Drill fitted (V to run it).",
				"Bohrer angebaut (V zum Bohren).",
				"Fúrófej felszerelve (V: fúrás).");
		add(rows, "rover.intersolarsystem.gear.fitted.winch",
				"Winch fitted (B to tow).",
				"Seilwinde angebaut (B zum Schleppen).",
				"Csörlő felszerelve (B: vontatás).");
		add(rows, "rover.intersolarsystem.gear.none.drill",
				"No drill fitted.",
				"Kein Bohrer angebaut.",
				"Nincs fúrófej felszerelve.");
		add(rows, "rover.intersolarsystem.gear.none.winch",
				"No winch fitted.",
				"Keine Seilwinde angebaut.",
				"Nincs csörlő felszerelve.");
		add(rows, "rover.intersolarsystem.drill.not_here",
				"Not aboard a ship.",
				"Nicht an Bord eines Schiffs.",
				"Hajó fedélzetén nem.");
		add(rows, "rover.intersolarsystem.tow.on",
				"Cable hooked on: towing.",
				"Seil eingehakt: Schleppen.",
				"Kötél beakasztva: vontatás.");
		add(rows, "rover.intersolarsystem.tow.off",
				"Cable unhooked.",
				"Seil ausgehakt.",
				"Kötél kiakasztva.");
		add(rows, "rover.intersolarsystem.tow.none",
				"No rover within 10 blocks to tow.",
				"Kein Rover im Umkreis von 10 Blöcken.",
				"Nincs vontatható rover 10 blokkon belül.");
		add(rows, "rover.intersolarsystem.tow.lost",
				"The tow cable has come loose.",
				"Das Schleppseil hat sich gelöst.",
				"Leoldódott a vontatókötél.");
		add(rows, "key.intersolarsystem.rover_drill",
				"Rover drill",
				"Rover-Bohrer",
				"Rover fúró");
		add(rows, "key.intersolarsystem.rover_tow",
				"Rover winch",
				"Rover-Seilwinde",
				"Rover csörlő");
		add(rows, "hud.intersolarsystem.rover.drill",
				"Drill",
				"Bohrer",
				"Fúró");
		add(rows, "hud.intersolarsystem.rover.tow",
				"Tow",
				"Schlepp",
				"Vontat");
		add(rows, "tooltip.intersolarsystem.scout_rover",
				"2 seats, 9-slot locker. ⇧+right click: cargo; a battery cell charges it.",
				"2 Sitze, 9 Fächer. ⇧+Rechtsklick: Ladung; eine Batteriezelle lädt ihn.",
				"2 ülés, 9 helyes csomagtartó. ⇧+jobb klikk: raktér; akkucellával tölthető.");
		add(rows, "tooltip.intersolarsystem.hauler_rover",
				"4 seats, 27-slot cargo bed, solar roof. Parked by the ship, it flies along.",
				"4 Sitze, 27 Fächer, Solardach. Neben dem Schiff geparkt, fliegt er mit.",
				"4 ülés, 27 helyes plató, napelemes tető. A hajó mellett parkolva vele repül.");
		add(rows, "weather.intersolarsystem.acid_rain.name",
				"Acid rain",
				"Saurer Regen",
				"Savas eső");
		add(rows, "weather.intersolarsystem.acid_rain.omen",
				"Yellow-green clouds are piling up over the oil fields. Acid rain within the minute: get under a roof.",
				"Gelbgrüne Wolken türmen sich über den Ölfeldern. Saurer Regen in einer Minute: unter ein Dach.",
				"Sárgászöld felhők tornyosulnak az olajmezők felett. Egy percen belül savas eső: menj fedél alá!");
		add(rows, "weather.intersolarsystem.acid_rain.start",
				"Acid rain. It eats armour, skin, crops and copper. A roof is enough.",
				"Saurer Regen. Er frisst Rüstung, Haut, Pflanzen und Kupfer. Ein Dach genügt.",
				"Savas eső. Marja a páncélt, a bőrt, a növényeket és a rezet. Egy tető elég.");
		add(rows, "weather.intersolarsystem.acid_rain.over",
				"The acid rain has passed.",
				"Der saure Regen ist vorbei.",
				"Elvonult a savas eső.");
		add(rows, "weather.intersolarsystem.ash_storm.name",
				"Ash storm",
				"Aschesturm",
				"Hamuvihar");
		add(rows, "weather.intersolarsystem.ash_storm.omen",
				"A brown wall is rising on the horizon. An ash storm is coming: mask on.",
				"Am Horizont steigt eine braune Wand auf. Ein Aschesturm kommt: Maske auf.",
				"Barna fal emelkedik a láthatáron. Hamuvihar közeleg: maszkot fel!");
		add(rows, "weather.intersolarsystem.ash_storm.start",
				"Ash storm. A few blocks of sight, and every unfiltered breath may carry the ashlung spores.",
				"Aschesturm. Ein paar Blöcke Sicht, und jeder ungefilterte Atemzug kann Aschenlungen-Sporen tragen.",
				"Hamuvihar. Pár blokk látótáv, és minden szűretlen lélegzettel hamutüdő-spórák juthatnak be.");
		add(rows, "weather.intersolarsystem.ash_storm.over",
				"The ash storm has blown over.",
				"Der Aschesturm hat sich gelegt.",
				"Elült a hamuvihar.");
		add(rows, "weather.intersolarsystem.blizzard.name",
				"Blizzard",
				"Schneesturm",
				"Hóvihar");
		add(rows, "weather.intersolarsystem.blizzard.omen",
				"The wind turns icy and the sky goes white. A blizzard is coming: find shelter or a fire.",
				"Der Wind wird eisig, der Himmel weiß. Ein Schneesturm kommt: Unterschlupf oder Feuer suchen.",
				"Jeges lesz a szél, kifehéredik az ég. Hóvihar közeleg: keress menedéket vagy tüzet!");
		add(rows, "weather.intersolarsystem.blizzard.start",
				"Blizzard. The wind chill drains body heat twice as fast.",
				"Schneesturm. Der Wind entzieht dem Körper doppelt so schnell Wärme.",
				"Hóvihar. A szél kétszer olyan gyorsan szívja el a test hőjét.");
		add(rows, "weather.intersolarsystem.blizzard.over",
				"The blizzard has died down.",
				"Der Schneesturm hat nachgelassen.",
				"Alábbhagyott a hóvihar.");
		add(rows, "weather.intersolarsystem.fallout.name",
				"Fallout cloud",
				"Fallout-Wolke",
				"Sugárzó porfelhő");
		add(rows, "weather.intersolarsystem.fallout.omen",
				"The wind has turned: it blows from the crater now. A fallout cloud within the minute.",
				"Der Wind hat gedreht: er weht jetzt vom Krater. Eine Fallout-Wolke in einer Minute.",
				"Megfordult a szél: most a kráter felől fúj. Egy percen belül sugárzó porfelhő.");
		add(rows, "weather.intersolarsystem.fallout.start",
				"Fallout cloud. Radioactive dust settles over everything: stay inside, or suit up with a radiation shield.",
				"Fallout-Wolke. Radioaktiver Staub legt sich über alles: drinnen bleiben oder Anzug mit Strahlenschutz.",
				"Sugárzó porfelhő. Radioaktív por ül le mindenre: maradj bent, vagy vegyél sugárvédős ruhát!");
		add(rows, "weather.intersolarsystem.fallout.over",
				"The fallout cloud has drifted on.",
				"Die Fallout-Wolke ist weitergezogen.",
				"Továbbsodródott a sugárzó porfelhő.");
		add(rows, "weather.intersolarsystem.forecast.clear",
				"Now: calm.",
				"Jetzt: ruhig.",
				"Most: nyugodt idő.");
		add(rows, "weather.intersolarsystem.forecast.now",
				"Now: %s, %s%% strength, ~%s min left.",
				"Jetzt: %s, %s%% Stärke, noch ~%s Min.",
				"Most: %s, %s%% erősségű, még ~%s perc.");
		add(rows, "weather.intersolarsystem.forecast.next",
				"Next: %s in ~%s min.",
				"Als Nächstes: %s in ~%s Min.",
				"Következő: %s ~%s perc múlva.");
		add(rows, "weather.intersolarsystem.forecast.after",
				"Next: no front on the charts until this one has passed.",
				"Als Nächstes: keine Front auf der Karte, bis diese vorbei ist.",
				"Következő: amíg ez el nem vonul, nincs új front a térképen.");
		add(rows, "weather.intersolarsystem.forecast.no_feed",
				"No satellite feed for this world.",
				"Kein Satellitensignal für diese Welt.",
				"Ehhez a világhoz nincs műholdas adat.");
		add(rows, "block.intersolarsystem.weather_station",
				"Weather Station",
				"Wetterstation",
				"Időjárás-állomás");
		add(rows, "item.intersolarsystem.respirator",
				"Respirator",
				"Atemschutzmaske",
				"Légzőmaszk");
		add(rows, "tooltip.intersolarsystem.weather_station",
				"Right click: the weather now and the next front, to the minute.",
				"Rechtsklick: das Wetter jetzt und die nächste Front, auf die Minute.",
				"Jobb klikk: a mostani idő és a következő front, percre pontosan.");
		add(rows, "tooltip.intersolarsystem.respirator",
				"Worn on the head: filters the ashlung spores. The filter clogs; charcoal renews it.",
				"Auf dem Kopf getragen: filtert Aschenlungen-Sporen. Der Filter setzt sich zu; Holzkohle erneuert ihn.",
				"Fejre véve kiszűri a hamutüdő spóráit. A szűrő eltömődik; faszénnel cserélhető.");
		add(rows, "body.intersolarsystem.germ.ashlung",
				"Ashlung",
				"Aschenlunge",
				"Hamutüdő");
		add(rows, "body.intersolarsystem.germ.wound",
				"Wound fever",
				"Wundfieber",
				"Sebláz");
		add(rows, "body.intersolarsystem.ashlung.1",
				"A dry cough that will not stop. The spores have taken hold: ashlung. Antibiotics, rest and food.",
				"Ein trockener Husten, der nicht aufhört. Die Sporen haben sich festgesetzt: Aschenlunge. Antibiotika, Ruhe und Essen.",
				"Száraz köhögés, ami nem múlik. Megtelepedtek a spórák: hamutüdő. Antibiotikum, pihenés és étel kell.");
		add(rows, "body.intersolarsystem.ashlung.2",
				"Every breath is short. No running now.",
				"Jeder Atemzug ist kurz. Rennen geht nicht mehr.",
				"Minden lélegzet kurta. Futni már nem megy.");
		add(rows, "body.intersolarsystem.ashlung.3",
				"The lungs are filling up. Without antibiotics this ends badly.",
				"Die Lunge füllt sich. Ohne Antibiotika endet das schlimm.",
				"Telik a tüdő. Antibiotikum nélkül ennek rossz vége lesz.");
		add(rows, "body.intersolarsystem.ashlung.4",
				"You are drowning on dry land.",
				"Du ertrinkst an Land.",
				"Szárazon fulladsz.");
		add(rows, "body.intersolarsystem.wound.1",
				"The bite is red, hot and swollen: wound fever. Antibiotics.",
				"Der Biss ist rot, heiß und geschwollen: Wundfieber. Antibiotika.",
				"A harapás piros, forró és duzzadt: sebláz. Antibiotikum kell.");
		add(rows, "body.intersolarsystem.wound.2",
				"The fever is climbing. Chills, weakness.",
				"Das Fieber steigt. Schüttelfrost, Schwäche.",
				"Emelkedik a láz. Hidegrázás, gyengeség.");
		add(rows, "body.intersolarsystem.wound.3",
				"Red streaks run from the wound: the blood is poisoned.",
				"Rote Streifen ziehen von der Wunde: Blutvergiftung.",
				"Vörös csíkok futnak a sebtől: vérmérgezés.");
		add(rows, "body.intersolarsystem.wound.4",
				"Sepsis. The body is shutting down.",
				"Sepsis. Der Körper macht dicht.",
				"Szepszis. A test leáll.");
		add(rows, "body.intersolarsystem.infection.over",
				"The infection is gone.",
				"Die Infektion ist überstanden.",
				"Elmúlt a fertőzés.");
		add(rows, "hud.intersolarsystem.body.weather",
				"%s · %s",
				"%s · %s",
				"%s · %s");
		add(rows, "hud.intersolarsystem.body.weather.open",
				"in the open",
				"im Freien",
				"szabad ég alatt");
		add(rows, "hud.intersolarsystem.body.weather.sheltered",
				"sheltered",
				"geschützt",
				"fedezékben");
		add(rows, "hud.intersolarsystem.body.infection",
				"%s: %s",
				"%s: %s",
				"%s: %s");
		add(rows, "hud.intersolarsystem.body.infection.1",
				"symptoms",
				"Symptome",
				"tünetek");
		add(rows, "hud.intersolarsystem.body.infection.2",
				"ill",
				"krank",
				"beteg");
		add(rows, "hud.intersolarsystem.body.infection.3",
				"serious",
				"ernst",
				"súlyos");
		add(rows, "hud.intersolarsystem.body.infection.4",
				"critical",
				"kritisch",
				"kritikus");
		add(rows, "hud.intersolarsystem.body.antibiotics",
				"Antibiotics %s",
				"Antibiotika %s",
				"Antibiotikum %s");
		add(rows, "death.attack.intersolarsystem.acid_rain",
				"%1$s dissolved in the acid rain",
				"%1$s löste sich im sauren Regen auf",
				"%1$s feloldódott a savas esőben");
		add(rows, "death.attack.intersolarsystem.acid_rain.player",
				"%1$s dissolved in the acid rain whilst fighting %2$s",
				"%1$s löste sich im Kampf mit %2$s im sauren Regen auf",
				"%1$s feloldódott a savas esőben, miközben %2$s ellen harcolt");
		add(rows, "death.attack.intersolarsystem.infection",
				"%1$s succumbed to an infection",
				"%1$s erlag einer Infektion",
				"%1$s belehalt egy fertőzésbe");
		add(rows, "death.attack.intersolarsystem.infection.player",
				"%1$s succumbed to an infection whilst fighting %2$s",
				"%1$s erlag im Kampf mit %2$s einer Infektion",
				"%1$s belehalt egy fertőzésbe, miközben %2$s ellen harcolt");
		add(rows, "block.intersolarsystem.camp_board",
				"Notice Board",
				"Anschlagbrett",
				"Hirdetőtábla");
		add(rows, "item.intersolarsystem.scout_tags",
				"Scout's Tags",
				"Erkennungsmarken des Spähers",
				"Felderítő azonosító lapkái");
		add(rows, "item.intersolarsystem.field_radio",
				"Field Radio",
				"Feldfunkgerät",
				"Kézi rádió");
		add(rows, "tooltip.intersolarsystem.field_radio",
				"Right click to tune: emergency broadcast, camps, weather, a numbers station.",
				"Rechtsklick zum Einstellen: Notsender, Lager, Wetter, eine Zahlenstation.",
				"Jobb klikk: hangolás. Vészadás, táborok, időjárás, számállomás.");
		add(rows, "tooltip.intersolarsystem.scout_tags",
				"Bring them home to the camp that sent the scout.",
				"Bring sie zu dem Lager, das den Späher geschickt hat.",
				"Vidd vissza a tábornak, amelyik a felderítőt küldte.");
		add(rows, "tooltip.intersolarsystem.camp_board",
				"A survivor camp lives around its board: people, trade, jobs.",
				"Ein Überlebendenlager lebt um sein Brett: Leute, Handel, Aufträge.",
				"A túlélőtábor a táblája körül él: lakók, csere, feladatok.");
		add(rows, "camp.intersolarsystem.name.0",
				"Ironbloom",
				"Eisenblüte",
				"Vasvirág");
		add(rows, "camp.intersolarsystem.name.1",
				"Last Light",
				"Letztes Licht",
				"Utolsó Fény");
		add(rows, "camp.intersolarsystem.name.2",
				"Saltwell",
				"Salzbrunn",
				"Sóskút");
		add(rows, "camp.intersolarsystem.name.3",
				"Ashford",
				"Aschfurt",
				"Hamugázló");
		add(rows, "camp.intersolarsystem.name.4",
				"Hollow Creek",
				"Hohlbach",
				"Odvas-patak");
		add(rows, "camp.intersolarsystem.name.5",
				"New Haven",
				"Neuhafen",
				"Újmenedék");
		add(rows, "camp.intersolarsystem.name.6",
				"Rustgate",
				"Rosttor",
				"Rozsdakapu");
		add(rows, "camp.intersolarsystem.name.7",
				"Cinder Hill",
				"Schlackenhügel",
				"Salakdomb");
		add(rows, "camp.intersolarsystem.name.8",
				"Greywater",
				"Grauwasser",
				"Szürkevíz");
		add(rows, "camp.intersolarsystem.name.9",
				"Dawnward",
				"Morgenwärts",
				"Hajnalpart");
		add(rows, "camp.intersolarsystem.name.10",
				"Ark's End",
				"Archenende",
				"Bárkavég");
		add(rows, "camp.intersolarsystem.name.11",
				"Stillwind",
				"Stillwind",
				"Csendesszél");
		add(rows, "camp.intersolarsystem.name.12",
				"Lantern Row",
				"Laternenreihe",
				"Lámpássor");
		add(rows, "camp.intersolarsystem.name.13",
				"Bonefield",
				"Knochenfeld",
				"Csontmező");
		add(rows, "camp.intersolarsystem.name.14",
				"Second Spring",
				"Zweiter Frühling",
				"Második Tavasz");
		add(rows, "camp.intersolarsystem.name.15",
				"Tinwall",
				"Blechwall",
				"Bádogfal");
		add(rows, "camp.intersolarsystem.motto.0",
				"\"We grow what we can, we mend what we have.\"",
				"„Wir ziehen, was geht, und flicken, was wir haben.\"",
				"„Megtermeljük, amit lehet, megfoltozzuk, ami van.\"");
		add(rows, "camp.intersolarsystem.motto.1",
				"\"The last arks left. We stayed. Somebody had to.\"",
				"„Die letzten Archen flogen. Wir blieben. Einer musste.\"",
				"„Elmentek az utolsó bárkák. Mi maradtunk. Valakinek kellett.\"");
		add(rows, "camp.intersolarsystem.motto.2",
				"\"The well is deep and the water is clean. Mostly.\"",
				"„Der Brunnen ist tief und das Wasser sauber. Meistens.\"",
				"„Mély a kút, és tiszta a víz. Többnyire.\"");
		add(rows, "camp.intersolarsystem.motto.3",
				"\"Mind the ash. Mind the hounds. Mind each other.\"",
				"„Achte auf die Asche. Auf die Hunde. Aufeinander.\"",
				"„Vigyázz a hamura. A kutyákra. Egymásra.\"");
		add(rows, "camp.intersolarsystem.motto.4",
				"\"Strangers welcome. Thieves buried.\"",
				"„Fremde willkommen. Diebe begraben.\"",
				"„Idegent szívesen látunk. Tolvajt eltemetünk.\"");
		add(rows, "camp.intersolarsystem.motto.5",
				"\"Not a haven yet. Give us time.\"",
				"„Noch kein Hafen. Gebt uns Zeit.\"",
				"„Még nem menedék. Adj nekünk időt.\"");
		add(rows, "camp.intersolarsystem.motto.6",
				"\"Bring metal, take water, leave the guns at the gate.\"",
				"„Bring Metall, nimm Wasser, Waffen bleiben am Tor.\"",
				"„Hozz fémet, vigyél vizet, a fegyver a kapuban marad.\"");
		add(rows, "camp.intersolarsystem.motto.7",
				"\"From the hill you see them coming.\"",
				"„Vom Hügel siehst du sie kommen.\"",
				"„A dombról látod, ha jönnek.\"");
		add(rows, "camp.intersolarsystem.motto.8",
				"\"Boil it twice. Then boil it again.\"",
				"„Zweimal abkochen. Dann noch mal.\"",
				"„Forrald fel kétszer. Aztán még egyszer.\"");
		add(rows, "camp.intersolarsystem.motto.9",
				"\"Every morning is one more.\"",
				"„Jeder Morgen ist einer mehr.\"",
				"„Minden reggel eggyel több.\"");
		add(rows, "camp.intersolarsystem.motto.10",
				"\"We built the arks. Nobody saved us a seat.\"",
				"„Wir haben die Archen gebaut. Keiner hielt uns einen Platz frei.\"",
				"„Mi építettük a bárkákat. Nekünk senki nem tartott helyet.\"");
		add(rows, "camp.intersolarsystem.motto.11",
				"\"When the wind drops, the drones come. Keep your ears open.\"",
				"„Wenn der Wind stirbt, kommen die Drohnen. Ohren auf.\"",
				"„Ha eláll a szél, jönnek a drónok. Fület nyitva.\"");
		add(rows, "camp.intersolarsystem.motto.12",
				"\"A light in every window, so the lost can find us.\"",
				"„Ein Licht in jedem Fenster, damit die Verlorenen uns finden.\"",
				"„Minden ablakban fény, hogy az eltévedtek ránk találjanak.\"");
		add(rows, "camp.intersolarsystem.motto.13",
				"\"We bury our dead. Somebody should.\"",
				"„Wir begraben unsere Toten. Einer sollte es tun.\"",
				"„Eltemetjük a halottainkat. Valakinek meg kell tennie.\"");
		add(rows, "camp.intersolarsystem.motto.14",
				"\"The seeds remember what the soil forgot.\"",
				"„Die Samen erinnern sich, was der Boden vergaß.\"",
				"„A mag emlékszik arra, amit a föld elfelejtett.\"");
		add(rows, "camp.intersolarsystem.motto.15",
				"\"Tin walls, iron people.\"",
				"„Blechwände, eiserne Leute.\"",
				"„Bádogfalak, vasemberek.\"");
		add(rows, "camp.intersolarsystem.tier.-1",
				"Enemy",
				"Feind",
				"Ellenség");
		add(rows, "camp.intersolarsystem.tier.0",
				"Stranger",
				"Fremder",
				"Idegen");
		add(rows, "camp.intersolarsystem.tier.1",
				"Known",
				"Bekannt",
				"Ismerős");
		add(rows, "camp.intersolarsystem.tier.2",
				"Trusted",
				"Vertraut",
				"Megbízható");
		add(rows, "camp.intersolarsystem.tier.3",
				"One of us",
				"Einer von uns",
				"Közénk tartozó");
		add(rows, "camp.intersolarsystem.tier_change",
				"%s: you are now \"%s\".",
				"%s: Du bist jetzt „%s\".",
				"%s: mostantól „%s\" vagy.");
		add(rows, "camp.intersolarsystem.standing",
				"Your standing: %s (%s / %s)",
				"Dein Ansehen: %s (%s / %s)",
				"Hírneved: %s (%s / %s)");
		add(rows, "camp.intersolarsystem.standing_top",
				"Your standing: %s (%s)",
				"Dein Ansehen: %s (%s)",
				"Hírneved: %s (%s)");
		add(rows, "camp.intersolarsystem.title",
				"%s camp",
				"Lager %s",
				"%s tábor");
		add(rows, "camp.intersolarsystem.hostile",
				"Someone has nailed your description to the board. Under it: \"Shoot on sight.\"",
				"Jemand hat deine Beschreibung ans Brett genagelt. Darunter: „Sofort schießen.\"",
				"Valaki kiszögezte a személyleírásodat a táblára. Alatta: „Látásra lőni.\"");
		add(rows, "camp.intersolarsystem.close",
				"Close",
				"Schließen",
				"Bezár");
		add(rows, "camp.intersolarsystem.people",
				"People in the camp: %s / %s",
				"Leute im Lager: %s / %s",
				"Lakók a táborban: %s / %s");
		add(rows, "camp.intersolarsystem.under_attack",
				"UNDER ATTACK: %s raiders inside the fence line!",
				"ANGRIFF: %s Angreifer am Zaun!",
				"TÁMADÁS: %s támadó a kerítésnél!");
		add(rows, "camp.intersolarsystem.jobs_summary",
				"Jobs on the board: %s (%s ready to hand in)",
				"Aufträge am Brett: %s (%s fertig)",
				"Feladatok a táblán: %s (%s leadható)");
		add(rows, "camp.intersolarsystem.tiers_hint",
				"Trading, jobs and defending the camp make your name. Better offers come with trust.",
				"Handel, Aufträge und Verteidigung machen deinen Namen. Bessere Angebote kommen mit Vertrauen.",
				"Csere, feladatok és a tábor védelme szerez nevet. A jobb ajánlatok a bizalommal jönnek.");
		add(rows, "camp.intersolarsystem.jobs",
				"Jobs",
				"Aufträge",
				"Feladatok");
		add(rows, "camp.intersolarsystem.trade",
				"Trade",
				"Handel",
				"Csere");
		add(rows, "camp.intersolarsystem.trade_title",
				"%s camp: trade",
				"Lager %s: Handel",
				"%s tábor: csere");
		add(rows, "camp.intersolarsystem.trade_sub",
				"%s · page %s/%s",
				"%s · Seite %s/%s",
				"%s · %s/%s. oldal");
		add(rows, "camp.intersolarsystem.offer",
				"%s× %s → %s× %s (left: %s)",
				"%s× %s → %s× %s (übrig: %s)",
				"%s× %s → %s× %s (készlet: %s)");
		add(rows, "camp.intersolarsystem.offer_locked",
				"%s · from \"%s\"",
				"%s · ab „%s\"",
				"%s · „%s\" szinttől");
		add(rows, "camp.intersolarsystem.buy",
				"Get %s",
				"%s nehmen",
				"%s");
		add(rows, "camp.intersolarsystem.more",
				"More ▶",
				"Mehr ▶",
				"Tovább ▶");
		add(rows, "camp.intersolarsystem.back",
				"Back",
				"Zurück",
				"Vissza");
		add(rows, "camp.intersolarsystem.jobs_title",
				"%s camp: jobs",
				"Lager %s: Aufträge",
				"%s tábor: feladatok");
		add(rows, "camp.intersolarsystem.reward",
				"Pays %s× %s and +%s standing",
				"Lohn: %s× %s und +%s Ansehen",
				"Fizetség: %s× %s és +%s hírnév");
		add(rows, "camp.intersolarsystem.quest.deliver",
				"Bring %s× %s",
				"Bring %s× %s",
				"Hozz %s× %s-t");
		add(rows, "camp.intersolarsystem.hand_over",
				"Hand over %s",
				"%s abgeben",
				"Átadás: %s");
		add(rows, "camp.intersolarsystem.quest.cull",
				"Clear %s %s from around the camp",
				"Vertreibe %s %s rund ums Lager",
				"Irts ki %s %s-t a tábor körül");
		add(rows, "camp.intersolarsystem.collect",
				"Collect pay",
				"Lohn abholen",
				"Fizetség felvétele");
		add(rows, "camp.intersolarsystem.quest.scout",
				"%s went scouting and never came back",
				"%s ging auf Erkundung und kam nie zurück",
				"%s felderíteni ment, és nem jött vissza");
		add(rows, "camp.intersolarsystem.scout_name.0",
				"Mira",
				"Mira",
				"Mira");
		add(rows, "camp.intersolarsystem.scout_name.1",
				"Old Bence",
				"Der alte Bence",
				"Az öreg Bence");
		add(rows, "camp.intersolarsystem.scout_name.2",
				"Tomas",
				"Tomas",
				"Tamás");
		add(rows, "camp.intersolarsystem.scout_name.3",
				"Kit",
				"Kit",
				"Kit");
		add(rows, "camp.intersolarsystem.scout_name.4",
				"Juno",
				"Juno",
				"Juno");
		add(rows, "camp.intersolarsystem.scout_name.5",
				"Dara",
				"Dara",
				"Dára");
		add(rows, "camp.intersolarsystem.quest.scout_where",
				"Last heard on the radio to the %s, about %s blocks out, near %s, %s. Look for the smoke of a signal fire.",
				"Zuletzt über Funk im %s gehört, etwa %s Blöcke entfernt, bei %s, %s. Achte auf den Rauch eines Signalfeuers.",
				"Utoljára %s felől jelentkezett rádión, kb. %s blokkra, %s, %s közelében. Keresd a jelzőtűz füstjét.");
		add(rows, "camp.intersolarsystem.bearing.n",
				"north",
				"Norden",
				"észak");
		add(rows, "camp.intersolarsystem.bearing.ne",
				"north-east",
				"Nordosten",
				"északkelet");
		add(rows, "camp.intersolarsystem.bearing.e",
				"east",
				"Osten",
				"kelet");
		add(rows, "camp.intersolarsystem.bearing.se",
				"south-east",
				"Südosten",
				"délkelet");
		add(rows, "camp.intersolarsystem.bearing.s",
				"south",
				"Süden",
				"dél");
		add(rows, "camp.intersolarsystem.bearing.sw",
				"south-west",
				"Südwesten",
				"délnyugat");
		add(rows, "camp.intersolarsystem.bearing.w",
				"west",
				"Westen",
				"nyugat");
		add(rows, "camp.intersolarsystem.bearing.nw",
				"north-west",
				"Nordwesten",
				"északnyugat");
		add(rows, "camp.intersolarsystem.quest.culled",
				"%s: the job is done. Collect your pay at the board.",
				"%s: Auftrag erledigt. Hol dir den Lohn am Brett.",
				"%s: kész a feladat. A fizetséget a táblánál veheted fel.");
		add(rows, "camp.intersolarsystem.raid.start.hounds",
				"%s camp is under attack: a rot hound pack is at the fence!",
				"Lager %s wird angegriffen: ein Rudel Fäulnishunde am Zaun!",
				"A(z) %s tábort megtámadták: egy rothadt kutyafalka a kerítésnél!");
		add(rows, "camp.intersolarsystem.raid.start.crawlers",
				"%s camp is under attack: scrap crawlers are swarming the walls!",
				"Lager %s wird angegriffen: Schrottkrabbler an den Wänden!",
				"A(z) %s tábort megtámadták: roncsmászók özönlik el a falakat!");
		add(rows, "camp.intersolarsystem.raid.start.drones",
				"%s camp is under attack: sentry drones overhead!",
				"Lager %s wird angegriffen: Wachdrohnen über dem Lager!",
				"A(z) %s tábort megtámadták: őrdrónok a tábor felett!");
		add(rows, "camp.intersolarsystem.raid.held",
				"%s camp held. You took down %s of them; they will not forget it.",
				"Lager %s hat gehalten. Du hast %s erledigt; das vergessen sie nicht.",
				"A(z) %s tábor kitartott. %s támadót te intéztél el; ezt nem felejtik el.");
		add(rows, "camp.intersolarsystem.raid.lost",
				"%s camp has fallen silent. You took down %s of them.",
				"Lager %s ist verstummt. Du hast %s erledigt.",
				"A(z) %s tábor elcsendesedett. %s támadót te intéztél el.");
		add(rows, "camp.intersolarsystem.murder",
				"You killed one of %s camp's people. They saw it.",
				"Du hast jemanden aus Lager %s getötet. Sie haben es gesehen.",
				"Megölted a(z) %s tábor egyik lakóját. Látták.");
		add(rows, "radio.intersolarsystem.title",
				"Field radio · %s MHz",
				"Feldfunk · %s MHz",
				"Kézi rádió · %s MHz");
		add(rows, "radio.intersolarsystem.title_set",
				"Radio set · %s MHz",
				"Funkgerät · %s MHz",
				"Rádióállomás · %s MHz");
		add(rows, "radio.intersolarsystem.static",
				"Static",
				"Rauschen",
				"Sistergés");
		add(rows, "radio.intersolarsystem.static_line.0",
				"Only static. Somewhere under it, maybe, a voice.",
				"Nur Rauschen. Irgendwo darunter vielleicht eine Stimme.",
				"Csak sistergés. Alatta talán valahol egy hang.");
		add(rows, "radio.intersolarsystem.static_line.1",
				"A carrier wave, then nothing.",
				"Ein Träger, dann nichts.",
				"Egy vivőhullám, aztán semmi.");
		add(rows, "radio.intersolarsystem.static_line.2",
				"Hiss and crackle.",
				"Zischen und Knistern.",
				"Sziszegés, recsegés.");
		add(rows, "radio.intersolarsystem.static_line.3",
				"Dead air.",
				"Tote Luft.",
				"Halott csend.");
		add(rows, "radio.intersolarsystem.station.emergency",
				"91.4 · Aurora emergency broadcast",
				"91.4 · Aurora-Notsender",
				"91.4 · Aurora vészhelyzeti adás");
		add(rows, "radio.intersolarsystem.station.camp",
				"96.8 · Survivor band",
				"96.8 · Überlebendenfunk",
				"96.8 · Túlélők sávja");
		add(rows, "radio.intersolarsystem.station.weather",
				"99.9 · Automatic weather service",
				"99.9 · Automatischer Wetterdienst",
				"99.9 · Automata időjárás-szolgálat");
		add(rows, "radio.intersolarsystem.station.numbers",
				"103.3 · Numbers",
				"103.3 · Zahlen",
				"103.3 · Számok");
		add(rows, "radio.intersolarsystem.station.vael",
				"107.1 · Unknown beacon",
				"107.1 · Unbekanntes Leuchtfeuer",
				"107.1 · Ismeretlen jeladó");
		add(rows, "radio.intersolarsystem.fine_tune",
				"Almost: tune it finer.",
				"Fast: feiner einstellen.",
				"Majdnem: hangold finomabban.");
		add(rows, "radio.intersolarsystem.scan",
				"Scan ▶▶",
				"Suchlauf ▶▶",
				"Keresés ▶▶");
		add(rows, "radio.intersolarsystem.emergency.0",
				"\"This is the Aurora Consortium. Evacuation flights have ended. Remain where you are.\"",
				"„Hier spricht das Aurora-Konsortium. Die Evakuierungsflüge sind beendet. Bleiben Sie, wo Sie sind.\"",
				"„Itt az Aurora Konzorcium. Az evakuációs járatok véget értek. Maradjanak, ahol vannak.\"");
		add(rows, "radio.intersolarsystem.emergency.1",
				"\"Boil all water. Do not drink from the swamps. Do not eat what grows in ash.\"",
				"„Kochen Sie alles Wasser ab. Trinken Sie nicht aus den Sümpfen. Essen Sie nichts aus der Asche.\"",
				"„Minden vizet forraljanak fel. Ne igyanak a mocsarakból. Ne egyék meg, ami a hamuban nő.\"");
		add(rows, "radio.intersolarsystem.emergency.2",
				"\"Ashlung is not airborne between people. Repeat: not airborne.\" (It is.)",
				"„Die Aschenlunge wird nicht durch die Luft übertragen. Wiederhole: nicht.\" (Doch.)",
				"„A hamutüdő emberről emberre nem terjed levegőn át. Ismétlem: nem.\" (De igen.)");
		add(rows, "radio.intersolarsystem.emergency.3",
				"\"Karman spaceports are closed. Do not approach the launch sites. Defences are active.\"",
				"„Die Kármán-Raumhäfen sind geschlossen. Nähern Sie sich nicht den Startplätzen. Die Abwehr ist aktiv.\"",
				"„A Kármán-űrkikötők zárva. Ne közelítsék meg az indítóhelyeket. A védelem aktív.\"");
		add(rows, "radio.intersolarsystem.emergency.4",
				"\"Shelter during acid rain. A roof of any kind will do.\"",
				"„Bei saurem Regen Schutz suchen. Jedes Dach genügt.\"",
				"„Savas esőben húzódjanak fedél alá. Bármilyen tető megteszi.\"");
		add(rows, "radio.intersolarsystem.emergency.5",
				"\"Tranquility Base reports all well. The colonies thank you for your sacrifice.\"",
				"„Tranquility Base meldet: alles in Ordnung. Die Kolonien danken für Ihr Opfer.\"",
				"„A Tranquility bázis jelenti: minden rendben. A kolóniák köszönik az áldozatukat.\"");
		add(rows, "radio.intersolarsystem.emergency.6",
				"\"…the last ark lifted at 04:12. God keep the ones on the ground…\"",
				"„…die letzte Arche hob um 04:12 ab. Gott schütze die am Boden…\"",
				"„…az utolsó bárka 04:12-kor emelkedett fel. Isten óvja a földön maradottakat…\"");
		add(rows, "radio.intersolarsystem.emergency.7",
				"\"This message repeats. This message repeats. This message repeats.\"",
				"„Diese Nachricht wiederholt sich. Diese Nachricht wiederholt sich.\"",
				"„Ez az üzenet ismétlődik. Ez az üzenet ismétlődik. Ez az üzenet ismétlődik.\"");
		add(rows, "radio.intersolarsystem.camp.none",
				"Nobody answers on the survivor band. No camp within reach.",
				"Niemand antwortet. Kein Lager in Reichweite.",
				"Senki nem felel a túlélők sávján. Nincs tábor hatótávon belül.");
		add(rows, "radio.intersolarsystem.camp.call",
				"\"%s camp calling anyone out there: we are at %s, %s. Water, a fire, people.\"",
				"„Lager %s an alle da draußen: Wir sind bei %s, %s. Wasser, ein Feuer, Menschen.\"",
				"„Itt a(z) %s tábor, hív mindenkit, aki hall: a %s, %s koordinátán vagyunk. Víz, tűz, emberek.\"");
		add(rows, "radio.intersolarsystem.camp.need.0",
				"\"We need medicine. Antibiotics above all.\"",
				"„Wir brauchen Medizin. Vor allem Antibiotika.\"",
				"„Gyógyszer kell. Leginkább antibiotikum.\"");
		add(rows, "radio.intersolarsystem.camp.need.1",
				"\"Hounds at night. Come by day, and come armed.\"",
				"„Nachts Hunde. Komm bei Tag, und bewaffnet.\"",
				"„Éjjel kutyák. Nappal gyere, és fegyverrel.\"");
		add(rows, "radio.intersolarsystem.camp.need.2",
				"\"Our scout is overdue. If you find them…\"",
				"„Unser Späher ist überfällig. Wenn du ihn findest…\"",
				"„A felderítőnk késik. Ha megtalálod…\"");
		add(rows, "radio.intersolarsystem.camp.need.3",
				"\"We trade fair. Metal for water, circuits for medicine.\"",
				"„Wir handeln fair. Metall gegen Wasser, Platinen gegen Medizin.\"",
				"„Tisztességesen cserélünk. Fémet vízért, áramkört gyógyszerért.\"");
		add(rows, "radio.intersolarsystem.numbers.intro",
				"A flat voice, a chime, then: \"Group %s.\"",
				"Eine flache Stimme, ein Gong, dann: „Gruppe %s.\"",
				"Egy egyhangú hang, egy csengő, aztán: „%s. csoport.\"");
		add(rows, "radio.intersolarsystem.numbers.outro",
				"The chime again, and the same numbers from the start. (Two numbers: across and down the map.)",
				"Wieder der Gong, dieselben Zahlen von vorn. (Zwei Zahlen: quer und längs der Karte.)",
				"Újra a csengő, és elölről ugyanazok a számok. (Két szám: a térkép két tengelye.)");
		add(rows, "radio.intersolarsystem.numbers.done",
				"Only the chime now. Every group has been read out and found.",
				"Nur noch der Gong. Jede Gruppe wurde verlesen und gefunden.",
				"Már csak a csengő. Minden csoportot felolvastak, és meg is találták.");
		add(rows, "radio.intersolarsystem.vael.0",
				"⟟⌇⏃ ⋏⍜⍀ · ⏚⟒⏁⟒⍀ ⟟⋏ ⍀⏃⍀ · ⌇⟟⋏⟒⌰",
				"⟟⌇⏃ ⋏⍜⍀ · ⏚⟒⏁⟒⍀ ⟟⋏ ⍀⏃⍀ · ⌇⟟⋏⟒⌰",
				"⟟⌇⏃ ⋏⍜⍀ · ⏚⟒⏁⟒⍀ ⟟⋏ ⍀⏃⍀ · ⌇⟟⋏⟒⌰");
		add(rows, "radio.intersolarsystem.vael.1",
				"⍜⋔ ⌖⟟⏁⊑ · ⌰⏃ ⌇⍜⏁ ⏃⌇⟒ · ⟟⋏⊑⏃",
				"⍜⋔ ⌖⟟⏁⊑ · ⌰⏃ ⌇⍜⏁ ⏃⌇⟒ · ⟟⋏⊑⏃",
				"⍜⋔ ⌖⟟⏁⊑ · ⌰⏃ ⌇⍜⏁ ⏃⌇⟒ · ⟟⋏⊑⏃");
		add(rows, "radio.intersolarsystem.vael.2",
				"⏚⟒⏁⊑ ⍀⟟⋏ ⟒⌰⏃ · ⌇⊑⟟ ⌇⊑⟟ · ⍜⍀⏃⋏",
				"⏚⟒⏁⊑ ⍀⟟⋏ ⟒⌰⏃ · ⌇⊑⟟ ⌇⊑⟟ · ⍜⍀⏃⋏",
				"⏚⟒⏁⊑ ⍀⟟⋏ ⟒⌰⏃ · ⌇⊑⟟ ⌇⊑⟟ · ⍜⍀⏃⋏");
		add(rows, "radio.intersolarsystem.vael.3",
				"⎍⋔⏚⍀⏃ · ⍜⌇ ⏁⟒⌰ ⏃⋏⍀ · ⏁⟟⋔⟒ ⍜⌖",
				"⎍⋔⏚⍀⏃ · ⍜⌇ ⏁⟒⌰ ⏃⋏⍀ · ⏁⟟⋔⟒ ⍜⌖",
				"⎍⋔⏚⍀⏃ · ⍜⌇ ⏁⟒⌰ ⏃⋏⍀ · ⏁⟟⋔⟒ ⍜⌖");
		add(rows, "radio.intersolarsystem.vael.4",
				"A long tone, falling, like something very large breathing out.",
				"Ein langer, fallender Ton, wie etwas sehr Großes, das ausatmet.",
				"Hosszú, ereszkedő hang, mintha valami nagyon nagy kifújná a levegőt.");
		add(rows, "block.intersolarsystem.habitat_panel",
				"Habitat Hull Panel",
				"Habitat-Hüllenplatte",
				"Lakómodul-panel");
		add(rows, "block.intersolarsystem.habitat_window",
				"Habitat Window",
				"Habitat-Fenster",
				"Lakómodul-ablak");
		add(rows, "block.intersolarsystem.habitat_light",
				"Habitat Light Panel",
				"Habitat-Lichtpaneel",
				"Lakómodul-fénypanel");
		add(rows, "block.intersolarsystem.power_port",
				"Power Port",
				"Stromdurchführung",
				"Áramátvezető");
		add(rows, "block.intersolarsystem.airlock_hatch",
				"Airlock Hatch",
				"Schleusenluke",
				"Zsilipajtó");
		add(rows, "block.intersolarsystem.oxygen_generator",
				"Oxygen Generator",
				"Sauerstoffgenerator",
				"Oxigéngenerátor");
		add(rows, "block.intersolarsystem.hydroponic_tray",
				"Hydroponic Tray",
				"Hydrokultur-Wanne",
				"Hidropónikus tálca");
		add(rows, "item.intersolarsystem.habitat_kit",
				"Habitat Module Kit",
				"Habitat-Modulbausatz",
				"Lakómodul-készlet");
		add(rows, "item.intersolarsystem.greenhouse_kit",
				"Greenhouse Module Kit",
				"Gewächshausmodul-Bausatz",
				"Üvegházmodul-készlet");
		add(rows, "item.intersolarsystem.airlock_kit",
				"Airlock Kit",
				"Schleusenbausatz",
				"Zsilipkészlet");
		add(rows, "item.intersolarsystem.habitat_kit.desc",
				"Use on flat ground: a 7×5×7 habitat behind an airlock unfolds in front of you, with an oxygen generator and a power port.",
				"Auf ebenem Boden benutzen: Vor dir entfaltet sich ein 7×5×7-Habitat hinter einer Schleuse, mit Sauerstoffgenerator und Stromdurchführung.",
				"Sík talajon használd: előtted kinyílik egy 7×5×7-es lakómodul zsilippel, oxigéngenerátorral és áramátvezetővel.");
		add(rows, "item.intersolarsystem.greenhouse_kit.desc",
				"Use on flat ground: a glass module with eight wired hydroponic trays and a hatch. Set it against a habitat and open a doorway.",
				"Auf ebenem Boden benutzen: ein Glasmodul mit acht verkabelten Hydrokultur-Wannen und einer Luke. An ein Habitat setzen und einen Durchgang öffnen.",
				"Sík talajon használd: üvegmodul nyolc bekábelezett hidropónikus tálcával és egy ajtóval. Tedd egy lakómodul mellé, és nyiss átjárót.");
		add(rows, "item.intersolarsystem.airlock_kit.desc",
				"Use on flat ground: a one-person airlock with a hatch at each end, for walls of your own.",
				"Auf ebenem Boden benutzen: eine Ein-Personen-Schleuse mit einer Luke an jedem Ende, für eigene Wände.",
				"Sík talajon használd: egyszemélyes zsilip két ajtóval, saját falakhoz.");
		add(rows, "tooltip.intersolarsystem.habitat_panel",
				"Any full block keeps the air in; these are made for it. Doors, slabs and panes let it out.",
				"Jeder volle Block hält die Luft; diese sind dafür gemacht. Türen, Stufen und Scheiben lassen sie entweichen.",
				"Minden teljes blokk bent tartja a levegőt; ez erre készült. Ajtón, lapon, üvegtáblán kiszökik.");
		add(rows, "tooltip.intersolarsystem.habitat_window",
				"Airtight glass.",
				"Luftdichtes Glas.",
				"Légmentesen záró üveg.");
		add(rows, "tooltip.intersolarsystem.power_port",
				"Carries a power line through a wall without letting the air out.",
				"Führt eine Stromleitung durch die Wand, ohne Luft entweichen zu lassen.",
				"Áramvezetéket visz át a falon a levegő elszökése nélkül.");
		add(rows, "tooltip.intersolarsystem.airlock_hatch",
				"Right click to open; it shuts by itself. Stack two for a doorway; two doors with a chamber between make an airlock.",
				"Rechtsklick öffnet; sie schließt von selbst. Zwei übereinander ergeben einen Durchgang; zwei Türen mit Kammer dazwischen eine Schleuse.",
				"Jobb klikk nyitja, magától csukódik. Kettőt egymásra rakva ajtó lesz belőle; két ajtó, köztük egy kamra: zsilip.");
		add(rows, "tooltip.intersolarsystem.oxygen_generator",
				"Splits water and ice into oxygen for the sealed room it stands in. Needs 3 kW while it works.",
				"Spaltet Wasser und Eis zu Sauerstoff für den dichten Raum, in dem er steht. Braucht 3 kW im Betrieb.",
				"Vízből és jégből oxigént bont a zárt helyiségnek, amelyben áll. Működés közben 3 kW kell neki.");
		add(rows, "tooltip.intersolarsystem.hydroponic_tray",
				"Plant seeds in it. Powered and under pressure crops grow fast and give oxygen; in a vacuum they die.",
				"Säe hinein. Mit Strom und Druck wächst es schnell und gibt Sauerstoff; im Vakuum stirbt es.",
				"Ültess bele. Árammal és nyomás alatt gyorsan nő és oxigént ad; vákuumban elpusztul.");
		add(rows, "tooltip.intersolarsystem.rtg",
				"1.5 kW day and night, anywhere. Do not stand next to it for long.",
				"1,5 kW Tag und Nacht, überall. Nicht lange daneben stehen.",
				"1,5 kW éjjel-nappal, bárhol. Ne állj sokáig mellette.");
		add(rows, "habitat.intersolarsystem.breach",
				"HULL BREACH! The air is escaping near %s, %s, %s.",
				"HÜLLENBRUCH! Die Luft entweicht bei %s, %s, %s.",
				"SÉRÜLT A BURKOLAT! A levegő itt szökik: %s, %s, %s.");
		add(rows, "habitat.intersolarsystem.entered",
				"Pressurised habitat (%s%%): you can breathe without the helmet.",
				"Druckhabitat (%s %%): Atmen ohne Helm möglich.",
				"Nyomás alatti lakótér (%s%%): sisak nélkül is lélegezhetsz.");
		add(rows, "habitat.intersolarsystem.left",
				"Leaving the pressurised area.",
				"Du verlässt den Druckbereich.",
				"Elhagyod a nyomás alatti teret.");
		add(rows, "habitat.intersolarsystem.water_full",
				"The water tank is full.",
				"Der Wassertank ist voll.",
				"A víztartály tele van.");
		add(rows, "habitat.intersolarsystem.water_added",
				"+%s water (%s / %s).",
				"+%s Wasser (%s / %s).",
				"+%s víz (%s / %s).");
		add(rows, "habitat.intersolarsystem.panel.starting",
				"Measuring the room…",
				"Raum wird vermessen…",
				"A helyiség felmérése…");
		add(rows, "habitat.intersolarsystem.panel.outside_air",
				"The air outside is breathable here: the generator only filters it.",
				"Die Außenluft ist hier atembar: der Generator filtert sie nur.",
				"Itt a külső levegő belélegezhető: a generátor csak szűri.");
		add(rows, "habitat.intersolarsystem.panel.sealed",
				"Sealed room: %s m³",
				"Dichter Raum: %s m³",
				"Zárt helyiség: %s m³");
		add(rows, "habitat.intersolarsystem.panel.open",
				"NOT SEALED: the air escapes (%s+ m³ reached)",
				"NICHT DICHT: die Luft entweicht (%s+ m³ erreicht)",
				"NEM ZÁRT: a levegő kiszökik (%s+ m³ elérve)");
		add(rows, "habitat.intersolarsystem.panel.leak",
				"Leak near %s, %s, %s",
				"Leck bei %s, %s, %s",
				"Szivárgás itt: %s, %s, %s");
		add(rows, "habitat.intersolarsystem.panel.pressure",
				"Pressure: %s%%",
				"Druck: %s %%",
				"Nyomás: %s%%");
		add(rows, "habitat.intersolarsystem.panel.water",
				"Water: %s / %s",
				"Wasser: %s / %s",
				"Víz: %s / %s");
		add(rows, "habitat.intersolarsystem.panel.power",
				"Power: %s%% (grid %s kW, needs %s kW)",
				"Strom: %s %% (Netz %s kW, braucht %s kW)",
				"Áram: %s%% (hálózat %s kW, igény %s kW)");
		add(rows, "habitat.intersolarsystem.panel.life",
				"People inside: %s · growing crops: %s",
				"Leute drin: %s · wachsende Pflanzen: %s",
				"Bent tartózkodók: %s · növekvő növények: %s");
		add(rows, "habitat.intersolarsystem.panel.use",
				"Air use: %s m³/s · water lasts about %s min",
				"Luftverbrauch: %s m³/s · Wasser reicht etwa %s min",
				"Levegőfogyasztás: %s m³/s · a víz kb. %s percig tart");
		add(rows, "habitat.intersolarsystem.panel.no_water",
				"No water: feed it ice or water canisters.",
				"Kein Wasser: gib Eis oder Wasserkanister hinein.",
				"Nincs víz: adj neki jeget vagy vizeskannát.");
		add(rows, "habitat.intersolarsystem.panel.no_power",
				"No power: connect it to solar panels, an RTG, batteries or a generator.",
				"Kein Strom: an Solarpaneele, einen RTG, Akkus oder einen Generator anschließen.",
				"Nincs áram: köss rá napelemet, RTG-t, akkubankot vagy generátort.");
		add(rows, "habitat.intersolarsystem.panel.hint",
				"Any full block seals; doors, slabs, panes and cables do not. Bring power in through a power port.",
				"Jeder volle Block dichtet; Türen, Stufen, Scheiben und Kabel nicht. Strom über eine Stromdurchführung hineinführen.",
				"Minden teljes blokk zár; ajtó, lap, üvegtábla és kábel nem. Az áramot áramátvezetőn át vezesd be.");
		add(rows, "habitat.intersolarsystem.kit.ground",
				"Use it on the ground.",
				"Auf dem Boden benutzen.",
				"A talajon használd.");
		add(rows, "habitat.intersolarsystem.kit.blocked",
				"Not enough room: %s blocks in the way.",
				"Nicht genug Platz: %s Blöcke im Weg.",
				"Nincs elég hely: %s blokk útban van.");
		add(rows, "habitat.intersolarsystem.kit.uneven",
				"The ground is too uneven here.",
				"Der Boden ist hier zu uneben.",
				"Itt túl egyenetlen a talaj.");
		add(rows, "habitat.intersolarsystem.kit.deployed.habitat",
				"Habitat deployed. Power it through the port, feed the generator water or ice, and shut the hatches.",
				"Habitat aufgebaut. Strom über die Durchführung, Wasser oder Eis in den Generator, Luken schließen.",
				"A lakómodul kinyílt. Adj áramot az átvezetőn át, tölts vizet vagy jeget a generátorba, és zárd be az ajtókat.");
		add(rows, "habitat.intersolarsystem.kit.deployed.greenhouse",
				"Greenhouse deployed. Power the trays through the port and give it air.",
				"Gewächshaus aufgebaut. Strom für die Wannen über die Durchführung, und Luft hinein.",
				"Az üvegház kinyílt. Adj áramot a tálcáknak az átvezetőn át, és adj neki levegőt.");
		add(rows, "habitat.intersolarsystem.kit.deployed.airlock",
				"Airlock deployed.",
				"Schleuse aufgebaut.",
				"A zsilip kinyílt.");
		add(rows, "rover.intersolarsystem.charger.no_power",
				"The charging station has no power: connect it to a grid (cable, solar panels, an RTG, batteries).",
				"Die Ladestation hat keinen Strom: an ein Netz anschließen (Kabel, Solarpaneele, RTG, Akkus).",
				"A töltőállomásnak nincs áram: köss rá hálózatot (kábel, napelem, RTG, akkubank).");
		add(rows, "body.intersolarsystem.source.rtg",
				"RTG",
				"RTG",
				"RTG");
		add(rows, "vael.intersolarsystem.word.sha",
				"welcome",
				"willkommen",
				"üdv");
		add(rows, "vael.intersolarsystem.word.ren",
				"you",
				"du",
				"te");
		add(rows, "vael.intersolarsystem.word.ith",
				"I",
				"ich",
				"én");
		add(rows, "vael.intersolarsystem.word.ka",
				"yes",
				"ja",
				"igen");
		add(rows, "vael.intersolarsystem.word.nu",
				"no",
				"nein",
				"nem");
		add(rows, "vael.intersolarsystem.word.tal",
				"trade",
				"Handel",
				"csere");
		add(rows, "vael.intersolarsystem.word.chi",
				"chip",
				"Chip",
				"zseton");
		add(rows, "vael.intersolarsystem.word.ama",
				"water",
				"Wasser",
				"víz");
		add(rows, "vael.intersolarsystem.word.lu",
				"light",
				"Licht",
				"fény");
		add(rows, "vael.intersolarsystem.word.ves",
				"thanks",
				"Dank",
				"köszönet");
		add(rows, "vael.intersolarsystem.word.om",
				"good",
				"gut",
				"jó");
		add(rows, "vael.intersolarsystem.word.dal",
				"go",
				"geh",
				"menj");
		add(rows, "vael.intersolarsystem.word.sel",
				"see",
				"sehen",
				"lát");
		add(rows, "vael.intersolarsystem.word.mar",
				"star",
				"Stern",
				"csillag");
		add(rows, "vael.intersolarsystem.word.vael",
				"Vael",
				"Vael",
				"vael");
		add(rows, "vael.intersolarsystem.word.halo",
				"Halo (home)",
				"Halo (Heim)",
				"Halo (otthon)");
		add(rows, "vael.intersolarsystem.word.umbra",
				"shadow",
				"Schatten",
				"árnyék");
		add(rows, "vael.intersolarsystem.word.kesh",
				"food",
				"Speise",
				"étel");
		add(rows, "vael.intersolarsystem.word.tor",
				"tower",
				"Turm",
				"torony");
		add(rows, "vael.intersolarsystem.word.ora",
				"sky",
				"Himmel",
				"ég");
		add(rows, "vael.intersolarsystem.word.vel",
				"ship",
				"Schiff",
				"hajó");
		add(rows, "vael.intersolarsystem.word.seth",
				"rest",
				"Ruhe",
				"pihenés");
		add(rows, "vael.intersolarsystem.word.kai",
				"quick",
				"schnell",
				"gyors");
		add(rows, "vael.intersolarsystem.word.dun",
				"slow",
				"langsam",
				"lassú");
		add(rows, "vael.intersolarsystem.word.ulm",
				"old",
				"alt",
				"régi");
		add(rows, "vael.intersolarsystem.word.nev",
				"new",
				"neu",
				"új");
		add(rows, "vael.intersolarsystem.word.mir",
				"watch",
				"wachen",
				"figyel");
		add(rows, "vael.intersolarsystem.word.tash",
				"work",
				"Arbeit",
				"munka");
		add(rows, "vael.intersolarsystem.word.rhe",
				"fall",
				"fallen",
				"zuhan");
		add(rows, "vael.intersolarsystem.word.ekh",
				"here",
				"hier",
				"itt");
		add(rows, "vael.intersolarsystem.word.senn",
				"guest",
				"Gast",
				"vendég");
		add(rows, "vael.intersolarsystem.word.ithra",
				"memory",
				"Erinnerung",
				"emlék");
		add(rows, "vael.intersolarsystem.word.korre",
				"data",
				"Daten",
				"adat");
		add(rows, "vael.intersolarsystem.word.hask",
				"machine",
				"Maschine",
				"gép");
		add(rows, "vael.intersolarsystem.word.voll",
				"gravity",
				"Schwerkraft",
				"gravitáció");
		add(rows, "vael.intersolarsystem.word.eth",
				"time",
				"Zeit",
				"idő");
		add(rows, "vael.intersolarsystem.word.lir",
				"song",
				"Lied",
				"dal");
		add(rows, "vael.intersolarsystem.word.ombrel",
				"collector",
				"Kollektor",
				"kollektor");
		add(rows, "vael.intersolarsystem.word.tess",
				"lost",
				"verloren",
				"elveszett");
		add(rows, "vael.intersolarsystem.word.zhar",
				"danger",
				"Gefahr",
				"veszély");
		add(rows, "vael.intersolarsystem.word.kael",
				"path",
				"Pfad",
				"ösvény");
		add(rows, "vael.intersolarsystem.word.veyl",
				"horizon",
				"Horizont",
				"horizont");
		add(rows, "vael.intersolarsystem.word.dren",
				"debt",
				"Schuld",
				"adósság");
		add(rows, "vael.intersolarsystem.word.sor",
				"far",
				"fern",
				"messze");
		add(rows, "vael.intersolarsystem.word.nim",
				"small",
				"klein",
				"kicsi");
		add(rows, "vael.intersolarsystem.word.naeth",
				"friend",
				"Freund",
				"barát");
		add(rows, "vael.intersolarsystem.word.shael",
				"trust",
				"Vertrauen",
				"bizalom");
		add(rows, "vael.intersolarsystem.word.vorrin",
				"council",
				"Rat",
				"tanács");
		add(rows, "vael.intersolarsystem.word.astre",
				"oath",
				"Eid",
				"eskü");
		add(rows, "vael.intersolarsystem.word.qin",
				"silence",
				"Stille",
				"csend");
		add(rows, "vael.intersolarsystem.word.maru",
				"grief",
				"Trauer",
				"gyász");
		add(rows, "vael.intersolarsystem.word.holl",
				"whole",
				"ganz",
				"egész");
		add(rows, "vael.intersolarsystem.word.dyss",
				"break",
				"brechen",
				"tör");
		add(rows, "vael.intersolarsystem.word.ilun",
				"gift",
				"Geschenk",
				"ajándék");
		add(rows, "vael.intersolarsystem.word.keth",
				"thief",
				"Dieb",
				"tolvaj");
		add(rows, "vael.intersolarsystem.word.vael_shi",
				"kin",
				"Verwandte",
				"rokon");
		add(rows, "vael.intersolarsystem.word.oruun",
				"beyond",
				"jenseits",
				"túl");
		add(rows, "vael.intersolarsystem.word.seyr",
				"forgiveness",
				"Vergebung",
				"megbocsátás");
		add(rows, "vael.intersolarsystem.word.threnn",
				"forever",
				"für immer",
				"örökké");
		add(rows, "vael.intersolarsystem.word.ithrael",
				"remembering together",
				"gemeinsames Erinnern",
				"közös emlékezés");
		add(rows, "vael.intersolarsystem.word.anhel",
				"soul",
				"Seele",
				"lélek");
		add(rows, "vael.intersolarsystem.phrase.greet.0",
				"Be welcome, stranger.",
				"Sei willkommen, Fremder.",
				"Légy üdvözölve, idegen.");
		add(rows, "vael.intersolarsystem.phrase.greet.1",
				"Welcome, traveller; thank you for walking the Halo.",
				"Willkommen, Reisender; danke, dass du den Halo betrittst.",
				"Üdv, utazó; köszönjük, hogy a Halón jársz.");
		add(rows, "vael.intersolarsystem.phrase.greet.2",
				"Welcome, guest. May the Halo be good to you.",
				"Willkommen, Gast. Möge der Halo gut zu dir sein.",
				"Üdv, vendég. Legyen jó hozzád a Halo.");
		add(rows, "vael.intersolarsystem.phrase.greet.3",
				"Welcome, friend. Light on your path.",
				"Willkommen, Freund. Licht auf deinem Pfad.",
				"Üdv, barátom. Fény az utadra.");
		add(rows, "vael.intersolarsystem.phrase.greet.4",
				"Welcome home, kin. We remember together, and are whole.",
				"Willkommen daheim, Verwandter. Wir erinnern uns gemeinsam und sind ganz.",
				"Isten hozott itthon, rokon. Együtt emlékezünk, és egészek vagyunk.");
		add(rows, "vael.intersolarsystem.phrase.hostile.0",
				"No trade, thief. Go.",
				"Kein Handel, Dieb. Geh.",
				"Nincs csere, tolvaj. Menj.");
		add(rows, "vael.intersolarsystem.phrase.hostile.1",
				"You are a danger; you break the Halo.",
				"Du bist eine Gefahr; du zerbrichst den Halo.",
				"Veszély vagy; összetöröd a Halót.");
		add(rows, "vael.intersolarsystem.phrase.role.provisioner",
				"Good food, bright water! Come and trade.",
				"Gute Speise, helles Wasser! Komm und handle.",
				"Jó étel, tiszta víz! Gyere, cseréljünk.");
		add(rows, "vael.intersolarsystem.phrase.role.artificer",
				"Machines and gravity-work, for chips.",
				"Maschinen und Schwerkraftarbeit, für Chips.",
				"Gépek és gravitációs munka, zsetonért.");
		add(rows, "vael.intersolarsystem.phrase.role.archivist",
				"Data and memory: come and see.",
				"Daten und Erinnerung: komm und sieh.",
				"Adat és emlék: gyere, nézd meg.");
		add(rows, "vael.intersolarsystem.phrase.role.builder",
				"New towers; good work.",
				"Neue Türme; gute Arbeit.",
				"Új tornyok; jó munka.");
		add(rows, "vael.intersolarsystem.phrase.role.concierge",
				"Rest on the Halo, guest.",
				"Ruhe auf dem Halo, Gast.",
				"Pihenj a Halón, vendég.");
		add(rows, "vael.intersolarsystem.phrase.role.warden",
				"Thief: you do not walk here.",
				"Dieb: hier gehst du nicht.",
				"Tolvaj: itt nem jársz.");
		add(rows, "vael.intersolarsystem.phrase.ambient.0",
				"The shadow watches; time runs slow.",
				"Der Schatten wacht; die Zeit läuft langsam.",
				"Az árnyék figyel; az idő lassan telik.");
		add(rows, "vael.intersolarsystem.phrase.ambient.1",
				"Stars fall; the shadow feeds.",
				"Sterne fallen; der Schatten frisst.",
				"Csillagok zuhannak; az árnyék táplálkozik.");
		add(rows, "vael.intersolarsystem.phrase.ambient.2",
				"An old ship is lost, far away.",
				"Ein altes Schiff ist verloren, weit fort.",
				"Egy régi hajó elveszett, messze.");
		add(rows, "vael.intersolarsystem.phrase.ambient.3",
				"The collector works; gravity is danger.",
				"Der Kollektor arbeitet; Schwerkraft ist Gefahr.",
				"A kollektor dolgozik; a gravitáció veszély.");
		add(rows, "vael.intersolarsystem.phrase.ambient.4",
				"A song of light across the sky.",
				"Ein Lied aus Licht am Himmel.",
				"Fénydal az égen.");
		add(rows, "vael.intersolarsystem.phrase.ambient.5",
				"Here time is slow; far away it is quick.",
				"Hier ist die Zeit langsam; in der Ferne schnell.",
				"Itt lassú az idő; messze gyors.");
		add(rows, "vael.intersolarsystem.phrase.ambient.6",
				"Little Vael watch the horizon.",
				"Kleine Vael beobachten den Horizont.",
				"A kis vaelek a horizontot figyelik.");
		add(rows, "vael.intersolarsystem.phrase.ambient.7",
				"Grief and silence for the lost ship.",
				"Trauer und Stille für das verlorene Schiff.",
				"Gyász és csend az elveszett hajóért.");
		add(rows, "vael.intersolarsystem.phrase.ambient.8",
				"Trust, yes: a good friend.",
				"Vertrauen, ja: ein guter Freund.",
				"Bizalom, igen: jó barát.");
		add(rows, "vael.intersolarsystem.phrase.ambient.9",
				"The soul goes beyond the horizon.",
				"Die Seele geht über den Horizont hinaus.",
				"A lélek túljut a horizonton.");
		add(rows, "vael.intersolarsystem.phrase.thanks",
				"Thank you; you are good.",
				"Danke; du bist gut.",
				"Köszönjük; jó vagy.");
		add(rows, "vael.intersolarsystem.phrase.gift.great",
				"Thank you: a good gift, friend.",
				"Danke: ein gutes Geschenk, Freund.",
				"Köszönöm: jó ajándék, barátom.");
		add(rows, "vael.intersolarsystem.phrase.gift.ok",
				"Thanks for the gift.",
				"Danke für das Geschenk.",
				"Köszönöm az ajándékot.");
		add(rows, "vael.intersolarsystem.phrase.gift.none",
				"That is no gift.",
				"Das ist kein Geschenk.",
				"Ez nem ajándék.");
		add(rows, "vael.intersolarsystem.phrase.gift.enough",
				"Thank you. Quiet now; rest.",
				"Danke. Nun still; ruhe.",
				"Köszönöm. Most csendben; pihenj.");
		add(rows, "vael.intersolarsystem.phrase.request.done",
				"Thank you; good work.",
				"Danke; gute Arbeit.",
				"Köszönjük; jó munka.");
		add(rows, "vael.intersolarsystem.phrase.penance",
				"You are forgiven; the debt is paid in full.",
				"Dir ist vergeben; die Schuld ist ganz beglichen.",
				"Megbocsáttatott; az adósság teljesen lerótt.");
		add(rows, "vael.intersolarsystem.phrase.council",
				"The Council swears: you are kin, forever.",
				"Der Rat schwört: du bist Verwandter, für immer.",
				"A Tanács esküszik: rokon vagy, örökké.");
		add(rows, "vael.intersolarsystem.phrase.farewell",
				"Go in light.",
				"Geh im Licht.",
				"Járj fényben.");
		add(rows, "vael.intersolarsystem.phrase.lesson",
				"I will show you the words.",
				"Ich zeige dir die Worte.",
				"Megmutatom neked a szavakat.");
		add(rows, "vael.intersolarsystem.phrase.task.cores",
				"Data lost: ships fell far out.",
				"Daten verloren: Schiffe fielen weit draußen.",
				"Elveszett adat: hajók zuhantak le messze kint.");
		add(rows, "vael.intersolarsystem.phrase.task.collector",
				"The collector is broken; work with us.",
				"Der Kollektor ist kaputt; arbeite mit uns.",
				"A kollektor elromlott; dolgozz velünk.");
		add(rows, "vael.intersolarsystem.phrase.task.ship",
				"The old ship is lost; its memory holds the data.",
				"Das alte Schiff ist verloren; sein Gedächtnis birgt die Daten.",
				"A régi hajó elveszett; az emlékezete őrzi az adatot.");
		add(rows, "vael.intersolarsystem.phrase.task.council",
				"The Council sees you.",
				"Der Rat sieht dich.",
				"A Tanács lát téged.");
		add(rows, "vael.intersolarsystem.tier.outcast",
				"Outcast",
				"Verstoßener",
				"Kitaszított");
		add(rows, "vael.intersolarsystem.tier.stranger",
				"Stranger",
				"Fremder",
				"Idegen");
		add(rows, "vael.intersolarsystem.tier.visitor",
				"Visitor",
				"Besucher",
				"Látogató");
		add(rows, "vael.intersolarsystem.tier.guest",
				"Guest",
				"Gast",
				"Vendég");
		add(rows, "vael.intersolarsystem.tier.friend",
				"Friend",
				"Freund",
				"Barát");
		add(rows, "vael.intersolarsystem.tier.kin",
				"Kin (Vael'shi)",
				"Verwandter (Vael'shi)",
				"Rokon (Vael'shi)");
		add(rows, "vael.intersolarsystem.tier.up",
				"The Vael now count you a %s.",
				"Die Vael zählen dich nun als %s.",
				"A vaelek mostantól így tekintenek rád: %s.");
		add(rows, "vael.intersolarsystem.tier.down",
				"The Vael think less of you: %s.",
				"Die Vael halten weniger von dir: %s.",
				"A vaelek rosszabb véleménnyel vannak rólad: %s.");
		add(rows, "vael.intersolarsystem.tongue.clearer",
				"Their words come clearer to you now.",
				"Ihre Worte werden dir nun klarer.",
				"A szavaik most érthetőbbé válnak számodra.");
		add(rows, "vael.intersolarsystem.tongue.learnt",
				"You have learnt a Vael word: %s (%s) = %s",
				"Du hast ein Vael-Wort gelernt: %s (%s) = %s",
				"Megtanultál egy vael szót: %s (%s) = %s");
		add(rows, "vael.intersolarsystem.tongue.summary",
				"You can read %s of %s words (%s learnt by ear or lesson)",
				"Du verstehst %s von %s Wörtern (%s durch Zuhören oder Unterricht gelernt)",
				"%s szót értesz a %s-ból (%s-at hallásból vagy leckéből tanultál)");
		add(rows, "vael.intersolarsystem.standing.change",
				"Vael standing %s (%s)",
				"Ansehen bei den Vael %s (%s)",
				"Vael-hírnév %s (%s)");
		add(rows, "vael.intersolarsystem.standing.trade",
				"Vael standing +1 (trades today %s/%s)",
				"Ansehen bei den Vael +1 (Handel heute %s/%s)",
				"Vael-hírnév +1 (mai cserék %s/%s)");
		add(rows, "vael.intersolarsystem.standing",
				"%s · standing %s, next tier at %s",
				"%s · Ansehen %s, nächste Stufe bei %s",
				"%s · hírnév %s, következő szint %s-nál");
		add(rows, "vael.intersolarsystem.standing.top",
				"%s · standing %s",
				"%s · Ansehen %s",
				"%s · hírnév %s");
		add(rows, "vael.intersolarsystem.standing.bar",
				"Standing %s / %s",
				"Ansehen %s / %s",
				"Hírnév %s / %s");
		add(rows, "vael.intersolarsystem.reason.killed",
				"you killed one of them",
				"du hast einen von ihnen getötet",
				"megöltél egyet közülük");
		add(rows, "vael.intersolarsystem.reason.struck",
				"you struck one of them",
				"du hast einen von ihnen geschlagen",
				"megütöttél egyet közülük");
		add(rows, "vael.intersolarsystem.reason.theft",
				"they saw you steal from the Halo",
				"sie haben gesehen, wie du vom Halo stiehlst",
				"látták, ahogy a Halóról lopsz");
		add(rows, "vael.intersolarsystem.reason.gift",
				"a gift",
				"ein Geschenk",
				"ajándék");
		add(rows, "vael.intersolarsystem.reason.request",
				"a request done",
				"eine erfüllte Bitte",
				"teljesített kérés");
		add(rows, "vael.intersolarsystem.reason.task",
				"a task for the Halo",
				"eine Aufgabe für den Halo",
				"feladat a Halóért");
		add(rows, "vael.intersolarsystem.reason.greeting",
				"you greeted them in their tongue",
				"du hast sie in ihrer Sprache gegrüßt",
				"a saját nyelvükön köszöntél nekik");
		add(rows, "vael.intersolarsystem.distrusted",
				"They do not trust you: the prices are steep.",
				"Sie trauen dir nicht: die Preise sind hoch.",
				"Nem bíznak benned: az árak borsosak.");
		add(rows, "vael.intersolarsystem.today",
				"Today: trades %s/%s, gifts %s/%s standing",
				"Heute: Handel %s/%s, Geschenke %s/%s Ansehen",
				"Ma: cserék %s/%s, ajándékok %s/%s hírnév");
		add(rows, "vael.intersolarsystem.prices",
				"Prices for you: %s%%",
				"Preise für dich: %s%%",
				"Árak számodra: %s%%");
		add(rows, "vael.intersolarsystem.unlock.visitor",
				"At Visitor (20): the plainest words, the habitat key, lessons, the first task.",
				"Als Besucher (20): die einfachsten Wörter, der Habitatschlüssel, Unterricht, die erste Aufgabe.",
				"Látogatóként (20): a legegyszerűbb szavak, a lakókulcs, leckék, az első feladat.");
		add(rows, "vael.intersolarsystem.unlock.guest",
				"At Guest (60): most of their words, -10%% prices, gravity soles, the Vael weave, the singularity lens.",
				"Als Gast (60): die meisten Wörter, -10%% Preise, Gravitationssohlen, das Vael-Gewebe, die Singularitätslinse.",
				"Vendégként (60): a szavak nagy része, -10%% ár, gravitációs talp, vael szövet, szingularitáslencse.");
		add(rows, "vael.intersolarsystem.unlock.friend",
				"At Friend (140): nearly all their words, -20%% prices, the gravity lifter, the singularity cell.",
				"Als Freund (140): fast alle Wörter, -20%% Preise, der Gravitationsheber, die Singularitätszelle.",
				"Barátként (140): szinte minden szó, -20%% ár, gravitációs emelő, szingularitáscella.");
		add(rows, "vael.intersolarsystem.unlock.kin",
				"Kin: the lost ship's recorder home, 260 standing and the Council's oath. All their words, -30%% prices, a penthouse.",
				"Verwandter: der Flugschreiber heim, 260 Ansehen und der Eid des Rates. Alle Wörter, -30%% Preise, ein Penthouse.",
				"Rokon: a repülésrögzítő haza, 260 hírnév és a Tanács esküje. Minden szó, -30%% ár, penthouse.");
		add(rows, "vael.intersolarsystem.button.trade",
				"Trade",
				"Handel",
				"Csere");
		add(rows, "vael.intersolarsystem.button.talk",
				"Talk",
				"Reden",
				"Beszéd");
		add(rows, "vael.intersolarsystem.button.gift",
				"Gift",
				"Geschenk",
				"Ajándék");
		add(rows, "vael.intersolarsystem.button.tasks",
				"Tasks",
				"Aufgaben",
				"Teendők");
		add(rows, "vael.intersolarsystem.button.back",
				"Back",
				"Zurück",
				"Vissza");
		add(rows, "vael.intersolarsystem.button.penance_chips",
				"Penance: chips",
				"Buße: Chips",
				"Vezeklés: zseton");
		add(rows, "vael.intersolarsystem.button.penance_goods",
				"Penance: goods",
				"Buße: Waren",
				"Vezeklés: áru");
		add(rows, "vael.intersolarsystem.button.greet",
				"Greet them",
				"Grüßen",
				"Köszönj");
		add(rows, "vael.intersolarsystem.button.lesson",
				"Lesson (%s)",
				"Unterricht (%s)",
				"Lecke (%s)");
		add(rows, "vael.intersolarsystem.button.primer",
				"Primer",
				"Fibel",
				"Szótár");
		add(rows, "vael.intersolarsystem.button.gift_more",
				"Again",
				"Noch eins",
				"Még egy");
		add(rows, "vael.intersolarsystem.button.deliver",
				"Deliver",
				"Abgeben",
				"Átadás");
		add(rows, "vael.intersolarsystem.button.accept",
				"Accept",
				"Annehmen",
				"Vállalom");
		add(rows, "vael.intersolarsystem.button.hand_cores",
				"Give cores",
				"Kerne geben",
				"Magok átadása");
		add(rows, "vael.intersolarsystem.button.directions",
				"Where?",
				"Wo?",
				"Hol?");
		add(rows, "vael.intersolarsystem.button.hand_parts",
				"Give parts",
				"Teile geben",
				"Alkatrészek");
		add(rows, "vael.intersolarsystem.button.hand_recorder",
				"Give recorder",
				"Schreiber geben",
				"Rögzítő átadása");
		add(rows, "vael.intersolarsystem.button.council",
				"The Council",
				"Der Rat",
				"A Tanács");
		add(rows, "vael.intersolarsystem.outcast",
				"You are cast out. No Vael will trade with you, and the wardens are looking for you.",
				"Du bist verstoßen. Kein Vael handelt mit dir, und die Wächter suchen dich.",
				"Kitaszított vagy. Egy vael sem kereskedik veled, és az őrök keresnek.");
		add(rows, "vael.intersolarsystem.penance.what",
				"Penance: %s graviton chips, or %s flare shards and %s cryo pearls.",
				"Buße: %s Gravitonchips, oder %s Flammensplitter und %s Kryoperlen.",
				"Vezeklés: %s gravitonzseton, vagy %s lángszilánk és %s krioperla.");
		add(rows, "vael.intersolarsystem.penance.done",
				"Your penance is accepted. You are a Stranger again, and the wardens stand down.",
				"Deine Buße ist angenommen. Du bist wieder ein Fremder, und die Wächter ziehen ab.",
				"Elfogadták a vezeklésedet. Újra idegen vagy, és az őrök visszavonulnak.");
		add(rows, "vael.intersolarsystem.talk.sub",
				"What they say, as far as you understand it",
				"Was sie sagen, soweit du es verstehst",
				"Amit mondanak, amennyire érted");
		add(rows, "vael.intersolarsystem.talk.hint",
				"Words you do not know stay in glyphs. Hear one %s times and it sticks, if your standing lets you take it in.",
				"Unbekannte Wörter bleiben Glyphen. Hörst du eines %s-mal, bleibt es hängen, wenn dein Ansehen es zulässt.",
				"Az ismeretlen szavak glifák maradnak. Ha egyet %s-ször hallasz, megragad, ha a hírneved engedi.");
		add(rows, "vael.intersolarsystem.lesson.sub",
				"A lesson with the archivist",
				"Unterricht beim Archivar",
				"Lecke az archivistánál");
		add(rows, "vael.intersolarsystem.lesson.tomorrow",
				"One lesson a day. Come back tomorrow.",
				"Eine Lektion am Tag. Komm morgen wieder.",
				"Napi egy lecke. Gyere vissza holnap.");
		add(rows, "vael.intersolarsystem.lesson.price",
				"A lesson costs %s graviton chips.",
				"Eine Lektion kostet %s Gravitonchips.",
				"Egy lecke %s gravitonzsetonba kerül.");
		add(rows, "vael.intersolarsystem.lesson.nothing",
				"There is nothing more they can teach you until they trust you more.",
				"Mehr können sie dir nicht beibringen, bis sie dir mehr vertrauen.",
				"Többet nem taníthatnak, amíg jobban nem bíznak benned.");
		add(rows, "vael.intersolarsystem.primer.word",
				"%s  %s — %s",
				"%s  %s — %s",
				"%s  %s — %s");
		add(rows, "vael.intersolarsystem.primer.how",
				"As a %s you understand words up to grade %s; one grade above that you can learn by ear.",
				"Als %s verstehst du Wörter bis Stufe %s; eine Stufe darüber lernst du durch Zuhören.",
				"%s szinten a %s. fokozatig érted a szavakat; eggyel feljebb hallásból tanulhatsz.");
		add(rows, "vael.intersolarsystem.primer.grade.1",
				"Grade 1: the plainest words",
				"Stufe 1: die einfachsten Wörter",
				"1. fokozat: a legegyszerűbb szavak");
		add(rows, "vael.intersolarsystem.primer.grade.2",
				"Grade 2: daily life",
				"Stufe 2: der Alltag",
				"2. fokozat: a mindennapok");
		add(rows, "vael.intersolarsystem.primer.grade.3",
				"Grade 3: the station and its work",
				"Stufe 3: die Station und ihre Arbeit",
				"3. fokozat: az állomás és a munka");
		add(rows, "vael.intersolarsystem.primer.grade.4",
				"Grade 4: bonds and wrongs",
				"Stufe 4: Bindungen und Unrecht",
				"4. fokozat: kötelékek és vétkek");
		add(rows, "vael.intersolarsystem.primer.grade.5",
				"Grade 5: what only kin are told",
				"Stufe 5: was nur Verwandte erfahren",
				"5. fokozat: amit csak a rokonok tudhatnak");
		add(rows, "vael.intersolarsystem.primer.unknown",
				"%s  ··· (heard %s/%s)",
				"%s  ··· (gehört %s/%s)",
				"%s  ··· (hallottad %s/%s)");
		add(rows, "vael.intersolarsystem.primer.locked",
				"%s  ··· (heard %s/%s; they must trust you more)",
				"%s  ··· (gehört %s/%s; sie müssen dir mehr vertrauen)",
				"%s  ··· (hallottad %s/%s; jobban kell bízniuk benned)");
		add(rows, "vael.intersolarsystem.gift.sub",
				"A gift",
				"Ein Geschenk",
				"Ajándék");
		add(rows, "vael.intersolarsystem.gift.hold",
				"Hold the gift in your hand.",
				"Halte das Geschenk in der Hand.",
				"Tartsd a kezedben az ajándékot.");
		add(rows, "vael.intersolarsystem.gift.enough",
				"They have had gifts enough from you today.",
				"Sie haben heute genug Geschenke von dir bekommen.",
				"Mára elég ajándékot kaptak tőled.");
		add(rows, "vael.intersolarsystem.gift.none",
				"They do not want %s.",
				"%s wollen sie nicht.",
				"Nem kérnek ebből: %s.");
		add(rows, "vael.intersolarsystem.gift.taken",
				"They take the %s: +%s standing (gifts today %s/%s).",
				"Sie nehmen %s: +%s Ansehen (Geschenke heute %s/%s).",
				"Elfogadják: %s, +%s hírnév (mai ajándékok %s/%s).");
		add(rows, "vael.intersolarsystem.gift.capped",
				"It was worth more, but there is only so much a day.",
				"Es war mehr wert, aber mehr geht an einem Tag nicht.",
				"Többet ért, de egy napra ennyi jár.");
		add(rows, "vael.intersolarsystem.gift.likes.provisioner",
				"Provisioners love Earth food, biosamples and flowers.",
				"Versorger lieben Essen von der Erde, Bioproben und Blumen.",
				"Az élelmezők szeretik a földi ételt, a biomintát és a virágot.");
		add(rows, "vael.intersolarsystem.gift.likes.artificer",
				"Artificers love flare shards, cryo pearls, iridium, diamonds.",
				"Kunsthandwerker lieben Flammensplitter, Kryoperlen, Iridium, Diamanten.",
				"A mesterek szeretik a lángszilánkot, a krioperlát, az irídiumot, a gyémántot.");
		add(rows, "vael.intersolarsystem.gift.likes.archivist",
				"Archivists love books, data tapes, notes and maps.",
				"Archivare lieben Bücher, Datenbänder, Notizen und Karten.",
				"Az archivisták szeretik a könyvet, az adatszalagot, a jegyzetet és a térképet.");
		add(rows, "vael.intersolarsystem.gift.likes.builder",
				"Builders love titanium plate, magnets and copper.",
				"Bauer lieben Titanplatten, Magnete und Kupfer.",
				"Az építők szeretik a titánlemezt, a mágnest és a rezet.");
		add(rows, "vael.intersolarsystem.gift.likes.concierge",
				"Concierges love music from Earth above all.",
				"Concierges lieben vor allem Musik von der Erde.",
				"A portások mindennél jobban szeretik a földi zenét.");
		add(rows, "vael.intersolarsystem.gift.likes.warden",
				"Wardens take no gifts.",
				"Wächter nehmen keine Geschenke.",
				"Az őrök nem fogadnak el ajándékot.");
		add(rows, "vael.intersolarsystem.tasks.title",
				"The Halo's requests",
				"Die Bitten des Halo",
				"A Halo kérései");
		add(rows, "vael.intersolarsystem.requests",
				"Today's requests",
				"Die Bitten von heute",
				"Mai kérések");
		add(rows, "vael.intersolarsystem.request",
				"%s × %s — +%s standing, %s chips",
				"%s × %s — +%s Ansehen, %s Chips",
				"%s × %s — +%s hírnév, %s zseton");
		add(rows, "vael.intersolarsystem.request.done",
				"%s × %s — done",
				"%s × %s — erledigt",
				"%s × %s — kész");
		add(rows, "vael.intersolarsystem.task.0",
				"Memory of the Fallen",
				"Erinnerung der Gefallenen",
				"Az elveszettek emléke");
		add(rows, "vael.intersolarsystem.task.0.offer",
				"Five shuttles fell short of the Halo and drift past the rim. The archivists want their memories back: three data cores.",
				"Fünf Fähren erreichten den Halo nicht und treiben jenseits des Randes. Die Archivare wollen ihre Erinnerungen zurück: drei Datenkerne.",
				"Öt komp nem érte el a Halót, és a peremen túl sodródik. Az archivisták vissza akarják kapni az emlékeiket: három adatmagot.");
		add(rows, "vael.intersolarsystem.task.0.bar",
				"Data cores brought",
				"Gebrachte Datenkerne",
				"Behozott adatmagok");
		add(rows, "vael.intersolarsystem.task.0.how",
				"A trail of debris leads out from the rim to each wreck; draw the core from its memory socket. A plume of light marks the wrecks you have not visited.",
				"Eine Trümmerspur führt vom Rand zu jedem Wrack; entnimm den Kern aus dem Gedächtnissockel. Eine Lichtsäule markiert Wracks, die du noch nicht besucht hast.",
				"Törmeléksáv vezet a peremről minden roncshoz; a magot az emlékfoglalatból veheted ki. Fényoszlop jelzi a még meg nem látogatott roncsokat.");
		add(rows, "vael.intersolarsystem.task.1",
				"The Collector",
				"Der Kollektor",
				"A kollektor");
		add(rows, "vael.intersolarsystem.task.1.offer",
				"The collector out on the boom is failing. The engineers there need parts: magnets, circuits, titanium plate and fuel rods.",
				"Der Kollektor draußen am Ausleger versagt. Die Ingenieure dort brauchen Teile: Magnete, Schaltkreise, Titanplatten und Brennstäbe.",
				"A gém végén álló kollektor haldoklik. Az ott dolgozó mérnököknek alkatrész kell: mágnes, áramkör, titánlemez és fűtőelem.");
		add(rows, "vael.intersolarsystem.task.1.where",
				"Bring the parts to the engineers out on the collector's boom, north of the power hall.",
				"Bring die Teile zu den Ingenieuren draußen auf dem Ausleger des Kollektors, nördlich der Kraftwerkshalle.",
				"Vidd az alkatrészeket a kollektor gémjén dolgozó mérnököknek, az erőműcsarnoktól északra.");
		add(rows, "vael.intersolarsystem.task.1.how",
				"Hand over what you carry; they keep count.",
				"Gib ab, was du trägst; sie zählen mit.",
				"Add át, ami nálad van; ők számolják.");
		add(rows, "vael.intersolarsystem.task.2",
				"The Tessaral",
				"Die Tessaral",
				"A Tessaral");
		add(rows, "vael.intersolarsystem.task.2.offer",
				"A generation ago the long ship Tessaral was lost in the field. The archivists have found where it drifts. Bring home its flight recorder.",
				"Vor einer Generation ging das lange Schiff Tessaral im Feld verloren. Die Archivare haben gefunden, wo es treibt. Bring seinen Flugschreiber heim.",
				"Egy emberöltővel ezelőtt a Tessaral nevű hosszú hajó elveszett a mezőben. Az archivisták megtalálták, hol sodródik. Hozd haza a repülésrögzítőjét.");
		add(rows, "vael.intersolarsystem.task.2.how",
				"The Tessaral drifts far past the rim; a long trail of debris leads out to it. The recorder is in its bridge's memory socket.",
				"Die Tessaral treibt weit jenseits des Randes; eine lange Trümmerspur führt hinaus. Der Schreiber steckt im Gedächtnissockel ihrer Brücke.",
				"A Tessaral messze a peremen túl sodródik; hosszú törmeléksáv vezet ki hozzá. A rögzítő a hídján lévő emlékfoglalatban van.");
		add(rows, "vael.intersolarsystem.task.2.danger",
				"Its reactor is cracked: take radiation shielding, or be quick.",
				"Sein Reaktor ist gerissen: nimm Strahlenschutz mit, oder sei schnell.",
				"A reaktora megrepedt: vigyél sugárvédelmet, vagy legyél gyors.");
		add(rows, "vael.intersolarsystem.task.2.archivist",
				"Give the recorder to an archivist.",
				"Gib den Schreiber einem Archivar.",
				"A rögzítőt egy archivistának add át.");
		add(rows, "vael.intersolarsystem.task.accepted",
				"Task accepted.",
				"Aufgabe angenommen.",
				"Feladat elvállalva.");
		add(rows, "vael.intersolarsystem.task.needs",
				"They will trust you with this as a %s.",
				"Das vertrauen sie dir als %s an.",
				"Ezt %s szinten bízzák rád.");
		add(rows, "vael.intersolarsystem.task.council",
				"Before the Council",
				"Vor dem Rat",
				"A Tanács előtt");
		add(rows, "vael.intersolarsystem.task.council.bar",
				"Standing %s / %s for the Council",
				"Ansehen %s / %s für den Rat",
				"Hírnév %s / %s a Tanácshoz");
		add(rows, "vael.intersolarsystem.task.council.who",
				"An archivist or a concierge will take you before the Council.",
				"Ein Archivar oder ein Concierge bringt dich vor den Rat.",
				"Egy archivista vagy egy portás vezet a Tanács elé.");
		add(rows, "vael.intersolarsystem.task.council.more",
				"The Council will hear you once your standing is high enough.",
				"Der Rat hört dich an, sobald dein Ansehen hoch genug ist.",
				"A Tanács meghallgat, ha elég nagy a hírneved.");
		add(rows, "vael.intersolarsystem.task.kin",
				"You are Vael'shi",
				"Du bist Vael'shi",
				"Vael'shi vagy");
		add(rows, "vael.intersolarsystem.task.0.done",
				"The archivists set the cores in the memory wall. The fallen are remembered: +30 standing, 6 chips.",
				"Die Archivare setzen die Kerne in die Gedächtniswand. Der Gefallenen wird gedacht: +30 Ansehen, 6 Chips.",
				"Az archivisták beillesztik a magokat az emlékfalba. Az elveszettekre emlékeznek: +30 hírnév, 6 zseton.");
		add(rows, "vael.intersolarsystem.task.1.done",
				"The collector flares back to life over the Reach: +40 standing, 8 chips and a Vael weave.",
				"Der Kollektor erwacht über der Weite wieder: +40 Ansehen, 8 Chips und ein Vael-Gewebe.",
				"A kollektor újra felragyog a Kiszögellés felett: +40 hírnév, 8 zseton és egy vael szövet.");
		add(rows, "vael.intersolarsystem.task.2.done",
				"The Tessaral's last voyage is read aloud in the observatory: +60 standing, 12 chips and a singularity cell.",
				"Die letzte Reise der Tessaral wird in der Sternwarte vorgelesen: +60 Ansehen, 12 Chips und eine Singularitätszelle.",
				"A Tessaral utolsó útját felolvassák az obszervatóriumban: +60 hírnév, 12 zseton és egy szingularitáscella.");
		add(rows, "vael.intersolarsystem.wreck.where",
				"%s blocks away, bearing %s° (%s) — at x %s, z %s",
				"%s Blöcke entfernt, Peilung %s° (%s) — bei x %s, z %s",
				"%s blokkra, %s°-os irányban (%s) — x %s, z %s");
		add(rows, "vael.intersolarsystem.wreck.none",
				"You have drawn every core there is.",
				"Du hast jeden Kern entnommen, den es gibt.",
				"Minden magot kivettél már.");
		add(rows, "vael.intersolarsystem.compass.n",
				"north",
				"Norden",
				"észak");
		add(rows, "vael.intersolarsystem.compass.ne",
				"north-east",
				"Nordosten",
				"északkelet");
		add(rows, "vael.intersolarsystem.compass.e",
				"east",
				"Osten",
				"kelet");
		add(rows, "vael.intersolarsystem.compass.se",
				"south-east",
				"Südosten",
				"délkelet");
		add(rows, "vael.intersolarsystem.compass.s",
				"south",
				"Süden",
				"dél");
		add(rows, "vael.intersolarsystem.compass.sw",
				"south-west",
				"Südwesten",
				"délnyugat");
		add(rows, "vael.intersolarsystem.compass.w",
				"west",
				"Westen",
				"nyugat");
		add(rows, "vael.intersolarsystem.compass.nw",
				"north-west",
				"Nordwesten",
				"északnyugat");
		add(rows, "vael.intersolarsystem.penthouse.where",
				"Your penthouse: the tower at x %s, z %s, roof at y %s. The lift in its lobby takes you up.",
				"Dein Penthouse: der Turm bei x %s, z %s, Dach auf y %s. Der Lift in der Lobby bringt dich hinauf.",
				"A penthouse-od: a torony x %s, z %s-nél, a tető y %s-en. Az előcsarnokban lévő lift visz fel.");
		add(rows, "vael.intersolarsystem.penthouse.granted",
				"The Halo gives you a home: a penthouse on the tower at x %s, z %s (roof y %s). Its lift waits in the lobby.",
				"Der Halo schenkt dir ein Zuhause: ein Penthouse auf dem Turm bei x %s, z %s (Dach y %s). Sein Lift wartet in der Lobby.",
				"A Halo otthont ad neked: penthouse a toronyban x %s, z %s-nél (tető y %s). A lift az előcsarnokban vár.");
		add(rows, "vael.intersolarsystem.council.gather",
				"The Council of the Halo gathers. Every Vael near turns towards you.",
				"Der Rat des Halo versammelt sich. Jeder Vael in der Nähe wendet sich dir zu.",
				"Összegyűlik a Halo Tanácsa. Minden közeli vael feléd fordul.");
		add(rows, "vael.intersolarsystem.council.title",
				"The Council of the Halo",
				"Der Rat des Halo",
				"A Halo Tanácsa");
		add(rows, "vael.intersolarsystem.council.sworn",
				"You are sworn in as Kin. Their tongue holds no more secrets from you.",
				"Du bist als Verwandter vereidigt. Ihre Sprache hat keine Geheimnisse mehr vor dir.",
				"Rokonként esküdtél fel. A nyelvük nem rejt több titkot előtted.");
		add(rows, "vael.intersolarsystem.theft.warning",
				"A Vael sees what you are doing and shakes their head. Next time it will cost you their trust.",
				"Ein Vael sieht, was du tust, und schüttelt den Kopf. Beim nächsten Mal kostet es dich ihr Vertrauen.",
				"Egy vael látja, mit csinálsz, és megcsóválja a fejét. Legközelebb a bizalmukba kerül.");
		add(rows, "vael.intersolarsystem.wardens",
				"Wardens step out of the light. They have come for you.",
				"Wächter treten aus dem Licht. Sie sind deinetwegen gekommen.",
				"Őrök lépnek ki a fényből. Érted jöttek.");
		add(rows, "vael.intersolarsystem.soles.no_boots",
				"Wear boots to fit the soles to.",
				"Trage Stiefel, an die die Sohlen passen.",
				"Viselj csizmát, hogy felszerelhesd rá a talpat.");
		add(rows, "vael.intersolarsystem.soles.already",
				"Your boots already have gravity soles.",
				"Deine Stiefel haben schon Gravitationssohlen.",
				"A csizmádon már van gravitációs talp.");
		add(rows, "vael.intersolarsystem.soles.fitted",
				"Gravity soles fitted to %s. Jump again in the air; crouch to fall fast.",
				"Gravitationssohlen an %s angebracht. Springe in der Luft erneut; ducke dich, um schnell zu fallen.",
				"Gravitációs talp felszerelve: %s. Ugorj újra a levegőben; guggolj a gyors eséshez.");
		add(rows, "vael.intersolarsystem.lifter.too_heavy",
				"The lifter cannot take that.",
				"Das kann der Heber nicht tragen.",
				"Ezt nem bírja el az emelő.");
		add(rows, "vael.intersolarsystem.socket.dark",
				"The socket is dark: nothing is stored here.",
				"Der Sockel ist dunkel: hier ist nichts gespeichert.",
				"A foglalat sötét: semmi sincs benne tárolva.");
		add(rows, "vael.intersolarsystem.socket.drawn",
				"You have already drawn this wreck's memory.",
				"Du hast das Gedächtnis dieses Wracks schon entnommen.",
				"Ennek a roncsnak az emlékét már kivetted.");
		add(rows, "vael.intersolarsystem.socket.core",
				"A data core slides out of the socket, warm and humming: the shuttle's last memories.",
				"Ein Datenkern gleitet aus dem Sockel, warm und summend: die letzten Erinnerungen der Fähre.",
				"Egy adatmag csúszik ki a foglalatból, melegen zümmögve: a komp utolsó emlékei.");
		add(rows, "vael.intersolarsystem.socket.recorder",
				"The Tessaral's flight recorder comes free. Somewhere far behind you, a Vael bell rings.",
				"Der Flugschreiber der Tessaral löst sich. Irgendwo weit hinter dir läutet eine Vael-Glocke.",
				"Kiszabadul a Tessaral repülésrögzítője. Valahol messze mögötted megszólal egy vael harang.");
		add(rows, "vael.intersolarsystem.lift.dead",
				"The lift does not answer.",
				"Der Lift antwortet nicht.",
				"A lift nem válaszol.");
		add(rows, "vael.intersolarsystem.lift.not_yours",
				"This lift goes to someone else's home.",
				"Dieser Lift führt in das Zuhause eines anderen.",
				"Ez a lift valaki más otthonába visz.");
		add(rows, "entity.intersolarsystem.vael.warden",
				"Vael Warden",
				"Vael-Wächter",
				"Vael őr");
		add(rows, "item.intersolarsystem.data_core",
				"Data Core",
				"Datenkern",
				"Adatmag");
		add(rows, "item.intersolarsystem.flight_recorder",
				"Tessaral Flight Recorder",
				"Flugschreiber der Tessaral",
				"A Tessaral repülésrögzítője");
		add(rows, "item.intersolarsystem.vael_primer",
				"Vael Primer",
				"Vael-Fibel",
				"Vael szótár");
		add(rows, "item.intersolarsystem.gravity_soles",
				"Gravity Soles",
				"Gravitationssohlen",
				"Gravitációs talp");
		add(rows, "item.intersolarsystem.gravity_lifter",
				"Gravity Lifter",
				"Gravitationsheber",
				"Gravitációs emelő");
		add(rows, "item.intersolarsystem.vael_weave",
				"Vael Weave",
				"Vael-Gewebe",
				"Vael szövet");
		add(rows, "block.intersolarsystem.memory_socket",
				"Memory Socket",
				"Gedächtnissockel",
				"Emlékfoglalat");
		add(rows, "block.intersolarsystem.vael_lift",
				"Vael Lift",
				"Vael-Lift",
				"Vael lift");
		add(rows, "block.intersolarsystem.singularity_cell",
				"Singularity Cell",
				"Singularitätszelle",
				"Szingularitáscella");
		add(rows, "tooltip.intersolarsystem.data_core",
				"A shuttle's memory, from a wreck past the Halo's rim. The archivists want it.",
				"Das Gedächtnis einer Fähre aus einem Wrack jenseits des Randes. Die Archivare wollen es.",
				"Egy komp emlékezete a Halo peremén túli roncsból. Az archivisták keresik.");
		add(rows, "tooltip.intersolarsystem.flight_recorder",
				"The lost ship's last voyage. Bring it to an archivist.",
				"Die letzte Reise des verlorenen Schiffs. Bring es einem Archivar.",
				"Az elveszett hajó utolsó útja. Vidd el egy archivistának.");
		add(rows, "tooltip.intersolarsystem.vael_primer",
				"Use: the Vael words you can read, and those you have half heard.",
				"Benutzen: die Vael-Wörter, die du verstehst, und die halb gehörten.",
				"Használat: a vael szavak, amiket értesz, és amiket félig hallottál.");
		add(rows, "tooltip.intersolarsystem.gravity_soles",
				"Use while wearing boots: a second jump in the air, a soft fall (crouch to drop).",
				"Mit Stiefeln benutzen: ein zweiter Sprung in der Luft, ein sanfter Fall (ducken zum Fallen).",
				"Csizmában használd: második ugrás a levegőben, puha esés (guggolj a zuhanáshoz).");
		add(rows, "tooltip.intersolarsystem.gravity_lifter",
				"Use on a block to lift it; use again to set it down, crouch to throw.",
				"Auf einen Block: anheben; nochmal: absetzen, geduckt: werfen.",
				"Blokkra: felemeli; újra: leteszi, guggolva: elhajítja.");
		add(rows, "tooltip.intersolarsystem.vael_weave",
				"A suit module: the thermal and the radiation module in one.",
				"Ein Anzugmodul: Thermo- und Strahlenmodul in einem.",
				"Ruhamodul: a hő- és a sugármodul egyben.");
		add(rows, "tooltip.intersolarsystem.singularity_cell",
				"A power grid generator: 6 kW, day and night, anywhere.",
				"Ein Netzgenerator: 6 kW, Tag und Nacht, überall.",
				"Hálózati generátor: 6 kW, éjjel-nappal, bárhol.");
		add(rows, "tooltip.intersolarsystem.soles_fitted",
				"Gravity soles fitted",
				"Gravitationssohlen angebracht",
				"Gravitációs talp felszerelve");
		add(rows, "suit.intersolarsystem.module.vael",
				"Vael weave",
				"Vael-Gewebe",
				"Vael szövet");
		add(rows, "body.intersolarsystem.source.reactor",
				"a broken reactor",
				"ein gebrochener Reaktor",
				"egy sérült reaktor");
		add(rows, "advancement.intersolarsystem.vael.visitor",
				"A Known Face",
				"Ein bekanntes Gesicht",
				"Ismerős arc");
		add(rows, "advancement.intersolarsystem.vael.visitor.desc",
				"Become a Visitor of the Vael",
				"Werde ein Besucher der Vael",
				"Légy a vaelek látogatója");
		add(rows, "advancement.intersolarsystem.vael.guest",
				"Guest of the Halo",
				"Gast des Halo",
				"A Halo vendége");
		add(rows, "advancement.intersolarsystem.vael.guest.desc",
				"Become a Guest of the Vael: most of their words become clear",
				"Werde ein Gast der Vael: die meisten ihrer Worte werden klar",
				"Légy a vaelek vendége: a szavaik nagy része érthetővé válik");
		add(rows, "advancement.intersolarsystem.vael.friend",
				"Naeth",
				"Naeth",
				"Naeth");
		add(rows, "advancement.intersolarsystem.vael.friend.desc",
				"Become a Friend of the Vael",
				"Werde ein Freund der Vael",
				"Légy a vaelek barátja");
		add(rows, "advancement.intersolarsystem.vael.kin",
				"Vael'shi",
				"Vael'shi",
				"Vael'shi");
		add(rows, "advancement.intersolarsystem.vael.kin.desc",
				"Be sworn in as Kin by the Council of the Halo",
				"Lass dich vom Rat des Halo als Verwandter vereidigen",
				"Esküdj fel rokonként a Halo Tanácsa előtt");
		add(rows, "advancement.intersolarsystem.vael.tongue",
				"Vael'eth",
				"Vael'eth",
				"Vael'eth");
		add(rows, "advancement.intersolarsystem.vael.tongue.desc",
				"Learn thirty words of the Vael tongue",
				"Lerne dreißig Wörter der Vael-Sprache",
				"Tanulj meg harminc szót a vael nyelvből");
		add(rows, "advancement.intersolarsystem.vael.cores",
				"Memory of the Fallen",
				"Erinnerung der Gefallenen",
				"Az elveszettek emléke");
		add(rows, "advancement.intersolarsystem.vael.cores.desc",
				"Bring the archivists three data cores from the wrecks beyond the rim",
				"Bringe den Archivaren drei Datenkerne aus den Wracks jenseits des Randes",
				"Vigyél az archivistáknak három adatmagot a peremen túli roncsokból");
		add(rows, "advancement.intersolarsystem.vael.collector",
				"Out on the Boom",
				"Draußen auf dem Ausleger",
				"Kint a gémen");
		add(rows, "advancement.intersolarsystem.vael.collector.desc",
				"Help the engineers mend the collector",
				"Hilf den Ingenieuren, den Kollektor zu reparieren",
				"Segíts a mérnököknek megjavítani a kollektort");
		add(rows, "advancement.intersolarsystem.vael.ship",
				"The Tessaral",
				"Die Tessaral",
				"A Tessaral");
		add(rows, "advancement.intersolarsystem.vael.ship.desc",
				"Bring home the lost ship's flight recorder",
				"Bringe den Flugschreiber des verlorenen Schiffs heim",
				"Hozd haza az elveszett hajó repülésrögzítőjét");
		add(rows, "advancement.intersolarsystem.vael.boots",
				"Light on Your Feet",
				"Leichtfüßig",
				"Könnyű léptek");
		add(rows, "advancement.intersolarsystem.vael.boots.desc",
				"Jump twice with gravity boots",
				"Springe zweimal mit Gravitationsstiefeln",
				"Ugorj kettőt gravitációs csizmában");
		add(rows, "advancement.intersolarsystem.vael.outcast",
				"Keth",
				"Keth",
				"Keth");
		add(rows, "advancement.intersolarsystem.vael.outcast.desc",
				"Be cast out by the Vael",
				"Werde von den Vael verstoßen",
				"Légy kitaszított a vaelek között");
		add(rows, "objective.intersolarsystem.vael_guest",
				"Become a Guest of the Vael",
				"Werde ein Gast der Vael",
				"Légy a vaelek vendége");
		add(rows, "objective.intersolarsystem.vael_guest.desc",
				"Talk to a Vael (right click). Trade, bring gifts and do the day's requests: at 60 standing most of their words become clear.",
				"Sprich mit einem Vael (Rechtsklick). Handle, bring Geschenke und erfülle die Bitten des Tages: bei 60 Ansehen werden die meisten Worte klar.",
				"Beszélj egy vaellel (jobb klikk). Kereskedj, vigyél ajándékot, és teljesítsd a napi kéréseket: 60 hírnévnél a szavaik nagy része érthetővé válik.");
		add(rows, "objective.intersolarsystem.vael_tongue",
				"Learn thirty Vael words",
				"Lerne dreißig Vael-Wörter",
				"Tanulj meg harminc vael szót");
		add(rows, "objective.intersolarsystem.vael_tongue.desc",
				"Listen as they pass: a word heard five times sticks. The archivists give a lesson a day; the primer lists what you know.",
				"Hör zu, wenn sie vorbeigehen: ein Wort, fünfmal gehört, bleibt hängen. Die Archivare geben täglich eine Lektion; die Fibel listet, was du weißt.",
				"Figyeld, mit mondanak: az ötször hallott szó megragad. Az archivisták naponta adnak egy leckét; a szótár mutatja, mit tudsz.");
		add(rows, "objective.intersolarsystem.vael_tasks",
				"Do the Halo's three great tasks",
				"Erfülle die drei großen Aufgaben des Halo",
				"Teljesítsd a Halo három nagy feladatát");
		add(rows, "objective.intersolarsystem.vael_tasks.desc",
				"The data cores from the wrecks past the rim, the collector's parts, the Tessaral's flight recorder (Tasks, on any Vael's panel).",
				"Die Datenkerne aus den Wracks jenseits des Randes, die Teile des Kollektors, der Flugschreiber der Tessaral (Aufgaben, im Panel jedes Vael).",
				"Az adatmagok a peremen túli roncsokból, a kollektor alkatrészei, a Tessaral repülésrögzítője (Teendők, bármely vael paneljén).");
		add(rows, "objective.intersolarsystem.vael_kin",
				"Be sworn in as Kin",
				"Lass dich als Verwandter vereidigen",
				"Esküdj fel rokonként");
		add(rows, "objective.intersolarsystem.vael_kin.desc",
				"With 260 standing and the three tasks done, an archivist or concierge takes you before the Council. Kin get a penthouse.",
				"Mit 260 Ansehen und den drei Aufgaben bringt dich ein Archivar oder Concierge vor den Rat. Verwandte bekommen ein Penthouse.",
				"260 hírnévvel és a három feladattal egy archivista vagy portás a Tanács elé vezet. A rokonok penthouse-t kapnak.");
		add(rows, "advancement.intersolarsystem.survey.root",
				"Pathfinders",
				"Pfadfinder",
				"Felderítők");
		add(rows, "advancement.intersolarsystem.survey.root.desc",
				"Make a holomap or a resource scanner: find your way, and what is out there",
				"Baue eine Holokarte oder einen Ressourcenscanner: finde deinen Weg und was da draußen ist",
				"Készíts holotérképet vagy nyersanyag-szkennert: találd meg az utad, és ami odakint van");
		add(rows, "advancement.intersolarsystem.survey.holomap",
				"Here Be Dragons",
				"Hier seien Drachen",
				"Itt sárkányok laknak");
		add(rows, "advancement.intersolarsystem.survey.holomap.desc",
				"Open the holomap",
				"Öffne die Holokarte",
				"Nyisd meg a holotérképet");
		add(rows, "advancement.intersolarsystem.survey.cartographer",
				"Cartographer",
				"Kartograf",
				"Térképész");
		add(rows, "advancement.intersolarsystem.survey.cartographer.desc",
				"Chart 256 chunks of ground",
				"Kartiere 256 Chunks Boden",
				"Térképezz fel 256 chunknyi területet");
		add(rows, "advancement.intersolarsystem.survey.atlas",
				"World Atlas",
				"Weltatlas",
				"Világatlasz");
		add(rows, "advancement.intersolarsystem.survey.atlas.desc",
				"Chart 2048 chunks of ground",
				"Kartiere 2048 Chunks Boden",
				"Térképezz fel 2048 chunknyi területet");
		add(rows, "advancement.intersolarsystem.survey.scanner",
				"Ping",
				"Ping",
				"Ping");
		add(rows, "advancement.intersolarsystem.survey.scanner.desc",
				"Send out a scanner pulse",
				"Sende einen Scannerimpuls aus",
				"Küldj ki egy szkennerimpulzust");
		add(rows, "advancement.intersolarsystem.survey.rich_vein",
				"Mother Lode",
				"Hauptader",
				"Főér");
		add(rows, "advancement.intersolarsystem.survey.rich_vein.desc",
				"Find a deposit of sixteen blocks or more",
				"Finde eine Lagerstätte aus sechzehn oder mehr Blöcken",
				"Találj legalább tizenhat blokkos lelőhelyet");
		add(rows, "advancement.intersolarsystem.survey.signal",
				"Is Anyone Out There?",
				"Ist da draußen jemand?",
				"Van ott valaki?");
		add(rows, "advancement.intersolarsystem.survey.signal.desc",
				"Hear a lost expedition's transponder with the deep scanner",
				"Höre mit dem Tiefenscanner den Transponder einer verschollenen Expedition",
				"Fogd egy eltűnt expedíció jeladóját a mélységi szkennerrel");
		add(rows, "advancement.intersolarsystem.expedition.first",
				"Still Transmitting",
				"Sendet noch",
				"Még ad");
		add(rows, "advancement.intersolarsystem.expedition.first.desc",
				"Download a lost expedition's transponder",
				"Lade den Transponder einer verschollenen Expedition herunter",
				"Töltsd le egy eltűnt expedíció jeladóját");
		add(rows, "advancement.intersolarsystem.expedition.selene4",
				"The Ice Is Real",
				"Das Eis ist echt",
				"A jég valódi");
		add(rows, "advancement.intersolarsystem.expedition.selene4.desc",
				"Find all three sites of SELENE-4 on the Moon",
				"Finde alle drei Orte von SELENE-4 auf dem Mond",
				"Találd meg a SELENE-4 mindhárom helyszínét a Holdon");
		add(rows, "advancement.intersolarsystem.expedition.ares7",
				"Never Dead",
				"Niemals tot",
				"Sosem volt halott");
		add(rows, "advancement.intersolarsystem.expedition.ares7.desc",
				"Find all three sites of ARES-7 on Mars",
				"Finde alle drei Orte von ARES-7 auf dem Mars",
				"Találd meg az ARES-7 mindhárom helyszínét a Marson");
		add(rows, "advancement.intersolarsystem.expedition.vega",
				"Someone Down There",
				"Jemand dort unten",
				"Valaki odalent");
		add(rows, "advancement.intersolarsystem.expedition.vega.desc",
				"Find all three sites of Cryobot Vega on Europa",
				"Finde alle drei Orte von Cryobot Vega auf Europa",
				"Találd meg a Cryobot Vega mindhárom helyszínét az Európán");
		add(rows, "advancement.intersolarsystem.expedition.kraken",
				"Titan Keeps Everything",
				"Titan bewahrt alles",
				"A Titán mindent megőriz");
		add(rows, "advancement.intersolarsystem.expedition.kraken.desc",
				"Find all three sites of Kraken Shore on Titan",
				"Finde alle drei Orte von Kraken Shore auf Titan",
				"Találd meg a Kraken-part mindhárom helyszínét a Titánon");
		add(rows, "advancement.intersolarsystem.expedition.longnight",
				"Sha Ren",
				"Sha Ren",
				"Sha ren");
		add(rows, "advancement.intersolarsystem.expedition.longnight.desc",
				"Find all three sites of Long Night on Proxima d",
				"Finde alle drei Orte von Long Night auf Proxima d",
				"Találd meg a Hosszú Éj mindhárom helyszínét a Proxima d-n");
		add(rows, "advancement.intersolarsystem.expedition.all",
				"No One Left Behind",
				"Niemand bleibt zurück",
				"Senkit sem hagyunk hátra");
		add(rows, "advancement.intersolarsystem.expedition.all.desc",
				"Bring home the story of all five lost expeditions",
				"Bringe die Geschichte aller fünf verschollenen Expeditionen heim",
				"Hozd haza mind az öt eltűnt expedíció történetét");
		add(rows, "item.intersolarsystem.holomap",
				"Holomap",
				"Holokarte",
				"Holotérkép");
		add(rows, "item.intersolarsystem.resource_scanner",
				"Resource Scanner",
				"Ressourcenscanner",
				"Nyersanyag-szkenner");
		add(rows, "item.intersolarsystem.deep_scanner",
				"Deep Scanner",
				"Tiefenscanner",
				"Mélységi szkenner");
		add(rows, "item.intersolarsystem.crew_tag",
				"Crew ID Tag",
				"Crew-Erkennungsmarke",
				"Legénységi azonosító");
		add(rows, "item.intersolarsystem.mission_patch",
				"Mission Patch",
				"Missionsabzeichen",
				"Küldetésjelvény");
		add(rows, "item.intersolarsystem.crew_tag.named",
				"ID tag: %s",
				"Erkennungsmarke: %s",
				"Azonosító: %s");
		add(rows, "item.intersolarsystem.mission_patch.named",
				"Mission patch: %s",
				"Missionsabzeichen: %s",
				"Küldetésjelvény: %s");
		add(rows, "block.intersolarsystem.expedition_transponder",
				"Expedition Transponder",
				"Expeditionstransponder",
				"Expedíciós jeladó");
		add(rows, "key.intersolarsystem.holomap",
				"Holomap",
				"Holokarte",
				"Holotérkép");
		add(rows, "hud.intersolarsystem.slot.minimap",
				"Minimap",
				"Minikarte",
				"Minitérkép");
		add(rows, "hud.intersolarsystem.slot.scanner_guide",
				"Scanner guide",
				"Scannerführung",
				"Szkenner-iránytű");
		add(rows, "hud.intersolarsystem.minimap",
				"%s, %s",
				"%s, %s",
				"%s, %s");
		add(rows, "hud.intersolarsystem.guide",
				"%s · %s m · %s",
				"%s · %s m · %s",
				"%s · %s m · %s");
		add(rows, "hud.intersolarsystem.guide_rough",
				"%s · ~%s m · %s",
				"%s · ~%s m · %s",
				"%s · ~%s m · %s");
		add(rows, "holomap.intersolarsystem.no_ground",
				"No ground here to chart.",
				"Hier gibt es keinen Boden zum Kartieren.",
				"Itt nincs feltérképezhető talaj.");
		add(rows, "holomap.intersolarsystem.none",
				"You carry no holomap.",
				"Du trägst keine Holokarte bei dir.",
				"Nincs nálad holotérkép.");
		add(rows, "holomap.intersolarsystem.crew",
				"Crew member",
				"Crewmitglied",
				"Legénységi tag");
		add(rows, "holomap.intersolarsystem.ship",
				"Your ship",
				"Dein Schiff",
				"A hajód");
		add(rows, "holomap.intersolarsystem.ship_detail",
				"Landed here",
				"Hier gelandet",
				"Itt szállt le");
		add(rows, "holomap.intersolarsystem.site",
				"On the research ship's file",
				"In der Akte des Forschungsschiffs",
				"A kutatóhajó nyilvántartásában");
		add(rows, "holomap.intersolarsystem.camp",
				"Survivor camp · standing %s",
				"Überlebendenlager · Ansehen %s",
				"Túlélőtábor · megítélés: %s");
		add(rows, "holomap.intersolarsystem.wreck",
				"Vael shuttle wreck",
				"Vael-Shuttlewrack",
				"Vael siklóroncs");
		add(rows, "holomap.intersolarsystem.tessaral",
				"The Tessaral",
				"Die Tessaral",
				"A Tessaral");
		add(rows, "holomap.intersolarsystem.wreck_detail",
				"Its memory drawn",
				"Ihr Gedächtnis ausgelesen",
				"Az emlékezete kiolvasva");
		add(rows, "holomap.intersolarsystem.deposit",
				"Deposit: %s blocks, around y %s",
				"Lagerstätte: %s Blöcke, um y %s",
				"Lelőhely: %s blokk, y %s körül");
		add(rows, "holomap.intersolarsystem.death",
				"Where you fell",
				"Wo du gefallen bist",
				"Ahol elestél");
		add(rows, "holomap.intersolarsystem.death_detail",
				"Your last death in this world (y %s)",
				"Dein letzter Tod in dieser Welt (y %s)",
				"Utolsó halálod ezen a világon (y %s)");
		add(rows, "holomap.intersolarsystem.waypoint",
				"Waypoint %s",
				"Wegpunkt %s",
				"%s útpont");
		add(rows, "holomap.intersolarsystem.waypoint_detail",
				"Right click: remove · Shift + right click: guide",
				"Rechtsklick: entfernen · Umschalt + Rechtsklick: Führung",
				"Jobb klikk: törlés · Shift + jobb klikk: iránytű");
		add(rows, "holomap.intersolarsystem.waypoints_full",
				"At most %s waypoints in a world.",
				"Höchstens %s Wegpunkte pro Welt.",
				"Egy világon legfeljebb %s útpont lehet.");
		add(rows, "screen.intersolarsystem.holomap",
				"Holomap",
				"Holokarte",
				"Holotérkép");
		add(rows, "screen.intersolarsystem.holomap.title",
				"Holomap · %s",
				"Holokarte · %s",
				"Holotérkép · %s");
		add(rows, "screen.intersolarsystem.holomap.hint",
				"Drag: pan · Scroll: zoom · Right click: waypoint",
				"Ziehen: verschieben · Mausrad: Zoom · Rechtsklick: Wegpunkt",
				"Húzás: mozgatás · Görgő: nagyítás · Jobb klikk: útpont");
		add(rows, "screen.intersolarsystem.holomap.north",
				"N",
				"N",
				"É");
		add(rows, "screen.intersolarsystem.holomap.distance",
				"%s blocks away",
				"%s Blöcke entfernt",
				"%s blokkra");
		add(rows, "screen.intersolarsystem.holomap.charted",
				"Charted: %s chunks",
				"Kartiert: %s Chunks",
				"Feltérképezve: %s chunk");
		add(rows, "screen.intersolarsystem.holomap.you",
				"You: %s, %s",
				"Du: %s, %s",
				"Te: %s, %s");
		add(rows, "screen.intersolarsystem.holomap.cursor",
				"Cursor: %s, %s",
				"Zeiger: %s, %s",
				"Kurzor: %s, %s");
		add(rows, "screen.intersolarsystem.holomap.scale",
				"64 px = %s blocks",
				"64 px = %s Blöcke",
				"64 px = %s blokk");
		add(rows, "screen.intersolarsystem.holomap.legend",
				"On the map",
				"Auf der Karte",
				"A térképen");
		add(rows, "screen.intersolarsystem.holomap.kind.1",
				"Crew (%s)",
				"Crew (%s)",
				"Legénység (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.2",
				"Ship (%s)",
				"Schiff (%s)",
				"Hajó (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.3",
				"Known sites (%s)",
				"Bekannte Orte (%s)",
				"Ismert helyszínek (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.4",
				"Camps (%s)",
				"Lager (%s)",
				"Táborok (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.5",
				"Waypoints (%s)",
				"Wegpunkte (%s)",
				"Útpontok (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.6",
				"Deposits (%s)",
				"Lagerstätten (%s)",
				"Lelőhelyek (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.7",
				"Signals (%s)",
				"Signale (%s)",
				"Jelek (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.8",
				"Expedition sites (%s)",
				"Expeditionsorte (%s)",
				"Expedíciós helyszínek (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.9",
				"Where you fell (%s)",
				"Wo du gefallen bist (%s)",
				"Ahol elestél (%s)");
		add(rows, "screen.intersolarsystem.holomap.kind.10",
				"Vael wrecks (%s)",
				"Vael-Wracks (%s)",
				"Vael roncsok (%s)");
		add(rows, "screen.intersolarsystem.holomap.terrain",
				"Terrain",
				"Gelände",
				"Terep");
		add(rows, "screen.intersolarsystem.holomap.holo",
				"Hologram",
				"Hologramm",
				"Hologram");
		add(rows, "screen.intersolarsystem.holomap.centre",
				"Centre",
				"Zentrieren",
				"Középre");
		add(rows, "screen.intersolarsystem.holomap.zoom_in",
				"Zoom +",
				"Zoom +",
				"Nagyítás +");
		add(rows, "screen.intersolarsystem.holomap.zoom_out",
				"Zoom -",
				"Zoom -",
				"Kicsinyítés -");
		add(rows, "scanner.intersolarsystem.flat",
				"The scanner is flat: charge it with a battery cell at a crafting table.",
				"Der Scanner ist leer: lade ihn an einer Werkbank mit einer Batteriezelle.",
				"A szkenner lemerült: töltsd fel egy akkucellával a barkácsasztalnál.");
		add(rows, "scanner.intersolarsystem.count",
				"%s blocks",
				"%s Blöcke",
				"%s blokk");
		add(rows, "scanner.intersolarsystem.trace",
				"traces",
				"Spuren",
				"nyomokban");
		add(rows, "scanner.intersolarsystem.vein",
				"a vein",
				"eine Ader",
				"egy ér");
		add(rows, "scanner.intersolarsystem.rich",
				"a rich vein",
				"eine reiche Ader",
				"egy gazdag ér");
		add(rows, "scanner.intersolarsystem.level",
				"level with you",
				"auf deiner Höhe",
				"veled egy szinten");
		add(rows, "scanner.intersolarsystem.below",
				"%s below",
				"%s tiefer",
				"%s blokkal lejjebb");
		add(rows, "scanner.intersolarsystem.above",
				"%s above",
				"%s höher",
				"%s blokkal feljebb");
		add(rows, "scanner.intersolarsystem.no_antenna",
				"This scanner has no antenna for signals: the deep scanner does.",
				"Dieser Scanner hat keine Antenne für Signale: der Tiefenscanner schon.",
				"Ennek a szkennernek nincs antennája jelekhez: a mélységi szkennernek van.");
		add(rows, "scanner.intersolarsystem.heard",
				"Something out there heard the pulse.",
				"Irgendetwas da draußen hat den Impuls gehört.",
				"Valami odakint meghallotta az impulzust.");
		add(rows, "scanner.intersolarsystem.title",
				"Resource scanner",
				"Ressourcenscanner",
				"Nyersanyag-szkenner");
		add(rows, "scanner.intersolarsystem.title_survey",
				"Deep scanner · deep pulse",
				"Tiefenscanner · Tiefenimpuls",
				"Mélységi szkenner · mélyimpulzus");
		add(rows, "scanner.intersolarsystem.sub",
				"Range %s blocks · %s deposits",
				"Reichweite %s Blöcke · %s Lagerstätten",
				"Hatótáv %s blokk · %s lelőhely");
		add(rows, "scanner.intersolarsystem.nothing",
				"Nothing but rock.",
				"Nichts als Gestein.",
				"Csak kőzet.");
		add(rows, "scanner.intersolarsystem.line",
				"%s. %s: %s · ~%s m %s · %s",
				"%s. %s: %s · ~%s m %s · %s",
				"%s. %s: %s · ~%s m %s · %s");
		add(rows, "scanner.intersolarsystem.line_exact",
				"%s. %s: %s · %s m %s · %s",
				"%s. %s: %s · %s m %s · %s",
				"%s. %s: %s · %s m %s · %s");
		add(rows, "scanner.intersolarsystem.more",
				"...and %s more further out",
				"...und %s weitere weiter draußen",
				"...és még %s távolabb");
		add(rows, "scanner.intersolarsystem.charge",
				"Charge left: %s pulses",
				"Verbleibende Ladung: %s Impulse",
				"Maradék töltés: %s impulzus");
		add(rows, "scanner.intersolarsystem.basic_hint",
				"Rough amounts and distances; the deep scanner counts exactly.",
				"Grobe Mengen und Entfernungen; der Tiefenscanner zählt genau.",
				"Durva mennyiségek és távolságok; a mélységi szkenner pontosan számol.");
		add(rows, "scanner.intersolarsystem.follow",
				"Guide %s",
				"Führe %s",
				"%s követése");
		add(rows, "scanner.intersolarsystem.map",
				"Holomap",
				"Holokarte",
				"Holotérkép");
		add(rows, "scanner.intersolarsystem.following",
				"Guide set: %s",
				"Führung gesetzt: %s",
				"Iránytű beállítva: %s");
		add(rows, "scanner.intersolarsystem.signal_title",
				"Deep scanner · signal mode",
				"Tiefenscanner · Signalmodus",
				"Mélységi szkenner · jelkereső mód");
		add(rows, "scanner.intersolarsystem.signal_sub",
				"Transponders heard: %s",
				"Gehörte Transponder: %s",
				"Fogott jeladók: %s");
		add(rows, "scanner.intersolarsystem.static",
				"Only static. No transponder in range on this world.",
				"Nur Rauschen. Kein Transponder in Reichweite auf dieser Welt.",
				"Csak zaj. Ezen a világon nincs jeladó hatótávon belül.");
		add(rows, "scanner.intersolarsystem.signal_far",
				"faint, bearing %s",
				"schwach, Richtung %s",
				"gyenge, irány: %s");
		add(rows, "scanner.intersolarsystem.signal_near",
				"%s m to the %s",
				"%s m Richtung %s",
				"%s m, irány: %s");
		add(rows, "scanner.intersolarsystem.signal_line",
				"%s · %s: %s",
				"%s · %s: %s",
				"%s · %s: %s");
		add(rows, "expedition.intersolarsystem.selene4",
				"SELENE-4",
				"SELENE-4",
				"SELENE-4");
		add(rows, "expedition.intersolarsystem.ares7",
				"ARES-7",
				"ARES-7",
				"ARES-7");
		add(rows, "expedition.intersolarsystem.vega",
				"Cryobot Vega",
				"Cryobot Vega",
				"Cryobot Vega");
		add(rows, "expedition.intersolarsystem.kraken",
				"Kraken Shore",
				"Kraken-Ufer",
				"Kraken-part");
		add(rows, "expedition.intersolarsystem.longnight",
				"Long Night",
				"Lange Nacht",
				"Hosszú Éj");
		add(rows, "expedition.intersolarsystem.selene4.site.0",
				"SELENE-4 lander",
				"SELENE-4-Lander",
				"A SELENE-4 leszállóegysége");
		add(rows, "expedition.intersolarsystem.selene4.site.1",
				"SELENE-4 drill camp",
				"SELENE-4-Bohrlager",
				"A SELENE-4 fúrótábora");
		add(rows, "expedition.intersolarsystem.selene4.site.2",
				"SELENE-4 tube shelter",
				"SELENE-4-Röhrenunterkunft",
				"A SELENE-4 csőbeli menedéke");
		add(rows, "expedition.intersolarsystem.ares7.site.0",
				"ARES-7 rover",
				"ARES-7-Rover",
				"Az ARES-7 rovere");
		add(rows, "expedition.intersolarsystem.ares7.site.1",
				"ARES-7 weather station",
				"ARES-7-Wetterstation",
				"Az ARES-7 meteorológiai állomása");
		add(rows, "expedition.intersolarsystem.ares7.site.2",
				"ARES-7 canyon cave",
				"ARES-7-Schluchthöhle",
				"Az ARES-7 kanyonbarlangja");
		add(rows, "expedition.intersolarsystem.vega.site.0",
				"Vega surface camp",
				"Vega-Oberflächenlager",
				"A Vega felszíni tábora");
		add(rows, "expedition.intersolarsystem.vega.site.1",
				"Vega borehole",
				"Vega-Bohrloch",
				"A Vega fúrólyuka");
		add(rows, "expedition.intersolarsystem.vega.site.2",
				"Vega ice cave",
				"Vega-Eishöhle",
				"A Vega jégbarlangja");
		add(rows, "expedition.intersolarsystem.kraken.site.0",
				"Kraken aerostat gondola",
				"Kraken-Aerostatgondel",
				"A Kraken léghajógondolája");
		add(rows, "expedition.intersolarsystem.kraken.site.1",
				"Kraken shore camp",
				"Kraken-Uferlager",
				"A Kraken parti tábora");
		add(rows, "expedition.intersolarsystem.kraken.site.2",
				"Kraken hill shelter",
				"Kraken-Hügelunterkunft",
				"A Kraken dombi menedéke");
		add(rows, "expedition.intersolarsystem.longnight.site.0",
				"Long Night pod",
				"Lange-Nacht-Kapsel",
				"A Hosszú Éj kapszulája");
		add(rows, "expedition.intersolarsystem.longnight.site.1",
				"Long Night watch post",
				"Lange-Nacht-Beobachtungsposten",
				"A Hosszú Éj figyelőállása");
		add(rows, "expedition.intersolarsystem.longnight.site.2",
				"Long Night ridge shelter",
				"Lange-Nacht-Gratunterkunft",
				"A Hosszú Éj gerincbeli menedéke");
		add(rows, "expedition.intersolarsystem.selene4.motto",
				"\"Tell them the ice is real.\"",
				"„Sagt ihnen, das Eis ist echt.“",
				"„Mondd meg nekik, hogy a jég valódi.”");
		add(rows, "expedition.intersolarsystem.ares7.motto",
				"\"Mars was never dead.\"",
				"„Der Mars war nie tot.“",
				"„A Mars sosem volt halott.”");
		add(rows, "expedition.intersolarsystem.vega.motto",
				"\"There is someone down there.\"",
				"„Dort unten ist jemand.“",
				"„Van ott lent valaki.”");
		add(rows, "expedition.intersolarsystem.kraken.motto",
				"\"Titan keeps everything.\"",
				"„Titan bewahrt alles.“",
				"„A Titán mindent megőriz.”");
		add(rows, "expedition.intersolarsystem.longnight.motto",
				"\"Learn the words.\"",
				"„Lernt die Worte.“",
				"„Tanuld meg a szavakat.”");
		add(rows, "expedition.intersolarsystem.role.commander",
				"Commander",
				"Kommandantin",
				"Parancsnok");
		add(rows, "expedition.intersolarsystem.role.geologist",
				"Geologist",
				"Geologe",
				"Geológus");
		add(rows, "expedition.intersolarsystem.role.engineer",
				"Engineer",
				"Ingenieur",
				"Mérnök");
		add(rows, "expedition.intersolarsystem.role.medic",
				"Medic and biologist",
				"Ärztin und Biologin",
				"Orvos és biológus");
		add(rows, "expedition.intersolarsystem.role.pilot",
				"Pilot",
				"Pilot",
				"Pilóta");
		add(rows, "expedition.intersolarsystem.role.investigator",
				"Principal investigator",
				"Leitende Forscherin",
				"Vezető kutató");
		add(rows, "expedition.intersolarsystem.role.driller",
				"Drill engineer",
				"Bohringenieur",
				"Fúrómérnök");
		add(rows, "expedition.intersolarsystem.role.comms",
				"Communications",
				"Kommunikation",
				"Hírközlés");
		add(rows, "expedition.intersolarsystem.role.captain",
				"Captain",
				"Kapitän",
				"Kapitány");
		add(rows, "expedition.intersolarsystem.role.chemist",
				"Chemist",
				"Chemikerin",
				"Vegyész");
		add(rows, "expedition.intersolarsystem.role.balloonist",
				"Balloonist",
				"Ballonfahrer",
				"Léggömbös");
		add(rows, "expedition.intersolarsystem.role.linguist",
				"Linguist",
				"Linguist",
				"Nyelvész");
		add(rows, "expedition.intersolarsystem.dead_beacon",
				"The transponder is dead: nothing on its memory.",
				"Der Transponder ist tot: nichts in seinem Speicher.",
				"A jeladó halott: semmi sincs a memóriájában.");
		add(rows, "expedition.intersolarsystem.downloaded",
				"You already downloaded this transponder.",
				"Diesen Transponder hast du schon heruntergeladen.",
				"Ezt a jeladót már letöltötted.");
		add(rows, "expedition.intersolarsystem.found",
				"%s · %s: transponder downloaded. The log and %s's ID tag are yours.",
				"%s · %s: Transponder heruntergeladen. Das Logbuch und die Erkennungsmarke von %s gehören dir.",
				"%s · %s: jeladó letöltve. A napló és %s azonosítója nálad van.");
		add(rows, "expedition.intersolarsystem.lead",
				"The log names the %s: about %s m to the %s. It is marked on your holomap.",
				"Das Logbuch nennt den Ort %s: etwa %s m Richtung %s. Er ist auf deiner Holokarte markiert.",
				"A napló megnevezi: %s, nagyjából %s m-re, irány: %s. Bejelölve a holotérképeden.");
		add(rows, "expedition.intersolarsystem.tape_hint",
				"Play the last recording in the radio set beside the transponder.",
				"Spiele die letzte Aufnahme im Funkgerät neben dem Transponder ab.",
				"Játszd le az utolsó felvételt a jeladó melletti rádióban.");
		add(rows, "expedition.intersolarsystem.complete",
				"All three sites of %s found. Their story is yours to carry home.",
				"Alle drei Orte von %s gefunden. Ihre Geschichte trägst nun du heim.",
				"Megvan a(z) %s mindhárom helyszíne. A történetüket most te viszed haza.");
		add(rows, "expedition.intersolarsystem.marker_found",
				"%s · found (%s)",
				"%s · gefunden (%s)",
				"%s · megtalálva (%s)");
		add(rows, "expedition.intersolarsystem.signal",
				"Faint distress signal",
				"Schwaches Notsignal",
				"Gyenge vészjel");
		add(rows, "expedition.intersolarsystem.signal_detail",
				"A transponder somewhere in this circle (%s?). The deep scanner's signal mode gives its bearing.",
				"Ein Transponder irgendwo in diesem Kreis (%s?). Der Signalmodus des Tiefenscanners gibt die Richtung.",
				"Egy jeladó valahol ebben a körben (%s?). A mélységi szkenner jelkereső módja megadja az irányát.");
		add(rows, "expedition.intersolarsystem.lead_detail",
				"Where the %s log points",
				"Wohin das Logbuch von %s weist",
				"Ahová a(z) %s naplója mutat");
		add(rows, "tooltip.intersolarsystem.holomap",
				"Charts the ground round you as you go (shared with your crew). Use it or press M for the map; right click on the map sets a waypoint. Carried, it shows a minimap.",
				"Kartiert unterwegs den Boden um dich (mit deiner Crew geteilt). Benutzen oder M drücken für die Karte; Rechtsklick auf der Karte setzt einen Wegpunkt. Mitgeführt zeigt sie eine Minikarte.",
				"Útközben feltérképezi körülötted a talajt (a legénységgel közösen). Használd, vagy nyomd meg az M-et a térképhez; jobb klikk a térképen útpontot tesz le. Ha nálad van, minitérképet mutat.");
		add(rows, "tooltip.intersolarsystem.resource_scanner",
				"Hold use for a second: a pulse reads the rock 16 blocks round and lists the deposits. Loud: hunters come to look. 40 pulses; recharge with a battery cell.",
				"Benutzen gedrückt halten: ein Impuls liest das Gestein 16 Blöcke im Umkreis und listet die Lagerstätten. Laut: Jäger kommen nachsehen. 40 Impulse; mit einer Batteriezelle aufladen.",
				"Tartsd lenyomva egy másodpercig: az impulzus 16 blokkos körben kiolvassa a kőzetet és listázza a lelőhelyeket. Hangos: a vadászok odajönnek. 40 impulzus; akkucellával tölthető.");
		add(rows, "tooltip.intersolarsystem.deep_scanner",
				"Reaches 32 blocks and counts exactly. Crouch while scanning: signal mode, listening for lost expeditions' transponders. 64 pulses.",
				"Reicht 32 Blöcke weit und zählt genau. Beim Scannen schleichen: Signalmodus, lauscht nach Transpondern verschollener Expeditionen. 64 Impulse.",
				"32 blokkig lát és pontosan számol. Guggolva szkennelve jelkereső mód: eltűnt expedíciók jeladóit keresi. 64 impulzus.");
		add(rows, "tooltip.intersolarsystem.expedition_transponder",
				"Still sending, years on. Use it to download the crew's log.",
				"Sendet noch, Jahre später. Benutzen, um das Logbuch der Crew herunterzuladen.",
				"Évek múltán is ad. Használd, hogy letöltsd a legénység naplóját.");
		add(rows, "objective.intersolarsystem.holomap",
				"A map of what you have walked",
				"Eine Karte von dem, was du abgelaufen bist",
				"Térkép arról, amit bejártál");
		add(rows, "objective.intersolarsystem.holomap.desc",
				"Build a holomap (titanium plates, glass panes, salvaged circuits, redstone, a battery cell). It charts the ground as you walk, shows your ship, the crew, sites and camps; M opens it. Right-click on the map sets a waypoint.",
				"Baue eine Holokarte (Titanplatten, Glasscheiben, geborgene Schaltkreise, Redstone, Batteriezelle). Sie kartiert den Boden beim Gehen, zeigt dein Schiff, die Crew, Fundorte und Lager; M öffnet sie. Rechtsklick auf der Karte setzt einen Wegpunkt.",
				"Építs holotérképet (titánlemezek, üveglapok, kibontott áramkörök, vöröskő, akkucella). Menet közben feltérképezi a talajt, mutatja a hajódat, a legénységet, a lelőhelyeket és táborokat; M nyitja. Jobb klikk a térképen: útpont.");
		add(rows, "objective.intersolarsystem.scanner",
				"What lies under the rock",
				"Was unter dem Fels liegt",
				"Ami a kő alatt van");
		add(rows, "objective.intersolarsystem.scanner.desc",
				"Build a resource scanner and hold right-click for a second: it reads the rock round you and lists the deposits, with a guide to the one you pick. Every pulse is heard: what lives down there comes to look.",
				"Baue einen Ressourcenscanner und halte Rechtsklick eine Sekunde: er liest den Fels um dich und listet die Vorkommen, mit Führung zum gewählten. Jeder Impuls ist hörbar: was dort unten lebt, kommt nachsehen.",
				"Építs nyersanyag-szkennert és tartsd a jobb klikket egy másodpercig: kiolvassa a kőzetet körülötted és listázza a lelőhelyeket, a választotthoz irányt mutat. Minden impulzus hallatszik: ami odalent él, megnézi, ki az.");
		add(rows, "objective.intersolarsystem.expedition",
				"The ones who came before",
				"Die vor uns kamen",
				"Akik előttünk jártak");
		add(rows, "objective.intersolarsystem.expedition.desc",
				"Five expeditions were lost before yours: on the Moon, Mars, Europa, Titan and Proxima d. Follow one from its wreck to its camp to its last shelter: a red plume marks each site, and a deep scanner's signal mode (crouch while scanning) hears the transponders.",
				"Fünf Expeditionen gingen vor deiner verloren: auf dem Mond, dem Mars, Europa, Titan und Proxima d. Folge einer vom Wrack über das Lager bis zum letzten Unterschlupf: eine rote Rauchfahne markiert jeden Ort, und der Signalmodus des Tiefenscanners (beim Scannen schleichen) hört die Transponder.",
				"Öt expedíció veszett oda a tiéd előtt: a Holdon, a Marson, az Európán, a Titanon és a Proxima d-n. Kövess egyet a roncstól a táborig, a végső menedékig: minden helyszínt vörös füstcsóva jelöl, a mélységi szkenner jelkereső módja (lopakodva szkennelj) pedig hallja a transzpondereket.");
		add(rows, "comms.intersolarsystem.received",
				"[%s · %s s]",
				"[%s · %s s]",
				"[%s · %s mp]");
		add(rows, "comms.intersolarsystem.sent",
				"Transmitting; light time to",
				"Wird gesendet; Lichtlaufzeit zu",
				"Adás; a fény ennyi idő alatt ér el:");
		add(rows, "comms.intersolarsystem.leg",
				"%s (%s): %s s",
				"%s (%s): %s s",
				"%s (%s): %s mp");
		add(rows, "comms.intersolarsystem.here",
				"Comms from %s. Delays to the crew (felt / real light time):",
				"Funk von %s. Verzögerung zur Crew (gefühlt / echte Lichtlaufzeit):",
				"Adás innen: %s. Késés a legénységig (érzett / valódi fényidő):");
		add(rows, "comms.intersolarsystem.row",
				"  %s on %s: %s s (light: %s)",
				"  %s auf %s: %s s (Licht: %s)",
				"  %s (%s): %s mp (fény: %s)");
		add(rows, "comms.intersolarsystem.world",
				"  %s: %s s (light: %s)",
				"  %s: %s s (Licht: %s)",
				"  %s: %s mp (fény: %s)");
		add(rows, "comms.intersolarsystem.real_s",
				"%s s",
				"%s s",
				"%s mp");
		add(rows, "comms.intersolarsystem.real_m",
				"%s min",
				"%s min",
				"%s perc");
		add(rows, "comms.intersolarsystem.real_h",
				"%s h",
				"%s h",
				"%s óra");
		add(rows, "comms.intersolarsystem.real_d",
				"%s days",
				"%s Tage",
				"%s nap");
		add(rows, "comms.intersolarsystem.real_y",
				"%s years",
				"%s Jahre",
				"%s év");
		add(rows, "block.intersolarsystem.weathered_concrete",
				"Weathered Concrete",
				"Verwitterter Beton",
				"Mállott beton");
		add(rows, "block.intersolarsystem.streaked_concrete",
				"Streaked Concrete",
				"Verschmierter Beton",
				"Csíkos beton");
		add(rows, "block.intersolarsystem.worn_gray_concrete",
				"Worn Grey Concrete",
				"Abgenutzter grauer Beton",
				"Kopott szürke beton");
		add(rows, "block.intersolarsystem.stained_white_concrete",
				"Stained White Concrete",
				"Fleckiger weißer Beton",
				"Foltos fehér beton");
		add(rows, "block.intersolarsystem.weathered_bricks",
				"Weathered Bricks",
				"Verwitterte Ziegel",
				"Mállott tégla");
		add(rows, "block.intersolarsystem.rotten_planks",
				"Rotten Planks",
				"Morsche Bretter",
				"Korhadt deszka");
		add(rows, "block.intersolarsystem.dusty_glass",
				"Dusty Glass",
				"Staubiges Glas",
				"Poros üveg");
		add(rows, "block.intersolarsystem.scorched_hull",
				"Scorched Hull Plating",
				"Versengte Hüllenplatte",
				"Megperzselt hajótest");
		add(rows, "tooltip.intersolarsystem.scrap_sensor",
				"Use: it listens for the nearest ruin (bunker, wreck, colony, lab...) within about 640 blocks and sets the compass strip on it. Standing in one, it points on to the next of another kind. 64 uses; recharge with a battery cell.",
				"Benutzen: lauscht nach der nächsten Ruine (Bunker, Wrack, Kolonie, Labor...) im Umkreis von etwa 640 Blöcken und stellt den Kompassstreifen darauf ein. Steht man in einer, zeigt er zur nächsten anderer Art. 64 Einsätze; mit einer Akkuzelle aufladen.",
				"Használat: a legközelebbi romot (bunker, roncs, kolónia, labor...) keresi kb. 640 blokkon belül, és ráállítja az iránytűsávot. Ha már egyben állsz, a következő, másféle felé mutat. 64 használat; akkucellával tölthető.");
		add(rows, "sensor.intersolarsystem.flat",
				"The sensor is flat: charge it with a battery cell at a crafting table.",
				"Der Sensor ist leer: an der Werkbank mit einer Akkuzelle aufladen.",
				"Az érzékelő lemerült: töltsd fel egy akkucellával a barkácsasztalnál.");
		add(rows, "sensor.intersolarsystem.here",
				"Scrap sensor: you are at the %s.",
				"Schrottsensor: du bist bei: %s.",
				"Roncsérzékelő: itt vagy: %s.");
		add(rows, "sensor.intersolarsystem.found",
				"Scrap sensor: %s, %s m %s.",
				"Schrottsensor: %s, %s m Richtung %s.",
				"Roncsérzékelő: %s, %s m-re, %s felé.");
		add(rows, "sensor.intersolarsystem.nothing",
				"Scrap sensor: only static. Nothing to salvage within its reach here.",
				"Schrottsensor: nur Rauschen. In Reichweite gibt es hier nichts zu bergen.",
				"Roncsérzékelő: csak zúgás. Itt a hatótávon belül nincs mit kimenteni.");
		add(rows, "ruin.intersolarsystem.airport",
				"airport",
				"Flughafen",
				"repülőtér");
		add(rows, "ruin.intersolarsystem.barracks",
				"barracks",
				"Kaserne",
				"laktanya");
		add(rows, "ruin.intersolarsystem.bunker_large",
				"large bunker",
				"großer Bunker",
				"nagy bunker");
		add(rows, "ruin.intersolarsystem.bunker_network",
				"bunker network",
				"Bunkernetz",
				"bunkerhálózat");
		add(rows, "ruin.intersolarsystem.bunker_small",
				"small bunker",
				"kleiner Bunker",
				"kis bunker");
		add(rows, "ruin.intersolarsystem.cargo_capsule",
				"cargo capsule",
				"Frachtkapsel",
				"teherkapszula");
		add(rows, "ruin.intersolarsystem.colony_burnt",
				"burnt colony",
				"abgebrannte Kolonie",
				"leégett kolónia");
		add(rows, "ruin.intersolarsystem.colony_frozen",
				"frozen colony",
				"gefrorene Kolonie",
				"fagyott kolónia");
		add(rows, "ruin.intersolarsystem.colony_overgrown",
				"overgrown colony",
				"überwucherte Kolonie",
				"benőtt kolónia");
		add(rows, "ruin.intersolarsystem.crashed_satellite",
				"crashed satellite",
				"abgestürzter Satellit",
				"lezuhant műhold");
		add(rows, "ruin.intersolarsystem.dam",
				"dam",
				"Staudamm",
				"gát");
		add(rows, "ruin.intersolarsystem.dead_city",
				"dead city",
				"tote Stadt",
				"halott város");
		add(rows, "ruin.intersolarsystem.drone_site",
				"drone site",
				"Drohnenplatz",
				"drónállás");
		add(rows, "ruin.intersolarsystem.dry_shipwreck",
				"stranded shipwreck",
				"gestrandetes Schiffswrack",
				"kiszáradt hajóroncs");
		add(rows, "ruin.intersolarsystem.farmhouse",
				"farmhouse",
				"Bauernhaus",
				"tanya");
		add(rows, "ruin.intersolarsystem.hospital",
				"hospital",
				"Krankenhaus",
				"kórház");
		add(rows, "ruin.intersolarsystem.karman_spaceport",
				"Kármán spaceport",
				"Kármán-Raumhafen",
				"Kármán-űrkikötő");
		add(rows, "ruin.intersolarsystem.metro",
				"metro station",
				"U-Bahn-Station",
				"metróállomás");
		add(rows, "ruin.intersolarsystem.oasis_refuge",
				"oasis refuge",
				"Oasen-Zuflucht",
				"oázis-menedék");
		add(rows, "ruin.intersolarsystem.oil_pumpjack",
				"oil pumpjack",
				"Pferdekopfpumpe",
				"olajkút");
		add(rows, "ruin.intersolarsystem.radio_tower",
				"radio tower",
				"Funkturm",
				"rádiótorony");
		add(rows, "ruin.intersolarsystem.research_lab",
				"research lab",
				"Forschungslabor",
				"kutatólabor");
		add(rows, "ruin.intersolarsystem.research_station",
				"research station",
				"Forschungsstation",
				"kutatóállomás");
		add(rows, "ruin.intersolarsystem.rocket_stage",
				"fallen rocket stage",
				"abgestürzte Raketenstufe",
				"lezuhant rakétafokozat");
		add(rows, "ruin.intersolarsystem.seed_bank",
				"seed bank",
				"Saatgutbank",
				"magbank");
		add(rows, "ruin.intersolarsystem.solar_farm",
				"solar farm",
				"Solarpark",
				"naperőmű");
		add(rows, "ruin.intersolarsystem.space_center",
				"space center",
				"Raumfahrtzentrum",
				"űrközpont");
		add(rows, "ruin.intersolarsystem.survivor_camp",
				"survivor camp",
				"Überlebendenlager",
				"túlélőtábor");
		add(rows, "ruin.intersolarsystem.terraformer",
				"terraformer",
				"Terraformer",
				"terraformáló");
		add(rows, "ruin.intersolarsystem.verdant_lab",
				"Verdant lab",
				"Verdant-Labor",
				"Verdant-laboratórium");
		add(rows, "ruin.intersolarsystem.whale_skeleton",
				"whale skeleton",
				"Walskelett",
				"bálnacsontváz");
		add(rows, "objective.intersolarsystem.scrap_sensor",
				"Ears for the ruins",
				"Ohren für die Ruinen",
				"Fül a romokhoz");
		add(rows, "objective.intersolarsystem.scrap_sensor.desc",
				"Build a scrap sensor (a compass, salvaged wiring, two scrap metal, a battery cell). A click names the nearest ruin within about 640 blocks and sets the compass strip on it.",
				"Baue einen Schrottsensor (Kompass, geborgene Leitung, zwei Schrott, Akkuzelle). Ein Klick nennt die nächste Ruine im Umkreis von etwa 640 Blöcken und stellt den Kompassstreifen darauf ein.",
				"Építs roncsérzékelőt (iránytű, kibontott vezeték, két fémhulladék, akkucella). Egy kattintás megnevezi a legközelebbi romot kb. 640 blokkon belül, és ráállítja az iránytűsávot.");
		add(rows, "block.intersolarsystem.water_recycler",
				"Water Recycler",
				"Wasseraufbereiter",
				"Víz-újrahasznosító");
		add(rows, "block.intersolarsystem.power_panel",
				"Power Distribution Panel",
				"Energieverteiler",
				"Energiaelosztó pult");
		add(rows, "item.intersolarsystem.recycler_membrane",
				"Recycler Membrane",
				"Recyclermembran",
				"Újrahasznosító membrán");
		add(rows, "tooltip.intersolarsystem.recycler_membrane",
				"Use on the ship's water recycler: restores four levels of its membrane.",
				"Am Wasseraufbereiter des Schiffs benutzen: stellt vier Stufen seiner Membran her.",
				"A hajó víz-újrahasznosítóján használd: négy fokozatot ad vissza a membránjából.");
		add(rows, "tooltip.intersolarsystem.water_recycler",
				"Gives back 85%% of the crew's water in flight. Pour water in here: canisters, buckets, ice.",
				"Gibt im Flug 85%% des Wassers der Crew zurück. Wasser hier einfüllen: Kanister, Eimer, Eis.",
				"Repülés közben a legénység vizének 85%%-át visszaadja. Ide töltsd a vizet: kanna, vödör, jég.");
		add(rows, "tooltip.intersolarsystem.power_panel",
				"Shares the reactor's output between engine, shields, life support and the lab.",
				"Verteilt die Reaktorleistung auf Antrieb, Schilde, Lebenserhaltung und Labor.",
				"Elosztja a reaktor teljesítményét a hajtómű, a pajzs, az életfenntartás és a labor között.");
		add(rows, "message.intersolarsystem.machine.hint.water_recycler",
				"The membrane wears as it recycles; a recycler membrane restores four levels. Pour clean water, buckets or ice in to fill the tank; polluted water only through a working membrane.",
				"Die Membran nutzt sich beim Aufbereiten ab; eine Recyclermembran stellt vier Stufen her. Sauberes Wasser, Eimer oder Eis füllen den Tank; verschmutztes Wasser nur durch eine intakte Membran.",
				"A membrán kopik, ahogy dolgozik; egy újrahasznosító membrán négy fokozatot ad vissza. Tiszta víz, vödör vagy jég tölti a tartályt; szennyezett víz csak működő membránon át.");
		add(rows, "message.intersolarsystem.life.filter_spent",
				"The CO2 scrubber's last cartridge is spent: the air will thicken. Put an air filter into the life support unit.",
				"Die letzte Patrone des CO2-Wäschers ist verbraucht: die Luft wird dicker. Luftfilter in die Lebenserhaltung!",
				"A CO2-elnyelő utolsó patronja is elfogyott: sűrűsödni fog a levegő. Tegyél légszűrőt az életfenntartóba!");
		add(rows, "message.intersolarsystem.life.membrane_spent",
				"The water recycler's membrane is worn through: every drop drunk is lost now.",
				"Die Membran des Wasseraufbereiters ist durch: jeder Schluck ist jetzt verloren.",
				"Átkopott a víz-újrahasznosító membránja: mostantól minden korty elveszik.");
		add(rows, "message.intersolarsystem.life.water_low",
				"Water tank below 10%%. Ration, recycle, or find ice.",
				"Wassertank unter 10%%. Rationieren, aufbereiten oder Eis suchen.",
				"A víztartály 10%% alatt. Spórolj, hasznosíts újra, vagy keress jeget.");
		add(rows, "message.intersolarsystem.life.co2_high",
				"CO2 %s ppm: headache, heavy limbs. Check the scrubber and its power.",
				"CO2 %s ppm: Kopfschmerz, schwere Glieder. Wäscher und seine Energie prüfen.",
				"CO2 %s ppm: fejfájás, nehéz végtagok. Nézd meg az elnyelőt és az áramellátását.");
		add(rows, "message.intersolarsystem.life.thirsty",
				"The water tank is dry. Your mouth is sand.",
				"Der Wassertank ist leer. Dein Mund ist Sand.",
				"Kiszáradt a víztartály. A szád csupa homok.");
		add(rows, "message.intersolarsystem.life.no_membrane",
				"Polluted water needs a working membrane.",
				"Verschmutztes Wasser braucht eine intakte Membran.",
				"Szennyezett vízhez működő membrán kell.");
		add(rows, "message.intersolarsystem.life.tank_full",
				"The water tank is full.",
				"Der Wassertank ist voll.",
				"A víztartály tele van.");
		add(rows, "message.intersolarsystem.life.tank",
				"Water tank: %s / %s L",
				"Wassertank: %s / %s L",
				"Víztartály: %s / %s L");
		add(rows, "hud.intersolarsystem.ship.co2",
				"CO2 %s ppm",
				"CO2 %s ppm",
				"CO2 %s ppm");
		add(rows, "hud.intersolarsystem.ship.water",
				"Water %s/%s L",
				"Wasser %s/%s L",
				"Víz %s/%s L");
		add(rows, "panel.intersolarsystem.life.title",
				"Life Support: Air and Water",
				"Lebenserhaltung: Luft und Wasser",
				"Életfenntartás: levegő és víz");
		add(rows, "panel.intersolarsystem.life.sub",
				"Scrubber, recycler, tank and the plants aboard",
				"Wäscher, Aufbereiter, Tank und Pflanzen an Bord",
				"Elnyelő, újrahasznosító, tartály és a fedélzeti növények");
		add(rows, "panel.intersolarsystem.life.co2",
				"Cabin CO2: %s ppm (fine under 5000, sick over 10000, deadly over 20000)",
				"Kabinen-CO2: %s ppm (gut unter 5000, krank über 10000, tödlich über 20000)",
				"Kabin CO2: %s ppm (5000 alatt rendben, 10000 fölött rosszullét, 20000 fölött halálos)");
		add(rows, "panel.intersolarsystem.life.water",
				"Water tank: %s / %s L",
				"Wassertank: %s / %s L",
				"Víztartály: %s / %s L");
		add(rows, "panel.intersolarsystem.life.filters",
				"Scrubber cartridges: %s / %s (current one %s%% used)",
				"Wäscherpatronen: %s / %s (aktuelle %s%% verbraucht)",
				"Elnyelő-patronok: %s / %s (a mostani %s%%-ban elhasználva)");
		add(rows, "panel.intersolarsystem.life.membrane",
				"Recycler membrane: %s / %s (current level %s%% worn)",
				"Recyclermembran: %s / %s (aktuelle Stufe %s%% abgenutzt)",
				"Újrahasznosító membrán: %s / %s (a mostani fokozat %s%%-ban kopott)");
		add(rows, "panel.intersolarsystem.life.plants",
				"Crops on hydroponic trays aboard: %s (each takes CO2 in and grows faster under life support power)",
				"Pflanzen auf Hydroponikschalen an Bord: %s (jede nimmt CO2 auf und wächst schneller mit Lebenserhaltungsenergie)",
				"Növény a fedélzeti hidropóniás tálcákon: %s (mind nyel CO2-t, és gyorsabban nő életfenntartási árammal)");
		add(rows, "panel.intersolarsystem.life.hint",
				"Each person breathes 12 ppm a second and drinks 80 mL a second in flight. On the ground the cabin airs out.",
				"Jede Person atmet im Flug 12 ppm pro Sekunde aus und trinkt 80 mL pro Sekunde. Am Boden lüftet die Kabine.",
				"Repülés közben fejenként 12 ppm CO2 másodpercenként és 80 mL víz. A földön kiszellőzik a kabin.");
		add(rows, "panel.intersolarsystem.power.title",
				"Power Distribution",
				"Energieverteilung",
				"Energiaelosztás");
		add(rows, "panel.intersolarsystem.power.sub",
				"Reactor: %s units (fuel and energy %s%%) · in use: %s",
				"Reaktor: %s Einheiten (Treibstoff und Energie %s%%) · genutzt: %s",
				"Reaktor: %s egység (üzemanyag és energia %s%%) · kiosztva: %s");
		add(rows, "panel.intersolarsystem.power.overdrawn",
				"Overdrawn: %s of %s units. Every system gets a cut share.",
				"Überlastet: %s von %s Einheiten. Jedes System bekommt weniger.",
				"Túlterhelve: %s / %s egység. Minden rendszer arányosan kevesebbet kap.");
		add(rows, "panel.intersolarsystem.power.free",
				"%s units free.",
				"%s Einheiten frei.",
				"%s szabad egység.");
		add(rows, "panel.intersolarsystem.power.channel.engine",
				"Engine: %s",
				"Antrieb: %s",
				"Hajtómű: %s");
		add(rows, "panel.intersolarsystem.power.channel.shield",
				"Shields: %s",
				"Schilde: %s",
				"Pajzs: %s");
		add(rows, "panel.intersolarsystem.power.channel.life",
				"Life support: %s",
				"Lebenserhaltung: %s",
				"Életfenntartás: %s");
		add(rows, "panel.intersolarsystem.power.channel.lab",
				"Lab: %s",
				"Labor: %s",
				"Labor: %s");
		add(rows, "panel.intersolarsystem.power.effect.engine",
				"Flight pace: %s%%",
				"Fluggeschwindigkeit: %s%%",
				"Repülési tempó: %s%%");
		add(rows, "panel.intersolarsystem.power.effect.shield",
				"Meteor and flare damage: %s%%",
				"Meteor- und Flare-Schaden: %s%%",
				"Meteor- és napkitörés-sebzés: %s%%");
		add(rows, "panel.intersolarsystem.power.effect.life",
				"Scrubber, recycler and plant lights: %s%%",
				"Wäscher, Aufbereiter und Pflanzenlicht: %s%%",
				"Elnyelő, újrahasznosító és növényfény: %s%%");
		add(rows, "panel.intersolarsystem.power.effect.lab",
				"Lab analysers: %s%%",
				"Laboranalysatoren: %s%%",
				"Labor-elemzők: %s%%");
		add(rows, "panel.intersolarsystem.power.engine_wear",
				"Above 2 units the engine wears the reactor: fuel and energy drops a point a minute for each unit over.",
				"Über 2 Einheiten verschleißt der Antrieb den Reaktor: Treibstoff und Energie sinken pro Minute um einen Punkt je Einheit darüber.",
				"2 egység fölött a hajtómű koptatja a reaktort: percenként egy pont üzemanyag és energia minden plusz egységért.");
		add(rows, "panel.intersolarsystem.power.short.engine",
				"Engine",
				"Antrieb",
				"Hajtómű");
		add(rows, "panel.intersolarsystem.power.short.shield",
				"Shield",
				"Schild",
				"Pajzs");
		add(rows, "panel.intersolarsystem.power.short.life",
				"Life",
				"Leben",
				"Élet");
		add(rows, "panel.intersolarsystem.power.short.lab",
				"Lab",
				"Labor",
				"Labor");
		add(rows, "panel.intersolarsystem.power.plus",
				"%s +",
				"%s +",
				"%s +");
		add(rows, "panel.intersolarsystem.power.minus",
				"%s −",
				"%s −",
				"%s −");
		add(rows, "panel.intersolarsystem.power.no_power",
				"No reactor output left (or the share is at its top).",
				"Keine Reaktorleistung mehr frei (oder Anteil am Maximum).",
				"Nincs több szabad reaktorteljesítmény (vagy a csatorna csúcson van).");
		add(rows, "panel.intersolarsystem.power.at_zero",
				"That share is already at zero.",
				"Der Anteil ist schon bei null.",
				"Ez a csatorna már nullán áll.");
		add(rows, "item.intersolarsystem.corona_sampler",
				"Corona Sampler",
				"Koronasammler",
				"Korona-mintavevő");
		add(rows, "item.intersolarsystem.solar_plasma_crystal",
				"Solar Plasma Crystal",
				"Sonnenplasmakristall",
				"Napplazma-kristály");
		add(rows, "tooltip.intersolarsystem.corona_sampler",
				"Carry it on a Sun flyby: a pass under 2.2 solar radii scoops plasma that sets into crystals.",
				"Bei einem Sonnenvorbeiflug dabei haben: ein Durchgang unter 2,2 Sonnenradien schöpft Plasma, das zu Kristallen erstarrt.",
				"Vidd magaddal egy Nap-hintamanőverre: 2,2 napsugár alatti áthaladásnál plazmát merít, ami kristállyá dermed.");
		add(rows, "tooltip.intersolarsystem.solar_plasma_crystal",
				"Captured corona. Fills a reactor to the brim in one go.",
				"Eingefangene Korona. Füllt einen Reaktor auf einmal ganz.",
				"Befogott napkorona. Egyszerre csordultig tölt egy reaktort.");
		add(rows, "flyby.intersolarsystem.unknown",
				"Gravity assist past %s: the leg's start is not on record (an older course); not this time.",
				"Swing-by an %s: Start der Etappe nicht aufgezeichnet (alter Kurs); diesmal nicht.",
				"Hintamanőver: %s – a szakasz kezdete nincs naplózva (régi útvonal), most nem megy.");
		add(rows, "flyby.intersolarsystem.soon",
				"Gravity assist past %s: the window opens in %s%% of the leg.",
				"Swing-by an %s: das Fenster öffnet in %s%% der Etappe.",
				"Hintamanőver: %s – az ablak a szakasz %s%%-a múlva nyílik.");
		add(rows, "flyby.intersolarsystem.open",
				"Gravity assist past %s: the window is OPEN.",
				"Swing-by an %s: das Fenster ist OFFEN.",
				"Hintamanőver: %s – az ablak NYITVA.");
		add(rows, "flyby.intersolarsystem.how",
				"Aim the pass so the path leaves towards the destination; lower turns harder but runs through heat and radiation. Burn deep in the well.",
				"Den Durchgang so zielen, dass die Bahn zum Ziel abgeht; tiefer dreht stärker, aber durch Hitze und Strahlung. Tief im Schwerefeld zünden.",
				"Úgy célozd az áthaladást, hogy a pálya a cél felé hagyja el; mélyebben erősebben fordul, de hőn és sugárzáson át vezet. A gravitációs kút mélyén gyújts.");
		add(rows, "flyby.intersolarsystem.fly",
				"Fly the %s pass",
				"%s-Vorbeiflug steuern",
				"%s-hintamanőver repülése");
		add(rows, "flyby.intersolarsystem.missed",
				"The %s window has closed for this leg.",
				"Das %s-Fenster ist für diese Etappe zu.",
				"A(z) %s-ablak erre a szakaszra bezárult.");
		add(rows, "flyby.intersolarsystem.done",
				"The %s pass was flown on this leg.",
				"Der %s-Vorbeiflug ist auf dieser Etappe geflogen.",
				"A(z) %s-hintamanőver erre a szakaszra megvolt.");
		add(rows, "flyby.intersolarsystem.crashed",
				"The pass dropped into %s's grip: emergency burn, power lines overloaded. No time saved.",
				"Der Durchgang fiel in den Griff von %s: Notzündung, Leitungen überlastet. Keine Zeit gespart.",
				"Az áthaladás %s szorításába zuhant: vészgyújtás, túlterhelt vezetékek. Nincs időnyereség.");
		add(rows, "flyby.intersolarsystem.result",
				"%s pass: closest %s radii, turned %s° of %s°, burn %s%% efficient. %s min saved.",
				"%s-Durchgang: nächster Punkt %s Radien, %s° von %s° gedreht, Zündung %s%% wirksam. %s min gespart.",
				"%s-áthaladás: legközelebb %s sugár, %s° fordulás (cél %s°), gyújtás %s%%-os. %s perc nyereség.");
		add(rows, "flyby.intersolarsystem.aerobrake",
				"The pass grazed %s's atmosphere: the hull glowed, the coolant boiled.",
				"Der Durchgang streifte die Atmosphäre von %s: der Rumpf glühte, das Kühlmittel kochte.",
				"Az áthaladás súrolta %s légkörét: izzott a burok, felforrt a hűtőfolyadék.");
		add(rows, "flyby.intersolarsystem.corona_heat",
				"Inside %s's corona: radiators at their limit, coolant boiling.",
				"In der Korona von %s: Radiatoren am Limit, Kühlmittel kocht.",
				"%s koronájában: a radiátorok a határon, forr a hűtőfolyadék.");
		add(rows, "flyby.intersolarsystem.ring_hit",
				"Ring particles rattled the hull: a breach somewhere aft.",
				"Ringteilchen prasselten auf den Rumpf: irgendwo achtern ein Leck.",
				"Gyűrűrészecskék kopogtak a burkon: valahol hátul lék.");
		add(rows, "flyby.intersolarsystem.dose",
				"Everyone aboard took about %s mSv in the belts.",
				"Alle an Bord bekamen in den Gürteln etwa %s mSv ab.",
				"A fedélzeten mindenki nagyjából %s mSv-et kapott a sugárövekben.");
		add(rows, "flyby.intersolarsystem.sampled",
				"The corona sampler came back glowing: %s solar plasma crystals.",
				"Der Koronasammler kam glühend zurück: %s Sonnenplasmakristalle.",
				"Izzva tért vissza a korona-mintavevő: %s napplazma-kristály.");
		add(rows, "flyby.intersolarsystem.no_sampler",
				"Close enough to scoop the corona; with a corona sampler aboard it would have.",
				"Nah genug, um Korona zu schöpfen; mit einem Koronasammler an Bord hätte es geklappt.",
				"Elég közel voltatok a koronához; egy korona-mintavevővel merítettetek volna.");
		add(rows, "screen.intersolarsystem.flyby.title",
				"Gravity Assist: %s",
				"Swing-by: %s",
				"Hintamanőver: %s");
		add(rows, "screen.intersolarsystem.flyby.hint",
				"Aim the approach, then fly it: hold space to burn",
				"Anflug zielen, dann fliegen: Leertaste hält die Zündung",
				"Célozd be a megközelítést, aztán repüld: szóköz = gyújtás");
		add(rows, "screen.intersolarsystem.flyby.target",
				"destination",
				"Ziel",
				"cél");
		add(rows, "screen.intersolarsystem.flyby.aim",
				"Closest pass %s radii · turn %s° (wanted %s°)",
				"Nächster Punkt %s Radien · Drehung %s° (gesucht %s°)",
				"Legközelebb %s sugár · fordulás %s° (cél %s°)");
		add(rows, "screen.intersolarsystem.flyby.crash_warning",
				"THIS PATH HITS THE BODY",
				"DIESE BAHN TRIFFT DEN KÖRPER",
				"EZ A PÁLYA BECSAPÓDIK");
		add(rows, "screen.intersolarsystem.flyby.hazard_heat",
				"Grazes the atmosphere: heat",
				"Streift die Atmosphäre: Hitze",
				"Súrolja a légkört: hő");
		add(rows, "screen.intersolarsystem.flyby.hazard_corona",
				"Through the corona: heat and radiation",
				"Durch die Korona: Hitze und Strahlung",
				"A koronán át: hő és sugárzás");
		add(rows, "screen.intersolarsystem.flyby.hazard_ring",
				"Crosses the rings: debris",
				"Kreuzt die Ringe: Trümmer",
				"Átszeli a gyűrűket: törmelék");
		add(rows, "screen.intersolarsystem.flyby.hazard_rad",
				"Through the radiation belts",
				"Durch die Strahlungsgürtel",
				"A sugárövezeten át");
		add(rows, "screen.intersolarsystem.flyby.hazard_clear",
				"Clear of hazards",
				"Frei von Gefahren",
				"Veszélytelen");
		add(rows, "screen.intersolarsystem.flyby.keys_aim",
				"Up/Down: aim (Shift: fine) · Enter: commit · Esc: not now",
				"Hoch/Runter: zielen (Shift: fein) · Enter: los · Esc: nicht jetzt",
				"Fel/Le: célzás (Shift: finom) · Enter: indulás · Esc: most nem");
		add(rows, "screen.intersolarsystem.flyby.flying",
				"Distance %s radii · speed %s",
				"Abstand %s Radien · Tempo %s",
				"Távolság %s sugár · sebesség %s");
		add(rows, "screen.intersolarsystem.flyby.keys_fly",
				"Space: burn (fuel bar)",
				"Leertaste: zünden (Tankanzeige)",
				"Szóköz: gyújtás (üzemanyagcsík)");
		add(rows, "screen.intersolarsystem.flyby.done",
				"Closest %s radii · turn %s°/%s° · burn %s%% · saves %s%% of the rest of the leg",
				"Nächster %s Radien · Drehung %s°/%s° · Zündung %s%% · spart %s%% der Restetappe",
				"Legközelebb %s sugár · fordulás %s°/%s° · gyújtás %s%% · a hátralévő út %s%%-át spórolja");
		add(rows, "screen.intersolarsystem.flyby.crashed",
				"Too low: %s radii. Emergency burn. (turn %s°/%s°, burn %s%%, saving %s%%)",
				"Zu tief: %s Radien. Notzündung. (Drehung %s°/%s°, Zündung %s%%, %s%%)",
				"Túl mély: %s sugár. Vészgyújtás. (fordulás %s°/%s°, gyújtás %s%%, %s%%)");
		add(rows, "screen.intersolarsystem.flyby.sampler",
				"Corona sampler aboard: under 2.2 radii it scoops plasma.",
				"Koronasammler an Bord: unter 2,2 Radien schöpft er Plasma.",
				"Korona-mintavevő a fedélzeten: 2,2 sugár alatt plazmát merít.");
		add(rows, "screen.intersolarsystem.flyby.no_sampler",
				"No corona sampler aboard.",
				"Kein Koronasammler an Bord.",
				"Nincs korona-mintavevő a fedélzeten.");
		add(rows, "screen.intersolarsystem.flyby.close",
				"Enter or Esc: close",
				"Enter oder Esc: schließen",
				"Enter vagy Esc: bezárás");
		add(rows, "codex.intersolarsystem.tab.log",
				"Log %s",
				"Logbuch %s",
				"Napló %s");
		add(rows, "codex.intersolarsystem.log_entry",
				"Log entry %s",
				"Logeintrag %s",
				"Naplóbejegyzés %s");
		add(rows, "log.intersolarsystem.stamp",
				"Day %s, %s",
				"Tag %s, %s",
				"%s. nap, %s");
		add(rows, "log.intersolarsystem.depart",
				"The mothership left %s for %s (about %s minutes).",
				"Das Mutterschiff verließ %s Richtung %s (etwa %s Minuten).",
				"Az anyahajó elindult: %s → %s (nagyjából %s perc).");
		add(rows, "log.intersolarsystem.arrive",
				"The mothership reached %s.",
				"Das Mutterschiff erreichte %s.",
				"Az anyahajó megérkezett: %s.");
		add(rows, "log.intersolarsystem.flyby",
				"Gravity assist past %s: %s%% of the rest of the leg saved.",
				"Swing-by an %s: %s%% der Restetappe gespart.",
				"Hintamanőver %s mellett: a hátralévő út %s%%-a megspórolva.");
		add(rows, "log.intersolarsystem.flyby_abort",
				"Gravity assist past %s went wrong: emergency burn (%s%%).",
				"Swing-by an %s ging schief: Notzündung (%s%%).",
				"A(z) %s melletti hintamanőver balul sült el: vészgyújtás (%s%%).");
		add(rows, "body.intersolarsystem.sun",
				"the Sun",
				"die Sonne",
				"a Nap");
		add(rows, "body.intersolarsystem.rime",
				"Rime (Toliman's moon)",
				"Rime (Tolimans Mond)",
				"Rime (a Toliman holdja)");
		add(rows, "body.intersolarsystem.hollow",
				"Hollow (Alpha Centauri B)",
				"Hollow (Alpha Centauri B)",
				"Hollow (Alfa Centauri B)");
		add(rows, "mothership.intersolarsystem.place.sun_orbit",
				"close solar orbit",
				"enge Sonnenumlaufbahn",
				"szoros napkörüli pálya");
		add(rows, "mothership.intersolarsystem.place.rime_orbit",
				"Rime orbit",
				"Rime-Umlaufbahn",
				"Rime pálya");
		add(rows, "mothership.intersolarsystem.place.hollow_orbit",
				"Hollow orbit",
				"Hollow-Umlaufbahn",
				"Hollow pálya");
		add(rows, "site.intersolarsystem.sun.helios_observatory",
				"Helios Observatory",
				"Helios-Observatorium",
				"Héliosz obszervatórium");
		add(rows, "site.intersolarsystem.rime.ice_well",
				"Ice Well",
				"Eisbrunnen",
				"Jégkút");
		add(rows, "site.intersolarsystem.hollow.worm_watch",
				"Worm Watch",
				"Wurmwacht",
				"Féregőrség");
		add(rows, "block.intersolarsystem.sunshield_tile",
				"Sunshield Tile",
				"Sonnenschild-Kachel",
				"Napvédő csempe");
		add(rows, "block.intersolarsystem.scorched_sunshield",
				"Scorched Sunshield Tile",
				"Versengte Sonnenschild-Kachel",
				"Megperzselt napvédő csempe");
		add(rows, "block.intersolarsystem.heliostat_mirror",
				"Heliostat Mirror",
				"Heliostat-Spiegel",
				"Heliosztát-tükör");
		add(rows, "block.intersolarsystem.rime_ice",
				"Rime Ice",
				"Raureif-Eis",
				"Zúzmarajég");
		add(rows, "block.intersolarsystem.rime_frost",
				"Rime Frost",
				"Raureif",
				"Zúzmara");
		add(rows, "block.intersolarsystem.brine_vein_ice",
				"Brine-Veined Ice",
				"Soleadriges Eis",
				"Sóeres jég");
		add(rows, "block.intersolarsystem.abyssal_ooze",
				"Abyssal Ooze",
				"Tiefseeschlamm",
				"Mélytengeri iszap");
		add(rows, "block.intersolarsystem.glow_reef",
				"Glow Reef",
				"Leuchtriff",
				"Világító zátony");
		add(rows, "block.intersolarsystem.hollow_basalt",
				"Hollow Basalt",
				"Höhlenbasalt",
				"Üregbazalt");
		add(rows, "block.intersolarsystem.cave_moss",
				"Cave Moss",
				"Höhlenmoos",
				"Barlangi moha");
		add(rows, "block.intersolarsystem.glowcap",
				"Glowcap",
				"Leuchtkappe",
				"Fénykalap");
		add(rows, "block.intersolarsystem.singing_crystal",
				"Singing Crystal",
				"Singender Kristall",
				"Éneklő kristály");
		add(rows, "block.intersolarsystem.burrow_silt",
				"Burrow Silt",
				"Grabschlick",
				"Járatiszap");
		add(rows, "item.intersolarsystem.singing_crystal_shard",
				"Singing Crystal Shard",
				"Splitter des singenden Kristalls",
				"Éneklő kristályszilánk");
		add(rows, "item.intersolarsystem.reef_polyp",
				"Glow Reef Polyp",
				"Leuchtriff-Polyp",
				"Világító zátonypolip");
		add(rows, "item.intersolarsystem.resonator_crystal",
				"Resonator Crystal",
				"Resonatorkristall",
				"Rezonátorkristály");
		add(rows, "tooltip.intersolarsystem.resonator_crystal",
				"Grown at the lab bench from 3 singing crystal shards. The heart of a sonic deterrent.",
				"Am Labortisch aus 3 Splittern singenden Kristalls gezüchtet. Das Herz eines Schallabwehrgeräts.",
				"A laborpadon növesztve 3 éneklő kristályszilánkból. A hangriasztó szíve.");
		add(rows, "lab.intersolarsystem.need_shards",
				"The growth cell needs %s singing crystal shards.",
				"Die Zuchtzelle braucht %s Splitter singenden Kristalls.",
				"A növesztő cellának %s éneklő kristályszilánk kell.");
		add(rows, "lab.intersolarsystem.known",
				"Already analysed: its codex entry is written.",
				"Bereits analysiert: der Kodexeintrag steht.",
				"Már elemezve: a kódexbejegyzés megvan.");
		add(rows, "lab.intersolarsystem.spectrum_fail",
				"The spectrum does not match: the sample burnt away for nothing. Try another.",
				"Das Spektrum passt nicht: die Probe ist umsonst verbrannt. Versuch eine andere.",
				"A spektrum nem egyezik: a minta hiába égett el. Próbálj egy másikat.");
		add(rows, "lab.intersolarsystem.spectrum_exact",
				"Analysis of %s: %s. Exact match, written to the codex.",
				"Analyse von %s: %s. Genaue Übereinstimmung, im Kodex vermerkt.",
				"%s elemzése: %s. Pontos egyezés, beírva a kódexbe.");
		add(rows, "lab.intersolarsystem.spectrum_rough",
				"Analysis of %s: %s. The elements are right, the calibration was off; written to the codex.",
				"Analyse von %s: %s. Die Elemente stimmen, die Kalibrierung nicht; im Kodex vermerkt.",
				"%s elemzése: %s. Az elemek stimmelnek, a kalibráció pontatlan volt; beírva a kódexbe.");
		add(rows, "lab.intersolarsystem.vael_element",
				"The lines of an element no Earth table knows. The ship's computer files it under Ψ, as the Vael write it.",
				"Die Linien eines Elements, das keine irdische Tabelle kennt. Der Bordcomputer legt es unter Ψ ab, wie die Vael es schreiben.",
				"Egy elem vonalai, amit egyetlen földi táblázat sem ismer. A hajó számítógépe Ψ alatt iktatja, ahogy a vaelek írják.");
		add(rows, "lab.intersolarsystem.crystal_good",
				"A clear resonator crystal (lattice %s%%). It hums in your hand.",
				"Ein klarer Resonatorkristall (Gitter %s%%). Er summt in deiner Hand.",
				"Tiszta rezonátorkristály (rács %s%%). Zümmög a kezedben.");
		add(rows, "lab.intersolarsystem.crystal_cracked",
				"The crystal cracked (lattice %s%%). One shard saved from the melt.",
				"Der Kristall ist gesprungen (Gitter %s%%). Ein Splitter aus der Schmelze gerettet.",
				"A kristály megrepedt (rács %s%%). Egy szilánkot sikerült kimenteni.");
		add(rows, "lab.intersolarsystem.crystal_ruined",
				"The melt went cloudy (lattice %s%%): the shards are lost.",
				"Die Schmelze wurde trüb (Gitter %s%%): die Splitter sind verloren.",
				"Az olvadék bezavarosodott (rács %s%%): a szilánkok elvesztek.");
		add(rows, "lab.intersolarsystem.crystal_cancelled",
				"Growth cell stopped before the melt: the shards are untouched.",
				"Zuchtzelle vor dem Schmelzen gestoppt: die Splitter sind unberührt.",
				"A növesztő cella leállítva olvasztás előtt: a szilánkok épek.");
		add(rows, "screen.intersolarsystem.spectrum.title",
				"Spectrograph",
				"Spektrograph",
				"Spektrográf");
		add(rows, "screen.intersolarsystem.spectrum.hint",
				"Match the reference lines to the sample's",
				"Bring die Referenzlinien mit denen der Probe zur Deckung",
				"Illeszd a referenciavonalakat a mintáéhoz");
		add(rows, "screen.intersolarsystem.spectrum.sample",
				"Sample (arc spectrum)",
				"Probe (Bogenspektrum)",
				"Minta (ívspektrum)");
		add(rows, "screen.intersolarsystem.spectrum.reference",
				"Reference, drift correction %s nm",
				"Referenz, Driftkorrektur %s nm",
				"Referencia, eltolás-korrekció %s nm");
		add(rows, "screen.intersolarsystem.spectrum.match",
				"Lines on the sample: %s%% of %s",
				"Linien auf der Probe: %s%% von %s",
				"Mintára eső vonalak: %s%% / %s");
		add(rows, "screen.intersolarsystem.spectrum.time",
				"Arc: %s s",
				"Bogen: %s s",
				"Ív: %s mp");
		add(rows, "screen.intersolarsystem.spectrum.keys",
				"1-0 - =: elements · ←/→: drift (Shift: fine) · Enter: write",
				"1-0 - =: Elemente · ←/→: Drift (Umschalt: fein) · Enter: eintragen",
				"1-0 - =: elemek · ←/→: eltolás (Shift: finom) · Enter: beírás");
		add(rows, "screen.intersolarsystem.spectrum.sent",
				"Analysis sent. Enter: close",
				"Analyse gesendet. Enter: schließen",
				"Elemzés elküldve. Enter: bezárás");
		add(rows, "screen.intersolarsystem.crystal.title",
				"Crystal growth cell",
				"Kristallzuchtzelle",
				"Kristálynövesztő cella");
		add(rows, "screen.intersolarsystem.crystal.hint",
				"Keep the melt in the band while it cools",
				"Halte die Schmelze im Band, während sie abkühlt",
				"Tartsd az olvadékot a sávban, amíg hűl");
		add(rows, "screen.intersolarsystem.crystal.countdown",
				"Melting the shards... %s",
				"Splitter schmelzen... %s",
				"Szilánkok olvasztása... %s");
		add(rows, "screen.intersolarsystem.crystal.status",
				"Melt %s °C (%s from the band's centre) · lattice %s%%",
				"Schmelze %s °C (%s von der Bandmitte) · Gitter %s%%",
				"Olvadék %s °C (%s a sáv közepétől) · rács %s%%");
		add(rows, "screen.intersolarsystem.crystal.keys",
				"↑: heater · ↓: cooling loop · Esc before the melt: cancel",
				"↑: Heizung · ↓: Kühlkreis · Esc vor dem Schmelzen: abbrechen",
				"↑: fűtés · ↓: hűtőkör · Esc olvasztás előtt: mégse");
		add(rows, "screen.intersolarsystem.crystal.done",
				"Growth finished: lattice %s%%. Enter: close",
				"Zucht beendet: Gitter %s%%. Enter: schließen",
				"Növesztés kész: rács %s%%. Enter: bezárás");
		add(rows, "screen.intersolarsystem.scope.title",
				"Telescope",
				"Teleskop",
				"Távcső");
		add(rows, "screen.intersolarsystem.scope.hint",
				"Aim, focus, expose, blink",
				"Ausrichten, fokussieren, belichten, blinken",
				"Célzás, élesítés, expozíció, villogtatás");
		add(rows, "screen.intersolarsystem.scope.aim",
				"Target's mark: %s fields away",
				"Zielmarke: %s Felder entfernt",
				"Célpont jele: %s mezőnyire");
		add(rows, "screen.intersolarsystem.scope.keys_aim",
				"Arrows: slew (Shift: fine) onto the yellow mark",
				"Pfeile: schwenken (Umschalt: fein) auf die gelbe Marke",
				"Nyilak: forgatás (Shift: finom) a sárga jelre");
		add(rows, "screen.intersolarsystem.scope.focus",
				"Focus %s: make the stars points",
				"Fokus %s: mach die Sterne zu Punkten",
				"Fókusz %s: tedd a csillagokat ponttá");
		add(rows, "screen.intersolarsystem.scope.keys_focus",
				"↑/↓: focus (Shift: fine) · Enter: lock",
				"↑/↓: Fokus (Umschalt: fein) · Enter: festlegen",
				"↑/↓: fókusz (Shift: finom) · Enter: rögzítés");
		add(rows, "screen.intersolarsystem.scope.keys_expose",
				"Hold Space to expose; release in the green band",
				"Leertaste halten zum Belichten; im grünen Band loslassen",
				"Tartsd a Szóközt az expozícióhoz; a zöld sávban engedd el");
		add(rows, "screen.intersolarsystem.scope.blink",
				"Two plates hours apart: click the one object that moved",
				"Zwei Platten, Stunden auseinander: klick das eine Objekt, das sich bewegt hat",
				"Két lemez órák különbséggel: kattints az egyetlen elmozdult objektumra");
		add(rows, "screen.intersolarsystem.scope.blink_sun",
				"Two plates of the disc: click the spot that moved",
				"Zwei Platten der Scheibe: klick den Fleck, der gewandert ist",
				"Két lemez a korongról: kattints az elvándorolt foltra");
		add(rows, "screen.intersolarsystem.scope.keys_blink",
				"Click it, or Tab through the objects and Enter",
				"Klick es an, oder Tab durch die Objekte und Enter",
				"Kattints rá, vagy Tab-bal lépkedj és Enter");
		add(rows, "screen.intersolarsystem.scope.found",
				"Found it: the plate goes to the log.",
				"Gefunden: die Platte kommt ins Logbuch.",
				"Megvan: a lemez a naplóba kerül.");
		add(rows, "screen.intersolarsystem.scope.missed",
				"That one stood still: only noise.",
				"Das stand still: nur Rauschen.",
				"Az egy helyben állt: csak zaj.");
		add(rows, "screen.intersolarsystem.scope.close",
				"Enter: close",
				"Enter: schließen",
				"Enter: bezárás");
		add(rows, "space_crane.intersolarsystem.scope.observe",
				"Observe",
				"Beobachten",
				"Megfigyelés");
		add(rows, "scope.intersolarsystem.miss",
				"No find on these plates.",
				"Kein Fund auf diesen Platten.",
				"Nincs találat ezeken a lemezeken.");
		add(rows, "scope.intersolarsystem.again",
				"Catalogued, but this part of the sky was already surveyed today.",
				"Katalogisiert, aber dieser Himmelsteil wurde heute schon durchmustert.",
				"Katalogizálva, de ezt az égrészt ma már átvizsgálták.");
		add(rows, "scope.intersolarsystem.sunspot",
				"Sunspot group %s catalogued, as Helios' crew did to the end.",
				"Sonnenfleckengruppe %s katalogisiert, wie es die Helios-Besatzung bis zuletzt tat.",
				"A(z) %s. napfoltcsoport katalogizálva, ahogy a Héliosz legénysége tette a végsőkig.");
		add(rows, "scope.intersolarsystem.found",
				"New small body: %s. Its orbit goes to the catalogue.",
				"Neuer Kleinkörper: %s. Seine Bahn kommt in den Katalog.",
				"Új kisbolygó: %s. A pályája a katalógusba kerül.");
		add(rows, "log.intersolarsystem.lab",
				"Spectral analysis of %s: %s.",
				"Spektralanalyse von %s: %s.",
				"%s spektrálelemzése: %s.");
		add(rows, "log.intersolarsystem.crystal",
				"A resonator crystal grown in the lab (lattice %s%%).",
				"Ein Resonatorkristall im Labor gezüchtet (Gitter %s%%).",
				"Rezonátorkristály növesztve a laborban (rács %s%%).");
		add(rows, "log.intersolarsystem.scope_moon",
				"Blink comparison from Neptune's orbit: a dark moon nobody catalogued. Its orbit is in the navigator.",
				"Blinkvergleich von der Neptunbahn: ein dunkler Mond, den niemand katalogisiert hat. Seine Bahn ist im Navigator.",
				"Villogó összehasonlítás a Neptunusz pályájáról: egy sötét hold, amit senki sem katalogizált. A pályája a navigátorban.");
		add(rows, "log.intersolarsystem.scope_alpha",
				"From Proxima, the telescope resolved two worlds at Alpha Centauri: Rime and Hollow.",
				"Von Proxima aus löste das Teleskop zwei Welten bei Alpha Centauri auf: Rime und Hollow.",
				"A Proximáról a távcső két világot bontott fel az Alfa Centaurinál: Rime-ot és Hollow-t.");
		add(rows, "log.intersolarsystem.scope_sunspot",
				"Sunspot group %s catalogued from Helios.",
				"Sonnenfleckengruppe %s von Helios aus katalogisiert.",
				"A(z) %s. napfoltcsoport katalogizálva a Hélioszról.");
		add(rows, "log.intersolarsystem.scope_find",
				"New small body %s found from %s.",
				"Neuer Kleinkörper %s von %s aus gefunden.",
				"Új kisbolygó (%s) felfedezve innen: %s.");
		add(rows, "voyage.intersolarsystem.storm_warning",
				"SOLAR STORM: a coronal mass ejection is coming. Get into the shielded core by the hangar within %s seconds.",
				"SONNENSTURM: ein koronaler Massenauswurf kommt. In %s Sekunden in den abgeschirmten Kern beim Hangar!",
				"NAPVIHAR: koronakidobódás érkezik. %s másodpercen belül menj a hangár melletti árnyékolt magba!");
		add(rows, "voyage.intersolarsystem.storm_soon",
				"The storm front arrives in %s seconds. Into the core!",
				"Die Sturmfront trifft in %s Sekunden ein. In den Kern!",
				"A viharfront %s másodperc múlva ér ide. Be a magba!");
		add(rows, "voyage.intersolarsystem.storm_now",
				"The storm is on the hull. Stay in the shielded core.",
				"Der Sturm trifft den Rumpf. Bleibt im abgeschirmten Kern.",
				"A vihar eléri a hajótestet. Maradj az árnyékolt magban.");
		add(rows, "voyage.intersolarsystem.storm_exposed",
				"Unshielded: the storm is irradiating you!",
				"Ungeschützt: der Sturm bestrahlt dich!",
				"Árnyékolatlan helyen vagy: a vihar besugároz!");
		add(rows, "voyage.intersolarsystem.storm_over",
				"The storm has passed. It is safe to leave the core.",
				"Der Sturm ist vorüber. Der Kern kann verlassen werden.",
				"A vihar elvonult. Elhagyhatod a magot.");
		add(rows, "voyage.intersolarsystem.distress",
				"A faint distress beacon: a small cabin drifting nearby. It can be boarded from the helm.",
				"Ein schwaches Notsignal: eine kleine Kabine treibt in der Nähe. Vom Steuer aus andocken.",
				"Halvány vészjelzés: egy kis kabin sodródik a közelben. A hídról át lehet szállni.");
		add(rows, "voyage.intersolarsystem.boarded",
				"You cross over to the drifting cabin. The return collar takes you back.",
				"Du steigst in die treibende Kabine über. Der Rückkehrkragen bringt dich zurück.",
				"Átszállsz a sodródó kabinba. A visszatérő gallér visz vissza.");
		add(rows, "voyage.intersolarsystem.collar",
				"Back aboard the mothership.",
				"Zurück an Bord des Mutterschiffs.",
				"Vissza az anyahajó fedélzetén.");
		add(rows, "voyage.intersolarsystem.helm_distress",
				"A distress cabin is drifting alongside.",
				"Eine Notkabine treibt längsseits.",
				"Egy vészjelző kabin sodródik mellettünk.");
		add(rows, "voyage.intersolarsystem.helm_board",
				"Board the cabin",
				"Kabine betreten",
				"Átszállás a kabinba");
		add(rows, "voyage.intersolarsystem.helm_storm",
				"Solar storm: crew to the shielded core!",
				"Sonnensturm: Besatzung in den abgeschirmten Kern!",
				"Napvihar: mindenki az árnyékolt magba!");
		add(rows, "voyage.intersolarsystem.vents",
				"Something is nesting in the ventilation ducts. Air flow is dropping: send a vent drone in from the helm.",
				"In den Lüftungsschächten nistet etwas. Der Luftstrom sinkt: schick eine Schachtdrohne vom Steuer aus.",
				"Valami fészkel a szellőzőcsatornákban. Csökken a légáramlás: küldj be egy szellőző-drónt a hídról.");
		add(rows, "voyage.intersolarsystem.need_drone",
				"Hold a vent drone in your main hand.",
				"Halte eine Schachtdrohne in der Haupthand.",
				"Tarts szellőző-drónt a főkezedben.");
		add(rows, "voyage.intersolarsystem.vents_cleared",
				"Ducts cleared: %s crawlers stunned and flushed out. Air flow restored.",
				"Schächte gesäubert: %s Krabbler betäubt und ausgespült. Luftstrom wiederhergestellt.",
				"A csatornák tiszták: %s mászó elkábítva és kiöblítve. A légáramlás helyreállt.");
		add(rows, "voyage.intersolarsystem.drone_lost",
				"The drone went dark in the ducts (%s of %s crawlers down). Build another.",
				"Die Drohne ist in den Schächten verstummt (%s von %s Krabblern erledigt). Bau eine neue.",
				"A drón elnémult a csatornákban (%s/%s mászó leszedve). Építs újat.");
		add(rows, "voyage.intersolarsystem.drone_back",
				"The drone came back with the job unfinished (%s of %s crawlers down).",
				"Die Drohne kam zurück, die Arbeit unfertig (%s von %s Krabblern erledigt).",
				"A drón visszajött, de a munka félbemaradt (%s/%s mászó leszedve).");
		add(rows, "mothership.intersolarsystem.fault.vents",
				"Ventilation ducts infested",
				"Lüftungsschächte befallen",
				"Fertőzött szellőzőcsatornák");
		add(rows, "log.intersolarsystem.storm",
				"A solar storm swept over the ship.",
				"Ein Sonnensturm fegte über das Schiff.",
				"Napvihar söpört végig a hajón.");
		add(rows, "log.intersolarsystem.distress",
				"A distress beacon picked up: a drifting cabin.",
				"Ein Notsignal empfangen: eine treibende Kabine.",
				"Vészjelzést fogtunk: egy sodródó kabin.");
		add(rows, "log.intersolarsystem.vents_cleared",
				"The vent drone cleared the ducts (%s crawlers).",
				"Die Schachtdrohne säuberte die Schächte (%s Krabbler).",
				"A szellőző-drón kitisztította a csatornákat (%s mászó).");
		add(rows, "item.intersolarsystem.vent_drone",
				"Vent Drone",
				"Schachtdrohne",
				"Szellőző-drón");
		add(rows, "tooltip.intersolarsystem.vent_drone",
				"Sent into infested ducts from the helm. Steer it, stun the crawlers, bring it home.",
				"Wird vom Steuer aus in befallene Schächte geschickt. Steuern, Krabbler betäuben, heimbringen.",
				"A hídról küldhető a fertőzött csatornákba. Irányítsd, kábítsd el a mászókat, hozd vissza.");
		add(rows, "block.intersolarsystem.return_collar",
				"Return Collar",
				"Rückkehrkragen",
				"Visszatérő gallér");
		add(rows, "screen.intersolarsystem.vent.title",
				"Vent Drone",
				"Schachtdrohne",
				"Szellőző-drón");
		add(rows, "screen.intersolarsystem.vent.hint",
				"Clear the ducts, then back to the green panel",
				"Schächte säubern, dann zur grünen Klappe",
				"Tisztítsd ki a csatornákat, aztán a zöld panelhez");
		add(rows, "screen.intersolarsystem.vent.status",
				"Crawlers %s / %s",
				"Krabbler %s / %s",
				"Mászók %s / %s");
		add(rows, "screen.intersolarsystem.vent.keys",
				"W/S drive · A/D turn · Space: stun bolt",
				"W/S fahren · A/D drehen · Leertaste: Betäubung",
				"W/S menet · A/D fordul · Szóköz: kábítás");
		add(rows, "screen.intersolarsystem.vent.return",
				"All down. Back to the green panel!",
				"Alle erledigt. Zurück zur grünen Klappe!",
				"Mind lent. Vissza a zöld panelhez!");
		add(rows, "screen.intersolarsystem.vent.out",
				"The drone climbs out. Enter to close.",
				"Die Drohne klettert heraus. Enter zum Schließen.",
				"A drón kimászik. Enter a bezáráshoz.");
		add(rows, "screen.intersolarsystem.vent.lost",
				"Signal lost. Enter to close.",
				"Signal verloren. Enter zum Schließen.",
				"Elveszett a jel. Enter a bezáráshoz.");
		add(rows, "screen.intersolarsystem.vent.aborted",
				"Battery flat. Enter to close.",
				"Batterie leer. Enter zum Schließen.",
				"Lemerült az akku. Enter a bezáráshoz.");
		add(rows, "hibernation.intersolarsystem.title",
				"Hibernation pod",
				"Hibernationskapsel",
				"Hibernációs pod");
		add(rows, "hibernation.intersolarsystem.sub",
				"Cold sleep: a tenth of the air, a fraction of the food",
				"Kälteschlaf: ein Zehntel der Luft, ein Bruchteil der Nahrung",
				"Hidegalvás: a levegő tizede, az étel töredéke");
		add(rows, "hibernation.intersolarsystem.condition",
				"Pod condition: %s%%",
				"Zustand der Kapsel: %s%%",
				"A pod állapota: %s%%");
		add(rows, "hibernation.intersolarsystem.worn",
				"Worn: it may fault mid-sleep and throw the sleeper out sick. Repair it first.",
				"Verschlissen: sie kann im Schlaf ausfallen und den Schläfer krank auswerfen. Erst reparieren.",
				"Elhasznált: alvás közben meghibásodhat, és betegen dobja ki az alvót. Előbb javítsd meg.");
		add(rows, "hibernation.intersolarsystem.at_rest",
				"The mothership is at rest: sleeping only passes your own time.",
				"Das Mutterschiff liegt still: Schlaf vertreibt nur deine eigene Zeit.",
				"Az anyahajó áll: az alvás csak a saját idődet múlatja.");
		add(rows, "hibernation.intersolarsystem.travelling",
				"Under way: if everyone aboard sleeps, the voyage runs %s× as fast.",
				"Unterwegs: schlafen alle an Bord, vergeht die Reise %s-mal so schnell.",
				"Úton: ha mindenki alszik a fedélzeten, az út %s-szor gyorsabban telik.");
		add(rows, "hibernation.intersolarsystem.asleep",
				"Asleep: %s of %s aboard",
				"Im Schlaf: %s von %s an Bord",
				"Alszik: %s / %s fő");
		add(rows, "hibernation.intersolarsystem.occupied",
				"%s sleeps in this pod.",
				"%s schläft in dieser Kapsel.",
				"%s alszik ebben a podban.");
		add(rows, "hibernation.intersolarsystem.wake",
				"Wake %s",
				"%s wecken",
				"%s felébresztése");
		add(rows, "hibernation.intersolarsystem.sleep",
				"Lie down and sleep",
				"Hinlegen und schlafen",
				"Lefekvés és alvás");
		add(rows, "hibernation.intersolarsystem.repair_needs",
				"A repair kit restores the pod",
				"Ein Reparaturset stellt die Kapsel wieder her",
				"Egy javítókészlet helyrehozza a podot");
		add(rows, "hibernation.intersolarsystem.repair",
				"Repair (1 repair kit)",
				"Reparieren (1 Reparaturset)",
				"Javítás (1 javítókészlet)");
		add(rows, "hibernation.intersolarsystem.repaired",
				"The pod's seals and coolant lines are as good as new.",
				"Dichtungen und Kühlleitungen der Kapsel sind wie neu.",
				"A pod tömítései és hűtővezetékei újak lettek.");
		add(rows, "hibernation.intersolarsystem.too_hungry",
				"Too hungry to go under: eat first.",
				"Zu hungrig für den Kälteschlaf: erst essen.",
				"Túl éhes vagy a hidegalváshoz: előbb egyél.");
		add(rows, "hibernation.intersolarsystem.sleeping",
				"The lid seals and the cold comes in. Sneak to wake.",
				"Der Deckel schließt, die Kälte kommt. Schleichen zum Aufwachen.",
				"A fedél lezárul, jön a hideg. Lopakodj az ébredéshez.");
		add(rows, "hibernation.intersolarsystem.overlay",
				"Hibernating (%s min). Sneak to wake.",
				"Im Kälteschlaf (%s min). Schleichen zum Aufwachen.",
				"Hidegalvás (%s perc). Lopakodj az ébredéshez.");
		add(rows, "hibernation.intersolarsystem.woke.woken",
				"Someone opens your pod. You slept %s minutes.",
				"Jemand öffnet deine Kapsel. Du hast %s Minuten geschlafen.",
				"Valaki kinyitja a pododat. %s percet aludtál.");
		add(rows, "hibernation.intersolarsystem.woke.self",
				"You climb out of the cold after %s minutes.",
				"Nach %s Minuten steigst du aus der Kälte.",
				"%s perc után kimászol a hidegből.");
		add(rows, "hibernation.intersolarsystem.woke.hurt",
				"Pain drags you out of the sleep after %s minutes!",
				"Schmerz reißt dich nach %s Minuten aus dem Schlaf!",
				"A fájdalom %s perc után kiránt az alvásból!");
		add(rows, "hibernation.intersolarsystem.woke.arrival",
				"Arrival: the pod warms you up after %s minutes.",
				"Ankunft: die Kapsel wärmt dich nach %s Minuten auf.",
				"Megérkeztünk: a pod %s perc után felmelegít.");
		add(rows, "hibernation.intersolarsystem.woke.fault",
				"POD FAULT after %s minutes: you are thrown out sick and shaking.",
				"KAPSELFEHLER nach %s Minuten: du wirst krank und zitternd ausgeworfen.",
				"POD-HIBA %s perc után: betegen, reszketve kerülsz ki.");
		add(rows, "hibernation.intersolarsystem.woke.power",
				"POWER FAILURE after %s minutes: the pods dump their sleepers.",
				"STROMAUSFALL nach %s Minuten: die Kapseln werfen ihre Schläfer aus.",
				"ÁRAMSZÜNET %s perc után: a podok kidobják az alvókat.");
		add(rows, "log.intersolarsystem.sleep",
				"%s went into hibernation.",
				"%s ging in den Kälteschlaf.",
				"%s hibernálódott.");
		add(rows, "log.intersolarsystem.wake",
				"%s woke after %s minutes of cold sleep.",
				"%s wachte nach %s Minuten Kälteschlaf auf.",
				"%s felébredt %s perc hidegalvás után.");
		add(rows, "log.intersolarsystem.pod_fault",
				"A pod faulted: %s was thrown out sick.",
				"Eine Kapsel fiel aus: %s wurde krank ausgeworfen.",
				"Egy pod meghibásodott: %s betegen került ki.");
		add(rows, "log.intersolarsystem.all_asleep",
				"The whole crew is in cold sleep; the ship flies itself.",
				"Die ganze Besatzung schläft; das Schiff fliegt allein.",
				"Az egész legénység alszik; a hajó magától repül.");
		add(rows, "log.intersolarsystem.radio",
				"Radio: %s",
				"Funk: %s",
				"Rádió: %s");
		add(rows, "block.intersolarsystem.treadmill",
				"Harnessed Treadmill",
				"Laufband mit Gurtzeug",
				"Hevederes futópad");
		add(rows, "block.intersolarsystem.exercise_rig",
				"Resistance Rig",
				"Widerstandsgerät",
				"Ellenállásos edzőgép");
		add(rows, "exercise.intersolarsystem.rest",
				"Your muscles need rest: %s s.",
				"Deine Muskeln brauchen Ruhe: %s s.",
				"Az izmaidnak pihenés kell: %s mp.");
		add(rows, "exercise.intersolarsystem.hungry",
				"Too hungry to train.",
				"Zu hungrig zum Trainieren.",
				"Túl éhes vagy az edzéshez.");
		add(rows, "exercise.intersolarsystem.poor",
				"A sloppy session (%s%%): it did your body no good.",
				"Eine schlampige Einheit (%s%%): sie hat dem Körper nichts gebracht.",
				"Hanyag edzés (%s%%): semmit sem használt.");
		add(rows, "exercise.intersolarsystem.done.0",
				"A good run (%s%%): weightlessness wears you down far slower for %s minutes.",
				"Ein guter Lauf (%s%%): die Schwerelosigkeit zehrt %s Minuten lang viel langsamer.",
				"Jó futás (%s%%): %s percig sokkal lassabban gyengít a súlytalanság.");
		add(rows, "exercise.intersolarsystem.done.1",
				"A solid set (%s%%): weightlessness wears you down far slower for %s minutes.",
				"Ein solider Satz (%s%%): die Schwerelosigkeit zehrt %s Minuten lang viel langsamer.",
				"Erős sorozat (%s%%): %s percig sokkal lassabban gyengít a súlytalanság.");
		add(rows, "screen.intersolarsystem.workout.title.0",
				"Treadmill",
				"Laufband",
				"Futópad");
		add(rows, "screen.intersolarsystem.workout.title.1",
				"Resistance rig",
				"Widerstandsgerät",
				"Edzőgép");
		add(rows, "screen.intersolarsystem.workout.hint.0",
				"Stride with the belt: left, right, left...",
				"Lauf mit dem Band: links, rechts, links...",
				"Fuss a szalaggal: bal, jobb, bal...");
		add(rows, "screen.intersolarsystem.workout.hint.1",
				"Pull on the beat",
				"Zieh im Takt",
				"Húzz ütemre");
		add(rows, "screen.intersolarsystem.workout.heart",
				"Heart %s bpm",
				"Puls %s",
				"Pulzus %s");
		add(rows, "screen.intersolarsystem.workout.status",
				"Hits %s / %s · left %s · stumbles %s",
				"Treffer %s / %s · übrig %s · Stolperer %s",
				"Találat %s / %s · hátra %s · botlás %s");
		add(rows, "screen.intersolarsystem.workout.ready",
				"Get ready...",
				"Bereit machen...",
				"Készülj...");
		add(rows, "screen.intersolarsystem.workout.keys.0",
				"A: left foot · D: right foot, as each beat reaches the line",
				"A: linker Fuß · D: rechter Fuß, wenn der Schlag die Linie erreicht",
				"A: bal láb · D: jobb láb, amikor az ütem a vonalhoz ér");
		add(rows, "screen.intersolarsystem.workout.keys.1",
				"Space as each beat reaches the line",
				"Leertaste, wenn der Schlag die Linie erreicht",
				"Szóköz, amikor az ütem a vonalhoz ér");
		add(rows, "screen.intersolarsystem.workout.done",
				"Session over: %s%%. Enter to close.",
				"Einheit vorbei: %s%%. Enter zum Schließen.",
				"Edzés vége: %s%%. Enter a bezáráshoz.");
		add(rows, "radio.intersolarsystem.head",
				"[Radio · sent %s ago]",
				"[Funk · vor %s gesendet]",
				"[Rádió · %s ezelőtt küldték]");
		add(rows, "radio.intersolarsystem.age.s",
				"%s s",
				"%s s",
				"%s mp");
		add(rows, "radio.intersolarsystem.age.min",
				"%s min",
				"%s min",
				"%s perce");
		add(rows, "radio.intersolarsystem.age.h",
				"%s h",
				"%s h",
				"%s órája");
		add(rows, "radio.intersolarsystem.age.d",
				"%s days",
				"%s Tagen",
				"%s napja");
		add(rows, "radio.intersolarsystem.age.y",
				"%s years",
				"%s Jahren",
				"%s éve");
		add(rows, "radio.intersolarsystem.msg.inner.0",
				"Mission control: \"Telemetry nominal. The camp at the old dam says hello. Keep your filters clean.\"",
				"Missionskontrolle: „Telemetrie nominal. Das Lager am alten Damm grüßt. Haltet die Filter sauber.“",
				"Irányítás: „A telemetria rendben. A régi gátnál lévő tábor üdvözöl. Tartsátok tisztán a szűrőket.”");
		add(rows, "radio.intersolarsystem.msg.inner.1",
				"A child's voice, patched through the camp radio: \"Is it true you can see the whole Earth? Is it still blue?\"",
				"Eine Kinderstimme über den Lagerfunk: „Stimmt es, dass ihr die ganze Erde seht? Ist sie noch blau?“",
				"Gyerekhang a tábori rádión át: „Igaz, hogy látjátok az egész Földet? Még mindig kék?”");
		add(rows, "radio.intersolarsystem.msg.inner.2",
				"Weather bulletin from Earth: ash storms over the northern plains again. Nothing you can do from up there.",
				"Wetterbericht von der Erde: wieder Aschestürme über den nördlichen Ebenen. Von dort oben könnt ihr nichts tun.",
				"Időjárás a Földről: megint hamuviharok az északi síkságon. Onnan fentről úgysem tehettek semmit.");
		add(rows, "radio.intersolarsystem.msg.inner.3",
				"Mission control: \"Solar weather watch: the Sun is restless this week. Know where your shielded core is.\"",
				"Missionskontrolle: „Weltraumwetter: die Sonne ist diese Woche unruhig. Wisst, wo euer abgeschirmter Kern ist.“",
				"Irányítás: „Űridőjárás: a Nap nyugtalan a héten. Tudjátok, hol az árnyékolt mag.”");
		add(rows, "radio.intersolarsystem.msg.inner.4",
				"Someone at the camp plays a scratchy recording of an old song over the open channel, then signs off without a word.",
				"Jemand im Lager spielt eine kratzige Aufnahme eines alten Liedes über den offenen Kanal und meldet sich wortlos ab.",
				"Valaki a táborból lejátszik egy recsegő régi dalt a nyílt csatornán, aztán szó nélkül kilép.");
		add(rows, "radio.intersolarsystem.msg.belt.0",
				"Belt miners' net: \"Rock 2207 is ours, keep off. Unless you have coffee. Do you have coffee?\"",
				"Netz der Gürtel-Bergleute: „Brocken 2207 gehört uns, bleibt weg. Außer ihr habt Kaffee. Habt ihr Kaffee?“",
				"Övbányászok hálózata: „A 2207-es szikla a miénk, kerüljétek el. Hacsak nincs kávétok. Van kávétok?”");
		add(rows, "radio.intersolarsystem.msg.belt.1",
				"An automated beacon: \"Debris field ahead, bearing two-seven-zero. Navigation hazard. Repeat...\"",
				"Eine automatische Bake: „Trümmerfeld voraus, Peilung zwei-sieben-null. Navigationsgefahr. Wiederhole...“",
				"Automata jeladó: „Törmelékmező előttünk, irány kettő-hét-nulla. Navigációs veszély. Ismétlem...”");
		add(rows, "radio.intersolarsystem.msg.belt.2",
				"A tired miner: \"Third shift in a row. If anyone out there hears this, tell my sister in Lagos I'm fine.\"",
				"Ein müder Bergmann: „Dritte Schicht am Stück. Wer das hört, sagt meiner Schwester in Lagos, mir geht's gut.“",
				"Fáradt bányász: „Harmadik műszak egymás után. Ha valaki hallja, mondja meg a lagosi húgomnak, hogy jól vagyok.”");
		add(rows, "radio.intersolarsystem.msg.belt.3",
				"Mission control, faint: \"We lost the Ceres relay last night. You are on your own until it is back.\"",
				"Missionskontrolle, schwach: „Wir haben letzte Nacht das Ceres-Relais verloren. Bis es wieder läuft, seid ihr auf euch gestellt.“",
				"Irányítás, halkan: „Tegnap éjjel elvesztettük a Ceres-relét. Amíg vissza nem jön, magatokra vagytok utalva.”");
		add(rows, "radio.intersolarsystem.msg.belt.4",
				"Static, and under it someone counting slowly in a language nobody aboard knows.",
				"Rauschen, und darunter zählt jemand langsam in einer Sprache, die niemand an Bord kennt.",
				"Zúgás, alatta valaki lassan számol egy nyelven, amit senki sem ismer a fedélzeten.");
		add(rows, "radio.intersolarsystem.msg.giants.0",
				"Mission control: \"Your last report took forty minutes to reach us. We read it twice. Proud of you.\"",
				"Missionskontrolle: „Euer letzter Bericht brauchte vierzig Minuten bis zu uns. Wir haben ihn zweimal gelesen. Wir sind stolz.“",
				"Irányítás: „Az utolsó jelentésetek negyven perc alatt ért ide. Kétszer is elolvastuk. Büszkék vagyunk rátok.”");
		add(rows, "radio.intersolarsystem.msg.giants.1",
				"Jupiter's radio storms roar across every band for a minute: a sound like surf on a shore that does not exist.",
				"Jupiters Radiostürme dröhnen eine Minute lang über alle Bänder: wie Brandung an einer Küste, die es nicht gibt.",
				"A Jupiter rádióviharai egy percig minden sávon zúgnak: mint a hullámverés egy nem létező parton.");
		add(rows, "radio.intersolarsystem.msg.giants.2",
				"An old science buoy near Saturn, still dutifully sending ring-particle counts to an institute that closed long ago.",
				"Eine alte Forschungsboje bei Saturn schickt noch pflichtbewusst Ringteilchen-Zählungen an ein längst geschlossenes Institut.",
				"Egy régi kutatóbója a Szaturnusz mellett még mindig szorgalmasan küldi a gyűrűrészecske-számlálást egy rég bezárt intézetnek.");
		add(rows, "radio.intersolarsystem.msg.giants.3",
				"A survivors' broadcast from Earth, relayed by the camps: names and ages, read out one by one. It lasts a long time.",
				"Eine Überlebenden-Sendung von der Erde, von den Lagern weitergeleitet: Namen und Alter, einer nach dem anderen. Es dauert lange.",
				"Túlélők adása a Földről, a táborok továbbítják: nevek és életkorok, egyenként felolvasva. Sokáig tart.");
		add(rows, "radio.intersolarsystem.msg.giants.4",
				"Mission control: \"Check your pods before the long legs. A faulty pod is worse than no pod.\"",
				"Missionskontrolle: „Prüft eure Kapseln vor den langen Etappen. Eine defekte Kapsel ist schlimmer als keine.“",
				"Irányítás: „Ellenőrizzétek a podokat a hosszú szakaszok előtt. Egy hibás pod rosszabb, mint ha nincs.”");
		add(rows, "radio.intersolarsystem.msg.kuiper.0",
				"An ancient probe's carrier, barely above the noise: twenty watts from the other side of everything, still saying \"I am here\".",
				"Der Träger einer uralten Sonde, kaum über dem Rauschen: zwanzig Watt vom anderen Ende von allem, und immer noch „Ich bin hier“.",
				"Egy ősrégi szonda vivőjele, alig a zaj felett: húsz watt mindennek a túloldaláról, és még mindig azt mondja: „itt vagyok”.");
		add(rows, "radio.intersolarsystem.msg.kuiper.1",
				"Mission control, hours late: \"By the time you hear this we will have sent three more. Answer the last one.\"",
				"Missionskontrolle, Stunden zu spät: „Wenn ihr das hört, haben wir drei weitere gesendet. Antwortet auf die letzte.“",
				"Irányítás, órás késéssel: „Mire ezt halljátok, már hármat küldtünk utána. A legutolsóra válaszoljatok.”");
		add(rows, "radio.intersolarsystem.msg.kuiper.2",
				"A looping message from the Arcturus ark project: the boarding schedule for a launch that never happened.",
				"Eine Endlosschleife vom Arcturus-Arche-Projekt: der Einstiegsplan für einen Start, der nie stattfand.",
				"Végtelenített üzenet az Arcturus bárkaprojekttől: beszállási rend egy indításhoz, amely sosem történt meg.");
		add(rows, "radio.intersolarsystem.msg.kuiper.3",
				"A camp teacher reads a lesson about the Kuiper belt to her class, live, not knowing you are in it.",
				"Eine Lagerlehrerin liest ihrer Klasse live eine Lektion über den Kuipergürtel vor und weiß nicht, dass ihr darin seid.",
				"Egy tábori tanárnő élőben olvas fel egy leckét az osztályának a Kuiper-övről, nem tudva, hogy épp benne vagytok.");
		add(rows, "radio.intersolarsystem.msg.kuiper.4",
				"Nothing but the cosmic background, the oldest light there is, hissing softly in the speakers.",
				"Nichts als der kosmische Hintergrund, das älteste Licht, das es gibt, leise zischend in den Lautsprechern.",
				"Csak a kozmikus háttér, a létező legrégebbi fény, halkan sistereg a hangszórókban.");
		add(rows, "radio.intersolarsystem.msg.deep.0",
				"A message from home that left before you did: \"Good luck. We'll leave a light on.\" It is dated years ago.",
				"Eine Nachricht von zu Hause, die vor euch aufbrach: „Viel Glück. Wir lassen ein Licht an.“ Sie ist Jahre alt.",
				"Otthoni üzenet, amely még előttetek indult el: „Sok szerencsét. Égve hagyjuk a villanyt.” Évekkel ezelőtti.");
		add(rows, "radio.intersolarsystem.msg.deep.1",
				"A faint pulse from ahead, not from home: regular, patient, in a pattern the Vael would recognise.",
				"Ein schwacher Puls von vorn, nicht von zu Hause: regelmäßig, geduldig, in einem Muster, das die Vael erkennen würden.",
				"Halvány impulzus elölről, nem otthonról: szabályos, türelmes, olyan mintázatban, amit a vaelek felismernének.");
		add(rows, "radio.intersolarsystem.msg.deep.2",
				"Mission control, an old recording: the whole team singing badly at a launch party. Someone laughs at the end.",
				"Missionskontrolle, eine alte Aufnahme: das ganze Team singt schief auf einer Startfeier. Am Ende lacht jemand.",
				"Irányítás, régi felvétel: az egész csapat hamisan énekel egy indítási ünnepségen. A végén valaki nevet.");
		add(rows, "radio.intersolarsystem.msg.deep.3",
				"The receiver locks onto Earth's strongest beacon for a moment. By the time it left, the people who built it were already old.",
				"Der Empfänger rastet kurz auf die stärkste Bake der Erde ein. Als sie sendete, waren ihre Erbauer schon alt.",
				"A vevő egy pillanatra ráakad a Föld legerősebb jeladójára. Mire elindult, az építői már öregek voltak.");
		add(rows, "radio.intersolarsystem.msg.deep.4",
				"Silence on every band, for a long time. The ship's own hum has never sounded so loud.",
				"Stille auf allen Bändern, lange. Das eigene Brummen des Schiffs klang noch nie so laut.",
				"Csend minden sávon, sokáig. A hajó saját zúgása még sosem hallatszott ilyen hangosan.");
		add(rows, "block.intersolarsystem.arcade_cabinet",
				"Arcade Cabinet",
				"Spielautomat",
				"Árkádgép");
		add(rows, "item.intersolarsystem.arcade_joystick",
				"Arcade Stick",
				"Arcade-Steuerknüppel",
				"Árkád-joystick");
		add(rows, "item.intersolarsystem.crt_screen",
				"CRT Screen",
				"Röhrenbildschirm",
				"Katódsugárcsöves képernyő");
		add(rows, "item.intersolarsystem.cartridge_orbit_courier",
				"Cartridge: Orbit Courier",
				"Modul: Bahnkurier",
				"Kazetta: Pályafutár");
		add(rows, "item.intersolarsystem.cartridge_wreck_runner",
				"Cartridge: Wreck Runner",
				"Modul: Wrackläufer",
				"Kazetta: Roncsfutó");
		add(rows, "item.intersolarsystem.cartridge_hull_patcher",
				"Cartridge: Hull Patcher",
				"Modul: Hüllenflicker",
				"Kazetta: Burokfoltozó");
		add(rows, "arcade.intersolarsystem.title",
				"Arcade",
				"Spielautomat",
				"Árkádgép");
		add(rows, "arcade.intersolarsystem.sub",
				"Slot a cartridge in by using the cabinet with it",
				"Ein Modul einstecken: den Automaten damit benutzen",
				"Kazettát úgy tehetsz be, hogy azzal a kezedben használod a gépet");
		add(rows, "arcade.intersolarsystem.empty",
				"No cartridges. They turn up in old stores, stations and wrecks.",
				"Keine Module. Sie finden sich in alten Lagern, Stationen und Wracks.",
				"Nincs kazetta. Régi raktárakban, állomásokon és roncsokban akadnak.");
		add(rows, "arcade.intersolarsystem.game.orbit_courier",
				"Orbit Courier",
				"Bahnkurier",
				"Pályafutár");
		add(rows, "arcade.intersolarsystem.game.wreck_runner",
				"Wreck Runner",
				"Wrackläufer",
				"Roncsfutó");
		add(rows, "arcade.intersolarsystem.game.hull_patcher",
				"Hull Patcher",
				"Hüllenflicker",
				"Burokfoltozó");
		add(rows, "arcade.intersolarsystem.about.orbit_courier",
				"Real orbits: burn to climb or drop and reach the beacons.",
				"Echte Bahnen: zünden, um zu steigen oder zu sinken, und die Baken erreichen.",
				"Valódi pályák: gyújts, hogy emelkedj vagy süllyedj, és érd el a jeladókat.");
		add(rows, "arcade.intersolarsystem.about.wreck_runner",
				"Thread a spinning wreck on a salvage sled.",
				"Mit dem Bergeschlitten durch ein rotierendes Wrack.",
				"Mentőszánnal át egy forgó roncson.");
		add(rows, "arcade.intersolarsystem.about.hull_patcher",
				"Patch the holes before the pressure is gone.",
				"Flicke die Löcher, bevor der Druck weg ist.",
				"Foltozd be a lyukakat, mielőtt elfogy a nyomás.");
		add(rows, "arcade.intersolarsystem.no_scores",
				"No scores yet in this world.",
				"Noch keine Punkte in dieser Welt.",
				"Ebben a világban még nincs eredmény.");
		add(rows, "arcade.intersolarsystem.row",
				"%s. %s · %s",
				"%s. %s · %s",
				"%s. %s · %s");
		add(rows, "arcade.intersolarsystem.play",
				"Play %s",
				"%s spielen",
				"%s indítása");
		add(rows, "arcade.intersolarsystem.eject",
				"Eject the cartridges",
				"Module auswerfen",
				"Kazetták kivétele");
		add(rows, "arcade.intersolarsystem.inserted",
				"%s slots into the cabinet.",
				"%s rastet im Automaten ein.",
				"A(z) %s a gépbe került.");
		add(rows, "arcade.intersolarsystem.already",
				"That cartridge is already in.",
				"Dieses Modul steckt schon.",
				"Ez a kazetta már benne van.");
		add(rows, "arcade.intersolarsystem.record",
				"NEW RECORD: %s scored %s in %s!",
				"NEUER REKORD: %s erzielte %s in %s!",
				"ÚJ REKORD: %s %s pontot ért el ebben: %s!");
		add(rows, "arcade.intersolarsystem.placed",
				"%s points: place %s on the %s table.",
				"%s Punkte: Platz %s in der Tabelle von %s.",
				"%s pont: %s. hely a(z) %s táblázatán.");
		add(rows, "arcade.intersolarsystem.scored",
				"%s points in %s.",
				"%s Punkte in %s.",
				"%s pont: %s.");
		add(rows, "log.intersolarsystem.arcade_record",
				"%s set a new %s record: %s.",
				"%s stellte einen neuen Rekord in %s auf: %s.",
				"%s új rekordot állított fel (%s): %s.");
		add(rows, "screen.intersolarsystem.arcade.orbit.hint",
				"Burn prograde to climb, retrograde to drop",
				"Vorwärts zünden zum Steigen, rückwärts zum Sinken",
				"Menetirányban gyújts az emelkedéshez, ellene a süllyedéshez");
		add(rows, "screen.intersolarsystem.arcade.orbit.keys",
				"←/→ turn · ↑ burn · best %s",
				"←/→ drehen · ↑ zünden · Rekord %s",
				"←/→ fordulás · ↑ hajtómű · rekord %s");
		add(rows, "screen.intersolarsystem.arcade.orbit.status",
				"%s pts · %s parcels · %s s · v %s",
				"%s Pkt · %s Pakete · %s s · v %s",
				"%s pont · %s csomag · %s mp · v %s");
		add(rows, "screen.intersolarsystem.arcade.wreck.hint",
				"The hull spins: everything falls to the floor",
				"Der Rumpf rotiert: alles fällt zum Boden",
				"A hajótest forog: minden a padlóra esik");
		add(rows, "screen.intersolarsystem.arcade.wreck.keys",
				"Space: lift jet · best %s",
				"Leertaste: Hubdüse · Rekord %s",
				"Szóköz: emelőfúvóka · rekord %s");
		add(rows, "screen.intersolarsystem.arcade.wreck.status",
				"%s pts · %s m · %s scrap",
				"%s Pkt · %s m · %s Schrott",
				"%s pont · %s m · %s roncs");
		add(rows, "screen.intersolarsystem.arcade.hull.hint",
				"Click the holes (or arrows and space)",
				"Klicke die Löcher an (oder Pfeile und Leertaste)",
				"Kattints a lyukakra (vagy nyilak és Szóköz)");
		add(rows, "screen.intersolarsystem.arcade.hull.keys",
				"A wide tear takes two patches · best %s",
				"Ein breiter Riss braucht zwei Flicken · Rekord %s",
				"A széles szakadáshoz két folt kell · rekord %s");
		add(rows, "screen.intersolarsystem.arcade.hull.status",
				"%s pts · %s patches · pressure %s%%",
				"%s Pkt · %s Flicken · Druck %s%%",
				"%s pont · %s folt · nyomás %s%%");
		add(rows, "screen.intersolarsystem.arcade.over.time",
				"Shift over: %s points. Enter to close.",
				"Schicht vorbei: %s Punkte. Enter zum Schließen.",
				"Vége a műszaknak: %s pont. Enter a bezáráshoz.");
		add(rows, "screen.intersolarsystem.arcade.over.crash",
				"Crashed: %s points. Enter to close.",
				"Abgestürzt: %s Punkte. Enter zum Schließen.",
				"Becsapódás: %s pont. Enter a bezáráshoz.");
		add(rows, "screen.intersolarsystem.arcade.over.escape",
				"Lost to deep space: %s points. Enter to close.",
				"Im All verloren: %s Punkte. Enter zum Schließen.",
				"Elveszett a mélyűrben: %s pont. Enter a bezáráshoz.");
		add(rows, "screen.intersolarsystem.arcade.over.breach",
				"Section lost: %s points. Enter to close.",
				"Sektion verloren: %s Punkte. Enter zum Schließen.",
				"Elveszett a szekció: %s pont. Enter a bezáráshoz.");
		add(rows, "entity.intersolarsystem.deep_choir",
				"Deep Choir",
				"Tiefenchor",
				"Mély Kórus");
		add(rows, "entity.intersolarsystem.burrower",
				"Burrower",
				"Bohrwurm",
				"Mélyfúró");
		add(rows, "entity.intersolarsystem.brine_eel",
				"Brine Eel",
				"Soleaal",
				"Sósangolna");
		add(rows, "entity.intersolarsystem.cave_glider",
				"Cave Glider",
				"Höhlensegler",
				"Barlangi vitorlázó");
		add(rows, "item.intersolarsystem.deep_choir_spawn_egg",
				"Deep Choir Spawn Egg",
				"Tiefenchor-Spawn-Ei",
				"Mély Kórus idézőtojás");
		add(rows, "item.intersolarsystem.burrower_spawn_egg",
				"Burrower Spawn Egg",
				"Bohrwurm-Spawn-Ei",
				"Mélyfúró idézőtojás");
		add(rows, "item.intersolarsystem.brine_eel_spawn_egg",
				"Brine Eel Spawn Egg",
				"Soleaal-Spawn-Ei",
				"Sósangolna idézőtojás");
		add(rows, "item.intersolarsystem.cave_glider_spawn_egg",
				"Cave Glider Spawn Egg",
				"Höhlensegler-Spawn-Ei",
				"Barlangi vitorlázó idézőtojás");
		add(rows, "item.intersolarsystem.leviathan_scale",
				"Leviathan Scale",
				"Leviathanschuppe",
				"Leviatánpikkely");
		add(rows, "tooltip.intersolarsystem.leviathan_scale",
				"From the Deep Choir. Four make four blocks of scale plating.",
				"Vom Tiefenchor. Vier ergeben vier Schuppenpanzerblöcke.",
				"A Mély Kórusból. Négyből négy pikkelyburkolat-blokk lesz.");
		add(rows, "item.intersolarsystem.choir_pearl",
				"Choir Pearl",
				"Chorperle",
				"Kórusgyöngy");
		add(rows, "tooltip.intersolarsystem.choir_pearl",
				"From the Deep Choir's throat; it still hums. 12 steps of charge in a sonic deterrent (an hour).",
				"Aus der Kehle des Tiefenchors; sie summt noch. 12 Ladestufen im Schallabwehrgerät (eine Stunde).",
				"A Mély Kórus torkából; még most is zümmög. 12 töltésfok a hangriasztóban (egy óra).");
		add(rows, "item.intersolarsystem.burrower_tooth",
				"Burrower Tooth",
				"Bohrwurmzahn",
				"Mélyfúró-fog");
		add(rows, "tooltip.intersolarsystem.burrower_tooth",
				"From the Burrower's ring of teeth. The tooth blade is made from it.",
				"Aus dem Zahnkranz des Bohrwurms. Daraus wird die Zahnklinge.",
				"A Mélyfúró fogkoszorújából. Ebből készül a fogpenge.");
		add(rows, "item.intersolarsystem.worm_hide",
				"Worm Hide",
				"Wurmhaut",
				"Féregbőr");
		add(rows, "item.intersolarsystem.glider_membrane",
				"Glider Membrane",
				"Seglerhaut",
				"Vitorlázó-hártya");
		add(rows, "item.intersolarsystem.raw_brine_eel",
				"Raw Brine Eel",
				"Roher Soleaal",
				"Nyers sósangolna");
		add(rows, "item.intersolarsystem.cooked_brine_eel",
				"Cooked Brine Eel",
				"Gebratener Soleaal",
				"Sült sósangolna");
		add(rows, "item.intersolarsystem.hand_resonator",
				"Hand Resonator",
				"Handresonator",
				"Kézi rezonátor");
		add(rows, "tooltip.intersolarsystem.hand_resonator",
				"One pulse turns every giant within 20 blocks away for 15 s and throws back eels and gliders. 30 s to recover, 24 pulses.",
				"Ein Impuls vertreibt jeden Riesen im Umkreis von 20 Blöcken für 15 s und stößt Aale und Segler zurück. 30 s Erholung, 24 Impulse.",
				"Egy impulzus 15 mp-re elfordít minden óriást 20 blokkon belül, és visszalöki az angolnákat, vitorlázókat. 30 mp pihenő, 24 impulzus.");
		add(rows, "item.intersolarsystem.hand_resonator.pulse",
				"The pulse rolls out. Nothing big heard it.",
				"Der Impuls rollt hinaus. Nichts Großes hat ihn gehört.",
				"Az impulzus kigördül. Semmi nagy nem hallotta.");
		add(rows, "item.intersolarsystem.hand_resonator.heard",
				"The pulse rolls out: %s giant(s) turn away.",
				"Der Impuls rollt hinaus: %s Riese(n) drehen ab.",
				"Az impulzus kigördül: %s óriás elfordul.");
		add(rows, "item.intersolarsystem.tooth_blade",
				"Tooth Blade",
				"Zahnklinge",
				"Fogpenge");
		add(rows, "tooltip.intersolarsystem.tooth_blade",
				"A Burrower's tooth on a titanium haft: hits harder than titanium. Repaired with teeth.",
				"Ein Bohrwurmzahn auf Titanschaft: trifft härter als Titan. Mit Zähnen repariert.",
				"Mélyfúró-fog titán nyélen: nagyobbat üt a titánnál. Foggal javítható.");
		add(rows, "block.intersolarsystem.sonic_deterrent",
				"Sonic Deterrent",
				"Schallabwehrgerät",
				"Hangriasztó");
		add(rows, "tooltip.intersolarsystem.sonic_deterrent",
				"Set by a base or a landed ship. Charged with a resonator crystal (6 steps) or a choir pearl (12); a step lasts about 5 min. Giants within 48 blocks turn away, and no creature is born within 64.",
				"Neben Basis oder gelandetem Schiff aufstellen. Mit Resonatorkristall (6 Stufen) oder Chorperle (12) laden; eine Stufe hält etwa 5 Min. Riesen im Umkreis von 48 Blöcken drehen ab, im Umkreis von 64 entsteht kein Wesen.",
				"Bázis vagy leszállt hajó mellé. Rezonátorkristállyal (6 fok) vagy kóruszgyönggyel (12) tölthető; egy fok kb. 5 perc. 48 blokkon belül az óriások elfordulnak, 64-en belül nem születik lény.");
		add(rows, "block.intersolarsystem.sonic_deterrent.charge",
				"Sonic deterrent: %s steps of charge (about %s min).",
				"Schallabwehrgerät: %s Ladestufen (etwa %s Min.).",
				"Hangriasztó: %s töltésfok (kb. %s perc).");
		add(rows, "block.intersolarsystem.sonic_deterrent.empty",
				"Sonic deterrent: silent. Charge it with a resonator crystal or a choir pearl.",
				"Schallabwehrgerät: stumm. Mit Resonatorkristall oder Chorperle laden.",
				"Hangriasztó: néma. Tölts bele rezonátorkristályt vagy kórusgyöngyöt.");
		add(rows, "block.intersolarsystem.sonic_deterrent.full",
				"It cannot take that much more charge.",
				"So viel Ladung passt nicht mehr hinein.",
				"Ennyi töltés már nem fér bele.");
		add(rows, "block.intersolarsystem.scale_plating",
				"Scale Plating",
				"Schuppenpanzer",
				"Pikkelyburkolat");
		add(rows, "tooltip.intersolarsystem.scale_plating",
				"Overlapping leviathan scales: very blast resistant.",
				"Überlappende Leviathanschuppen: sehr explosionsfest.",
				"Egymásra fedő leviatánpikkelyek: nagyon robbanásálló.");
		add(rows, "creature.intersolarsystem.burrower.tremor",
				"The ground trembles under you... something is coming up.",
				"Der Boden bebt unter dir... etwas kommt herauf.",
				"Remeg alattad a föld... valami jön felfelé.");
		add(rows, "hud.intersolarsystem.slot.notifications",
				"Notifications",
				"Benachrichtigungen",
				"Értesítések");
		add(rows, "key.intersolarsystem.notifications",
				"Notification log",
				"Benachrichtigungsprotokoll",
				"Értesítésnapló");
		add(rows, "notification.intersolarsystem.log",
				"Notification log",
				"Benachrichtigungsprotokoll",
				"Értesítésnapló");
		add(rows, "notification.intersolarsystem.count",
				"Last %s",
				"Letzte %s",
				"Utolsó %s");
		add(rows, "notification.intersolarsystem.empty",
				"Nothing yet. Ship messages will show up here.",
				"Noch nichts. Schiffsmeldungen erscheinen hier.",
				"Még semmi. A hajó üzenetei itt jelennek meg.");
		add(rows, "notification.intersolarsystem.sound_on",
				"Sound: on",
				"Ton: an",
				"Hang: be");
		add(rows, "notification.intersolarsystem.sound_off",
				"Sound: off",
				"Ton: aus",
				"Hang: ki");
		add(rows, "notification.intersolarsystem.popups_on",
				"Popups: on",
				"Popups: an",
				"Felugrók: be");
		add(rows, "notification.intersolarsystem.popups_off",
				"Popups: off (log only)",
				"Popups: aus (nur Protokoll)",
				"Felugrók: ki (csak napló)");
		add(rows, "notification.intersolarsystem.ago_s",
				"%ss ago",
				"vor %ss",
				"%s mp-e");
		add(rows, "notification.intersolarsystem.ago_m",
				"%s min ago",
				"vor %s Min.",
				"%s perce");
		add(rows, "notification.intersolarsystem.ago_h",
				"%s h ago",
				"vor %s Std.",
				"%s órája");
		add(rows, "furniture.intersolarsystem.fume_hood",
				"Fume hood: draws off the vapours of the lab's samples. Study items at the lab bench beside it.",
				"Abzug: saugt die Dämpfe der Laborproben ab. Gegenstände untersuchst du an der Laborbank daneben.",
				"Vegyifülke: elszívja a laborminták gőzeit. Tárgyakat a mellette álló laborpadnál vizsgálhatsz.");
		add(rows, "furniture.intersolarsystem.specimen_tank",
				"Specimen tank: something pale drifts in the preservative. Bring samples to the lab bench to learn what they are.",
				"Probentank: etwas Blasses treibt in der Lösung. Bring Proben zur Laborbank, um zu erfahren, was sie sind.",
				"Mintatartály: valami sápadt lebeg a tartósítóban. Mintákat a laborpadhoz vihetsz, ott kiderül, mik azok.");
		add(rows, "furniture.intersolarsystem.rtg",
				"Radioisotope generator: warm to the touch, a steady trickle of power for decades. No user parts inside.",
				"Radioisotopengenerator: warm, liefert jahrzehntelang gleichmäßig Strom. Keine Teile zum Selbstwechseln.",
				"Radioizotópos generátor: meleg, évtizedekig adja egyenletesen az áramot. Nincs benne javítható alkatrész.");
		add(rows, "furniture.intersolarsystem.cryo_pod",
				"Cold-storage pod for samples and medicine. To sleep through a voyage use a hibernation pod.",
				"Kühlkapsel für Proben und Medizin. Um eine Reise zu verschlafen, nutze eine Hibernationskapsel.",
				"Hűtőkapszula mintáknak és gyógyszernek. Egy út átalvásához hibernációs kapszula kell.");
		add(rows, "furniture.intersolarsystem.iv_stand",
				"Drip stand. The infirmary's beds and the medical cabinet do the healing.",
				"Infusionsständer. Geheilt wird in den Betten der Krankenstation und am Medizinschrank.",
				"Infúziós állvány. A gyógyítást a gyengélkedő ágyai és a gyógyszerszekrény végzik.");
		add(rows, "furniture.intersolarsystem.office_desk",
				"A desk: logbooks, coffee rings, a crew photo pinned under the lamp.",
				"Ein Schreibtisch: Logbücher, Kaffeeringe, ein Crewfoto unter der Lampe.",
				"Íróasztal: naplók, kávéfoltok, a lámpa alá tűzött legénységi fotó.");
		add(rows, "furniture.intersolarsystem.lab_bench",
				"Lab bench: hold an item from the mod to study it, or sneak with an empty hand to study everything you carry.",
				"Laborbank: halte einen Gegenstand der Mod, um ihn zu untersuchen, oder schleiche mit leerer Hand, um alles Getragene zu untersuchen.",
				"Laborpad: tarts a kezedben egy mod-tárgyat a vizsgálathoz, vagy guggolj üres kézzel, és mindent megvizsgál, ami nálad van.");
		add(rows, "furniture.intersolarsystem.departure_board",
				"A dead departure board: the last line still reads DELAYED.",
				"Eine tote Abflugtafel: die letzte Zeile zeigt noch VERSPÄTET.",
				"Kihunyt indulási tábla: az utolsó sorban még ott áll: KÉSIK.");
		add(rows, "furniture.intersolarsystem.station_radiator",
				"Radiator panel: carries the ship's waste heat out into space.",
				"Kühlerplatte: führt die Abwärme des Schiffs ins All ab.",
				"Hűtőpanel: kivezeti a hajó hulladékhőjét az űrbe.");
		add(rows, "furniture.intersolarsystem.toxic_barrel",
				"Hazardous waste. Better left sealed.",
				"Sondermüll. Besser verschlossen lassen.",
				"Veszélyes hulladék. Jobb, ha lezárva marad.");
		add(rows, "furniture.intersolarsystem.lander_engine",
				"Engine core: fed from the tank above it. The drive is upgraded at the helm with a drive kit.",
				"Triebwerkskern: gespeist vom Tank darüber. Der Antrieb wird am Steuer mit einem Antriebssatz verbessert.",
				"Hajtómű-mag: a fölötte lévő tartály táplálja. A hajtóművet a kormánynál fejlesztheted hajtómű-készlettel.");
		add(rows, "furniture.intersolarsystem.crane_hook",
				"Crane hook: the hangar's hoist, for lifting parts into place.",
				"Kranhaken: der Hebezug des Hangars, um Teile einzusetzen.",
				"Darukampó: a hangár emelője, ezzel emelik helyére az alkatrészeket.");
		add(rows, "furniture.intersolarsystem.antenna_dish",
				"Antenna dish: keeps the link home. Radios and the comms delay depend on it.",
				"Antennenschüssel: hält die Verbindung nach Hause. Funk und Signallaufzeit hängen davon ab.",
				"Antennatányér: ez tartja a kapcsolatot a Földdel. A rádió és a jelkésés ezen múlik.");
		add(rows, "furniture.intersolarsystem.server_rack.offline",
				"The rack is dark: no power, no data.",
				"Das Rack ist dunkel: kein Strom, keine Daten.",
				"Az állvány sötét: nincs áram, nincs adat.");
		add(rows, "furniture.intersolarsystem.rest.again",
				"You are rested. Again in %s s.",
				"Du bist ausgeruht. Wieder in %s s.",
				"Kipihented magad. Újra %s mp múlva.");
		add(rows, "furniture.intersolarsystem.rest.bunk",
				"You stretch out on the bunk for a while: your strength comes back.",
				"Du streckst dich eine Weile auf der Koje aus: die Kraft kehrt zurück.",
				"Kinyújtózol egy kicsit a priccsen: visszatér az erőd.");
		add(rows, "furniture.intersolarsystem.rest.hospital",
				"You lie down in the hospital bed: the monitors beep, you heal.",
				"Du legst dich ins Krankenbett: die Monitore piepen, du heilst.",
				"Lefekszel a kórházi ágyra: a monitorok csipognak, gyógyulsz.");
		add(rows, "furniture.intersolarsystem.medical.empty",
				"The cabinet is restocking. Again in about %s min.",
				"Der Schrank wird aufgefüllt. Wieder in etwa %s Min.",
				"A szekrény újratöltődik. Kb. %s perc múlva újra.");
		add(rows, "furniture.intersolarsystem.medical.patched",
				"Bandages, painkillers, a clean dressing: you feel better.",
				"Verbände, Schmerzmittel, ein sauberer Wundverband: es geht dir besser.",
				"Kötés, fájdalomcsillapító, tiszta seb: jobban vagy.");
		add(rows, "furniture.intersolarsystem.medical.treated",
				"The cabinet's kit treats you: wounds dressed, temperature and infection under control.",
				"Die Ausrüstung behandelt dich: Wunden versorgt, Temperatur und Infektion im Griff.",
				"A szekrény felszerelése ellát: sebek bekötve, testhő és fertőzés kordában.");
		add(rows, "furniture.intersolarsystem.vending.empty",
				"SOLD OUT. Restocking in about %s min.",
				"AUSVERKAUFT. Nachschub in etwa %s Min.",
				"ELFOGYOTT. Kb. %s perc múlva töltik fel.");
		add(rows, "furniture.intersolarsystem.vending.out",
				"Clunk: %s.",
				"Klonk: %s.",
				"Klonk: %s.");
		add(rows, "mothership.intersolarsystem.diag.title",
				"Mothership diagnostics",
				"Mutterschiff-Diagnose",
				"Anyahajó-diagnosztika");
		add(rows, "mothership.intersolarsystem.diag.parked",
				"Parked at %s",
				"Geparkt bei %s",
				"Parkolópályán: %s");
		add(rows, "mothership.intersolarsystem.diag.underway",
				"Under way to %s",
				"Unterwegs nach %s",
				"Úton ide: %s");
		add(rows, "mothership.intersolarsystem.diag.leg",
				"Leg: %s min left",
				"Etappe: noch %s Min.",
				"Szakasz: még %s perc");
		add(rows, "mothership.intersolarsystem.diag.system",
				"%s",
				"%s",
				"%s");
		add(rows, "mothership.intersolarsystem.diag.nominal",
				"All systems nominal.",
				"Alle Systeme normal.",
				"Minden rendszer rendben.");
		add(rows, "mothership.intersolarsystem.diag.fix_kit",
				"%s failed: bring a repair kit to the helm or a repair station.",
				"%s ausgefallen: bring einen Reparatursatz zum Steuer oder zu einer Reparaturstation.",
				"%s meghibásodott: vigyél javítókészletet a kormányhoz vagy egy javítóállomáshoz.");
		add(rows, "mothership.intersolarsystem.diag.fix_vents",
				"%s clogged: send the vent drone in from the helm or a repair station.",
				"%s verstopft: schick die Lüftungsdrohne vom Steuer oder einer Reparaturstation los.",
				"%s eltömődött: küldd be a szellőződrónt a kormánytól vagy egy javítóállomásról.");
		add(rows, "objective.intersolarsystem.chapter.survival",
				"Staying alive",
				"Überleben",
				"Életben maradni");
		add(rows, "objective.intersolarsystem.chapter.science",
				"Science",
				"Wissenschaft",
				"Tudomány");
		add(rows, "objective.intersolarsystem.chapter.voyage",
				"The long voyage",
				"Die lange Reise",
				"A hosszú út");
		add(rows, "objective.intersolarsystem.survive_dosimeter",
				"Carry a dosimeter",
				"Trage ein Dosimeter",
				"Legyen nálad doziméter");
		add(rows, "objective.intersolarsystem.survive_dosimeter.desc",
				"Radiation is invisible. A dosimeter shows your dose: craft one before the first long walk in the ash.",
				"Strahlung sieht man nicht. Ein Dosimeter zeigt deine Dosis: bau eins vor dem ersten langen Marsch durch die Asche.",
				"A sugárzás láthatatlan. A doziméter mutatja a dózisodat: készíts egyet az első hosszú hamus út előtt.");
		add(rows, "objective.intersolarsystem.survive_medicine",
				"Pack a medkit and a splint",
				"Pack Medkit und Schiene ein",
				"Legyen nálad elsősegély és sín");
		add(rows, "objective.intersolarsystem.survive_medicine.desc",
				"A fall breaks bones, wounds get infected. A medkit and a splint keep you going until the infirmary.",
				"Ein Sturz bricht Knochen, Wunden entzünden sich. Medkit und Schiene halten dich bis zur Krankenstation.",
				"Egy esés csontot tör, a seb elfertőződik. Az elsősegély és a sín kitart a gyengélkedőig.");
		add(rows, "objective.intersolarsystem.survive_water",
				"Fill a clean water canister",
				"Fülle einen Kanister sauberes Wasser",
				"Tölts meg egy tiszta vizes kannát");
		add(rows, "objective.intersolarsystem.survive_water.desc",
				"Earth's water is poisoned. Purify it in a water recycler or boil it: dirty water makes you sick.",
				"Das Wasser der Erde ist vergiftet. Reinige es im Wasseraufbereiter oder koche es ab: schmutziges Wasser macht krank.",
				"A Föld vize mérgezett. Tisztítsd víztisztítóban vagy forrald fel: a piszkos víz megbetegít.");
		add(rows, "objective.intersolarsystem.survive_radio",
				"Build a field radio",
				"Baue ein Feldfunkgerät",
				"Építs terepi rádiót");
		add(rows, "objective.intersolarsystem.survive_radio.desc",
				"Survivor camps still broadcast. A field radio picks them up: trades, warnings and coordinates.",
				"Überlebenden-Lager senden noch. Ein Feldfunkgerät empfängt sie: Handel, Warnungen, Koordinaten.",
				"A túlélőtáborok még adnak. A terepi rádió fogja őket: csere, figyelmeztetések, koordináták.");
		add(rows, "objective.intersolarsystem.survive_weather",
				"Set up a weather station",
				"Stelle eine Wetterstation auf",
				"Állíts fel időjárás-állomást");
		add(rows, "objective.intersolarsystem.survive_weather.desc",
				"Ash storms and acid rain come fast. A weather station warns you before they hit.",
				"Aschestürme und saurer Regen kommen schnell. Eine Wetterstation warnt dich vorher.",
				"A hamuviharok és a savas eső gyorsan jönnek. Az időjárás-állomás előre szól.");
		add(rows, "objective.intersolarsystem.survive_habitat",
				"Get a habitat kit",
				"Besorge ein Habitat-Set",
				"Szerezz lakómodul-készletet");
		add(rows, "objective.intersolarsystem.survive_habitat.desc",
				"A sealed habitat is a home on any world: air, power and a bed where nothing else grows.",
				"Ein dichtes Habitat ist ein Zuhause auf jeder Welt: Luft, Strom und ein Bett, wo nichts wächst.",
				"A zárt lakómodul otthon bármely világon: levegő, áram és ágy ott, ahol semmi sem nő.");
		add(rows, "objective.intersolarsystem.survive_air",
				"Make your own air and food",
				"Erzeuge eigene Luft und Nahrung",
				"Termelj saját levegőt és ételt");
		add(rows, "objective.intersolarsystem.survive_air.desc",
				"An oxygen generator and a hydroponic tray: with both, a habitat lives without supplies.",
				"Ein Sauerstoffgenerator und ein Hydroponikbeet: mit beiden lebt ein Habitat ohne Nachschub.",
				"Oxigéngenerátor és hidropónikus tálca: a kettővel a lakómodul utánpótlás nélkül is él.");
		add(rows, "objective.intersolarsystem.science_codex",
				"Research 10 codex entries",
				"Erforsche 10 Kodex-Einträge",
				"Kutass ki 10 kódexbejegyzést");
		add(rows, "objective.intersolarsystem.science_codex.desc",
				"Study what you find at a lab bench: every entry tells what a thing is made from and good for.",
				"Untersuche Funde an einer Laborbank: jeder Eintrag sagt, woraus etwas ist und wozu es taugt.",
				"Vizsgáld meg a leleteidet laborpadnál: minden bejegyzés elárulja, miből van és mire jó.");
		add(rows, "objective.intersolarsystem.science_lab",
				"Build a lab bench",
				"Baue eine Laborbank",
				"Építs laborpadot");
		add(rows, "objective.intersolarsystem.science_lab.desc",
				"Your own bench aboard: hold an item to study it, sneak with an empty hand to study everything you carry.",
				"Eine eigene Bank an Bord: halte ein Ding zum Untersuchen, schleiche mit leerer Hand für alles Getragene.",
				"Saját pad a fedélzeten: tarts a kezedben egy tárgyat, vagy guggolj üres kézzel, és mindent megvizsgál.");
		add(rows, "objective.intersolarsystem.science_codex_more",
				"Research 30 codex entries",
				"Erforsche 30 Kodex-Einträge",
				"Kutass ki 30 kódexbejegyzést");
		add(rows, "objective.intersolarsystem.science_codex_more.desc",
				"Every world adds new minerals, creatures and relics. Keep studying: recipes open up as you learn.",
				"Jede Welt bringt neue Minerale, Wesen und Relikte. Forsche weiter: Rezepte öffnen sich mit dem Wissen.",
				"Minden világ új ásványt, lényt és ereklyét ad. Kutass tovább: a tudással új receptek nyílnak.");
		add(rows, "objective.intersolarsystem.science_telescope",
				"Build an observatory telescope",
				"Baue ein Observatoriumsteleskop",
				"Építs csillagvizsgáló távcsövet");
		add(rows, "objective.intersolarsystem.science_telescope.desc",
				"Point it at the sky: comparing plates finds new worlds, and new worlds open new destinations.",
				"Richte es auf den Himmel: Plattenvergleich findet neue Welten, und neue Welten neue Ziele.",
				"Fordítsd az égre: a felvételek összevetése új világokat talál, azok új úti célokat nyitnak.");
		add(rows, "objective.intersolarsystem.science_arcade",
				"Build an arcade cabinet",
				"Baue einen Spielautomaten",
				"Építs árkádgépet");
		add(rows, "objective.intersolarsystem.science_arcade.desc",
				"A salvaged screen, a joystick and a board: the crew needs something for the long nights.",
				"Ein geborgener Bildschirm, ein Joystick und eine Platine: die Crew braucht etwas für die langen Nächte.",
				"Kimentett képernyő, joystick és áramkör: a legénységnek kell valami a hosszú éjszakákra.");
		add(rows, "objective.intersolarsystem.science_cartridges",
				"Find all three cartridges",
				"Finde alle drei Kassetten",
				"Találd meg mindhárom kazettát");
		add(rows, "objective.intersolarsystem.science_cartridges.desc",
				"Orbit Courier, Wreck Runner, Hull Patcher: they lie in old stores and wrecks across the system.",
				"Orbitkurier, Wrackläufer, Hüllenflicker: sie liegen in alten Lagern und Wracks im ganzen System.",
				"Pályafutár, Roncsfutó, Burokfoltozó: régi raktárakban és roncsokban lapulnak szerte a rendszerben.");
		add(rows, "objective.intersolarsystem.science_codex_all",
				"Research 60 codex entries",
				"Erforsche 60 Kodex-Einträge",
				"Kutass ki 60 kódexbejegyzést");
		add(rows, "objective.intersolarsystem.science_codex_all.desc",
				"A real expedition scientist. Bring samples home from every world you land on.",
				"Ein echter Expeditionsforscher. Bring Proben von jeder Welt mit, auf der du landest.",
				"Igazi expedíciós tudós vagy. Hozz mintát minden világról, ahol leszállsz.");
		add(rows, "objective.intersolarsystem.voyage_fitness",
				"Get an exercise band",
				"Besorge ein Trainingsband",
				"Szerezz edzőgumit");
		add(rows, "objective.intersolarsystem.voyage_fitness.desc",
				"Weightless months melt muscle and bone. Train aboard, or arrive too weak to walk.",
				"Schwerelose Monate lassen Muskeln und Knochen schwinden. Trainiere an Bord, sonst kommst du zu schwach an.",
				"A súlytalan hónapok leépítik az izmot és a csontot. Eddz a fedélzeten, különben gyengén érkezel.");
		add(rows, "objective.intersolarsystem.voyage_log",
				"Fill the ship's log",
				"Fülle das Logbuch",
				"Töltsd meg a hajónaplót");
		add(rows, "objective.intersolarsystem.voyage_log.desc",
				"Departures, arrivals, events: the log records them. Read it at a data terminal aboard.",
				"Abflüge, Ankünfte, Ereignisse: das Logbuch hält sie fest. Lies es an einem Datenterminal.",
				"Indulás, érkezés, események: a napló mindent rögzít. Olvasd egy adatterminálon.");
		add(rows, "objective.intersolarsystem.voyage_deterrent",
				"Build a sonic deterrent",
				"Baue einen Schallabschrecker",
				"Építs hangriasztót");
		add(rows, "objective.intersolarsystem.voyage_deterrent.desc",
				"Alpha Centauri's giants hate one note. Charge the deterrent with crystals and place it by your base or ship.",
				"Die Riesen von Alpha Centauri hassen einen Ton. Lade den Abschrecker mit Kristallen und stell ihn an Basis oder Schiff.",
				"Alfa Centauri óriásai gyűlölnek egy hangot. Töltsd kristállyal a riasztót, és tedd a bázis vagy a hajó mellé.");
		add(rows, "objective.intersolarsystem.voyage_resonator",
				"Carry a hand resonator",
				"Trage einen Handresonator",
				"Legyen nálad kézi rezonátor");
		add(rows, "objective.intersolarsystem.voyage_resonator.desc",
				"A pocket version of the deterrent: one pulse drives off a giant and scatters eels and gliders.",
				"Der Abschrecker im Taschenformat: ein Puls vertreibt einen Riesen und verscheucht Aale und Gleiter.",
				"A riasztó zsebváltozata: egy impulzus elkerget egy óriást, és szétszórja az angolnákat, siklókat.");
		add(rows, "objective.intersolarsystem.voyage_rime",
				"Land on Rime",
				"Lande auf Rime",
				"Szállj le a Rime-on");
		add(rows, "objective.intersolarsystem.voyage_rime.desc",
				"An ice world of Alpha Centauri A. Under the ice lies a sea, and something sings in it.",
				"Eine Eiswelt bei Alpha Centauri A. Unter dem Eis liegt ein Meer, und darin singt etwas.",
				"Jégvilág az Alfa Centauri A körül. A jég alatt tenger van, és valami énekel benne.");
		add(rows, "objective.intersolarsystem.voyage_choir",
				"Take a pearl from the Deep Choir",
				"Nimm eine Perle vom Tiefen Chor",
				"Szerezz gyöngyöt a Mély Kórustól");
		add(rows, "objective.intersolarsystem.voyage_choir.desc",
				"The great singer of Rime's sea. Dive by the Ice Well with a resonator and a lot of air.",
				"Der große Sänger in Rimes Meer. Tauche beim Eisbrunnen mit Resonator und viel Luft.",
				"A Rime tengerének nagy énekese. Merülj a Jégkútnál, rezonátorral és sok levegővel.");
		add(rows, "objective.intersolarsystem.voyage_hollow",
				"Land on Hollow",
				"Lande auf Hollow",
				"Szállj le a Hollow-n");
		add(rows, "objective.intersolarsystem.voyage_hollow.desc",
				"Alpha Centauri B's cavern world. The ground trembles: something big moves under it.",
				"Die Höhlenwelt bei Alpha Centauri B. Der Boden bebt: darunter bewegt sich etwas Großes.",
				"Az Alfa Centauri B barlangvilága. Remeg a föld: valami nagy mozog alatta.");
		add(rows, "objective.intersolarsystem.voyage_burrower",
				"Take a tooth from the Burrower",
				"Nimm einen Zahn vom Wühler",
				"Szerezz fogat a Mélyfúrótól");
		add(rows, "objective.intersolarsystem.voyage_burrower.desc",
				"It only rises to strike. Hit it while it is out of the ground, and step aside when it trembles.",
				"Er taucht nur zum Angriff auf. Triff ihn, solange er draußen ist, und weich aus, wenn es bebt.",
				"Csak támadni bukkan fel. Akkor üsd, amikor kint van, és lépj félre, ha remeg a talaj.");
		add(rows, "notification.intersolarsystem.tips_on",
				"Tips: on",
				"Tipps: an",
				"Tippek: be");
		add(rows, "notification.intersolarsystem.tips_off",
				"Tips: off",
				"Tipps: aus",
				"Tippek: ki");
		add(rows, "tip.intersolarsystem.general.1",
				"Missed a message? Press J: the notification log keeps the last 30.",
				"Eine Meldung verpasst? J drücken: das Protokoll hält die letzten 30.",
				"Lemaradtál egy üzenetről? Nyomd meg a J-t: a napló az utolsó 30-at őrzi.");
		add(rows, "tip.intersolarsystem.general.2",
				"O opens your objectives. Several tracks run side by side: survival, science, voyage and more.",
				"O öffnet die Ziele. Mehrere Stränge laufen nebeneinander: Überleben, Forschung, Reise und mehr.",
				"Az O a célokat nyitja. Több szál fut egyszerre: túlélés, tudomány, utazás és a többi.");
		add(rows, "tip.intersolarsystem.general.3",
				"H opens the HUD editor: drag any panel where you want it, or hide it.",
				"H öffnet den HUD-Editor: jedes Feld dorthin ziehen, wo du es willst, oder ausblenden.",
				"A H a HUD-szerkesztőt nyitja: bármelyik panelt áthúzhatod vagy elrejtheted.");
		add(rows, "tip.intersolarsystem.general.4",
				"A dosimeter shows your exact dose. Above 1 Sv radiation sickness sets in, above 6 Sv it kills.",
				"Ein Dosimeter zeigt die genaue Dosis. Über 1 Sv kommt die Strahlenkrankheit, über 6 Sv ist sie tödlich.",
				"A doziméter pontosan mutatja a dózist. 1 Sv felett sugárbetegség jön, 6 Sv felett halálos.");
		add(rows, "tip.intersolarsystem.general.5",
				"Below 30%% a suit springs leaks on its own. Mend it before a long walk.",
				"Unter 30%% wird ein Anzug von selbst undicht. Vor langen Gängen flicken.",
				"30%% alatt a szkafander magától kilyukad. Hosszú séta előtt javítsd meg.");
		add(rows, "tip.intersolarsystem.general.6",
				"Long stretches without gravity waste your muscles. A resistance band or the ship's trainers keep you fit.",
				"Lange Zeit ohne Schwerkraft baut Muskeln ab. Ein Widerstandsband oder die Trainingsgeräte halten dich fit.",
				"A hosszú súlytalanság leépíti az izmokat. Az erősítő gumiszalag vagy a hajó edzőgépei formában tartanak.");
		add(rows, "tip.intersolarsystem.general.7",
				"Fill the codex: every new creature, block and place you study counts towards the science track.",
				"Füll den Kodex: jedes neue Wesen, jeder Block und Ort zählt für den Forschungsstrang.",
				"Töltsd a kódexet: minden új lény, blokk és hely, amit megvizsgálsz, a tudományos szálba számít.");
		add(rows, "tip.intersolarsystem.general.8",
				"Tips can be switched off in the notification log (J).",
				"Tipps lassen sich im Meldungsprotokoll (J) abschalten.",
				"A tippeket az értesítésnaplóban (J) kapcsolhatod ki.");
		add(rows, "tip.intersolarsystem.earth.1",
				"Weather stations forecast the next front to the minute. The sky gives a sign a minute before it.",
				"Wetterstationen sagen die nächste Front minutengenau voraus. Eine Minute vorher warnt der Himmel.",
				"Az időjárás-állomás percre pontosan jelzi a következő frontot. Egy perccel előtte az ég is jelez.");
		add(rows, "tip.intersolarsystem.earth.2",
				"Acid rain eats armour, suits and skin, and kills crops. Get under a roof.",
				"Saurer Regen frisst Rüstung, Anzug und Haut und vernichtet die Saat. Unter ein Dach!",
				"A savas eső marja a páncélt, a szkafandert és a bőrt, és kiirtja a vetést. Menj tető alá.");
		add(rows, "tip.intersolarsystem.earth.3",
				"Ash storms carry spores. A breathing mask (on your head) or a closed suit keeps ash lung away.",
				"Aschestürme tragen Sporen. Eine Atemmaske (auf dem Kopf) oder ein geschlossener Anzug hält die Aschelunge fern.",
				"A hamuviharban spórák szállnak. A légzőmaszk (fejre) vagy a zárt szkafander megóv a hamutüdőtől.");
		add(rows, "tip.intersolarsystem.earth.4",
				"Scrap metal smelts into iron nuggets. Ruins, scrap heaps and rusty panels are full of it.",
				"Schrott schmilzt zu Eisennuggets. Ruinen, Schrotthaufen und rostige Platten sind voll davon.",
				"A fémhulladékból kemencében vasrög lesz. Romokban, kupacokban és rozsdás panelekben bőven van.");
		add(rows, "tip.intersolarsystem.earth.5",
				"Rotten dogs hunt in packs at night. A survivor camp's palisade is the safer place to be.",
				"Verrottete Hunde jagen nachts im Rudel. Hinter dem Palisadenzaun eines Lagers ist es sicherer.",
				"A rothadt kutyák éjjel falkában vadásznak. Egy túlélőtábor palánkja mögött biztonságosabb.");
		add(rows, "tip.intersolarsystem.earth.6",
				"A bite brings wound fever. Antibiotics or a hospital bed cure it; a full stomach helps fight it off.",
				"Ein Biss bringt Wundfieber. Antibiotika oder ein Krankenbett heilen es; ein voller Magen hilft.",
				"A harapás sebláz. Antibiotikum vagy kórházi ágy gyógyítja; a jóllakott test könnyebben legyőzi.");
		add(rows, "tip.intersolarsystem.earth.7",
				"The starting barrel holds a map to the Kármán spaceport: that is where the mothership is built.",
				"Im Startfass liegt eine Karte zum Kármán-Raumhafen: dort wird das Mutterschiff gebaut.",
				"A kezdőhordóban térkép van a Kármán-űrkikötőhöz: ott épül az anyahajó.");
		add(rows, "tip.intersolarsystem.ship.1",
				"Before a launch, run a diagnosis and a test flight: hidden faults can blow the ship apart on take-off.",
				"Vor dem Start: Diagnose und Testflug. Versteckte Fehler können das Schiff beim Abheben zerreißen.",
				"Indulás előtt diagnosztizálj és tesztrepülj: a rejtett hiba felszálláskor szétvetheti a hajót.");
		add(rows, "tip.intersolarsystem.ship.2",
				"Every person adds CO₂. Keep the life support's filter cartridges fresh, and grow plants in the hydroponic trays.",
				"Jeder Mensch erzeugt CO₂. Halte die Filterpatronen frisch und zieh Pflanzen in der Hydroponik.",
				"Minden ember CO₂-t termel. Tartsd frissen a légszűrő patronokat, és nevelj növényt a hidropónikus tálcákon.");
		add(rows, "tip.intersolarsystem.ship.3",
				"The water tank runs dry in about 25 minutes alone. A water recycler wins back 85%%.",
				"Der Wassertank ist allein in etwa 25 Minuten leer. Ein Wasserrecycler gewinnt 85%% zurück.",
				"A víztartály egyedül kb. 25 perc alatt kiürül. A víz-újrahasznosító 85%%-ot visszanyer.");
		add(rows, "tip.intersolarsystem.ship.4",
				"The power panel shares the reactor between drive, shield, life support and lab. A strong shield halves the damage.",
				"Die Energietafel teilt den Reaktor auf Antrieb, Schild, Lebenserhaltung und Labor auf.",
				"Az energiaelosztó pult osztja el a reaktort a hajtómű, a pajzs, az életfenntartás és a labor között.");
		add(rows, "tip.intersolarsystem.ship.5",
				"Sit in the seat for the view through the windows, and to keep your footing at launch.",
				"Setz dich in den Sitz: für die Aussicht durch die Fenster und beim Start.",
				"Ülj be az ülésbe: így látod az ablakon át a kilátást, és indításkor is ott a helyed.");
		add(rows, "tip.intersolarsystem.ship.6",
				"Hold a repair kit and click a damaged system: the repair board shows what to mend.",
				"Mit einem Reparaturset auf ein beschädigtes System klicken: die Tafel zeigt, was zu flicken ist.",
				"Javítókészlettel kattints a sérült rendszerre: a javítótábla megmutatja, mit kell megoldani.");
		add(rows, "tip.intersolarsystem.mothership.1",
				"The beds aboard are real beds: sleep in your cabin's bunk and it becomes your respawn point.",
				"Die Betten an Bord sind echte Betten: schlaf in deiner Koje, dann wirst du dort wiederbelebt.",
				"A fedélzeti ágyak valódi ágyak: aludj a kabinod priccsén, és ott éledsz újra.");
		add(rows, "tip.intersolarsystem.mothership.2",
				"Lockers, filing cabinets and crates aboard hold 27 slots each. Chairs and benches can be sat on.",
				"Spinde, Aktenschränke und Kisten an Bord fassen je 27 Plätze. Stühle und Bänke kann man benutzen.",
				"A fedélzeti szekrények, iratszekrények és ládák 27-27 helyesek. A székekre, padokra le lehet ülni.");
		add(rows, "tip.intersolarsystem.mothership.3",
				"A fault stops the mothership. Take a repair kit to the helm or a repair station; vents need the drone.",
				"Ein Defekt hält das Mutterschiff an. Mit Reparaturset zum Steuer oder zur Reparaturstation; Schächte brauchen die Drohne.",
				"Egy meghibásodás megállítja az anyahajót. Vidd a javítókészletet a kormányhoz vagy javítóállomáshoz; a szellőzőhöz drón kell.");
		add(rows, "tip.intersolarsystem.mothership.4",
				"The research shuttle lives in the hangar. It lands on moons too, right next to known sites.",
				"Die Forschungsfähre wohnt im Hangar. Sie landet auch auf Monden, direkt bei bekannten Orten.",
				"A kutatókomp a hangárban lakik. Holdakra is leszáll, közvetlenül ismert helyszínek mellé.");
		add(rows, "tip.intersolarsystem.mothership.5",
				"The diagnostic console on the bridge sums up the ship: power, air, coolant, vents, and how far the drive goes.",
				"Die Diagnosekonsole auf der Brücke fasst das Schiff zusammen: Strom, Luft, Kühlung, Schächte, Antriebsreichweite.",
				"A híd diagnosztikai konzolja összefoglalja a hajót: áram, levegő, hűtés, szellőzők és a hajtómű hatótávja.");
		add(rows, "tip.intersolarsystem.mothership.6",
				"The mess has an arcade with all three cartridges. High scores stay on the board.",
				"In der Messe steht ein Arcade-Automat mit allen drei Kassetten. Rekorde bleiben auf der Tafel.",
				"Az étkezőben árkádgép áll mindhárom kazettával. A rekordok a táblán maradnak.");
		add(rows, "tip.intersolarsystem.space.1",
				"Out here there is no air: all four suit pieces, and watch the oxygen. It refills aboard.",
				"Hier draußen gibt es keine Luft: alle vier Anzugteile, und auf den Sauerstoff achten. An Bord füllt er sich auf.",
				"Itt nincs levegő: mind a négy ruhadarab kell, és figyeld az oxigént. A hajóban töltődik.");
		add(rows, "tip.intersolarsystem.space.2",
				"A safety tether keeps you from drifting off on a spacewalk.",
				"Eine Sicherheitsleine verhindert, dass du beim Weltraumspaziergang abtreibst.",
				"A biztosítókötél megóv attól, hogy űrséta közben elsodródj.");
		add(rows, "tip.intersolarsystem.space.3",
				"Solar storms and cosmic rays add dose fast in open space. Shelter behind shielding.",
				"Sonnenstürme und kosmische Strahlung erhöhen die Dosis schnell. Hinter Abschirmung Schutz suchen.",
				"Napvihar és kozmikus sugárzás gyorsan növeli a dózist a nyílt térben. Bújj árnyékolás mögé.");
		add(rows, "tip.intersolarsystem.space.4",
				"Without gravity your muscles waste away. Train before you land on a heavy world.",
				"Ohne Schwerkraft schwinden die Muskeln. Vor der Landung auf einer schweren Welt trainieren.",
				"Súlytalanságban leépülnek az izmok. Eddz, mielőtt nehéz világra szállsz le.");
		add(rows, "tip.intersolarsystem.space.5",
				"Your hull and suit wear out up here too. Carry a repair kit on every outing.",
				"Rumpf und Anzug nutzen sich auch hier ab. Nimm auf jeden Ausflug ein Reparaturset mit.",
				"A hajótest és a ruha itt is kopik. Minden útra vigyél javítókészletet.");
		add(rows, "tip.intersolarsystem.rocky.1",
				"Thin or no air: keep the suit closed, and the oxygen gauge in sight.",
				"Dünne oder keine Luft: Anzug geschlossen halten, die Sauerstoffanzeige im Blick.",
				"Ritka vagy semmilyen légkör: zárva a ruha, szem előtt az oxigén.");
		add(rows, "tip.intersolarsystem.rocky.2",
				"Day and night swing the temperature hard here. The suit's heat shield and heat packs help.",
				"Tag und Nacht lassen die Temperatur stark schwanken. Hitzeschild und Wärmepacks helfen.",
				"Itt a nappal és az éjszaka nagyot változtat a hőmérsékleten. A ruha hőpajzsa és a melegítőtasak segít.");
		add(rows, "tip.intersolarsystem.rocky.3",
				"Known landing sites hold old probes and wrecks: the shuttle's survey scanner points the way.",
				"Bekannte Landeplätze bergen alte Sonden und Wracks: der Scanner der Fähre zeigt den Weg.",
				"Az ismert helyszíneken régi szondák és roncsok várnak: a komp felderítő szkennere mutatja az utat.");
		add(rows, "tip.intersolarsystem.rocky.4",
				"A big fall in low gravity is still a big fall. A broken leg needs a splint.",
				"Ein tiefer Sturz bleibt auch bei wenig Schwerkraft ein tiefer Sturz. Ein Beinbruch braucht eine Schiene.",
				"Kis gravitációban is fáj a nagy esés. Lábtöréshez sín kell.");
		add(rows, "tip.intersolarsystem.rocky.5",
				"Study the rocks: new minerals fill the codex and open new recipes.",
				"Untersuche die Gesteine: neue Minerale füllen den Kodex und öffnen neue Rezepte.",
				"Vizsgáld meg a kőzeteket: az új ásványok a kódexet töltik, és új recepteket nyitnak.");
		add(rows, "tip.intersolarsystem.rocky.6",
				"Lost? The hangar lift placed somewhere takes you back up to the mothership's hangar.",
				"Verlaufen? Ein aufgestellter Hangarlift bringt dich zurück in den Hangar des Mutterschiffs.",
				"Eltévedtél? Egy lerakott hangárlift visszavisz az anyahajó hangárjába.");
		add(rows, "tip.intersolarsystem.gas.1",
				"There is no ground below. Keep to the platforms, and never step off without a way back.",
				"Unten ist kein Boden. Bleib auf den Plattformen und tritt nie ohne Rückweg ins Leere.",
				"Alattad nincs talaj. Maradj a platformokon, és sose lépj le visszaút nélkül.");
		add(rows, "tip.intersolarsystem.gas.2",
				"Gas giants have their own weather: watch the sky for the next storm band.",
				"Gasriesen haben ihr eigenes Wetter: achte am Himmel auf das nächste Sturmband.",
				"A gázóriásoknak saját időjárásuk van: figyeld az égen a következő viharsávot.");
		add(rows, "tip.intersolarsystem.gas.3",
				"Jupiter's belts are fiercely radioactive. Keep an eye on the dose and leave in time.",
				"Jupiters Gürtel strahlen stark. Behalte die Dosis im Blick und geh rechtzeitig.",
				"A Jupiter övei erősen sugároznak. Figyeld a dózist, és időben indulj.");
		add(rows, "tip.intersolarsystem.gas.4",
				"The hangar lift is the way down here; the shuttle does not land on gas giants.",
				"Der Hangarlift ist hier der Weg nach unten; die Fähre landet nicht auf Gasriesen.",
				"Ide a hangárlift visz le; a komp gázóriásra nem száll le.");
		add(rows, "tip.intersolarsystem.ice.1",
				"Under the ice there is a sea, and something big lives in it. A sonic deterrent keeps the giants at bay.",
				"Unter dem Eis liegt ein Meer, und darin lebt etwas Großes. Ein Schallabschrecker hält die Riesen fern.",
				"A jég alatt tenger van, és valami nagy él benne. A hangriasztó távol tartja az óriásokat.");
		add(rows, "tip.intersolarsystem.ice.2",
				"Cold eats heat fast here. Heat packs and a full stomach buy you time.",
				"Die Kälte frisst hier schnell Wärme. Wärmepacks und ein voller Magen verschaffen Zeit.",
				"Itt gyorsan elszáll a testhő. A melegítőtasak és a teli gyomor időt nyer.");
		add(rows, "tip.intersolarsystem.ice.3",
				"Ice melts into water for the ship's tank: a good stock before a long leg.",
				"Eis schmilzt zu Wasser für den Schiffstank: ein guter Vorrat vor einer langen Etappe.",
				"A jég vízzé olvad a hajótartályba: jó tartalék egy hosszú út előtt.");
		add(rows, "tip.intersolarsystem.ice.4",
				"Plumes and cracks mark thin ice. Mind your step near them.",
				"Fontänen und Risse zeigen dünnes Eis an. Pass dort auf.",
				"A gejzírek és repedések vékony jeget jeleznek. Vigyázz a közelükben.");
		add(rows, "tip.intersolarsystem.proxima.1",
				"The Vael understand nothing at first. Trade, give gifts and fulfil requests: from rank 20 their words clear up.",
				"Die Vael verstehen anfangs nichts. Handeln, schenken, Bitten erfüllen: ab Rang 20 werden die Worte klarer.",
				"A vaelek eleinte semmit sem értenek. Kereskedj, ajándékozz, teljesítsd a kéréseket: 20-as szinttől tisztulnak a szavak.");
		add(rows, "tip.intersolarsystem.proxima.2",
				"Never strike, kill or steal on Umbra: an outcast is attacked by the guards.",
				"Auf Umbra nie schlagen, töten oder stehlen: Ausgestoßene werden von den Wachen angegriffen.",
				"Az Umbrán soha ne üss, ölj vagy lopj: a kitaszítottat megtámadják az őrök.");
		add(rows, "tip.intersolarsystem.proxima.3",
				"Proxima flares hard. Keep an eye on the dose on the day side.",
				"Proxima flackert heftig. Auf der Tagseite die Dosis im Blick behalten.",
				"A Proxima erősen fler. A nappali oldalon figyeld a dózist.");
		add(rows, "tip.intersolarsystem.proxima.4",
				"An outcast can make amends at any Vael's panel: 16 tokens, or 8 flame shards and 4 cryo pearls.",
				"Ausgestoßene können an jeder Vael-Tafel sühnen: 16 Marken oder 8 Flammensplitter und 4 Kryoperlen.",
				"Kitaszítottként bármely vael paneljén vezekelhetsz: 16 zseton, vagy 8 lángszilánk és 4 krioperla.");
		add(rows, "tip.intersolarsystem.proxima.5",
				"Stay near the Vael and you learn their tongue by ear; the archivist gives lessons.",
				"Bleib in der Nähe der Vael, dann lernst du ihre Sprache nach Gehör; der Archivar gibt Unterricht.",
				"A vaelek közelében hallásból is tanulod a nyelvüket; az archivista leckét ad.");
		add(rows, "hint.intersolarsystem.look.storage",
				"Right-click: open storage (27 slots)",
				"Rechtsklick: Ablage öffnen (27 Plätze)",
				"Jobb klikk: tároló megnyitása (27 hely)");
		add(rows, "hint.intersolarsystem.look.sit",
				"Right-click: sit down · Sneak: stand up",
				"Rechtsklick: hinsetzen · Schleichen: aufstehen",
				"Jobb klikk: leülés · Lopakodás: felállás");
		add(rows, "hint.intersolarsystem.look.sleep",
				"Right-click: sleep (sets your spawn point)",
				"Rechtsklick: schlafen (setzt den Wiedereinstiegspunkt)",
				"Jobb klikk: alvás (itt éledsz újra)");
		add(rows, "hint.intersolarsystem.look.medical",
				"Right-click: first aid and treatment",
				"Rechtsklick: Erste Hilfe und Behandlung",
				"Jobb klikk: elsősegély és kezelés");
		add(rows, "hint.intersolarsystem.look.vending",
				"Right-click: get a snack",
				"Rechtsklick: einen Snack ziehen",
				"Jobb klikk: egy kis harapnivaló");
		add(rows, "hint.intersolarsystem.look.status",
				"Right-click: ship status",
				"Rechtsklick: Schiffsstatus",
				"Jobb klikk: a hajó állapota");
		add(rows, "hint.intersolarsystem.look.info",
				"Right-click: what is this?",
				"Rechtsklick: was ist das?",
				"Jobb klikk: mi ez?");
		add(rows, "hint.intersolarsystem.look.helm",
				"Right-click: set course · Sneak: browse destinations",
				"Rechtsklick: Kurs setzen · Schleichen: Ziele blättern",
				"Jobb klikk: indulás · Lopakodva: célok lapozása");
		add(rows, "hint.intersolarsystem.look.repair",
				"Right-click with a repair kit: repair",
				"Rechtsklick mit Reparaturset: reparieren",
				"Jobb klikk javítókészlettel: javítás");
		add(rows, "hint.intersolarsystem.look.diagnose",
				"Right-click: diagnose the ship",
				"Rechtsklick: Schiff diagnostizieren",
				"Jobb klikk: a hajó diagnosztikája");
		add(rows, "hint.intersolarsystem.look.radio",
				"Right-click: radio",
				"Rechtsklick: Funk",
				"Jobb klikk: rádió");
		add(rows, "hint.intersolarsystem.look.read",
				"Right-click: read",
				"Rechtsklick: lesen",
				"Jobb klikk: olvasás");
		add(rows, "hint.intersolarsystem.look.lift",
				"Right-click: ride the lift",
				"Rechtsklick: mit dem Lift fahren",
				"Jobb klikk: lift");
		add(rows, "hint.intersolarsystem.look.deterrent",
				"Right-click: check the charge",
				"Rechtsklick: Ladung prüfen",
				"Jobb klikk: a töltöttség");
		add(rows, "hint.intersolarsystem.look.recycler",
				"Right-click: water recycler",
				"Rechtsklick: Wasserrecycler",
				"Jobb klikk: víz-újrahasznosító");
		add(rows, "hint.intersolarsystem.look.fault",
				"Right-click with a repair kit: fix the fault",
				"Rechtsklick mit Reparaturset: Defekt beheben",
				"Jobb klikk javítókészlettel: a hiba elhárítása");
		add(rows, "hint.intersolarsystem.look.hatch",
				"Right-click: use the hatch",
				"Rechtsklick: Luke benutzen",
				"Jobb klikk: a zsilipajtó");
		add(rows, "hint.intersolarsystem.look.panel",
				"Right-click: open the panel",
				"Rechtsklick: Tafel öffnen",
				"Jobb klikk: a panel megnyitása");
		add(rows, "hint.intersolarsystem.look.arcade",
				"Right-click: play · with a cartridge: insert it",
				"Rechtsklick: spielen · mit Kassette: einlegen",
				"Jobb klikk: játék · kazettával: behelyezés");
		add(rows, "block.intersolarsystem.status_display",
				"Ship Status Wall",
				"Schiffsstatus-Wand",
				"Hajóállapot-tábla");
		add(rows, "status_display.intersolarsystem.title",
				"SHIP STATUS",
				"SCHIFFSSTATUS",
				"HAJÓÁLLAPOT");
		add(rows, "status_display.intersolarsystem.no_link",
				"No link: this screen reads the mothership's systems from aboard it.",
				"Keine Verbindung: dieser Schirm liest die Systeme des Mutterschiffs nur an Bord.",
				"Nincs kapcsolat: a kijelző csak az anyahajó fedélzetén olvassa a rendszereket.");
		add(rows, "bestiary.intersolarsystem.heading.1",
				"Where and what",
				"Wo und was",
				"Hol és mi");
		add(rows, "bestiary.intersolarsystem.heading.2",
				"Behaviour",
				"Verhalten",
				"Viselkedés");
		add(rows, "bestiary.intersolarsystem.heading.3",
				"Weak spots and yield",
				"Schwachstellen und Ausbeute",
				"Gyenge pont és zsákmány");
		add(rows, "bestiary.intersolarsystem.locked",
				"%s: keep it in sight to learn more (%s/%s s)",
				"%s: im Blick behalten, um mehr zu erfahren (%s/%s s)",
				"%s: tartsd szemmel, hogy többet tudj meg (%s/%s mp)");
		add(rows, "bestiary.intersolarsystem.page_opened",
				"Bestiary: %s, new page \"%s\"",
				"Bestiarium: %s, neue Seite „%s“",
				"Bestiárium: %s, új oldal: „%s”");
		add(rows, "bestiary.intersolarsystem.acid_toad.1",
				"A fat, warty toad of the acid swamps, with glowing sacs at its throat.",
				"Eine fette, warzige Kröte der Säuresümpfe mit leuchtenden Kehlsäcken.",
				"A savas mocsarak kövér, bibircsókos varangya, a torkán világító zsákokkal.");
		add(rows, "bestiary.intersolarsystem.acid_toad.2",
				"Keeps its distance in long hops. Within a dozen blocks it puffs its sacs and spits acid; come close and it hops away.",
				"Hält mit langen Sprüngen Abstand. Unter zwölf Blöcken bläht es die Säcke und spuckt Säure; wer näher kommt, dem hüpft es davon.",
				"Hosszú ugrásokkal tartja a távolságot. Tucatnyi blokkon belül felfújja a zsákjait és savat köp; ha közel mész, elugrál.");
		add(rows, "bestiary.intersolarsystem.acid_toad.3",
				"The spit poisons: close in fast rather than trade shots. Drops its acid gland (and slime).",
				"Der Speichel vergiftet: lieber schnell heran als Schüsse tauschen. Lässt seine Säuredrüse (und Schleim) fallen.",
				"A köpése mérgez: inkább gyorsan zárkózz fel, ne lövöldözz vele. Savmirigyet (és nyálkát) ad.");
		add(rows, "bestiary.intersolarsystem.ash_ram.1",
				"A wild sheep of the junk mountains and salt flats, grey with ash, heavy-horned.",
				"Ein Wildschaf der Schrottberge und Salzebenen, grau vor Asche, mit schweren Hörnern.",
				"A roncshegyek és sósivatagok vadjuha, hamuszürke gyapjúval, nehéz szarvakkal.");
		add(rows, "bestiary.intersolarsystem.ash_ram.2",
				"The flock keeps together. Hurt one and it lowers its horns, rams you once, then runs. Sure-footed: climbs a block without jumping, shrugs off long falls.",
				"Die Herde bleibt beisammen. Verletzt man einen, senkt er die Hörner, rammt einmal und flieht. Trittsicher, steckt tiefe Stürze weg.",
				"A nyáj együtt marad. Ha megsebzed, leszegi a szarvát, egyszer nekironttat, aztán elfut. Biztos lábú: ugrás nélkül fellép egy blokkot, a nagy esést is bírja.");
		add(rows, "bestiary.intersolarsystem.ash_ram.3",
				"Can be shorn (the wool grows back) and bred with wheat. Yields ram meat, grey wool and bone.",
				"Lässt sich scheren (die Wolle wächst nach) und mit Weizen züchten. Gibt Widderfleisch, graue Wolle und Knochen.",
				"Nyírható (a gyapjú visszanő), búzával szaporítható. Kosszeletet, szürke gyapjút és csontot ad.");
		add(rows, "bestiary.intersolarsystem.brine_eel.1",
				"A pale, glowing-finned eel of Rime's sea, as long as a man.",
				"Ein blasser Aal mit leuchtenden Flossen aus Rimes Meer, mannslang.",
				"Rime tengerének sápadt, világító uszonyú angolnája, emberhosszú.");
		add(rows, "bestiary.intersolarsystem.brine_eel.2",
				"Comes in small knots to anything that moves in the water: nips, darts off, comes again. They follow the Deep Choir's song.",
				"Kommt in kleinen Knäueln zu allem, was sich im Wasser bewegt: zwickt, schießt davon, kommt wieder. Folgt dem Gesang des Tiefenchors.",
				"Kis csapatokban jön mindenhez, ami mozog a vízben: megcsíp, elcikázik, visszajön. A Mély Kórus énekét követik.");
		add(rows, "bestiary.intersolarsystem.brine_eel.3",
				"One is a nuisance, four are a danger to a diver short of air. Out of water they die. Yields brine eel meat.",
				"Einer ist lästig, vier sind gefährlich für einen Taucher mit knapper Luft. An Land sterben sie. Gibt Salzaalfleisch.",
				"Egy csak bosszantó, négy veszélyes a fogyó levegőjű búvárra. Szárazon elpusztulnak. Sósangolnát ad.");
		add(rows, "bestiary.intersolarsystem.burrower.1",
				"The worm whose tunnels riddle Hollow. It swims through rock as through water.",
				"Der Wurm, dessen Gänge Hollow durchziehen. Er schwimmt durch Fels wie durch Wasser.",
				"A féreg, amelynek járatai átszövik Hollow-t. Úgy úszik a kőzetben, mint a vízben.");
		add(rows, "bestiary.intersolarsystem.burrower.2",
				"It hears footsteps from afar: the ground trembles, louder as it closes, then it bursts up under its prey with a ring of teeth, and sinks back.",
				"Er hört Schritte von weit her: der Boden bebt, immer stärker, dann bricht er unter der Beute mit einem Zahnring hervor und taucht ab.",
				"Messziről hallja a lépteket: remeg a talaj, egyre erősebben, aztán fogkoszorúval kitör a zsákmány alól, és visszamerül.");
		add(rows, "bestiary.intersolarsystem.burrower.3",
				"Inside the rock nothing reaches it; strike when it breaks out. A resonator's pulse turns it away. Yields a burrower tooth and worm hide.",
				"Im Fels erreicht ihn nichts; zuschlagen, wenn er hervorbricht. Ein Resonatorimpuls vertreibt ihn. Gibt einen Bohrwurmzahn und Wurmhaut.",
				"A kőzetben semmi sem éri el; akkor üss, amikor kitör. A rezonátor impulzusa elfordítja. Mélyfúró-fogat és féregbőrt ad.");
		add(rows, "bestiary.intersolarsystem.cave_glider.1",
				"Hollow's membrane-winged flier, a ray as wide as a door, hanging from cavern roofs.",
				"Hollows Flughautflieger, ein türbreiter Rochen, der an Höhlendecken hängt.",
				"Hollow hártyaszárnyú repülője, ajtószéles rája, a barlangok mennyezetén lóg.");
		add(rows, "bestiary.intersolarsystem.cave_glider.2",
				"It glides on the warm air from the deep and hates light: whoever carries a lamp into its cavern gets swooped, raked, and swooped again.",
				"Er gleitet auf warmer Luft aus der Tiefe und hasst Licht: wer eine Lampe in seine Höhle trägt, wird angeflogen und gekratzt, immer wieder.",
				"A mélyből jövő meleg levegőn siklik, és gyűlöli a fényt: aki lámpát visz a barlangjába, arra lecsap, megkarmolja, és újra jön.");
		add(rows, "bestiary.intersolarsystem.cave_glider.3",
				"Put the light away and it leaves you alone. Yields glider membrane.",
				"Licht weg, und er lässt dich in Ruhe. Gibt Seglerhaut.",
				"Tedd el a fényt, és békén hagy. Vitorlázó-hártyát ad.");
		add(rows, "bestiary.intersolarsystem.deep_choir.1",
				"A leviathan of the black sea under Rime's ice: forty metres of pale armour, a lure of living light before its jaws, lamps along its flanks. It roams the whole sea; an old one keeps to the water under the Ice Well.",
				"Ein Leviathan des schwarzen Meeres unter Rimes Eis: vierzig Meter blasser Panzer, ein Köder aus lebendem Licht vor dem Maul, Lampen an den Flanken. Er durchstreift das ganze Meer; ein alter lebt im Wasser unter dem Eisbrunnen.",
				"Rime jege alatti fekete tenger leviatánja: negyven méter sápadt páncél, élő fényből csali az állkapcsa előtt, lámpák az oldalán. Az egész tengert bejárja; egy öreg példány a Jégkút alatti vízben él.");
		add(rows, "bestiary.intersolarsystem.deep_choir.2",
				"Its hunt can be read: it sings (swimmers go half-blind and glow for it), stalks in circles with a growing heartbeat while its eyes flicker red, then charges straight at a point it has fixed. Swim aside at the last moment.",
				"Seine Jagd ist lesbar: Er singt (Schwimmer werden halb blind und leuchten für ihn), kreist mit lauter werdendem Herzschlag und rot flackernden Augen, dann stürmt er geradeaus auf einen festen Punkt. Im letzten Moment ausweichen.",
				"A vadászata kiolvasható: énekel (az úszók félvakok lesznek és világítanak neki), egyre hangosabb szívveréssel, vörösen villogó szemmel köröz, aztán egyenesen egy kiszemelt pontra ront. Az utolsó pillanatban úszz félre.");
		add(rows, "bestiary.intersolarsystem.deep_choir.3",
				"After a pass it turns slowly: the moment to strike or to swim for the shaft. It will not leave the water; a resonator's pulse sends it away. Yields leviathan scales and, rarely, a choir pearl.",
				"Nach einem Vorbeizug wendet er langsam: der Moment zum Zuschlagen oder zur Flucht in den Schacht. Er verlässt das Wasser nie; ein Resonatorimpuls vertreibt ihn. Gibt Leviathanschuppen und selten eine Chorperle.",
				"Egy elhúzás után lassan fordul: ez a pillanat a támadásra vagy a menekülésre az aknába. Sosem hagyja el a vizet; a rezonátor impulzusa elűzi. Leviatánpikkelyt és ritkán kórusgyöngyöt ad.");
		add(rows, "bestiary.intersolarsystem.dust_moth.1",
				"A pale moth as wide as a hand, with dark eye-spots on its wings.",
				"Eine blasse, handbreite Motte mit dunklen Augenflecken auf den Flügeln.",
				"Tenyérnyi sápadt lepke, szárnyán sötét szemfoltokkal.");
		add(rows, "bestiary.intersolarsystem.dust_moth.2",
				"By day it rests on the ground with folded wings; at night it flutters to light, and lamps and ship windows gather small clouds of them.",
				"Tagsüber ruht sie mit gefalteten Flügeln am Boden; nachts flattert sie zum Licht, Lampen und Schiffsfenster sammeln kleine Wolken davon.",
				"Nappal összecsukott szárnnyal pihen a földön; éjjel a fényhez repül, a lámpák és a hajóablakok körül kis felhőkbe gyűlnek.");
		add(rows, "bestiary.intersolarsystem.dust_moth.3",
				"Harmless. A cloud of moths round a light at night tells you where a camp or a lit ruin is.",
				"Harmlos. Eine Mottenwolke um ein Licht verrät nachts ein Lager oder eine beleuchtete Ruine.",
				"Ártalmatlan. Éjjel a fény körüli lepkefelhő elárulja, hol van egy tábor vagy kivilágított rom.");
		add(rows, "bestiary.intersolarsystem.rot_hound.1",
				"What became of the dogs: mangy, ribs showing, hunting the night in packs.",
				"Was aus den Hunden wurde: räudig, die Rippen sichtbar, nachts im Rudel auf Jagd.",
				"Ami a kutyákból lett: rühös, kilógó bordájú, éjjel falkában vadászik.");
		add(rows, "bestiary.intersolarsystem.rot_hound.2",
				"A pack circles its prey at a distance, growling, then rushes in one after another and leaps. At night one howls and the pack answers.",
				"Ein Rudel umkreist die Beute knurrend auf Abstand, dann stürmen sie nacheinander heran und springen. Nachts heult einer, und das Rudel antwortet.",
				"A falka morogva, távolról köröz a zsákmány körül, aztán egymás után rohamoznak és ugranak. Éjjel az egyik vonyít, és a falka felel.");
		add(rows, "bestiary.intersolarsystem.rot_hound.3",
				"Their bite brings wound fever: antibiotics or a hospital bed. Fight with a wall at your back, or behind a palisade. Yields bone and rotten flesh.",
				"Ihr Biss bringt Wundfieber: Antibiotika oder ein Krankenbett. Mit dem Rücken zur Wand kämpfen oder hinter einer Palisade. Gibt Knochen und verrottetes Fleisch.",
				"A harapásuk sebláz: antibiotikum vagy kórházi ágy kell. Fal mellett harcolj, vagy palánk mögül. Csontot és rothadt húst ad.");
		add(rows, "bestiary.intersolarsystem.rustback_boar.1",
				"A bristly, scarred wild pig of the ash deserts and dead forests.",
				"Ein borstiges, vernarbtes Wildschwein der Aschewüsten und toten Wälder.",
				"A hamusivatagok és halott erdők sörtés, sebhelyes vaddisznaja.");
		add(rows, "bestiary.intersolarsystem.rustback_boar.2",
				"Herds graze on whatever grows. Walk up to an adult and it gives three warning grunts, then charges. Hurt one and the whole herd turns.",
				"Herden grasen, was wächst. Wer einem Alttier zu nahe kommt, hört drei Warngrunzer, dann greift es an. Verletzt man eines, wendet sich die Herde.",
				"A csorda legel, ami nő. Ha közel mész egy felnőtthöz, háromszor figyelmeztetőn röfög, aztán ráront. Ha megsebzel egyet, az egész csorda ellened fordul.");
		add(rows, "bestiary.intersolarsystem.rustback_boar.3",
				"Step back at the first grunt. Bred with potatoes, carrots or beetroot. Yields boar meat and leather.",
				"Beim ersten Grunzen zurücktreten. Mit Kartoffeln, Karotten oder Roter Bete züchtbar. Gibt Keilerfleisch und Leder.",
				"Az első röfögésre lépj hátra. Krumplival, répával vagy céklával szaporítható. Vaddisznóhúst és bőrt ad.");
		add(rows, "bestiary.intersolarsystem.scrap_crawler.1",
				"A six-legged mining robot gone feral, living on junk. Its orange sensor glows in the dark.",
				"Ein verwilderter sechsbeiniger Bergbauroboter, der von Schrott lebt. Sein orangefarbener Sensor leuchtet im Dunkeln.",
				"Elvadult, hatlábú bányarobot, ami roncsokon él. Narancs szenzora világít a sötétben.");
		add(rows, "bestiary.intersolarsystem.scrap_crawler.2",
				"Walks with a tripod gait and climbs walls. It attacks with its drill, which also grinds at armour.",
				"Läuft im Dreibeingang und klettert Wände hoch. Greift mit dem Bohrer an, der auch Rüstung abschleift.",
				"Háromlábas járással megy, falra mászik. Fúrójával támad, ami a páncélt is koptatja.");
		add(rows, "bestiary.intersolarsystem.scrap_crawler.3",
				"Heavily plated and fire-proof: fire will not help. It breaks down into scrap, wiring, circuits and battery cells.",
				"Schwer gepanzert und feuerfest: Feuer hilft nicht. Zerfällt in Schrott, Kabel, Schaltkreise und Akkuzellen.",
				"Erősen páncélozott és tűzálló: a tűz nem segít. Fémhulladékra, vezetékre, áramkörre és akkucellára esik szét.");
		add(rows, "bestiary.intersolarsystem.sentry_drone.1",
				"A four-rotor military drone still guarding the ruin it was posted to.",
				"Eine vierrotorige Militärdrohne, die noch immer ihre Ruine bewacht.",
				"Négyrotoros katonai drón, ami még mindig őrzi a romot, ahová vezényelték.");
		add(rows, "bestiary.intersolarsystem.sentry_drone.2",
				"Patrols a few blocks up with its turret sweeping. Seeing someone, it beeps twice, locks on (the lens flashes) and fires three-round bursts while circling.",
				"Patrouilliert ein paar Blöcke hoch, der Turm schwenkt. Sieht sie jemanden, piept sie zweimal, schaltet auf (die Linse blitzt) und feuert kreisend Dreierstöße.",
				"Néhány blokk magasan járőrözik, a tornya pásztáz. Ha meglát valakit, kétszer sípol, ráközelít (villan a lencse), és körözve hármas sorozatokat lő.");
		add(rows, "bestiary.intersolarsystem.sentry_drone.3",
				"The two beeps are your warning: break line of sight. Damaged ones smoke and spark. Falls apart into scrap, wiring and circuits.",
				"Die zwei Pieptöne sind die Warnung: Sichtlinie brechen. Beschädigte rauchen und sprühen Funken. Zerfällt in Schrott, Kabel und Schaltkreise.",
				"A két sípolás a figyelmeztetés: szakítsd meg a rálátást. A sérültek füstölnek, szikráznak. Fémhulladékra, vezetékre és áramkörre esik szét.");
		add(rows, "bestiary.intersolarsystem.survivor.1",
				"One of the last people on the dead Earth, in a patched coat and a gas mask, carrying a hatchet.",
				"Einer der letzten Menschen auf der toten Erde, im geflickten Mantel mit Gasmaske und Beil.",
				"Az utolsó emberek egyike a halott Földön, foltozott kabátban, gázálarcban, baltával.");
		add(rows, "bestiary.intersolarsystem.survivor.2",
				"Keeps out of the drones' way, fights off hounds and crawlers, and does not start trouble.",
				"Geht den Drohnen aus dem Weg, wehrt Hunde und Krabbler ab und fängt keinen Streit an.",
				"Kitér a drónok útjából, elveri a kutyákat és mászókat, és nem keres bajt.");
		add(rows, "bestiary.intersolarsystem.survivor.3",
				"Talk with an empty hand; food or clean water buys something salvaged in return (a few times, then they need a while).",
				"Mit leerer Hand ansprechen; Essen oder sauberes Wasser bringt etwas Geborgenes (ein paar Mal, dann brauchen sie Zeit).",
				"Üres kézzel szólítsd meg; ételért vagy tiszta vízért valami mentett holmit ad (néhányszor, aztán idő kell neki).");
		add(rows, "bestiary.intersolarsystem.vael.1",
				"One of the old people of the station round Umbra: tall, slender, lilac-grey, with large dark eyes.",
				"Eines der alten Völker der Station um Umbra: groß, schlank, lilagrau, mit großen dunklen Augen.",
				"Az Umbra körüli állomás ősi népének egyike: magas, karcsú, lilásszürke, nagy sötét szemekkel.");
		add(rows, "bestiary.intersolarsystem.vael.2",
				"They trade in graviton chips, each in one of five roles: provisioner, artificer, archivist, builder, concierge.",
				"Sie handeln mit Gravitonchips, jede in einer von fünf Rollen: Versorger, Kunsthandwerker, Archivar, Baumeister, Concierge.",
				"Gravitonzsetonnal kereskednek, öt szerep egyikében: ellátó, mester, archivista, építő, gondnok.");
		add(rows, "bestiary.intersolarsystem.vael.3",
				"Never strike, kill or steal: the guards turn on outcasts. Gifts, trade and requests raise your standing, and their words clear with it.",
				"Nie schlagen, töten oder stehlen: die Wachen gehen auf Ausgestoßene los. Geschenke, Handel und Bitten heben dein Ansehen, und ihre Worte werden klarer.",
				"Soha ne üss, ölj vagy lopj: az őrök a kitaszítottakra támadnak. Ajándék, kereskedés és kérések emelik a hírnevedet, és vele tisztulnak a szavaik.");
		add(rows, "advancement.intersolarsystem.shiplife.root",
				"Ship Life",
				"Bordleben",
				"Hajóélet");
		add(rows, "advancement.intersolarsystem.shiplife.root.desc",
				"Step aboard the mothership: a home that travels",
				"Betritt das Mutterschiff: ein Zuhause, das reist",
				"Lépj az anyahajó fedélzetére: egy otthon, ami utazik");
		add(rows, "advancement.intersolarsystem.shiplife.sleep_aboard",
				"Lights Out",
				"Licht aus",
				"Villanyoltás");
		add(rows, "advancement.intersolarsystem.shiplife.sleep_aboard.desc",
				"Sleep in a bunk aboard the mothership",
				"Schlafe in einer Koje an Bord des Mutterschiffs",
				"Aludj egy priccsen az anyahajón");
		add(rows, "advancement.intersolarsystem.shiplife.sit",
				"Take a Seat",
				"Nimm Platz",
				"Foglalj helyet");
		add(rows, "advancement.intersolarsystem.shiplife.sit.desc",
				"Sit down on a chair, bench or seat",
				"Setz dich auf einen Stuhl, eine Bank oder einen Sitz",
				"Ülj le egy székre, padra vagy ülésre");
		add(rows, "advancement.intersolarsystem.shiplife.storage",
				"A Place for Everything",
				"Alles an seinem Platz",
				"Mindennek megvan a helye");
		add(rows, "advancement.intersolarsystem.shiplife.storage.desc",
				"Open a locker, cabinet or crate aboard",
				"Öffne einen Spind, Schrank oder eine Kiste an Bord",
				"Nyiss ki egy szekrényt, iratszekrényt vagy ládát");
		add(rows, "advancement.intersolarsystem.shiplife.fix_fault",
				"Duct Tape and Hope",
				"Klebeband und Hoffnung",
				"Szigetelőszalag és remény");
		add(rows, "advancement.intersolarsystem.shiplife.fix_fault.desc",
				"Fix a fault aboard the mothership",
				"Behebe einen Defekt an Bord des Mutterschiffs",
				"Háríts el egy hibát az anyahajón");
		add(rows, "advancement.intersolarsystem.shiplife.coop",
				"Two Hands on the Valve",
				"Zwei Hände am Ventil",
				"Két kéz a szelepen");
		add(rows, "advancement.intersolarsystem.shiplife.coop.desc",
				"Seal a reactor coolant breach together, at two stations at once",
				"Dichtet gemeinsam einen Reaktorkühlbruch ab, an zwei Stationen zugleich",
				"Zárjatok el együtt egy reaktorhűtés-szakadást, két állomáson egyszerre");
		add(rows, "advancement.intersolarsystem.shiplife.bestiary",
				"Field Notes",
				"Feldnotizen",
				"Terepjegyzetek");
		add(rows, "advancement.intersolarsystem.shiplife.bestiary.desc",
				"Watch a creature long enough to fill its whole bestiary entry",
				"Beobachte ein Wesen lange genug, um seinen ganzen Bestiariumseintrag zu füllen",
				"Figyelj meg egy lényt elég sokáig, hogy a teljes bestiárium-bejegyzése megteljen");
		add(rows, "advancement.intersolarsystem.shiplife.bestiary_all",
				"Naturalist",
				"Naturforscher",
				"Természettudós");
		add(rows, "advancement.intersolarsystem.shiplife.bestiary_all.desc",
				"Fill the bestiary entry of every creature",
				"Fülle den Bestiariumseintrag jedes Wesens",
				"Töltsd ki minden lény bestiárium-bejegyzését");
		add(rows, "mothership.intersolarsystem.fault.reactor",
				"Reactor coolant breach",
				"Reaktorkühlbruch",
				"Reaktorhűtés-szakadás");
		add(rows, "mothership.intersolarsystem.diag.fix_reactor",
				"%s: two crew must seal it, each with a repair kit at a different station (helm, repair station, navigation console), the second within a minute of the first.",
				"%s: zwei Leute müssen abdichten, jeder mit einem Reparaturset an einer anderen Station (Steuer, Reparaturstation, Navigationskonsole), der zweite binnen einer Minute.",
				"%s: két embernek kell elzárnia, mindkettőnek javítókészlettel, két külön állomáson (kormány, javítóállomás, navigációs konzol), a másodiknak egy percen belül.");
		add(rows, "mothership.intersolarsystem.diag.fix_coop",
				"Takes two: one person cannot seal both sides of the loop.",
				"Braucht zwei: eine Person kann nicht beide Seiten des Kreislaufs abdichten.",
				"Két ember kell: egyedül nem lehet a kör mindkét oldalát elzárni.");
		add(rows, "mothership.intersolarsystem.coop_half",
				"%s sealed one side of the reactor loop. Someone else: seal the other side at another station within %s seconds!",
				"%s hat eine Seite des Reaktorkreislaufs abgedichtet. Jemand anderes: die andere Seite an einer anderen Station binnen %s Sekunden!",
				"%s elzárta a reaktorkör egyik oldalát. Valaki más zárja el a másikat egy másik állomáson %s másodpercen belül!");
		add(rows, "mothership.intersolarsystem.coop_need_other",
				"You hold this side. The other side needs a second crew member.",
				"Du hältst diese Seite. Die andere Seite braucht ein zweites Besatzungsmitglied.",
				"Te tartod ezt az oldalt. A másikhoz egy második ember kell.");
		add(rows, "mothership.intersolarsystem.coop_same_spot",
				"Too close to the first seal: the other side of the loop is at a station at least %s blocks away.",
				"Zu nah an der ersten Dichtung: die andere Seite liegt an einer Station mindestens %s Blöcke entfernt.",
				"Túl közel az első záráshoz: a kör másik oldala legalább %s blokkra lévő állomáson van.");
		add(rows, "mothership.intersolarsystem.coop_expired",
				"The first seal gave way: the reactor loop is open again. Both sides, together this time.",
				"Die erste Dichtung hat nachgegeben: der Reaktorkreislauf ist wieder offen. Beide Seiten, diesmal gemeinsam.",
				"Az első zárás engedett: a reaktorkör újra nyitva. Mindkét oldalt, ezúttal együtt.");
		add(rows, "block.intersolarsystem.storm_forecaster",
				"Storm Forecaster",
				"Sturmvorhersage",
				"Viharelőrejelző");
		add(rows, "hud.intersolarsystem.slot.forecast",
				"Storm countdown",
				"Sturm-Countdown",
				"Vihar-visszaszámláló");
		add(rows, "hint.intersolarsystem.look.forecast",
				"Right-click: read the forecast",
				"Rechtsklick: Vorhersage lesen",
				"Jobb klikk: az előrejelzés");
		add(rows, "forecast.intersolarsystem.now",
				"%s: %s left",
				"%s: noch %s",
				"%s: még %s");
		add(rows, "forecast.intersolarsystem.coming",
				"%s in %s",
				"%s in %s",
				"%s %s múlva");
		add(rows, "forecast.intersolarsystem.here",
				"Here",
				"Hier",
				"Itt");
		add(rows, "forecast.intersolarsystem.earth_feed",
				"Earth's satellite feed:",
				"Erd-Satellitenfeed:",
				"A földi műholdas adás:");
		add(rows, "forecast.intersolarsystem.how",
				"Carry it, or place it within ten blocks: the countdown to this world's next danger shows at the top of the screen.",
				"Bei dir tragen oder im Umkreis von zehn Blöcken aufstellen: der Countdown zur nächsten Gefahr dieser Welt erscheint oben am Bildschirm.",
				"Vidd magadnál, vagy tedd le tíz blokkon belül: a képernyő tetején megjelenik a visszaszámlálás a világ következő veszélyéig.");
		add(rows, "forecast.intersolarsystem.hazard.calm",
				"Calm: nothing on the way",
				"Ruhig: nichts im Anzug",
				"Nyugalom: semmi sem közeleg");
		add(rows, "forecast.intersolarsystem.hazard.dust_storm",
				"Dust storm",
				"Staubsturm",
				"Porvihar");
		add(rows, "forecast.intersolarsystem.hazard.solar_flare",
				"Solar flare",
				"Sonneneruption",
				"Napkitörés");
		add(rows, "forecast.intersolarsystem.hazard.ring_storm",
				"Ring storm",
				"Ringsturm",
				"Gyűrűvihar");
		add(rows, "forecast.intersolarsystem.hazard.solar_storm",
				"Solar storm",
				"Sonnensturm",
				"Napvihar");
		add(rows, "forecast.intersolarsystem.hazard.quiet_space",
				"Space weather quiet",
				"Weltraumwetter ruhig",
				"Nyugodt űridőjárás");
		add(rows, "forecast.intersolarsystem.hazard.no_feed",
				"No forecast feed for this world",
				"Kein Vorhersagefeed für diese Welt",
				"Ehhez a világhoz nincs előrejelzés");
		add(rows, "entity.intersolarsystem.sky_whale",
				"Sky Whale",
				"Himmelswal",
				"Égbálna");
		add(rows, "entity.intersolarsystem.sulfur_colossus",
				"Sulphur Colossus",
				"Schwefelkoloss",
				"Kénkolosszus");
		add(rows, "entity.intersolarsystem.ice_medusa",
				"Ice-Light Medusa",
				"Eislicht-Meduse",
				"Jégfény-medúza");
		add(rows, "entity.intersolarsystem.dune_trap",
				"Dune Trap",
				"Dünenfalle",
				"Dűnecsapda");
		add(rows, "entity.intersolarsystem.acid_swarm",
				"Acid Mist Swarm",
				"Säurenebelschwarm",
				"Savköd-raj");
		add(rows, "item.intersolarsystem.sky_whale_spawn_egg",
				"Sky Whale Spawn Egg",
				"Himmelswal-Spawn-Ei",
				"Égbálna idézőtojás");
		add(rows, "item.intersolarsystem.sulfur_colossus_spawn_egg",
				"Sulphur Colossus Spawn Egg",
				"Schwefelkoloss-Spawn-Ei",
				"Kénkolosszus idézőtojás");
		add(rows, "item.intersolarsystem.ice_medusa_spawn_egg",
				"Ice-Light Medusa Spawn Egg",
				"Eislicht-Meduse-Spawn-Ei",
				"Jégfény-medúza idézőtojás");
		add(rows, "item.intersolarsystem.dune_trap_spawn_egg",
				"Dune Trap Spawn Egg",
				"Dünenfallen-Spawn-Ei",
				"Dűnecsapda idézőtojás");
		add(rows, "item.intersolarsystem.acid_swarm_spawn_egg",
				"Acid Mist Swarm Spawn Egg",
				"Säurenebelschwarm-Spawn-Ei",
				"Savköd-raj idézőtojás");
		add(rows, "item.intersolarsystem.lightning_gland",
				"Lightning Gland",
				"Blitzdrüse",
				"Villámmirigy");
		add(rows, "item.intersolarsystem.bottled_lightning",
				"Bottled Lightning",
				"Flaschenblitz",
				"Palackozott villám");
		add(rows, "item.intersolarsystem.sulfur_heart",
				"Sulphur Heart",
				"Schwefelherz",
				"Kénszív");
		add(rows, "item.intersolarsystem.medusa_gel",
				"Medusa Gel",
				"Medusengel",
				"Medúzazselé");
		add(rows, "item.intersolarsystem.dune_mandible",
				"Dune Trap Mandible",
				"Dünenfallen-Mandibel",
				"Dűnecsapda-rágó");
		add(rows, "tooltip.intersolarsystem.lightning_gland",
				"A sky whale's lightning sac. 6 steps of charge in a sonic deterrent.",
				"Der Blitzsack eines Himmelswals. 6 Ladestufen im Schallabwehrgerät.",
				"Egy égbálna villámzsákja. 6 töltésfok a hangriasztóban.");
		add(rows, "tooltip.intersolarsystem.bottled_lightning",
				"Milked from a charged sky whale. Drink (helmet off): a jolt, then a minute of speed and haste.",
				"Von einem geladenen Himmelswal gemolken. Trinken (Helm ab): ein Schlag, dann eine Minute Tempo und Eile.",
				"Feltöltött égbálnából fejve. Megiszod (sisak nélkül): egy rázás, aztán egy perc gyorsaság és sietség.");
		add(rows, "tooltip.intersolarsystem.sulfur_heart",
				"The colossus's core, still hot. Crafts into four blaze rods.",
				"Der Kern des Kolosses, noch heiß. Ergibt vier Lohenruten.",
				"A kolosszus magja, még mindig forró. Négy őrlángrudat ad.");
		add(rows, "tooltip.intersolarsystem.medusa_gel",
				"Cold, glowing gel. Crafts into two glow ink sacs.",
				"Kaltes, leuchtendes Gel. Ergibt zwei Leuchttintenbeutel.",
				"Hideg, világító zselé. Két világító tintazsákot ad.");
		add(rows, "tooltip.intersolarsystem.dune_mandible",
				"Hard as tool steel. Mends a tooth blade like a Burrower's tooth.",
				"Hart wie Werkzeugstahl. Repariert eine Zahnklinge wie ein Bohrwurmzahn.",
				"Kemény, mint a szerszámacél. A fogpengét úgy javítja, mint a Mélyfúró foga.");
		add(rows, "creature.intersolarsystem.sky_whale.aboard",
				"You climb onto the sky whale's back. Sneak to climb off (over the clouds!).",
				"Du kletterst auf den Rücken des Himmelswals. Schleichen zum Absteigen (über den Wolken!).",
				"Felmászol az égbálna hátára. Lopakodással szállsz le (a felhők fölött!).");
		add(rows, "creature.intersolarsystem.sky_whale.flat",
				"The sacs are nearly empty: nothing to milk yet.",
				"Die Säcke sind fast leer: noch nichts zu melken.",
				"A zsákok szinte üresek: még nincs mit lefejni.");
		add(rows, "creature.intersolarsystem.ice_medusa.stung",
				"Stung! You can barely move.",
				"Genesselt! Du kannst dich kaum bewegen.",
				"Megcsípett! Alig tudsz mozdulni.");
		add(rows, "creature.intersolarsystem.acid_swarm.corroding",
				"The acid mist is eating your suit!",
				"Der Säurenebel frisst deinen Anzug!",
				"A savköd marja a ruhádat!");
		add(rows, "creature.intersolarsystem.acid_swarm.hull",
				"The acid mist is etching the ship's hull: armour %s%%.",
				"Der Säurenebel ätzt die Schiffshülle: Panzerung %s%%.",
				"A savköd marja a hajótestet: páncél %s%%.");
		add(rows, "bestiary.intersolarsystem.sky_whale.1",
				"A gas-bag the size of a house drifting over the cloud decks of Jupiter and Saturn, feeding tendrils hanging under it and lightning sacs along its flanks.",
				"Ein hausgroßer Gassack, der über den Wolkendecks von Jupiter und Saturn treibt, Fangfäden darunter und Blitzsäcke an den Flanken.",
				"Ház méretű gázzsák, amely a Jupiter és a Szaturnusz felhőfedélzetei fölött sodródik; alatta tápláló csápok, oldalán villámzsákok.");
		add(rows, "bestiary.intersolarsystem.sky_whale.2",
				"It soaks charge from the storms; as the sacs fill they glow and flicker, and then it lets go a ring of lightning round itself. Anything that hurts it gets the whole charge.",
				"Es saugt Ladung aus den Stürmen; füllen sich die Säcke, glühen und flackern sie, dann entlädt es einen Blitzring um sich. Wer es verletzt, bekommt die ganze Ladung.",
				"A viharokból szívja a töltést; ahogy telnek a zsákok, izzanak és vibrálnak, aztán villámgyűrűt ereszt maga köré. Aki megsebzi, a teljes töltést kapja.");
		add(rows, "bestiary.intersolarsystem.sky_whale.3",
				"Peaceful. Use it to climb on (up to four ride); with an empty bottle a rider milks bottled lightning. Yields lightning glands and hide.",
				"Friedlich. Benutzen zum Aufsteigen (bis zu vier); mit leerer Flasche melkt ein Reiter Flaschenblitz. Gibt Blitzdrüsen und Haut.",
				"Békés. Használattal felmászol rá (legfeljebb négyen); üres palackkal a lovas palackozott villámot fej. Villámmirigyet és bőrt ad.");
		add(rows, "bestiary.intersolarsystem.sulfur_colossus.1",
				"A walking volcano of Io: a hill of crusted sulphur on four stumps, a vent on its back that never stops smoking.",
				"Ein wandelnder Vulkan auf Io: ein Hügel aus verkrustetem Schwefel auf vier Stümpfen, auf dem Rücken ein ewig rauchender Schlot.",
				"Az Io vándorló vulkánja: kérges kéndomb négy tuskón, a hátán szüntelenül füstölgő kürtő.");
		add(rows, "bestiary.intersolarsystem.sulfur_colossus.2",
				"It feeds on heat and tastes it from fifty metres: lit furnaces, campfires, lava, and anyone carrying a torch, lantern or lava. Fires it drinks out; people it stamps on and pelts with molten sulphur.",
				"Es frisst Wärme und schmeckt sie auf fünfzig Meter: brennende Öfen, Lagerfeuer, Lava und jeden mit Fackel, Laterne oder Lava. Feuer trinkt es aus, Menschen zertrampelt und bewirft es mit flüssigem Schwefel.",
				"Hővel táplálkozik, ötven méterről érzi: égő kemence, tábortűz, láva, és bárki, aki fáklyát, lámpást vagy lávát visz. A tüzet kiissza, az embereket letapossa és olvadt kénnel dobálja.");
		add(rows, "bestiary.intersolarsystem.sulfur_colossus.3",
				"Walk dark and cold and it never notices you. Snowballs crack its crust, water seizes it up, a sonic pulse turns it. Yields a sulphur heart.",
				"Wer dunkel und kalt geht, bleibt unbemerkt. Schneebälle sprengen die Kruste, Wasser lähmt es, ein Schallimpuls dreht es um. Gibt ein Schwefelherz.",
				"Sötétben és hidegen járva észre sem vesz. A hógolyó megrepeszti a kérgét, a víz megbénítja, a hangimpulzus elfordítja. Kénszívet ad.");
		add(rows, "bestiary.intersolarsystem.ice_medusa.1",
				"Bells of cold blue light the size of a person in Europa's sea, trailing three metres of tentacles, drifting in swarms of half a dozen or more.",
				"Glocken aus kaltem blauem Licht in Menschengröße in Europas Meer, mit drei Metern Tentakeln, in Schwärmen ab einem halben Dutzend.",
				"Emberméretű hideg, kék fénybúrák Európé tengerében, háromméteres csápokkal, fél tucatnyi vagy nagyobb rajokban.");
		add(rows, "bestiary.intersolarsystem.ice_medusa.2",
				"They pulse in waves round the swarm. Drawn to light: a diver with a lamp is found from twenty-five metres, one in the dark only up close.",
				"Sie pulsieren in Wellen durch den Schwarm. Licht zieht sie an: Ein Taucher mit Lampe wird auf fünfundzwanzig Meter gefunden, einer im Dunkeln erst aus der Nähe.",
				"Hullámokban lüktetnek a rajban. A fény vonzza őket: a lámpás búvárt huszonöt méterről megtalálják, a sötétben lévőt csak közelről.");
		add(rows, "bestiary.intersolarsystem.ice_medusa.3",
				"A tentacle's touch paralyses for three seconds and stings with cold; a paralysed diver drifts into the next. Put the lights out. Yields medusa gel.",
				"Eine Tentakelberührung lähmt drei Sekunden und brennt vor Kälte; ein Gelähmter treibt in die nächste. Licht aus. Gibt Medusengel.",
				"A csáp érintése három másodpercre megbénít és fagyosan csíp; a megbénult búvár a következőbe sodródik. Oltsd le a fényt. Medúzazselét ad.");
		add(rows, "bestiary.intersolarsystem.dune_trap.1",
				"An antlion the size of a car under Titan's tholin dunes; only its mandible tips break the sand, with a faint trickle of grains over them.",
				"Ein autogroßer Ameisenlöwe unter Titans Tholindünen; nur die Mandibelspitzen ragen aus dem Sand, über die ein feines Rieseln läuft.",
				"Autóméretű hangyaleső a Titán tholindűnéi alatt; csak a rágói hegye látszik ki a homokból, rajta halk homokpergés.");
		add(rows, "bestiary.intersolarsystem.dune_trap.2",
				"Walk within seven metres and the dune drains into a funnel round it; everything on the slope slides towards the jaws, which close on whatever reaches the bottom.",
				"Wer sieben Meter herankommt, dem läuft die Düne zu einem Trichter ab; alles am Hang rutscht zu den Kiefern, die sich am Grund schließen.",
				"Hét méteren belül a dűne tölcsérré omlik körülötte; minden a lejtőn az állkapcsok felé csúszik, amelyek összezárulnak az alján.");
		add(rows, "bestiary.intersolarsystem.dune_trap.3",
				"Sprint and jump up the slope to escape, or hurt it enough and it lets go and sinks; the dune fills in again. Yields mandibles that mend a tooth blade.",
				"Sprinten und den Hang hochspringen rettet, oder genug verletzen, dann lässt sie los und sinkt; die Düne füllt sich wieder. Gibt Mandibeln, die eine Zahnklinge reparieren.",
				"Sprintelve, ugrálva menekülhetsz a lejtőn, vagy ha eléggé megsebzed, elenged és lesüllyed; a dűne újra feltöltődik. Rágót ad, amely a fogpengét javítja.");
		add(rows, "bestiary.intersolarsystem.acid_swarm.1",
				"Tens of thousands of floating motes in Venus's upper clouds, each a droplet of sulphuric acid in a living skin, moving as one.",
				"Zehntausende schwebende Teilchen in den oberen Wolken der Venus, jedes ein Tropfen Schwefelsäure in lebender Haut, die sich wie eines bewegen.",
				"Több tízezer lebegő pötty a Vénusz felső felhőiben, mindegyik egy élő hártyába zárt kénsavcsepp, és egyként mozognak.");
		add(rows, "bestiary.intersolarsystem.acid_swarm.2",
				"It takes shapes: a loose sphere as it drifts, a ring round what it has found, a closing spiral, then an arrowhead as it dives through. Inside it suits are eaten fast and skin burns; near a landed ship it etches the hull armour.",
				"Es bildet Formen: eine lockere Kugel beim Treiben, einen Ring um seine Beute, eine enger werdende Spirale, dann eine Pfeilspitze beim Sturzflug. Darin werden Anzüge schnell zerfressen; nahe einem gelandeten Schiff ätzt es die Hüllenpanzerung.",
				"Alakokat ölt: laza gömb sodródás közben, gyűrű a zsákmány körül, szűkülő spirál, majd nyílhegy, ahogy átzúdul rajta. Benne a ruha gyorsan kopik, a bőr ég; leszállt hajó közelében a hajótest páncélját marja.");
		add(rows, "bestiary.intersolarsystem.acid_swarm.3",
				"Blades and arrows only thin it a little; a sonic pulse breaks it up entirely and it takes a long time to come together. Yields acid glands.",
				"Klingen und Pfeile dünnen es nur etwas aus; ein Schallimpuls zerstreut es ganz, und es braucht lange, um sich zu sammeln. Gibt Säuredrüsen.",
				"Penge és nyíl csak kicsit ritkítja; a hangimpulzus teljesen szétveri, és sokáig tart, mire újra összeáll. Savmirigyet ad.");

		add(rows, "advancement.intersolarsystem.giants.root",
				"Here Be Giants",
				"Hier sind Riesen",
				"Itt óriások élnek");
		add(rows, "advancement.intersolarsystem.giants.root.desc",
				"Strike one of the giants of the worlds",
				"Triff einen der Riesen der Welten",
				"Sebezz meg egyet a világok óriásai közül");
		add(rows, "advancement.intersolarsystem.giants.slayer",
				"Giant Slayer",
				"Riesentöter",
				"Óriásölő");
		add(rows, "advancement.intersolarsystem.giants.slayer.desc",
				"Bring down a giant",
				"Fälle einen Riesen",
				"Ejts el egy óriást");
		add(rows, "advancement.intersolarsystem.giants.all",
				"Bigger They Come",
				"Je größer sie sind",
				"Minél nagyobb");
		add(rows, "advancement.intersolarsystem.giants.all.desc",
				"Bring down every kind of giant: the Choir, the Burrower, the sky whale, the colossus, the dune trap and the acid swarm",
				"Fälle jede Art Riese: Chor, Bohrwurm, Himmelswal, Koloss, Dünenfalle und Säureschwarm",
				"Ejts el minden óriásfajt: a Kórust, a Mélyfúrót, az égbálnát, a kolosszust, a dűnecsapdát és a savköd-rajt");
		add(rows, "advancement.intersolarsystem.giants.cold_shoulder",
				"Cold Shoulder",
				"Kalte Schulter",
				"Hidegzuhany");
		add(rows, "advancement.intersolarsystem.giants.cold_shoulder.desc",
				"Crack a sulphur colossus's crust with a snowball",
				"Sprenge die Kruste eines Schwefelkolosses mit einem Schneeball",
				"Repeszd meg egy kénkolosszus kérgét hógolyóval");
		add(rows, "advancement.intersolarsystem.giants.whale_rider",
				"Whale Rider",
				"Walreiter",
				"Bálnalovas");
		add(rows, "advancement.intersolarsystem.giants.whale_rider.desc",
				"Climb onto a sky whale's back",
				"Klettere auf den Rücken eines Himmelswals",
				"Mássz fel egy égbálna hátára");
		add(rows, "advancement.intersolarsystem.giants.dodge",
				"Matador",
				"Matador",
				"Matador");
		add(rows, "advancement.intersolarsystem.giants.dodge.desc",
				"Swim aside from a Deep Choir's charge at the last moment",
				"Weiche im letzten Moment dem Angriff eines Tiefenchors aus",
				"Az utolsó pillanatban ússz félre egy Mély Kórus rohama elől");
		add(rows, "block.intersolarsystem.saturn_cream_cloud",
				"Saturnian Cream Cloud",
				"Cremefarbene Saturnwolke",
				"Krémszínű szaturnuszi felhő");
		add(rows, "block.intersolarsystem.saturn_amber_cloud",
				"Saturnian Amber Cloud",
				"Bernsteinfarbene Saturnwolke",
				"Borostyán szaturnuszi felhő");
		add(rows, "block.intersolarsystem.great_white_spot_cloud",
				"Great White Spot Cloud",
				"Wolke des Großen Weißen Flecks",
				"Nagy Fehér Folt felhője");
		add(rows, "block.intersolarsystem.saturn_deep_haze",
				"Saturnian Deep Haze",
				"Saturn-Tiefendunst",
				"Szaturnuszi mélypára");
		add(rows, "block.intersolarsystem.uranus_cyan_cloud",
				"Uranian Cyan Cloud",
				"Cyanfarbene Uranuswolke",
				"Ciánkék uránuszi felhő");
		add(rows, "block.intersolarsystem.uranus_polar_haze",
				"Uranian Polar Haze",
				"Uranus-Polardunst",
				"Uránuszi sarki pára");
		add(rows, "block.intersolarsystem.uranus_storm_cloud",
				"Uranian Storm Cloud",
				"Uranus-Sturmwolke",
				"Uránuszi viharfelhő");
		add(rows, "block.intersolarsystem.uranus_deep_haze",
				"Uranian Deep Haze",
				"Uranus-Tiefendunst",
				"Uránuszi mélypára");
		add(rows, "block.intersolarsystem.neptune_azure_cloud",
				"Neptunian Azure Cloud",
				"Azurblaue Neptunwolke",
				"Azúrkék neptunuszi felhő");
		add(rows, "block.intersolarsystem.neptune_cobalt_cloud",
				"Neptunian Cobalt Cloud",
				"Kobaltblaue Neptunwolke",
				"Kobaltkék neptunuszi felhő");
		add(rows, "block.intersolarsystem.scooter_cloud",
				"Scooter Cloud",
				"Scooter-Wolke",
				"Robogó felhő");
		add(rows, "block.intersolarsystem.neptune_deep_haze",
				"Neptunian Deep Haze",
				"Neptun-Tiefendunst",
				"Neptunuszi mélypára");
		add(rows, "screen.intersolarsystem.skyview.title",
				"Sky Viewer",
				"Himmelsbetrachter",
				"Égbolt-néző");
		add(rows, "screen.intersolarsystem.skyview.hint",
				"The whole sky from here: pan, zoom, photograph",
				"Der ganze Himmel von hier: schwenken, zoomen, fotografieren",
				"Az egész égbolt innen: pásztázz, nagyíts, fotózz");
		add(rows, "screen.intersolarsystem.skyview.status",
				"RA %s  Dec %s  field %s  · %s · %s plates",
				"RA %s  Dek %s  Feld %s  · %s · %s Platten",
				"RA %s  Dek %s  látómező %s  · %s · %s lemez");
		add(rows, "screen.intersolarsystem.skyview.keys",
				"Drag/arrows pan · scroll/Q E zoom · Space photograph · L labels · Esc done",
				"Ziehen/Pfeile schwenken · Rad/Q E zoomen · Leertaste Foto · L Namen · Esc fertig",
				"Húzás/nyilak: pásztázás · görgő/Q E: nagyítás · Szóköz: fotó · L: feliratok · Esc: kész");
		add(rows, "screen.intersolarsystem.skyview.zoom_in",
				"%s is in the crosshair: zoom in for a proper plate.",
				"%s ist im Fadenkreuz: näher heranzoomen für eine gute Platte.",
				"%s a célkeresztben: nagyíts rá a jó felvételhez.");
		add(rows, "screen.intersolarsystem.skyview.nothing",
				"Nothing in the crosshair worth a plate.",
				"Nichts im Fadenkreuz, das eine Platte lohnt.",
				"Semmi a célkeresztben, ami megérne egy lemezt.");
		add(rows, "screen.intersolarsystem.skyview.new",
				"New plate: %s!",
				"Neue Platte: %s!",
				"Új felvétel: %s!");
		add(rows, "screen.intersolarsystem.skyview.again",
				"%s, again (already in the album).",
				"%s, noch einmal (schon im Album).",
				"%s, megint (már benne van az albumban).");
		add(rows, "screen.intersolarsystem.skyview.from.earth",
				"from Earth",
				"von der Erde",
				"a Földről");
		add(rows, "screen.intersolarsystem.skyview.from.venus",
				"from Venus",
				"von der Venus",
				"a Vénuszról");
		add(rows, "screen.intersolarsystem.skyview.from.mercury",
				"from Mercury",
				"vom Merkur",
				"a Merkúrról");
		add(rows, "screen.intersolarsystem.skyview.from.mars",
				"from Mars",
				"vom Mars",
				"a Marsról");
		add(rows, "screen.intersolarsystem.skyview.from.belt",
				"from the asteroid belt",
				"vom Asteroidengürtel",
				"a kisbolygóövből");
		add(rows, "screen.intersolarsystem.skyview.from.jupiter",
				"from Jupiter",
				"vom Jupiter",
				"a Jupiterről");
		add(rows, "screen.intersolarsystem.skyview.from.saturn",
				"from Saturn",
				"vom Saturn",
				"a Szaturnuszról");
		add(rows, "screen.intersolarsystem.skyview.from.uranus",
				"from Uranus",
				"vom Uranus",
				"az Uránuszról");
		add(rows, "screen.intersolarsystem.skyview.from.neptune",
				"from Neptune",
				"vom Neptun",
				"a Neptunuszról");
		add(rows, "screen.intersolarsystem.skyview.from.kuiper",
				"from the Kuiper belt",
				"vom Kuipergürtel",
				"a Kuiper-övből");
		add(rows, "screen.intersolarsystem.skyview.from.oort",
				"from the Oort cloud",
				"von der Oortschen Wolke",
				"az Oort-felhőből");
		add(rows, "screen.intersolarsystem.skyview.from.sun",
				"from Helios",
				"von Helios",
				"a Hélioszról");
		add(rows, "screen.intersolarsystem.skyview.from.proxima",
				"from Proxima",
				"von Proxima",
				"a Proximáról");
		add(rows, "screen.intersolarsystem.skyview.from.alpha",
				"from Alpha Centauri",
				"von Alpha Centauri",
				"az Alfa Centauriról");
		add(rows, "space_crane.intersolarsystem.scope.skyview",
				"Sky viewer",
				"Himmelsbetrachter",
				"Égbolt-néző");
		add(rows, "sky.intersolarsystem.photo_new",
				"A new plate in the album: %s.",
				"Eine neue Platte im Album: %s.",
				"Új felvétel az albumban: %s.");
		add(rows, "sky.intersolarsystem.photo_known",
				"Nothing new for the album this time.",
				"Diesmal nichts Neues fürs Album.",
				"Ezúttal semmi új az albumba.");
		add(rows, "log.intersolarsystem.sky_photo",
				"Photographed with the telescope: %s.",
				"Mit dem Teleskop fotografiert: %s.",
				"Lefotózva a távcsővel: %s.");
		add(rows, "sky.intersolarsystem.figure.orion",
				"Orion",
				"Orion",
				"Orion");
		add(rows, "sky.intersolarsystem.figure.plough",
				"The Plough",
				"Großer Wagen",
				"Göncölszekér");
		add(rows, "sky.intersolarsystem.figure.cassiopeia",
				"Cassiopeia",
				"Kassiopeia",
				"Kassziopeia");
		add(rows, "sky.intersolarsystem.figure.crux",
				"Southern Cross",
				"Kreuz des Südens",
				"Dél Keresztje");
		add(rows, "sky.intersolarsystem.figure.cygnus",
				"Cygnus",
				"Schwan",
				"Hattyú");
		add(rows, "sky.intersolarsystem.figure.scorpius",
				"Scorpius",
				"Skorpion",
				"Skorpió");
		add(rows, "sky.intersolarsystem.target.sirius",
				"Sirius",
				"Sirius",
				"Szíriusz");
		add(rows, "sky.intersolarsystem.target.betelgeuse",
				"Betelgeuse",
				"Beteigeuze",
				"Betelgeuze");
		add(rows, "sky.intersolarsystem.target.rigel",
				"Rigel",
				"Rigel",
				"Rigel");
		add(rows, "sky.intersolarsystem.target.vega",
				"Vega",
				"Wega",
				"Vega");
		add(rows, "sky.intersolarsystem.target.polaris",
				"Polaris",
				"Polarstern",
				"Sarkcsillag");
		add(rows, "sky.intersolarsystem.target.antares",
				"Antares",
				"Antares",
				"Antares");
		add(rows, "sky.intersolarsystem.target.deneb",
				"Deneb",
				"Deneb",
				"Deneb");
		add(rows, "sky.intersolarsystem.target.alpha_centauri",
				"Alpha Centauri",
				"Alpha Centauri",
				"Alfa Centauri");
		add(rows, "sky.intersolarsystem.target.proxima_centauri",
				"Proxima Centauri",
				"Proxima Centauri",
				"Proxima Centauri");
		add(rows, "sky.intersolarsystem.target.andromeda",
				"Andromeda Galaxy",
				"Andromedagalaxie",
				"Androméda-galaxis");
		add(rows, "sky.intersolarsystem.target.triangulum",
				"Triangulum Galaxy",
				"Dreiecksgalaxie",
				"Triangulum-galaxis");
		add(rows, "sky.intersolarsystem.target.large_magellanic_cloud",
				"Large Magellanic Cloud",
				"Große Magellansche Wolke",
				"Nagy Magellán-felhő");
		add(rows, "sky.intersolarsystem.target.small_magellanic_cloud",
				"Small Magellanic Cloud",
				"Kleine Magellansche Wolke",
				"Kis Magellán-felhő");
		add(rows, "sky.intersolarsystem.target.whirlpool",
				"Whirlpool Galaxy",
				"Whirlpool-Galaxie",
				"Örvény-galaxis");
		add(rows, "sky.intersolarsystem.target.sombrero",
				"Sombrero Galaxy",
				"Sombrerogalaxie",
				"Sombrero-galaxis");
		add(rows, "sky.intersolarsystem.target.orion_nebula",
				"Orion Nebula",
				"Orionnebel",
				"Orion-köd");
		add(rows, "sky.intersolarsystem.target.carina_nebula",
				"Carina Nebula",
				"Carinanebel",
				"Carina-köd");
		add(rows, "sky.intersolarsystem.target.crab_nebula",
				"Crab Nebula",
				"Krebsnebel",
				"Rák-köd");
		add(rows, "sky.intersolarsystem.target.ring_nebula",
				"Ring Nebula",
				"Ringnebel",
				"Gyűrű-köd");
		add(rows, "sky.intersolarsystem.target.pleiades",
				"The Pleiades",
				"Plejaden",
				"Fiastyúk");
		add(rows, "sky.intersolarsystem.target.omega_centauri",
				"Omega Centauri",
				"Omega Centauri",
				"Omega Centauri");
		add(rows, "sky.intersolarsystem.target.galactic_centre",
				"The Galactic Centre",
				"Das galaktische Zentrum",
				"A Tejútrendszer középpontja");
		add(rows, "sky.intersolarsystem.target.umbra",
				"Umbra's dark lens",
				"Umbras dunkle Linse",
				"Umbra sötét lencséje");
		add(rows, "sky.intersolarsystem.target.sun",
				"The Sun",
				"Die Sonne",
				"A Nap");
		add(rows, "sky.intersolarsystem.target.mercury",
				"Mercury",
				"Merkur",
				"Merkúr");
		add(rows, "sky.intersolarsystem.target.venus",
				"Venus",
				"Venus",
				"Vénusz");
		add(rows, "sky.intersolarsystem.target.earth",
				"Earth",
				"Erde",
				"Föld");
		add(rows, "sky.intersolarsystem.target.mars",
				"Mars",
				"Mars",
				"Mars");
		add(rows, "sky.intersolarsystem.target.jupiter",
				"Jupiter",
				"Jupiter",
				"Jupiter");
		add(rows, "sky.intersolarsystem.target.saturn",
				"Saturn",
				"Saturn",
				"Szaturnusz");
		add(rows, "sky.intersolarsystem.target.uranus",
				"Uranus",
				"Uranus",
				"Uránusz");
		add(rows, "sky.intersolarsystem.target.neptune",
				"Neptune",
				"Neptun",
				"Neptunusz");
		add(rows, "sky.intersolarsystem.target.pluto",
				"Pluto",
				"Pluto",
				"Plútó");
		add(rows, "sky.intersolarsystem.target.moon",
				"The Moon",
				"Der Mond",
				"A Hold");
		add(rows, "sky.intersolarsystem.target.io",
				"Io",
				"Io",
				"Io");
		add(rows, "sky.intersolarsystem.target.europa",
				"Europa",
				"Europa",
				"Európa");
		add(rows, "sky.intersolarsystem.target.ganymede",
				"Ganymede",
				"Ganymed",
				"Ganümédész");
		add(rows, "sky.intersolarsystem.target.callisto",
				"Callisto",
				"Kallisto",
				"Kallisztó");
		add(rows, "sky.intersolarsystem.target.titan",
				"Titan",
				"Titan",
				"Titán");
		add(rows, "sky.intersolarsystem.target.enceladus",
				"Enceladus",
				"Enceladus",
				"Enceladus");
		add(rows, "sky.intersolarsystem.target.miranda",
				"Miranda",
				"Miranda",
				"Miranda");
		add(rows, "sky.intersolarsystem.target.titania",
				"Titania",
				"Titania",
				"Titánia");
		add(rows, "sky.intersolarsystem.target.triton",
				"Triton",
				"Triton",
				"Triton");
		add(rows, "sky.intersolarsystem.target.charon",
				"Charon",
				"Charon",
				"Kharón");
		add(rows, "advancement.intersolarsystem.sky.first_photo",
				"Plate One",
				"Platte eins",
				"Első lemez");
		add(rows, "advancement.intersolarsystem.sky.first_photo.desc",
				"Photograph something in the telescope's sky viewer",
				"Fotografiere etwas im Himmelsbetrachter des Teleskops",
				"Fotózz le valamit a távcső égbolt-nézőjében");
		add(rows, "advancement.intersolarsystem.sky.andromeda",
				"Two and a Half Million Years",
				"Zweieinhalb Millionen Jahre",
				"Két és fél millió év");
		add(rows, "advancement.intersolarsystem.sky.andromeda.desc",
				"Photograph the Andromeda Galaxy",
				"Fotografiere die Andromedagalaxie",
				"Fotózd le az Androméda-galaxist");
		add(rows, "advancement.intersolarsystem.sky.galaxies",
				"Island Universes",
				"Welteninseln",
				"Világszigetek");
		add(rows, "advancement.intersolarsystem.sky.galaxies.desc",
				"Photograph every galaxy in the catalogue",
				"Fotografiere jede Galaxie des Katalogs",
				"Fotózd le a katalógus összes galaxisát");
		add(rows, "advancement.intersolarsystem.sky.dark_lens",
				"Bent Light",
				"Gebeugtes Licht",
				"Elhajlott fény");
		add(rows, "advancement.intersolarsystem.sky.dark_lens.desc",
				"Photograph the ring of bent starlight round Umbra",
				"Fotografiere den Ring gebeugten Sternenlichts um Umbra",
				"Fotózd le az elhajlott csillagfény gyűrűjét Umbra körül");
		add(rows, "advancement.intersolarsystem.sky.catalogue",
				"Star Catalogue",
				"Sternkatalog",
				"Csillagkatalógus");
		add(rows, "advancement.intersolarsystem.sky.catalogue.desc",
				"Have thirty different targets in the sky album",
				"Habe dreißig verschiedene Ziele im Himmelsalbum",
				"Legyen harminc különböző célpont az égbolt-albumban");
		add(rows, "star_well.intersolarsystem.warning",
				"Sun's pull rising: %s blocks to the photosphere, %s m/s². Point of no return in %s blocks.",
				"Sog der Sonne steigt: %s Blöcke bis zur Photosphäre, %s m/s². Punkt ohne Wiederkehr in %s Blöcken.",
				"Erősödik a Nap vonzása: %s blokk a fotoszféráig, %s m/s². A visszafordíthatatlanság pontja %s blokk múlva.");
		add(rows, "star_well.intersolarsystem.no_return",
				"PAST THE POINT OF NO RETURN: %s blocks to the photosphere, %s m/s²; the thrusters cannot hold you.",
				"JENSEITS DES PUNKTS OHNE WIEDERKEHR: %s Blöcke bis zur Photosphäre, %s m/s²; die Düsen halten dich nicht.",
				"TÚL A VISSZAFORDÍTHATATLANSÁG PONTJÁN: %s blokk a fotoszféráig, %s m/s²; a hajtóművek nem tartanak meg.");
		add(rows, "screen.intersolarsystem.nav.beyond",
				"+%s more beyond your reach",
				"+%s weitere außer Reichweite",
				"+%s további elérhetetlen cél");
		add(rows, "body.intersolarsystem.deep_1",
				"Uncharted World I",
				"Unkartierte Welt I",
				"Feltérképezetlen világ I");
		add(rows, "body.intersolarsystem.deep_2",
				"Uncharted World II",
				"Unkartierte Welt II",
				"Feltérképezetlen világ II");
		add(rows, "body.intersolarsystem.deep_3",
				"Uncharted World III",
				"Unkartierte Welt III",
				"Feltérképezetlen világ III");
		add(rows, "body.intersolarsystem.deep_4",
				"Uncharted World IV",
				"Unkartierte Welt IV",
				"Feltérképezetlen világ IV");
		add(rows, "sky.intersolarsystem.target.deep_1",
				"Deep star I",
				"Tiefer Stern I",
				"Mély csillag I");
		add(rows, "sky.intersolarsystem.target.deep_2",
				"Deep star II",
				"Tiefer Stern II",
				"Mély csillag II");
		add(rows, "sky.intersolarsystem.target.deep_3",
				"Deep star III",
				"Tiefer Stern III",
				"Mély csillag III");
		add(rows, "sky.intersolarsystem.target.deep_4",
				"Deep star IV",
				"Tiefer Stern IV",
				"Mély csillag IV");
		add(rows, "deep.intersolarsystem.hazard.heat",
				"Scorching days",
				"Glühende Tage",
				"Perzselő nappalok");
		add(rows, "deep.intersolarsystem.hazard.flares",
				"Flare star",
				"Flackernder Stern",
				"Fáklyázó csillag");
		add(rows, "deep.intersolarsystem.hazard.radiation",
				"Radiation belts",
				"Strahlungsgürtel",
				"Sugárzási övek");
		add(rows, "deep.intersolarsystem.hazard.cold",
				"Deep cold",
				"Tiefe Kälte",
				"Mélyhideg");
		add(rows, "tip.intersolarsystem.deep.1",
				"The deep field's names and dangers are different in every world: read the navigation console's note before you land.",
				"Namen und Gefahren des tiefen Feldes sind in jeder Welt anders: lies vor der Landung die Notiz der Navigationskonsole.",
				"A mélymező nevei és veszélyei minden világban mások: landolás előtt olvasd el a navigációs konzol megjegyzését.");
		add(rows, "tip.intersolarsystem.deep.2",
				"A Seed Sower probe stands by every landing site: its pod holds a cache, a bunk and a radio.",
				"Bei jedem Landeplatz steht eine Sonde des Sämanns: in ihrer Kapsel liegen Vorräte, eine Koje und ein Funkgerät.",
				"Minden leszállóhelynél áll egy Vető-szonda: a kapszulájában készlet, priccs és rádió van.");
		add(rows, "tip.intersolarsystem.deep.3",
				"A flare star warns before it burns: when the warning shows, get under a roof and stay there.",
				"Ein flackernder Stern warnt, bevor er brennt: bei der Warnung unter ein Dach und dort bleiben.",
				"A fáklyázó csillag figyelmeztet, mielőtt éget: ha megjelenik a jelzés, menj fedél alá és maradj ott.");
		add(rows, "tip.intersolarsystem.deep.4",
				"Light from home takes years to come here: messages to the other worlds arrive long after you send them.",
				"Licht von zu Hause braucht Jahre bis hierher: Nachrichten an die anderen Welten kommen spät an.",
				"Az otthoni fény évekig tart idáig: az üzeneteid jóval később érnek a többi világra.");
		add(rows, "deep.intersolarsystem.nav_note",
				"%s · class %s star · %s ly · %s",
				"%s · Stern der Klasse %s · %s Lj · %s",
				"%s · %s osztályú csillag · %s fényév · %s");
		add(rows, "advancement.intersolarsystem.sky.deep_field",
				"Past the Last Light",
				"Hinter dem letzten Licht",
				"Az utolsó fényen túl");
		add(rows, "advancement.intersolarsystem.sky.deep_field.desc",
				"From another star, photograph one of the faint stars of the deep field",
				"Fotografiere von einem anderen Stern aus einen der schwachen Sterne des tiefen Feldes",
				"Egy másik csillagtól fotózd le a mélymező egyik halvány csillagát");
		add(rows, "advancement.intersolarsystem.sky.deep_landfall",
				"Seed Ground",
				"Saatgrund",
				"Vetőföld");
		add(rows, "advancement.intersolarsystem.sky.deep_landfall.desc",
				"Stand on a world of the deep field, by a Sower probe",
				"Stehe auf einer Welt des tiefen Feldes, bei einer Sämann-Sonde",
				"Állj a mélymező egyik világán, egy Vető-szonda mellett");
		add(rows, "panel.intersolarsystem.back",
				"Back",
				"Zurück",
				"Vissza");
		add(rows, "station.intersolarsystem.title",
				"Station · %s",
				"Station · %s",
				"Állomás · %s");
		add(rows, "station.intersolarsystem.summary",
				"%s of %s modules built",
				"%s von %s Modulen gebaut",
				"%s / %s modul kész");
		add(rows, "station.intersolarsystem.aboard_hint",
				"The station is ready. Its console is in the hub, by the arrival pad.",
				"Die Station ist bereit. Ihre Konsole steht in der Nabe, beim Ankunftsfeld.",
				"Az állomás kész. A konzolja az agyban áll, az érkezőplatform mellett.");
		add(rows, "station.intersolarsystem.go_aboard",
				"Go aboard",
				"An Bord gehen",
				"Átszállás");
		add(rows, "station.intersolarsystem.hub_building",
				"The crane is laying the hub: %s%%",
				"Der Kran legt die Nabe: %s%%",
				"A daru építi az agyat: %s%%");
		add(rows, "station.intersolarsystem.found_sub",
				"No station here yet",
				"Hier gibt es noch keine Station",
				"Itt még nincs állomás");
		add(rows, "station.intersolarsystem.found_info",
				"Found a deep-space station in this orbit: the crane lays the hub, then you add modules from its console.",
				"Gründe eine Tiefraumstation in diesem Orbit: der Kran legt die Nabe, dann fügst du an ihrer Konsole Module hinzu.",
				"Alapíts mélyűri állomást ezen a pályán: a daru lerakja az agyat, utána a konzolján bővítheted modulokkal.");
		add(rows, "station.intersolarsystem.from_inventory",
				"The materials are taken from your inventory.",
				"Das Material wird aus deinem Inventar genommen.",
				"Az anyagokat a leltáradból veszi el.");
		add(rows, "station.intersolarsystem.found",
				"Found the station",
				"Station gründen",
				"Állomás alapítása");
		add(rows, "station.intersolarsystem.founded",
				"The crane starts laying a station's hub at %s.",
				"Der Kran beginnt, die Nabe einer Station bei %s zu legen.",
				"A daru megkezdi egy állomás agyának építését itt: %s.");
		add(rows, "station.intersolarsystem.hub_done",
				"The station at %s stands: board it from the mothership's crane console.",
				"Die Station bei %s steht: betritt sie über die Kran-Konsole des Mutterschiffs.",
				"Áll az állomás itt: %s. Az anyahajó darukonzoljáról szállhatsz át.");
		add(rows, "station.intersolarsystem.module_done",
				"%s finished at the station at %s.",
				"%s an der Station bei %s fertig.",
				"Elkészült: %s (állomás: %s).");
		add(rows, "station.intersolarsystem.no_station",
				"No station answers this console.",
				"Keine Station antwortet dieser Konsole.",
				"Ennek a konzolnak nem felel állomás.");
		add(rows, "station.intersolarsystem.status",
				"Modules %s/10 · power %s/%s · hold %s/%s",
				"Module %s/10 · Energie %s/%s · Lager %s/%s",
				"Modulok %s/10 · energia %s/%s · raktér %s/%s");
		add(rows, "station.intersolarsystem.crane_building",
				"The crane is building: %s",
				"Der Kran baut: %s",
				"A daru épít: %s");
		add(rows, "station.intersolarsystem.power_short",
				"Not enough power: nothing works. Build the solar wing or the reactor, or fuel it.",
				"Zu wenig Energie: nichts arbeitet. Baue den Solarflügel oder den Reaktor, oder tanke ihn.",
				"Nincs elég energia: semmi sem működik. Építs napelemszárnyat vagy reaktort, vagy töltsd fel.");
		add(rows, "station.intersolarsystem.fuel",
				"Reactor fuel: %s days",
				"Reaktorbrennstoff: %s Tage",
				"Reaktorüzemanyag: %s nap");
		add(rows, "station.intersolarsystem.faulty",
				"%s: FAILED",
				"%s: AUSGEFALLEN",
				"%s: MEGHIBÁSODOTT");
		add(rows, "station.intersolarsystem.empty_hint",
				"Only the hub so far. Build modules: start with the solar wing for power.",
				"Bisher nur die Nabe. Baue Module: zuerst den Solarflügel für Energie.",
				"Egyelőre csak az agy áll. Építs modulokat: kezdd a napelemszárnnyal az energiáért.");
		add(rows, "station.intersolarsystem.button.build",
				"Build",
				"Bauen",
				"Építés");
		add(rows, "station.intersolarsystem.button.service",
				"Service",
				"Wartung",
				"Karbantartás");
		add(rows, "station.intersolarsystem.button.collect",
				"Collect",
				"Abholen",
				"Begyűjtés");
		add(rows, "station.intersolarsystem.button.travel",
				"Shuttle",
				"Fähre",
				"Komp");
		add(rows, "station.intersolarsystem.button.station",
				"Station",
				"Station",
				"Állomás");
		add(rows, "station.intersolarsystem.build_title",
				"Station crane",
				"Stationskran",
				"Állomásdaru");
		add(rows, "station.intersolarsystem.all_built",
				"All ten modules are built.",
				"Alle zehn Module sind gebaut.",
				"Mind a tíz modul elkészült.");
		add(rows, "station.intersolarsystem.crane_busy",
				"The crane is busy with another module.",
				"Der Kran baut gerade ein anderes Modul.",
				"A daru egy másik modult épít.");
		add(rows, "station.intersolarsystem.build",
				"Build (take materials)",
				"Bauen (Material nehmen)",
				"Építés (anyagok elvétele)");
		add(rows, "station.intersolarsystem.next_module",
				"Next module",
				"Nächstes Modul",
				"Következő modul");
		add(rows, "station.intersolarsystem.started",
				"The station crane starts on the %s.",
				"Der Stationskran beginnt mit: %s.",
				"Az állomásdaru nekilát: %s.");
		add(rows, "station.intersolarsystem.service_title",
				"Station service",
				"Stationswartung",
				"Állomás-karbantartás");
		add(rows, "station.intersolarsystem.service_sub",
				"Repair kits: %s · fuel rods: %s",
				"Reparatursets: %s · Brennstäbe: %s",
				"Javítókészlet: %s · fűtőelem: %s");
		add(rows, "station.intersolarsystem.repair",
				"Repair the %s",
				"%s reparieren",
				"Javítás: %s");
		add(rows, "station.intersolarsystem.repaired",
				"The %s works again.",
				"%s arbeitet wieder.",
				"Újra működik: %s.");
		add(rows, "station.intersolarsystem.need_kit",
				"A repair takes a repair kit.",
				"Eine Reparatur braucht ein Reparaturset.",
				"A javításhoz javítókészlet kell.");
		add(rows, "station.intersolarsystem.no_faults",
				"No failures. Worn modules fail sooner: an overhaul takes 40%% wear off every module.",
				"Keine Ausfälle. Abgenutzte Module fallen eher aus: eine Überholung nimmt jedem Modul 40%% Verschleiß.",
				"Nincs hiba. A kopott modulok hamarabb elromlanak: egy nagyjavítás minden modul kopásából 40%%-ot levesz.");
		add(rows, "station.intersolarsystem.overhaul",
				"Overhaul (1 kit)",
				"Überholung (1 Set)",
				"Nagyjavítás (1 készlet)");
		add(rows, "station.intersolarsystem.refuel",
				"Load fuel rods",
				"Brennstäbe laden",
				"Fűtőelemek betöltése");
		add(rows, "station.intersolarsystem.rest",
				"Rest",
				"Ausruhen",
				"Pihenés");
		add(rows, "station.intersolarsystem.rested",
				"You rest in a bunk: you will wake here if you die.",
				"Du ruhst in einer Koje: hier wachst du auf, wenn du stirbst.",
				"Kipihened magad egy priccsen: ha meghalsz, itt ébredsz.");
		add(rows, "station.intersolarsystem.rested_med",
				"The medbay patches you up; you will wake here if you die.",
				"Die Krankenstation flickt dich zusammen; hier wachst du auf, wenn du stirbst.",
				"A gyengélkedő rendbe hoz; ha meghalsz, itt ébredsz.");
		add(rows, "station.intersolarsystem.travel_title",
				"Shuttle",
				"Fähre",
				"Komp");
		add(rows, "station.intersolarsystem.travel_sub",
				"Refined fuel carried: %s",
				"Raffinierter Treibstoff dabei: %s",
				"Nálad lévő finomított üzemanyag: %s");
		add(rows, "station.intersolarsystem.to_mothership_free",
				"To the mothership (lift)",
				"Zum Mutterschiff (Lift)",
				"Az anyahajóra (lift)");
		add(rows, "station.intersolarsystem.to_mothership",
				"Mothership",
				"Mutterschiff",
				"Anyahajó");
		add(rows, "station.intersolarsystem.no_dock",
				"The shuttle needs the trade dock module.",
				"Die Fähre braucht das Handelsdock.",
				"A komphoz kereskedelmi dokk modul kell.");
		add(rows, "station.intersolarsystem.shuttle_line",
				"%s at %s: %s fuel",
				"%s bei %s: %s Treibstoff",
				"%s – %s: %s üzemanyag");
		add(rows, "station.intersolarsystem.mothership",
				"Mothership",
				"Mutterschiff",
				"Anyahajó");
		add(rows, "station.intersolarsystem.station",
				"Station",
				"Station",
				"Állomás");
		add(rows, "station.intersolarsystem.collected",
				"%s items from the hold are in your inventory.",
				"%s Gegenstände aus dem Lager sind in deinem Inventar.",
				"%s tárgy került a raktérből a leltáradba.");
		add(rows, "station.intersolarsystem.hold_empty",
				"The hold is empty.",
				"Das Lager ist leer.",
				"A raktér üres.");
		add(rows, "station.intersolarsystem.alert.power",
				"Station at %s: power is short, the modules have stopped.",
				"Station bei %s: Energie knapp, die Module stehen still.",
				"Állomás (%s): kevés az energia, a modulok leálltak.");
		add(rows, "station.intersolarsystem.alert.fault",
				"Station at %s: %s",
				"Station bei %s: %s",
				"Állomás (%s): %s");
		add(rows, "station.intersolarsystem.alert.meteor",
				"Station at %s: a micrometeoroid hit the %s! A defence mast would have stopped it.",
				"Station bei %s: ein Mikrometeorit traf %s! Ein Abwehrmast hätte ihn aufgehalten.",
				"Állomás (%s): mikrometeorit találta el: %s! Egy védelmi árboc megállította volna.");
		add(rows, "station.intersolarsystem.module.living",
				"Living quarters",
				"Wohnquartier",
				"Lakómodul");
		add(rows, "station.intersolarsystem.module.factory",
				"Factory",
				"Fabrik",
				"Gyártómodul");
		add(rows, "station.intersolarsystem.module.storage",
				"Storage",
				"Lager",
				"Raktármodul");
		add(rows, "station.intersolarsystem.module.greenhouse",
				"Greenhouse",
				"Gewächshaus",
				"Üvegház");
		add(rows, "station.intersolarsystem.module.solar",
				"Solar wing",
				"Solarflügel",
				"Napelemszárny");
		add(rows, "station.intersolarsystem.module.reactor",
				"Reactor",
				"Reaktor",
				"Reaktor");
		add(rows, "station.intersolarsystem.module.lab",
				"Laboratory",
				"Labor",
				"Labor");
		add(rows, "station.intersolarsystem.module.dock",
				"Trade dock",
				"Handelsdock",
				"Kereskedelmi dokk");
		add(rows, "station.intersolarsystem.module.defence",
				"Defence mast",
				"Abwehrmast",
				"Védelmi árboc");
		add(rows, "station.intersolarsystem.module.medbay",
				"Medbay",
				"Krankenstation",
				"Gyengélkedő");
		add(rows, "station.intersolarsystem.effect.living",
				"Bunks: rest here and wake here after death. Draws 1 power.",
				"Kojen: hier ausruhen und nach dem Tod aufwachen. Braucht 1 Energie.",
				"Priccsek: itt pihenhetsz és halál után itt ébredsz. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.factory",
				"Makes plates, trusses, pipes and cables every day. Draws 2 power.",
				"Fertigt täglich Platten, Träger, Rohre und Kabel. Braucht 2 Energie.",
				"Naponta lemezt, rácsot, csövet és kábelt gyárt. 2 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.storage",
				"Racks and chests; the hold keeps 4096 items instead of 384.",
				"Regale und Truhen; das Lager fasst 4096 statt 384 Gegenstände.",
				"Polcok és ládák; a raktér 384 helyett 4096 tárgyat tart.");
		add(rows, "station.intersolarsystem.effect.greenhouse",
				"Grows bread, potatoes and carrots, and fills oxygen canisters. Draws 1 power.",
				"Baut Brot, Kartoffeln und Karotten an und füllt Sauerstoffkanister. Braucht 1 Energie.",
				"Kenyeret, krumplit, répát termel és oxigénpalackot tölt. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.solar",
				"Makes power: 6 at Earth, 4 at Mars, 2 at Jupiter, 1 at Saturn, 3 at Proxima.",
				"Erzeugt Energie: 6 bei der Erde, 4 beim Mars, 2 bei Jupiter, 1 bei Saturn, 3 bei Proxima.",
				"Energiát termel: Földnél 6, Marsnál 4, Jupiternél 2, Szaturnusznál 1, Proximánál 3.");
		add(rows, "station.intersolarsystem.effect.reactor",
				"Makes 8 power while fuelled: a fuel rod lasts 6 days.",
				"Erzeugt 8 Energie, solange Brennstoff da ist: ein Stab hält 6 Tage.",
				"8 energiát termel, amíg van üzemanyaga: egy fűtőelem 6 napig tart.");
		add(rows, "station.intersolarsystem.effect.lab",
				"Gathers research data every day (more at Proxima): collect it as lab experience. Draws 1 power.",
				"Sammelt täglich Forschungsdaten (bei Proxima mehr): als Laborerfahrung abholen. Braucht 1 Energie.",
				"Naponta kutatási adatot gyűjt (Proximánál többet): labortapasztalatként gyűjtheted be. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.dock",
				"Supply ships call: oxygen, water, fuel, sometimes kits. Runs the shuttle. Draws 1 power.",
				"Versorgungsschiffe legen an: Sauerstoff, Wasser, Treibstoff, manchmal Sets. Betreibt die Fähre. Braucht 1 Energie.",
				"Ellátóhajók érkeznek: oxigén, víz, üzemanyag, néha készletek. Ez működteti a kompot. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.defence",
				"Point defence: halves the wear and the failures, stops micrometeoroids. Draws 1 power.",
				"Nahbereichsabwehr: halbiert Verschleiß und Ausfälle, stoppt Mikrometeoriten. Braucht 1 Energie.",
				"Közelvédelem: felezi a kopást és a hibákat, megállítja a mikrometeoritokat. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.effect.medbay",
				"Treats fractures, fever and radiation sickness when you rest; makes medkits. Draws 1 power.",
				"Behandelt beim Ausruhen Brüche, Fieber und Strahlenkrankheit; fertigt Medkits. Braucht 1 Energie.",
				"Pihenéskor ellátja a töréseket, lázat és sugárbetegséget; elsősegélycsomagot készít. 1 energiát fogyaszt.");
		add(rows, "station.intersolarsystem.fault.living",
				"the life support in the living quarters has failed",
				"die Lebenserhaltung im Wohnquartier ist ausgefallen",
				"kiesett a lakómodul életfenntartója");
		add(rows, "station.intersolarsystem.fault.factory",
				"a press in the factory jammed and burnt out",
				"eine Presse in der Fabrik hat sich verklemmt und ist durchgebrannt",
				"beragadt és leégett egy prés a gyártómodulban");
		add(rows, "station.intersolarsystem.fault.storage",
				"the storage module lost pressure through a seal",
				"das Lager hat durch eine Dichtung Druck verloren",
				"a raktármodul egy tömítésen át elvesztette a nyomását");
		add(rows, "station.intersolarsystem.fault.greenhouse",
				"the greenhouse's water pump failed",
				"die Wasserpumpe des Gewächshauses ist ausgefallen",
				"leállt az üvegház vízszivattyúja");
		add(rows, "station.intersolarsystem.fault.solar",
				"the solar wing's tracking drive seized",
				"der Nachführantrieb des Solarflügels ist festgefressen",
				"beragadt a napelemszárny forgatómotorja");
		add(rows, "station.intersolarsystem.fault.reactor",
				"the reactor scrammed: a coolant pump failed",
				"der Reaktor hat abgeschaltet: eine Kühlmittelpumpe fiel aus",
				"a reaktor vészleállt: meghibásodott egy hűtőszivattyú");
		add(rows, "station.intersolarsystem.fault.lab",
				"the lab's instruments shorted out",
				"die Instrumente im Labor haben einen Kurzschluss",
				"zárlatos lett a labor műszerezettsége");
		add(rows, "station.intersolarsystem.fault.dock",
				"the dock's docking collar will not seal",
				"der Andockring des Docks dichtet nicht mehr",
				"a dokk dokkológyűrűje nem zár");
		add(rows, "station.intersolarsystem.fault.defence",
				"the defence mast's tracking radar is down",
				"das Zielradar des Abwehrmasts ist ausgefallen",
				"kiesett a védelmi árboc követőradarja");
		add(rows, "station.intersolarsystem.fault.medbay",
				"the medbay's oxygen plant failed",
				"die Sauerstoffanlage der Krankenstation ist ausgefallen",
				"leállt a gyengélkedő oxigénüzeme");
		add(rows, "advancement.intersolarsystem.shiplife.station_aboard",
				"Outpost",
				"Außenposten",
				"Előőrs");
		add(rows, "advancement.intersolarsystem.shiplife.station_aboard.desc",
				"Step aboard a deep-space station of your own",
				"Betritt eine eigene Tiefraumstation",
				"Lépj a fedélzetére egy saját mélyűri állomásnak");
		add(rows, "advancement.intersolarsystem.shiplife.station_repair",
				"Station Keeping",
				"Stationswartung",
				"Állomásfenntartás");
		add(rows, "advancement.intersolarsystem.shiplife.station_repair.desc",
				"Repair a failed module of a station",
				"Repariere ein ausgefallenes Modul einer Station",
				"Javíts meg egy állomás meghibásodott modulját");
		add(rows, "advancement.intersolarsystem.shiplife.station_shuttle",
				"Commuter",
				"Pendler",
				"Ingázó");
		add(rows, "advancement.intersolarsystem.shiplife.station_shuttle.desc",
				"Take the shuttle from one station to another",
				"Nimm die Fähre von einer Station zur anderen",
				"Utazz komppal egyik állomásról a másikra");
		add(rows, "advancement.intersolarsystem.shiplife.station_complete",
				"Ten Spokes",
				"Zehn Speichen",
				"Tíz küllő");
		add(rows, "advancement.intersolarsystem.shiplife.station_complete.desc",
				"Complete a station with all ten modules",
				"Vervollständige eine Station mit allen zehn Modulen",
				"Építs fel egy állomást mind a tíz modullal");
		add(rows, "horizon.intersolarsystem.button",
				"Horizon ship",
				"Horizontschiff",
				"Horizonthajó");
		add(rows, "horizon.intersolarsystem.title",
				"The Council's Horizon Ship",
				"Das Horizontschiff des Rates",
				"A Tanács horizonthajója");
		add(rows, "horizon.intersolarsystem.offer_sub",
				"Down Umbra's well, for Kin only",
				"Hinab in Umbras Schacht, nur für Verwandte",
				"Le Umbra kútjába, csak rokonoknak");
		add(rows, "horizon.intersolarsystem.offer_1",
				"The ship falls to three depths: the photon ring, the lensed deep and the horizon's edge. Each deck is sheltered by a dome; beyond it the light, the tides and the radiation are lethal.",
				"Das Schiff sinkt auf drei Tiefen: den Photonenring, die gebeugte Tiefe und den Rand des Horizonts. Jedes Deck schützt eine Kuppel; dahinter sind Licht, Gezeiten und Strahlung tödlich.",
				"A hajó három mélységig ereszkedik: a fotongyűrűig, a lencsézett mélységig és a horizont pereméig. Minden fedélzetet kupola véd; azon túl a fény, az árapály és a sugárzás halálos.");
		add(rows, "horizon.intersolarsystem.offer_2",
				"Time runs slow down there: 6, 60, then 600 seconds outside for each second aboard. The world will not wait for you.",
				"Dort unten läuft die Zeit langsam: 6, 60, dann 600 Sekunden draußen für jede Sekunde an Bord. Die Welt wartet nicht auf dich.",
				"Odalent lassan telik az idő: minden fedélzeti másodpercre kint 6, 60, majd 600 másodperc jut. A világ nem vár rád.");
		add(rows, "horizon.intersolarsystem.offer_3",
				"The descent burns one singularity cell.",
				"Der Abstieg verbrennt eine Singularitätszelle.",
				"Az ereszkedés egy szingularitáscellát éget el.");
		add(rows, "horizon.intersolarsystem.done_cross",
				"A lamp burns on the Halo for you. You crossed.",
				"Auf dem Halo brennt eine Lampe für dich. Du bist hinübergegangen.",
				"Lámpa ég érted a Halón. Átléptél.");
		add(rows, "horizon.intersolarsystem.done_return",
				"You brought the Elders' message home.",
				"Du hast die Botschaft der Alten heimgebracht.",
				"Hazahoztad az Ősök üzenetét.");
		add(rows, "horizon.intersolarsystem.cells",
				"Singularity cells: %s",
				"Singularitätszellen: %s",
				"Szingularitáscellák: %s");
		add(rows, "horizon.intersolarsystem.descend",
				"Descend",
				"Absteigen",
				"Ereszkedés");
		add(rows, "horizon.intersolarsystem.zone.ring",
				"Photon Ring",
				"Photonenring",
				"Fotongyűrű");
		add(rows, "horizon.intersolarsystem.zone.lens",
				"Lensed Deep",
				"Gebeugte Tiefe",
				"Lencsézett mélység");
		add(rows, "horizon.intersolarsystem.zone.edge",
				"Horizon's Edge",
				"Rand des Horizonts",
				"A horizont pereme");
		add(rows, "horizon.intersolarsystem.arrive.ring",
				"The photon ring: light circles the dark here, and the sky glows all round. Every second aboard is six outside.",
				"Der Photonenring: Hier kreist das Licht um das Dunkel, und der Himmel glüht ringsum. Jede Sekunde an Bord sind sechs draußen.",
				"A fotongyűrű: itt a fény a sötétség körül kering, és az ég körben izzik. Minden fedélzeti másodperc hat odakint.");
		add(rows, "horizon.intersolarsystem.arrive.lens",
				"The lensed deep: the whole sky is folded round the dark, the same stars again and again. A minute outside for each second.",
				"Die gebeugte Tiefe: Der ganze Himmel ist um das Dunkel gefaltet, dieselben Sterne immer wieder. Eine Minute draußen pro Sekunde.",
				"A lencsézett mélység: az egész ég a sötétség köré hajlik, ugyanazok a csillagok újra meg újra. Másodpercenként egy perc odakint.");
		add(rows, "horizon.intersolarsystem.arrive.edge",
				"The horizon's edge. Outside, ten minutes pass for every second. Do not leave the deck.",
				"Der Rand des Horizonts. Draußen vergehen zehn Minuten pro Sekunde. Verlasse das Deck nicht.",
				"A horizont pereme. Odakint minden másodpercre tíz perc jut. Ne hagyd el a fedélzetet.");
		add(rows, "horizon.intersolarsystem.helm",
				"Helm: %s",
				"Steuer: %s",
				"Kormány: %s");
		add(rows, "horizon.intersolarsystem.clock",
				"Aboard %s · outside %s",
				"An Bord %s · draußen %s",
				"Fedélzeten %s · odakint %s");
		add(rows, "horizon.intersolarsystem.zone_info.ring",
				"Outside the dome the ring's light carries a deadly dose. Instruments read the deck steady.",
				"Außerhalb der Kuppel trägt das Licht des Rings eine tödliche Dosis. Die Instrumente melden das Deck stabil.",
				"A kupolán kívül a gyűrű fénye halálos dózist hordoz. A műszerek szerint a fedélzet stabil.");
		add(rows, "horizon.intersolarsystem.zone_info.lens",
				"Beyond the dome the bent light turns the stomach and still burns. Something in the keel answers the helm's ping.",
				"Jenseits der Kuppel dreht das gebeugte Licht den Magen um und brennt noch immer. Etwas im Kiel antwortet auf das Signal des Steuers.",
				"A kupolán túl az elhajlott fény felkavarja a gyomrot, és még mindig éget. Valami a gerincben válaszol a kormány jelére.");
		add(rows, "horizon.intersolarsystem.zone_info.edge",
				"The tides pull feet harder than heads a step beyond the deck. In the keel lies a capsule the Sowers sent down long ago. The choice is yours.",
				"Einen Schritt jenseits des Decks ziehen die Gezeiten an den Füßen stärker als am Kopf. Im Kiel liegt eine Kapsel, die die Alten vor langer Zeit herabschickten. Die Wahl liegt bei dir.",
				"Egy lépéssel a fedélzeten túl az árapály erősebben húzza a lábat, mint a fejet. A gerincben egy kapszula fekszik, amelyet az Ősök régen küldtek le. A döntés a tiéd.");
		add(rows, "horizon.intersolarsystem.deeper_warn",
				"Deeper: %s seconds outside for each second aboard.",
				"Tiefer: %s Sekunden draußen für jede Sekunde an Bord.",
				"Mélyebben: minden fedélzeti másodpercre %s másodperc odakint.");
		add(rows, "horizon.intersolarsystem.deeper",
				"Down to the %s",
				"Hinab zum %s",
				"Le: %s");
		add(rows, "horizon.intersolarsystem.choice",
				"Cross the horizon, or turn back with the capsule.",
				"Überschreite den Horizont oder kehre mit der Kapsel um.",
				"Lépj át a horizonton, vagy fordulj vissza a kapszulával.");
		add(rows, "horizon.intersolarsystem.cross",
				"Cross over",
				"Hinübergehen",
				"Átlépés");
		add(rows, "horizon.intersolarsystem.return",
				"Turn back",
				"Umkehren",
				"Visszafordulás");
		add(rows, "horizon.intersolarsystem.ascend",
				"Back up the well",
				"Zurück aus dem Schacht",
				"Vissza a kútból");
		add(rows, "horizon.intersolarsystem.back",
				"Back at the Halo. You were aboard %s; outside, %s went by.",
				"Zurück auf dem Halo. Du warst %s an Bord; draußen vergingen %s.",
				"Vissza a Halón. %s voltál a fedélzeten; odakint %s telt el.");
		add(rows, "horizon.intersolarsystem.aftermath.hours",
				"The Halo's lamps have barely moved.",
				"Die Lampen des Halo haben sich kaum bewegt.",
				"A Halo lámpái alig mozdultak.");
		add(rows, "horizon.intersolarsystem.aftermath.days",
				"Days went by. The stations ran on without you, and so did the weather at home.",
				"Tage vergingen. Die Stationen liefen ohne dich weiter, ebenso das Wetter zu Hause.",
				"Napok teltek el. Az állomások nélküled is működtek, és otthon is ment tovább az időjárás.");
		add(rows, "horizon.intersolarsystem.aftermath.months",
				"Months went by. The crops have turned over, and the stations' holds are full or broken.",
				"Monate vergingen. Die Ernten haben gewechselt, und die Laderäume der Stationen sind voll oder kaputt.",
				"Hónapok teltek el. A termés megfordult, az állomások raktere megtelt vagy tönkrement.");
		add(rows, "horizon.intersolarsystem.aftermath.years",
				"Years went by. Faces at the Halo are new; the ones you knew have grey in their crests.",
				"Jahre vergingen. Auf dem Halo gibt es neue Gesichter; die du kanntest, haben graue Kämme.",
				"Évek teltek el. A Halón új arcok vannak; akiket ismertél, azoknak megőszült a taréjuk.");
		add(rows, "horizon.intersolarsystem.aftermath.decades",
				"Decades went by. They kept your suite. Nobody alive remembers why.",
				"Jahrzehnte vergingen. Man hat deine Suite behalten. Niemand Lebendes weiß mehr, warum.",
				"Évtizedek teltek el. Megtartották a lakosztályodat. Senki élő nem emlékszik, miért.");
		add(rows, "horizon.intersolarsystem.hud",
				"%s · aboard %s · outside %s",
				"%s · an Bord %s · draußen %s",
				"%s · fedélzeten %s · odakint %s");
		add(rows, "horizon.intersolarsystem.years",
				"%s years",
				"%s Jahre",
				"%s év");
		add(rows, "horizon.intersolarsystem.days",
				"%s days",
				"%s Tage",
				"%s nap");
		add(rows, "horizon.intersolarsystem.hours",
				"%s hours",
				"%s Stunden",
				"%s óra");
		add(rows, "horizon.intersolarsystem.broadcast.return",
				"%s came back up Umbra's well with a message from the Sowers.",
				"%s ist mit einer Botschaft der Alten aus Umbras Schacht zurückgekehrt.",
				"%s visszatért Umbra kútjából az Ősök üzenetével.");
		add(rows, "horizon.intersolarsystem.broadcast.cross",
				"%s crossed Umbra's horizon. The Vael light a lamp.",
				"%s hat Umbras Horizont überschritten. Die Vael entzünden eine Lampe.",
				"%s átlépte Umbra horizontját. A vaelek lámpát gyújtanak.");
		add(rows, "horizon.intersolarsystem.log.return",
				"brought the Elders' message home",
				"brachte die Botschaft der Alten heim",
				"hazahozta az Ősök üzenetét");
		add(rows, "horizon.intersolarsystem.log.cross",
				"crossed the horizon",
				"überschritt den Horizont",
				"átlépte a horizontot");
		add(rows, "log.intersolarsystem.horizon",
				"Horizon expedition: %s.",
				"Horizontexpedition: %s.",
				"Horizont-expedíció: %s.");
		add(rows, "advancement.intersolarsystem.vael.horizon_ring",
				"Where Light Orbits",
				"Wo das Licht kreist",
				"Ahol a fény kering");
		add(rows, "advancement.intersolarsystem.vael.horizon_ring.desc",
				"Take the Council's horizon ship down to the photon ring",
				"Fliege mit dem Horizontschiff des Rates zum Photonenring",
				"Vidd le a Tanács horizonthajóját a fotongyűrűig");
		add(rows, "advancement.intersolarsystem.vael.horizon_lens",
				"The Sky Folded Over",
				"Der umgeschlagene Himmel",
				"Az átfordult ég");
		add(rows, "advancement.intersolarsystem.vael.horizon_lens.desc",
				"Go deeper, to where the whole sky wraps round the dark",
				"Fliege tiefer, dorthin, wo sich der ganze Himmel um das Dunkel legt",
				"Menj mélyebbre, oda, ahol az egész ég a sötétség köré tekeredik");
		add(rows, "advancement.intersolarsystem.vael.horizon_edge",
				"The Last Step",
				"Der letzte Schritt",
				"Az utolsó lépés");
		add(rows, "advancement.intersolarsystem.vael.horizon_edge.desc",
				"Reach the edge of the horizon",
				"Erreiche den Rand des Horizonts",
				"Érd el az eseményhorizont szélét");
		add(rows, "advancement.intersolarsystem.vael.horizon_years",
				"Rip Van Voyager",
				"Rip van Reisender",
				"Csipkerózsika-utazó");
		add(rows, "advancement.intersolarsystem.vael.horizon_years.desc",
				"Come back up the well to find a year gone by outside",
				"Kehre aus dem Schacht zurück und finde draußen ein Jahr vergangen",
				"Térj vissza a kútból, és tudd meg, hogy odakint egy év telt el");
		add(rows, "advancement.intersolarsystem.vael.ending_return",
				"The Message Brought Home",
				"Die heimgebrachte Botschaft",
				"A hazahozott üzenet");
		add(rows, "advancement.intersolarsystem.vael.ending_return.desc",
				"Turn back at the edge and bring the Vael's old message home",
				"Kehre am Rand um und bringe die alte Botschaft der Vael heim",
				"Fordulj vissza a szélen, és hozd haza a vaelek régi üzenetét");
		add(rows, "advancement.intersolarsystem.vael.ending_cross",
				"Beyond the Horizon",
				"Jenseits des Horizonts",
				"A horizonton túl");
		add(rows, "advancement.intersolarsystem.vael.ending_cross.desc",
				"Cross over",
				"Überschreite ihn",
				"Lépj át");
		add(rows, "elder.intersolarsystem.found.kuiper",
				"An Elder vault: older than the Vael, older than the comets' crust over it. Three locks: light, sound, weight.",
				"Ein Gewölbe der Alten: älter als die Vael, älter als die Kometenkruste darüber. Drei Schlösser: Licht, Klang, Gewicht.",
				"Az Ősök boltozata: régebbi a vaeleknél, régebbi a fölötte lévő üstököskéregnél. Három zár: fény, hang, súly.");
		add(rows, "elder.intersolarsystem.found.oort",
				"The second Elder vault, out in the Oort cloud. Its locks are harder: the lamps flip their corners too, the tune is longer, the balance heavier.",
				"Das zweite Gewölbe der Alten, draußen in der Oortschen Wolke. Seine Schlösser sind härter: Die Lampen schalten auch die Ecken, die Melodie ist länger, die Waage schwerer.",
				"A második ősi boltozat, kint az Oort-felhőben. A zárai nehezebbek: a lámpák az átlókat is billentik, a dallam hosszabb, a mérleg nehezebb.");
		add(rows, "elder.intersolarsystem.name.kuiper",
				"the Kuiper vault",
				"das Kuiper-Gewölbe",
				"a Kuiper-boltozat");
		add(rows, "elder.intersolarsystem.name.oort",
				"the Oort vault",
				"das Oort-Gewölbe",
				"az Oort-boltozat");
		add(rows, "log.intersolarsystem.elder_vault",
				"Opened %s of the Elders.",
				"Geöffnet: %s der Alten.",
				"Kinyitva az Ősök hagyatéka: %s.");
		add(rows, "elder.intersolarsystem.sound.wrong",
				"A wrong note: the hall shrieks back. Ring the bell to hear the tune again.",
				"Ein falscher Ton: Die Halle kreischt zurück. Läute die Glocke, um die Melodie erneut zu hören.",
				"Hamis hang: a csarnok visszasikolt. Kongasd meg a harangot, hogy újra halld a dallamot.");
		add(rows, "elder.intersolarsystem.solved.light",
				"The lamps hold their light: the light lock is open.",
				"Die Lampen halten ihr Licht: Das Lichtschloss ist offen.",
				"A lámpák megtartják a fényüket: a fényzár nyitva.");
		add(rows, "elder.intersolarsystem.solved.sound",
				"The chimes answer in chorus: the sound lock is open.",
				"Die Glockenspiele antworten im Chor: Das Klangschloss ist offen.",
				"A csengők kórusban felelnek: a hangzár nyitva.");
		add(rows, "elder.intersolarsystem.solved.weight",
				"The beam hangs level: the weight lock is open.",
				"Der Balken hängt waagerecht: Das Gewichtsschloss ist offen.",
				"A mérleg vízszintben áll: a súlyzár nyitva.");
		add(rows, "elder.intersolarsystem.weight.title",
				"The Elders' Balance",
				"Die Waage der Alten",
				"Az Ősök mérlege");
		add(rows, "elder.intersolarsystem.weight.sub",
				"Weight lock",
				"Gewichtsschloss",
				"Súlyzár");
		add(rows, "elder.intersolarsystem.weight.level",
				"The beam hangs level. This lock is open.",
				"Der Balken hängt waagerecht. Dieses Schloss ist offen.",
				"A mérleg vízszintes. Ez a zár nyitva.");
		add(rows, "elder.intersolarsystem.weight.rule",
				"Every mass hangs at its own distance from the pivot: mass × arm pulls its side down. Put each on the left or the right so that both sides pull the same.",
				"Jede Masse hängt in ihrem eigenen Abstand vom Drehpunkt: Masse × Arm zieht ihre Seite nach unten. Lege jede links oder rechts ab, sodass beide Seiten gleich ziehen.",
				"Minden tömeg a saját távolságán lóg a forgásponttól: tömeg × kar húzza le az oldalát. Tedd mindet balra vagy jobbra úgy, hogy a két oldal egyformán húzzon.");
		add(rows, "elder.intersolarsystem.weight.mass",
				"%s. %s t at arm %s: %s",
				"%s. %s t am Arm %s: %s",
				"%s. %s t, %s. karon: %s");
		add(rows, "elder.intersolarsystem.weight.left",
				"left",
				"links",
				"bal");
		add(rows, "elder.intersolarsystem.weight.right",
				"right",
				"rechts",
				"jobb");
		add(rows, "elder.intersolarsystem.weight.next",
				"next",
				"als Nächstes",
				"következik");
		add(rows, "elder.intersolarsystem.weight.waiting",
				"waiting",
				"wartet",
				"vár");
		add(rows, "elder.intersolarsystem.weight.beam",
				"Left %s · right %s",
				"Links %s · rechts %s",
				"Bal %s · jobb %s");
		add(rows, "elder.intersolarsystem.weight.put_left",
				"Left",
				"Links",
				"Balra");
		add(rows, "elder.intersolarsystem.weight.put_right",
				"Right",
				"Rechts",
				"Jobbra");
		add(rows, "elder.intersolarsystem.weight.reset",
				"Start over",
				"Neu beginnen",
				"Újrakezdés");
		add(rows, "elder.intersolarsystem.weight.tipped",
				"The beam tips by %s and the hall's pull swings with it.",
				"Der Balken kippt um %s, und der Sog der Halle schwingt mit.",
				"A mérleg %s-nyit billen, és a csarnok vonzása vele leng.");
		add(rows, "advancement.intersolarsystem.survey.elder_found",
				"Older Than the Vael",
				"Älter als die Vael",
				"Régebbi a vaeleknél");
		add(rows, "advancement.intersolarsystem.survey.elder_found.desc",
				"Touch a lock in one of the Elders' vaults at the Sun's edge",
				"Berühre ein Schloss in einem der Gewölbe der Alten am Rand der Sonne",
				"Érints meg egy zárat az Ősök egyik boltozatában, a Nap peremén");
		add(rows, "advancement.intersolarsystem.survey.elder_light",
				"All Lamps Lit",
				"Alle Lampen an",
				"Minden lámpa ég");
		add(rows, "advancement.intersolarsystem.survey.elder_light.desc",
				"Open the light lock of an Elder vault",
				"Öffne das Lichtschloss eines Gewölbes der Alten",
				"Nyisd ki egy ősi boltozat fényzárát");
		add(rows, "advancement.intersolarsystem.survey.elder_sound",
				"Play It Back",
				"Nachgespielt",
				"Visszajátszva");
		add(rows, "advancement.intersolarsystem.survey.elder_sound.desc",
				"Open the sound lock of an Elder vault",
				"Öffne das Klangschloss eines Gewölbes der Alten",
				"Nyisd ki egy ősi boltozat hangzárát");
		add(rows, "advancement.intersolarsystem.survey.elder_weight",
				"Level Beam",
				"Waagerechter Balken",
				"Vízszintes mérleg");
		add(rows, "advancement.intersolarsystem.survey.elder_weight.desc",
				"Open the weight lock of an Elder vault",
				"Öffne das Gewichtsschloss eines Gewölbes der Alten",
				"Nyisd ki egy ősi boltozat súlyzárát");
		add(rows, "advancement.intersolarsystem.survey.elder_vault",
				"The Core",
				"Der Kern",
				"A mag");
		add(rows, "advancement.intersolarsystem.survey.elder_vault.desc",
				"Open the core of an Elder vault",
				"Öffne den Kern eines Gewölbes der Alten",
				"Nyisd ki egy ősi boltozat magját");
		add(rows, "advancement.intersolarsystem.survey.elder_both",
				"Both Halves",
				"Beide Hälften",
				"Mindkét fél");
		add(rows, "advancement.intersolarsystem.survey.elder_both.desc",
				"Open both Elder vaults, in the Kuiper belt and in the Oort cloud",
				"Öffne beide Gewölbe der Alten, im Kuipergürtel und in der Oortschen Wolke",
				"Nyisd ki mindkét ősi boltozatot, a Kuiper-övben és az Oort-felhőben");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_begun",
				"First Spadework",
				"Erster Spatenstich",
				"Első kapavágás");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_begun.desc",
				"Start terraforming Mars from the mothership in Mars orbit",
				"Beginne vom Mutterschiff im Marsorbit aus, den Mars zu terraformen",
				"Kezdd el a Mars terraformálását az anyahajóról, Mars-pályáról");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_warming",
				"A Warmer Red",
				"Ein wärmeres Rot",
				"Melegebb vörös");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_warming.desc",
				"Let the warming take hold on Mars",
				"Lass die Erwärmung auf dem Mars wirken",
				"Várd ki, hogy a melegítés hatni kezdjen a Marson");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_atmosphere",
				"Something to Breathe Into",
				"Etwas zum Hineinatmen",
				"Valami, amibe lélegezni lehet");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_atmosphere.desc",
				"Give Mars an atmosphere",
				"Gib dem Mars eine Atmosphäre",
				"Adj légkört a Marsnak");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_water",
				"Rain on Mars",
				"Regen auf dem Mars",
				"Eső a Marson");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_water.desc",
				"Bring water back to Mars",
				"Bringe Wasser zurück auf den Mars",
				"Hozz vissza vizet a Marsra");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_life",
				"A Second Earth",
				"Eine zweite Erde",
				"Második Föld");
		add(rows, "advancement.intersolarsystem.shiplife.terraform_life.desc",
				"Finish terraforming Mars: breathe its air without a helmet",
				"Schließe das Terraforming des Mars ab: Atme seine Luft ohne Helm",
				"Fejezd be a Mars terraformálását: lélegezd a levegőjét sisak nélkül");
		add(rows, "terraform.intersolarsystem.button",
				"Terraform Mars",
				"Mars terraformen",
				"Mars terraformálása");
		add(rows, "terraform.intersolarsystem.title",
				"Terraforming Mars",
				"Terraforming des Mars",
				"A Mars terraformálása");
		add(rows, "terraform.intersolarsystem.sub",
				"Mars is %s%% of the way to a second Earth",
				"Der Mars ist zu %s%% eine zweite Erde",
				"A Mars %s%%-ban második Föld");
		add(rows, "terraform.intersolarsystem.progress",
				"Overall progress",
				"Gesamtfortschritt",
				"Teljes haladás");
		add(rows, "terraform.intersolarsystem.stage.warming",
				"Warming",
				"Erwärmung",
				"Melegítés");
		add(rows, "terraform.intersolarsystem.stage.atmosphere",
				"Atmosphere",
				"Atmosphäre",
				"Légkör");
		add(rows, "terraform.intersolarsystem.stage.water",
				"Water",
				"Wasser",
				"Víz");
		add(rows, "terraform.intersolarsystem.stage.life",
				"Life",
				"Leben",
				"Élet");
		add(rows, "terraform.intersolarsystem.now",
				"Now: nights %s °C, days %s °C · radiation %s%% · air: %s",
				"Jetzt: Nächte %s °C, Tage %s °C · Strahlung %s%% · Luft: %s",
				"Most: éjjel %s °C, nappal %s °C · sugárzás %s%% · levegő: %s");
		add(rows, "terraform.intersolarsystem.air_yes",
				"breathable",
				"atembar",
				"belélegezhető");
		add(rows, "terraform.intersolarsystem.air_no",
				"not breathable",
				"nicht atembar",
				"nem belélegezhető");
		add(rows, "terraform.intersolarsystem.done",
				"Mars is alive. Its air can be breathed, its soil grows grass.",
				"Der Mars lebt. Seine Luft ist atembar, sein Boden trägt Gras.",
				"A Mars él. A levegője belélegezhető, a talaján fű nő.");
		add(rows, "terraform.intersolarsystem.about.warming",
				"Greenhouse factories on the poles and mirrors in orbit: the frozen carbon dioxide boils off and holds the heat.",
				"Treibhausfabriken an den Polen und Spiegel im Orbit: Das gefrorene Kohlendioxid verdampft und hält die Wärme.",
				"Üvegházgáz-gyárak a sarkokon és tükrök a pályán: a fagyott szén-dioxid elpárolog, és megtartja a hőt.");
		add(rows, "terraform.intersolarsystem.about.atmosphere",
				"Oxygen cracked out of the regolith by the ton, pumped into the thickening air.",
				"Sauerstoff, tonnenweise aus dem Regolith gespalten, in die dichter werdende Luft gepumpt.",
				"Oxigén, tonnaszám kivonva a regolitból, a sűrűsödő levegőbe pumpálva.");
		add(rows, "terraform.intersolarsystem.about.water",
				"Ice from the comets dropped on the old basins: the first lakes in three billion years.",
				"Eis von den Kometen auf die alten Becken geworfen: die ersten Seen seit drei Milliarden Jahren.",
				"Üstökösjég ledobva a régi medencékre: az első tavak hárommilliárd év óta.");
		add(rows, "terraform.intersolarsystem.about.life",
				"Moss, grass and the seed bank, spread from the air: the soil is ready for them now.",
				"Moos, Gras und die Samenbank, aus der Luft verteilt: Der Boden ist jetzt bereit für sie.",
				"Moha, fű és a magbank, a levegőből szétszórva: a talaj most már készen áll rájuk.");
		add(rows, "terraform.intersolarsystem.settling",
				"Taking hold: about %s days of the outside clock left.",
				"Wirkt ein: noch etwa %s Tage der Außenuhr.",
				"Hatni kezd: még körülbelül %s nap a külső órán.");
		add(rows, "terraform.intersolarsystem.deliver_hint",
				"Deliveries may come in parts. Once all is in, the stage takes %s days to take hold.",
				"Lieferungen dürfen in Teilen kommen. Wenn alles da ist, braucht die Stufe %s Tage, um zu wirken.",
				"A szállítás jöhet részletekben. Ha minden megvan, a szakasznak %s nap kell, hogy hatni kezdjen.");
		add(rows, "terraform.intersolarsystem.deliver",
				"Deliver what I carry",
				"Liefern, was ich trage",
				"Leadom, amit hozok");
		add(rows, "terraform.intersolarsystem.begun.warming",
				"The mirrors unfold over Mars: the warming has begun.",
				"Die Spiegel entfalten sich über dem Mars: Die Erwärmung hat begonnen.",
				"A tükrök kinyílnak a Mars fölött: megkezdődött a melegítés.");
		add(rows, "terraform.intersolarsystem.begun.atmosphere",
				"The oxygen crackers start up across Mars.",
				"Die Sauerstoffspalter laufen überall auf dem Mars an.",
				"Beindulnak az oxigénbontók a Mars-szerte.");
		add(rows, "terraform.intersolarsystem.begun.water",
				"The first comet ice falls on Hellas Basin.",
				"Das erste Kometeneis fällt auf das Hellas-Becken.",
				"Az első üstökösjég lehull a Hellas-medencére.");
		add(rows, "terraform.intersolarsystem.begun.life",
				"The seed drones spread out over the wet ground.",
				"Die Saatdrohnen schwärmen über den nassen Boden aus.",
				"A vetődrónok szétrajzanak a nedves talaj fölött.");
		add(rows, "terraform.intersolarsystem.took_hold.warming",
				"Mars is warmer now: the nights are no longer lethal in hours.",
				"Der Mars ist jetzt wärmer: Die Nächte töten nicht mehr in Stunden.",
				"A Mars most melegebb: az éjszakák már nem ölnek meg órák alatt.");
		add(rows, "terraform.intersolarsystem.took_hold.atmosphere",
				"Mars has an atmosphere: thin, but it holds off much of the radiation.",
				"Der Mars hat eine Atmosphäre: dünn, aber sie hält viel Strahlung ab.",
				"A Marsnak légköre van: ritka, de a sugárzás nagy részét felfogja.");
		add(rows, "terraform.intersolarsystem.took_hold.water",
				"Water stands in the Martian basins; the soil darkens and softens.",
				"Wasser steht in den Marsbecken; der Boden wird dunkel und weich.",
				"Víz áll a marsi medencékben; a talaj sötétebb és puhább lesz.");
		add(rows, "terraform.intersolarsystem.took_hold.life",
				"Mars is green and its air can be breathed. A second Earth.",
				"Der Mars ist grün, und seine Luft ist atembar. Eine zweite Erde.",
				"A Mars zöld, a levegője belélegezhető. Második Föld.");
		add(rows, "log.intersolarsystem.terraform",
				"Terraforming Mars: stage done (%s).",
				"Terraforming des Mars: Stufe fertig (%s).",
				"Mars-terraformálás: kész szakasz (%s).");
		add(rows, "advancement.intersolarsystem.shiplife.assistant",
				"A Little Help",
				"Ein bisschen Hilfe",
				"Egy kis segítség");
		add(rows, "advancement.intersolarsystem.shiplife.assistant.desc",
				"Build an assistant drone and switch it on",
				"Baue eine Assistenzdrohne und schalte sie ein",
				"Építs egy asszisztens drónt, és kapcsold be");
		add(rows, "item.intersolarsystem.assistant_drone",
				"Assistant Drone",
				"Assistenzdrohne",
				"Asszisztens drón");
		add(rows, "entity.intersolarsystem.assistant_drone",
				"Assistant Drone",
				"Assistenzdrohne",
				"Asszisztens drón");
		add(rows, "assistant.intersolarsystem.pip",
				"Pip",
				"Pip",
				"Pip");
		add(rows, "assistant.intersolarsystem.sub",
				"Assistant drone",
				"Assistenzdrohne",
				"Asszisztens drón");
		add(rows, "assistant.intersolarsystem.battery",
				"Battery",
				"Akku",
				"Akkumulátor");
		add(rows, "assistant.intersolarsystem.hull",
				"Hull",
				"Hülle",
				"Burkolat");
		add(rows, "assistant.intersolarsystem.mode.0",
				"Following you, watching your body.",
				"Folgt dir und behält deinen Körper im Blick.",
				"Követ, és figyeli a testedet.");
		add(rows, "assistant.intersolarsystem.mode.1",
				"Waiting here.",
				"Wartet hier.",
				"Itt vár.");
		add(rows, "assistant.intersolarsystem.mode.2",
				"Following you and fetching loose items within eight blocks.",
				"Folgt dir und holt lose Gegenstände im Umkreis von acht Blöcken.",
				"Követ, és behozza a nyolc blokkon belül heverő tárgyakat.");
		add(rows, "assistant.intersolarsystem.report",
				"Radiation %s mSv/h · dose %s mSv · body %s °C · outside %s °C",
				"Strahlung %s mSv/h · Dosis %s mSv · Körper %s °C · draußen %s °C",
				"Sugárzás %s mSv/h · dózis %s mSv · test %s °C · kint %s °C");
		add(rows, "assistant.intersolarsystem.hint",
				"A battery cell in hand charges it. Sneak and right-click to pack it away.",
				"Eine Akkuzelle in der Hand lädt sie. Schleichen und Rechtsklick packt sie ein.",
				"Kézben tartott akkucellával feltöltöd. Lopakodva jobb klikk: elteszed.");
		add(rows, "assistant.intersolarsystem.button.follow",
				"Follow",
				"Folgen",
				"Kövess");
		add(rows, "assistant.intersolarsystem.button.stay",
				"Stay",
				"Bleiben",
				"Maradj");
		add(rows, "assistant.intersolarsystem.button.collect",
				"Collect",
				"Sammeln",
				"Gyűjts");
		add(rows, "assistant.intersolarsystem.hello",
				"%s: Hello! Systems green. I will keep an eye on you.",
				"%s: Hallo! Systeme grün. Ich behalte dich im Auge.",
				"%s: Szia! Minden rendszer zöld. Rajtad tartom a szemem.");
		add(rows, "assistant.intersolarsystem.charged",
				"%s: Battery at %s%%. Thank you!",
				"%s: Akku bei %s%%. Danke!",
				"%s: Akku %s%%-on. Köszönöm!");
		add(rows, "assistant.intersolarsystem.battery_low",
				"%s: Battery at %s%%. I will need a cell soon.",
				"%s: Akku bei %s%%. Ich brauche bald eine Zelle.",
				"%s: Akku %s%%-on. Hamarosan kell egy cella.");
		add(rows, "assistant.intersolarsystem.not_yours",
				"This drone answers to someone else.",
				"Diese Drohne gehorcht jemand anderem.",
				"Ez a drón valaki másnak engedelmeskedik.");
		add(rows, "assistant.intersolarsystem.lost",
				"%s went dark. Its salvage is all that is left.",
				"%s ist erloschen. Nur sein Schrott bleibt.",
				"%s elsötétült. Csak a roncsa maradt.");
		add(rows, "assistant.intersolarsystem.warn.radiation",
				"%s: Radiation %s mSv/h here! Find shelter.",
				"%s: Strahlung %s mSv/h hier! Such Schutz.",
				"%s: Itt %s mSv/h a sugárzás! Keress menedéket.");
		add(rows, "assistant.intersolarsystem.warn.hot",
				"%s: Your body is at %s °C: you are overheating!",
				"%s: Dein Körper hat %s °C: Du überhitzt!",
				"%s: A tested %s °C: túlmelegszel!");
		add(rows, "assistant.intersolarsystem.warn.cold",
				"%s: Your body is at %s °C: you are freezing!",
				"%s: Dein Körper hat %s °C: Du erfrierst!",
				"%s: A tested %s °C: kihűlsz!");
		add(rows, "assistant.intersolarsystem.warn.air",
				"%s: Your air is running out!%s",
				"%s: Deine Luft geht aus!%s",
				"%s: Fogy a levegőd!%s");
		add(rows, "assistant.intersolarsystem.warn.wounded",
				"%s: You are badly hurt. Treat it now!%s",
				"%s: Du bist schwer verletzt. Versorge das jetzt!%s",
				"%s: Súlyosan megsérültél. Lásd el most!%s");
		add(rows, "assistant.intersolarsystem.warn.dose",
				"%s: Your total dose is %s mSv. Half of a lethal one.",
				"%s: Deine Gesamtdosis beträgt %s mSv. Die Hälfte einer tödlichen.",
				"%s: Az összdózisod %s mSv. Ez a halálos fele.");
		add(rows, "objective.intersolarsystem.station",
				"Found a deep-space station",
				"Gründe eine Raumstation",
				"Alapíts mélyűri állomást");
		add(rows, "objective.intersolarsystem.station.desc",
				"Park the mothership at a station site (Earth, Mars, Jupiter or Saturn orbit, or round Proxima's worlds) and found one from the crane's panel.",
				"Parke das Mutterschiff an einem Stationsplatz (Erd-, Mars-, Jupiter- oder Saturnorbit oder bei Proximas Welten) und gründe eine über das Kranpanel.",
				"Parkold le az anyahajót egy állomáshelyen (Föld-, Mars-, Jupiter- vagy Szaturnusz-pálya, vagy a Proxima bolygói körül), és alapíts egyet a daru paneljéről.");
		add(rows, "objective.intersolarsystem.terraform",
				"Terraform Mars",
				"Terraformiere den Mars",
				"Terraformáld a Marsot");
		add(rows, "objective.intersolarsystem.terraform.desc",
				"From the mothership in Mars orbit: warming, atmosphere, water and life, each with its deliveries and its days.",
				"Vom Mutterschiff im Marsorbit aus: Erwärmung, Atmosphäre, Wasser und Leben, jede Stufe mit ihren Lieferungen und Tagen.",
				"Az anyahajóról, Mars-pályáról: melegítés, légkör, víz és élet, mindegyik a maga szállítmányával és napjaival.");
		add(rows, "objective.intersolarsystem.elder_vaults",
				"Open the Elders' vaults",
				"Öffne die Gewölbe der Alten",
				"Nyisd ki az Ősök boltozatait");
		add(rows, "objective.intersolarsystem.elder_vaults.desc",
				"Two halls older than the Vael, in the Kuiper belt and the Oort cloud: solve the light, sound and weight locks of each.",
				"Zwei Hallen, älter als die Vael, im Kuipergürtel und in der Oortschen Wolke: Löse in jeder die Licht-, Klang- und Gewichtsschlösser.",
				"Két csarnok, régebbi a vaeleknél, a Kuiper-övben és az Oort-felhőben: oldd meg mindkettőben a fény-, hang- és súlyzárat.");
		add(rows, "objective.intersolarsystem.horizon",
				"Down the well",
				"Den Schacht hinab",
				"Le a kútba");
		add(rows, "objective.intersolarsystem.horizon.desc",
				"As Kin, take the Council's horizon ship down to the edge of Umbra's horizon, and choose: cross, or come home.",
				"Nimm als Verwandter das Horizontschiff des Rates hinab bis zum Rand von Umbras Horizont und wähle: hinüber oder heim.",
				"Rokonként vidd le a Tanács horizonthajóját Umbra horizontjának pereméig, és dönts: átlépsz, vagy hazajössz.");
		add(rows, "tag.item.intersolarsystem.tooth_blade_repair",
				"Tooth Blade Repair Materials",
				"Zahnklingen-Reparaturmaterial",
				"Fogpenge-javító anyagok");
		add(rows, "assistant.intersolarsystem.pockets_full",
				"%s: Your pockets are full, I will leave the rest where it lies.",
				"%s: Deine Taschen sind voll, den Rest lasse ich liegen.",
				"%s: Tele a zsebed, a többit ott hagyom, ahol van.");
		check(rows);
		return List.copyOf(rows);
	}

	/** Fails datagen on a duplicate key or an enum value without a text. */
	private static void check(List<Row> rows) {
		Set<String> keys = new HashSet<>();
		for (Row row : rows) {
			if (!keys.add(row.key())) {
				throw new IllegalStateException("Duplicate translation key: " + row.key());
			}
		}
		List<String> required = new ArrayList<>();
		for (ShipFlightPhase v : ShipFlightPhase.values()) {
			required.add(ShipCommands.phaseKey(v));
		}
		for (ShipHullClass v : ShipHullClass.values()) {
			required.add(ShipCommands.hullKey(v));
		}
		for (ShipIncidentType v : ShipIncidentType.values()) {
			required.add(ShipCommands.incidentKey(v));
		}
		for (ShipSubsystem v : ShipSubsystem.values()) {
			required.add(ShipCommands.subsystemKey(v));
		}
		for (String key : required) {
			if (!keys.contains(key)) {
				throw new IllegalStateException("Missing translation for " + key);
			}
		}
	}
}
