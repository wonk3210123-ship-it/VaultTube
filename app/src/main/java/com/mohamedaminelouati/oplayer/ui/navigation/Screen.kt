package com.mohamedaminelouati.oplayer.ui.navigation

import android.util.Base64
import com.google.gson.Gson
import com.mohamedaminelouati.oplayer.util.MediaUtils

data class RemotePlayback(
    val url: String = "",
    val title: String? = null,
    val artist: String? = null,
    val artworkUrl: String? = null,
    val videoId: String? = null,
    val channelId: String? = null,
    val isMusic: Boolean = false,
    val isMerge: Boolean = false,
    val duration: String? = null,
    // Bloque D: datos visibles en la cabecera del reproductor.
    val views: String? = null,
    val published: String? = null,
)

sealed class Screen(val route: String) {
    object Main : Screen("main?tab={tab}") {
        fun createRoute(tab: String?) = if (tab != null) "main?tab=$tab" else "main"
    }
    object Player : Screen("player/{videoUri}?from={from}&pos={pos}") {
        fun createRoute(videoUri: String, from: String? = null, pos: Long = -1L) = 
            "player/${MediaUtils.safeEncodeUri(videoUri)}" + (if (from != null) "?from=$from" else "?from=none") + "&pos=$pos"
    }
    object AudioPlayer : Screen("audio_player/{audioUri}?from={from}&pos={pos}") {
        fun createRoute(audioUri: String, from: String? = null, pos: Long = -1L) = 
            "audio_player/${MediaUtils.safeEncodeUri(audioUri)}" + (if (from != null) "?from=$from" else "?from=none") + "&pos=$pos"
    }

    private object RemoteCodec {
        private val FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING

        fun encode(payload: RemotePlayback): String {
            val json = Gson().toJson(payload)
            return Base64.encodeToString(json.toByteArray(Charsets.UTF_8), FLAGS)
        }

        fun decode(raw: String): RemotePlayback? = try {
            val json = String(Base64.decode(raw, FLAGS), Charsets.UTF_8)
            Gson().fromJson(json, RemotePlayback::class.java)
        } catch (t: Throwable) {
            null
        }
    }

    /**
     * Reproductor para enlaces remotos (YouTube). La URL firmada se pasa en
     * Base64 URL-safe para no romper sus escapes (`%3D`, `%2F`) al navegar.
     */
    object Remote : Screen("remote/{payload}") {
        fun createRoute(
            url: String,
            title: String? = null,
            artist: String? = null,
            artworkUrl: String? = null,
            videoId: String? = null,
            channelId: String? = null,
            isMerge: Boolean = false,
            duration: String? = null,
            views: String? = null,
            published: String? = null,
        ): String {
            val payload = RemoteCodec.encode(
                RemotePlayback(
                    url = url,
                    title = title,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    videoId = videoId,
                    channelId = channelId,
                    isMusic = false,
                    isMerge = isMerge,
                    duration = duration,
                    views = views,
                    published = published,
                ),
            )
            return "remote/$payload"
        }

        fun decode(payload: String): RemotePlayback? = RemoteCodec.decode(payload)
    }

    /** Pantalla de música para YouTube Music: carátula y controles, sin vídeo. */
    object MusicRemote : Screen("music_remote/{payload}") {
        fun createRoute(
            url: String,
            title: String? = null,
            artist: String? = null,
            artworkUrl: String? = null,
            videoId: String? = null,
            channelId: String? = null,
            duration: String? = null,
        ): String {
            val payload = RemoteCodec.encode(
                RemotePlayback(
                    url = url,
                    title = title,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    videoId = videoId,
                    channelId = channelId,
                    isMusic = true,
                    isMerge = false,
                    duration = duration,
                ),
            )
            return "music_remote/$payload"
        }

        fun decode(payload: String): RemotePlayback? = RemoteCodec.decode(payload)
    }

    object Settings : Screen("settings")

    object Downloads : Screen("downloads")
}
