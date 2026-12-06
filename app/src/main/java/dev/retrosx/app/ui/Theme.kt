package dev.retrosx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF080A10)
val Panel = Color(0xFF141925)
val Muted = Color(0xFF9AA6B8)

val Accents = listOf(
    "Cyan" to Color(0xFF35F2D0), "Pink" to Color(0xFFFF3DAE),
    "Lime" to Color(0xFFB6FF3D), "Violett" to Color(0xFF9B6BFF)
)
val ProfileNames = listOf("Sparsam", "Ausgewogen", "Leistung")

@Composable
fun RetroSxTheme(accent: Color, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = accent, onPrimary = Bg,
            onBackground = Color.White, onSurface = Color.White, surfaceVariant = Panel,
            secondaryContainer = accent.copy(alpha = 0.22f), onSecondaryContainer = Color.White
        ),
        content = content
    )
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp))
}

@Composable
fun PanelCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Panel).padding(16.dp),
        content = content
    )
}

fun formatDuration(ms: Long): String {
    val m = ms / 60_000
    return if (m < 60) "$m Min." else "${m / 60} Std. ${m % 60} Min."
}
