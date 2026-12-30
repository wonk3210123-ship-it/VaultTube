package com.mohamedaminelouati.oplayer.data.youtube

import java.util.concurrent.ConcurrentHashMap

/**
 * F1-F (US-20): prefetch del siguiente track/búsqueda al 25–35 % del actual.
 * Guarda el StreamResult resuelto unos minutos para que al pulsar «siguiente»
 * no se repita la resolución de red.
 */
object YouTubeStreamPrefetch {

    private data class Entry(val result: StreamResult, val storedAt: Long)

    private const val TTL_MS = 3 * 60 * 1000L
    private val cache = ConcurrentHashMap<String, Entry>()

    private fun key(videoId: String, audioOnly: Boolean): String =
        "$videoId:${if (audioOnly) "audio" else "video"}"

    fun consume(videoId: String, audioOnly: Boolean): StreamResult? {
        val entry = cache[key(videoId, audioOnly)] ?: return null
        if (System.currentTimeMillis() - entry.storedAt > TTL_MS) {
            cache.remove(key(videoId, audioOnly))
            return null
        }
        return entry.result
    }

    fun prefetch(videoId: String, audioOnly: Boolean) {
        if (videoId.isBlank()) return
        val k = key(videoId, audioOnly)
        val existing = cache[k]
        if (existing != null && System.currentTimeMillis() - existing.storedAt <= TTL_MS) return
        val result = runCatching { InnerTubeClient.resolveStream(videoId, audioOnly) }.getOrNull() ?: return
        if (result is StreamResult.Failure) return
        cache[k] = Entry(result, System.currentTimeMillis())
        // Limpieza sencilla para no crecer sin límite.
        if (cache.size > 12) {
            val oldest = cache.entries.minByOrNull { it.value.storedAt } ?: return
            cache.remove(oldest.key)
        }
    }
}
