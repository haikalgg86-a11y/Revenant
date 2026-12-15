package com.revenant.player.ui.screens
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.revenant.player.Song
@Composable
fun SongPickerScreen(
    songs: List<Song>,
    initiallySelected: List<Song>,
    onSave: (List<Song>) -> Unit,
    onBack: () -> Unit,
    state: DemoState,
    onState: (DemoState) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<Song>().apply { addAll(initiallySelected) } }
    Column(Modifier.fillMaxSize()) {
        PageHeader("Pilih Lagu", onBack) {
            TextButton(onClick = { onSave(selected.toList()) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Simpan") }
        }
        SearchField(query, { query = it })
        val filtered = songs.filter { "${it.title} ${it.artist} ${it.album}".contains(query.trim(), ignoreCase = true) }
        if (state != DemoState.CONTENT) StateMessage(state, "Tidak ada lagu ditemukan di perangkat ini.", "Daftar lagu tidak dapat dimuat.") { onState(DemoState.CONTENT) }
        else if (filtered.isEmpty()) Text("Lagu tidak ditemukan", Modifier.align(Alignment.CenterHorizontally).padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        else LazyColumn { items(filtered) { song ->
            SongRow(song, { if (song in selected) selected.remove(song) else selected.add(song) }) {
                Checkbox(checked = song in selected, onCheckedChange = { checked -> if (checked) selected.add(song) else selected.remove(song) }, modifier = Modifier.size(48.dp))
            }
        } }
    }
}

