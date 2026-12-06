package dev.retrosx.app.emulator.ps2

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import dev.retrosx.app.emulator.*

/**
 * PS2 über eine installierte PS2-Emulator-App (NetherSX2/AetherSX2-Paketname).
 * Experimentell: Der Startweg hängt von der installierten Version ab.
 */
class Ps2Module(context: Context) : ExternalEmulatorModule(context) {
    override val console = Console.PS2
    override val displayName = "PS2-Emulator"
    override val packages = listOf("xyz.aethersx2.android")

    override fun buildIntent(pkg: String, game: GameEntry): Intent =
        Intent(Intent.ACTION_MAIN)
            .setComponent(ComponentName(pkg, "xyz.aethersx2.android.EmulationActivity"))
            .setData(Uri.parse(game.uri))
            .putExtra("bootPath", game.uri)
}
