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
    val isShort: Boolean = false,
    val channelId: String? = null,
)

data class YouTubeShelf(
    val title: String,
    val items: List<YouTubeItem>,
)

data class YouTubeComment(
    val author: String,
    val text: String,
    val likeCount: String?,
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
    private const val BROWSE_URL = "https://www.youtube.com/youtubei/v1/browse"
    private const val NEXT_URL = "https://www.youtube.com/youtubei/v1/next"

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
    fun browseMusicHome(): List<YouTubeItem> = browseMusicShelves().flatMap { it.items }.distinctBy { it.videoId }

    /** Inicio de YouTube Music conservando el título de cada estante. */
    fun browseMusicShelves(): List<YouTubeShelf> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", "FEmusic_home")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        return shelves
    }

    /** Inicio de YouTube: tendencias, recomendados y Shorts en estantes. */
    fun browseHome(): List<YouTubeShelf> {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("browseId", "FEwhat_to_watch")
        }
        val root = post("$BROWSE_URL?key=$API_KEY", body)
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        return shelves
    }

    /** Vídeos de un canal (página del canal). */
    fun browseChannel(channelId: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("browseId", channelId)
        }
        val root = post("$BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        return out.values.toList()
    }

    /** Comentarios de un vídeo, solo lectura. */
    fun comments(videoId: String, maxComments: Int = 20): List<YouTubeComment> {
        return try {
            val root = post(
                "$NEXT_URL?key=$API_KEY",
                JsonObject().apply {
                    add("context", webContext("WEB", "2.20241126.01.00"))
                    addProperty("videoId", videoId)
                },
            )
            val token = findCommentsToken(root, 0) ?: return emptyList()
            val page = post(
                "$NEXT_URL?key=$API_KEY",
                JsonObject().apply {
                    add("context", webContext("WEB", "2.20241126.01.00"))
                    addProperty("continuation", token)
                },
            )
            val comments = mutableListOf<YouTubeComment>()
            collectComments(page, comments, 0)
            comments.take(maxComments)
        } catch (t: Throwable) {
            emptyList()
        }
    }

    private fun collectShelves(element: JsonElement?, out: MutableList<YouTubeShelf>, depth: Int = 0) {
        if (element == null || depth > 40) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            val shelfKeys = listOf(
                "shelfRenderer",
                "reelShelfRenderer",
                "richShelfRenderer",
                "gridShelfRenderer",
                "musicCarouselShelfRenderer",
                "musicShelfRenderer",
            )
            for (key in shelfKeys) {
                val shelf = obj.obj(key) ?: continue
                val title = shelfTitle(shelf)
                val items = LinkedHashMap<String, YouTubeItem>()
                collectVideoRenderers(shelf, items, 0)
                if (items.isNotEmpty()) {
                    out.add(YouTubeShelf(title.ifBlank { "Recomendados" }, items.values.toList()))
                }
                return
            }
            obj.entrySet().forEach { (key, value) ->
                if (key !in shelfKeys) collectShelves(value, out, depth + 1)
            }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { collectShelves(it, out, depth + 1) }
        }
    }

    private fun shelfTitle(shelf: JsonObject): String {
        textOf(shelf.obj("title"))?.let { return it }
        val header = shelf.obj("header") ?: return ""
        textOf(header.obj("shelfHeaderRenderer")?.obj("title"))?.let { return it }
        textOf(header.obj("musicCarouselShelfBasicHeaderRenderer")?.obj("title"))?.let { return it }
        textOf(header.obj("musicShelfRenderer")?.obj("title"))?.let { return it }
        return ""
    }

    private fun collectVideoRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int,
    ) {
        if (element == null || depth > 40) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("videoRenderer")?.let { parseVideoRenderer(it)?.let { item -> out.putIfAbsent(item.videoId, item) } }
            obj.obj("gridVideoRenderer")?.let { parseVideoRenderer(it)?.let { item -> out.putIfAbsent(item.videoId, item) } }
            obj.obj("reelItemRenderer")?.let { parseReelRenderer(it)?.let { item -> out.putIfAbsent(item.videoId, item) } }
            obj.obj("musicResponsiveListItemRenderer")?.let { parseMusicRenderer(obj)?.let { item -> out.putIfAbsent(item.videoId, item) } }
            obj.obj("musicTwoRowItemRenderer")?.let { parseMusicRenderer(obj)?.let { item -> out.putIfAbsent(item.videoId, item) } }
            obj.entrySet().forEach { (_, value) -> collectVideoRenderers(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { collectVideoRenderers(it, out, depth + 1) }
        }
    }

    private fun parseReelRenderer(reel: JsonObject): YouTubeItem? {
        val id = reel.str("videoId") ?: return null
        val title = textOf(reel.obj("headline")) ?: "Short"
        return YouTubeItem(
            videoId = id,
            title = title,
            channel = "",
            thumbnailUrl = thumbOf(reel.obj("thumbnail")),
            duration = null,
            isShort = true,
        )
    }

    private fun findCommentsToken(element: JsonElement?, depth: Int): String? {
        if (element == null || depth > 30) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            val identifier = obj.str("panelIdentifier") ?: obj.str("targetId")
            if (identifier != null && identifier.contains("comment", ignoreCase = true)) {
                findFirstContinuation(obj, 0)?.let { return it }
            }
            obj.obj("commentsEntryPointHeaderRenderer")?.let { header ->
                findFirstContinuation(header, 0)?.let { return it }
            }
            obj.entrySet().forEach { (_, value) ->
                findCommentsToken(value, depth + 1)?.let { return it }
            }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findCommentsToken(value, depth + 1)?.let { return it } }
        }
        return null
    }

    private fun findFirstContinuation(element: JsonElement?, depth: Int): String? {
        if (element == null || depth > 20) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("continuationCommand")?.str("token")?.let { return it }
            obj.entrySet().forEach { (_, value) -> findFirstContinuation(value, depth + 1)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findFirstContinuation(value, depth + 1)?.let { return it } }
        }
        return null
    }

    private fun collectComments(element: JsonElement?, out: MutableList<YouTubeComment>, depth: Int) {
        if (element == null || depth > 30) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            val thread = obj.obj("commentThreadRenderer")
            val entity = thread?.obj("comment")?.obj("commentRenderer")
                ?: obj.obj("commentRenderer")
                ?: obj.obj("commentEntityPayload")?.let { payload ->
                    val props = payload.obj("properties")
                    props
                }
            if (entity != null) {
                val author = textOf(entity.obj("authorText"))
                    ?: entity.str("author")
                    ?: ""
                val text = textOf(entity.obj("contentText"))
                    ?: entity.str("content")
                    ?: ""
                val likes = entity.obj("voteCount")?.str("simpleText")
                    ?: entity.str("likeCount")
                if (text.isNotBlank()) out.add(YouTubeComment(author, text, likes))
            }
            obj.entrySet().forEach { (_, value) -> collectComments(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> collectComments(value, out, depth + 1) }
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
        val byline = video.obj("ownerText")
            ?: video.obj("longBylineText")
            ?: video.obj("shortBylineText")
        val channel = textOf(byline) ?: ""
        val channelId = byline?.arr("runs")?.firstOrNull()?.objOrNull()
            ?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
        return YouTubeItem(
            videoId = id,
            title = title,
            channel = channel,
            thumbnailUrl = thumbOf(video.obj("thumbnail")),
            duration = video.obj("lengthText")?.str("simpleText"),
            channelId = channelId,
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
