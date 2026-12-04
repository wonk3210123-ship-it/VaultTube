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
)

sealed class Screen(val route: String) {
    object Main : Screen("main?tab={tab}") {
        fun createRoute(tab: String?) = if (tab != null) "main?tab=$tab" else "main"
    }
    object Home : Screen("home")
    object Player : Screen("player/{videoUri}?from={from}&pos={pos}") {
        fun createRoute(videoUri: String, from: String? = null, pos: Long = -1L) = 
            "player/${MediaUtils.safeEncodeUri(videoUri)}" + (if (from != null) "?from=$from" else "?from=none") + "&pos=$pos"
    }
    object AudioPlayer : Screen("audio_player/{audioUri}?from={from}&pos={pos}") {
        fun createRoute(audioUri: String, from: String? = null, pos: Long = -1L) = 
            "audio_player/${MediaUtils.safeEncodeUri(audioUri)}" + (if (from != null) "?from=$from" else "?from=none") + "&pos=$pos"
    }
    /**
     * Reproductor para enlaces remotos (YouTube). La URL firmada se pasa en
     * Base64 URL-safe para no romper sus escapes (`%3D`, `%2F`) al navegar.
     */
    object Remote : Screen("remote/{payload}") {
        private val FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING

        fun createRoute(
            url: String,
            title: String? = null,
            artist: String? = null,
            artworkUrl: String? = null,
            videoId: String? = null,
            channelId: String? = null,
        ): String {
            val json = Gson().toJson(RemotePlayback(url, title, artist, artworkUrl, videoId, channelId))
            val payload = Base64.encodeToString(json.toByteArray(Charsets.UTF_8), FLAGS)
            return "remote/$payload"
        }

        fun decode(payload: String): RemotePlayback? = try {
            val json = String(Base64.decode(payload, FLAGS), Charsets.UTF_8)
            Gson().fromJson(json, RemotePlayback::class.java)
        } catch (t: Throwable) {
            null
        }
    }

    object Settings : Screen("settings")

    object Downloads : Screen("downloads")
}
