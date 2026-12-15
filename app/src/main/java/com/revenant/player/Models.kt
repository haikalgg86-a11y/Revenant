package com.revenant.player

data class Song(
    val title: String,
    val artist: String,
    val album: String,
    val format: String,
    val duration: String,
    val uri: String,
    val path: String? = null,
    val durationMs: Long = 0,
    val coverUri: String? = null
)

data class Playlist(val id: Long, val name: String, val songs: List<Song>)

