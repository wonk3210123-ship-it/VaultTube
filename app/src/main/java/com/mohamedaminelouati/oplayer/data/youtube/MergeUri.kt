package com.mohamedaminelouati.oplayer.data.youtube

import com.google.gson.Gson
import java.util.Base64

/**
 * Empaqueta dos URLs (vídeo sin audio + audio) en un URI que el servicio de
 * reproducción reconoce y monta con MergingMediaSource.
 */
object MergeUri {

    private const val PREFIX = "vaulttube-merge://"
    private val FLAGS = Base64.getUrlEncoder().withoutPadding()

    private data class Payload(val video: String, val audio: String)

    fun encode(videoUrl: String, audioUrl: String): String {
        val json = Gson().toJson(Payload(videoUrl, audioUrl))
        return PREFIX + FLAGS.encodeToString(json.toByteArray(Charsets.UTF_8))
    }

    fun isMerge(uri: String?): Boolean = uri?.startsWith(PREFIX) == true

    fun decode(uri: String?): Pair<String, String>? {
        if (!isMerge(uri)) return null
        return try {
            val json = String(Base64.getUrlDecoder().decode(uri!!.removePrefix(PREFIX)), Charsets.UTF_8)
            val payload = Gson().fromJson(json, Payload::class.java)
            if (payload.video.isBlank() || payload.audio.isBlank()) null else payload.video to payload.audio
        } catch (t: Throwable) {
            null
        }
    }
}
