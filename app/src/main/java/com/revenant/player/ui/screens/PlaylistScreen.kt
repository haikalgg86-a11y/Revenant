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
fun PlaylistScreen(
    playlists: List<com.revenant.player.Playlist>,
    onOpen: (Int) -> Unit,
    onCreate: (String) -> String?,
    state: DemoState,
    onState: (DemoState) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        PageHeader("Playlist")
        Button(onClick = { showCreate = true; name = ""; error = null }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 52.dp), shape = MaterialTheme.shapes.medium) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp)); Text("Buat Playlist")
        }
        if (state != DemoState.CONTENT) StateMessage(state, "Belum ada playlist. Ketuk Buat Playlist untuk memulai.", "Playlist tidak dapat dimuat.") { onState(DemoState.CONTENT) }
        else if (playlists.isEmpty()) Text("Belum ada playlist. Ketuk Buat Playlist untuk memulai.", Modifier.align(Alignment.CenterHorizontally).padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        else LazyColumn(Modifier.padding(top = 8.dp)) {
            items(playlists.size) { index ->
                val playlist = playlists[index]
                ListItem(
                    headlineContent = { Text(playlist.name, style = MaterialTheme.typography.titleMedium) },
                    supportingContent = { Text("${playlist.songs.size} lagu", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingContent = { CoverTile(Modifier.size(48.dp), "Playlist ${playlist.name}") },
                    trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                    modifier = Modifier.clickable { onOpen(index) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)
                )
            }
        }
    }
    if (showCreate) AlertDialog(
        onDismissRequest = { showCreate = false },
        title = { Text("Buat Playlist") },
        text = { Column {
            OutlinedTextField(name, { name = it.take(40); error = null }, label = { Text("Nama playlist") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp)) }
        } },
        confirmButton = { TextButton(onClick = { error = onCreate(name); if (error == null) showCreate = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = { showCreate = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Batal") } },
        shape = MaterialTheme.shapes.large
    )
}


