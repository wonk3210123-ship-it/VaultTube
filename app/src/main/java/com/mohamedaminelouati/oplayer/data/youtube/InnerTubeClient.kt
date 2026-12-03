package com.mohamedaminelouati.oplayer.data.youtube

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class YouTubeItem(
    val videoId: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String?,
    val duration: String?,
)

sealed interface StreamResult {
    data class Success(val url: String, val isHls: Boolean) : StreamResult
    data class Failure(val message: String) : StreamResult
}

/**
 * Cliente nativo de YouTube basado en el endpoint público de InnerTube.
 * No usa WebView: habla el mismo protocolo que la web de YouTube.
 */
object InnerTubeClient {

    private const val API_KEY = "AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8"
    private const val SEARCH_URL = "https://www.youtube.com/youtubei/v1/search"
    private const val MUSIC_SEARCH_URL = "https://music.youtube.com/youtubei/v1/search"
    private const val MUSIC_BROWSE_URL = "https://music.youtube.com/youtubei/v1/browse"

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .build()

    // ------------------------------- Búsqueda -------------------------------

    fun searchVideos(query: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("query", query)
        }
        val root = post("$SEARCH_URL?key=$API_KEY", body)
        val results = mutableListOf<YouTubeItem>()
        root.obj("contents")
            ?.obj("twoColumnSearchResultsRenderer")
            ?.obj("primaryContents")
            ?.obj("sectionListRenderer")
            ?.arr("contents")
            ?.forEach { section ->
                section.objOrNull()?.obj("itemSectionRenderer")?.arr("contents")?.forEach { item ->
                    val video = item.objOrNull()?.obj("videoRenderer") ?: return@forEach
                    parseVideoRenderer(video)?.let(results::add)
                }
            }
        return results
    }

    fun searchMusic(query: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("query", query)
        }
        val root = post("$MUSIC_SEARCH_URL?key=$API_KEY", body)
        val results = mutableListOf<YouTubeItem>()
        root.obj("contents")
            ?.obj("sectionListRenderer")
            ?.arr("contents")
            ?.forEach { section ->
                val shelf = section.objOrNull()?.obj("musicShelfRenderer") ?: return@forEach
                shelf.arr("contents")?.forEach { item ->
                    parseMusicRenderer(item.objOrNull())?.let(results::add)
                }
            }
        return results
    }

    // ------------------------------ Inicio ----------------------------------

    /** Inicio de YouTube Music: estantes de canciones y álbumes. */
    fun browseMusicHome(): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", "FEmusic_home")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val results = LinkedHashMap<String, YouTubeItem>()
        collectMusicRenderers(root, results)
        return results.values.toList()
    }

    private fun collectMusicRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int = 0,
    ) {
        if (element == null || depth > 40) return
        when {
            element.isJsonObject -> {
                val obj = element.asJsonObject
                if (obj.has("musicResponsiveListItemRenderer") || obj.has("musicTwoRowItemRenderer")) {
                    parseMusicRenderer(obj)?.let { out.putIfAbsent(it.videoId, it) }
                }
                obj.entrySet().forEach { (key, value) ->
                    if (key != "musicResponsiveListItemRenderer" && key != "musicTwoRowItemRenderer") {
                        collectMusicRenderers(value, out, depth + 1)
                    }
                }
            }
            element.isJsonArray -> element.asJsonArray.forEach {
                collectMusicRenderers(it, out, depth + 1)
            }
        }
    }

    // ---------------------------- Reproducción ------------------------------

    /**
     * NewPipe Extractor resuelve firmas y tokens; hablar InnerTube a pelo
     * devuelve LOGIN_REQUIRED por el chequeo anti-bot de YouTube.
     */
    fun resolveStream(videoId: String, audioOnly: Boolean = false): StreamResult =
        NewPipeResolver.resolve(videoId, audioOnly)

    // ------------------------------- HTTP -----------------------------------

    private fun post(url: String, body: JsonObject): JsonObject {
        val request = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Origin", "https://www.youtube.com")
            .header("Referer", "https://www.youtube.com/")
            .header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
            )
            .post(body.toString().toRequestBody(jsonType))
            .build()

        http.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("YouTube respondió ${response.code}")
            }
            return JsonParser.parseString(text).asJsonObject
        }
    }

    private fun webContext(clientName: String, clientVersion: String): JsonObject =
        contextWithClient(
            mapOf(
                "clientName" to clientName,
                "clientVersion" to clientVersion,
                "hl" to "es",
                "gl" to "ES",
            ),
        )

    private fun contextWithClient(values: Map<String, Any>): JsonObject {
        val client = JsonObject()
        values.forEach { (key, value) ->
            when (value) {
                is Int -> client.addProperty(key, value)
                else -> client.addProperty(key, value.toString())
            }
        }
        return JsonObject().apply { add("client", client) }
    }

    // ------------------------------ Parseo ----------------------------------

    private fun parseVideoRenderer(video: JsonObject): YouTubeItem? {
        val id = video.str("videoId") ?: return null
        val title = textOf(video.obj("title")) ?: return null
        val channel = textOf(video.obj("ownerText"))
            ?: textOf(video.obj("longBylineText"))
            ?: textOf(video.obj("shortBylineText"))
            ?: ""
        return YouTubeItem(
            videoId = id,
            title = title,
            channel = channel,
            thumbnailUrl = thumbOf(video.obj("thumbnail")),
            duration = video.obj("lengthText")?.str("simpleText"),
        )
    }

    private fun parseMusicRenderer(item: JsonObject?): YouTubeItem? {
        if (item == null) return null
        val renderer = item.obj("musicResponsiveListItemRenderer")
            ?: item.obj("musicTwoRowItemRenderer")
            ?: return null
        val id = findVideoId(renderer) ?: return null
        val columns = renderer.arr("flexColumns")
        val title = columns?.firstOrNull()?.objOrNull()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.let { textOf(it.obj("text")) }
            ?: textOf(renderer.obj("title"))
            ?: "Sin título"
        val channel = columns?.at(1)?.objOrNull()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.let { textOf(it.obj("text")) }
            ?: ""
        val duration = renderer.arr("fixedColumns")?.at(0)?.objOrNull()
            ?.obj("musicResponsiveListItemFixedColumnRenderer")
            ?.let { textOf(it.obj("text")) }
        val thumb = thumbOf(
            renderer.obj("thumbnail")?.obj("musicThumbnailRenderer")?.obj("thumbnail"),
        ) ?: thumbOf(renderer.obj("thumbnail"))
        return YouTubeItem(id, title, channel, thumb, duration)
    }

    private fun findVideoId(element: JsonElement?): String? {
        if (element == null) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.get("videoId")?.takeIf { it.isJsonPrimitive }?.asString?.let { return it }
            obj.entrySet().forEach { (_, value) -> findVideoId(value)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findVideoId(value)?.let { return it } }
        }
        return null
    }

    private fun textOf(obj: JsonObject?): String? {
        obj ?: return null
        obj.str("simpleText")?.let { return it }
        return obj.arr("runs")?.firstOrNull()?.objOrNull()?.str("text")
    }

    private fun thumbOf(thumbnail: JsonObject?): String? =
        thumbnail?.arr("thumbnails")?.lastOrNull()?.objOrNull()?.str("url")

    private fun JsonObject.obj(name: String): JsonObject? =
        get(name)?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonObject.arr(name: String): JsonArray? =
        get(name)?.takeIf { it.isJsonArray }?.asJsonArray

    private fun JsonObject.str(name: String): String? =
        get(name)?.takeIf { it.isJsonPrimitive }?.asString

    private fun JsonElement.objOrNull(): JsonObject? =
        if (isJsonObject) asJsonObject else null

    private fun JsonArray.at(index: Int): JsonElement? =
        if (index in 0 until size()) get(index) else null
}
