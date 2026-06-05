# School-ToDo — Projektplan

> Aufgabenverwaltung für Schulen mit Rollen (Direktor / Lehrer):
> Direktor vergibt Aufgaben am Desktop, Lehrer sehen & haken sie auf Android ab
> — inkl. Home-Screen-Widget. Aufgaben können einem oder mehreren Lehrern zugewiesen werden.

## Ziel

Ein einfaches Werkzeug, mit dem der **Direktor** Aufgaben erfasst und einem oder mehreren
**Lehrern** zuweist. Jeder Lehrer sieht nur seine Aufgaben, wird erinnert und hakt sie ab —
synchron über Desktop, Handy und Home-Screen-Widget.

## Rollen

| Rolle | Kann |
|---|---|
| **Direktor** | Aufgaben anlegen & an Lehrer zuweisen; **alle** Aufgaben sehen; Fortschritt sehen |
| **Lehrer** | nur die **ihm zugewiesenen** Aufgaben sehen; **nur seine** abhaken |

## Entscheidungen (festgelegt)

| Thema | Entscheidung |
|---|---|
| Desktop | HTML (im Browser) — primär das Direktor-Werkzeug (Zuweisen, Gesamtüberblick) |
| Mobil | Native Android-App (Kotlin) — primär das Lehrer-Werkzeug |
| Widget | Jetpack Glance — Home-Screen-Liste mit Abhaken (nur eigene Aufgaben) |
| Sync | Firebase Cloud Firestore (Echtzeit) |
| Anmeldung | Firebase Auth über die **Schul-E-Mail-Adresse** + Rolle pro Konto (direktor / lehrer) |
| Direktor mobil | nicht nötig — Desktop-HTML reicht |
| Erledigt-Status | **pro Lehrer einzeln** (jeder hakt seine Zuweisung selbst ab) |
| Erinnerungen | lokal am Handy (AlarmManager), kein Server nötig |

## Anforderungen

1. **Desktop-HTML** (Direktor): einfache Eingabe von Aufgaben mit
   - Titel
   - Klasse / Fach
   - **Fällig**: Datum + Uhrzeit
   - **Erinnerung**: Datum + Uhrzeit
   - **Zuweisung an einen oder mehrere Lehrer** (Mehrfachauswahl)
   - Gesamtübersicht aller Aufgaben + Fortschritt: Übersicht („3 von 5 erledigt")
     **und** namentlich, wer schon erledigt hat / wer noch offen ist
2. **Android-App** (Lehrer): Liste der ihm zugewiesenen Aufgaben, abhaken (nur eigene),
   Erledigt-Zeit wird beim Abhaken gesetzt.
3. **Android-Widget** (Lehrer): eigene offene Aufgaben am Startbildschirm,
   Checkbox antippen = abhaken.

## Architektur

```
   Desktop-HTML  ─┐
   (Direktor:     ├─►  Firebase Firestore  ◄─►  Android-App ──► Glance-Widget
    zuweisen)    ─┘   (users + tasks)         (Lehrer: eigene)   (eigene, abhaken)
                                                      └─► lokale Erinnerung (Alarm)
```

## Datenmodell (Firestore)

**Collection `users`** (ein Eintrag pro Person)
```
users/{uid}
  name   : string
  email  : string                     // Schul-E-Mail-Adresse (= Login)
  role   : "direktor" | "lehrer"
```

**Collection `tasks`**
```
tasks/{id}
  titel        : string
  klasseFach   : string
  faelligAm    : timestamp            // Datum + Uhrzeit
  erinnerungAm : timestamp | null     // Datum + Uhrzeit
  prioritaet   : "niedrig" | "mittel" | "hoch"
  assignedTo   : string[]             // UIDs der zugewiesenen Lehrer (1..n)
  erstelltVon  : string               // UID des Direktors
  erstelltAm   : timestamp
  status       : {                    // Erledigt-Status PRO Lehrer
    <uid> : { erledigt: bool, erledigtAm: timestamp | null }
  }
```

- **Lehrer-Query**: `where("assignedTo", "array-contains", meineUid)` → nur eigene Aufgaben.
  Abhaken ändert nur `status.<meineUid>`.
- **Direktor**: sieht alle `tasks`, inkl. `status` aller zugewiesenen Lehrer (Fortschritt).

## Phasen

### Phase 1 — Firebase einrichten  *(Nutzer, ~15 Min, mit Anleitung)*
- Firebase-Projekt anlegen, Firestore aktivieren, Auth (E-Mail) aktivieren.
- Direktor- und Lehrer-Konten über die **Schul-E-Mail-Adressen** anlegen, Rollen setzen.
- Konfig-Schlüssel kopieren. (Passiert im Browser/Google-Konto des Nutzers.)

### Phase 2 — Desktop-HTML (Direktor) mit Sync  *(Claude baut komplett)*
- Login.
- Aufgabe anlegen: Titel, Klasse/Fach, Fällig (Datum+Zeit), Erinnerung (Datum+Zeit),
  **Zuweisung an einen/mehrere Lehrer** (Mehrfachauswahl).
- Gesamtliste aller Aufgaben + Bearbeiten + Filter/Sortierung + Fortschritt je Lehrer
  (Übersicht + namentlich erledigt/offen), live in Firestore.

### Phase 3 — Android-App (Lehrer, Kotlin)  *(Claude baut Projekt komplett)*
- Login, Liste der eigenen zugewiesenen Aufgaben, Abhaken (nur eigene → setzt Erledigt-Zeit).
- Firestore-Sync.
- Lokale Erinnerungen per AlarmManager zur `erinnerungAm`-Zeit.
- Hinweis: Kompilieren/Installieren via Android Studio beim Nutzer.

### Phase 4 — Glance-Widget (Lehrer)  *(Claude baut)*
- Home-Screen-Widget: eigene offene Aufgaben; Checkbox = abhaken ohne App-Start.

### Phase 5 — Feinschliff
- Firestore-Sicherheitsregeln:
  - Lehrer darf nur Aufgaben lesen, in denen er in `assignedTo` steht, und nur sein
    eigenes `status.<uid>` ändern.
  - Direktor darf alle Aufgaben lesen/schreiben/zuweisen.
- App-Icon, Tests.

## Voraussetzungen (Nutzer)

| Wofür | Benötigt |
|---|---|
| Sync | Google-Konto + Firebase-Projekt (kostenlos) |
| Desktop | Browser |
| Android bauen | Android Studio (JDK + Android SDK) |

## Geklärt

1. **Lehrer-Konten**: Konten laufen über die **Schul-E-Mail-Adresse** (= Login).
2. **Direktor mobil**: nicht nötig — die **Desktop-HTML** reicht dem Direktor.
3. **Fortschrittsanzeige**: Direktor sieht **Übersicht** („3 von 5 erledigt") **und**
   **namentlich**, wer erledigt hat und wer noch offen ist.

## Status

- [ ] Phase 1 — Firebase einrichten
- [ ] Phase 2 — Desktop-HTML (Direktor)
- [ ] Phase 3 — Android-App (Lehrer)
- [ ] Phase 4 — Glance-Widget
- [ ] Phase 5 — Feinschliff
