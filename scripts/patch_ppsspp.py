#!/usr/bin/env python3
"""Passt die geladenen PPSSPP-Quellen für RetroSx an (idempotent)."""
import pathlib, shutil, sys

root = pathlib.Path(__file__).resolve().parent.parent
pp = root / "ppsspp"
main = root / "app/src/main"

def patch(path, old, new, expect=None, marker=None):
    s = path.read_text()
    marker = marker or new
    if marker in s:
        print(f"schon gepatcht: {path.name}")
        return
    n = s.count(old)
    if n == 0 or (expect is not None and n != expect):
        sys.exit(f"FEHLER: {path.name}: '{old[:50]}' kommt {n}x vor (erwartet {expect})")
    path.write_text(s.replace(old, new))
    print(f"gepatcht: {path.name} ({n}x)")

# 1) Overlay in die Spielansicht einhängen (nach setContentView der Surface)
act = main / "java/org/ppsspp/ppsspp/PpssppActivity.java"
hook = "dev.retrosx.app.overlay.GameOverlay.attach(this);"
for v in ("mGLSurfaceView", "mSurfaceView"):
    old = f"setContentView({v});"
    patch(act, old, old + "\n\t\t\t" + hook, marker=f"setContentView({v});\n\t\t\t{hook}")

# 2) Standard-Tasten für Quick Save / Quick Load / Screenshot (F2 / F4 / F10)
km = pp / "Core/KeyMapDefaults.cpp"
old = "{VIRTKEY_PAUSE       , NKCODE_ESCAPE},"
new = old + "\n\t{VIRTKEY_SAVE_STATE, NKCODE_F2},\n\t{VIRTKEY_LOAD_STATE, NKCODE_F4},\n\t{VIRTKEY_SCREENSHOT, NKCODE_F10},"
patch(km, old, new, marker="{VIRTKEY_SAVE_STATE, NKCODE_F2}")

# 3) Schärfere Standard-Auflösung und RetroSx-Theme als Standard
cfg = pp / "Core/Config.cpp"
patch(cfg, "int scale = longestDisplaySide >= 1000 ? 2 : 1;",
      "int scale = longestDisplaySide >= 1000 ? 3 : 2;")
patch(cfg, 'ConfigSetting("ThemeName", SETTING(g_Config, sThemeName), "Default"',
      'ConfigSetting("ThemeName", SETTING(g_Config, sThemeName), "RetroSx"')

# 5) "Zurück zum Menü" / Spielende: RetroSx schließen die Engine-Ansicht und zeigen die eigene Bibliothek
emu = pp / "UI/EmuScreen.cpp"
old = "screenManager()->switchScreen(new MainScreen());"
patch(emu, old, old + " System_ExitApp();", marker=old + " System_ExitApp();")

# 4) Theme-Datei in die Assets
dst = main / "assets/themes"
dst.mkdir(parents=True, exist_ok=True)
shutil.copy(root / "scripts/overlay-assets/retrosx.ini", dst / "retrosx.ini")
print("Theme kopiert.")
