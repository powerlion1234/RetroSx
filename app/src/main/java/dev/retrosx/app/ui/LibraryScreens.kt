package dev.retrosx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.retrosx.app.data.AppState
import dev.retrosx.app.emulator.Console
import dev.retrosx.app.emulator.GameEntry
import java.text.DateFormat
import java.util.Date

@Composable
fun LibraryScreen(
    state: AppState,
    favoritesOnly: Boolean,
    onOpen: (GameEntry) -> Unit,
    onImport: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<Console?>(null) }

    val base = state.games.filter { !favoritesOnly || it.favorite }
    val shown = base
        .filter { filter == null || it.console == filter }
        .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
        .sortedBy { it.title.lowercase() }
    val recent = state.games.filter { it.lastPlayed > 0 }.sortedByDescending { it.lastPlayed }.take(8)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Spacer(Modifier.height(18.dp))
                Text("RETROSX", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                Text(if (favoritesOnly) "Favoriten" else "Deine Spiele. Dein Hub.",
                    fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("${state.games.size} Spiele  •  PSP ${state.games.count { it.console == Console.PSP }}  •  PS2 ${state.games.count { it.console == Console.PS2 }}",
                    color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), placeholder = { Text("Spiel suchen") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("Alle") })
                    Console.values().forEach { c ->
                        FilterChip(selected = filter == c, onClick = { filter = if (filter == c) null else c }, label = { Text(c.label) })
                    }
                }
            }
        }

        if (!favoritesOnly && recent.isNotEmpty() && query.isBlank() && filter == null) {
            item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel("Zuletzt gespielt") }
            items(recent.take(4), key = { "r" + it.id }) { g ->
                GameCard(g, accent, onOpen = { onOpen(g) }, onFav = { state.toggleFavorite(g.id) })
            }
            item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel("Alle Spiele") }
        }

        if (shown.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PanelCard {
                    Text(
                        when {
                            state.games.isEmpty() -> "Noch keine Spiele importiert"
                            favoritesOnly && base.isEmpty() -> "Noch keine Favoriten"
                            else -> "Keine Treffer"
                        }, fontSize = 19.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (state.games.isEmpty()) "Tippe auf +, um Spieldateien hinzuzufügen, oder wähle in den Einstellungen einen Spiele-Ordner."
                        else if (favoritesOnly && base.isEmpty()) "Tippe bei einem Spiel auf den Stern."
                        else "Passe Suche oder Filter an.", color = Muted
                    )
                    if (state.games.isEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = onImport) { Text("Spiel importieren") }
                    }
                }
            }
        } else {
            items(shown, key = { it.id }) { g ->
                GameCard(g, accent, onOpen = { onOpen(g) }, onFav = { state.toggleFavorite(g.id) })
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(96.dp)) }
    }
}

@Composable
fun GameCard(game: GameEntry, accent: Color, onOpen: () -> Unit, onFav: () -> Unit) {
    val hue = ((game.title.hashCode() and 0x7fffffff) % 360).toFloat()
    val c1 = Color.hsv(hue, 0.55f, 0.50f)
    val c2 = Color.hsv((hue + 50f) % 360f, 0.70f, 0.18f)
    val initials = game.title.split(' ').filter { it.isNotBlank() }.take(3)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }
    Box(
        Modifier.fillMaxWidth().aspectRatio(0.78f).clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(c1, c2)))
            .drawBehind {
                val w = size.width
                val h = size.height
                for (i in 0..2) {
                    val y = h * (0.28f + i * 0.14f)
                    drawLine(accent.copy(alpha = 0.16f - i * 0.04f), Offset(-10f, y + w * 0.35f),
                        Offset(w + 10f, y - w * 0.35f), strokeWidth = 5f - i)
                }
                drawCircle(Color.White.copy(alpha = 0.05f), radius = w * 0.55f, center = Offset(w * 0.8f, h * 0.2f))
            }
            .clickable(onClick = onOpen)
    ) {
        Text(initials, color = Color.White.copy(alpha = 0.22f), fontSize = 54.sp, fontWeight = FontWeight.Black,
            modifier = Modifier.align(Alignment.Center))
        Text(game.console.label, color = Bg, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(6.dp)).background(accent)
                .padding(horizontal = 6.dp, vertical = 2.dp))
        IconButton(onClick = onFav, modifier = Modifier.align(Alignment.TopEnd)) {
            Icon(if (game.favorite) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Favorit", tint = if (game.favorite) accent else Color.White)
        }
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
            .padding(10.dp)) {
            Text(game.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun StatsScreen(state: AppState) {
    val accent = MaterialTheme.colorScheme.primary
    val total = state.games.sumOf { it.playTimeMs }
    val starts = state.games.sumOf { it.playCount }
    val top = state.games.filter { it.playCount > 0 }.sortedByDescending { it.playTimeMs }.take(10)
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            Text("STATISTIK", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            Text("Deine Spielzeit", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Spiele", "${state.games.size}", Modifier.weight(1f))
                StatTile("Starts", "$starts", Modifier.weight(1f))
                StatTile("Spielzeit", formatDuration(total), Modifier.weight(1f))
            }
        }
        item { SectionLabel("Meistgespielt") }
        if (top.isEmpty()) {
            item { PanelCard { Text("Noch keine Spielzeit erfasst.", color = Muted)
                Text("Gezählt wird, sobald du ein Spiel startest und zu RetroSx zurückkehrst.", color = Muted, fontSize = 12.sp) } }
        } else {
            items(top.size) { i ->
                val g = top[i]
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", color = accent, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(g.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${g.console.label}  •  ${g.playCount} Starts", color = Muted, fontSize = 12.sp)
                        }
                        Text(formatDuration(g.playTimeMs), color = Muted)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    PanelCard(modifier) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

fun lastPlayedText(ms: Long): String =
    if (ms <= 0) "noch nie" else DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(ms))
