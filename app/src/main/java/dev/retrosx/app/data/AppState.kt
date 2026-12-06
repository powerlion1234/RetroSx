package dev.retrosx.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.*
import androidx.documentfile.provider.DocumentFile
import dev.retrosx.app.emulator.Console
import dev.retrosx.app.emulator.GameEntry
import org.json.JSONArray
import org.json.JSONObject

val GAME_EXTENSIONS: Map<Console, Set<String>> = mapOf(
    Console.PSP to setOf("iso", "cso", "pbp"),
    Console.PS2 to setOf("iso", "bin", "chd", "cso", "gz", "mdf", "isz")
)

class AppState(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("retrosx", Context.MODE_PRIVATE)

    val games = mutableStateListOf<GameEntry>()

    var accent by mutableIntStateOf(prefs.getInt("accent", 0)); private set
    var profile by mutableIntStateOf(prefs.getInt("profile", 1)); private set
    var haptics by mutableStateOf(prefs.getBoolean("haptics", true)); private set
    var controlsAlpha by mutableFloatStateOf(prefs.getFloat("alpha", 0.6f)); private set
    var pspFolder by mutableStateOf(prefs.getString("pspFolder", null)); private set
    var ps2Folder by mutableStateOf(prefs.getString("ps2Folder", null)); private set
    var biosFolder by mutableStateOf(prefs.getString("biosFolder", null)); private set

    /** Laufende Spielsitzung in einer externen App: (Spiel-ID, Startzeit). */
    var pendingSession: Pair<String, Long>? = null

    init { load() }

    // ---------- Einstellungen ----------
    fun changeAccent(v: Int) { accent = v; prefs.edit().putInt("accent", v).apply() }
    fun changeProfile(v: Int) { profile = v; prefs.edit().putInt("profile", v).apply() }
    fun changeHaptics(v: Boolean) { haptics = v; prefs.edit().putBoolean("haptics", v).apply() }
    fun changeControlsAlpha(v: Float) { controlsAlpha = v; prefs.edit().putFloat("alpha", v).apply() }
    fun setFolder(kind: String, uri: Uri) {
        persist(uri)
        val s = uri.toString()
        when (kind) {
            "psp" -> { pspFolder = s; prefs.edit().putString("pspFolder", s).apply() }
            "ps2" -> { ps2Folder = s; prefs.edit().putString("ps2Folder", s).apply() }
            else -> { biosFolder = s; prefs.edit().putString("biosFolder", s).apply() }
        }
    }

    // ---------- Bibliothek ----------
    fun importFiles(uris: List<Uri>, console: Console): Int {
        var added = 0
        for (u in uris) {
            persist(u)
            val name = displayName(u) ?: continue
            if (addGame(u, name, console)) added++
        }
        return added
    }

    /** Liest einen Ordner (bis Tiefe 3). Rein lesend, kann im Hintergrund laufen. */
    fun scanTree(tree: Uri, console: Console): List<Pair<Uri, String>> {
        val root = DocumentFile.fromTreeUri(ctx, tree) ?: return emptyList()
        val exts = GAME_EXTENSIONS.getValue(console)
        val out = mutableListOf<Pair<Uri, String>>()
        fun walk(dir: DocumentFile, depth: Int) {
            for (f in dir.listFiles()) {
                if (f.isDirectory) { if (depth < 3) walk(f, depth + 1) }
                else {
                    val n = f.name ?: continue
                    if (n.substringAfterLast('.', "").lowercase() in exts) out += f.uri to n
                }
            }
        }
        walk(root, 0)
        return out
    }

    fun addScanned(found: List<Pair<Uri, String>>, console: Console): Int =
        found.count { (u, n) -> addGame(u, n, console) }

    fun biosStatus(): String {
        val s = biosFolder ?: return "Kein BIOS-Ordner gewählt"
        val dir = DocumentFile.fromTreeUri(ctx, Uri.parse(s)) ?: return "Ordner nicht lesbar"
        val files = try { dir.listFiles().filter { it.isFile } } catch (e: Exception) { return "Ordner nicht lesbar" }
        val bios = files.filter { (it.name ?: "").substringAfterLast('.', "").lowercase() in setOf("bin", "rom0", "rom1", "erom") }
        return if (bios.isEmpty()) "Keine BIOS-Dateien gefunden (erwartet z. B. .bin)"
        else "${bios.size} BIOS-Datei(en) gefunden: " + bios.take(3).joinToString { it.name ?: "?" }
    }

    fun toggleFavorite(id: String) = update(id) { it.copy(favorite = !it.favorite) }
    fun remove(id: String) { games.removeAll { it.id == id }; save() }
    fun clearLibrary() { games.clear(); save() }

    fun beginSession(id: String) {
        update(id) { it.copy(playCount = it.playCount + 1, lastPlayed = System.currentTimeMillis()) }
        pendingSession = id to System.currentTimeMillis()
    }

    fun cancelSession() { pendingSession = null }

    fun endSession() {
        val (id, start) = pendingSession ?: return
        pendingSession = null
        val d = System.currentTimeMillis() - start
        if (d > 5_000) update(id) { it.copy(playTimeMs = it.playTimeMs + d) }
    }

    // ---------- intern ----------
    private fun addGame(u: Uri, fileName: String, console: Console): Boolean {
        val key = u.toString()
        if (games.any { it.uri == key }) return false
        games += GameEntry(
            id = java.util.UUID.randomUUID().toString(),
            title = cleanTitle(fileName), uri = key, console = console
        )
        save()
        return true
    }

    private fun update(id: String, f: (GameEntry) -> GameEntry) {
        val i = games.indexOfFirst { it.id == id }
        if (i >= 0) { games[i] = f(games[i]); save() }
    }

    private fun cleanTitle(n: String) =
        n.substringBeforeLast('.').replace('_', ' ').replace(Regex("\\s*[\\[(].*?[\\])]"), "").trim().ifEmpty { n }

    private fun displayName(u: Uri): String? = try {
        ctx.contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    } catch (e: Exception) { null }

    private fun persist(u: Uri) {
        try {
            ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) { }
    }

    private fun save() {
        val arr = JSONArray()
        games.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("uri", it.uri)
                .put("console", it.console.name).put("fav", it.favorite).put("last", it.lastPlayed)
                .put("count", it.playCount).put("time", it.playTimeMs))
        }
        prefs.edit().putString("games", arr.toString()).apply()
    }

    private fun load() {
        try {
            val arr = JSONArray(prefs.getString("games", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                games += GameEntry(
                    o.getString("id"), o.getString("title"), o.getString("uri"),
                    Console.valueOf(o.getString("console")), null, o.optBoolean("fav"),
                    o.optLong("last"), o.optInt("count"), o.optLong("time")
                )
            }
        } catch (_: Exception) { }
    }
}
