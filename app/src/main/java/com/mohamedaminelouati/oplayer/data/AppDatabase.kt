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
    val createdAt: Long = System.currentTimeMillis(),
    val sizeBytes: Long = 0L,
    val durationMs: Long = 0L,
)

/** Fila de la cola de descargas; sobrevive al cierre de la app. */
@Immutable
@Entity(tableName = "download_tasks")
data class DownloadTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String?,
    val kind: String,
    val quality: String,
    val url: String,
    val audioUrl: String? = null,
    val suffix: String,
    val mime: String,
    val audioSuffix: String? = null,
    val sizeBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val status: String = STATUS_PENDING,
    val error: String? = null,
    val album: String = "YouTube",
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_RUNNING = "running"
        const val STATUS_DONE = "done"
        const val STATUS_FAILED = "failed"
        const val STATUS_CANCELED = "canceled"
    }
}

/** Marca de tiempo con nombre dentro de una pista. */
@Immutable
@Entity(tableName = "track_bookmarks", indices = [Index("mediaUri")])
data class TrackBookmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mediaUri: String,
    val title: String,
    val positionMs: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * VT-223 / VT-512: favoritos del usuario.
 *
 * Se guarda la URI tal cual la usa el reproductor (la misma clave que
 * `recent_playback`), mas los datos minimos para pintar la lista sin resolver
 * caratulas al vuelo.
 */
@Immutable
@Entity(tableName = "favorites", indices = [Index("addedAt")])
data class Favorite(
    @PrimaryKey val mediaUri: String,
    val title: String,
    val artist: String? = null,
    val artworkUri: String? = null,
    val isVideo: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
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
    val lastPlayed: Long = System.currentTimeMillis(),
    val durationMs: Long = 0L,
    /** Caratula resuelta al registrar la reproduccion; null si no habia. */
    val artworkUri: String? = null,
    /** Album local, para resolver la caratula con albumArtUri cuando falta la anterior. */
    val albumId: Long? = null,
)

@Immutable
@Entity(tableName = "yt_subscriptions")
data class YtSubscription(
    @PrimaryKey val channelId: String,
    val name: String,
    val avatarUrl: String? = null,
    val subscribedAt: Long = System.currentTimeMillis(),
    val lastSeenVideoId: String? = null,
)

@Immutable
@Entity(tableName = "yt_saved_videos", indices = [Index("addedAt")])
data class YtSavedVideo(
    @PrimaryKey val videoId: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String? = null,
    val duration: String? = null,
    val addedAt: Long = System.currentTimeMillis(),
)

@Immutable
@Entity(tableName = "yt_channel_updates", indices = [Index("seen"), Index("publishedAt")])
data class YtChannelUpdate(
    @PrimaryKey val videoId: String,
    val channelId: String,
    val channelName: String,
    val title: String,
    val thumbnailUrl: String? = null,
    val publishedAt: Long = System.currentTimeMillis(),
    val seen: Boolean = false,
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

    // VT-223 / VT-512: favoritos
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getFavoritesFlow(): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE mediaUri = :mediaUri LIMIT 1")
    fun isFavoriteFlow(mediaUri: String): Flow<Favorite?>

    @Query("SELECT mediaUri FROM favorites")
    fun getFavoriteUrisFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE mediaUri = :mediaUri")
    suspend fun removeFavorite(mediaUri: String)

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

    @Query("SELECT * FROM download_tasks ORDER BY createdAt ASC")
    fun getDownloadTasksFlow(): Flow<List<DownloadTask>>

    @Query("SELECT * FROM download_tasks WHERE status IN ('pending','running') ORDER BY createdAt ASC")
    suspend fun getActiveDownloadTasks(): List<DownloadTask>

    @Query("SELECT * FROM download_tasks WHERE id = :id")
    suspend fun getDownloadTask(id: Long): DownloadTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadTask(task: DownloadTask): Long

    @Query("UPDATE download_tasks SET status = :status, downloadedBytes = :downloadedBytes, sizeBytes = :sizeBytes WHERE id = :id")
    suspend fun updateDownloadProgress(id: Long, status: String, downloadedBytes: Long, sizeBytes: Long)

    @Query("UPDATE download_tasks SET status = :status, error = :error WHERE id = :id")
    suspend fun updateDownloadStatus(id: Long, status: String, error: String?)

    @Query("DELETE FROM download_tasks WHERE id = :id")
    suspend fun deleteDownloadTask(id: Long)

    @Query("DELETE FROM download_tasks WHERE status IN ('done','failed','canceled')")
    suspend fun clearFinishedDownloadTasks()

    @Query("SELECT * FROM track_bookmarks WHERE mediaUri = :mediaUri ORDER BY positionMs ASC")
    fun getBookmarksFlow(mediaUri: String): Flow<List<TrackBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: TrackBookmark)

    @Query("DELETE FROM track_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    @Query("SELECT * FROM play_stats WHERE day >= :fromDay ORDER BY playCount DESC")
    fun getPlayStatsSinceFlow(fromDay: String): Flow<List<PlayStat>>

    @Query("SELECT * FROM play_stats WHERE day = :day AND mediaUri = :mediaUri LIMIT 1")
    suspend fun getPlayStat(day: String, mediaUri: String): PlayStat?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayStat(stat: PlayStat)

    @Query("DELETE FROM play_stats")
    suspend fun clearPlayStats()

    /**
     * Playlists inteligentes (VT-390 y bloque 4 de Lark): totales por pista para
     * ordenar por "mas reproducido" sin depender del periodo.
     */
    @Query(
        "SELECT mediaUri AS mediaUri, title AS title, artist AS artist, " +
            "MAX(isVideo) AS isVideo, SUM(playCount) AS playCount, " +
            "MAX(artworkUri) AS artworkUri, MAX(albumId) AS albumId, " +
            "MAX(durationMs) AS durationMs, MAX(lastPlayed) AS lastPlayed, " +
            "MIN(day) AS day " +
            "FROM play_stats GROUP BY mediaUri ORDER BY SUM(playCount) DESC LIMIT :limit"
    )
    fun getMostPlayedFlow(limit: Int = 100): Flow<List<PlayStat>>

    @Query("SELECT * FROM yt_subscriptions ORDER BY name COLLATE NOCASE ASC")
    fun getSubscriptionsFlow(): Flow<List<YtSubscription>>

    @Query("SELECT * FROM yt_subscriptions")
    suspend fun getSubscriptionsOnce(): List<YtSubscription>

    @Query("SELECT * FROM yt_subscriptions WHERE channelId = :channelId LIMIT 1")
    suspend fun getSubscription(channelId: String): YtSubscription?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(subscription: YtSubscription)

    @Query("DELETE FROM yt_subscriptions WHERE channelId = :channelId")
    suspend fun deleteSubscription(channelId: String)

    @Query("SELECT * FROM yt_saved_videos ORDER BY addedAt DESC")
    fun getSavedVideosFlow(): Flow<List<YtSavedVideo>>

    @Query("SELECT * FROM yt_saved_videos WHERE videoId = :videoId LIMIT 1")
    suspend fun getSavedVideo(videoId: String): YtSavedVideo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedVideo(video: YtSavedVideo)

    @Query("DELETE FROM yt_saved_videos WHERE videoId = :videoId")
    suspend fun deleteSavedVideo(videoId: String)

    @Query("SELECT * FROM yt_channel_updates ORDER BY publishedAt DESC LIMIT 50")
    fun getChannelUpdatesFlow(): Flow<List<YtChannelUpdate>>

    @Query("SELECT COUNT(*) FROM yt_channel_updates WHERE seen = 0")
    fun getUnseenUpdateCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannelUpdate(update: YtChannelUpdate)

    @Query("UPDATE yt_channel_updates SET seen = 1")
    suspend fun markAllUpdatesSeen()

    @Query("SELECT * FROM play_stats WHERE day >= :fromDay AND mediaUri LIKE 'vaulttube://youtube/%' ORDER BY lastPlayed DESC LIMIT 30")
    fun getYouTubeStatsSinceFlow(fromDay: String): Flow<List<PlayStat>>
}

@Immutable
@Entity(tableName = "cached_trees")
data class CachedTree(
    @PrimaryKey val id: String,
    val treeJson: String
)

@TypeConverters(Converters::class)
@Database(entities = [Playlist::class, PlaylistItem::class, RecentPlayback::class, VideoModel::class, AudioModel::class, CachedTree::class, DownloadedMedia::class, PlayStat::class, YtSubscription::class, YtSavedVideo::class, YtChannelUpdate::class, DownloadTask::class, TrackBookmark::class, Favorite::class], version = 18, exportSchema = false)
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

        internal val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `play_stats` ADD COLUMN `durationMs` INTEGER NOT NULL DEFAULT 0")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `yt_subscriptions` (" +
                        "`channelId` TEXT NOT NULL, `name` TEXT NOT NULL, `avatarUrl` TEXT, " +
                        "`subscribedAt` INTEGER NOT NULL, `lastSeenVideoId` TEXT, PRIMARY KEY(`channelId`))",
                )
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `yt_saved_videos` (" +
                        "`videoId` TEXT NOT NULL, `title` TEXT NOT NULL, `channel` TEXT NOT NULL, " +
                        "`thumbnailUrl` TEXT, `duration` TEXT, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`videoId`))",
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS `index_yt_saved_videos_addedAt` ON `yt_saved_videos` (`addedAt`)")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `yt_channel_updates` (" +
                        "`videoId` TEXT NOT NULL, `channelId` TEXT NOT NULL, `channelName` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, `thumbnailUrl` TEXT, `publishedAt` INTEGER NOT NULL, " +
                        "`seen` INTEGER NOT NULL, PRIMARY KEY(`videoId`))",
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS `index_yt_channel_updates_seen` ON `yt_channel_updates` (`seen`)")
                database.execSQL("CREATE INDEX IF NOT EXISTS `index_yt_channel_updates_publishedAt` ON `yt_channel_updates` (`publishedAt`)")
            }
        }

        internal val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `downloaded_media` ADD COLUMN `sizeBytes` INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE `downloaded_media` ADD COLUMN `durationMs` INTEGER NOT NULL DEFAULT 0")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `download_tasks` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoId` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, `channel` TEXT NOT NULL, `thumbnailUrl` TEXT, " +
                        "`kind` TEXT NOT NULL, `quality` TEXT NOT NULL, `url` TEXT NOT NULL, " +
                        "`audioUrl` TEXT, `suffix` TEXT NOT NULL, `mime` TEXT NOT NULL, " +
                        "`audioSuffix` TEXT, `sizeBytes` INTEGER NOT NULL DEFAULT 0, " +
                        "`downloadedBytes` INTEGER NOT NULL DEFAULT 0, `status` TEXT NOT NULL, " +
                        "`error` TEXT, `album` TEXT NOT NULL DEFAULT 'YouTube', `createdAt` INTEGER NOT NULL)",
                )
            }
        }

        internal val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `track_bookmarks` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mediaUri` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, `positionMs` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_track_bookmarks_mediaUri` ON `track_bookmarks` (`mediaUri`)",
                )
            }
        }

        internal val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Columnas anulables: las filas ya existentes quedan en NULL y la
                // caratula se resuelve al vuelo cuando falta.
                database.execSQL("ALTER TABLE `play_stats` ADD COLUMN `artworkUri` TEXT")
                database.execSQL("ALTER TABLE `play_stats` ADD COLUMN `albumId` INTEGER")
            }
        }

        internal val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorites` (" +
                        "`mediaUri` TEXT NOT NULL, `title` TEXT NOT NULL, `artist` TEXT, " +
                        "`artworkUri` TEXT, `isVideo` INTEGER NOT NULL DEFAULT 0, " +
                        "`addedAt` INTEGER NOT NULL, PRIMARY KEY(`mediaUri`))",
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_favorites_addedAt` ON `favorites` (`addedAt`)",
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
                    .addMigrations(MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
