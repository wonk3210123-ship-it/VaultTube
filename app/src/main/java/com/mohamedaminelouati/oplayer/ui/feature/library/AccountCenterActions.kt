package com.mohamedaminelouati.oplayer.ui.feature.library

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.room.withTransaction
import com.mohamedaminelouati.oplayer.data.AppDao
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.Favorite
import com.mohamedaminelouati.oplayer.data.PlayStat
import com.mohamedaminelouati.oplayer.data.Playlist
import com.mohamedaminelouati.oplayer.data.PlaylistItem
import com.mohamedaminelouati.oplayer.data.YtSavedVideo
import com.mohamedaminelouati.oplayer.data.YtSubscription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Acciones reales del Centro de cuentas (SOL-2026-12-12-022).
 *
 * Respaldo completo de la biblioteca del usuario (listas, items, favoritos, suscripciones,
 * guardados e historial de reproduccion) en un JSON que se puede importar en otro telefono.
 */
object AccountCenterActions {

    private const val BACKUP_VERSION = 1

    suspend fun exportBackup(context: Context, dao: AppDao): String? = withContext(Dispatchers.IO) {
        runCatching {
            val playlistItems = mutableListOf<PlaylistItem>()
            val playlists = dao.getAllPlaylistsFlow().firstValue()
            // El DAO no expone todos los items de golpe; se leen lista a lista.
            playlists.forEach { playlist ->
                playlistItems += dao.getPlaylistItemsFlow(playlist.id).firstValue()
            }
            val payload = JSONObject().apply {
                put("app", "VaultTube")
                put("version", BACKUP_VERSION)
                put("exportedAt", System.currentTimeMillis())
                put("playlists", playlists.toJson { p ->
                    JSONObject().put("id", p.id).put("name", p.name).put("createdAt", p.createdAt)
                })
                put("playlistItems", playlistItems.toJson { item ->
                    JSONObject()
                        .put("playlistId", item.playlistId)
                        .put("mediaUri", item.mediaUri)
                        .put("mediaType", item.mediaType)
                        .put("addedAt", item.addedAt)
                })
                put("favorites", dao.getFavoritesFlow().firstValue().toJson { fav ->
                    JSONObject()
                        .put("mediaUri", fav.mediaUri)
                        .put("title", fav.title)
                        .put("artist", fav.artist)
                        .put("artworkUri", fav.artworkUri)
                        .put("isVideo", fav.isVideo)
                        .put("addedAt", fav.addedAt)
                })
                put("subscriptions", dao.getSubscriptionsFlow().firstValue().toJson { sub ->
                    JSONObject()
                        .put("channelId", sub.channelId)
                        .put("name", sub.name)
                        .put("avatarUrl", sub.avatarUrl)
                        .put("subscribedAt", sub.subscribedAt)
                        .put("lastSeenVideoId", sub.lastSeenVideoId)
                })
                put("savedVideos", dao.getSavedVideosFlow().firstValue().toJson { saved ->
                    JSONObject()
                        .put("videoId", saved.videoId)
                        .put("title", saved.title)
                        .put("channel", saved.channel)
                        .put("thumbnailUrl", saved.thumbnailUrl)
                        .put("duration", saved.duration)
                        .put("addedAt", saved.addedAt)
                })
                put("playStats", dao.getMostPlayedFlow(2000).firstValue().toJson { stat ->
                    JSONObject()
                        .put("day", stat.day)
                        .put("mediaUri", stat.mediaUri)
                        .put("title", stat.title)
                        .put("artist", stat.artist)
                        .put("isVideo", stat.isVideo)
                        .put("playCount", stat.playCount)
                        .put("lastPlayed", stat.lastPlayed)
                        .put("durationMs", stat.durationMs)
                        .put("artworkUri", stat.artworkUri)
                        .put("albumId", stat.albumId)
                })
            }
            writeJsonToDownloads(context, payload)
        }.getOrNull()
    }

    /** Devuelve cuantos registros se importaron, o null si el archivo no era valido. */
    suspend fun importBackup(context: Context, database: AppDatabase, uri: Uri): Int? =
        withContext(Dispatchers.IO) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use {
                    it.readBytes().toString(Charsets.UTF_8)
                } ?: return@runCatching null
                val root = JSONObject(text)
                if (root.optString("app") != "VaultTube") return@runCatching null
                val dao = database.appDao()
                var imported = 0
                database.withTransaction {
                    root.optJSONArray("playlists")?.forEachObject { obj ->
                        dao.insertPlaylist(
                            Playlist(
                                id = obj.optInt("id"),
                                name = obj.optString("name"),
                                createdAt = obj.optLong("createdAt"),
                            ),
                        )
                        imported++
                    }
                    root.optJSONArray("playlistItems")?.forEachObject { obj ->
                        dao.insertPlaylistItem(
                            PlaylistItem(
                                playlistId = obj.optInt("playlistId"),
                                mediaUri = obj.optString("mediaUri"),
                                mediaType = obj.optString("mediaType", "audio"),
                                addedAt = obj.optLong("addedAt"),
                            ),
                        )
                        imported++
                    }
                    root.optJSONArray("favorites")?.forEachObject { obj ->
                        dao.addFavorite(
                            Favorite(
                                mediaUri = obj.optString("mediaUri"),
                                title = obj.optString("title"),
                                artist = obj.optString("artist").takeIf { it.isNotBlank() },
                                artworkUri = obj.optString("artworkUri").takeIf { it.isNotBlank() },
                                isVideo = obj.optBoolean("isVideo"),
                                addedAt = obj.optLong("addedAt"),
                            ),
                        )
                        imported++
                    }
                    root.optJSONArray("subscriptions")?.forEachObject { obj ->
                        dao.upsertSubscription(
                            YtSubscription(
                                channelId = obj.optString("channelId"),
                                name = obj.optString("name"),
                                avatarUrl = obj.optString("avatarUrl").takeIf { it.isNotBlank() },
                                subscribedAt = obj.optLong("subscribedAt"),
                                lastSeenVideoId = obj.optString("lastSeenVideoId").takeIf { it.isNotBlank() },
                            ),
                        )
                        imported++
                    }
                    root.optJSONArray("savedVideos")?.forEachObject { obj ->
                        dao.upsertSavedVideo(
                            YtSavedVideo(
                                videoId = obj.optString("videoId"),
                                title = obj.optString("title"),
                                channel = obj.optString("channel"),
                                thumbnailUrl = obj.optString("thumbnailUrl").takeIf { it.isNotBlank() },
                                duration = obj.optString("duration").takeIf { it.isNotBlank() },
                                addedAt = obj.optLong("addedAt"),
                            ),
                        )
                        imported++
                    }
                    root.optJSONArray("playStats")?.forEachObject { obj ->
                        dao.upsertPlayStat(
                            PlayStat(
                                day = obj.optString("day"),
                                mediaUri = obj.optString("mediaUri"),
                                title = obj.optString("title"),
                                artist = obj.optString("artist").takeIf { it.isNotBlank() },
                                isVideo = obj.optBoolean("isVideo"),
                                playCount = obj.optInt("playCount"),
                                lastPlayed = obj.optLong("lastPlayed"),
                                durationMs = obj.optLong("durationMs"),
                                artworkUri = obj.optString("artworkUri").takeIf { it.isNotBlank() },
                                albumId = obj.optLong("albumId").takeIf { obj.has("albumId") && !obj.isNull("albumId") },
                            ),
                        )
                        imported++
                    }
                }
                imported
            }.getOrNull()
        }

    fun cacheSizeBytes(context: Context): Long = directorySize(context.cacheDir) +
        (context.externalCacheDir?.let { directorySize(it) } ?: 0L)

    fun clearCache(context: Context): Long {
        val before = cacheSizeBytes(context)
        context.cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        return before
    }

    private fun directorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun writeJsonToDownloads(context: Context, payload: JSONObject): String? {
        val name = "vaulttube-backup-" +
            SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json"
        val bytes = payload.toString(2).toByteArray(Charsets.UTF_8)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/VaultTube")
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return null
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return null
            return "Descargas/VaultTube/$name"
        }
        val dir = File(context.getExternalFilesDir(null), "backups").apply { mkdirs() }
        val file = File(dir, name)
        file.writeBytes(bytes)
        return file.absolutePath
    }

    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.firstValue(): T = first()

    private fun <T> List<T>.toJson(mapper: (T) -> JSONObject): JSONArray =
        JSONArray().also { array -> forEach { array.put(mapper(it)) } }

    private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
        for (index in 0 until length()) {
            optJSONObject(index)?.let(block)
        }
    }
}
