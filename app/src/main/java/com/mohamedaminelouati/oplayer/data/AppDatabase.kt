package com.mohamedaminelouati.oplayer.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Immutable
@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(
    tableName = "playlist_items",
    foreignKeys = [
        ForeignKey(
            entity = Playlist::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playlistId")]
)
data class PlaylistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playlistId: Int,
    val mediaUri: String,
    val mediaType: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "recent_playback", indices = [Index("lastPlayed")])
data class RecentPlayback(
    @PrimaryKey val uri: String,
    val position: Long,
    val duration: Long,
    val lastPlayed: Long = System.currentTimeMillis(),
    val mediaType: String,
    val name: String,
    val artist: String? = null,
    val size: Long = 0L
)

@Immutable
@Entity(tableName = "downloaded_media", indices = [Index("createdAt")])
data class DownloadedMedia(
    @PrimaryKey val uri: String,
    val videoId: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String?,
    val kind: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "play_stats", primaryKeys = ["day", "mediaUri"])
data class PlayStat(
    val day: String,
    val mediaUri: String,
    val title: String,
    val artist: String?,
    val isVideo: Boolean,
    val playCount: Int,
    val lastPlayed: Long = System.currentTimeMillis()
)

@Dao
interface AppDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylistsFlow(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY addedAt ASC")
    fun getPlaylistItemsFlow(playlistId: Int): Flow<List<PlaylistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistItem(item: PlaylistItem)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND mediaUri = :mediaUri")
    suspend fun removePlaylistItem(playlistId: Int, mediaUri: String)

    @Query("SELECT * FROM recent_playback ORDER BY lastPlayed DESC LIMIT 20")
    fun getRecentPlaybackFlow(): Flow<List<RecentPlayback>>

    @Query("SELECT * FROM recent_playback ORDER BY lastPlayed DESC")
    fun getAllRecentPlaybackFlow(): Flow<List<RecentPlayback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentPlayback(recent: RecentPlayback)

    @Query("SELECT * FROM recent_playback WHERE uri = :uri")
    suspend fun getRecentPlayback(uri: String): RecentPlayback?

    @Query("DELETE FROM recent_playback WHERE uri = :uri")
    suspend fun deleteRecentPlayback(uri: String)

    @Query("DELETE FROM recent_playback")
    suspend fun clearAllRecentPlayback()

    @Query("UPDATE recent_playback SET position = 0")
    suspend fun resetAllPlaybackPositions()

    @Query("SELECT * FROM videos")
    fun getAllVideos(): Flow<List<VideoModel>>

    @Query("SELECT * FROM videos")
    suspend fun getVideosOnce(): List<VideoModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoModel>)

    @Update
    suspend fun updateVideos(videos: List<VideoModel>)

    @Delete
    suspend fun deleteVideos(videos: List<VideoModel>)

    @Query("DELETE FROM videos WHERE uri IN (:uris)")
    suspend fun deleteVideosByUri(uris: List<String>)

    @Query("DELETE FROM videos")
    suspend fun deleteAllVideos()

    @Query("SELECT * FROM audios")
    fun getAllAudios(): Flow<List<AudioModel>>

    @Query("SELECT * FROM audios")
    suspend fun getAudiosOnce(): List<AudioModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudios(audios: List<AudioModel>)

    @Update
    suspend fun updateAudios(audios: List<AudioModel>)

    @Delete
    suspend fun deleteAudios(audios: List<AudioModel>)

    @Query("DELETE FROM audios WHERE uri IN (:uris)")
    suspend fun deleteAudiosByUri(uris: List<String>)

    @Query("DELETE FROM audios")
    suspend fun deleteAllAudios()

    @Query("SELECT treeJson FROM cached_trees WHERE id = :id")
    fun getCachedTree(id: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedTree(tree: CachedTree)

    @Query("DELETE FROM cached_trees WHERE id = :id")
    suspend fun deleteCachedTree(id: String)

    @Query("SELECT * FROM downloaded_media ORDER BY createdAt DESC")
    fun getDownloadedMediaFlow(): Flow<List<DownloadedMedia>>

    @Query("SELECT * FROM downloaded_media ORDER BY createdAt DESC")
    suspend fun getDownloadedMediaOnce(): List<DownloadedMedia>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedMedia(media: DownloadedMedia)

    @Query("DELETE FROM downloaded_media WHERE uri = :uri")
    suspend fun deleteDownloadedMedia(uri: String)

    @Query("DELETE FROM downloaded_media")
    suspend fun clearDownloadedMedia()

    @Query("SELECT * FROM play_stats WHERE day >= :fromDay ORDER BY playCount DESC")
    fun getPlayStatsSinceFlow(fromDay: String): Flow<List<PlayStat>>

    @Query("SELECT * FROM play_stats WHERE day = :day AND mediaUri = :mediaUri LIMIT 1")
    suspend fun getPlayStat(day: String, mediaUri: String): PlayStat?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayStat(stat: PlayStat)

    @Query("DELETE FROM play_stats")
    suspend fun clearPlayStats()
}

@Immutable
@Entity(tableName = "cached_trees")
data class CachedTree(
    @PrimaryKey val id: String,
    val treeJson: String
)

@TypeConverters(Converters::class)
@Database(entities = [Playlist::class, PlaylistItem::class, RecentPlayback::class, VideoModel::class, AudioModel::class, CachedTree::class, DownloadedMedia::class, PlayStat::class], version = 13, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `videos` (`id` INTEGER NOT NULL, `uri` TEXT NOT NULL, `name` TEXT NOT NULL, `duration` INTEGER NOT NULL, `size` INTEGER NOT NULL, `path` TEXT NOT NULL, PRIMARY KEY(`id`))")
                database.execSQL("CREATE TABLE IF NOT EXISTS `audios` (`id` INTEGER NOT NULL, `albumId` INTEGER NOT NULL, `uri` TEXT NOT NULL, `name` TEXT NOT NULL, `artist` TEXT NOT NULL, `album` TEXT NOT NULL, `duration` INTEGER NOT NULL, `size` INTEGER NOT NULL, `path` TEXT NOT NULL, PRIMARY KEY(`id`))")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `cached_trees` (`id` TEXT NOT NULL, `treeJson` TEXT NOT NULL, PRIMARY KEY(`id`))")
            }
        }

        internal val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `downloaded_media` (" +
                        "`uri` TEXT NOT NULL, `videoId` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                        "`channel` TEXT NOT NULL, `thumbnailUrl` TEXT, `kind` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`uri`))",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_downloaded_media_createdAt` " +
                        "ON `downloaded_media` (`createdAt`)",
                )
            }
        }

        internal val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `play_stats` (" +
                        "`day` TEXT NOT NULL, `mediaUri` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                        "`artist` TEXT, `isVideo` INTEGER NOT NULL, `playCount` INTEGER NOT NULL, " +
                        "`lastPlayed` INTEGER NOT NULL, PRIMARY KEY(`day`, `mediaUri`))",
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations(MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
