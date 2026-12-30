package com.mohamedaminelouati.oplayer.data.youtube

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class YouTubeKind { VIDEO, SHORT, SONG, ALBUM, ARTIST, PLAYLIST, MIX }

data class YouTubeItem(
    val videoId: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String?,
    val duration: String?,
    val isShort: Boolean = false,
    val channelId: String? = null,
    val kind: YouTubeKind = YouTubeKind.VIDEO,
    val browseId: String? = null,
    // Bloque C: canal · vistas en la tarjeta del feed.
    val viewsText: String? = null,
) {
    val isPlayable: Boolean get() = kind == YouTubeKind.VIDEO || kind == YouTubeKind.SHORT || kind == YouTubeKind.SONG
    val stableKey: String get() = browseId ?: videoId.ifBlank { "$kind:$title" }
}

data class YouTubeShelf(
    val title: String,
    val items: List<YouTubeItem>,
)

// SOL-2026-12-12-021: en YouTube Music no entra ningun video ni Short, solo musica.
fun List<YouTubeItem>.musicOnlyItems(): List<YouTubeItem> =
    filterNot { it.kind == YouTubeKind.VIDEO || it.kind == YouTubeKind.SHORT }

fun List<YouTubeShelf>.musicOnlyShelves(): List<YouTubeShelf> = mapNotNull { shelf ->
    val music = shelf.items.musicOnlyItems()
    if (music.isEmpty()) null else shelf.copy(items = music)
}

data class YouTubePage(
    val items: List<YouTubeItem>,
    val continuation: String?,
)

data class YouTubeVideoAbout(
    val description: String?,
    val published: String?,
)

/** F1-D: cabecera de la ficha de canal. */
data class YouTubeChannelInfo(
    val id: String,
    val title: String,
    val avatarUrl: String?,
    val bannerUrl: String?,
    val subscribersText: String?,
    val description: String?,
)

enum class ChannelTab(val label: String, val paramsValue: String?) {
    HOME("Inicio", null),
    VIDEOS("Vídeos", "EgZ2aWRlb3PyBgQKAjoA"),
    SHORTS("Shorts", "EgZzaG9ydHPyBgQKAjoA"),
    PLAYLISTS("Playlists", "EglwbGF5bGlzdHPyBgQKAjoA"),
    ABOUT("Acerca de", null),
}

data class YouTubeChannelPage(
    val info: YouTubeChannelInfo,
    val items: List<YouTubeItem>,
    val continuation: String? = null,
)

/** F1-D: ficha de playlist/mix con su lista de vídeos. */
data class YouTubePlaylistInfo(
    val id: String,
    val title: String,
    val channel: String,
    val channelId: String? = null,
    val thumbnailUrl: String? = null,
    val countText: String? = null,
    val items: List<YouTubeItem> = emptyList(),
    val continuation: String? = null,
)

data class YouTubeComment(
    val author: String,
    val text: String,
    val likeCount: String?,
    val commentId: String? = null,
    val replyCount: Int = 0,
    val replyToken: String? = null,
)

sealed interface StreamResult {
    data class Success(
        val url: String,
        val isHls: Boolean,
        val audioOnlyFallback: Boolean = false,
    ) : StreamResult
    data class Merged(
        val videoUrl: String,
        val audioUrl: String,
    ) : StreamResult
    data class Failure(val message: String) : StreamResult
}

/**
 * Fallo de una petición a InnerTube, con la información necesaria para decidir
 * si conviene reintentar. Antes todo acababa en un `IllegalStateException`
 * "YouTube respondió 400" sin decir qué petición ni por qué.
 */
sealed class InnerTubeException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /** 400/404: la petición está mal formada para este endpoint. Reintentar no sirve. */
    class InvalidRequest(
        val code: Int,
        val endpoint: String,
        detail: String?,
    ) : InnerTubeException(
        buildString {
            append("YouTube rechazó la petición ($code) en $endpoint")
            if (!detail.isNullOrBlank()) append(": $detail")
        },
    )

    /** 401/403/429: bloqueo temporal o límite. Tiene sentido reintentar con espera. */
    class Retryable(
        val code: Int,
        val endpoint: String,
    ) : InnerTubeException("YouTube no respondió bien ($code) en $endpoint. Reintentando…")

    /** 5xx: fallo del servidor de YouTube. */
    class ServerError(
        val code: Int,
        val endpoint: String,
    ) : InnerTubeException("YouTube tuvo un fallo interno ($code). Reintenta en un momento.")

    /** Sin red, DNS o timeout. */
    class Network(cause: Throwable) : InnerTubeException(
        "No hay conexión con YouTube. Comprueba tu red.",
        cause,
    )

    /** 200 pero sin nada que mostrar: el feed llegó vacío. */
    class EmptyFeed(val endpoint: String) : InnerTubeException(
        "YouTube no devolvió contenido para $endpoint.",
    )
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
    private const val LIKE_URL = "https://www.youtube.com/youtubei/v1/like"
    private const val BROWSE_EDIT_URL = "https://www.youtube.com/youtubei/v1/browse/edit_playlist"
    private const val PLAYLIST_CREATE_URL = "https://www.youtube.com/youtubei/v1/playlist/create"
    private const val COMMENT_CREATE_URL = "https://www.youtube.com/youtubei/v1/comment/create_comment"
    private const val COMMENT_REPLY_URL = "https://www.youtube.com/youtubei/v1/comment/create_comment_reply"

    /**
     * Cabeceras de sesión que inyecta la app cuando hay login (Cookie +
     * SAPISIDHASH). Si no hay sesión, las acciones de cuenta fallan con el
     * error de YouTube y la UI pide iniciar sesión.
     */
    @Volatile
    var authHeadersProvider: (() -> Map<String, String>?)? = null

    /**
     * F1-F (US-20): almacén L2 en disco para las respuestas de lectura de
     * InnerTube (home, búsqueda, canal, lista). La app lo implementa con la
     * caché de archivos; sin almacén, solo queda la capa L1 en memoria.
     */
    interface HttpResponseStore {
        fun read(key: String): String?
        fun ageMillis(key: String): Long
        fun write(key: String, value: String)
    }

    @Volatile
    var responseStore: HttpResponseStore? = null

    private const val MEMORY_CACHE_TTL_MS = 2 * 60 * 1000L
    private const val DISK_CACHE_FRESH_MS = 15 * 60 * 1000L
    private const val DISK_CACHE_SWR_MAX_MS = 24 * 60 * 60 * 1000L

    private data class CacheEntry(val storedAt: Long, val json: JsonObject)

    private val memoryCache = ConcurrentHashMap<String, CacheEntry>()
    // Candados por franja para deduplicar peticiones idénticas en vuelo sin
    // hacer crecer un mapa por cada token de continuación.
    private val stripedLocks = Array(64) { Any() }
    private val refreshingKeys = ConcurrentHashMap.newKeySet<String>()

    enum class LikeAction(val path: String) {
        LIKE("like"),
        DISLIKE("dislike"),
        REMOVE("removelike"),
    }

    /**
     * Filtro de búsqueda que devuelve solo Shorts. Verificado contra la API: con
     * este `params` la respuesta trae `shortsLockupViewModel` y ningún
     * `videoRenderer`. El antiguo `browseId=FEshorts` devuelve HTTP 400
     * "Request contains an invalid argument" con WEB, MWEB, ANDROID e IOS.
     */
    private const val SHORTS_SEARCH_PARAMS = "EgIYAQ%3D%3D"

    /** Semillas que rotan para que el feed de Shorts no se agote. */
    private val SHORTS_SEEDS = listOf(
        "shorts", "shorts graciosos", "shorts música", "shorts comida",
        "shorts deportes", "shorts animales", "shorts viajes", "shorts humor",
    )

    private const val MAX_RETRIES = 2
    private const val BACKOFF_MS = 400L

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .build()

    // ------------------------------- Búsqueda -------------------------------

    /** F1-C: chips de búsqueda con el `params` de InnerTube para cada tipo. */
    enum class SearchFilter(val label: String, val paramsValue: String?) {
        ALL("Todo", null),
        VIDEOS("Vídeos", "EgIQAQ%3D%3D"),
        SHORTS("Cortos", "EgIYAQ%3D%3D"),
        CHANNELS("Canales", "EgIQAg%3D%3D"),
        PLAYLISTS("Listas", "EgIQAw%3D%3D"),
    }

    fun searchVideos(query: String): List<YouTubeItem> = searchVideosPage(query, null).items

    /** Búsqueda con paginación: devuelve la siguiente página y su token. */
    fun searchVideosPage(
        query: String?,
        continuation: String?,
        filter: SearchFilter = SearchFilter.ALL,
    ): YouTubePage {
        // Sin query y sin token no hay nada que pedir: YouTube devuelve 200 con
        // cero resultados y el scroll infinito se quedaba en silencio.
        if (continuation == null && query.isNullOrBlank()) {
            throw InnerTubeException.EmptyFeed("search")
        }
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            if (continuation != null) {
                addProperty("continuation", continuation)
            } else {
                addProperty("query", query.orEmpty())
                filter.paramsValue?.let { addProperty("params", it) }
            }
        }
        val root = post("$SEARCH_URL?key=$API_KEY", body)
        val results = LinkedHashMap<String, YouTubeItem>()
        val sections = listOfNotNull(
            root.obj("contents")
                ?.obj("twoColumnSearchResultsRenderer")
                ?.obj("primaryContents")
                ?.obj("sectionListRenderer")
                ?.arr("contents"),
            root.obj("continuationContents")
                ?.obj("sectionListContinuation")
                ?.arr("contents"),
        )
        sections.forEach { list ->
            list.forEach { section ->
                val renderers = section.objOrNull()?.obj("itemSectionRenderer")?.arr("contents")
                renderers?.forEach { element ->
                    val item = element.objOrNull() ?: return@forEach
                    val parsed = when {
                        item.obj("videoRenderer") != null -> parseVideoRenderer(item.obj("videoRenderer")!!)
                        item.obj("channelRenderer") != null -> parseChannelRenderer(item.obj("channelRenderer")!!)
                        item.obj("playlistRenderer") != null -> parsePlaylistRenderer(item.obj("playlistRenderer")!!)
                        else -> null
                    }
                    if (parsed != null) {
                        results.putIfAbsent(parsed.stableKey, parsed)
                    } else {
                        collectVideoRenderers(item, results, 0)
                    }
                }
            }
        }
        if (results.isEmpty()) collectVideoRenderers(root, results, 0)
        return YouTubePage(results.values.toList(), findContinuationToken(root))
    }

    private fun parseChannelRenderer(channel: JsonObject): YouTubeItem? {
        val id = channel.str("channelId") ?: return null
        val title = textOf(channel.obj("title")) ?: "Canal"
        val subtitle = textOf(channel.obj("subscriberCountText"))
            ?: textOf(channel.obj("videoCountText"))
            ?: ""
        return YouTubeItem(
            videoId = "",
            title = title,
            channel = subtitle,
            thumbnailUrl = thumbOf(channel.obj("thumbnail")),
            duration = null,
            kind = YouTubeKind.ARTIST,
            browseId = id,
            channelId = id,
        )
    }

    fun searchMusic(query: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("query", query)
        }
        val root = post("$MUSIC_SEARCH_URL?key=$API_KEY", body)
        val results = LinkedHashMap<String, YouTubeItem>()
        root.obj("contents")
            ?.obj("sectionListRenderer")
            ?.arr("contents")
            ?.forEach { section ->
                val shelf = section.objOrNull()?.obj("musicShelfRenderer") ?: return@forEach
                shelf.arr("contents")?.forEach { item ->
                    parseMusicRenderer(item.objOrNull())?.let { results[it.stableKey] = it }
                }
            }
        if (results.isEmpty()) {
            val all = LinkedHashMap<String, YouTubeItem>()
            collectVideoRenderers(root, all, 0)
            results.putAll(all.values.toList().musicOnlyItems().associateBy { it.stableKey })
        }
        return results.values.toList()
    }

    /**
     * Página del inicio de YouTube Music con el token real. Devuelve los
     * estantes nuevos y el token para pedir la siguiente página.
     */
    fun browseMusicPage(continuation: String?): Pair<List<YouTubeShelf>, String?> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            if (continuation != null) addProperty("continuation", continuation) else addProperty("browseId", "FEmusic_home")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        return shelves.musicOnlyShelves() to findContinuationToken(root)
    }

    /** Inicio adicional de YouTube Music para el scroll infinito. */
    fun browseMusicMore(page: Int): List<YouTubeShelf> {
        val seeds = listOf(
            "éxitos", "indie", "pop", "rock", "urbano", "electrónica",
            "jazz", "clásica", "bandas sonoras", "acústico",
        )
        val seed = seeds[page % seeds.size]
        val items = runCatching { searchMusic(seed) }.getOrDefault(emptyList())
        return if (items.isEmpty()) emptyList() else listOf(YouTubeShelf("Descubre: $seed", items))
    }

    private fun findContinuationToken(element: JsonElement?, depth: Int = 0): String? {
        if (element == null || depth > 14) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("continuationCommand")?.str("token")?.let { return it }
            obj.entrySet().forEach { (_, value) ->
                findContinuationToken(value, depth + 1)?.let { return it }
            }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value ->
                findContinuationToken(value, depth + 1)?.let { return it }
            }
        }
        return null
    }

    // ------------------------------ Inicio ----------------------------------

    /** Inicio de YouTube Music conservando el título de cada estante. */
    fun browseMusicShelves(): List<YouTubeShelf> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", "FEmusic_home")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        if (shelves.isEmpty()) fallbackShelf(root)?.let { shelves.add(it) }
        return shelves.musicOnlyShelves()
    }

    /**
     * Feed de Shorts. `FEshorts` está retirado (HTTP 400 en todos los clientes
     * que probé), así que se usa la búsqueda con el filtro de Shorts y se pagina
     * con su token. [seed] rota entre consultas para que el feed no se agote.
     */
    fun browseShortsPage(continuation: String?, seed: Int = 0): YouTubePage {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            if (continuation != null) {
                addProperty("continuation", continuation)
            } else {
                addProperty("query", SHORTS_SEEDS[seed.mod(SHORTS_SEEDS.size)])
                addProperty("params", SHORTS_SEARCH_PARAMS)
            }
        }
        val root = post("$SEARCH_URL?key=$API_KEY", body, endpoint = "shorts")
        val items = LinkedHashMap<String, YouTubeItem>()
        collectShortRenderers(root, items)
        if (items.isEmpty()) collectVideoRenderers(root, items, 0)
        val shorts = items.values.filter { it.videoId.isNotBlank() }
        if (shorts.isEmpty() && continuation == null) {
            throw InnerTubeException.EmptyFeed("shorts")
        }
        return YouTubePage(shorts, findContinuationToken(root))
    }

    /** Recorre el árbol buscando Shorts, vengan como lockup o como reel viejo. */
    private fun collectShortRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int = 0,
    ) {
        if (element == null || depth > 16) return
        when {
            element.isJsonObject -> {
                val obj = element.asJsonObject
                obj.obj("shortsLockupViewModel")?.let { parseShortsLockup(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
                obj.obj("reelItemRenderer")?.let { parseReelRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
                obj.entrySet().forEach { (_, value) -> collectShortRenderers(value, out, depth + 1) }
            }
            element.isJsonArray -> element.asJsonArray.forEach { collectShortRenderers(it, out, depth + 1) }
        }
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
        if (shelves.isEmpty()) fallbackShelf(root)?.let { shelves.add(it) }
        return shelves
    }

    /**
     * Último recurso: si la respuesta no trae contenedores conocidos, recoge
     * todos los vídeos/lockups del árbol en un único estante.
     */
    private fun fallbackShelf(root: JsonObject): YouTubeShelf? {
        val items = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, items, 0)
        return if (items.isEmpty()) null else YouTubeShelf(defaultShelfTitle(items.values), items.values.toList())
    }

    /** Solo para pruebas: parsea una respuesta JSON ya descargada. */
    fun parseShelvesForTest(json: String): List<YouTubeShelf> {
        val root = JsonParser.parseString(json).asJsonObject
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        if (shelves.isEmpty()) fallbackShelf(root)?.let { shelves.add(it) }
        return shelves
    }

    /** Solo para pruebas: recoge todos los elementos de una respuesta. */
    fun parseItemsForTest(json: String): List<YouTubeItem> {
        val root = JsonParser.parseString(json).asJsonObject
        val items = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, items, 0)
        return items.values.toList()
    }

    /** Página de artista de YouTube Music: top canciones, álbumes, singles y relacionados. */
    fun browseArtist(browseId: String): List<YouTubeShelf> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", browseId)
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val shelves = mutableListOf<YouTubeShelf>()
        collectShelves(root, shelves)
        return shelves.musicOnlyShelves().filter { it.items.isNotEmpty() }
    }

    /** Página de álbum de YouTube Music: sus canciones en orden. */
    fun browseAlbum(browseId: String): YouTubeShelf? {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", browseId)
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val items = LinkedHashMap<String, YouTubeItem>()
        collectMusicRenderers(root, items, 0)
        val title = textOf(root.obj("header")?.obj("musicDetailHeaderRenderer")?.obj("title"))
            ?: textOf(root.obj("header")?.obj("musicResponsiveHeaderRenderer")?.obj("title"))
            ?: "Álbum"
        return if (items.isEmpty()) null else YouTubeShelf(title, items.values.toList())
    }

    /** Canciones de una lista de reproducción de YouTube Music. */
    fun browsePlaylist(playlistId: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", if (playlistId.startsWith("VL")) playlistId else "VL$playlistId")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectMusicRenderers(root, out, 0)
        return out.values.toList()
    }

    /** Mezcla o radio a partir de un vídeo (lista RD). */
    fun browseMix(videoId: String): List<YouTubeItem> {
        val playlistId = "RDAMVM$videoId"
        val body = JsonObject().apply {
            add("context", webContext("WEB_REMIX", "1.20241125.01.00"))
            addProperty("browseId", "VL$playlistId")
        }
        val root = post("$MUSIC_BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectMusicRenderers(root, out, 0)
        return out.values.toList()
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

    /** F1-D: ficha de canal con cabecera, contenido inicial y continuación. */
    fun channelPage(channelId: String): YouTubeChannelPage {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("browseId", channelId)
        }
        val root = post("$BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        val header = root.obj("header")
        val pageHeader = header?.obj("pageHeaderRenderer")
        val c4 = header?.obj("c4TabbedHeaderRenderer")
        val title = textOf(pageHeader?.obj("pageTitle"))
            ?: textOf(pageHeader?.obj("title"))
            ?: c4?.str("title")
            ?: "Canal"
        val avatar = findBestThumbnail(pageHeader?.obj("thumbnail"))
            ?: findBestThumbnail(c4?.obj("avatar"))
            ?: c4?.obj("avatar")?.arr("thumbnails")?.lastOrNull()?.objOrNull()?.str("url")
        val banner = c4?.obj("banner")?.let { thumbOf(it) }
        val texts = mutableListOf<String>()
        collectTextContents(pageHeader?.obj("metadata"), texts, 0)
        val subscribers = textOf(c4?.obj("subscriberCountText"))
            ?: texts.firstOrNull { it.contains("suscriptor", true) || it.contains("subscriber", true) }
        val descriptionTexts = mutableListOf<String>()
        collectTextContents(pageHeader?.obj("content"), descriptionTexts, 0)
        val description = descriptionTexts
            .filter { it.length > 20 && !it.equals(subscribers, true) }
            .maxByOrNull { it.length }
        val info = YouTubeChannelInfo(
            id = channelId,
            title = title,
            avatarUrl = avatar,
            bannerUrl = banner,
            subscribersText = subscribers,
            description = description,
        )
        return YouTubeChannelPage(info, out.values.toList(), findContinuationToken(root))
    }

    /** F1-D: contenido de una pestaña del canal (Vídeos, Shorts, Playlists). */
    fun browseChannelTab(channelId: String, tab: ChannelTab): YouTubePage {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("browseId", channelId)
            tab.paramsValue?.let { addProperty("params", it) }
        }
        val root = post("$BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        return YouTubePage(out.values.toList(), findContinuationToken(root))
    }

    /** F1-D: siguiente página de canal o lista con el token de continuación. */
    fun browseContinuationPage(continuation: String, music: Boolean = false): YouTubePage {
        val baseUrl = if (music) MUSIC_BROWSE_URL else BROWSE_URL
        val context = if (music) webContext("WEB_REMIX", "1.20241125.01.00")
        else webContext("WEB", "2.20241126.01.00")
        val body = JsonObject().apply {
            add("context", context)
            addProperty("continuation", continuation)
        }
        val root = post("$baseUrl?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        val items = if (music) out.values.toList().musicOnlyItems() else out.values.toList()
        return YouTubePage(items, findContinuationToken(root))
    }

    /** F1-E: suscripciones de la cuenta (requiere sesión). */
    fun accountSubscriptions(): List<YouTubeItem> =
        runCatching { accountFeed("FEchannels") }.getOrDefault(emptyList())

    /** F1-E: historial de reproducción de la cuenta (requiere sesión). */
    fun accountHistory(): List<YouTubeItem> =
        runCatching { accountFeed("FEhistory") }.getOrDefault(emptyList())

    /** F1-E: listas propias de la cuenta (requiere sesión). */
    fun accountPlaylists(): List<YouTubeItem> =
        runCatching { accountFeed("FEplaylists").filter { !it.isPlayable } }.getOrDefault(emptyList())

    private fun accountFeed(browseId: String): List<YouTubeItem> {
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("browseId", browseId)
        }
        val root = post("$BROWSE_URL?key=$API_KEY", body)
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        collectChannelRenderers(root, out, 0)
        return out.values.toList()
    }

    private fun collectChannelRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int,
    ) {
        if (element == null || depth > 45) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            (obj.obj("channelRenderer") ?: obj.obj("gridChannelRenderer"))?.let { channel ->
                parseChannelRenderer(channel)?.let { out.putIfAbsent(it.stableKey, it) }
            }
            obj.entrySet().forEach { (_, value) -> collectChannelRenderers(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { collectChannelRenderers(it, out, depth + 1) }
        }
    }

    /** F1-E: añadir un vídeo a «Ver más tarde» (requiere sesión). */
    fun addToWatchLater(videoId: String): Boolean = try {
        post(
            "$BROWSE_EDIT_URL?key=$API_KEY",
            JsonObject().apply {
                add("context", webContext("WEB", "2.20241126.01.00"))
                addProperty("playlistId", "WL")
                add(
                    "actions",
                    JsonArray().apply {
                        add(
                            JsonObject().apply {
                                addProperty("action", "ACTION_ADD_VIDEO")
                                addProperty("addedVideoId", videoId)
                            },
                        )
                    },
                )
            },
        )
        true
    } catch (t: Throwable) {
        false
    }

    /** F1-E: crear una lista nueva en la cuenta (requiere sesión). */
    fun createPlaylist(title: String): String? = try {
        val clean = title.trim()
        if (clean.isEmpty()) return null
        val root = post(
            "$PLAYLIST_CREATE_URL?key=$API_KEY",
            JsonObject().apply {
                add("context", webContext("WEB", "2.20241126.01.00"))
                addProperty("title", clean)
                addProperty("privacyStatus", "PRIVATE")
            },
        )
        root.str("playlistId") ?: findString(root, "playlistId")
    } catch (t: Throwable) {
        null
    }

    /** F1-D: ficha de playlist/mix con cabecera, vídeos y continuación. */
    fun playlistPage(playlistId: String, music: Boolean = false): YouTubePlaylistInfo {
        val browseId = if (playlistId.startsWith("VL")) playlistId else "VL$playlistId"
        val baseUrl = if (music) MUSIC_BROWSE_URL else BROWSE_URL
        val context = if (music) webContext("WEB_REMIX", "1.20241125.01.00")
        else webContext("WEB", "2.20241126.01.00")
        val root = post(
            "$baseUrl?key=$API_KEY",
            JsonObject().apply {
                add("context", context)
                addProperty("browseId", browseId)
            },
        )
        val out = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(root, out, 0)
        if (music) {
            out.values.toList().musicOnlyItems().forEach { item ->
                out[item.stableKey] = item
            }
        }
        val header = root.obj("header")
        val playlistHeader = header?.obj("playlistHeaderRenderer")
        val musicHeader = header?.obj("musicDetailHeaderRenderer")
            ?: header?.obj("musicResponsiveHeaderRenderer")
        val title = textOf(playlistHeader?.obj("title"))
            ?: textOf(musicHeader?.obj("title"))
            ?: "Lista"
        val channel = textOf(playlistHeader?.obj("ownerText"))
            ?: textOf(playlistHeader?.obj("shortBylineText"))
            ?: textOf(musicHeader?.obj("subtitle"))
            ?: out.values.firstOrNull()?.channel.orEmpty()
        val channelId = playlistHeader?.obj("ownerText")?.arr("runs")?.firstOrNull()?.objOrNull()
            ?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
            ?: findBrowseId(musicHeader?.obj("straplineTextOne"))
        val countText = textOf(playlistHeader?.obj("numVideosText"))
            ?: musicHeader?.arr("secondSubtitle")?.let { arr ->
                arr.firstOrNull()?.objOrNull()?.obj("musicWebHeaderSubtitleRunRenderer")
                    ?.let { textOf(it.obj("text")) ?: it.str("text") }
            }
            ?: musicHeader?.arr("subtitle")?.let { arr ->
                arr.firstOrNull()?.objOrNull()?.obj("musicWebHeaderSubtitleRunRenderer")
                    ?.let { textOf(it.obj("text")) ?: it.str("text") }
            }
        val thumbnail = playlistHeader?.let { findBestThumbnail(it) }
            ?: findBestThumbnail(musicHeader?.obj("thumbnail"))
            ?: out.values.firstOrNull()?.thumbnailUrl
        val items = if (music) out.values.toList().musicOnlyItems() else out.values.toList()
        return YouTubePlaylistInfo(
            id = playlistId,
            title = title,
            channel = channel,
            channelId = channelId,
            thumbnailUrl = thumbnail,
            countText = countText,
            items = items,
            continuation = findContinuationToken(root),
        )
    }

    /** Comentarios de un vídeo, solo lectura. */
    /** F1-B: descripción y fecha reales del vídeo para la pestaña «Acerca de». */
    fun videoAbout(videoId: String): YouTubeVideoAbout {
        return try {
            val root = post(
                "$NEXT_URL?key=$API_KEY",
                JsonObject().apply {
                    add("context", webContext("WEB", "2.20241126.01.00"))
                    addProperty("videoId", videoId)
                },
            )
            var description: String? = null
            var published: String? = null
            fun walk(el: JsonElement?, depth: Int) {
                if (el == null || depth > 30) return
                if (el.isJsonObject) {
                    val obj = el.asJsonObject
                    if (published == null) {
                        obj.obj("videoPrimaryInfoRenderer")?.obj("dateText")?.let { published = textOf(it) }
                    }
                    if (description == null) {
                        obj.obj("videoSecondaryInfoRenderer")?.let { sec ->
                            description = sec.obj("attributedDescription")?.str("content")
                                ?: sec.obj("description")?.let { textOf(it) }
                        }
                    }
                    if (description != null && published != null) return
                    obj.entrySet().forEach { (_, value) -> walk(value, depth + 1) }
                } else if (el.isJsonArray) {
                    el.asJsonArray.forEach { walk(it, depth + 1) }
                }
            }
            walk(root, 0)
            YouTubeVideoAbout(description, published)
        } catch (t: Throwable) {
            YouTubeVideoAbout(null, null)
        }
    }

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

    /** F1-B: respuestas de un comentario cargadas con su token de continuación. */
    fun commentReplies(continuationToken: String, maxComments: Int = 20): List<YouTubeComment> {
        if (continuationToken.isBlank()) return emptyList()
        return try {
            val page = post(
                "$NEXT_URL?key=$API_KEY",
                JsonObject().apply {
                    add("context", webContext("WEB", "2.20241126.01.00"))
                    addProperty("continuation", continuationToken)
                },
            )
            val out = mutableListOf<YouTubeComment>()
            collectComments(page, out, 0)
            out.take(maxComments)
        } catch (t: Throwable) {
            emptyList()
        }
    }

    /** F1-B: valorar un vídeo (requiere sesión). */
    fun setLike(videoId: String, action: LikeAction): Boolean = try {
        post(
            "$LIKE_URL/${action.path}?key=$API_KEY",
            JsonObject().apply {
                add("context", webContext("WEB", "2.20241126.01.00"))
                add("target", JsonObject().apply { addProperty("videoId", videoId) })
            },
        )
        true
    } catch (t: Throwable) {
        false
    }

    /**
     * F1-B: publicar comentario o respuesta (requiere sesión). Si YouTube exige
     * el token de envío, se recoge del endpoint next y se adjunta.
     */
    fun postComment(videoId: String, text: String, parentId: String? = null): Result<Unit> = runCatching {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) error("Escribe un comentario primero")
        val isReply = !parentId.isNullOrBlank()
        val params = commentSubmitParams(videoId, reply = isReply)
        val body = JsonObject().apply {
            add("context", webContext("WEB", "2.20241126.01.00"))
            addProperty("videoId", videoId)
            addProperty("commentText", trimmed)
            if (isReply) addProperty("parentId", parentId!!)
            if (!params.isNullOrBlank()) {
                if (isReply) addProperty("createReplyParams", params)
                else addProperty("createCommentParams", params)
            }
        }
        post("${if (isReply) COMMENT_REPLY_URL else COMMENT_CREATE_URL}?key=$API_KEY", body)
        Unit
    }

    private fun commentSubmitParams(videoId: String, reply: Boolean): String? = try {
        val root = post(
            "$NEXT_URL?key=$API_KEY",
            JsonObject().apply {
                add("context", webContext("WEB", "2.20241126.01.00"))
                addProperty("videoId", videoId)
            },
        )
        findStringByKey(root, if (reply) "createReplyParams" else "createCommentParams", 0)
    } catch (t: Throwable) {
        null
    }

    private fun findStringByKey(element: JsonElement?, key: String, depth: Int): String? {
        if (element == null || depth > 40) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.get(key)?.let { value ->
                if (value.isJsonPrimitive && value.asJsonPrimitive.isString) return value.asString
            }
            obj.entrySet().forEach { (_, value) ->
                findStringByKey(value, key, depth + 1)?.let { return it }
            }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value ->
                findStringByKey(value, key, depth + 1)?.let { return it }
            }
        }
        return null
    }

    private fun collectShelves(element: JsonElement?, out: MutableList<YouTubeShelf>, depth: Int = 0) {
        if (element == null || depth > 50) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            val shelfKeys = listOf(
                "shelfRenderer",
                "reelShelfRenderer",
                "richShelfRenderer",
                "gridShelfRenderer",
                "musicCarouselShelfRenderer",
                "musicShelfRenderer",
                "richSectionRenderer",
                "itemSectionRenderer",
            )
            for (key in shelfKeys) {
                val shelf = obj.obj(key) ?: continue
                val title = shelfTitle(shelf)
                val items = LinkedHashMap<String, YouTubeItem>()
                collectVideoRenderers(shelf, items, 0)
                if (items.isNotEmpty()) {
                    out.add(YouTubeShelf(title.ifBlank { defaultShelfTitle(items.values) }, items.values.toList()))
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

    private fun defaultShelfTitle(items: Collection<YouTubeItem>): String = when {
        items.all { it.kind == YouTubeKind.ALBUM } -> "Álbumes"
        items.all { it.kind == YouTubeKind.ARTIST } -> "Artistas"
        items.all { it.kind == YouTubeKind.PLAYLIST || it.kind == YouTubeKind.MIX } -> "Listas y mezclas"
        items.any { it.kind == YouTubeKind.SHORT } -> "Shorts"
        else -> "Para ti"
    }

    private fun shelfTitle(shelf: JsonObject): String {
        textOf(shelf.obj("title"))?.let { return it }
        val header = shelf.obj("header") ?: return ""
        textOf(header.obj("shelfHeaderRenderer")?.obj("title"))?.let { return it }
        textOf(header.obj("musicCarouselShelfBasicHeaderRenderer")?.obj("title"))?.let { return it }
        textOf(header.obj("musicShelfRenderer")?.obj("title"))?.let { return it }
        return ""
    }

    private fun collectMusicRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int = 0,
    ) {
        val collected = LinkedHashMap<String, YouTubeItem>()
        collectVideoRenderers(element, collected, depth)
        collected.values.toList().musicOnlyItems().forEach { out.putIfAbsent(it.stableKey, it) }
    }

    private fun collectVideoRenderers(
        element: JsonElement?,
        out: MutableMap<String, YouTubeItem>,
        depth: Int,
    ) {
        if (element == null || depth > 55) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("videoRenderer")?.let { parseVideoRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("gridVideoRenderer")?.let { parseVideoRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("reelItemRenderer")?.let { parseReelRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("shortsLockupViewModel")?.let { parseShortsLockup(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("lockupViewModel")?.let { parseLockup(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("playlistRenderer")?.let { parsePlaylistRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("gridPlaylistRenderer")?.let { parseGridPlaylistRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("playlistVideoRenderer")?.let { parsePlaylistVideoRenderer(it)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("musicResponsiveListItemRenderer")?.let { parseMusicRenderer(obj)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.obj("musicTwoRowItemRenderer")?.let { parseMusicRenderer(obj)?.let { item -> out.putIfAbsent(item.stableKey, item) } }
            obj.entrySet().forEach { (_, value) -> collectVideoRenderers(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { collectVideoRenderers(it, out, depth + 1) }
        }
    }

    /** Formato nuevo de YouTube: lockupViewModel con contentId y metadatos. */
    private fun parseLockup(lockup: JsonObject): YouTubeItem? {
        val id = lockup.str("contentId") ?: return null
        val type = lockup.str("contentType").orEmpty()
        val meta = lockup.obj("metadata")?.obj("lockupMetadataViewModel")
        val title = unescapeHtml(
            meta?.obj("title")?.str("content")
                ?: findString(lockup, "content")
                ?: "Sin título"
        )
        val texts = mutableListOf<String>()
        collectTextContents(meta?.obj("metadata"), texts, 0)
        val channel = texts.firstOrNull { it.length in 2..80 && !it.contains("•") && !it.contains("vista") && !it.matches(Regex(".*\\d.*")) }
            ?: texts.firstOrNull().orEmpty()
        val duration = texts.firstOrNull { Regex("^\\d{1,2}:\\d{2}(:\\d{2})?$").matches(it) }
        val kind = when {
            type.contains("SHORT", ignoreCase = true) || title.contains("#shorts", ignoreCase = true) -> YouTubeKind.SHORT
            type.contains("PLAYLIST", ignoreCase = true) -> YouTubeKind.PLAYLIST
            type.contains("ALBUM", ignoreCase = true) -> YouTubeKind.ALBUM
            type.contains("ARTIST", ignoreCase = true) -> YouTubeKind.ARTIST
            else -> YouTubeKind.VIDEO
        }
        val isMusicId = id.startsWith("MPRE") || id.startsWith("OLAK5uy_") || id.startsWith("RD")
        val finalKind = if (kind == YouTubeKind.VIDEO && isMusicId) {
            when {
                id.startsWith("OLAK5uy_") -> YouTubeKind.ALBUM
                id.startsWith("MPRE") -> YouTubeKind.PLAYLIST
                else -> YouTubeKind.MIX
            }
        } else kind
        return YouTubeItem(
            videoId = if (finalKind == YouTubeKind.VIDEO || finalKind == YouTubeKind.SHORT) id else "",
            title = title,
            channel = channel,
            thumbnailUrl = findBestThumbnail(lockup),
            duration = duration,
            isShort = finalKind == YouTubeKind.SHORT,
            kind = finalKind,
            browseId = if (finalKind == YouTubeKind.VIDEO || finalKind == YouTubeKind.SHORT) null else id,
        )
    }

    private fun parsePlaylistRenderer(playlist: JsonObject): YouTubeItem? {
        val id = playlist.str("playlistId") ?: return null
        val title = textOf(playlist.obj("title")) ?: "Lista"
        return YouTubeItem(
            videoId = "",
            title = title,
            channel = textOf(playlist.obj("shortBylineText")).orEmpty(),
            thumbnailUrl = thumbOf(playlist.obj("thumbnail")),
            duration = null,
            kind = YouTubeKind.PLAYLIST,
            browseId = id,
        )
    }

    /** F1-D: listas en rejilla de la pestaña Playlists de un canal. */
    private fun parseGridPlaylistRenderer(playlist: JsonObject): YouTubeItem? {
        val id = playlist.str("playlistId") ?: return null
        val title = textOf(playlist.obj("title")) ?: "Lista"
        return YouTubeItem(
            videoId = "",
            title = title,
            channel = textOf(playlist.obj("shortBylineText")).orEmpty(),
            thumbnailUrl = thumbOf(playlist.obj("thumbnail")),
            duration = null,
            kind = YouTubeKind.PLAYLIST,
            browseId = id,
            viewsText = textOf(playlist.obj("videoCountText"))
                ?: textOf(playlist.obj("videoCountShortText")),
        )
    }

    /** F1-D: filas de vídeo dentro de una página de playlist. */
    private fun parsePlaylistVideoRenderer(video: JsonObject): YouTubeItem? {
        val id = video.str("videoId") ?: return null
        val title = textOf(video.obj("title")) ?: return null
        val byline = video.obj("shortBylineText")
            ?: video.obj("longBylineText")
            ?: video.obj("ownerText")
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
            kind = YouTubeKind.VIDEO,
        )
    }

    private fun collectTextContents(element: JsonElement?, out: MutableList<String>, depth: Int) {
        if (element == null || depth > 12) return
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            (obj.get("content")?.takeIf { it.isJsonPrimitive }?.asString)?.let { out.add(unescapeHtml(it)) }
            obj.entrySet().forEach { (_, value) -> collectTextContents(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { collectTextContents(it, out, depth + 1) }
        }
    }

    private fun findString(element: JsonElement?, key: String): String? {
        if (element == null) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.get(key)?.takeIf { it.isJsonPrimitive }?.let { if (it.asJsonPrimitive.isString) return it.asString }
            obj.entrySet().forEach { (_, value) -> findString(value, key)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findString(value, key)?.let { return it } }
        }
        return null
    }

    private fun findBestThumbnail(element: JsonElement?): String? {
        if (element == null) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.arr("sources")?.forEach { source ->
                source.objOrNull()?.str("url")?.takeIf { it.isNotBlank() }?.let { return it }
            }
            obj.entrySet().forEach { (_, value) -> findBestThumbnail(value)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findBestThumbnail(value)?.let { return it } }
        }
        return null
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
            kind = YouTubeKind.SHORT,
        )
    }

    /**
     * Formato nuevo de Shorts: shortsLockupViewModel. El id llega en
     * `onTap.innertubeCommand.reelWatchEndpoint.videoId` y el título en
     * `overlayMetadata.primaryText.content`.
     */
    private fun parseShortsLockup(lockup: JsonObject): YouTubeItem? {
        val id = findReelVideoId(lockup) ?: findString(lockup, "videoId") ?: return null
        val overlay = lockup.obj("overlayMetadata")
        val title = unescapeHtml(
            overlay?.obj("primaryText")?.str("content")
                ?: findString(lockup, "accessibilityText")
                ?: "Short"
        )
        val channel = unescapeHtml(overlay?.obj("secondaryText")?.str("content").orEmpty())
        return YouTubeItem(
            videoId = id,
            title = title,
            channel = channel,
            thumbnailUrl = findBestThumbnail(lockup),
            duration = null,
            isShort = true,
            kind = YouTubeKind.SHORT,
        )
    }

    private fun findReelVideoId(element: JsonElement?, depth: Int = 0): String? {
        if (element == null || depth > 24) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("reelWatchEndpoint")?.str("videoId")?.let { return it }
            obj.obj("onTap")?.let { tap -> findReelVideoId(tap, depth + 1)?.let { return it } }
            obj.entrySet().forEach { (_, value) -> findReelVideoId(value, depth + 1)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findReelVideoId(value, depth + 1)?.let { return it } }
        }
        return null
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
            // Hilo: commentThreadRenderer agrupa el comentario raíz y, en replies,
            // el token de continuación para cargar sus respuestas.
            obj.obj("commentThreadRenderer")?.let { thread ->
                val replyToken = thread.obj("replies")?.let { findFirstContinuation(it, 0) }
                val payload = findCommentEntityPayload(thread, 0)
                if (payload != null) {
                    addEntityComment(payload, replyToken, out)
                } else {
                    val legacy = thread.obj("comment")?.obj("commentRenderer")
                        ?: thread.obj("commentRenderer")
                    if (legacy != null) addLegacyComment(legacy, replyToken, out)
                }
            }
            // Formato nuevo: commentEntityPayload { properties.content.content, author.displayName, toolbar... }
            obj.obj("commentEntityPayload")?.let { payload ->
                addEntityComment(payload, null, out)
            }
            val entity = obj.obj("commentRenderer")
            if (entity != null) addLegacyComment(entity, null, out)
            obj.entrySet().forEach { (_, value) -> collectComments(value, out, depth + 1) }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> collectComments(value, out, depth + 1) }
        }
    }

    private fun findCommentEntityPayload(element: JsonElement?, depth: Int): JsonObject? {
        if (element == null || depth > 8) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("commentEntityPayload")?.let { return it }
            obj.entrySet().forEach { (_, value) ->
                findCommentEntityPayload(value, depth + 1)?.let { return it }
            }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value ->
                findCommentEntityPayload(value, depth + 1)?.let { return it }
            }
        }
        return null
    }

    private fun addEntityComment(payload: JsonObject, replyToken: String?, out: MutableList<YouTubeComment>) {
        val props = payload.obj("properties")
        val author = payload.obj("author")?.str("displayName")
            ?: payload.str("author")
            ?: ""
        val text = props?.obj("content")?.str("content")
            ?: textOf(props?.obj("contentText"))
            ?: ""
        if (text.isBlank()) return
        val commentId = props?.str("commentId") ?: payload.str("commentId")
        val toolbar = payload.obj("toolbar")
        val likes = toolbar?.obj("likeCountNotliked")?.str("content")
            ?: toolbar?.obj("likeCountLiked")?.str("content")
        val replyText = toolbar?.obj("replyCount")?.let { textOf(it) ?: it.str("content") }
        val replyCount = replyText?.filter { it.isDigit() }?.toIntOrNull() ?: 0
        val existing = out.firstOrNull {
            (commentId != null && it.commentId == commentId) ||
                (it.commentId == null && it.text == text && it.author == author)
        }
        if (existing != null) {
            if (existing.replyToken == null && replyToken != null) {
                val index = out.indexOf(existing)
                out[index] = existing.copy(replyToken = replyToken, replyCount = maxOf(existing.replyCount, replyCount))
            }
            return
        }
        out.add(YouTubeComment(author, text, likes, commentId, replyCount, replyToken))
    }

    private fun addLegacyComment(entity: JsonObject, replyToken: String?, out: MutableList<YouTubeComment>) {
        val author = textOf(entity.obj("authorText"))
            ?: entity.str("author")
            ?: ""
        val text = textOf(entity.obj("contentText"))
            ?: entity.str("content")
            ?: ""
        if (text.isBlank()) return
        val id = entity.str("commentId")
        val likes = entity.obj("voteCount")?.str("simpleText")
            ?: entity.str("likeCount")
        val replyText = runCatching { textOf(entity.obj("replyCount")) }.getOrNull()
            ?: entity.str("replyCount")
        val replyCount = replyText?.filter { it.isDigit() }?.toIntOrNull() ?: 0
        val existing = out.firstOrNull {
            (id != null && it.commentId == id) ||
                (it.commentId == null && it.text == text && it.author == author)
        }
        if (existing != null) return
        out.add(YouTubeComment(author, text, likes, id, replyCount, replyToken))
    }

    // ---------------------------- Reproducción ------------------------------

    /**
     * NewPipe Extractor resuelve firmas y tokens; hablar InnerTube a pelo
     * devuelve LOGIN_REQUIRED por el chequeo anti-bot de YouTube.
     */
    fun resolveStream(videoId: String, audioOnly: Boolean = false): StreamResult =
        NewPipeResolver.resolve(videoId, audioOnly)

    // ------------------------------- HTTP -----------------------------------

    /**
     * POST con reintento y diagnóstico por tipo de fallo. Solo reintenta lo que
     * tiene sentido reintentar (429/5xx/red); un 400 no mejora por insistir, así
     * que falla rápido y dice qué endpoint y qué detalle devolvió YouTube.
     */
    private fun post(url: String, body: JsonObject, endpoint: String = url.substringAfter("/v1/")): JsonObject {
        val bodyText = body.toString()
        val auth = authHeadersProvider?.invoke()
        val builder = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .header("Origin", "https://www.youtube.com")
            .header("Referer", "https://www.youtube.com/")
            .header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
            )
            .post(bodyText.toRequestBody(jsonType))
        auth?.forEach { (name, value) -> builder.header(name, value) }
        val request = builder.build()
        if (!isCacheableRequest(url, endpoint)) {
            return fetchJson(request, endpoint)
        }
        val key = cacheKeyFor(url.substringBefore("?"), bodyText, authed = auth != null)
        val lock = stripedLocks[(key.hashCode() and 0x7fffffff) % stripedLocks.size]
        synchronized(lock) {
            val now = System.currentTimeMillis()
            memoryCache[key]?.let { entry ->
                if (now - entry.storedAt <= MEMORY_CACHE_TTL_MS) return entry.json
            }
            val store = responseStore
            if (store != null) {
                val raw = runCatching { store.read(key) }.getOrNull()
                if (!raw.isNullOrBlank()) {
                    val age = runCatching { store.ageMillis(key) }.getOrDefault(DISK_CACHE_SWR_MAX_MS + 1)
                    if (age <= DISK_CACHE_SWR_MAX_MS) {
                        val parsed = runCatching { JsonParser.parseString(raw).asJsonObject }.getOrNull()
                        if (parsed != null) {
                            memoryCache[key] = CacheEntry(now, parsed)
                            // stale-while-revalidate: entrega lo cacheado y refresca en silencio.
                            if (age > DISK_CACHE_FRESH_MS) {
                                scheduleBackgroundRefresh(request, endpoint, key)
                            }
                            return parsed
                        }
                    }
                }
            }
            val fresh = fetchJson(request, endpoint)
            memoryCache[key] = CacheEntry(now, fresh)
            responseStore?.let { st ->
                runCatching { st.write(key, fresh.toString()) }
            }
            return fresh
        }
    }

    private fun fetchJson(request: Request, endpoint: String): JsonObject {
        var lastError: InnerTubeException? = null
        for (attempt in 0..MAX_RETRIES) {
            if (attempt > 0) {
                // 400 ms, 1.2 s: suficiente para un rate limit momentáneo.
                Thread.sleep(BACKOFF_MS * (1L shl (attempt - 1)))
            }
            try {
                http.newCall(request).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    if (response.isSuccessful) {
                        return JsonParser.parseString(text).asJsonObject
                    }
                    lastError = classify(response.code, endpoint, text)
                }
            } catch (e: java.io.IOException) {
                lastError = InnerTubeException.Network(e)
            }
            if (lastError !is InnerTubeException.Retryable &&
                lastError !is InnerTubeException.ServerError &&
                lastError !is InnerTubeException.Network
            ) {
                throw lastError ?: InnerTubeException.Network(IllegalStateException("sin respuesta"))
            }
        }
        throw lastError ?: InnerTubeException.Network(IllegalStateException("sin respuesta"))
    }

    private fun isCacheableRequest(url: String, endpoint: String): Boolean {
        val clean = endpoint.substringBefore("?")
        if (clean.contains("like") || clean.contains("comment") ||
            clean.contains("edit_playlist") || clean.contains("playlist/create")
        ) {
            return false
        }
        return clean == "search" || clean.startsWith("browse") || clean.startsWith("next")
    }

    private fun cacheKeyFor(baseUrl: String, bodyText: String, authed: Boolean): String {
        val raw = baseUrl + "\n" + bodyText + (if (authed) "\n|auth" else "\n|anon")
        val digest = MessageDigest.getInstance("SHA-1").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun scheduleBackgroundRefresh(request: Request, endpoint: String, key: String) {
        if (!refreshingKeys.add(key)) return
        Thread({
            try {
                val fresh = fetchJson(request, endpoint)
                memoryCache[key] = CacheEntry(System.currentTimeMillis(), fresh)
                responseStore?.let { st -> runCatching { st.write(key, fresh.toString()) } }
            } catch (_: Throwable) {
                // Se conserva la copia cacheada; el usuario no ve el error de fondo.
            } finally {
                refreshingKeys.remove(key)
            }
        }, "yt-cache-refresh").apply { isDaemon = true }.start()
    }

    private fun classify(code: Int, endpoint: String, body: String): InnerTubeException = when (code) {
        400, 404 -> InnerTubeException.InvalidRequest(code, endpoint, errorDetail(body))
        401, 403, 429 -> InnerTubeException.Retryable(code, endpoint)
        in 500..599 -> InnerTubeException.ServerError(code, endpoint)
        else -> InnerTubeException.InvalidRequest(code, endpoint, errorDetail(body))
    }

    /** Saca el `error.message` del cuerpo de YouTube, que sí explica el fallo. */
    private fun errorDetail(body: String): String? = runCatching {
        JsonParser.parseString(body).asJsonObject
            .getAsJsonObject("error")
            ?.get("message")?.asString
    }.getOrNull()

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
            viewsText = textOf(video.obj("viewCountText"))
                ?: textOf(video.obj("shortViewCountText")),
        )
    }

    private fun parseMusicRenderer(item: JsonObject?): YouTubeItem? {
        if (item == null) return null
        val responsive = item.obj("musicResponsiveListItemRenderer")
        if (responsive != null) {
            val id = findVideoId(responsive) ?: return null
            val columns = responsive.arr("flexColumns")
            val title = columns?.firstOrNull()?.objOrNull()
                ?.obj("musicResponsiveListItemFlexColumnRenderer")
                ?.let { textOf(it.obj("text")) }
                ?: textOf(responsive.obj("title"))
                ?: "Sin título"
            val channel = columns?.at(1)?.objOrNull()
                ?.obj("musicResponsiveListItemFlexColumnRenderer")
                ?.let { textOf(it.obj("text")) }
                ?: ""
            val duration = responsive.arr("fixedColumns")?.at(0)?.objOrNull()
                ?.obj("musicResponsiveListItemFixedColumnRenderer")
                ?.let { textOf(it.obj("text")) }
            val thumb = thumbOf(
                responsive.obj("thumbnail")?.obj("musicThumbnailRenderer")?.obj("thumbnail"),
            ) ?: thumbOf(responsive.obj("thumbnail"))
            return YouTubeItem(id, title, channel, thumb, duration, kind = YouTubeKind.SONG)
        }

        val twoRow = item.obj("musicTwoRowItemRenderer") ?: return null
        val browseId = findBrowseId(twoRow)
        val videoId = findVideoId(twoRow)
        val key = browseId ?: videoId ?: return null
        val title = textOf(twoRow.obj("title")) ?: "Sin título"
        val subtitle = textOf(twoRow.obj("subtitle")).orEmpty()
        val kind = when {
            browseId?.startsWith("UC") == true -> YouTubeKind.ARTIST
            browseId?.startsWith("MPRE") == true -> YouTubeKind.PLAYLIST
            browseId?.startsWith("OLAK5uy_") == true -> YouTubeKind.ALBUM
            browseId?.startsWith("RD") == true -> YouTubeKind.MIX
            videoId != null -> YouTubeKind.SONG
            else -> YouTubeKind.ALBUM
        }
        val playable = kind == YouTubeKind.VIDEO || kind == YouTubeKind.SHORT || kind == YouTubeKind.SONG
        val thumb = thumbOf(
            twoRow.obj("thumbnail")?.obj("musicThumbnailRenderer")?.obj("thumbnail"),
        ) ?: thumbOf(twoRow.obj("thumbnail"))
        return YouTubeItem(
            videoId = if (playable) key else "",
            title = title,
            channel = subtitle,
            thumbnailUrl = thumb,
            duration = null,
            kind = kind,
            browseId = if (playable) null else browseId ?: key,
        )
    }

    private fun findBrowseId(element: JsonElement?): String? {
        if (element == null) return null
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            obj.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")?.let { return it }
            obj.entrySet().forEach { (_, value) -> findBrowseId(value)?.let { return it } }
        } else if (element.isJsonArray) {
            element.asJsonArray.forEach { value -> findBrowseId(value)?.let { return it } }
        }
        return null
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
        obj.str("simpleText")?.let { return unescapeHtml(it) }
        return obj.arr("runs")?.firstOrNull()?.objOrNull()?.str("text")?.let { unescapeHtml(it) }
    }

    /** YouTube devuelve entidades HTML en los textos (`&amp;`, `&quot;`…) y a veces
     *  con doble escape (`&amp;amp;`); se deshacen hasta que no quede ninguna. */
    private fun unescapeHtml(text: String): String {
        var current = text
        while (true) {
            val next = current
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
            if (next == current) return current
            current = next
        }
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
