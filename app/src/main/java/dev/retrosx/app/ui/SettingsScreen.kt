package dev.retrosx.app.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.retrosx.app.data.AppState
import dev.retrosx.app.emulator.Console
import dev.retrosx.app.emulator.ExternalEmulatorModule
import dev.retrosx.app.emulator.EmulatorModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun SettingsScreen(
    state: AppState,
    modules: Map<Console, EmulatorModule>,
    onOpenSessionDemo: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary
    var biosText by remember { mutableStateOf("…") }
    var confirmClear by remember { mutableStateOf(false) }

    fun scan(uri: Uri, console: Console) {
        scope.launch {
            val found = withContext(Dispatchers.IO) { state.scanTree(uri, console) }
            val added = state.addScanned(found, console)
            Toast.makeText(ctx, "${found.size} Dateien gefunden, $added neu hinzugefügt", Toast.LENGTH_LONG).show()
        }
    }

    val pspPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) { state.setFolder("psp", u); scan(u, Console.PSP) }
    }
    val ps2Picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) { state.setFolder("ps2", u); scan(u, Console.PS2) }
    }
    val biosPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) state.setFolder("bios", u)
    }

    LaunchedEffect(state.biosFolder) {
        biosText = withContext(Dispatchers.IO) { state.biosStatus() }
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Text("EINSTELLUNGEN", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            Text("Dein Setup", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        }

        item { SectionLabel("Spiele-Ordner") }
        item {
            PanelCard {
                FolderRow("PSP-Ordner", state.pspFolder) { pspPicker.launch(null) }
                Divider(color = Bg, modifier = Modifier.padding(vertical = 10.dp))
                FolderRow("PS2-Ordner", state.ps2Folder) { ps2Picker.launch(null) }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(enabled = state.pspFolder != null,
                        onClick = { scan(Uri.parse(state.pspFolder), Console.PSP) }) { Text("PSP neu einlesen") }
                    OutlinedButton(enabled = state.ps2Folder != null,
                        onClick = { scan(Uri.parse(state.ps2Folder), Console.PS2) }) { Text("PS2 neu einlesen") }
                }
            }
        }

        item { SectionLabel("PS2-BIOS") }
        item {
            PanelCard {
                FolderRow("BIOS-Ordner", state.biosFolder) { biosPicker.launch(null) }
                Spacer(Modifier.height(6.dp))
                Text(biosText, color = Muted, fontSize = 12.sp)
                Text("Das BIOS wird nicht mitgeliefert. Nutze nur ein BIOS deiner eigenen Konsole.", color = Muted, fontSize = 11.sp)
            }
        }

        item { SectionLabel("Emulatoren") }
        item {
            PanelCard {
                modules.values.forEach { m ->
                    val ext = m as? ExternalEmulatorModule
                    val pkg = ext?.installedPackage()
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${m.console.label}: ${m.displayName}", fontWeight = FontWeight.Bold)
                            Text(if (m.embedded) "In RetroSx integriert" else if (pkg != null) "Installiert ($pkg)" else "Nicht installiert", color = Muted, fontSize = 12.sp)
                        }
                        if (!m.embedded && pkg == null && m is ExternalEmulatorModule) {
                            TextButton(onClick = { runCatching { ctx.startActivity(m.storeIntent()) } }) { Text("Installieren") }
                        }
                    }
                }
                Text("PSP läuft direkt in RetroSx (PPSSPP-Engine). PS2 startet noch in einer installierten Emulator-App.",
                    color = Muted, fontSize = 11.sp)
            }
        }

        item { SectionLabel("Design") }
        item {
            PanelCard {
                Text("Akzentfarbe", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Accents.forEachIndexed { i, (name, col) ->
                        Box(
                            Modifier.size(42.dp).clip(CircleShape).background(col)
                                .border(if (state.accent == i) 3.dp else 0.dp, Color.White, CircleShape)
                                .clickable { state.changeAccent(i) }
                        )
                    }
                }
            }
        }

        item { SectionLabel("Leistung & Steuerung") }
        item {
            PanelCard {
                Text("Leistungsprofil", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileNames.forEachIndexed { i, n ->
                        FilterChip(selected = state.profile == i, onClick = { state.changeProfile(i) }, label = { Text(n) })
                    }
                }
                Text("Wird an die Engine übergeben, sobald eine eingebettete Engine existiert.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibration bei Tasten", Modifier.weight(1f))
                    Switch(checked = state.haptics, onCheckedChange = { state.changeHaptics(it) })
                }
                Spacer(Modifier.height(8.dp))
                Text("Transparenz Touch-Controller: ${(state.controlsAlpha * 100).toInt()} %")
                Slider(value = state.controlsAlpha, onValueChange = { state.changeControlsAlpha(it) }, valueRange = 0.2f..1f)
                OutlinedButton(onClick = onOpenSessionDemo) { Text("Spielansicht & Sidebar ansehen") }
            }
        }

        item { SectionLabel("Daten") }
        item {
            PanelCard {
                OutlinedButton(onClick = { confirmClear = true }) { Text("Bibliothek leeren") }
                Text("Löscht nur die Liste in RetroSx, keine Spieldateien.", color = Muted, fontSize = 11.sp)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Bibliothek leeren?") },
            text = { Text("Alle Einträge, Favoriten und Statistiken werden entfernt. Deine Spieldateien bleiben unberührt.") },
            confirmButton = { TextButton(onClick = { state.clearLibrary(); confirmClear = false }) { Text("Leeren") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Abbrechen") } }
        )
    }
}

@Composable
private fun FolderRow(label: String, value: String?, onPick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(value?.let { Uri.decode(it).substringAfterLast(':') } ?: "Nicht gewählt", color = Muted, fontSize = 12.sp, maxLines = 1)
        }
        OutlinedButton(onClick = onPick) { Text("Wählen") }
    }
}
