package dev.retrosx.app.emulator

/**
 * Stable app-side contract. Implementations must be backed by a real emulator engine
 * before exposing launch controls in the production UI.
 */
enum class Console { PSP, PS2 }

data class GameEntry(
    val id: String,
    val title: String,
    val uri: String,
    val console: Console,
    val coverUri: String? = null
)

interface EmulatorModule {
    val console: Console
    val displayName: String
    suspend fun isAvailable(): Boolean
    suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult
}

interface EmulatorHost {
    /** Surface/lifecycle bridge supplied by the Android UI layer. */
    fun requestImmersiveMode()
    fun onEngineMessage(message: String)
}

sealed interface LaunchResult {
    data object Started : LaunchResult
    data class NotReady(val reason: String) : LaunchResult
    data class Failed(val reason: String) : LaunchResult
}
