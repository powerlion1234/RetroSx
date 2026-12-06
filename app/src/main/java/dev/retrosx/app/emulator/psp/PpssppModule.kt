package dev.retrosx.app.emulator.psp

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import dev.retrosx.app.emulator.*

/**
 * PSP-Engine: PPSSPP (GPL-2.0-or-later), in RetroSx eingebaut.
 * Die Engine läuft in der mitgelieferten PpssppActivity innerhalb der RetroSx-App.
 */
class PpssppModule(private val context: Context) : EmulatorModule {
    override val console = Console.PSP
    override val displayName = "PPSSPP (integriert)"
    override val embedded = true

    override suspend fun isAvailable(): Boolean = try {
        Class.forName("org.ppsspp.ppsspp.PpssppActivity")
        true
    } catch (e: ClassNotFoundException) {
        false
    }

    override suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult {
        if (!isAvailable()) return LaunchResult.NotReady("Die PPSSPP-Engine ist in diesem Build nicht enthalten.")
        return try {
            val intent = Intent(Intent.ACTION_VIEW)
                .setComponent(ComponentName(context.packageName, "org.ppsspp.ppsspp.PpssppActivity"))
                .setDataAndType(Uri.parse(game.uri), "application/octet-stream")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(intent)
            LaunchResult.Started
        } catch (e: Exception) {
            LaunchResult.Failed("Start fehlgeschlagen: ${e.message ?: e.javaClass.simpleName}")
        }
    }
}
