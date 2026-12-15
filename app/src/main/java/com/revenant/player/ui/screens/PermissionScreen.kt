package com.revenant.player.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PermissionScreen(onAllow: () -> Unit, denied: Boolean = false, onOpenSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        CoverTile(Modifier.size(72.dp), "Ikon Revenant")
        Spacer(Modifier.height(24.dp))
        Text("Izinkan Revenant membaca musik Anda", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text("Revenant hanya membaca lagu di perangkat ini. Tidak ada yang dikirim ke internet.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (denied) {
            Spacer(Modifier.height(16.dp))
            Text("Daftar lagu tidak bisa tampil tanpa izin. Izinkan akses di pengaturan Android.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = if (denied) onOpenSettings else onAllow, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = MaterialTheme.shapes.medium) { Text(if (denied) "Buka Pengaturan" else "Izinkan") }
    }
}
