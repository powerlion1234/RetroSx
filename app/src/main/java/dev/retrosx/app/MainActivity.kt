package dev.retrosx.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import dev.retrosx.app.data.AppState
import dev.retrosx.app.emulator.*
import dev.retrosx.app.emulator.psp.PpssppModule
import dev.retrosx.app.emulator.ps2.Ps2Module
import dev.retrosx.app.ui.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state = remember { AppState(applicationContext) }
            RetroSxTheme(Accents[state.accent.coerceIn(0, Accents.lastIndex)].second) {
                RetroSxApp(state)
            }
        }
    }
}

private enum class Tab(val label: String) {
    LIBRARY("Bibliothek"), FAVORITES("Favoriten"), STATS("Statistik"), SETTINGS("Einstellungen")
}

@Composable
private fun RetroSxApp(state: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.LIBRARY) }
    var selected by remember { mutableStateOf<GameEntry?>(null) }
    var message by remember { mutableStateOf<Pair<String, ExternalEmulatorModule?>?>(null) }
    var showImport by remember { mutableStateOf(false) }
    var importConsole by remember { mutableStateOf(Console.PSP) }
    var sessionDemo by remember { mutableStateOf(false) }

    val modules: Map<Console, EmulatorModule> = remember {
        mapOf(Console.PSP to PpssppModule(ctx), Console.PS2 to Ps2Module(ctx))
    }

    // Spielzeit zählen, wenn man aus einer externen Emulator-App zurückkehrt
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) state.endSession() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val n = state.importFiles(uris, importConsole)
            Toast.makeText(ctx, "$n von ${uris.size} Spielen hinzugefügt", Toast.LENGTH_SHORT).show()
        }
    }

    if (sessionDemo) {
        SessionScreen(state, null, null) { sessionDemo = false }
        return
    }

    val host = remember {
        object : EmulatorHost {
            override fun requestImmersiveMode() {}
            override fun onEngineMessage(message: String) {
                Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun play(g: GameEntry) {
        val m = modules.getValue(g.console)
        scope.launch {
            state.beginSession(g.id)
            when (val r = m.launch(g, host)) {
                LaunchResult.Started -> {}
                is LaunchResult.NotReady -> { state.cancelSession(); message = r.reason to (m as? ExternalEmulatorModule) }
                is LaunchResult.Failed -> { state.cancelSession(); message = r.reason to null }
            }
        }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                Tab.values().forEach { t ->
                    NavigationBarItem(
                        selected = tab == t, onClick = { tab = t },
                        icon = {
                            Icon(when (t) {
                                Tab.LIBRARY -> Icons.Default.Gamepad
                                Tab.FAVORITES -> Icons.Default.Star
                                Tab.STATS -> Icons.Default.BarChart
                                Tab.SETTINGS -> Icons.Default.Settings
                            }, contentDescription = t.label)
                        },
                        label = { Text(t.label, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab == Tab.LIBRARY) FloatingActionButton(
                onClick = { showImport = true },
                containerColor = MaterialTheme.colorScheme.primary, contentColor = Bg
            ) { Icon(Icons.Default.Add, contentDescription = "Spiel hinzufügen") }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.LIBRARY -> LibraryScreen(state, false, { selected = it }, { showImport = true })
                Tab.FAVORITES -> LibraryScreen(state, true, { selected = it }, { showImport = true })
                Tab.STATS -> StatsScreen(state)
                Tab.SETTINGS -> SettingsScreen(state, modules) { sessionDemo = true }
            }
        }
    }

    if (showImport) {
        AlertDialog(
            onDismissRequest = { showImport = false },
            title = { Text("Spiele importieren") },
            text = {
                Column {
                    Text("Für welche Konsole sind die Dateien?")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Console.values().forEach { c ->
                            FilterChip(selected = importConsole == c, onClick = { importConsole = c }, label = { Text(c.label) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Nutze nur Spiele, die du rechtmäßig besitzt. Ganze Ordner kannst du in den Einstellungen einlesen.", color = Muted)
                }
            },
            confirmButton = {
                TextButton(onClick = { showImport = false; picker.launch(arrayOf("*/*")) }) { Text("Dateien wählen") }
            },
            dismissButton = { TextButton(onClick = { showImport = false }) { Text("Abbrechen") } }
        )
    }

    selected?.let { sel ->
        // aktuelle Version aus der Liste (Favorit/Statistik können sich ändern)
        val g = state.games.firstOrNull { it.id == sel.id }
        if (g == null) selected = null else AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(g.title) },
            text = {
                Column {
                    Text("Konsole: ${g.console.label}")
                    Text("Starts: ${g.playCount}")
                    Text("Spielzeit: ${formatDuration(g.playTimeMs)}")
                    Text("Zuletzt gespielt: ${lastPlayedText(g.lastPlayed)}")
                    Spacer(Modifier.height(8.dp))
                    Row {
                        TextButton(onClick = { state.toggleFavorite(g.id) }) {
                            Text(if (g.favorite) "Aus Favoriten" else "Zu Favoriten")
                        }
                        TextButton(onClick = { state.remove(g.id); selected = null }) { Text("Entfernen") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selected = null; play(g) }) { Text("Spielen") } },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Schließen") } }
        )
    }

    message?.let { (text, mod) ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Spiel kann nicht starten") },
            text = { Text(text) },
            confirmButton = {
                if (mod != null) TextButton(onClick = { runCatching { ctx.startActivity(mod.storeIntent()) }; message = null }) { Text("Installieren") }
                else TextButton(onClick = { message = null }) { Text("OK") }
            },
            dismissButton = { if (mod != null) TextButton(onClick = { message = null }) { Text("Schließen") } }
        )
    }
}
