package dev.retrosx.app.emulator

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

/** Startet ein Spiel in einer installierten Emulator-App (wie ein Frontend). */
abstract class ExternalEmulatorModule(protected val context: Context) : EmulatorModule {
    abstract val packages: List<String>
    protected abstract fun buildIntent(pkg: String, game: GameEntry): Intent

    fun installedPackage(): String? = packages.firstOrNull {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(it, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun storeIntent(): Intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=${packages.first()}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    override suspend fun isAvailable(): Boolean = installedPackage() != null

    override suspend fun launch(game: GameEntry, host: EmulatorHost): LaunchResult {
        val pkg = installedPackage()
            ?: return LaunchResult.NotReady("$displayName ist nicht installiert. Installiere die Emulator-App und versuche es erneut.")
        return try {
            val intent = buildIntent(pkg, game)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(intent)
            LaunchResult.Started
        } catch (e: Exception) {
            LaunchResult.Failed("Start in $displayName fehlgeschlagen: ${e.message ?: e.javaClass.simpleName}")
        }
    }
}
