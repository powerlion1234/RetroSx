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

# 6) Befehlskanal Java -> Engine (zuverlässiger als simulierte Tasten)
emu = pp / "UI/EmuScreen.cpp"
patch(emu, "void EmuScreen::update() {\n\tusing namespace UI;\n\n\t// This is where views are recreated.\n\tUIScreen::update();\n",
 "#include <atomic>\nstd::atomic<int> g_retrosxCommand{0};\n\n"
 "void EmuScreen::update() {\n\tusing namespace UI;\n\n\t// This is where views are recreated.\n\tUIScreen::update();\n\n"
 "\t{ // RetroSx: Befehle aus der Sidebar\n"
 "\t\tint retroCmd = g_retrosxCommand.exchange(0);\n"
 "\t\tif (retroCmd == 1) ProcessVKey(VIRTKEY_PAUSE);\n"
 "\t\telse if (retroCmd == 2) ProcessVKey(VIRTKEY_SAVE_STATE);\n"
 "\t\telse if (retroCmd == 3) ProcessVKey(VIRTKEY_LOAD_STATE);\n"
 "\t\telse if (retroCmd == 4) ProcessVKey(VIRTKEY_SCREENSHOT);\n"
 "\t\telse if (retroCmd == 5) ProcessVKey(VIRTKEY_SPEED_TOGGLE);\n"
 "\t\telse if (retroCmd == 6) sendMessage(UIMessage::SHOW_SETTINGS, \"\");\n"
 "\t\telse if (retroCmd == 7) sendMessage(UIMessage::SHOW_DISPLAY_LAYOUT_EDITOR, \"\");\n"
 "\t}\n",
 marker="g_retrosxCommand.exchange(0)")

jni = pp / "android/jni/app-android.cpp"
patch(jni, 'extern "C" void JNICALL Java_org_ppsspp_ppsspp_NativeApp_sendMessageFromJava(',
 'extern std::atomic<int> g_retrosxCommand;\n\nextern "C" void JNICALL Java_org_ppsspp_ppsspp_NativeApp_sendMessageFromJava(',
 marker="extern std::atomic<int> g_retrosxCommand;")
patch(jni, '\t} else {\n\t\tERROR_LOG(Log::System, "Got unexpected message from Java, ignoring: %s / %s", msg.c_str(), prm.c_str());',
 '\t} else if (msg == "retrosx_cmd") {\n\t\tg_retrosxCommand = (int)parseLong(prm);\n'
 '\t} else {\n\t\tERROR_LOG(Log::System, "Got unexpected message from Java, ignoring: %s / %s", msg.c_str(), prm.c_str());',
 marker='msg == "retrosx_cmd"')

# 7) Touch-Tasten im RetroSx-Türkis (ABGR: 0xD0F235 = #35F2D0)
gp = pp / "UI/GamepadEmu.cpp"
patch(gp, "return g_Config.iTouchButtonStyle != 0 ? 0xFFFFFF : 0xc0b080;",
 "return g_Config.iTouchButtonStyle != 0 ? 0xD0F235 : 0xc0b080;")

# 4) Theme-Datei in die Assets
dst = main / "assets/themes"
dst.mkdir(parents=True, exist_ok=True)
shutil.copy(root / "scripts/overlay-assets/retrosx.ini", dst / "retrosx.ini")
print("Theme kopiert.")
