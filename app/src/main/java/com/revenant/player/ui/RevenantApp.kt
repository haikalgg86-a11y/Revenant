package com.revenant.player.ui

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import androidx.core.net.toUri
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.room.withTransaction
import androidx.compose.ui.platform.LocalContext
import com.revenant.player.Playlist
import com.revenant.player.Song
import com.revenant.player.data.db.*
import com.revenant.player.data.media.LocalMusicStore
import com.revenant.player.data.lyrics.LyricLine
import com.revenant.player.data.lyrics.readLyrics
import com.revenant.player.playback.PlaybackService
import com.revenant.player.playback.UsbDacRouter
import com.revenant.player.ui.screens.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class Route { HOME, DETAIL, PICKER, PLAYER }
private enum class HomeTab { LIBRARY, PLAYLISTS }

@Composable
fun RevenantApp() {
    val context = LocalContext.current
    val dao = remember { RevenantDatabase.get(context).playlistDao() }
    val scope = rememberCoroutineScope()
    val token = remember { SessionToken(context, ComponentName(context, PlaybackService::class.java)) }
    val controller by produceState<MediaController?>(null, token) {
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ value = runCatching { future.get() }.getOrNull() }, ContextCompat.getMainExecutor(context))
        awaitDispose { MediaController.releaseFuture(future) }
    }
    var permissionGranted by remember { mutableStateOf(hasAudioPermission(context)) }
    var denied by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(HomeTab.LIBRARY) }
    val routes = remember { mutableStateListOf(Route.HOME) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var libraryState by remember { mutableStateOf(if (permissionGranted) DemoState.LOADING else DemoState.CONTENT) }
    val storedPlaylists by dao.observePlaylists().collectAsState(emptyList())
    var playlistIndex by remember { mutableIntStateOf(0) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var lyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }
    val audioManager = remember { context.getSystemService(AudioManager::class.java) }
    val preferences = remember { context.getSharedPreferences("revenant", 0) }
    var bypassEnabled by remember { mutableStateOf(preferences.getBoolean("bypass", false)) }
    fun findUsbDac() = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.type == AudioDeviceInfo.TYPE_USB_DEVICE || it.type == AudioDeviceInfo.TYPE_USB_HEADSET }
    var usbDac by remember { mutableStateOf(findUsbDac()) }
    var playing by remember { mutableStateOf(false) }
    var playerState by remember { mutableStateOf(DemoState.CONTENT) }
    var playlistState by remember { mutableStateOf(DemoState.CONTENT) }
    var detailState by remember { mutableStateOf(DemoState.CONTENT) }
    var pickerState by remember { mutableStateOf(DemoState.CONTENT) }
    val playlists = storedPlaylists.map { stored -> Playlist(stored.playlist.id, stored.playlist.name, stored.items.sortedBy { it.position }.mapNotNull { item -> songs.firstOrNull { it.uri == item.songUri } }) }

    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            libraryState = DemoState.LOADING
            try { songs = LocalMusicStore.scan(context); libraryState = DemoState.CONTENT }
            catch (e: Exception) { android.util.Log.e("Revenant", "Gagal memindai lagu lokal", e); libraryState = DemoState.ERROR }
        }
    }
    DisposableEffect(controller, songs) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) { currentSong = songs.firstOrNull { it.uri == mediaItem?.mediaId } }
        }
        controller?.addListener(listener)
        onDispose { controller?.removeListener(listener) }
    }
    DisposableEffect(audioManager) {
        val callback = object : AudioDeviceCallback() {
            private fun update() { usbDac = findUsbDac(); if (bypassEnabled) UsbDacRouter.prefer(usbDac) }
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = update()
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = update()
        }
        audioManager.registerAudioDeviceCallback(callback, null)
        onDispose { audioManager.unregisterAudioDeviceCallback(callback) }
    }
    LaunchedEffect(controller, currentSong) {
        while (true) { positionMs = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L; delay(400) }
    }
    LaunchedEffect(bypassEnabled, usbDac) { UsbDacRouter.prefer(if (bypassEnabled) usbDac else null) }
    LaunchedEffect(currentSong) { lyrics = currentSong?.let { withContext(Dispatchers.IO) { readLyrics(it) } } ?: emptyList() }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        denied = !granted
        if (granted && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun popRoute() { if (routes.size > 1) routes.removeAt(routes.lastIndex) }
    fun playQueue(queue: List<Song>, start: Song) {
        val player = controller ?: return
        val index = queue.indexOf(start).coerceAtLeast(0)
        player.setMediaItems(queue.map { song -> MediaItem.Builder().setMediaId(song.uri).setUri(song.uri).setMediaMetadata(MediaMetadata.Builder().setTitle(song.title).setArtist(song.artist).setAlbumTitle(song.album).build()).build() }, index, 0L)
        player.prepare(); player.play(); currentSong = start
        if (routes.lastOrNull() != Route.PLAYER) routes.add(Route.PLAYER)
    }
    if (!permissionGranted) {
        PermissionScreen(onAllow = { permissionLauncher.launch(if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE) }, denied = denied, onOpenSettings = { context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())) })
        return
    }
    val route = routes.lastOrNull() ?: Route.HOME
    when (route) {
        Route.HOME -> Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.weight(1f)) {
                when (selectedTab) {
                    HomeTab.LIBRARY -> LibraryScreen(songs, { playQueue(songs, it) }, libraryState) { if (it == DemoState.CONTENT) { scope.launch { songs = LocalMusicStore.scan(context) } }; libraryState = it }
                    HomeTab.PLAYLISTS -> PlaylistScreen(playlists, { playlistIndex = it; routes.add(Route.DETAIL) }, { name ->
                        when {
                            name.isBlank() -> "Nama playlist wajib diisi."
                            name.length > 40 -> "Nama playlist maksimal 40 karakter."
                            playlists.any { it.name.equals(name.trim(), true) } -> "Nama playlist sudah dipakai."
                            else -> { scope.launch(Dispatchers.IO) { dao.insertPlaylist(PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis())) }; null }
                        }
                    }, playlistState) { playlistState = it }
                }
            }
            currentSong?.let { MiniPlayer(it, playing, { controller?.let { player -> if (player.isPlaying) player.pause() else player.play() } }, { if (routes.lastOrNull() != Route.PLAYER) routes.add(Route.PLAYER) }) }
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                NavigationBarItem(selected = selectedTab == HomeTab.LIBRARY, onClick = { selectedTab = HomeTab.LIBRARY }, icon = { Icon(Icons.Default.LibraryMusic, "Pustaka") }, label = { Text("Pustaka") })
                NavigationBarItem(selected = selectedTab == HomeTab.PLAYLISTS, onClick = { selectedTab = HomeTab.PLAYLISTS }, icon = { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, "Playlist") }, label = { Text("Playlist") })
            }
        }
        Route.DETAIL -> {
            val playlist = playlists.getOrNull(playlistIndex)
            val saved = storedPlaylists.getOrNull(playlistIndex)?.playlist
            if (playlist == null || saved == null) popRoute() else PlaylistDetailScreen(playlist, ::popRoute,
                onPlay = { playlist.songs.firstOrNull()?.let { playQueue(playlist.songs, it) } },
                onPlaySong = { playQueue(playlist.songs, it) },
                onAddSongs = { routes.add(Route.PICKER) },
                onRemove = { song -> scope.launch(Dispatchers.IO) { RevenantDatabase.get(context).withTransaction { dao.clearItems(saved.id); val updated = playlist.songs - song; dao.insertItems(updated.mapIndexed { i, s -> PlaylistItemEntity(playlistId = saved.id, songUri = s.uri, position = i) }) } } },
                onDelete = { scope.launch(Dispatchers.IO) { dao.deletePlaylist(saved.id) }; selectedTab = HomeTab.PLAYLISTS; popRoute() }, state = detailState, onState = { detailState = it })
        }
        Route.PICKER -> {
            val playlist = playlists.getOrNull(playlistIndex); val saved = storedPlaylists.getOrNull(playlistIndex)?.playlist
            if (playlist == null || saved == null) popRoute() else SongPickerScreen(songs, playlist.songs, onBack = ::popRoute, onSave = { chosen ->
                scope.launch(Dispatchers.IO) { RevenantDatabase.get(context).withTransaction { dao.clearItems(saved.id); dao.insertItems(chosen.distinctBy { it.uri }.mapIndexed { i, s -> PlaylistItemEntity(playlistId = saved.id, songUri = s.uri, position = i) }) } }
                popRoute()
            }, state = pickerState, onState = { pickerState = it })
        }
        Route.PLAYER -> {
            val song = currentSong
            if (song == null) popRoute() else PlayerScreen(
                song = song, onBack = ::popRoute, isPlaying = playing,
                onTogglePlay = { if (playing) controller?.pause() else controller?.play() },
                canPrevious = (controller?.currentMediaItemIndex ?: 0) > 0,
                onPrevious = { controller?.seekToPreviousMediaItem() },
                canNext = controller?.hasNextMediaItem() == true,
                onNext = { controller?.seekToNextMediaItem() },
                positionMs = positionMs, onSeek = { controller?.seekTo(it) }, lyrics = lyrics,
                bypassEnabled = bypassEnabled,
                onBypassChanged = { enabled -> bypassEnabled = enabled; preferences.edit { putBoolean("bypass", enabled) }; UsbDacRouter.prefer(if (enabled) usbDac else null) },
                dacStatus = if (!bypassEnabled) "Tidak aktif" else if (usbDac != null) "Aktif: output ke DAC USB" else "DAC USB tidak terdeteksi",
                state = playerState, onState = { playerState = it }
            )
        }
    }
}

private fun hasAudioPermission(context: android.content.Context) = ContextCompat.checkSelfPermission(context, if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

@Composable
private fun MiniPlayer(song: Song, isPlaying: Boolean, onTogglePlay: () -> Unit, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 6.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).clickable(onClick = onOpen).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        CoverTile(Modifier.size(44.dp), "Sampul ${song.title}, ${song.artist}", song.coverUri)
        Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1); Text(song.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1) }
        IconButton(onClick = onTogglePlay, modifier = Modifier.size(48.dp)) { Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Jeda" else "Putar") }
    }
}











