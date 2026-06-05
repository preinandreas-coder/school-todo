# School-ToDo — Test-Widget (Android, Jetpack Glance)

Minimale Test-App mit **einem Home-Screen-Widget**, das Beispiel-Aufgaben mit
abhakbaren Checkboxen anzeigt. Dient nur dazu, den **Look am echten Handy** zu sehen.
Noch **ohne Firebase** — die Aufgaben sind fest eingebaute Beispiele.

## Wie die APK gebaut wird (Cloud, ohne Installation am PC)

1. Projekt liegt auf GitHub.
2. Bei jedem `git push` baut **GitHub Actions** automatisch die APK
   (siehe `.github/workflows/build-apk.yml`).
3. Fertige APK herunterladen:
   GitHub → Reiter **Actions** → letzter Lauf **Build APK** →
   unten unter **Artifacts** → **SchoolToDo-Widget-APK** herunterladen
   (ist eine ZIP-Datei mit `app-debug.apk` darin).

## APK aufs Handy & installieren

1. ZIP entpacken → `app-debug.apk` aufs Handy übertragen
   (z. B. die ZIP direkt am Handy aus GitHub herunterladen, oder per USB/Cloud).
2. APK antippen → Android fragt nach Erlaubnis
   **„Unbekannte Apps installieren"** → erlauben.
3. App **School-ToDo** wird installiert.

## Widget auf den Startbildschirm

1. Startbildschirm **lange gedrückt** halten.
2. **„Widgets"** antippen.
3. **„School-ToDo"** suchen.
4. Widget auf den Startbildschirm **ziehen**.
5. Checkboxen antippen → Aufgaben werden ab-/angehakt.

## Technik

- Kotlin + **Jetpack Glance 1.1.0**
- minSdk 26, compileSdk 34
- Widget-Code: `app/src/main/kotlin/com/schooltodo/widget/TaskWidget.kt`
