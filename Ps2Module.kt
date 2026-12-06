package dev.retrosx.app.emulator.ps2

import dev.retrosx.app.emulator.*

/** Placeholder until a maintained, Android-compatible and redistributable engine is selected. */
class Ps2Module : EmulatorModule {
    override val console = Console.PS2
    override val displayName = "PS2"

    override suspend fun isAvailable(): Boolean = false

    override suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult =
        LaunchResult.NotReady("Für PS2 wurde noch keine Engine ausgewählt oder integriert.")
}
