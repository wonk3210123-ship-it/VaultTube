package com.mohamedaminelouati.oplayer.data.lyrics

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Rol de la voz que canta una linea (para respetar su posicion en pantalla). */
enum class LyricRole {
    NONE,
    MAIN,
    CHORUS,
    SECONDARY,
}

data class LyricLine(
    val timeMs: Long,
    val text: String,
    val role: LyricRole = LyricRole.NONE,
)

data class Lyrics(
    val lines: List<LyricLine>,
    val synced: Boolean,
)

/**
 * Letras de LRCLIB (API pública y gratuita): primero busca la version
 * sincronizada y, si no existe, la plana. Guarda una copia local por pista
 * para no volver a pedirla.
 */
object LyricsClient {

    private const val BASE = "https://lrclib.net/api"

    private val http = OkHttpClient.Builder().build()

    suspend fun fetch(
        context: Context,
        title: String,
        artist: String,
        durationSeconds: Int,
    ): Lyrics? = withContext(Dispatchers.IO) {
        val cacheFile = cacheFile(context, title, artist)
        if (cacheFile.exists()) {
            val cached = runCatching { cacheFile.readText() }.getOrNull()
            if (!cached.isNullOrBlank()) return@withContext parseLrcOrPlain(cached, cached)
        }
        val raw = search(title, artist) ?: return@withContext null
        val parsed = parseLrcOrPlain(raw, raw)
        if (parsed != null) {
            runCatching { cacheFile.parentFile?.mkdirs(); cacheFile.writeText(raw) }
        }
        parsed
    }

    fun cachedOnly(context: Context, title: String, artist: String): Lyrics? {
        val file = cacheFile(context, title, artist)
        if (!file.exists()) return null
        val text = runCatching { file.readText() }.getOrNull() ?: return null
        return parseLrcOrPlain(text, text)
    }

    fun saveLocal(context: Context, title: String, artist: String, lrc: String) {
        val file = cacheFile(context, title, artist)
        runCatching {
            file.parentFile?.mkdirs()
            file.writeText(lrc)
        }
    }

    private fun search(title: String, artist: String): String? {
        val query = okhttp3.HttpUrl.Builder()
            .scheme("https")
            .host("lrclib.net")
            .addPathSegments("api/get")
            .addQueryParameter("track_name", title)
            .addQueryParameter("artist_name", artist)
            .build()
        val request = Request.Builder().url(query).header("User-Agent", "VaultTube/1.0").build()
        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful || body.isBlank()) return null
            val json = runCatching { org.json.JSONObject(body) }.getOrNull() ?: return null
            return json.optString("syncedLyrics").takeIf { it.isNotBlank() }
                ?: json.optString("plainLyrics").takeIf { it.isNotBlank() }
        }
    }

    private fun parseLrcOrPlain(syncedCandidate: String?, raw: String): Lyrics? {
        val text = syncedCandidate ?: raw
        if (text.isBlank()) return null
        val lines = parseLrc(text)
        return if (lines.isNotEmpty()) {
            Lyrics(lines, synced = true)
        } else {
            val plain = parsePlain(raw)
            if (plain.isEmpty()) null else Lyrics(plain, synced = false)
        }
    }

    private val lrcRegex = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?](.*)")
    private val sectionRegex = Regex(
        "^\\s*[\\[(]?\\s*(coro|chorus|estribillo|principal|main|solo|voz\\s*\\d+|segunda\\s+voz|tercera\\s+voz|voces|background|backing)\\s*[\\])]?\\s*:?\\s*$",
        RegexOption.IGNORE_CASE,
    )
    private val roleTokens = listOf(
        "coro", "chorus", "estribillo", "principal", "main", "solo",
        "voz 1", "voz 2", "voz 3", "segunda voz", "tercera voz", "voces", "background", "backing",
    )

    private fun roleForName(name: String): LyricRole {
        val lower = name.lowercase()
        return when {
            lower.contains("coro") || lower.contains("chorus") || lower.contains("estribillo") -> LyricRole.CHORUS
            lower.contains("principal") || lower.contains("main") || lower.contains("solo") ||
                lower == "voz 1" -> LyricRole.MAIN
            else -> LyricRole.SECONDARY
        }
    }

    private fun stripRolePrefix(content: String): Pair<LyricRole, String>? {
        val trimmed = content.trim()
        val lower = trimmed.lowercase()
        for (token in roleTokens) {
            val rest = when {
                lower.startsWith("[$token]") -> trimmed.substring(token.length + 2)
                lower.startsWith("($token)") -> trimmed.substring(token.length + 2)
                lower.startsWith("$token:") -> trimmed.substring(token.length + 1)
                else -> null
            }
            if (rest != null) {
                return roleForName(token) to rest.trim()
            }
        }
        return null
    }

    private fun roleForContent(content: String, inherited: LyricRole): Pair<LyricRole, String> {
        val prefixed = stripRolePrefix(content)
        if (prefixed != null) return prefixed
        val trimmed = content.trim()
        if (trimmed.length > 1 && trimmed.startsWith("(") && trimmed.endsWith(")")) {
            return LyricRole.SECONDARY to trimmed
        }
        return inherited to trimmed
    }

    private fun parseLrc(text: String): List<LyricLine> {
        val out = mutableListOf<LyricLine>()
        var currentRole = LyricRole.NONE
        text.lines().forEach { line ->
            val trimmed = line.trim()
            sectionRegex.matchEntire(trimmed)?.let { section ->
                currentRole = roleForName(section.groupValues[1])
                return@forEach
            }
            val match = lrcRegex.find(line) ?: return@forEach
            val minutes = match.groupValues[1].toLongOrNull() ?: return@forEach
            val seconds = match.groupValues[2].toLongOrNull() ?: return@forEach
            val fractionRaw = match.groupValues[3]
            val millis = when (fractionRaw.length) {
                0 -> 0L
                1 -> fractionRaw.toLong() * 100
                2 -> fractionRaw.toLong() * 10
                else -> fractionRaw.take(3).toLong()
            }
            val rawContent = match.groupValues[4]
            val (role, content) = roleForContent(rawContent, currentRole)
            if (content.isNotEmpty()) {
                out.add(LyricLine(minutes * 60_000 + seconds * 1_000 + millis, content, role))
            }
        }
        return out.sortedBy { it.timeMs }
    }

    private fun parsePlain(raw: String): List<LyricLine> {
        val out = mutableListOf<LyricLine>()
        var currentRole = LyricRole.NONE
        raw.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach
            sectionRegex.matchEntire(trimmed)?.let { section ->
                currentRole = roleForName(section.groupValues[1])
                return@forEach
            }
            val (role, content) = roleForContent(trimmed, currentRole)
            if (content.isNotEmpty()) {
                out.add(LyricLine(-1L, content, role))
            }
        }
        return out
    }

    private fun cacheFile(context: Context, title: String, artist: String): File {
        val safe = ("$artist-$title").replace(Regex("[^a-zA-Z0-9]"), "_").take(80)
        return File(File(context.filesDir, "lyrics"), "$safe.lrc")
    }
}
