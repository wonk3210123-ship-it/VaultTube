package com.mohamedaminelouati.oplayer.ui.navigation

import com.mohamedaminelouati.oplayer.util.MediaUtils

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
        fun createRoute(url: String): String {
            val payload = android.util.Base64.encodeToString(
                url.toByteArray(Charsets.UTF_8),
                android.util.Base64.URL_SAFE or
                    android.util.Base64.NO_WRAP or
                    android.util.Base64.NO_PADDING,
            )
            return "remote/$payload"
        }

        fun decode(payload: String): String = try {
            String(
                android.util.Base64.decode(
                    payload,
                    android.util.Base64.URL_SAFE or
                        android.util.Base64.NO_WRAP or
                        android.util.Base64.NO_PADDING,
                ),
                Charsets.UTF_8,
            )
        } catch (t: Throwable) {
            ""
        }
    }

    object Settings : Screen("settings")
}
