# TaskCycle

**Wiederkehrende Aufgaben und Routinen organisieren – eine Aufgabe nach der anderen.**

TaskCycle ist eine native Android-App, mit der sich persönliche Aufgabenzyklen erstellen und in einer festen Reihenfolge abarbeiten lassen. Sobald die letzte Aufgabe eines Zyklus erledigt ist, beginnt der Zyklus wieder von vorne.

Die App eignet sich beispielsweise für Trainingspläne, Dehnübungen, Lernroutinen, Haushaltsaufgaben und andere regelmäßig wiederkehrende Abläufe. Der integrierte Fokusmodus und die Homescreen-Widgets ermöglichen es, sich auf die nächste Aufgabe zu konzentrieren, ohne ständig eine vollständige Aufgabenliste öffnen zu müssen.

**Status:** Aktive Entwicklung · Android · Kotlin · Offline-first

## Inhaltsverzeichnis

- [Funktionen](#funktionen)
- [Bedienung](#bedienung)
- [Installation und Projektstart](#installation-und-projektstart)
- [Technologien](#technologien)
- [Projektstruktur](#projektstruktur)
- [Architektur](#architektur)
- [Datenspeicherung und Backups](#datenspeicherung-und-backups)
- [Tests und Entwicklung](#tests-und-entwicklung)
- [Roadmap](#roadmap)
- [Lizenz](#lizenz)

## Funktionen

| Funktion | Beschreibung |
| --- | --- |
| Aufgabenzyklen | Beliebig viele Zyklen mit eigenen geordneten Aufgaben erstellen. |
| Automatische Wiederholung | Nach der letzten Aufgabe beginnt der Zyklus erneut mit der ersten. |
| Unterpunkte | Aufgaben können mehrere einzeln abhakbare Unterpunkte enthalten. |
| Drag-and-drop | Aufgaben und Zyklen in ihrer Reihenfolge verschieben. |
| Multimedia | Bilder und Videos direkt beim Erstellen oder Bearbeiten von Aufgaben hinzufügen und in der App anzeigen bzw. abspielen. |
| Fokusmodus | Die aktuelle Aufgabe ohne die untere App-Navigationsleiste anzeigen. Der aktive Fokusmodus bleibt beim normalen Schließen und erneuten Öffnen der App erhalten. |
| Fester Weiter-Button | Der Button zum Abschließen einer Aufgabe bleibt in der Start- und Fokusansicht unten, unabhängig von der Textlänge. |
| Rückgängig | Die letzte Checklistenänderung bzw. den letzten Aufgabenwechsel eines Zyklus rückgängig machen (eine Stufe). |
| Homescreen-Widgets | Aktuelle Aufgaben direkt auf dem Android-Startbildschirm anzeigen und bearbeiten. |
| Kompaktes Widget | Für kleine Widget-Größen, insbesondere 2×2, nur Zyklus, Aufgabe und den nächsten offenen Unterpunkt anzeigen. |
| Widget-Anpassung | Pro Widget einen eigenen Zyklus sowie Farben, Transparenz, Textgröße und weitere Darstellungsoptionen festlegen. |
| Erscheinungsbild | Helles Design, dunkles Design oder Systemeinstellung verwenden. |
| Lokale Speicherung | Aufgaben, Reihenfolge, Fortschritt, Medien und Einstellungen bleiben auf dem Gerät gespeichert. |
| Backup und Import | Daten einschließlich Bildern und Videos als ZIP-Datei exportieren und auf einem anderen Gerät importieren. |

## Bedienung

### 1. Einen Zyklus erstellen

1. In der App den Bereich **Zyklen** öffnen.
2. **+ Neuer Zyklus** wählen und einen Namen eingeben, beispielsweise „GYM“.
3. Über **+ Neue Aufgabe** eine Aufgabe anlegen.
4. Eine Überschrift und optional Unterpunkte eingeben (ein Unterpunkt pro Zeile).
5. Bei Bedarf Bilder oder Videos auswählen.
6. Speichern und weitere Aufgaben hinzufügen.

Beispiel:

```text
GYM
├── Oberkörper
│   ├── Bankdrücken
│   ├── Rudern
│   └── Schulterdrücken
├── Unterkörper
│   ├── Beinpresse
│   └── Beinbeuger
└── Dehnen
    └── Beweglichkeitsübungen
```

Der Ablauf wiederholt sich automatisch:

```text
Oberkörper → Unterkörper → Dehnen → Oberkörper → ...
```

### 2. Aufgaben abarbeiten

Unter **Start** den gewünschten Zyklus auswählen. Die aktuelle Aufgabe und ihre Unterpunkte werden angezeigt.

- Unterpunkte einzeln abhaken oder wieder freigeben.
- Über **Erledigt & weiter** bzw. durch Tippen auf die Aufgabenüberschrift zur nächsten Aufgabe wechseln.
- Über **Vollbild** in den Fokusmodus wechseln.
- Den Fokusmodus über den Beenden-Button oder die Android-Zurück-Funktion verlassen.
- Mit der Rückgängig-Funktion die letzte Fortschrittsaktion des Zyklus wiederherstellen, sofern sie noch rückgängig gemacht werden kann.

In der App wird die nächste Aufgabe bewusst manuell gestartet; im Widget kann nach dem letzten Unterpunkt automatisch gewechselt werden. Bei einem neuen Durchlauf beginnt die Checkliste erneut.

### 3. Homescreen-Widget hinzufügen

1. Eine freie Stelle auf dem Android-Startbildschirm lange drücken.
2. **Widgets** öffnen und das Widget von TaskCycle (ggf. unter dem installierten App-Namen) auswählen.
3. Das Widget auf den Startbildschirm ziehen.
4. Bei einer größeren Widget-Ansicht über das Menü den gewünschten Zyklus und das Design einstellen.
5. Das Widget bei Bedarf auf 2×2 verkleinern.

**Kompakte Widget-Ansicht:** Es werden der Zyklusname, die Aufgabenüberschrift und der erste offene Unterpunkt angezeigt. Ein Tipp auf eine beliebige Stelle hakt den angezeigten Unterpunkt ab. Ist kein offener Unterpunkt mehr vorhanden, wechselt das Widget zur nächsten Aufgabe; beim Abhaken des letzten offenen Punktes geschieht dieser Wechsel bereits automatisch.

**Größere Widget-Ansicht:** Zusätzliche Bedienelemente, Einstellungen und Rückgängig-Funktion sind verfügbar. Über den App-Button gelangt man zur normalen Startansicht des gewählten Zyklus.

Bilder und Videos werden bewusst nur innerhalb der App angezeigt. Zum Ändern der Widget-Einstellungen oder zur Nutzung von Rückgängig kann das kleine Widget vorübergehend vergrößert werden. Die tatsächlich verfügbare Größe sowie Textumbrüche und Kürzungen hängen vom verwendeten Launcher ab.

## Installation und Projektstart

### Voraussetzungen

- Android Studio mit Unterstützung für die im Projekt festgelegte Android-Gradle-Plugin-Version.
- Git.
- Passende Java-/Gradle-JDK-Version (in Android Studio vorzugsweise das kompatible mitgelieferte JDK nutzen).
- Android SDK entsprechend der in `app/build.gradle.kts` konfigurierten `compileSdk`-Version.
- Android-Gerät mit mindestens Android 7.0 (API 24) oder ein entsprechender Emulator.

Das Projekt verwendet den Gradle Wrapper. Eine separate systemweite Gradle-Installation ist daher normalerweise nicht notwendig.

### 1. Repository klonen

Im Terminal:

```bash
git clone https://github.com/C1wan/AndroidTaskApp.git
cd AndroidTaskApp
```

### 2. Projekt in Android Studio öffnen

1. Android Studio starten.
2. **Open** auswählen.
3. Den geklonten Projektordner **AndroidTaskApp** auswählen (nicht nur den Unterordner `app`).
4. Warten, bis die Gradle-Synchronisierung und die Indexierung abgeschlossen sind.
5. Falls Android Studio ein fehlendes SDK meldet, dieses über den SDK Manager installieren.
6. Die Run-Konfiguration `app` auswählen.

### 3. Emulator verwenden

1. In Android Studio den **Device Manager** öffnen.
2. Ein virtuelles Android-Gerät anlegen.
3. Ein passendes System-Image herunterladen.
4. Den Emulator auswählen und die App über **Run ▶** starten.

Bei begrenztem Arbeitsspeicher kann alternativ direkt auf einem physischen Android-Gerät entwickelt werden.

### 4. Auf einem echten Android-Gerät starten

1. In den Handy-Einstellungen unter **Telefoninfo → Softwareinformationen** siebenmal auf die Buildnummer tippen, um die Entwickleroptionen zu aktivieren (Menüpfad bei Samsung).
2. In den Entwickleroptionen **USB-Debugging** einschalten.
3. Das Handy über ein Daten-USB-Kabel an den Computer anschließen.
4. Die USB-Debugging-Abfrage auf dem Handy bestätigen.
5. In Android Studio das Handy auswählen und **Run ▶** drücken.

Android Studio baut die App und installiert sie auf dem gewählten Gerät. Bei einer kompatiblen Aktualisierung mit derselben Application-ID und Signatur bleibt die Installation einschließlich ihrer Daten erhalten. Nach Abschluss der Entwicklung kann USB-Debugging wieder deaktiviert werden.

### 5. Alternativ per Terminal bauen

Unter Linux/macOS, vom Projekt-Hauptordner aus:

```bash
./gradlew :app:assembleDebug
```

Falls die Ausführungsberechtigung fehlt:

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

Die Debug-APK befindet sich beim üblichen Build-Aufbau anschließend unter:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Bei angeschlossenem und autorisiertem Android-Gerät kann sie auch direkt installiert werden:

```bash
./gradlew :app:installDebug
```

Unter Windows wird statt `./gradlew` die Datei `gradlew.bat` verwendet.

## Technologien

| Technologie | Einsatz |
| --- | --- |
| Kotlin | Native Android-Entwicklung und Anwendungslogik |
| Jetpack Compose | Deklarative Benutzeroberfläche |
| Material 3 | UI-Komponenten, Farben, Typografie und Design |
| Room / SQLite | Lokale relationale Datenbank |
| ViewModel | UI-Zustand und Vermittlung zwischen Oberfläche und Datenebene |
| Coroutines / Flow | Asynchrone Verarbeitung und reaktive Datenaktualisierung |
| AndroidX Glance | Android-Homescreen-Widgets |
| Coil | Laden und Darstellen von Bildern |
| Media3 / ExoPlayer | Abspielen von Videos |
| Reorderable | Drag-and-drop-Sortierung |
| SharedPreferences | Kleine dauerhaft gespeicherte Einstellungen |
| KSP | Codegenerierung, insbesondere für Room |
| Gradle / Kotlin DSL | Build-System und Abhängigkeitsverwaltung |

Die konkreten Bibliotheksversionen befinden sich in `gradle/libs.versions.toml`, die Build- und SDK-Konfiguration in `app/build.gradle.kts`.

## Projektstruktur

Vereinfachte Übersicht (Testdateien und generierte Dateien teilweise ausgelassen):

```text
AndroidTaskApp/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/myapplication/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── TaskDatabase.kt
│       │   │   │   │   ├── TaskEntity.kt
│       │   │   │   │   ├── CycleEntity.kt
│       │   │   │   │   ├── TaskMediaEntity.kt
│       │   │   │   │   ├── CycleWithTasks.kt
│       │   │   │   │   ├── TaskDao.kt
│       │   │   │   │   ├── CycleDao.kt
│       │   │   │   │   ├── TaskMediaDao.kt
│       │   │   │   │   └── Checklist.kt
│       │   │   │   └── repository/
│       │   │   │       ├── TaskRepository.kt
│       │   │   │       ├── TaskMediaRepository.kt
│       │   │   │       └── BackupRepository.kt
│       │   │   ├── ui/
│       │   │   │   ├── screens/
│       │   │   │   ├── components/
│       │   │   │   ├── navigation/
│       │   │   │   ├── theme/
│       │   │   │   └── viewmodel/
│       │   │   │       └── TaskViewModel.kt
│       │   │   └── widget/
│       │   │       ├── TaskCycleWidget.kt
│       │   │       └── TaskCycleWidgetReceiver.kt
│       │   └── res/
│       │       ├── drawable/
│       │       ├── mipmap/
│       │       ├── values/
│       │       └── xml/
│       └── androidTest/
│           └── java/com/example/myapplication/
│               └── TaskCycleProgressTest.kt
├── gradle/
│   ├── wrapper/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── .gitignore
└── README.md
```

### Wichtige Projektbereiche

- **data/local:** Datenbanktabellen, DAOs, Beziehungen und Datenbankmigrationen.
- **data/repository:** Geschäftslogik, Aufgabenwechsel, Sortierung, Medienverwaltung sowie Backup-Export und -Import.
- **ui/screens:** Startseite, Zyklenverwaltung, Fokusmodus und Einstellungen.
- **ui/components:** Wiederverwendbare Oberflächenkomponenten, z. B. Checklisten und Medienansichten.
- **ui/viewmodel:** Reaktiver Zustand der Oberfläche und Aufrufe der Repository-Funktionen.
- **ui/navigation:** Wechsel zwischen App-Ansichten und Fokusmodus.
- **widget:** Homescreen-Widget, seine Aktionen, Darstellung und Aktualisierung.
- **res/xml:** Unter anderem die Widget-Provider-Konfiguration für Standardgröße und Größenänderungen.

## Architektur

Die App verwendet eine MVVM-orientierte Architektur mit Repository- und Datenbankschicht.

```text
Compose UI / Screens
        ↕
    TaskViewModel
        ↕
    Repositories  ←  Glance-Widget-Aktionen
        ↕
      Room / DAOs
        ↕
       SQLite

Medien → app-interner Dateispeicher
Einstellungen → SharedPreferences / Widget-Zustand
```

Die Datenbank ist die gemeinsame Grundlage für den Aufgabenfortschritt in App und Widgets. Flows liefern Änderungen an die Oberfläche; nach relevanten Aktionen werden die Widgets aktualisiert. Transaktionen und eine Aktionsversion helfen, konsistente Zustände zu erhalten und veraltete Widget-Klicks nicht mehrfach auszuführen.

## Datenspeicherung und Backups

TaskCycle speichert die Nutzerdaten lokal. Für die aktuellen Grundfunktionen ist kein Benutzerkonto oder Cloud-Backend erforderlich.

| Daten | Speicherort bzw. Format |
| --- | --- |
| Zyklen, Aufgaben, Texte, Reihenfolge, Checklisten | SQLite-Datenbank `task_database` |
| Bilder und Videos | App-interner Ordner `files/media/` |
| Verweise auf Mediendateien | Room-Tabelle `task_media` |
| App-Design, gewählter Zyklus, Fokusmodus | SharedPreferences `taskcycle_settings` |
| Widget-Design und -Zyklus | Individueller Glance-Widget-Zustand |
| Exportierte Sicherungen | Vom Nutzer ausgewählte ZIP-Datei |

Der interne Datenordner liegt typischerweise unter `/data/user/0/com.example.myapplication/`. Die Datenbank befindet sich dort unter `databases/task_database`. Diese Dateien sind im normalen Dateimanager nicht direkt zugänglich.

Für die Entwicklung kann die Datenbank eines laufenden Debug-Builds auf einem unterstützten Gerät über den **App Inspection → Database Inspector** in Android Studio eingesehen werden.

### Backup erstellen und wiederherstellen

1. **Einstellungen → Datensicherung → Backup exportieren** wählen.
2. Die ZIP-Datei außerhalb des privaten App-Speichers ablegen, z. B. in Downloads.
3. Die ZIP bei einem Gerätewechsel auf das neue Gerät übertragen.
4. TaskCycle installieren und **Backup importieren** auswählen.

Das Backup besteht aus einer JSON-Datei (`manifest.json`) und den zugehörigen Medien im Ordner `media/`. Es enthält unter anderem die Zyklen, Aufgaben, Reihenfolge, aktuellen Fortschritt und ausgewählte App-Einstellungen.

Der Import fügt die gesicherten Zyklen hinzu, statt vorhandene Zyklen zu überschreiben. Wiederholte Importe können deshalb Duplikate erzeugen. Einzelne Widget-Einstellungen und der Rückgängig-Verlauf sind nicht Bestandteil des Backups; Widgets müssen auf dem neuen Gerät neu eingerichtet werden.

**Wichtig:**

- Der ZIP-Export ist nicht verschlüsselt. Private Backups sicher aufbewahren und nicht ins öffentliche GitHub-Repository hochladen.
- Automatische geräteübergreifende Cloud-Synchronisierung ist bisher keine implementierte App-Funktion. Für den Gerätewechsel den manuellen Export und Import verwenden.
- Die aktuelle Room-Datenbank hat Schema-Version 5 mit Migrationen für ältere unterstützte Versionen.
- Ein kompatibles App-Update erhält normalerweise die lokalen Daten. Die Deinstallation, das Löschen der App-Daten oder inkompatible Datenbank-Downgrades können hingegen zu Datenverlust oder Startproblemen führen.
- Vor Änderungen am Datenbankschema stets ein Backup exportieren und eine passende Migration mit Tests hinzufügen. Keine destruktive Migration als Schnelllösung verwenden.

## Tests und Entwicklung

### Tests ausführen

```bash
# Lokale JVM-Tests
./gradlew :app:testDebugUnitTest

# Android-Tests auf einem verbundenen Gerät oder Emulator
./gradlew :app:connectedDebugAndroidTest

# Statische Android-Codeprüfung
./gradlew :app:lintDebug
```

Die Testklasse `TaskCycleProgressTest` prüft mit einer separaten In-Memory-Room-Datenbank unter anderem:

- Automatischen Aufgabenwechsel nach dem letzten Widget-Unterpunkt.
- Wiederherstellung des letzten Checklistenstands per Rückgängig.
- Manuelle Aufgabenwechsel in der App.
- Speichern der Zyklusreihenfolge und Ablehnung veralteter Aktionen.

### Manueller Funktionstest

- Zwei Zyklen mit unterschiedlichen Aufgaben anlegen und umsortieren.
- Unterpunkte in App und Widget abhaken, App neu starten und Fortschritt kontrollieren.
- Den letzten Unterpunkt im Widget abschließen und den Aufgabenwechsel prüfen.
- Den Fokusmodus starten, App schließen und erneut öffnen.
- Bilder und Videos nach einem Neustart öffnen.
- Widgets in mehreren Größen mit verschiedenen Zyklen testen.
- Ein Backup exportieren und auf einer separaten Testinstallation importieren.

### Änderungen mit Git speichern

```bash
git status
git add .
git commit -m "Update TaskCycle"
git push origin main
```

Vor dem Commit prüfen, dass keine privaten Nutzer-Backups, lokalen SDK-Pfade (`local.properties`), Schlüsseldateien, Zugangsdaten oder generierten Build-Verzeichnisse hinzugefügt werden. Den Gradle Wrapper dagegen versionieren.

## Roadmap

Ideen für die Weiterentwicklung (noch nicht als fertige Funktionen vorgesehen):

### Priorität 1 – Stabilität und Bedienung

- [ ] Datenbankmigrationen systematisch testen und exportierte Room-Schemas versionieren.
- [ ] Automatisierte Builds und Tests über GitHub Actions einrichten.
- [ ] Widget-Konfigurationsdialog beim Hinzufügen eines Widgets anbieten.
- [ ] Zyklen und Aufgaben duplizieren können.
- [ ] Mehrstufiges Rückgängig und Wiederholen ermöglichen.
- [ ] Barrierefreiheit verbessern: ausreichende Kontraste, TalkBack-Beschriftungen und größere Schriftgrößen testen, auch in kleinen Widgets.
- [ ] Screenshots und eine kurze Bedienungsanleitung zum Repository hinzufügen.

### Priorität 2 – Erweiterte Routinen

- [ ] Trainingsaufgaben mit Satzanzahl, Wiederholungen und Gewicht erweitern.
- [ ] Zeitgesteuerte Übungen und Pausentimer anbieten.
- [ ] Optional Erinnerungen pro Zyklus bzw. Zeitplan einrichten.
- [ ] Verlauf, abgeschlossene Zyklen und Statistiken speichern.
- [ ] Individuelle Farben, Symbole und Vorlagen für Zyklen anbieten.
- [ ] Unterpunkte als eigenständige Datenbankeinträge modellieren, wenn sie zusätzliche Eigenschaften erhalten sollen.

### Priorität 3 – Datensicherheit und Synchronisierung

- [ ] Verschlüsselte Backups als Option anbieten.
- [ ] Regelmäßige, optionale Backups in einen vom Nutzer gewählten Speicherort ermöglichen.
- [ ] Import-Vorschau, Auswahl einzelner Zyklen und Erkennung von Duplikaten ergänzen.
- [ ] Optional geräteübergreifende Synchronisierung mit Benutzerkonten, Offline-Unterstützung und Konfliktbehandlung implementieren.

### Technische Weiterentwicklung

- [ ] Große Screens wie `TaskScreen.kt` weiter in kleinere Compose-Komponenten aufteilen.
- [ ] Zustand und Einstellungen schrittweise vereinheitlichen, z. B. mit DataStore.
- [ ] Abhängigkeiten über Dependency Injection (z. B. Hilt) verwalten, wenn die App weiter wächst.
- [ ] Medienverwaltung durch Vorschau-Thumbnails, Größenlimits und Speicherplatzübersicht verbessern.
- [ ] Vor einer öffentlichen Veröffentlichung eine eigene eindeutige Application-ID, App-Icon, Release-Signatur und Release-Prozess festlegen; eine neue Application-ID benötigt für bestehende Nutzer einen geplanten Datentransfer.

## Lizenz

Für dieses Projekt ist hier noch keine Lizenz festgelegt. Eine konkrete Open-Source-Lizenz sollte erst nach Entscheidung des Projektinhabers in einer `LICENSE`-Datei dokumentiert werden.

---

**Repository:** [C1wan/AndroidTaskApp](https://github.com/C1wan/AndroidTaskApp)
