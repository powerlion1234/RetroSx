# RetroSx

Android-Emulator-Hub für PSP und PS2 mit dunklem Neon-Design.

## Projektstatus

Dies ist ein **frühes App-Grundgerüst**, keine fertige Emulator-App.

Enthalten:
- Kotlin + Jetpack Compose Android-App
- erste RetroSx-Bibliotheksoberfläche
- getrennte PSP- und PS2-Modulverträge
- vorbereitete Sidebar-Aktionsliste
- GitHub Actions für Debug-Builds und tagbasierte Release-Builds

Noch nicht enthalten:
- PPSSPP-Engine und native Android-Frontend-Integration
- PS2-Engine
- echter Spieleimport und persistente Bibliotheksdatenbank
- BIOS-/Dateiprüfung, Savestates, Patches und Overlay-Steuerung

## Bauen

Voraussetzungen: JDK 17, Android SDK Platform 35, Android build-tools passend zum SDK und Gradle 8.9.

```bash
gradle :app:assembleDebug
```

Debug-APK: `app/build/outputs/apk/debug/app-debug.apk`

Ein Release-Build wird bei einem Git-Tag `v*` ausgelöst. Für eine veröffentlichte, signierte APK müssen anschließend sichere Signierdaten in GitHub Actions Secrets eingerichtet werden. Diese Vorlage signiert den Release-Build noch nicht mit einem privaten Release-Key.

## PPSSPP-Integration

Upstream: https://github.com/hrydgard/ppsspp

PPSSPP ist GPL-2.0-or-later. Vor Veröffentlichung müssen die Lizenztexte, Copyright-Hinweise und die jeweils erforderlichen korrespondierenden Quelltexte/Änderungen bereitgestellt werden. Nicht einfach den Quellcode kopieren und die Lizenzhinweise entfernen. Die Integration muss die native Android-Frontend-/NDK-/Rendering-/Input-/Lifecycle-Anbindung tatsächlich implementieren; diese Vorlage enthält nur den app-seitigen Adaptervertrag.

PPSSPP benötigt kein PSP-BIOS. PS2-Emulation benötigt üblicherweise ein rechtmäßig beschafftes BIOS, das nicht mit der App ausgeliefert wird.

## Repository

Zielrepository: https://github.com/powerlion1234/RetroSx
