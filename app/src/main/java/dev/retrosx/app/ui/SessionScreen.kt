package dev.retrosx.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.retrosx.app.data.AppState
import dev.retrosx.app.emulator.EmulatorModule
import dev.retrosx.app.emulator.GameEntry
import dev.retrosx.app.sidebar.SidebarAction

private fun iconFor(a: SidebarAction): ImageVector = when (a) {
    SidebarAction.QUICK_SAVE -> Icons.Default.Save
    SidebarAction.QUICK_LOAD -> Icons.Default.Restore
    SidebarAction.SCREENSHOT -> Icons.Default.CameraAlt
    SidebarAction.FPS_OVERLAY -> Icons.Default.Speed
    SidebarAction.CONTROLLER_SETTINGS -> Icons.Default.SportsEsports
    SidebarAction.GAME_SETTINGS -> Icons.Default.Tune
    SidebarAction.FAST_FORWARD -> Icons.Default.FastForward
    SidebarAction.EXIT_GAME -> Icons.Default.Close
}

/**
 * Host-Oberfläche für eine eingebettete Engine: Bildfläche, Neon-Sidebar, Touch-Controller.
 * Solange keine Engine eingebunden ist, zeigt sie nur das Layout (Demo).
 */
@Composable
fun SessionScreen(
    state: AppState,
    game: GameEntry?,
    module: EmulatorModule?,
    onExit: () -> Unit
) {
    val ctx = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    var sidebarOpen by remember { mutableStateOf(true) }
    var showFps by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    BackHandler { onExit() }

    fun run(a: SidebarAction) {
        when (a) {
            SidebarAction.EXIT_GAME -> onExit()
            SidebarAction.FPS_OVERLAY -> showFps = !showFps
            SidebarAction.CONTROLLER_SETTINGS -> showControls = !showControls
            else -> {
                if (module != null && a in module.capabilities) { /* an Engine weiterreichen */ }
                else Toast.makeText(ctx, "${a.label}: braucht eine eingebettete Engine", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(game?.title ?: "Demo-Spielansicht", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Hier erscheint das Bild der Engine", color = Muted, fontSize = 12.sp)
        }
        if (showFps) {
            Text("-- FPS (keine Engine)", color = accent, fontSize = 12.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
        if (showControls) TouchControls(state)

        // Sidebar
        Row(Modifier.align(Alignment.CenterStart).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
            if (sidebarOpen) {
                Column(
                    Modifier.fillMaxHeight().width(64.dp).background(Panel.copy(alpha = 0.92f))
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SidebarAction.values().forEach { a ->
                        val enabled = a == SidebarAction.EXIT_GAME || a == SidebarAction.FPS_OVERLAY ||
                            a == SidebarAction.CONTROLLER_SETTINGS || (module != null && a in module.capabilities)
                        IconButton(onClick = { run(a) }) {
                            Icon(iconFor(a), contentDescription = a.label,
                                tint = if (enabled) accent else Muted.copy(alpha = 0.45f))
                        }
                    }
                }
            }
            IconButton(
                onClick = { sidebarOpen = !sidebarOpen },
                modifier = Modifier.clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)).background(Panel.copy(alpha = 0.92f))
            ) {
                Icon(if (sidebarOpen) Icons.Default.ChevronLeft else Icons.Default.Menu, contentDescription = "Sidebar", tint = accent)
            }
        }
    }
}

@Composable
private fun BoxScope.TouchControls(state: AppState) {
    val a = state.controlsAlpha
    // Schultertasten
    Row(Modifier.align(Alignment.TopStart).padding(start = 90.dp, top = 12.dp)) { PadButton("L", 52.dp, state, a) }
    Row(Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 40.dp)) { PadButton("R", 52.dp, state, a) }
    // D-Pad
    Box(Modifier.align(Alignment.BottomStart).padding(start = 90.dp, bottom = 24.dp).size(150.dp)) {
        PadButton("▲", 48.dp, state, a, Modifier.align(Alignment.TopCenter))
        PadButton("▼", 48.dp, state, a, Modifier.align(Alignment.BottomCenter))
        PadButton("◀", 48.dp, state, a, Modifier.align(Alignment.CenterStart))
        PadButton("▶", 48.dp, state, a, Modifier.align(Alignment.CenterEnd))
    }
    // Aktionstasten
    Box(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 24.dp).size(150.dp)) {
        PadButton("△", 48.dp, state, a, Modifier.align(Alignment.TopCenter))
        PadButton("✕", 48.dp, state, a, Modifier.align(Alignment.BottomCenter))
        PadButton("□", 48.dp, state, a, Modifier.align(Alignment.CenterStart))
        PadButton("○", 48.dp, state, a, Modifier.align(Alignment.CenterEnd))
    }
    // Start / Select
    Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PadButton("SEL", 44.dp, state, a)
        PadButton("START", 52.dp, state, a)
    }
}

@Composable
private fun PadButton(label: String, size: Dp, state: AppState, alpha: Float, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val accent = MaterialTheme.colorScheme.primary
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier.defaultMinSize(minWidth = size).height(size).alpha(alpha)
            .clip(if (label.length > 1 && label != "SEL") RoundedCornerShape(24.dp) else CircleShape)
            .background(if (pressed) accent.copy(alpha = 0.6f) else Panel)
            .border(1.5.dp, accent, if (label.length > 1) RoundedCornerShape(24.dp) else CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    if (state.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    tryAwaitRelease()
                    pressed = false
                })
            },
        contentAlignment = Alignment.Center
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = if (label.length > 1) 12.sp else 18.sp, modifier = Modifier.padding(horizontal = 8.dp)) }
}
