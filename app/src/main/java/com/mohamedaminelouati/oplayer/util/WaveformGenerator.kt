package com.mohamedaminelouati.oplayer.util

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max

/**
 * Calcula una forma de onda aproximada de un archivo local leyendo sus muestras
 * de audio. Se cachea por URI; en streaming devuelve una lista vacía.
 */
object WaveformGenerator {

    private const val BAR_COUNT = 80
    private val cache = android.util.LruCache<String, List<Float>>(12)

    fun cached(uri: String): List<Float>? = cache.get(uri)

    fun generate(context: Context, uriString: String): List<Float> {
        if (uriString.isBlank()) return emptyList()
        cache.get(uriString)?.let { return it }
        if (uriString.startsWith("http", ignoreCase = true)) return emptyList()

        val bars = runCatching { extractBars(context, Uri.parse(uriString)) }.getOrDefault(emptyList())
        if (bars.isNotEmpty()) cache.put(uriString, bars)
        return bars
    }

    private fun extractBars(context: Context, uri: Uri): List<Float> {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, uri, null)
            val trackIndex = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: return emptyList()
            extractor.selectTrack(trackIndex)
            val format = extractor.getTrackFormat(trackIndex)
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION)
            } else {
                0L
            }

            val bucketUs = if (durationUs > 0) max(1L, durationUs / BAR_COUNT) else 0L
            val amplitudes = FloatArray(BAR_COUNT)
            val counts = IntArray(BAR_COUNT)
            val buffer = ByteBuffer.allocateDirect(64 * 1024).order(ByteOrder.nativeOrder())
            var lastBucket = -1

            while (true) {
                val size = extractor.readSampleData(buffer, 0)
                if (size < 0) break
                val timeUs = extractor.sampleTime
                val bucket = if (bucketUs > 0) {
                    ((timeUs.coerceAtLeast(0)) / bucketUs).toInt().coerceIn(0, BAR_COUNT - 1)
                } else {
                    (abs(timeUs) % BAR_COUNT).toInt()
                }
                if (bucket != lastBucket) lastBucket = bucket
                buffer.position(0)
                buffer.limit(size)
                var peak = 0
                val shorts = size / 2
                if (shorts > 0) {
                    for (i in 0 until shorts) {
                        val sample = abs(buffer.short.toInt())
                        if (sample > peak) peak = sample
                    }
                } else {
                    for (i in 0 until size) {
                        val sample = abs(buffer.get(i).toInt())
                        if (sample > peak) peak = sample
                    }
                }
                amplitudes[bucket] = max(amplitudes[bucket], peak.toFloat())
                counts[bucket] += 1
                extractor.advance()
            }

            val maxPeak = amplitudes.maxOrNull()?.takeIf { it > 0f } ?: return emptyList()
            amplitudes.map { (it / maxPeak).coerceIn(0.05f, 1f) }
        } finally {
            runCatching { extractor.release() }
        }
    }
}
