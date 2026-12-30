package com.mohamedaminelouati.oplayer.ui.feature.youtube

import android.content.Intent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.YtChannelUpdate
import com.mohamedaminelouati.oplayer.data.YtSavedVideo
import com.mohamedaminelouati.oplayer.data.YtSubscription
import com.mohamedaminelouati.oplayer.data.youtube.ChannelFeedClient
import com.mohamedaminelouati.oplayer.data.youtube.DownloadKind
import com.mohamedaminelouati.oplayer.data.youtube.DownloadOption
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.musicOnlyItems
import com.mohamedaminelouati.oplayer.data.youtube.musicOnlyShelves
import com.mohamedaminelouati.oplayer.data.youtube.NewPipeResolver
import com.mohamedaminelouati.oplayer.data.youtube.StreamResult
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeDownloader
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeShelf
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyChip
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.ui.theme.Figtree
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyBrandPill
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyMediaGrid
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyScreenTitle
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotySectionHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeScreen(
    musicMode: Boolean,
    state: YouTubeSectionState,
    onPlay: (YouTubeItem, String, List<com.mohamedaminelouati.oplayer.media.RemoteItem>, Int) -> Unit,
    onPlayMusic: (YouTubeItem, String, List<com.mohamedaminelouati.oplayer.media.RemoteItem>, Int) -> Unit =
        { item, url, _, _ -> onPlay(item, url, emptyList(), 0) },
    playbackConnection: com.mohamedaminelouati.oplayer.media.PlaybackConnection? = null,
    onOpenDownloads: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    profileInitial: String = "R",
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val dao = remember(context) { AppDatabase.getDatabase(context).appDao() }

    val subscriptions by dao.getSubscriptionsFlow().collectAsStateWithLifecycle(emptyList())
    val updates by dao.getChannelUpdatesFlow().collectAsStateWithLifecycle(emptyList())
    val unseen by dao.getUnseenUpdateCountFlow().collectAsStateWithLifecycle(0)
    val saved by dao.getSavedVideosFlow().collectAsStateWithLifecycle(emptyList())
    val fromDay = remember { LocalDate.now().minusDays(45).toString() }
    val watchHistory by dao.getYouTubeStatsSinceFlow(fromDay).collectAsStateWithLifecycle(emptyList())

    var showNotifications by remember { mutableStateOf(false) }
    var channelVideos by remember { mutableStateOf<Pair<String, List<YouTubeItem>>?>(null) }
    var downloadTarget by remember { mutableStateOf<YouTubeItem?>(null) }
    var downloadOptions by remember { mutableStateOf<List<DownloadOption>>(emptyList()) }
    var optionsLoading by remember { mutableStateOf(false) }
    var optionsError by remember { mutableStateOf<String?>(null) }
    var selectedOption by remember { mutableStateOf<DownloadOption?>(null) }
    val downloadState by YouTubeDownloader.state.collectAsStateWithLifecycle()
    val downloadTasks by remember(dao) { dao.getDownloadTasksFlow() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val queueCount = downloadTasks.count {
        it.status == com.mohamedaminelouati.oplayer.data.DownloadTask.STATUS_PENDING ||
            it.status == com.mohamedaminelouati.oplayer.data.DownloadTask.STATUS_RUNNING
    }
    var flyingThumb by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(flyingThumb) {
        if (flyingThumb != null) {
            kotlinx.coroutines.delay(650)
            flyingThumb = null
        }
    }
    val audioOnlyPrefs = remember(context) { com.mohamedaminelouati.oplayer.data.ThemePreferences(context) }
    val audioOnlyVideos by audioOnlyPrefs.audioOnlyVideos.collectAsStateWithLifecycle(initialValue = false)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cachePrefs = remember(context) { context.getSharedPreferences("yt_home_cache", android.content.Context.MODE_PRIVATE) }
    val cacheKey = if (musicMode) "music_home" else "youtube_home"
    var showFilterSheet by remember { mutableStateOf(false) }
    // Bloque C: chips de filtro del feed y menu del avatar.
    var feedFilter by remember { mutableStateOf(FeedFilter.ALL) }
    var showFeedFilters by remember { mutableStateOf(true) }
    var showProfileMenu by remember { mutableStateOf(false) }
    // F1-B: detalle estilo SnapTube abierto desde las tarjetas del feed.
    var detailItem by remember { mutableStateOf<YouTubeItem?>(null) }
    // F1-B/E: sesión de YouTube (cookies capturadas por el login WebView).
    var loggedIn by remember {
        mutableStateOf(com.mohamedaminelouati.oplayer.data.youtube.YouTubeAccount.isLoggedIn(context))
    }
    var showLoginDialog by remember { mutableStateOf(false) }
    // F1-D: ficha de canal, página de playlist/mix y cola de la colección.
    var channelScreen by remember { mutableStateOf<Pair<String, String>?>(null) }
    var playlistScreen by remember { mutableStateOf<YouTubeItem?>(null) }
    var queueOverride by remember { mutableStateOf<List<YouTubeItem>?>(null) }
    // F1-E: biblioteca de YouTube (Ver más tarde / Mis listas) y datos de cuenta.
    var libraryScreen by remember { mutableStateOf<YouTubeLibraryMode?>(null) }
    var accountSubs by remember { mutableStateOf<List<YouTubeItem>>(emptyList()) }
    var accountHistory by remember { mutableStateOf<List<YouTubeItem>>(emptyList()) }

    val visibleTabs = if (musicMode) {
        // Sin "Suscripciones": en musica se siguen artistas, no canales de video.
        listOf("Inicio", "Explorar", "Artistas", "Historial")
    } else {
        listOf("Inicio", "Shorts", "Suscripciones", "Historial")
    }

    /** Lista visible de la que salió la pulsación, para armar la cola real. */
    fun buildQueueCandidates(item: YouTubeItem): List<YouTubeItem> {
        // F1-D: si venimos de una playlist/canal abierto, esa es la cola real.
        queueOverride?.let { list ->
            if (list.any { it.videoId == item.videoId }) {
                val playable = list.filter { it.isPlayable && it.videoId.isNotBlank() }
                val index = playable.indexOfFirst { it.videoId == item.videoId }.coerceAtLeast(0)
                val ordered = playable.drop(index) + playable.take(index)
                return (listOf(item) + ordered).distinctBy { it.videoId }
            }
        }
        // Si venimos de una ficha (artista, álbum, lista) esa es la cola real:
        // antes se ignoraba y al pulsar una canción suelta la cola quedaba con
        // una sola pista, que es la razón de que "repitiera la misma canción".
        channelVideos?.let { (_, songs) ->
            if (songs.any { it.videoId == item.videoId }) return songs
        }
        val shelvesFlat = state.shelves.flatMap { it.items }
        val fromShelves = shelvesFlat.firstOrNull { it.videoId == item.videoId }
            ?.let { shelvesFlat }
        val base = fromShelves
            ?: state.shorts.takeIf { list -> list.any { it.videoId == item.videoId } }
            ?: state.items.takeIf { list -> list.any { it.videoId == item.videoId } }
            ?: state.shelves.flatMap { it.items }
        val playable = base.filter { it.isPlayable && it.videoId.isNotBlank() }
        val index = playable.indexOfFirst { it.videoId == item.videoId }.coerceAtLeast(0)
        val ordered = playable.drop(index) + playable.take(index)
        return (listOf(item) + ordered).distinctBy { it.videoId }
    }

    /** Resuelve stream + cola (F1-B: compartido entre reproductor externo y detalle embebido). */
    suspend fun resolveQueue(item: YouTubeItem, audioOnly: Boolean): InlineResolution? {
        val queueCandidates = buildQueueCandidates(item)
        val wantAudio = audioOnly || musicMode || audioOnlyVideos
        val result = com.mohamedaminelouati.oplayer.data.youtube.YouTubeStreamPrefetch
            .consume(item.videoId, wantAudio)
            ?: withContext(Dispatchers.IO) {
                InnerTubeClient.resolveStream(item.videoId, audioOnly = wantAudio)
            }
        com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(item.videoId, "t1")
        val firstUrl = when (result) {
            is StreamResult.Merged -> {
                com.mohamedaminelouati.oplayer.data.youtube.MergeUri
                    .encode(result.videoUrl, result.audioUrl)
            }
            is StreamResult.Success -> result.url
            is StreamResult.Failure -> {
                state.message = result.message
                null
            }
        }
        if (firstUrl == null) return null
        // Un video sin stream progresivo solo trae audio: se abre el
        // reproductor de musica en vez de una superficie de video vacia.
        val asMusic = musicMode || (result as? StreamResult.Success)?.audioOnlyFallback == true
        // Tres entradas bastan para anterior/siguiente y el paso automatico.
        // Resolver 12 en serie retrasaba la primera imagen varios segundos.
        val queue = withContext(Dispatchers.IO) {
            queueCandidates.take(REMOTE_QUEUE_PREFETCH)
                .map { candidate ->
                    async(Dispatchers.IO) {
                        if (candidate.videoId == item.videoId) {
                            com.mohamedaminelouati.oplayer.media.RemoteItem(
                                url = firstUrl,
                                title = item.title,
                                artist = item.channel,
                                artworkUrl = item.thumbnailUrl,
                                mediaId = "vaulttube://youtube/${item.videoId}",
                            )
                        } else {
                            runCatching {
                                val wantQueueAudio = musicMode || audioOnlyVideos
                                val prefetched = com.mohamedaminelouati.oplayer.data.youtube.YouTubeStreamPrefetch
                                    .consume(candidate.videoId, wantQueueAudio)
                                val resolved = prefetched ?: InnerTubeClient.resolveStream(
                                    candidate.videoId,
                                    audioOnly = wantQueueAudio,
                                )
                                val url = when (resolved) {
                                    is StreamResult.Merged -> com.mohamedaminelouati.oplayer.data.youtube
                                        .MergeUri.encode(resolved.videoUrl, resolved.audioUrl)
                                    is StreamResult.Success -> resolved.url
                                    is StreamResult.Failure -> null
                                }
                                url?.let {
                                    com.mohamedaminelouati.oplayer.media.RemoteItem(
                                        url = it,
                                        title = candidate.title,
                                        artist = candidate.channel,
                                        artworkUrl = candidate.thumbnailUrl,
                                        mediaId = "vaulttube://youtube/${candidate.videoId}",
                                    )
                                }
                            }.getOrNull()
                        }
                    }
                }
                .awaitAll()
                .filterNotNull()
        }
        val startIndex = queue.indexOfFirst { it.mediaId == "vaulttube://youtube/${item.videoId}" }
            .coerceAtLeast(0)
        val withQueue = queue.ifEmpty {
            listOf(
                com.mohamedaminelouati.oplayer.media.RemoteItem(
                    url = firstUrl,
                    title = item.title,
                    artist = item.channel,
                    artworkUrl = item.thumbnailUrl,
                    mediaId = "vaulttube://youtube/${item.videoId}",
                ),
            )
        }
        return InlineResolution(firstUrl, withQueue, startIndex, asMusic)
    }

    fun play(item: YouTubeItem) {
        if (state.resolvingId != null) return
        state.resolvingId = item.videoId
        state.message = null
        com.mohamedaminelouati.oplayer.util.YouTubePerf.start(item.videoId)
        scope.launch {
            try {
                val resolved = resolveQueue(item, audioOnly = false) ?: return@launch
                if (resolved.asMusic) {
                    onPlayMusic(item, resolved.firstUrl, resolved.queue, resolved.startIndex)
                } else {
                    onPlay(item, resolved.firstUrl, resolved.queue, resolved.startIndex)
                }
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                state.message = t.message ?: "No se pudo reproducir"
            } finally {
                state.resolvingId = null
            }
        }
    }

    var detailPlayJob by remember { mutableStateOf<Job?>(null) }

    /** F1-B: reproducción embebida en el detalle (no navega al reproductor externo). */
    fun playDetailInline(item: YouTubeItem, backgroundAudio: Boolean = false) {
        val connection = playbackConnection
        if (connection == null) {
            play(item)
            return
        }
        detailPlayJob?.cancel()
        state.resolvingId = item.videoId
        state.message = null
        com.mohamedaminelouati.oplayer.util.YouTubePerf.start(item.videoId)
        detailPlayJob = scope.launch {
            try {
                val resolved = resolveQueue(item, audioOnly = backgroundAudio) ?: return@launch
                com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.set(resolved.queue)
                connection.playRemoteQueue(
                    items = resolved.queue,
                    startIndex = resolved.startIndex,
                    isVideo = !(backgroundAudio || resolved.asMusic),
                )
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                state.message = t.message ?: "No se pudo reproducir"
            } finally {
                if (state.resolvingId == item.videoId) state.resolvingId = null
            }
        }
    }

    var searchJob by remember { mutableStateOf<Job?>(null) }
    var homeJob by remember { mutableStateOf<Job?>(null) }

    fun search() {
        val term = state.query.trim()
        if (term.isEmpty()) return
        searchJob?.cancel()
        state.isSearching = true
        state.searchQuery = term
        state.message = null
        state.searchError = null
        searchJob = scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (musicMode) InnerTubeClient.searchMusic(term) else InnerTubeClient.searchVideos(term)
                }
                state.items = if (musicMode) result.musicOnlyItems() else result
                state.searchError = if (result.isEmpty()) "Sin resultados para \"$term\"" else null
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                state.searchError = t.message ?: "No se pudo conectar con YouTube"
            } finally {
                state.isSearching = false
            }
        }
    }

    /** Consulta que alimenta el feed principal; debe coincidir con su token. */
    var homeQuery by remember { mutableStateOf("tendencias") }

    fun loadHome(force: Boolean = false) {
        if (state.isLoading) return
        if (!force && state.homeLoaded && state.shelves.isNotEmpty()) return
        homeJob?.cancel()
        state.isLoading = true
        state.message = null
        state.homeLoadMoreError = null
        if (force) {
            state.homeContinuation = null
            state.homeExhausted = false
            state.shelves = emptyList()
        }
        homeJob = scope.launch {
            // Token y consulta del feed principal, para que el scroll infinito
            // continue exactamente la lista que el usuario esta viendo.
            var nextToken: String? = null
            var feedQuery = "tendencias"
            try {
                val result = withContext(Dispatchers.IO) {
                    if (musicMode) {
                        // F2: se conserva el inicio de YouTube Music tal cual (estantes
                        // personalizados + base). Solo se añade el cursor real para el
                        // scroll infinito con browseMusicPage.
                        val page = runCatching { InnerTubeClient.browseMusicPage(null) }.getOrNull()
                        val base = page?.first?.filter { it.items.isNotEmpty() }
                            ?: runCatching { InnerTubeClient.browseMusicShelves() }.getOrDefault(emptyList())
                        nextToken = page?.second ?: "more"
                        feedQuery = ""
                        val stats = dao.getPlayStatsSinceFlow(fromDay).first()
                        val profile = com.mohamedaminelouati.oplayer.data.UserProfilePreferences.state.value
                        val savedTitles = dao.getSavedVideosFlow().first().map { it.title }
                        val taste = com.mohamedaminelouati.oplayer.domain.taste.TasteEngine.profile(
                            stats = stats,
                            userProfile = profile,
                            savedTitles = savedTitles,
                        )
                        val personal = taste.topArtists.take(3).mapNotNull { seed ->
                            val songs = runCatching { InnerTubeClient.searchMusic(seed.value) }.getOrDefault(emptyList())
                            if (songs.isEmpty()) null else YouTubeShelf("Porque escuchaste ${seed.value}", songs.take(12))
                        }
                        val forYou = taste.seeds.take(4).mapNotNull { seed ->
                            val songs = runCatching { InnerTubeClient.searchMusic(seed) }.getOrDefault(emptyList())
                            if (songs.isEmpty()) null else YouTubeShelf("Para ti: $seed", songs.take(12))
                        }
                        (forYou + personal + base).distinctBy { it.title }.ifEmpty {
                            listOf(YouTubeShelf("Música", runCatching { InnerTubeClient.searchMusic("música") }.getOrDefault(emptyList())))
                                .filter { it.items.isNotEmpty() }
                        }
                    } else {
                        // F1-A: lote inicial pequeño (15–20) con su cursor de continuación.
                        // El scroll infinito pide las páginas siguientes con este token.
                        val stats = dao.getPlayStatsSinceFlow(fromDay).first()
                        val profile = com.mohamedaminelouati.oplayer.data.UserProfilePreferences.state.value
                        val taste = com.mohamedaminelouati.oplayer.domain.taste.TasteEngine.profile(
                            stats = stats,
                            userProfile = profile,
                        )
                        val seed = taste.seeds.firstOrNull() ?: "tendencias"
                        val shelves = mutableListOf<YouTubeShelf>()
                        val first = runCatching {
                            InnerTubeClient.searchVideosPage(seed, null)
                        }.getOrNull()
                        if (first != null && first.items.isNotEmpty()) {
                            nextToken = first.continuation
                            feedQuery = seed
                            shelves.add(YouTubeShelf("Para ti", first.items))
                        }
                        // Si la primera búsqueda no trajo nada, se intenta el feed propio.
                        if (shelves.isEmpty()) {
                            val feed = runCatching { InnerTubeClient.browseHome() }.getOrDefault(emptyList())
                                .filter { it.items.isNotEmpty() }
                            if (feed.isNotEmpty()) shelves.addAll(feed)
                        }
                        shelves.distinctBy { it.title + (it.items.firstOrNull()?.stableKey ?: "") }
                            .filter { it.items.isNotEmpty() }
                    }
                }
                if (result.isNotEmpty()) {
                    state.shelves = result
                    state.homeLoaded = true
                    state.message = null
                    // Se conserva el token: antes se ponia a null justo aqui y el
                    // scroll infinito del inicio pedia paginas vacias.
                    state.homeContinuation = nextToken
                    homeQuery = feedQuery
                    withContext(Dispatchers.IO) {
                        cachePrefs.edit().putString(cacheKey, com.google.gson.Gson().toJson(result)).apply()
                    }
                } else if (state.shelves.isEmpty()) {
                    state.message = "No se pudo cargar el inicio. Pulsa reintentar."
                }
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                if (state.shelves.isEmpty()) {
                    state.message = t.message ?: "No se pudo cargar el inicio"
                }
            } finally {
                state.isLoading = false
            }
        }
    }

    var homePage by remember { mutableStateOf(0) }

    /** Busca mas contenido para el inicio. Antes pedia query=null (0 resultados). */
    fun loadMoreHome() {
        if (state.isLoading || state.isLoadingMore) return
        val token = state.homeContinuation
        if (token == null) {
            state.homeExhausted = true
            return
        }
        state.isLoadingMore = true
        state.homeLoadMoreError = null
        scope.launch {
            try {
                if (musicMode) {
                    // F2: continuación real de FEmusic_home; si no trae estantes,
                    // se pagina con las semillas de «Descubre» (browseMusicMore).
                    var next = "more"
                    val fromToken: Pair<List<YouTubeShelf>, String?> = if (token != "more") {
                        withContext(Dispatchers.IO) {
                            runCatching { InnerTubeClient.browseMusicPage(token) }
                                .getOrDefault(emptyList<YouTubeShelf>() to null)
                        }
                    } else {
                        emptyList<YouTubeShelf>() to null
                    }
                    var freshShelves = fromToken.first
                    if (freshShelves.isNotEmpty()) {
                        next = fromToken.second ?: "more"
                    } else {
                        freshShelves = withContext(Dispatchers.IO) {
                            runCatching { InnerTubeClient.browseMusicMore(homePage) }.getOrDefault(emptyList())
                        }
                        next = "more"
                    }
                    val knownTitles = state.shelves.map { it.title }.toSet()
                    val added = freshShelves.filter { it.title !in knownTitles }
                    if (added.isNotEmpty()) {
                        state.shelves = state.shelves + added
                        state.homeContinuation = next
                    } else if (next == "more") {
                        state.homeContinuation = null
                        state.homeExhausted = true
                    } else {
                        state.homeContinuation = next
                    }
                } else {
                    val page = withContext(Dispatchers.IO) {
                        InnerTubeClient.searchVideosPage(homeQuery, token)
                    }
                    state.homeContinuation = page.continuation
                    if (page.continuation == null || page.items.isEmpty()) state.homeExhausted = true
                    val known = state.shelves.flatMap { shelf -> shelf.items.map { it.stableKey } }.toSet()
                    val fresh = page.items.filterNot { it.stableKey in known }
                    if (fresh.isNotEmpty()) {
                        // Bloque C: el lote nuevo se acumula en "Para ti" en lugar de
                        // crear un estante repetido por cada pagina.
                        val targetIndex = state.shelves.indexOfFirst { it.title == "Para ti" }
                        state.shelves = if (targetIndex >= 0) {
                            state.shelves.toMutableList().also { list ->
                                val target = list[targetIndex]
                                list[targetIndex] = target.copy(items = target.items + fresh)
                            }
                        } else {
                            state.shelves + YouTubeShelf("Para ti", fresh)
                        }
                    }
                }
                homePage++
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                // El error se muestra en el pie del feed, sin mover el scroll.
                state.homeLoadMoreError = t.message ?: "No se pudo cargar más"
            } finally {
                state.isLoadingMore = false
            }
        }
    }

    // F1-A: al salir de Inicio se cancelan las peticiones del feed (pestaña obsoleta).
    androidx.compose.runtime.LaunchedEffect(state.selectedTab) {
        if (state.selectedTab != 0) {
            homeJob?.cancel()
            state.isLoading = false
            state.isLoadingMore = false
        }
    }

    fun loadMoreSearch() {
        if (state.isSearching || state.searchQuery.isBlank()) return
        state.isSearching = true
        scope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    if (musicMode) {
                        com.mohamedaminelouati.oplayer.data.youtube.YouTubePage(
                            InnerTubeClient.searchMusic(state.searchQuery).musicOnlyItems(),
                            null,
                        )
                    } else {
                        InnerTubeClient.searchVideosPage(null, state.continuation)
                            .let { if (it.items.isEmpty()) InnerTubeClient.searchVideosPage(state.searchQuery + " más", null) else it }
                    }
                }
                state.continuation = page.continuation
                if (page.items.isNotEmpty()) {
                    state.items = (state.items + page.items).distinctBy { it.stableKey }
                }
            } catch (t: Throwable) {
                if (state.items.isEmpty()) state.message = t.message ?: "No se pudieron cargar más resultados"
            } finally {
                state.isSearching = false
            }
        }
    }

    var loadingShorts by remember { mutableStateOf(false) }
    /** Rota la semilla del feed de Shorts cuando el token se agota. */
    var shortsSeed by remember { mutableStateOf(0) }

    fun loadMoreShorts(force: Boolean = false) {
        if (loadingShorts) return
        if (!force && state.shortsContinuation == null && state.shorts.isNotEmpty()) return
        loadingShorts = true
        state.shortsError = null
        scope.launch {
            try {
                val page = withContext(Dispatchers.IO) {
                    if (force) {
                        // Reintento: siguiente semilla, para no repetir el feed agotado.
                        shortsSeed += 1
                        InnerTubeClient.browseShortsPage(null, shortsSeed)
                    } else {
                        InnerTubeClient.browseShortsPage(state.shortsContinuation, shortsSeed)
                    }
                }
                val added = page.items
                    .filter { it.videoId.isNotBlank() }
                    .map { it.copy(isShort = true, kind = YouTubeKind.SHORT) }
                    .filterNot { candidate -> state.shorts.any { it.videoId == candidate.videoId } }
                state.shortsContinuation = page.continuation
                if (added.isNotEmpty()) state.shorts = state.shorts + added
                if (state.shorts.isEmpty()) {
                    state.shortsError = "No se pudieron cargar Shorts. Pulsa reintentar."
                }
            } catch (t: Throwable) {
                if (state.shorts.isEmpty()) {
                    state.shortsError = t.message ?: "No se pudieron cargar Shorts"
                }
            } finally {
                loadingShorts = false
            }
        }
    }

    fun toggleSubscribe(item: YouTubeItem) {
        val channelId = item.channelId ?: return
        scope.launch(Dispatchers.IO) {
            val existing = dao.getSubscription(channelId)
            if (existing != null) {
                dao.deleteSubscription(channelId)
            } else {
                dao.upsertSubscription(
                    YtSubscription(
                        channelId = channelId,
                        name = item.channel.ifBlank { "Canal" },
                        avatarUrl = item.thumbnailUrl,
                    ),
                )
            }
        }
    }

    fun toggleSaved(item: YouTubeItem) {
        val accountActive = loggedIn
        scope.launch(Dispatchers.IO) {
            if (dao.getSavedVideo(item.videoId) != null) {
                dao.deleteSavedVideo(item.videoId)
            } else {
                dao.upsertSavedVideo(
                    YtSavedVideo(
                        videoId = item.videoId,
                        title = item.title,
                        channel = item.channel,
                        thumbnailUrl = item.thumbnailUrl,
                        duration = item.duration,
                    ),
                )
                if (accountActive && item.videoId.isNotBlank()) {
                    // F1-E: con sesión, «Guardar» también añade a Ver más tarde de la cuenta.
                    runCatching { InnerTubeClient.addToWatchLater(item.videoId) }
                }
            }
        }
    }

    fun openDownload(item: YouTubeItem) {
        downloadTarget = item
        downloadOptions = emptyList()
        selectedOption = null
        optionsError = null
        optionsLoading = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { NewPipeResolver.listDownloadOptions(item.videoId) }
            }
            optionsLoading = false
            result
                .onSuccess { all ->
                    val filtered = if (musicMode) all.filter { it.kind == DownloadKind.AUDIO } else all
                    downloadOptions = filtered
                    if (filtered.isEmpty()) {
                        optionsError = if (musicMode) "No hay audio disponible" else "Sin formatos disponibles"
                    }
                }
                .onFailure { optionsError = it.message ?: "No se pudieron leer las calidades" }
        }
    }

    fun downloadCollectionAll(items: List<YouTubeItem>, title: String) {
        val songs = items.filter { it.isPlayable && it.videoId.isNotBlank() }.take(25)
        if (songs.isEmpty()) {
            state.message = "No hay canciones descargables en $title"
            return
        }
        scope.launch {
            state.message = "Preparando descarga de ${songs.size} canciones…"
            var queued = 0
            for (song in songs) {
                val options = withContext(Dispatchers.IO) {
                    runCatching { NewPipeResolver.listDownloadOptions(song.videoId) }.getOrDefault(emptyList())
                }
                val audio = options.firstOrNull { it.kind == DownloadKind.AUDIO } ?: continue
                YouTubeDownloader.enqueue(context, song, audio, true)
                queued++
            }
            state.message = if (queued > 0) {
                "Descargando $queued canciones de $title"
            } else {
                "No se pudieron preparar las descargas"
            }
            if (queued > 0) flyingThumb = songs.first().thumbnailUrl
        }
    }

    fun downloadCollection(item: YouTubeItem) {
        val browseId = item.browseId
        scope.launch {
            state.message = "Leyendo ${item.title}…"
            val songs = withContext(Dispatchers.IO) {
                runCatching {
                    when {
                        browseId.isNullOrBlank() -> InnerTubeClient.searchMusic(item.title)
                        item.kind == YouTubeKind.ARTIST -> InnerTubeClient.browseArtist(browseId)
                            .flatMap { shelf -> shelf.items }
                            .distinctBy { it.stableKey }
                        item.kind == YouTubeKind.ALBUM -> InnerTubeClient.browseAlbum(browseId)?.items.orEmpty()
                        item.kind == YouTubeKind.PLAYLIST || item.kind == YouTubeKind.MIX ->
                            InnerTubeClient.browsePlaylist(browseId)
                        else -> InnerTubeClient.searchMusic(item.title)
                    }
                }.getOrDefault(emptyList())
            }
            if (songs.isEmpty()) {
                state.message = "No se pudo abrir ${item.title}"
            } else {
                downloadCollectionAll(songs, item.title)
            }
        }
    }

    fun openChannel(channelId: String, name: String) {
        if (!musicMode) {
            channelScreen = channelId to name
            return
        }
        scope.launch {
            state.message = null
            val videos = withContext(Dispatchers.IO) { runCatching { InnerTubeClient.browseChannel(channelId) }.getOrDefault(emptyList()) }
            if (videos.isEmpty()) state.message = "No se pudieron cargar los vídeos del canal" else channelVideos = name to videos
        }
    }

    /** F1-D: Reproducir todo / Aleatorio desde una playlist con cola real. */
    fun playPlaylistItems(items: List<YouTubeItem>, shuffle: Boolean) {
        val playable = items.filter { it.isPlayable && it.videoId.isNotBlank() }
        if (playable.isEmpty()) return
        val ordered = if (shuffle) playable.shuffled() else playable
        queueOverride = ordered
        val first = ordered.first()
        if (musicMode) play(first) else detailItem = first
    }

    fun openMusicCollection(item: YouTubeItem) {
        val browseId = item.browseId
        scope.launch {
            state.message = null
            val songs = withContext(Dispatchers.IO) {
                runCatching {
                    when {
                        browseId.isNullOrBlank() -> InnerTubeClient.searchMusic(item.title)
                        item.kind == YouTubeKind.ARTIST -> InnerTubeClient.browseArtist(browseId)
                            .flatMap { shelf -> shelf.items }
                            .distinctBy { it.stableKey }
                        item.kind == YouTubeKind.ALBUM -> InnerTubeClient.browseAlbum(browseId)
                            ?.items
                            .orEmpty()
                        item.kind == YouTubeKind.PLAYLIST || item.kind == YouTubeKind.MIX ->
                            InnerTubeClient.browsePlaylist(browseId)
                        else -> InnerTubeClient.searchMusic(item.title)
                    }
                }.getOrDefault(emptyList())
            }
            if (songs.isEmpty()) {
                state.message = "No se pudo abrir ${item.title}"
            } else {
                // Si el artista abierto no esta seguido, se recuerda como candidato
                // para poder seguirlo desde su ficha.
                if (musicMode && item.kind == YouTubeKind.ARTIST) {
                    state.lastOpenedArtist = item
                }
                channelVideos = item.title to songs
            }
        }
    }

    /** F1-D: en YouTube las colecciones abren su página; en música se mantiene el diálogo. */
    fun openCollection(item: YouTubeItem) {
        if (musicMode) {
            openMusicCollection(item)
            return
        }
        playlistScreen = item
    }

    fun startMix(item: YouTubeItem) {
        if (item.videoId.isBlank()) return
        scope.launch {
            state.message = null
            val mix = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.browseMix(item.videoId) }.getOrDefault(emptyList())
            }
            if (mix.isEmpty()) {
                state.message = "No se pudo crear la mezcla"
            } else {
                channelVideos = "Mezcla · ${item.title}" to mix.distinctBy { it.videoId }
            }
        }
    }

    LaunchedEffect(musicMode) {
        if (state.shelves.isEmpty()) {
            cachePrefs.getString(cacheKey, null)?.let { json ->
                runCatching {
                    com.google.gson.Gson().fromJson<List<YouTubeShelf>>(
                        json,
                        object : com.google.gson.reflect.TypeToken<List<YouTubeShelf>>() {}.type,
                    )
                }.getOrNull()?.let { cached ->
                    val visible = if (musicMode) cached.musicOnlyShelves() else cached
                    if (state.shelves.isEmpty()) state.shelves = visible
                }
            }
        }
        loadHome()
    }

    LaunchedEffect(subscriptions.map { it.channelId }) {
        if (subscriptions.isEmpty()) return@LaunchedEffect
        val now = System.currentTimeMillis()
        if (now - state.lastUpdatesCheck < 10 * 60 * 1000L) return@LaunchedEffect
        state.lastUpdatesCheck = now
        withContext(Dispatchers.IO) {
            subscriptions.forEach { subscription ->
                ChannelFeedClient.latestVideos(subscription.channelId).take(3).forEach { video ->
                    dao.upsertChannelUpdate(
                        YtChannelUpdate(
                            videoId = video.videoId,
                            channelId = subscription.channelId,
                            channelName = subscription.name,
                            title = video.title,
                            thumbnailUrl = video.thumbnailUrl,
                        ),
                    )
                }
            }
        }
    }

    // F1-E: suscripciones e historial de la cuenta se cargan al entrar con sesión.
    val selectedTabForAccount = state.selectedTab
    LaunchedEffect(selectedTabForAccount, loggedIn, musicMode) {
        if (musicMode || !loggedIn) return@LaunchedEffect
        if (selectedTabForAccount == 2 && accountSubs.isEmpty()) {
            accountSubs = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.accountSubscriptions() }.getOrDefault(emptyList())
            }
        }
        if (selectedTabForAccount == 3 && accountHistory.isEmpty()) {
            accountHistory = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.accountHistory() }.getOrDefault(emptyList())
            }
        }
    }

    if (showNotifications) {
        ModalBottomSheet(onDismissRequest = { showNotifications = false }, sheetState = sheetState) {
            LaunchedEffect(Unit) { dao.markAllUpdatesSeen() }
            Text(
                "Novedades de tus canales",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (updates.isEmpty()) {
                Text(
                    "Suscríbete a canales para ver aquí sus últimos vídeos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(updates, key = { it.videoId }) { update ->
                        UpdateRow(update) {
                            showNotifications = false
                            play(
                                YouTubeItem(
                                    videoId = update.videoId,
                                    title = update.title,
                                    channel = update.channelName,
                                    thumbnailUrl = update.thumbnailUrl,
                                    duration = null,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    // VT-501: con la busqueda abierta el gesto pertenece a la pantalla, no al pager.
    // En Shorts el gesto vertical es del pager de clips, asi que la seccion tampoco
    // cede el swipe horizontal (SOL-2026-12-09-005).
    com.mohamedaminelouati.oplayer.ui.navigation.GateSectionSwipe(
        blocked = state.searchExpanded ||
            (!musicMode && state.selectedTab == YouTubeSectionState.SHORTS_TAB),
    )

    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        ) {
            // F1 (entrevista YouTube): marca a la izquierda; campana, avatar y lupa a la derecha.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (musicMode) {
                    // F2 · YT Music estilo Spotify: buscador fijo arriba.
                    Surface(
                        onClick = { state.searchExpanded = true },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "¿Qué quieres escuchar?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "SpotyRip · YouTube",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    )
                }
                IconButton(onClick = { showNotifications = true }) {
                    BadgedBox(badge = {
                        if (unseen > 0) Badge { Text(if (unseen > 99) "99+" else "$unseen") }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Novedades")
                    }
                }
                Box {
                    IconButton(onClick = { showProfileMenu = true }) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = profileInitial.take(1).uppercase(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { showProfileMenu = false },
                    ) {
                        if (loggedIn) {
                            DropdownMenuItem(
                                text = { Text("Sesión de YouTube activa") },
                                onClick = { showProfileMenu = false },
                            )
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión de YouTube") },
                                onClick = {
                                    showProfileMenu = false
                                    com.mohamedaminelouati.oplayer.data.youtube.YouTubeAccount.logout(context)
                                    loggedIn = false
                                    state.message = "Sesión de YouTube cerrada"
                                },
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Iniciar sesión en YouTube") },
                                onClick = {
                                    showProfileMenu = false
                                    showLoginDialog = true
                                },
                            )
                        }
                        if (!musicMode) {
                            DropdownMenuItem(
                                text = { Text("Ver más tarde") },
                                onClick = {
                                    showProfileMenu = false
                                    libraryScreen = YouTubeLibraryMode.WATCH_LATER
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Mis listas") },
                                onClick = {
                                    showProfileMenu = false
                                    libraryScreen = YouTubeLibraryMode.PLAYLISTS
                                },
                            )
                        }
                        if (!musicMode && state.selectedTab == 0) {
                            DropdownMenuItem(
                                text = { Text(if (showFeedFilters) "Ocultar filtros del feed" else "Mostrar filtros del feed") },
                                onClick = {
                                    showProfileMenu = false
                                    showFeedFilters = !showFeedFilters
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Descargas") },
                            onClick = {
                                showProfileMenu = false
                                onOpenDownloads()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Ajustes") },
                            onClick = {
                                showProfileMenu = false
                                onSettingsClick()
                            },
                        )
                    }
                }
                if (!musicMode) {
                    IconButton(onClick = { state.searchExpanded = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                }
            }
        }

        // SpotyRip: pestanas como chips tipo pildora (activo crema / texto bordo).
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            itemsIndexed(visibleTabs) { index, label ->
                val selected = state.selectedTab == index
                SpotyChip(
                    label = label,
                    selected = selected,
                    modifier = Modifier.clickable { state.selectedTab = index },
                )
            }
        }

        // Bloque C: chips de filtro del feed (Todo, Musica, En vivo, Cortos...).
        if (!musicMode && state.selectedTab == 0 && showFeedFilters) {
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(FeedFilter.entries) { filter ->
                    FilterChip(
                        selected = feedFilter == filter,
                        onClick = { feedFilter = filter },
                        label = { Text(filter.label) },
                    )
                }
            }
        }

        if (downloadState != null) {
            DownloadChip(onOpenDownloads = onOpenDownloads)
        }

        state.message?.let {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { loadHome(true) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reintentar")
                }
            }
        }

        when {
            state.selectedTab == 1 && musicMode -> {
                MusicExplore(
                    state = state,
                    savedIds = saved.map { it.videoId }.toSet(),
                    subscriptions = subscriptions,
                    onPlay = ::play,
                    onOpenCollection = ::openMusicCollection,
                    onToggleSaved = ::toggleSaved,
                    onDownload = ::openDownload,
                    onLoadMore = ::loadMoreHome,
                    loadingMore = state.isLoadingMore,
                    onOpenDownloads = onOpenDownloads,
                )
            }
            state.selectedTab == 1 -> {
                LaunchedEffect(Unit) {
                    if (state.shorts.isEmpty() && !loadingShorts) loadMoreShorts()
                }
                ShortsPager(
                    items = state.shorts,
                    playbackConnection = playbackConnection,
                    savedIds = saved.map { it.videoId }.toSet(),
                    subscribedIds = subscriptions.map { it.channelId }.toSet(),
                    onNeedMore = { loadMoreShorts() },
                    error = state.shortsError,
                    onRetry = { loadMoreShorts(force = true) },
                    onToggleSaved = { toggleSaved(it) },
                    onToggleSubscribe = { toggleSubscribe(it) },
                    onDownload = { openDownload(it) },
                    onBack = { state.selectedTab = 0 },
                    onSearch = { state.searchExpanded = true },
                    onRefresh = { loadMoreShorts(force = true) },
                    loggedIn = loggedIn,
                    onRequestLogin = { showLoginDialog = true },
                    onOpenChannel = ::openChannel,
                )
            }
            state.selectedTab == 2 && musicMode -> {
                FollowedArtistsList(
                    artists = state.followedArtists,
                    onOpen = ::openMusicCollection,
                    onUnfollow = { state.toggleFollowedArtist(it) },
                )
            }
            state.selectedTab == 2 -> {
                val accountSubsList = if (loggedIn) {
                    accountSubs.mapNotNull { channel ->
                        channel.browseId?.let { id ->
                            YtSubscription(
                                channelId = id,
                                name = channel.title,
                                avatarUrl = channel.thumbnailUrl,
                            )
                        }
                    }
                } else emptyList()
                Column(modifier = Modifier.fillMaxSize()) {
                    if (!loggedIn) {
                        LoginRequiredBanner(
                            text = "Inicia sesión para ver tus suscripciones de YouTube. Mientras tanto se muestran las locales.",
                            onLogin = { showLoginDialog = true },
                        )
                    }
                    SubscriptionsList(
                        if (accountSubsList.isNotEmpty()) accountSubsList else subscriptions,
                        ::openChannel,
                    ) { channelId ->
                        scope.launch(Dispatchers.IO) { dao.deleteSubscription(channelId) }
                    }
                }
            }
            state.selectedTab == 3 -> {
                if (loggedIn && accountHistory.isNotEmpty()) {
                    AccountVideoList(
                        items = accountHistory,
                        onOpen = { item -> if (musicMode) play(item) else detailItem = item },
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (!loggedIn) {
                            LoginRequiredBanner(
                                text = "Inicia sesión para ver tu historial de YouTube. Mientras tanto se muestra el local.",
                                onLogin = { showLoginDialog = true },
                            )
                        }
                        WatchHistoryList(watchHistory, ::play)
                    }
                }
            }
            state.isLoading && state.shelves.isEmpty() -> {
                LoadingSkeleton()
            }
            else -> {
                HomeFeed(
                    state = state,
                    musicMode = musicMode,
                    subscriptions = subscriptions,
                    watchHistory = watchHistory,
                    savedIds = saved.map { it.videoId }.toSet(),
                    onPlay = { item -> if (musicMode) play(item) else detailItem = item },
                    onToggleSaved = ::toggleSaved,
                    onToggleSubscribe = ::toggleSubscribe,
                    onDownload = ::openDownload,
                    onOpenChannel = ::openChannel,
                    onOpenCollection = ::openCollection,
                    onRetry = { loadHome(true) },
                    onLoadMore = ::loadMoreHome,
                    loadingMore = state.isLoadingMore,
                    onDownloadCollection = ::downloadCollection,
                    filter = feedFilter,
                )
            }
        }
        FlyingDownloadThumb(thumb = flyingThumb)
    }
    // F1-E · Ver más tarde / Mis listas (overlay a pantalla completa).
    libraryScreen?.let { mode ->
        YouTubeLibraryScreen(
            mode = mode,
            loggedIn = loggedIn,
            saved = saved,
            onRequestLogin = { showLoginDialog = true },
            onOpenVideo = { item ->
                libraryScreen = null
                if (musicMode) play(item) else detailItem = item
            },
            onOpenPlaylist = { pl -> playlistScreen = pl },
            onRemoveSaved = { item -> toggleSaved(item) },
            onClose = { libraryScreen = null },
        )
    }
    // F1-D · Ficha de canal (overlay a pantalla completa).
    channelScreen?.let { (channelId, name) ->
        YouTubeChannelScreen(
            channelId = channelId,
            initialTitle = name,
            subscribed = subscriptions.any { it.channelId == channelId },
            onToggleSubscribe = { id, channelName, avatar ->
                toggleSubscribe(
                    YouTubeItem(
                        videoId = "",
                        title = channelName,
                        channel = channelName,
                        thumbnailUrl = avatar,
                        duration = null,
                        channelId = id,
                    ),
                )
            },
            onOpenVideo = { video -> if (musicMode) play(video) else detailItem = video },
            onOpenPlaylist = { pl -> playlistScreen = pl },
            onOpenChannel = { channelItem ->
                channelItem.browseId?.let { id -> channelScreen = id to channelItem.title }
            },
            onDownload = ::openDownload,
            onClose = { channelScreen = null },
        )
    }
    // F1-D · Página de playlist/mix (overlay a pantalla completa).
    playlistScreen?.let { pl ->
        val plId = pl.browseId ?: if (pl.kind == YouTubeKind.MIX) "RDAMVM${pl.videoId}" else pl.videoId
        YouTubePlaylistScreen(
            playlistId = plId,
            initialTitle = pl.title,
            initialChannel = pl.channel,
            initialThumbnail = pl.thumbnailUrl,
            musicMode = musicMode,
            mixVideoId = pl.videoId.takeIf { pl.browseId.isNullOrBlank() && it.isNotBlank() },
            savedIds = saved.map { it.videoId }.toSet(),
            onPlayItem = { chosen, all ->
                queueOverride = all
                if (musicMode) play(chosen) else detailItem = chosen
            },
            onPlayAll = { all, shuffle -> playPlaylistItems(all, shuffle) },
            onDownload = ::openDownload,
            onDownloadAll = { all -> downloadCollectionAll(all, pl.title) },
            onToggleSaved = ::toggleSaved,
            onClose = {
                playlistScreen = null
                queueOverride = null
            },
        )
    }
    // F1-B · Página de detalle estilo SnapTube (overlay a pantalla completa).
    detailItem?.let { item ->
        YouTubeVideoDetailScreen(
            item = item,
            recommended = state.shelves.flatMap { it.items }
                .filter { it.isPlayable && it.videoId != item.videoId }
                .distinctBy { it.stableKey }
                .take(30),
            saved = saved.any { it.videoId == item.videoId },
            subscribed = subscriptions.any { it.channelId == item.channelId },
            resolving = state.resolvingId == item.videoId,
            message = if (state.resolvingId == null) state.message else null,
            playbackConnection = playbackConnection,
            loggedIn = loggedIn,
            onRequestLogin = { showLoginDialog = true },
            onClose = { detailItem = null },
            onPlay = { backgroundAudio -> playDetailInline(item, backgroundAudio) },
            onDownload = { openDownload(item) },
            onToggleSaved = { toggleSaved(item) },
            onToggleSubscribe = { toggleSubscribe(item) },
            onOpenRecommended = { rec -> detailItem = rec },
            onDownloadRecommended = { rec -> openDownload(rec) },
        )
    }
    }

    if (showLoginDialog) {
        YouTubeLoginDialog(
            onDismiss = { showLoginDialog = false },
            onLoggedIn = {
                loggedIn = true
                state.message = "Sesión de YouTube iniciada"
            },
        )
    }

    if (state.searchExpanded) {
        YouTubeSearchScreen(
            musicMode = musicMode,
            savedIds = saved.map { it.videoId }.toSet(),
            onPlay = { item -> if (musicMode) play(item) else detailItem = item },
            onToggleSaved = ::toggleSaved,
            onDownload = ::openDownload,
            onOpenCollection = ::openCollection,
            onOpenChannel = ::openChannel,
            onDismiss = { state.searchExpanded = false },
        )
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Text(
                "Ver sección",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
            visibleTabs.forEachIndexed { index, label ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            state.selectedTab = index
                            showFilterSheet = false
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    if (state.selectedTab == index) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    channelVideos?.let { (name, videos) ->
        AlertDialog(
            onDismissRequest = { channelVideos = null },
            title = { Text(name) },
            text = {
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(videos.filter { it.isPlayable || it.browseId != null }, key = { it.stableKey }) { item ->
                        YouTubeRow(
                            item = item,
                            resolving = state.resolvingId == item.videoId,
                            musicMode = musicMode,
                            saved = false,
                            subscribed = subscriptions.any { it.channelId == item.channelId },
                            onClick = {
                                channelVideos = null
                                play(item)
                            },
                            onDownload = { openDownload(item) },
                            onToggleSaved = {},
                            onToggleSubscribe = {},
                        )
                    }
                }
            },
            confirmButton = {
                val opened = state.lastOpenedArtist
                if (musicMode && opened != null && opened.title == name) {
                    TextButton(onClick = { state.toggleFollowedArtist(opened) }) {
                        Text(if (state.isFollowing(opened)) "Siguiendo" else "Seguir")
                    }
                }
                val seed = videos.firstOrNull { it.isPlayable }
                if (seed != null) {
                    TextButton(onClick = {
                        channelVideos = null
                        startMix(seed)
                    }) { Text("Mezcla") }
                }
                if (musicMode) {
                    TextButton(onClick = {
                        channelVideos = null
                        downloadCollectionAll(videos, name)
                    }) { Text("Descargar todo") }
                }
                TextButton(onClick = { channelVideos = null }) { Text("Cerrar") }
            },
        )
    }

    downloadTarget?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { if (!optionsLoading) downloadTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Descargar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(56.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    ) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        item.duration?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (optionsLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Buscando calidades…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                optionsError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                val videos = downloadOptions.filter { it.kind == DownloadKind.VIDEO }
                val audios = downloadOptions.filter { it.kind == DownloadKind.AUDIO }
                LazyColumn(modifier = Modifier.weight(1f, fill = false).heightIn(max = 380.dp)) {
                    if (videos.isNotEmpty()) {
                        item(key = "hdr_video") {
                            Text("Vídeo", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(vertical = 6.dp))
                        }
                        items(videos, key = { "v_${it.height}_${it.suffix}" }) { option ->
                            DownloadOptionRow(option, selectedOption == option) { selectedOption = option }
                        }
                    }
                    if (audios.isNotEmpty()) {
                        item(key = "hdr_audio") {
                            Text("Audio", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(vertical = 6.dp))
                        }
                        items(audios, key = { "a_${it.label}" }) { option ->
                            DownloadOptionRow(option, selectedOption == option) { selectedOption = option }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        selectedOption?.let {
                            YouTubeDownloader.enqueue(context, item, it, musicMode)
                            flyingThumb = item.thumbnailUrl
                        }
                        downloadTarget = null
                    },
                    enabled = selectedOption != null && !optionsLoading,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                ) { Text("Descargar") }
            }
        }
    }
}

@Composable
internal fun FlyingDownloadThumb(thumb: String?) {
    androidx.compose.animation.AnimatedVisibility(
        visible = thumb != null,
        enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(120)) +
            androidx.compose.animation.scaleIn(
                initialScale = 0.6f,
                animationSpec = androidx.compose.animation.core.tween(220),
            ),
        exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(320)) +
            androidx.compose.animation.scaleOut(
                targetScale = 0.2f,
                animationSpec = androidx.compose.animation.core.tween(320),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            AsyncImage(
                model = thumb,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
        }
    }
}

@Composable
internal fun DownloadChip(onOpenDownloads: () -> Unit) {
    val ds = YouTubeDownloader.state.collectAsStateWithLifecycle().value ?: return
    val active = !ds.done
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .clickable(onClick = onOpenDownloads),
        colors = CardDefaults.cardColors(
            containerColor = when {
                ds.failed -> MaterialTheme.colorScheme.errorContainer
                ds.done -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (ds.failed) Icons.Default.Close else Icons.Default.Download,
                contentDescription = null,
                tint = when {
                    ds.failed -> MaterialTheme.colorScheme.onErrorContainer
                    ds.done -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        ds.failed -> "Error al descargar"
                        ds.done -> "Descarga lista"
                        else -> "Descargando"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = ds.message ?: ds.title,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (active) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { ds.progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Ver",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = { YouTubeDownloader.clear() }) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar aviso")
            }
        }
    }
}

/** Bloque C: filtros rapidos del feed de YouTube. */
internal enum class FeedFilter(val label: String) {
    ALL("Todo"),
    MUSIC("Música"),
    LIVE("En vivo"),
    SHORTS("Cortos"),
    DOWNLOADED("Descargados"),
    GAMING("Gaming"),
}

private fun YouTubeItem.matchesFeedFilter(filter: FeedFilter, savedIds: Set<String>): Boolean =
    when (filter) {
        FeedFilter.ALL -> true
        FeedFilter.MUSIC -> kind == YouTubeKind.SONG || kind == YouTubeKind.ALBUM ||
            kind == YouTubeKind.PLAYLIST || kind == YouTubeKind.ARTIST
        FeedFilter.LIVE -> listOf("en vivo", "live").any { it in title.lowercase() }
        FeedFilter.SHORTS -> isShort
        FeedFilter.DOWNLOADED -> videoId in savedIds
        FeedFilter.GAMING -> listOf("game", "gaming", "juego", "gameplay").any {
            it in title.lowercase() || it in channel.lowercase()
        }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeFeed(
    state: YouTubeSectionState,
    musicMode: Boolean,
    subscriptions: List<YtSubscription>,
    watchHistory: List<com.mohamedaminelouati.oplayer.data.PlayStat>,
    savedIds: Set<String>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onDownloadCollection: (YouTubeItem) -> Unit = onDownload,
    onOpenChannel: (String, String) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit = {},
    loadingMore: Boolean = false,
    filter: FeedFilter = FeedFilter.ALL,
) {
    // SOL-2026-12-12-021: el historial de YouTube son videos; en YouTube Music no
    // debe aparecer «Continuar viendo» ni ninguna tarjeta de video.
    val historyItems = remember(watchHistory, musicMode) {
        if (musicMode) {
            emptyList()
        } else {
            watchHistory.mapNotNull { stat ->
                val id = stat.mediaUri.substringAfterLast('/')
                if (id.isBlank()) null else YouTubeItem(
                    videoId = id,
                    title = stat.title,
                    channel = stat.artist.orEmpty(),
                    thumbnailUrl = "https://i.ytimg.com/vi/$id/mqdefault.jpg",
                    duration = null,
                    kind = YouTubeKind.VIDEO,
                )
            }.distinctBy { it.videoId }
        }
    }
    val visibleShelves = remember(state.shelves, musicMode, filter, savedIds) {
        val base = if (musicMode) state.shelves.musicOnlyShelves() else state.shelves
        if (filter == FeedFilter.ALL) {
            base
        } else {
            base.mapNotNull { shelf ->
                val filtered = shelf.items.filter { it.matchesFeedFilter(filter, savedIds) }
                if (filtered.isEmpty()) null else shelf.copy(items = filtered)
            }
        }
    }

    if (visibleShelves.isEmpty() && historyItems.isEmpty() && subscriptions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "No se pudo cargar el inicio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRetry) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reintentar")
                }
            }
        }
        return
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    com.mohamedaminelouati.oplayer.ui.common.InfiniteScrollEffect(
        listState = listState,
        enabled = !loadingMore,
        // F1-A: scroll infinito real, prefetch al 60–70 % para que el lote llegue antes del final.
        triggerAt = 0.65f,
        onLoadMore = onLoadMore,
    )
    // F1-A: SnapTube muestra un feed VERTICAL infinito de tarjetas 16:9 a ancho completo
    // (no estantes horizontales). VaultTube aplana lo disponible y lo pinta asi.
    val feedItems = remember(visibleShelves) {
        visibleShelves.flatMap { it.items }.distinctBy { it.stableKey }
    }
    // F2 · YT Music estilo Spotify: saludo por hora y accesos rápidos 2x3.
    val musicGreeting = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when {
            hour in 5..11 -> "Buenos días"
            hour in 12..19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
    val musicQuickItems = remember(visibleShelves, musicMode) {
        if (!musicMode) emptyList() else {
            val allItems = visibleShelves.flatMap { it.items }.distinctBy { it.stableKey }
            val preferred = allItems.filter {
                it.kind == YouTubeKind.PLAYLIST || it.kind == YouTubeKind.MIX ||
                    it.kind == YouTubeKind.ALBUM || it.kind == YouTubeKind.ARTIST
            }
            val preferredWithImage = preferred.filter { !it.thumbnailUrl.isNullOrBlank() }
            val songsWithImage = allItems.filter {
                it.kind == YouTubeKind.SONG && !it.thumbnailUrl.isNullOrBlank()
            }
            (preferredWithImage + preferred + songsWithImage + allItems)
                .distinctBy { it.stableKey }.take(6)
        }
    }
    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = onRetry,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp),
        ) {
            if (historyItems.isNotEmpty()) {
                item(key = "continue_watching") {
                    Shelf(
                        title = "Continuar viendo",
                        items = historyItems,
                        savedIds = savedIds,
                        subscriptions = subscriptions,
                        onPlay = onPlay,
                        onToggleSaved = onToggleSaved,
                        onToggleSubscribe = onToggleSubscribe,
                        onDownload = onDownload,
                        onOpenCollection = onOpenCollection,
                    )
                }
            }
            if (subscriptions.isNotEmpty()) {
                item(key = "your_channels") {
                    Text(
                        "Tus canales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        items(subscriptions, key = { it.channelId }) { subscription ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(84.dp).clickable { onOpenChannel(subscription.channelId, subscription.name) },
                            ) {
                                Box(
                                    modifier = Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        subscription.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                Text(
                                    subscription.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (musicMode) {
                // F2 · YT Music estilo Spotify: saludo + rejilla 2x3 + secciones horizontales.
                item(key = "ym_greeting") {
                    Text(
                        text = musicGreeting,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
                if (musicQuickItems.isNotEmpty()) {
                    item(key = "ym_quick_grid") {
                        MusicQuickGrid(
                            items = musicQuickItems,
                            onPlay = onPlay,
                            onOpenCollection = onOpenCollection,
                        )
                    }
                }
                visibleShelves.forEach { shelf ->
                    item(key = "ym_shelf_${shelf.title}_${shelf.items.firstOrNull()?.stableKey}") {
                        MusicSpotifyShelf(
                            title = shelf.title,
                            items = shelf.items,
                            savedIds = savedIds,
                            onPlay = onPlay,
                            onToggleSaved = onToggleSaved,
                            onDownload = { item ->
                                if (item.isPlayable) onDownload(item) else onDownloadCollection(item)
                            },
                            onOpenCollection = onOpenCollection,
                        )
                    }
                }
            } else {
                items(feedItems, key = { it.stableKey }) { item ->
                    VideoCardFull(
                        item = item,
                        saved = savedIds.contains(item.videoId),
                        subscribed = subscriptions.any { it.channelId == item.channelId },
                        onClick = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                        onToggleSaved = { onToggleSaved(item) },
                        onDownload = { onDownload(item) },
                    )
                }
            }
            item(key = "load_more_home") {
                when {
                    loadingMore -> Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    state.homeLoadMoreError != null -> Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "No se pudo cargar más.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = onLoadMore) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reintentar")
                        }
                    }
                    state.homeExhausted -> Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No hay más resultados",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun Shelf(
    title: String,
    items: List<YouTubeItem>,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            items(items, key = { it.stableKey }) { item ->
                VideoCard(
                    item = item,
                    saved = savedIds.contains(item.videoId),
                    subscribed = subscriptions.any { it.channelId == item.channelId },
                    onClick = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                    onToggleSaved = { onToggleSaved(item) },
                    onToggleSubscribe = { onToggleSubscribe(item) },
                    onDownload = { onDownload(item) },
                )
            }
        }
    }
}

@Composable
internal fun VideoCard(
    item: YouTubeItem,
    saved: Boolean,
    subscribed: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onDownload: () -> Unit,
) {
    val square = item.kind != YouTubeKind.VIDEO && item.kind != YouTubeKind.SHORT
    val width = when {
        item.isShort -> 128.dp
        square -> 146.dp
        else -> 232.dp
    }
    Column(modifier = Modifier.width(width)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    when {
                        item.isShort -> 190.dp
                        square -> 146.dp
                        else -> 130.dp
                    },
                )
                .clip(RoundedCornerShape(if (square) 10.dp else 12.dp))
                .clickable(onClick = onClick),
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (!square) {
                item.duration?.let { duration ->
                Surface(
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                ) {
                    Text(
                        duration,
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
            }
            }
        }
        Text(
            item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (item.channel.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = listOfNotNull(
                        item.channel.takeIf { it.isNotBlank() },
                        item.viewsText?.takeIf { it.isNotBlank() },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (!square && item.channelId != null) {
                    IconButton(onClick = onToggleSubscribe, modifier = Modifier.size(28.dp)) {
                        Icon(
                            if (subscribed) Icons.Default.Check else Icons.Default.Person,
                            contentDescription = "Suscribirse",
                            modifier = Modifier.size(16.dp),
                            tint = if (subscribed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (!square) {
                    IconButton(onClick = onToggleSaved, modifier = Modifier.size(28.dp)) {
                        Icon(
                            if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Guardar",
                            modifier = Modifier.size(16.dp),
                            tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDownload, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Download, contentDescription = "Descargar", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun VideoCardFull(
    item: YouTubeItem,
    saved: Boolean,
    subscribed: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onDownload: () -> Unit,
) {
    val isVideo = item.kind == YouTubeKind.VIDEO || item.kind == YouTubeKind.SHORT || item.kind == YouTubeKind.SONG
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
        ) {
            AsyncImage(
                model = com.mohamedaminelouati.oplayer.data.youtube.YouTubeThumbs.sized(item.thumbnailUrl, 1080),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (item.isShort || item.kind == YouTubeKind.SHORT) {
                Surface(
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                ) {
                    Text(
                        "Shorts",
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            item.duration?.let { duration ->
                Surface(
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                ) {
                    Text(
                        duration,
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = listOfNotNull(
                    item.channel.takeIf { it.isNotBlank() },
                    item.viewsText?.takeIf { it.isNotBlank() },
                ).joinToString(" · ").ifBlank { if (isVideo) "YouTube" else "Lista" },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isVideo) {
                IconButton(onClick = onToggleSaved, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (saved) "Quitar de guardados" else "Guardar",
                        tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = onDownload, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "Descargar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ResultsList(
    state: YouTubeSectionState,
    musicMode: Boolean,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit = {},
    onLoadMore: () -> Unit = {},
    itemsOverride: List<YouTubeItem>? = null,
) {
    val source = itemsOverride ?: state.items
    val visibleItems = if (musicMode) source.musicOnlyItems() else source
    if (visibleItems.isEmpty() && (state.isLoading || state.isSearching)) {
        LoadingSkeleton()
        return
    }
    if (visibleItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                state.searchError ?: "Busca un vídeo o una canción para empezar.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.searchError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    com.mohamedaminelouati.oplayer.ui.common.InfiniteScrollEffect(
        listState = listState,
        enabled = !state.isSearching,
        onLoadMore = onLoadMore,
    )
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(visibleItems, key = { it.stableKey }) { item ->
            YouTubeRow(
                item = item,
                resolving = state.resolvingId == item.videoId,
                musicMode = musicMode,
                saved = savedIds.contains(item.videoId),
                subscribed = subscriptions.any { it.channelId == item.channelId },
                onClick = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                onDownload = { onDownload(item) },
                onToggleSaved = { onToggleSaved(item) },
                onToggleSubscribe = { onToggleSubscribe(item) },
            )
        }
        item(key = "load_more_search") {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isSearching) CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
            }
        }
    }
}

private const val RESOLVED_CACHE_LIMIT = 10
private const val FEEDBACK_MILLIS = 600L
private const val REMOTE_QUEUE_PREFETCH = 3

private data class ShortsFeedback(
    val icon: androidx.compose.ui.graphics.vector.ImageVector?,
    val label: String,
)

/** Stream ya resuelto de un Short. `audioOnly` evita pintar un video negro sin imagen. */
private data class ShortsStream(
    val url: String,
    val audioOnly: Boolean,
)

@Composable
internal fun ShortsPager(
    items: List<YouTubeItem>,
    playbackConnection: com.mohamedaminelouati.oplayer.media.PlaybackConnection?,
    savedIds: Set<String>,
    subscribedIds: Set<String>,
    onNeedMore: () -> Unit,
    error: String? = null,
    onRetry: () -> Unit = {},
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onBack: () -> Unit = {},
    onSearch: () -> Unit = {},
    onRefresh: () -> Unit = {},
    loggedIn: Boolean = false,
    onRequestLogin: () -> Unit = {},
    onOpenChannel: (String, String) -> Unit = { _, _ -> },
) {
    if (playbackConnection == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se pudo abrir Shorts")
        }
        return
    }
    val controller by playbackConnection.mediaController.collectAsStateWithLifecycle()
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        pageCount = { items.size.coerceAtLeast(1) },
    )
    val resolved = remember { androidx.compose.runtime.mutableStateMapOf<String, ShortsStream>() }
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()
    var muted by rememberSaveable { mutableStateOf(false) }
    var pendingAdvance by remember { mutableStateOf<Int?>(null) }
    var feedback by remember { mutableStateOf<ShortsFeedback?>(null) }
    var buffering by remember { mutableStateOf(true) }
    var audioOnly by remember { mutableStateOf(false) }
    var streamError by remember { mutableStateOf<String?>(null) }
    var resolveAttempt by remember { mutableStateOf(0) }
    // F1-E: me gusta y comentarios en el rail; doble toque da me gusta.
    val scope = rememberCoroutineScope()
    val likedIds = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }
    var likeBusy by remember { mutableStateOf(false) }
    var commentsFor by remember { mutableStateOf<YouTubeItem?>(null) }

    fun toggleLikeLike(target: YouTubeItem?) {
        val videoId = target?.videoId?.takeIf { it.isNotBlank() } ?: return
        if (!loggedIn) {
            onRequestLogin()
            return
        }
        if (likeBusy) return
        val wasLiked = likedIds[videoId] == true
        likedIds[videoId] = !wasLiked
        likeBusy = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                InnerTubeClient.setLike(
                    videoId,
                    if (wasLiked) InnerTubeClient.LikeAction.REMOVE else InnerTubeClient.LikeAction.LIKE,
                )
            }
            likeBusy = false
            if (ok) {
                feedback = ShortsFeedback(Icons.Default.ThumbUp, if (wasLiked) "Sin me gusta" else "Me gusta")
            } else {
                likedIds[videoId] = wasLiked
                android.widget.Toast.makeText(
                    context,
                    "No se pudo registrar tu me gusta",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    suspend fun resolveIntoCache(item: YouTubeItem, keep: String? = null): ShortsStream? {
        resolved[item.videoId]?.let { return it }
        val stream = withContext(Dispatchers.IO) {
            when (val result = InnerTubeClient.resolveStream(item.videoId, audioOnly = false)) {
                is StreamResult.Merged -> ShortsStream(
                    url = com.mohamedaminelouati.oplayer.data.youtube.MergeUri
                        .encode(result.videoUrl, result.audioUrl),
                    audioOnly = false,
                )
                is StreamResult.Success -> ShortsStream(result.url, result.audioOnlyFallback)
                is StreamResult.Failure -> null
            }
        } ?: return null
        if (resolved.size >= RESOLVED_CACHE_LIMIT) {
            // SOL-2026-12-09-007: nunca se desaloja la URL del clip que se esta viendo.
            val protected = setOfNotNull(
                item.videoId,
                keep,
                items.getOrNull(pagerState.currentPage)?.videoId,
            )
            resolved.keys.firstOrNull { it !in protected }?.let { resolved.remove(it) }
        }
        resolved[item.videoId] = stream
        return stream
    }

    LaunchedEffect(pagerState.currentPage, items.isEmpty(), resolveAttempt) {
        if (items.isEmpty()) return@LaunchedEffect
        val index = pagerState.currentPage.coerceIn(0, items.lastIndex)
        if (index >= items.size - 2) onNeedMore()
        val item = items[index]
        buffering = true
        streamError = null
        // El clip anterior se detiene antes de resolver: su audio no puede seguir
        // sonando mientras baja el siguiente.
        playbackConnection.pause()
        val stream = resolveIntoCache(item)
        if (stream == null) {
            buffering = false
            streamError = "No se pudo cargar este Short"
            return@LaunchedEffect
        }
        audioOnly = stream.audioOnly
        com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(item.videoId, "t1")
        items.getOrNull(index + 1)?.let { next -> launch { resolveIntoCache(next, keep = item.videoId) } }
        playbackConnection.playRemote(
            url = stream.url,
            title = item.title,
            artist = item.channel,
            artworkUrl = item.thumbnailUrl,
            mediaId = "vaulttube://youtube/${item.videoId}",
            isVideo = true,
        )
        controller?.seekTo(0)
    }

    // Un repeatMode heredado del reproductor de musica impide el STATE_ENDED y con
    // el, el avance automatico y la sincronizacion. Se apaga en Shorts y se devuelve.
    DisposableEffect(controller) {
        val c = controller
        if (c == null) return@DisposableEffect onDispose { }
        val previous = c.repeatMode
        c.repeatMode = androidx.media3.common.Player.REPEAT_MODE_OFF
        onDispose { c.repeatMode = previous }
    }

    LaunchedEffect(feedback) {
        if (feedback == null) return@LaunchedEffect
        delay(FEEDBACK_MILLIS)
        feedback = null
    }

    LaunchedEffect(muted) { controller?.volume = if (muted) 0f else 1f }

    // Avance automatico: al terminar el clip pasa al siguiente por si solo.
    // Antes habia que deslizar a mano porque nada escuchaba el final del medio.
    DisposableEffect(controller, items.size) {
        val c = controller
        if (c == null) return@DisposableEffect onDispose { }
        val listener = object : androidx.media3.common.Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == androidx.media3.common.Player.STATE_BUFFERING) buffering = true
                if (playbackState == androidx.media3.common.Player.STATE_READY) {
                    buffering = false
                    items.getOrNull(pagerState.currentPage)?.let {
                        com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(it.videoId, "t2")
                    }
                }
                if (playbackState == androidx.media3.common.Player.STATE_ENDED) {
                    val next = pagerState.currentPage + 1
                    if (next <= items.lastIndex) pendingAdvance = next
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    items.getOrNull(pagerState.currentPage)?.let {
                        com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(it.videoId, "t3")
                    }
                }
            }

            // SOL-2026-12-09-007: sin esto, un fallo del reproductor dejaba el spinner
            // girando para siempre sobre la pantalla negra.
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                buffering = false
                streamError = "Error al reproducir este Short"
            }
        }
        c.addListener(listener)
        onDispose { c.removeListener(listener) }
    }

    LaunchedEffect(pendingAdvance) {
        val target = pendingAdvance ?: return@LaunchedEffect
        if (target in 0..items.lastIndex) pagerState.animateScrollToPage(target)
        pendingAdvance = null
    }

    DisposableEffect(Unit) {
        onDispose {
            controller?.volume = 1f
            playbackConnection.pause()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
        // Bloque F: cabecera limpia de Shorts, sin la cabecera general de YouTube.
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Atrás",
                    tint = androidx.compose.ui.graphics.Color.White,
                )
            }
            Text(
                text = "Shorts",
                color = androidx.compose.ui.graphics.Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Para ti",
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSearch) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = androidx.compose.ui.graphics.Color.White,
                )
            }
            IconButton(onClick = {
                runCatching {
                    context.startActivity(
                        Intent("android.settings.CAST_SETTINGS")
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }) {
                Icon(
                    Icons.Default.Cast,
                    contentDescription = "Transmitir",
                    tint = androidx.compose.ui.graphics.Color.White,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Actualizar",
                    tint = androidx.compose.ui.graphics.Color.White,
                )
            }
        }
        if (items.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (error != null) {
                    Text(
                        text = error,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onRetry) {
                        Text("Reintentar", color = androidx.compose.ui.graphics.Color.White)
                    }
                } else {
                    CircularProgressIndicator()
                }
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    androidx.media3.ui.PlayerView(ctx).apply {
                        useController = false
                        resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        player = controller
                    }
                },
                update = { it.player = controller },
                modifier = Modifier.fillMaxSize(),
            )
            androidx.compose.foundation.pager.VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
            ) { page ->
                val relative = page - pagerState.currentPage - pagerState.currentPageOffsetFraction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!reduceMotion) {
                                translationY = size.height * relative * 0.35f
                                alpha = (1f - kotlin.math.abs(relative) * 0.25f).coerceIn(0.75f, 1f)
                            }
                        }
                        .pointerInput(controller, page, loggedIn) {
                            detectTapGestures(
                                onTap = {
                                    controller?.let {
                                        if (it.isPlaying) {
                                            it.pause()
                                            feedback = ShortsFeedback(null, "Pausa")
                                        } else {
                                            it.play()
                                            feedback = ShortsFeedback(Icons.Default.PlayArrow, "Reproduciendo")
                                        }
                                    }
                                },
                                onDoubleTap = {
                                    items.getOrNull(page)?.let { target -> toggleLikeLike(target) }
                                },
                            )
                        },
                )
            }

            val current = items.getOrNull(pagerState.currentPage)
            // Acciones flotantes a la derecha, como Shorts/TikTok. Antes era una
            // fila pegada abajo y no habia gesto lateral de ninguna clase.
            ShortsActionRail(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp, bottom = 120.dp),
                item = current,
                saved = current != null && savedIds.contains(current.videoId),
                subscribed = current?.channelId != null && subscribedIds.contains(current.channelId),
                muted = muted,
                liked = current?.videoId?.let { likedIds[it] == true } == true,
                onOpenChannel = {
                    current?.let { short ->
                        val id = short.channelId.orEmpty()
                        onOpenChannel(id, short.channel)
                    }
                },
                onToggleLike = {
                    current?.let { target -> toggleLikeLike(target) }
                },
                onComments = { commentsFor = current },
                onToggleMute = {
                    muted = !muted
                    feedback = if (muted) {
                        ShortsFeedback(Icons.Default.VolumeOff, "Silenciado")
                    } else {
                        ShortsFeedback(Icons.Default.VolumeUp, "Sonido")
                    }
                },
                onToggleSaved = {
                    val wasSaved = current != null && savedIds.contains(current.videoId)
                    current?.let(onToggleSaved)
                    feedback = if (wasSaved) {
                        ShortsFeedback(Icons.Default.BookmarkBorder, "Quitado")
                    } else {
                        ShortsFeedback(Icons.Default.Bookmark, "Guardado")
                    }
                },
                onToggleSubscribe = {
                    val wasSubscribed = current?.channelId != null && subscribedIds.contains(current.channelId)
                    current?.let(onToggleSubscribe)
                    feedback = if (wasSubscribed) {
                        ShortsFeedback(Icons.Default.Person, "Dejaste de seguir")
                    } else {
                        ShortsFeedback(Icons.Default.NotificationsActive, "Siguiendo")
                    }
                },
                onDownload = {
                    current?.let(onDownload)
                    feedback = ShortsFeedback(Icons.Default.Download, "Descargando")
                },
                onShare = {
                    current?.let { target ->
                        context.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "https://youtu.be/${target.videoId}")
                                },
                                "Compartir",
                            ),
                        )
                    }
                },
            )
            current?.let { item ->
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, end = 88.dp, bottom = 28.dp),
                ) {
                    Text(
                        text = item.channel.ifBlank { "YouTube" },
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    ShortsProgressBar(
                        controller = controller,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            // Mientras carga se enseña la miniatura; si el stream salio solo en audio,
            // se queda la miniatura en lugar de un video negro (SOL-2026-12-09-007).
            if (buffering || audioOnly) {
                val preview = items.getOrNull(pagerState.currentPage)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (preview?.thumbnailUrl != null) {
                        AsyncImage(
                            model = preview.thumbnailUrl,
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (buffering) {
                        CircularProgressIndicator(color = androidx.compose.ui.graphics.Color.White)
                    } else {
                        Text(
                            text = "Solo audio disponible",
                            color = androidx.compose.ui.graphics.Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            streamError?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = message,
                            color = androidx.compose.ui.graphics.Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        TextButton(
                            onClick = {
                                resolved.remove(items.getOrNull(pagerState.currentPage)?.videoId)
                                resolveAttempt++
                            },
                        ) {
                            Text("Reintentar", color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }
            feedback?.let { state ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.icon != null) {
                        Icon(
                            imageVector = state.icon,
                            contentDescription = state.label,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(48.dp),
                        )
                    } else {
                        Text(
                            text = state.label,
                            color = androidx.compose.ui.graphics.Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
    commentsFor?.let { target ->
        YouTubeCommentsSheet(
            videoId = target.videoId,
            loggedIn = loggedIn,
            onRequestLogin = onRequestLogin,
            onDismiss = { commentsFor = null },
        )
    }
}

@Composable
internal fun ShortsActionRail(
    modifier: Modifier = Modifier,
    item: YouTubeItem?,
    saved: Boolean,
    subscribed: Boolean,
    muted: Boolean,
    liked: Boolean = false,
    onOpenChannel: () -> Unit = {},
    onToggleLike: () -> Unit = {},
    onComments: () -> Unit = {},
    onToggleMute: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item?.let { short ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
                        .clickable(onClick = onOpenChannel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = short.channel.trim().take(1).uppercase().ifBlank { "?" },
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = short.channel.ifBlank { "Canal" }.take(10),
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        RailAction(
            icon = Icons.Default.ThumbUp,
            label = if (liked) "Te gusta" else "Me gusta",
            active = liked,
            onClick = onToggleLike,
        )
        RailAction(Icons.AutoMirrored.Filled.Comment, "Comentarios", onClick = onComments)
        RailAction(
            icon = if (subscribed) Icons.Default.NotificationsActive else Icons.Default.Person,
            label = if (subscribed) "Siguiendo" else "Seguir",
            active = subscribed,
            onClick = onToggleSubscribe,
        )
        RailAction(
            icon = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            label = if (saved) "Guardado" else "Guardar",
            active = saved,
            onClick = onToggleSaved,
        )
        RailAction(Icons.Default.Share, "Compartir", onClick = onShare)
        RailAction(Icons.Default.Download, "Descargar", onClick = onDownload)
        RailAction(
            icon = if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
            label = if (muted) "Mudo" else "Sonido",
            active = muted,
            onClick = onToggleMute,
        )
    }
}

@Composable
internal fun RailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
) {
    val tint = if (active) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.White
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
        )
    }
}

@Composable
internal fun FollowedArtistsList(
    artists: List<YouTubeItem>,
    onOpen: (YouTubeItem) -> Unit,
    onUnfollow: (YouTubeItem) -> Unit,
) {
    if (artists.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Aún no sigues artistas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Abre un artista en YouTube Music y pulsa Seguir para tenerlo aquí.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp),
                )
            }
        }
        return
    }
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        items(artists, key = { it.stableKey }) { artist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(artist) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (artist.thumbnailUrl != null) {
                    AsyncImage(
                        model = artist.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(artist.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "Artista",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onUnfollow(artist) }) {
                    Text("Siguiendo")
                }
            }
        }
    }
}

@Composable
internal fun SubscriptionsList(
    subscriptions: List<YtSubscription>,
    onOpenChannel: (String, String) -> Unit,
    onUnsubscribe: (String) -> Unit,
) {
    if (subscriptions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Aún no sigues ningún canal. Suscríbete desde cualquier vídeo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(subscriptions, key = { it.channelId }) { subscription ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenChannel(subscription.channelId, subscription.name) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            subscription.name.take(1).uppercase(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(subscription.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Ver últimos vídeos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onUnsubscribe(subscription.channelId) }) {
                        Text("Quitar")
                    }
                }
            }
        }
    }
}

@Composable
internal fun WatchHistoryList(
    history: List<com.mohamedaminelouati.oplayer.data.PlayStat>,
    onPlay: (YouTubeItem) -> Unit,
) {
    val items = remember(history) {
        history.mapNotNull { stat ->
            val id = stat.mediaUri.substringAfterLast('/')
            if (id.isBlank()) null else YouTubeItem(
                videoId = id,
                title = stat.title,
                channel = stat.artist.orEmpty(),
                thumbnailUrl = "https://i.ytimg.com/vi/$id/mqdefault.jpg",
                duration = null,
            )
        }.distinctBy { it.videoId }
    }
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Todavía no has visto vídeos de YouTube.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items, key = { it.videoId }) { item ->
            YouTubeRow(
                item = item,
                resolving = false,
                musicMode = false,
                saved = false,
                subscribed = false,
                onClick = { onPlay(item) },
                onDownload = {},
                onToggleSaved = {},
                onToggleSubscribe = {},
            )
        }
    }
}

@Composable
internal fun UpdateRow(update: YtChannelUpdate, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = update.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.width(96.dp).height(56.dp).clip(RoundedCornerShape(8.dp)),
        )
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(update.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                update.channelName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun LoadingSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .width(170.dp)
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    )
                }
            }
        }
    }
}

@Composable
internal fun DownloadOptionRow(option: DownloadOption, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.weight(1f)) {
            Text(option.label, style = MaterialTheme.typography.bodyMedium)
            val detail = buildList {
                option.codec?.takeIf { it.isNotBlank() }?.let { add(it.uppercase()) }
                if (option.estimatedBytes > 0) add(formatSize(option.estimatedBytes))
            }.joinToString(" · ")
            if (detail.isNotBlank()) {
                Text(
                    detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

internal fun formatSize(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return when {
        mb >= 1024 -> String.format("%.1f GB", mb / 1024.0)
        mb >= 10 -> "${mb.toInt()} MB"
        else -> String.format("%.1f MB", mb)
    }
}

@Composable
internal fun YouTubeRow(
    item: YouTubeItem,
    resolving: Boolean,
    musicMode: Boolean,
    saved: Boolean,
    subscribed: Boolean,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !resolving, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(if (musicMode) 76.dp else 132.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(if (musicMode) 12.dp else 10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (resolving) {
                CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
            }
            item.duration?.let { duration ->
                Text(
                    text = duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.channel.isNotBlank()) {
                Text(
                    text = item.channel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row {
                if (item.isPlayable && item.channelId != null) {
                    TextButton(onClick = onToggleSubscribe, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                        Text(if (subscribed) "Siguiendo" else "Suscribirse", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (item.isPlayable) {
                    IconButton(onClick = onToggleSaved, modifier = Modifier.size(32.dp)) {
                        Icon(
                            if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Guardar",
                            modifier = Modifier.size(18.dp),
                            tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        IconButton(onClick = onDownload, enabled = item.isPlayable && !resolving) {
            Icon(Icons.Default.Download, contentDescription = "Descargar")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MusicExplore(
    state: YouTubeSectionState,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onPlay: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onLoadMore: () -> Unit = {},
    loadingMore: Boolean = false,
    onOpenDownloads: () -> Unit = {},
) {
    val all = remember(state.shelves) { state.shelves.flatMap { it.items }.distinctBy { it.stableKey } }
    val albums = all.filter { it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.ALBUM }
    val artists = all.filter { it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.ARTIST }
    val lists = all.filter {
        it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.PLAYLIST ||
            it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.MIX
    }
    val hasContent = albums.isNotEmpty() || artists.isNotEmpty() || lists.isNotEmpty()

    // Busquedas recientes: mismo fichero que YouTubeSearchDialog ("yt_searches").
    val context = LocalContext.current
    val searchPrefs = remember(context) {
        context.getSharedPreferences("yt_searches", android.content.Context.MODE_PRIVATE)
    }
    var recentSearches by remember {
        mutableStateOf(searchPrefs.getString("history", "").orEmpty().split("\n").filter { it.isNotBlank() })
    }
    LaunchedEffect(state.searchExpanded) {
        if (!state.searchExpanded) {
            recentSearches = searchPrefs.getString("history", "").orEmpty().split("\n").filter { it.isNotBlank() }
        }
    }
    // Filtro local de las secciones del feed de Explorar.
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    val videosLabel = stringResource(R.string.explore_category_videos)
    val podcastsLabel = stringResource(R.string.explore_category_podcasts)

    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    com.mohamedaminelouati.oplayer.ui.common.InfiniteGridScrollEffect(
        gridState = gridState,
        enabled = !loadingMore,
        onLoadMore = onLoadMore,
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            ExploreSearchBox(onClick = { state.searchExpanded = true })
        }
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            // F2 · Explorar estilo Spotify: chips de categoría + rejilla de géneros.
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = categoryFilter == null,
                        onClick = { categoryFilter = null },
                        label = { Text("Todo") },
                    )
                }
                item {
                    FilterChip(
                        selected = categoryFilter == "albums",
                        onClick = { categoryFilter = if (categoryFilter == "albums") null else "albums" },
                        label = { Text("Álbumes") },
                    )
                }
                item {
                    FilterChip(
                        selected = categoryFilter == "artists",
                        onClick = { categoryFilter = if (categoryFilter == "artists") null else "artists" },
                        label = { Text("Artistas") },
                    )
                }
                item {
                    FilterChip(
                        selected = categoryFilter == "lists",
                        onClick = { categoryFilter = if (categoryFilter == "lists") null else "lists" },
                        label = { Text("Listas y mezclas") },
                    )
                }
            }
        }
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            SpotySectionHeader(
                title = stringResource(R.string.explore_all_title),
                uppercase = false,
            )
        }
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            ExploreCategoryGrid(
                onCategory = { category ->
                    when (category) {
                        ExploreCategory.MUSIC -> categoryFilter = null
                        ExploreCategory.VIDEOS -> {
                            state.query = videosLabel
                            state.searchExpanded = true
                        }
                        ExploreCategory.PODCASTS -> {
                            state.query = podcastsLabel
                            state.searchExpanded = true
                        }
                        ExploreCategory.LISTS -> if (lists.isNotEmpty()) {
                            categoryFilter = if (categoryFilter == "lists") null else "lists"
                        }
                        ExploreCategory.ARTISTS -> if (artists.isNotEmpty()) {
                            categoryFilter = if (categoryFilter == "artists") null else "artists"
                        }
                        ExploreCategory.DOWNLOADS -> onOpenDownloads()
                    }
                },
            )
        }
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            SpotySectionHeader(
                title = stringResource(R.string.explore_recent_searches),
                uppercase = false,
                trailing = if (recentSearches.isNotEmpty()) {
                    {
                        TextButton(
                            onClick = {
                                searchPrefs.edit().remove("history").apply()
                                recentSearches = emptyList()
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.explore_clear_recent),
                                style = SpotyRipTokens.Eyebrow,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    null
                },
            )
        }
        if (recentSearches.isEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Text(
                    text = stringResource(R.string.explore_recent_empty),
                    style = SpotyRipTokens.Meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    recentSearches.forEach { term ->
                        SpotyChip(
                            label = term,
                            selected = false,
                            modifier = Modifier.clickable {
                                state.query = term
                                state.searchExpanded = true
                            },
                        )
                    }
                }
            }
        }
        if (!hasContent) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Aún no hay álbumes ni artistas. Desliza para refrescar el inicio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (albums.isNotEmpty() && (categoryFilter == null || categoryFilter == "albums")) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Álbumes") }
            items(albums, key = { "album_${it.stableKey}" }) { item ->
                MusicCard(item) { onOpenCollection(item) }
            }
        }
        if (artists.isNotEmpty() && (categoryFilter == null || categoryFilter == "artists")) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Artistas") }
            items(artists, key = { "artist_${it.stableKey}" }) { item ->
                MusicCard(item, circular = true) { onOpenCollection(item) }
            }
        }
        if (lists.isNotEmpty() && (categoryFilter == null || categoryFilter == "lists")) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Listas y mezclas") }
            items(lists, key = { "list_${it.stableKey}" }) { item ->
                MusicCard(item) { onOpenCollection(item) }
            }
        }
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (loadingMore) CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
            }
        }
    }
}

private enum class ExploreCategory { MUSIC, VIDEOS, PODCASTS, LISTS, ARTISTS, DOWNLOADS }

private enum class ExploreCategoryStyle { BORDO, CREAM, GREEN, BORDO_2 }

@Composable
private fun ExploreSearchBox(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clickable(onClick = onClick),
        shape = shape,
        color = SpotyRipTokens.Green,
        border = BorderStroke(1.dp, SpotyRipTokens.Cream.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = SpotyRipTokens.Cream,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(R.string.explore_search_placeholder),
                color = SpotyRipTokens.Cream.copy(alpha = 0.65f),
                style = TextStyle(
                    fontFamily = Figtree,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExploreCategoryGrid(onCategory: (ExploreCategory) -> Unit) {
    SpotyMediaGrid(
        itemCount = ExploreCategory.entries.size,
        columns = 2,
        spacing = 8.dp,
    ) { index ->
        val category = ExploreCategory.entries[index]
        val label = stringResource(
            when (category) {
                ExploreCategory.MUSIC -> R.string.explore_category_music
                ExploreCategory.VIDEOS -> R.string.explore_category_videos
                ExploreCategory.PODCASTS -> R.string.explore_category_podcasts
                ExploreCategory.LISTS -> R.string.explore_category_lists
                ExploreCategory.ARTISTS -> R.string.explore_category_artists
                ExploreCategory.DOWNLOADS -> R.string.explore_category_downloads
            }
        )
        val style = when (category) {
            ExploreCategory.MUSIC -> ExploreCategoryStyle.BORDO
            ExploreCategory.VIDEOS -> ExploreCategoryStyle.CREAM
            ExploreCategory.PODCASTS -> ExploreCategoryStyle.GREEN
            ExploreCategory.LISTS -> ExploreCategoryStyle.BORDO_2
            ExploreCategory.ARTISTS -> ExploreCategoryStyle.CREAM
            ExploreCategory.DOWNLOADS -> ExploreCategoryStyle.GREEN
        }
        ExploreCategoryCard(
            label = label,
            style = style,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onCategory(category) },
        )
    }
}

@Composable
private fun ExploreCategoryCard(
    label: String,
    style: ExploreCategoryStyle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    val background = when (style) {
        ExploreCategoryStyle.BORDO -> Brush.linearGradient(
            listOf(SpotyRipTokens.Bordo, SpotyRipTokens.BordoDeep)
        )
        ExploreCategoryStyle.GREEN -> Brush.linearGradient(
            listOf(SpotyRipTokens.Green, SpotyRipTokens.GreenDeep)
        )
        ExploreCategoryStyle.CREAM -> Brush.linearGradient(
            listOf(SpotyRipTokens.Cream, SpotyRipTokens.Cream)
        )
        ExploreCategoryStyle.BORDO_2 -> Brush.linearGradient(
            listOf(SpotyRipTokens.BordoDeep, SpotyRipTokens.Bordo)
        )
    }
    val contentColor = if (style == ExploreCategoryStyle.CREAM) SpotyRipTokens.Bordo else SpotyRipTokens.Cream
    val borderColor = if (style == ExploreCategoryStyle.CREAM) Color.Transparent else SpotyRipTokens.Cream.copy(alpha = 0.12f)
    val adornBase = if (style == ExploreCategoryStyle.CREAM) SpotyRipTokens.Bordo else SpotyRipTokens.Cream
    val adornAlpha = if (style == ExploreCategoryStyle.CREAM) 0.14f else 0.22f
    val ringAlpha = if (style == ExploreCategoryStyle.CREAM) 0.08f else 0.09f

    Box(
        modifier = modifier
            .height(SpotyRipTokens.CategoryHeight)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 17.dp, y = 21.dp)
                .size(62.dp)
                .graphicsLayer { rotationZ = 25f }
                .clip(RoundedCornerShape(14.dp))
                .background(adornBase.copy(alpha = adornAlpha))
                .border(12.dp, adornBase.copy(alpha = ringAlpha), RoundedCornerShape(14.dp)),
        )
        Text(
            text = label,
            color = contentColor,
            style = TextStyle(
                fontFamily = Figtree,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                lineHeight = 13.sp,
                letterSpacing = (-0.15).sp,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 10.dp, vertical = 9.dp)
                .fillMaxWidth(0.7f),
        )
    }
}

@Composable
internal fun ExploreHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
    )
}

@Composable
internal fun MusicQuickGrid(
    items: List<YouTubeItem>,
    onPlay: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .clickable { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!item.thumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp).weight(1f),
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun MusicSpotifyShelf(
    title: String,
    items: List<YouTubeItem>,
    savedIds: Set<String>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
            items(items, key = { it.stableKey }) { item ->
                MusicCardSpotify(
                    item = item,
                    circular = item.kind == YouTubeKind.ARTIST,
                    saved = savedIds.contains(item.videoId),
                    onClick = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                    onPlay = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                    onToggleSaved = { onToggleSaved(item) },
                    onDownload = { onDownload(item) },
                )
            }
        }
    }
}

@Composable
internal fun MusicCardSpotify(
    item: YouTubeItem,
    circular: Boolean,
    saved: Boolean,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onToggleSaved: () -> Unit,
    onDownload: () -> Unit,
) {
    Column(modifier = Modifier.width(152.dp).clickable(onClick = onClick)) {
        Box(modifier = Modifier.size(152.dp)) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(if (circular) CircleShape else RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            if (!circular) {
                Surface(
                    onClick = onPlay,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 4.dp,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir",
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            // YT Music: descargar canción o colección (playlist/mix/álbum/artista).
            Surface(
                onClick = onDownload,
                shape = CircleShape,
                color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f),
                contentColor = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Descargar",
                    modifier = Modifier.padding(7.dp),
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (item.channel.isNotBlank()) {
            Text(
                text = item.channel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun MusicCard(
    item: YouTubeItem,
    circular: Boolean = false,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.clickable(onClick = onClick)) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(if (circular) CircleShape else RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Text(
            item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (item.channel.isNotBlank()) {
            Text(
                item.channel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}


/** Bloque F: barra de progreso de Shorts con tiempos y arrastre para buscar. */
@Composable
private fun ShortsProgressBar(
    controller: androidx.media3.common.Player?,
    modifier: Modifier = Modifier,
) {
    var position by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    LaunchedEffect(controller) {
        while (true) {
            position = controller?.currentPosition ?: 0L
            duration = controller?.duration?.takeIf { it > 0L } ?: 0L
            kotlinx.coroutines.delay(500L)
        }
    }
    Column(modifier = modifier) {
        Slider(
            value = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
            onValueChange = { fraction ->
                if (duration > 0L) controller?.seekTo((fraction * duration).toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = androidx.compose.ui.graphics.Color.White,
                activeTrackColor = androidx.compose.ui.graphics.Color.White,
                inactiveTrackColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.3f),
            ),
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = formatShortsTime(position),
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = formatShortsTime(duration),
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private fun formatShortsTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(total / 60, total % 60)
}

/** Resultado de resolver un vídeo/cola de YouTube para reproducirlo. */
private data class InlineResolution(
    val firstUrl: String,
    val queue: List<com.mohamedaminelouati.oplayer.media.RemoteItem>,
    val startIndex: Int,
    val asMusic: Boolean,
)
