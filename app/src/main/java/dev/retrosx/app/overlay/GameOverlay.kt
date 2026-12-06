package dev.retrosx.app.overlay

import android.app.Activity
import android.graphics.Rect
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import dev.retrosx.app.ui.Accents
import dev.retrosx.app.ui.Muted
import dev.retrosx.app.ui.Panel
import dev.retrosx.app.ui.RetroSxTheme
import org.ppsspp.ppsspp.NativeApp

/**
 * RetroSx-Sidebar über der laufenden PPSSPP-Engine.
 * Öffnen: vom linken Bildschirmrand nach rechts wischen.
 * Befehle gehen über den Befehlskanal "retrosx_cmd" direkt an die Engine.
 */
object GameOverlay {
    private const val TAG = "RetroSxOverlay"

    private const val CMD_PAUSE = 1
    private const val CMD_SAVE = 2
    private const val CMD_LOAD = 3
    private const val CMD_SHOT = 4
    private const val CMD_TURBO = 5
    private const val CMD_SETTINGS = 6
    private const val CMD_LAYOUT = 7

    @JvmStatic
    fun attach(activity: Activity) {
        try {
            val accentIdx = activity.getSharedPreferences("retrosx", Activity.MODE_PRIVATE)
                .getInt("accent", 0).coerceIn(0, Accents.lastIndex)
            val d = activity.resources.displayMetrics.density
            val stripW = (28 * d).toInt()
            val stripH = (220 * d).toInt()

            val view = ComposeView(activity)
            view.setContent {
                RetroSxTheme(Accents[accentIdx].second) {
                    OverlayUi(activity) { open ->
                        val lp = view.layoutParams as FrameLayout.LayoutParams
                        lp.width = if (open) FrameLayout.LayoutParams.MATCH_PARENT else stripW
                        lp.height = if (open) FrameLayout.LayoutParams.MATCH_PARENT else stripH
                        view.layoutParams = lp
                    }
                }
            }
            // Android-Zurück-Geste am linken Rand sperren, damit das Wischen bei uns ankommt
            view.addOnLayoutChangeListener { v, l, t, r, b, _, _, _, _ ->
                ViewCompat.setSystemGestureExclusionRects(v, listOf(Rect(0, 0, r - l, b - t)))
            }
            activity.addContentView(
                view,
                FrameLayout.LayoutParams(stripW, stripH, Gravity.START or Gravity.CENTER_VERTICAL)
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Overlay konnte nicht angehängt werden", t)
        }
    }

    private fun send(cmd: Int) {
        try {
            NativeApp.sendMessageFromJava("retrosx_cmd", cmd.toString())
        } catch (t: Throwable) {
            Log.e(TAG, "Befehl konnte nicht gesendet werden", t)
        }
    }

    private class Item(val icon: ImageVector, val label: String, val keepOpen: Boolean = false, val action: () -> Unit)

    @Composable
    private fun OverlayUi(activity: Activity, onOpenChange: (Boolean) -> Unit) {
        val accent = MaterialTheme.colorScheme.primary
        var open by remember { mutableStateOf(false) }
        fun set(v: Boolean) { open = v; onOpenChange(v) }
        val thresholdPx = with(LocalDensity.current) { 24.dp.toPx() }

        val items = listOf(
            Item(Icons.Default.Pause, "Pausemenü") { send(CMD_PAUSE) },
            Item(Icons.Default.Save, "Quick Save") { send(CMD_SAVE) },
            Item(Icons.Default.Restore, "Quick Load") { send(CMD_LOAD) },
            Item(Icons.Default.CameraAlt, "Screenshot") { send(CMD_SHOT) },
            Item(Icons.Default.FastForward, "Turbo an/aus", keepOpen = true) { send(CMD_TURBO) },
            Item(Icons.Default.Tune, "Einstellungen") { send(CMD_SETTINGS) },
            Item(Icons.Default.Fullscreen, "Bildschirm-Layout") { send(CMD_LAYOUT) },
            Item(Icons.Default.Close, "Spiel beenden") { activity.finish() }
        )

        Box(Modifier.fillMaxSize()) {
            if (!open) {
                // Wisch-Zone am Rand + kleiner Hinweisstrich
                Box(
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        var total = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { total = 0f },
                            onHorizontalDrag = { _, amount ->
                                total += amount
                                if (total > thresholdPx) { total = 0f; set(true) }
                            }
                        )
                    }
                )
                Box(
                    Modifier.align(Alignment.CenterStart).width(3.dp).height(64.dp)
                        .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                        .background(accent.copy(alpha = 0.5f))
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null
                    ) { set(false) }
                )
                Column(
                    Modifier.align(Alignment.CenterStart).fillMaxHeight().width(240.dp)
                        .background(Panel.copy(alpha = 0.97f))
                        .pointerInput(Unit) {
                            var total = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { total = 0f },
                                onHorizontalDrag = { _, amount ->
                                    total += amount
                                    if (total < -thresholdPx) { total = 0f; set(false) }
                                }
                            )
                        }
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text("RETROSX", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("Wische nach links zum Schließen", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    items.forEach { item ->
                        val danger = item.label == "Spiel beenden"
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable { item.action(); if (!item.keepOpen) set(false) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(item.icon, contentDescription = null,
                                tint = if (danger) Color(0xFFFF5C7A) else accent)
                            Spacer(Modifier.width(12.dp))
                            Text(item.label, color = if (danger) Color(0xFFFF5C7A) else Color.White,
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
