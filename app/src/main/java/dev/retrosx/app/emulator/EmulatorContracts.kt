package dev.retrosx.app.emulator

import dev.retrosx.app.sidebar.SidebarAction

enum class Console(val label: String) { PSP("PSP"), PS2("PS2") }

data class GameEntry(
    val id: String,
    val title: String,
    val uri: String,
    val console: Console,
    val coverUri: String? = null,
    val favorite: Boolean = false,
    val lastPlayed: Long = 0L,
    val playCount: Int = 0,
    val playTimeMs: Long = 0L
)

interface EmulatorModule {
    val console: Console
    val displayName: String

    /** true = Engine läuft in der RetroSx-Spielansicht; false = externe Emulator-App. */
    val embedded: Boolean get() = false

    /** Sidebar-Aktionen, die dieses Modul wirklich unterstützt. */
    val capabilities: Set<SidebarAction> get() = emptySet()

    suspend fun isAvailable(): Boolean
    suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult
}

interface EmulatorHost {
    fun requestImmersiveMode()
    fun onEngineMessage(message: String)
}

sealed interface LaunchResult {
    data object Started : LaunchResult
    data class NotReady(val reason: String) : LaunchResult
    data class Failed(val reason: String) : LaunchResult
}
