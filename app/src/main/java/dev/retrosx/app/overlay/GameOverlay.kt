package dev.retrosx.app.overlay

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import dev.retrosx.app.ui.Accents
import dev.retrosx.app.ui.Muted
import dev.retrosx.app.ui.Panel
import dev.retrosx.app.ui.RetroSxTheme
import org.ppsspp.ppsspp.NativeApp

/**
 * RetroSx-Sidebar über der laufenden PPSSPP-Engine.
 * Befehle werden als Tastendruck (Tastatur-Gerät) an die Engine gesendet.
 */
object GameOverlay {
    private const val TAG = "RetroSxOverlay"
    private const val KEYBOARD_DEVICE = 1

    @JvmStatic
    fun attach(activity: Activity) {
        try {
            val accentIdx = activity.getSharedPreferences("retrosx", Activity.MODE_PRIVATE)
                .getInt("accent", 0).coerceIn(0, Accents.lastIndex)
            val view = ComposeView(activity).apply {
                setContent {
                    RetroSxTheme(Accents[accentIdx].second) { OverlayUi(activity) }
                }
            }
            activity.addContentView(
                view,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.START or Gravity.CENTER_VERTICAL
                )
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Overlay konnte nicht angehängt werden", t)
        }
    }

    private fun tap(code: Int) {
        try {
            NativeApp.keyDown(KEYBOARD_DEVICE, code, false)
            Handler(Looper.getMainLooper()).postDelayed({
                try { NativeApp.keyUp(KEYBOARD_DEVICE, code) } catch (_: Throwable) { }
            }, 80)
        } catch (t: Throwable) {
            Log.e(TAG, "Taste konnte nicht gesendet werden", t)
        }
    }

    private class Item(val icon: ImageVector, val label: String, val onClick: () -> Unit)

    @Composable
    private fun OverlayUi(activity: Activity) {
        val accent = androidx.compose.material3.MaterialTheme.colorScheme.primary
        var open by remember { mutableStateOf(false) }
        val items = listOf(
            Item(Icons.Default.Pause, "Menü") { tap(KeyEvent.KEYCODE_ESCAPE) },
            Item(Icons.Default.Save, "Quick Save") { tap(KeyEvent.KEYCODE_F2) },
            Item(Icons.Default.Restore, "Quick Load") { tap(KeyEvent.KEYCODE_F4) },
            Item(Icons.Default.CameraAlt, "Screenshot") { tap(KeyEvent.KEYCODE_F10) },
            Item(Icons.Default.FastForward, "Turbo") { tap(KeyEvent.KEYCODE_GRAVE) },
            Item(Icons.Default.Close, "Beenden") { activity.finish() }
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (open) {
                Column(
                    Modifier.clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                        .background(Panel.copy(alpha = 0.94f)).padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items.forEach { it ->
                        IconButton(onClick = { it.onClick(); if (it.label != "Turbo") open = false }) {
                            Icon(it.icon, contentDescription = it.label,
                                tint = if (it.label == "Beenden") Color(0xFFFF5C7A) else accent)
                        }
                    }
                }
            }
            IconButton(
                onClick = { open = !open },
                modifier = Modifier.width(30.dp).height(56.dp)
                    .alpha(if (open) 1f else 0.55f)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                    .background(Panel.copy(alpha = 0.94f))
            ) {
                Icon(if (open) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                    contentDescription = "RetroSx-Menü", tint = if (open) accent else Muted)
            }
        }
    }
}
