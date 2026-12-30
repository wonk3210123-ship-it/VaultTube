package com.mohamedaminelouati.oplayer.data.youtube

import android.content.Context
import java.io.File

/**
 * F1-F (US-20): capa L2 en disco para las respuestas de lectura de InnerTube.
 * Los archivos viven en cacheDir/yt_http con nombre = clave SHA-1; la fecha de
 * modificación hace de marca de tiempo para el stale-while-revalidate.
 */
class YouTubeHttpDiskCache(context: Context) : InnerTubeClient.HttpResponseStore {

    private val dir: File = File(context.applicationContext.cacheDir, "yt_http").apply {
        if (!exists()) mkdirs()
    }

    private fun fileFor(key: String): File = File(dir, key)

    override fun read(key: String): String? {
        val file = fileFor(key)
        if (!file.exists()) return null
        return runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
    }

    override fun ageMillis(key: String): Long {
        val file = fileFor(key)
        if (!file.exists()) return Long.MAX_VALUE
        return (System.currentTimeMillis() - file.lastModified()).coerceAtLeast(0L)
    }

    override fun write(key: String, value: String) {
        runCatching {
            if (!dir.exists()) dir.mkdirs()
            val target = fileFor(key)
            val tmp = File(dir, "$key.tmp")
            tmp.writeText(value, Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.delete()
                tmp.renameTo(target)
            }
            pruneIfNeeded()
        }
    }

    private fun pruneIfNeeded() {
        val files = dir.listFiles() ?: return
        if (files.size <= 400) return
        files.sortedBy { it.lastModified() }
            .take(files.size - 300)
            .forEach { it.delete() }
    }
}
