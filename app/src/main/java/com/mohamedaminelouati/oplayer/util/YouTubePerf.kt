package com.mohamedaminelouati.oplayer.util

import android.util.Log
import java.util.concurrent.ConcurrentHashMap

/**
 * F1-F (US-20): marca t0 (toque) → t1 (metadatos/stream) → t2 (listo) → t3
 * (reproduciendo) para medir la sensación de app nativa en YouTube.
 */
object YouTubePerf {

    private const val TAG = "VT_PERF"
    private val starts = ConcurrentHashMap<String, Long>()
    private val stages = ConcurrentHashMap<String, MutableMap<String, Long>>()

    fun start(videoId: String) {
        val now = System.currentTimeMillis()
        starts[videoId] = now
        stages[videoId] = mutableMapOf("t0" to now)
        Log.i(TAG, "$videoId t0 toque")
    }

    fun mark(videoId: String, stage: String) {
        val start = starts[videoId] ?: return
        val map = stages.getOrPut(videoId) { mutableMapOf() }
        if (map.containsKey(stage)) return
        val now = System.currentTimeMillis()
        map[stage] = now
        Log.i(TAG, "$videoId $stage +${now - start} ms")
    }

    fun snapshot(videoId: String): Map<String, Long> = stages[videoId]?.toMap().orEmpty()
}
