package dev.retrosx.app.emulator.psp

import dev.retrosx.app.emulator.*

/**
 * Integration seam for upstream PPSSPP.
 *
 * This is intentionally unavailable until the upstream Android/native frontend,
 * rendering surface, input, lifecycle, and GPL source-distribution obligations
 * have been integrated and tested.
 */
class PpssppModule : EmulatorModule {
    override val console = Console.PSP
    override val displayName = "PPSSPP"

    override suspend fun isAvailable(): Boolean = false

    override suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult =
        LaunchResult.NotReady("PPSSPP-Engine ist in diesem Build noch nicht eingebunden.")
}
