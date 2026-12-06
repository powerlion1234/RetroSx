# RetroSx

Android-Emulator-Hub für PSP und PS2 mit dunklem Neon-Design.

## Projektstatus

Version 0.3: **PSP läuft direkt in RetroSx** (PPSSPP v1.20.4 als Engine eingebaut, GPL-2.0-or-later).

Enthalten:
- Bibliothek (Import, Ordner einlesen, Suche, Filter, Favoriten, Zuletzt gespielt), Statistik, Einstellungen
- PSP-Spiele starten in der integrierten PPSSPP-Engine (eigene PPSSPP-Oberfläche mit Touch-Steuerung, Einstellungen, Savestates)
- PS2: noch ohne Engine, startet experimentell in einer installierten PS2-Emulator-App
- RetroSx-Sidebar über dem laufenden Spiel (Menü, Quick Save/Load, Screenshot, Turbo, Beenden)
- RetroSx-Neon-Theme für die PPSSPP-Menüs, schärfere Standard-Auflösung (`scripts/patch_ppsspp.py`)

## Bauen

Die PPSSPP-Quellen liegen nicht im Repo. Der Build lädt sie (`scripts/prepare_ppsspp.sh`) und kompiliert die native Engine mit dem NDK. GitHub Actions macht das automatisch (ca. 20–40 Minuten):

Actions → „Android CI“ → Artifact `RetroSx-apk`.

Lokal: JDK 17, Android SDK 36, NDK 29.0.14206865, Gradle 8.9:

```bash
./scripts/prepare_ppsspp.sh
gradle :app:assembleNormalRelease
```

Die Release-APK ist mit dem öffentlichen PPSSPP-Debug-Schlüssel signiert (nur zum Testen). Für eine Veröffentlichung eigenen Schlüssel einrichten.

## Lizenz

RetroSx enthält PPSSPP und steht daher unter **GPL-2.0-or-later** (siehe `LICENSE`). Quelltext: dieses Repository plus https://github.com/hrydgard/ppsspp (Tag v1.20.4). PS2-BIOS wird nicht mitgeliefert; PSP braucht keins. Nutze nur Spiele, die du rechtmäßig besitzt.

## Repository

Zielrepository: https://github.com/powerlion1234/RetroSx
