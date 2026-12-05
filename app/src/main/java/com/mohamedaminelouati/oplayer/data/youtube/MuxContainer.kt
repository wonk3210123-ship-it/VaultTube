package com.mohamedaminelouati.oplayer.data.youtube

/**
 * Decide en qué contenedor se pueden unir una pista de vídeo y otra de audio.
 * MediaMuxer solo admite MP4 para H.264 + AAC y WebM para VP8/VP9/AV1 + Opus/Vorbis.
 */
object MuxContainer {

    enum class Format { MP4, WEBM }

    private val WEBM_VIDEO = setOf(
        "video/vp8",
        "video/vp9",
        "video/av01",
        "video/x-vnd.on2.vp8",
        "video/x-vnd.on2.vp9",
    )
    private val WEBM_AUDIO = setOf("audio/opus", "audio/vorbis")

    fun formatFor(videoMime: String, audioMime: String): Format? = when {
        videoMime == "video/avc" && audioMime == "audio/mp4a-latm" -> Format.MP4
        videoMime in WEBM_VIDEO && audioMime in WEBM_AUDIO -> Format.WEBM
        else -> null
    }

    fun suffix(format: Format): String = when (format) {
        Format.MP4 -> "mp4"
        Format.WEBM -> "webm"
    }
}
