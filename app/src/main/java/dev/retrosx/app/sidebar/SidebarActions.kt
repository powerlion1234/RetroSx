package dev.retrosx.app.sidebar

/** Commands are routed to the active emulator adapter; unsupported commands stay disabled. */
enum class SidebarAction(val label: String) {
    QUICK_SAVE("Quick Save"), QUICK_LOAD("Quick Load"), SCREENSHOT("Screenshot"),
    FPS_OVERLAY("FPS-Anzeige"), CONTROLLER_SETTINGS("Touch-Controller"),
    GAME_SETTINGS("Spiel-Einstellungen"), FAST_FORWARD("Vorspulen"), EXIT_GAME("Beenden")
}
