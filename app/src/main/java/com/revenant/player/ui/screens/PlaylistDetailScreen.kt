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
fun PlaylistDetailScreen(
    playlist: com.revenant.player.Playlist,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onAddSongs: () -> Unit,
    onRemove: (Song) -> Unit,
    onDelete: () -> Unit,
    state: DemoState,
    onState: (DemoState) -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        PageHeader(playlist.name, onBack)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPlay, enabled = playlist.songs.isNotEmpty(), modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Icon(Icons.Default.PlayArrow, contentDescription = null); Text("Putar Playlist") }
            OutlinedButton(onClick = onAddSongs, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Icon(Icons.Default.Add, contentDescription = null); Text("Tambah Lagu") }
        }
        Text("${playlist.songs.size} lagu", Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        if (state != DemoState.CONTENT) StateMessage(state, "Playlist ini belum memiliki lagu.", "Isi playlist tidak dapat dimuat.") { onState(DemoState.CONTENT) }
        else if (playlist.songs.isEmpty()) Text("Playlist ini belum memiliki lagu.", Modifier.align(Alignment.CenterHorizontally).padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        else LazyColumn(Modifier.weight(1f)) { items(playlist.songs) { song ->
            SongRow(song, { onPlaySong(song) }) { IconButton(onClick = { onRemove(song) }, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Close, "Hapus ${song.title} dari playlist") } }
        } }
        TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Icon(Icons.Default.DeleteOutline, contentDescription = null); Text("Hapus Playlist") }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Hapus playlist?") },
        text = { Text("Hapus playlist ini? Lagu di perangkat tidak ikut terhapus.") },
        confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Hapus") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Batal") } }
    )
}



