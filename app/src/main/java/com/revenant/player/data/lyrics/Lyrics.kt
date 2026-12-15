package com.revenant.player.data.lyrics

import android.util.Log
import com.revenant.player.Song
import java.io.File

data class LyricLine(val atMs: Long?, val text: String)

fun readLyrics(song: Song): List<LyricLine> {
    val path = song.path ?: return emptyList()
    val base = path.substringBeforeLast('.', path)
    val lrc = File("$base.lrc")
    val txt = File("$base.txt")
    return try {
        when {
            lrc.isFile -> lrc.readLines(Charsets.UTF_8).flatMap { line ->
                val times = Regex("\\[(\\d{1,2}):(\\d{2})[.:](\\d{2,3})]").findAll(line).toList()
                val text = line.replace(Regex("\\[\\d{1,2}:\\d{2}[.:]\\d{2,3}]"), "").trim()
                if (times.isEmpty()) listOf(LyricLine(null, line)) else times.map { match ->
                    val millis = match.groupValues[3].padEnd(3, '0').take(3).toLong()
                    LyricLine((match.groupValues[1].toLong() * 60 + match.groupValues[2].toLong()) * 1000 + millis, text)
                }
            }.sortedBy { it.atMs ?: Long.MAX_VALUE }
            txt.isFile -> txt.readLines(Charsets.UTF_8).map { LyricLine(null, it) }
            else -> emptyList()
        }
    } catch (e: Exception) {
        Log.e("Revenant", "Tidak dapat membaca file lirik: ${e.message}", e)
        emptyList()
    }
}
