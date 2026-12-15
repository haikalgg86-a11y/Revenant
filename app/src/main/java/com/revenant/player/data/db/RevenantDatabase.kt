package com.revenant.player.data.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "playlists", indices = [Index(value = ["name"], unique = true)])
data class PlaylistEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, @ColumnInfo(name = "name") val name: String, @ColumnInfo(name = "created_at") val createdAt: Long)

@Entity(tableName = "playlist_items", foreignKeys = [ForeignKey(entity = PlaylistEntity::class, parentColumns = ["id"], childColumns = ["playlist_id"], onDelete = ForeignKey.CASCADE)], indices = [Index(value = ["playlist_id"])])
data class PlaylistItemEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, @ColumnInfo(name = "playlist_id") val playlistId: Long, @ColumnInfo(name = "song_uri") val songUri: String, @ColumnInfo(name = "position") val position: Int)

data class PlaylistWithItems(@Embedded val playlist: PlaylistEntity, @Relation(parentColumn = "id", entityColumn = "playlist_id") val items: List<PlaylistItemEntity>)

@Dao
interface PlaylistDao {
    @Transaction @Query("SELECT * FROM playlists ORDER BY created_at, id") fun observePlaylists(): Flow<List<PlaylistWithItems>>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertPlaylist(playlist: PlaylistEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertItems(items: List<PlaylistItemEntity>)
    @Query("DELETE FROM playlist_items WHERE playlist_id = :playlistId") suspend fun clearItems(playlistId: Long)
    @Query("DELETE FROM playlists WHERE id = :playlistId") suspend fun deletePlaylist(playlistId: Long)
}

@Database(entities = [PlaylistEntity::class, PlaylistItemEntity::class], version = 1)
abstract class RevenantDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    companion object {
        @Volatile private var instance: RevenantDatabase? = null
        fun get(context: Context): RevenantDatabase = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, RevenantDatabase::class.java, "revenant.db").build().also { instance = it } }
    }
}
