# Plan: Anzeige wählbar, Anmeldung mit eigener PIN, eigene Apps

Stand 08.12.2026 · nur Plan, nichts gebaut · Bau erst nach Freigabe durch Stefan

Heute ist Rosenweg Kiosk ein Launcher: Diashow sofort, alles andere hinter der Geräte-PIN der
Technik. Neu soll der Fernseher ohne Anmeldung wahlweise die Diashow oder die Infoanzeige zeigen,
und Bewohner melden sich mit ihrer Telefon-PIN an und bekommen ihre eigenen Apps.

## Entscheide (Stefan, 07.12.2026)

| Frage | Entscheid |
|---|---|
| Ohne Anmeldung | **Diashow oder `display.rosenweg4303.ch`**, je Fernseher in den Einstellungen wählbar (auch auf /stationen) |
| Anmeldung | **beides:** Name wählen + Telefon-PIN, **oder** QR-Code mit dem Handy bestätigen + PIN |
| Eigene Apps | **eigener TV-Katalog** auf /stationen: welche TV-Apps für welche Personen oder Gruppen |
| Fremde Apps (Netflix …) | **fester Android-Benutzer je Person** auf dem Fernseher: Anmeldungen in Apps bleiben erhalten |
| Kiosk-Einstellungen je Person | im Backend, nach der Anmeldung wiederhergestellt (auch auf einem anderen Fernseher) |
| Vorgehen | erst Plan, dann Bau auf Freigabe |
| Benutzer voll (08.12.) | **der am längsten nicht mehr angemeldete Benutzer** wird gelöscht (mit seinen App-Daten), dann der neue angelegt |
| Namen am Bildschirm (08.12.) | **voller Name** auf den Kacheln |
| Welche Fernseher (08.12.) | **alle mit Rosenweg Kiosk** |
| Kinder (08.12.) | keine eigenen Regeln, Kinder gibt es dort nicht |

Die Geräte-PIN der Technik bleibt, wie sie ist (Android-Einstellungen, Kiosk-Einstellungen,
Kopplung). Die Personen-Anmeldung ist ein zweiter Weg daneben.

## Warum nicht die PIN allein

Die Telefon-PIN (`telefon_pin` in der Telefonanlage) ist die Bildschirmsperre der schon
angemeldeten Person; angemeldet wird am Telefon mit Karte oder QR. Sie ist nicht eindeutig
(zwei Personen können dieselbe haben) und bei einigen hundert Konten mit 4 Ziffern leicht zu
erraten. Darum erst die Person bestimmen (Name oder QR), dann die PIN prüfen. Eine Karte kann der
Fernseher nicht lesen (kein NFC).

## Warum feste Android-Benutzer (Recherche 07.12.2026)

- **Sichern geht nicht.** Seit Android 12 enthält auch die Sicherung über adb keine App-Daten mehr
  (ausser bei Entwickler-Builds); Apps mit `allowBackup="false"` sind ganz ausgeschlossen. Ein
  Gerätebesitzer kann fremde App-Daten löschen, aber nicht lesen.
  ([backup-leaks](https://developer.android.com/privacy-and-security/risks/backup-leaks),
  [Auto Backup](https://developer.android.com/identity/data/autobackup))
- **Profile von Google TV trennen fremde Apps nicht.** Bis zu 12 Profile, aber Anmeldungen in
  Netflix & Co. gelten für alle Profile; getrennt sind nur die Google-Konten.
  ([Android Authority](https://www.androidauthority.com/google-tv-profiles-rolling-out-3168270),
  [TCL-FAQ](https://support.tcl.com/google-tv-faqs-on-profiles))
- **Android-Benutzer trennen alles.** Als Gerätebesitzer kann der Kiosk Benutzer anlegen
  (`createAndManageUser`), im Hintergrund starten und wechseln (`switchUser`); jeder hat eigene
  Apps und Daten. ([Manage multiple users](https://developer.android.com/work/dpc/dedicated-devices/multiple-users))
- **Ungeklärt:** ob Android TV bzw. der Chromecast mit Google TV mehrere Benutzer so zulässt und
  wie viele (`config_multiuserMaximumUsers`, auf Fernsehern meist klein). Darum Schritt 1 = Test.

## Ablauf am Fernseher

| Situation | Was passiert |
|---|---|
| eingeschaltet, niemand angemeldet | Diashow oder Infoanzeige (`display.rosenweg4303.ch?haus=N`, Haus aus /stationen) |
| Taste gedrückt | Auswahl: „Anmelden“ (Person) oder Geräte-PIN (Technik) |
| Anmelden mit Namen | Kacheln mit vollem Namen der Personen, die auf diesem Fernseher schon einen Benutzer haben, dazu „Andere Person“ (Liste der Bewohner des Hauses) → Telefon-PIN |
| Anmelden mit QR | Fernseher zeigt QR; die Person bestätigt mit einer Rosenweg-App auf dem Handy (wie „Mit dem Handy anmelden“ aus rosenweg-basis) → Telefon-PIN |
| PIN richtig | Kiosk wechselt in den Android-Benutzer der Person (beim ersten Mal anlegen, Apps aus dem TV-Katalog einrichten), lädt die Kiosk-Einstellungen aus dem Backend und zeigt ihre Apps |
| 10 min ohne Bedienung oder „Abmelden“ | zurück zum Gerätebenutzer, Diashow bzw. Anzeige; der Benutzer der Person bleibt mit seinen Daten liegen |
| neue Person, alle Plätze belegt | der Benutzer, der am längsten nicht mehr angemeldet war, wird samt App-Daten gelöscht; seine Kiosk-Einstellungen bleiben im Backend. Kommt er wieder, bekommt er einen neuen Benutzer und muss sich in Netflix & Co. neu anmelden |
| falsche PIN | Wartezeit wie heute (ab dem 3. Fehlversuch 30 s, verdoppelt, höchstens 15 min), je Person und je Fernseher; Protokoll in der API |

## Bausteine

| Teil | Was | Wo |
|---|---|---|
| Anzeige-Modus | Einstellung `anzeige = diashow \| display`; Infoanzeige im Vollbild-WebView, startet nach Netzausfall neu | Kiosk; /stationen-Feld |
| Gerätebesitzer | Kiosk als Device Owner (einmal Werkseinstellungen, dann `dpm set-device-owner`) | Kiosk, Einrichtungsanleitung |
| Benutzer je Person | anlegen, starten, wechseln, löschen; Kiosk im Benutzer als Startseite; Apps per `installExistingPackage` | Kiosk |
| PIN prüfen | `POST /api/kiosk/anmelden {person, pin}` mit Stations-Token; prüft gegen `telefon_pin` der Anlage, ohne die PIN je an den Fernseher zu geben; Fehlversuche begrenzt | API + pbx-api |
| QR-Anmeldung | Code am Fernseher, Bestätigung in einer Rosenweg-App, Fernseher fragt nach | API (wie Kopplung), rosenweg-basis |
| Personenliste | Bewohner des Hauses des Fernsehers, nur Anzeigename | API |
| TV-Katalog | Apps (Paket, Name), für welche Personen/Gruppen, je Haus oder Fernseher | API + /stationen |
| Einstellungen je Person | Favoriten, Reihenfolge, zuletzt genutzt | API, Tabelle je Person |

## Offene Fragen

Keine mehr; die vier Fragen vom 07.12. hat Stefan am 08.12. entschieden (siehe Entscheide).
Offen ist nur, was der Test in Schritt 1 zeigt.

## Reihenfolge

1. **Test auf einem Fernseher:** Kiosk als Device Owner, zwei Benutzer anlegen und wechseln,
   Netflix in einem anmelden, wechseln, zurück — bleibt es getrennt? Wie viele Benutzer gehen?
   Geht es nicht: zurück zu Stefan (Ersatz: App-Daten beim Abmelden löschen).
2. Anzeige-Modus (Diashow oder Infoanzeige) — unabhängig vom Rest, kann zuerst kommen.
3. PIN-Prüfung in API und Anlage, Personenliste, Anmeldung mit Namen.
4. Benutzer je Person, TV-Katalog, Einstellungen je Person.
5. QR-Anmeldung.
