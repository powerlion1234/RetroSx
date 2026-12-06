package dev.retrosx.app.sidebar

/** Commands are routed to the active emulator adapter; unsupported commands stay disabled. */
enum class SidebarAction {
    QUICK_SAVE, QUICK_LOAD, SCREENSHOT, FPS_OVERLAY,
    CONTROLLER_SETTINGS, GAME_SETTINGS, FAST_FORWARD, EXIT_GAME
}
