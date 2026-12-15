package com.revenant.player.data.media

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.revenant.player.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object LocalMusicStore {
    suspend fun scan(context: Context): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()
        val collection = MediaStore.Audio.Media.getContentUri("external")
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.ALBUM_ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.DISPLAY_NAME, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.MIME_TYPE, MediaStore.Audio.Media.DATA)
        context.contentResolver.query(collection, projection, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val pathColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn) ?: continue
                val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                if (ext !in setOf("mp3", "m4a", "aac", "flac", "wav")) continue
                val durationMs = cursor.getLong(durationColumn)
                if (durationMs <= 0) continue
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val title = cursor.getString(titleColumn).orEmpty().takeIf { it.isNotBlank() } ?: name.substringBeforeLast('.')
                val mime = cursor.getString(mimeColumn).orEmpty()
                val path = if (pathColumn >= 0) cursor.getString(pathColumn) else null
                songs += Song(title, cursor.getString(artistColumn).orEmpty().takeUnless { it == "<unknown>" } ?: "Artis tidak diketahui", cursor.getString(albumColumn).orEmpty().takeUnless { it == "<unknown>" } ?: "Album tidak diketahui", if (ext == "m4a") "m4a (AAC)" else ext.uppercase(Locale.ROOT), "%d:%02d".format(durationMs / 60000, durationMs / 1000 % 60), ContentUris.withAppendedId(collection, id).toString(), path, durationMs, "content://media/external/audio/albumart/$albumId")
            }
        }
        songs
    }
}


