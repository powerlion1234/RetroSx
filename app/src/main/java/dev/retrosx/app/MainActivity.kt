package dev.retrosx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080A10)
private val Panel = Color(0xFF141925)
private val Neon = Color(0xFF35F2D0)
private val Muted = Color(0xFF9AA6B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RetroSxApp() }
    }
}

@Composable
private fun RetroSxApp() {
    var selectedTab by remember { mutableStateOf("Bibliothek") }
    var showImportInfo by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Neon,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Bibliothek", "Favoriten", "Statistik", "Einstellungen").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
                                if (tab == "Einstellungen") showSettings = true
                            },
                            icon = {
                                Icon(
                                    when (tab) {
                                        "Favoriten" -> Icons.Default.Star
                                        "Einstellungen" -> Icons.Default.Settings
                                        else -> Icons.Default.Gamepad
                                    }, contentDescription = tab
                                )
                            },
                            label = { Text(tab) }
                        )
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showImportInfo = true },
                    containerColor = Neon,
                    contentColor = Bg
                ) { Icon(Icons.Default.Add, contentDescription = "Spiel hinzufügen") }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(Modifier.height(18.dp))
                    Text("RETROSX", color = Neon, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("Deine Spiele. Dein Hub.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Text("PSP  •  PS2  •  HOMEBREW", color = Muted, fontSize = 12.sp)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(18.dp)) {
                            Text("DEINE BIBLIOTHEK", color = Neon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Noch keine Spiele importiert", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Füge eigene Spieldateien hinzu, um hier deine Sammlung aufzubauen.", color = Muted)
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = { showImportInfo = true }) { Text("Spiel importieren") }
                        }
                    }
                }
                item { Text("EMULATOR-MODULE", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                item { ModuleCard("PSP", "PPSSPP-Integration vorbereitet", "Engine noch nicht eingebunden") }
                item { ModuleCard("PS2", "PS2-Modul vorbereitet", "Engine-Auswahl und Lizenzprüfung offen") }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("SCHNELLZUGRIFF", color = Neon, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Favoriten  •  Zuletzt gespielt  •  Einstellungen", color = Muted)
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }

        if (showImportInfo) {
            AlertDialog(
                onDismissRequest = { showImportInfo = false },
                title = { Text("Spiele importieren") },
                text = { Text("Der Dateiauswahldialog und die lokale Spiele-Datenbank sind als nächster Entwicklungsschritt vorgesehen. Verwende nur Spieldateien, die du rechtmäßig nutzen darfst.") },
                confirmButton = { TextButton(onClick = { showImportInfo = false }) { Text("Verstanden") } }
            )
        }
        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text("Einstellungen") },
                text = { Text("Hier kommen später Ordnerverwaltung, BIOS-Prüfung, Sidebar-Design, Leistungsprofile und Anzeigeoptionen hin.") },
                confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Schließen") } }
            )
        }
    }
}

@Composable
private fun ModuleCard(title: String, status: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Neon, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text("IN PLANUNG", color = Muted, fontSize = 10.sp)
            }
            Text(status, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 12.sp)
        }
    }
}
