package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.YtChannelUpdate
import com.mohamedaminelouati.oplayer.data.YtSavedVideo
import com.mohamedaminelouati.oplayer.data.YtSubscription
import com.mohamedaminelouati.oplayer.data.youtube.ChannelFeedClient
import com.mohamedaminelouati.oplayer.data.youtube.DownloadKind
import com.mohamedaminelouati.oplayer.data.youtube.DownloadOption
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.NewPipeResolver
import com.mohamedaminelouati.oplayer.data.youtube.StreamResult
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeDownloader
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeShelf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

private val youtubeTabs = listOf("Inicio", "Shorts", "Suscripciones", "Historial")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeScreen(
    musicMode: Boolean,
    state: YouTubeSectionState,
    onPlay: (YouTubeItem, String) -> Unit,
    onOpenDownloads: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cachePrefs = remember(context) { context.getSharedPreferences("yt_home_cache", android.content.Context.MODE_PRIVATE) }
    val cacheKey = if (musicMode) "music_home" else "youtube_home"
    var showFilterSheet by remember { mutableStateOf(false) }

    val visibleTabs = if (musicMode) {
        listOf("Inicio", "Explorar", "Suscripciones", "Historial")
    } else {
        listOf("Inicio", "Shorts", "Suscripciones", "Historial")
    }

    fun play(item: YouTubeItem) {
        if (state.resolvingId != null) return
        state.resolvingId = item.videoId
        state.message = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                InnerTubeClient.resolveStream(item.videoId, audioOnly = musicMode)
            }
            state.resolvingId = null
            when (result) {
                is StreamResult.Success -> onPlay(item, result.url)
                is StreamResult.Failure -> state.message = result.message
            }
        }
    }

    fun search() {
        val term = state.query.trim()
        if (term.isEmpty() || state.isLoading) return
        state.isLoading = true
        state.message = null
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (musicMode) InnerTubeClient.searchMusic(term) else InnerTubeClient.searchVideos(term)
                }
                state.items = result
                if (result.isEmpty()) state.message = "Sin resultados"
            } catch (t: Throwable) {
                state.message = t.message ?: "No se pudo conectar con YouTube"
            } finally {
                state.isLoading = false
            }
        }
    }

    fun loadHome(force: Boolean = false) {
        if (state.isLoading) return
        if (!force && state.homeLoaded && state.shelves.isNotEmpty()) return
        state.isLoading = true
        state.message = null
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (musicMode) {
                        val base = runCatching { InnerTubeClient.browseMusicShelves() }.getOrDefault(emptyList())
                        val stats = dao.getPlayStatsSinceFlow(fromDay).first()
                        val seeds = stats
                            .filter { !it.artist.isNullOrBlank() }
                            .groupBy { it.artist!! }
                            .mapValues { (_, entries) -> entries.sumOf { it.playCount } }
                            .entries
                            .sortedByDescending { it.value }
                            .take(3)
                        val personal = seeds.mapNotNull { (artist, _) ->
                            val songs = runCatching { InnerTubeClient.searchMusic(artist) }.getOrDefault(emptyList())
                            if (songs.isEmpty()) null else YouTubeShelf("Porque escuchaste $artist", songs.take(12))
                        }
                        (personal + base).ifEmpty {
                            listOf(YouTubeShelf("Música", runCatching { InnerTubeClient.searchMusic("música") }.getOrDefault(emptyList())))
                                .filter { it.items.isNotEmpty() }
                        }
                    } else {
                        val feed = runCatching { InnerTubeClient.browseHome() }.getOrDefault(emptyList())
                        if (feed.isNotEmpty()) {
                            feed
                        } else {
                            val stats = dao.getPlayStatsSinceFlow(fromDay).first()
                            val seed = stats
                                .mapNotNull { it.artist?.takeIf { artist -> artist.isNotBlank() } }
                                .groupingBy { it }
                                .eachCount()
                                .entries
                                .maxByOrNull { it.value }
                                ?.key
                                ?: "música"
                            val shelves = mutableListOf<YouTubeShelf>()
                            val trending = runCatching { NewPipeResolver.trending() }.getOrDefault(emptyList())
                                .ifEmpty { runCatching { InnerTubeClient.searchVideos("tendencias") }.getOrDefault(emptyList()) }
                            if (trending.isNotEmpty()) shelves.add(YouTubeShelf("Tendencias", trending))
                            val shorts = runCatching { InnerTubeClient.searchVideos("shorts") }.getOrDefault(emptyList())
                            if (shorts.isNotEmpty()) {
                                shelves.add(YouTubeShelf("Shorts", shorts.map { it.copy(isShort = true) }.take(12)))
                            }
                            val personal = runCatching { InnerTubeClient.searchVideos(seed) }.getOrDefault(emptyList())
                            if (personal.isNotEmpty()) shelves.add(YouTubeShelf("Para ti", personal))
                            if (shelves.isEmpty()) {
                                val music = runCatching { InnerTubeClient.searchVideos("música") }.getOrDefault(emptyList())
                                if (music.isNotEmpty()) shelves.add(YouTubeShelf("Música", music))
                            }
                            shelves
                        }
                    }
                }
                if (result.isNotEmpty()) {
                    state.shelves = result
                    state.homeLoaded = true
                    state.message = null
                    cachePrefs.edit().putString(cacheKey, com.google.gson.Gson().toJson(result)).apply()
                } else if (state.shelves.isEmpty()) {
                    state.message = "No se pudo cargar el inicio. Pulsa reintentar."
                }
            } catch (t: Throwable) {
                if (state.shelves.isEmpty()) {
                    state.message = t.message ?: "No se pudo cargar el inicio"
                }
            } finally {
                state.isLoading = false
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
                .onSuccess {
                    downloadOptions = it
                    if (it.isEmpty()) optionsError = "Sin formatos disponibles"
                }
                .onFailure { optionsError = it.message ?: "No se pudieron leer las calidades" }
        }
    }

    fun openChannel(channelId: String, name: String) {
        scope.launch {
            state.message = null
            val videos = withContext(Dispatchers.IO) { runCatching { InnerTubeClient.browseChannel(channelId) }.getOrDefault(emptyList()) }
            if (videos.isEmpty()) state.message = "No se pudieron cargar los vídeos del canal" else channelVideos = name to videos
        }
    }

    fun openMusicCollection(item: YouTubeItem) {
        if (item.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.ARTIST && !item.browseId.isNullOrBlank()) {
            openChannel(item.browseId, item.title)
            return
        }
        scope.launch {
            state.message = null
            val songs = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.searchMusic(item.title) }.getOrDefault(emptyList())
            }
            if (songs.isEmpty()) {
                state.message = "No se pudo abrir ${item.title}"
            } else {
                channelVideos = item.title to songs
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
                    if (state.shelves.isEmpty()) state.shelves = cached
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

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (musicMode) "YouTube Music" else "YouTube",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenDownloads) {
                Icon(Icons.Default.Folder, contentDescription = "Descargas")
            }
            IconButton(onClick = { showNotifications = true }) {
                BadgedBox(badge = {
                    if (unseen > 0) Badge { Text(if (unseen > 99) "99+" else "$unseen") }
                }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Novedades")
                }
            }
            IconButton(onClick = { state.searchExpanded = true }) {
                Icon(Icons.Default.Search, contentDescription = "Buscar")
            }
            IconButton(onClick = { showFilterSheet = true }) {
                Icon(Icons.Default.FilterList, contentDescription = "Filtros")
            }
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Settings, contentDescription = "Ajustes")
            }
        }

        if (downloadState != null) {
            DownloadBanner()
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
                )
            }
            state.selectedTab == 1 -> {
                ShortsGrid(state, ::play)
            }
            state.selectedTab == 2 -> {
                SubscriptionsList(subscriptions, ::openChannel) { channelId ->
                    scope.launch(Dispatchers.IO) { dao.deleteSubscription(channelId) }
                }
            }
            state.selectedTab == 3 -> {
                WatchHistoryList(watchHistory, ::play)
            }
            state.isLoading && state.shelves.isEmpty() -> {
                LoadingSkeleton()
            }
            else -> {
                HomeFeed(
                    state = state,
                    subscriptions = subscriptions,
                    watchHistory = watchHistory,
                    savedIds = saved.map { it.videoId }.toSet(),
                    onPlay = ::play,
                    onToggleSaved = ::toggleSaved,
                    onToggleSubscribe = ::toggleSubscribe,
                    onDownload = ::openDownload,
                    onOpenChannel = ::openChannel,
                    onOpenCollection = ::openMusicCollection,
                    onRetry = { loadHome(true) },
                )
            }
        }
    }

    if (state.searchExpanded) {
        YouTubeSearchDialog(
            state = state,
            musicMode = musicMode,
            savedIds = saved.map { it.videoId }.toSet(),
            subscriptions = subscriptions,
            onSearch = { search() },
            onPlay = ::play,
            onToggleSaved = ::toggleSaved,
            onToggleSubscribe = ::toggleSubscribe,
            onDownload = ::openDownload,
            onOpenCollection = ::openMusicCollection,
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
                    items(videos, key = { it.videoId }) { item ->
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
                TextButton(onClick = { channelVideos = null }) { Text("Cerrar") }
            },
        )
    }

    downloadTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!optionsLoading) downloadTarget = null },
            title = { Text("Descargar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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
                    if (videos.isNotEmpty()) Text("Vídeo", style = MaterialTheme.typography.labelLarge)
                    videos.forEach { option ->
                        DownloadOptionRow(option, selectedOption == option) { selectedOption = option }
                    }
                    if (audios.isNotEmpty()) Text("Audio", style = MaterialTheme.typography.labelLarge)
                    audios.forEach { option ->
                        DownloadOptionRow(option, selectedOption == option) { selectedOption = option }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedOption != null && !optionsLoading,
                    onClick = {
                        selectedOption?.let { YouTubeDownloader.start(context, item, it, musicMode) }
                        downloadTarget = null
                    },
                ) { Text("Descargar") }
            },
            dismissButton = {
                TextButton(onClick = { downloadTarget = null }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun DownloadBanner() {
    val ds = YouTubeDownloader.state.collectAsStateWithLifecycle().value ?: return
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (ds.done) "Descarga: ${ds.label}" else "Descargando: ${ds.label}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { YouTubeDownloader.clear() }) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }
            if (!ds.done && ds.message == null) {
                LinearProgressIndicator(progress = { ds.progress }, modifier = Modifier.fillMaxWidth())
            }
            ds.message?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun HomeFeed(
    state: YouTubeSectionState,
    subscriptions: List<YtSubscription>,
    watchHistory: List<com.mohamedaminelouati.oplayer.data.PlayStat>,
    savedIds: Set<String>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenChannel: (String, String) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onRetry: () -> Unit,
) {
    val historyItems = remember(watchHistory) {
        watchHistory.mapNotNull { stat ->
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

    if (state.shelves.isEmpty() && historyItems.isEmpty() && subscriptions.isEmpty()) {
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (historyItems.isNotEmpty()) {
            item {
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
            item {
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
        state.shelves.forEach { shelf ->
            item(key = "shelf_${shelf.title}_${shelf.items.firstOrNull()?.stableKey}") {
                Shelf(
                    title = shelf.title,
                    items = shelf.items,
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
    }
}

@Composable
private fun Shelf(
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
private fun VideoCard(
    item: YouTubeItem,
    saved: Boolean,
    subscribed: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onDownload: () -> Unit,
) {
    val square = !item.isPlayable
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
                    item.channel,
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
private fun ResultsList(
    state: YouTubeSectionState,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit = {},
) {
    if (state.items.isEmpty() && state.isLoading) {
        LoadingSkeleton()
        return
    }
    if (state.items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Busca un vídeo o una canción para empezar.",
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
        items(state.items, key = { it.stableKey }) { item ->
            YouTubeRow(
                item = item,
                resolving = state.resolvingId == item.videoId,
                musicMode = false,
                saved = savedIds.contains(item.videoId),
                subscribed = subscriptions.any { it.channelId == item.channelId },
                onClick = { if (item.isPlayable) onPlay(item) else onOpenCollection(item) },
                onDownload = { onDownload(item) },
                onToggleSaved = { onToggleSaved(item) },
                onToggleSubscribe = { onToggleSubscribe(item) },
            )
        }
    }
}

@Composable
private fun ShortsGrid(
    state: YouTubeSectionState,
    onPlay: (YouTubeItem) -> Unit,
) {
    val shorts = remember(state.shelves) {
        state.shelves.flatMap { it.items }.filter { it.isShort }.distinctBy { it.videoId }
    }
    if (shorts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Todavía no hay Shorts en el inicio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(shorts, key = { it.videoId }) { item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onPlay(item) },
            ) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(androidx.compose.ui.graphics.Color.Transparent, androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.8f)),
                        )),
                ) {
                    Text(
                        item.title,
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(8.dp),
                    )
                }
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.align(Alignment.Center).size(36.dp),
                )
            }
        }
    }
}

@Composable
private fun SubscriptionsList(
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
private fun WatchHistoryList(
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
private fun UpdateRow(update: YtChannelUpdate, onClick: () -> Unit) {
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
private fun LoadingSkeleton() {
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
private fun DownloadOptionRow(option: DownloadOption, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(option.label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun YouTubeRow(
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

@Composable
private fun MusicExplore(
    state: YouTubeSectionState,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onPlay: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
) {
    val all = remember(state.shelves) { state.shelves.flatMap { it.items }.distinctBy { it.stableKey } }
    val albums = all.filter { it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.ALBUM }
    val artists = all.filter { it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.ARTIST }
    val lists = all.filter {
        it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.PLAYLIST ||
            it.kind == com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind.MIX
    }

    if (albums.isEmpty() && artists.isEmpty() && lists.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Aún no hay álbumes ni artistas. Desliza para refrescar el inicio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (albums.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Álbumes") }
            items(albums, key = { "album_${it.stableKey}" }) { item ->
                MusicCard(item) { onOpenCollection(item) }
            }
        }
        if (artists.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Artistas") }
            items(artists, key = { "artist_${it.stableKey}" }) { item ->
                MusicCard(item, circular = true) { onOpenCollection(item) }
            }
        }
        if (lists.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) { ExploreHeader("Listas y mezclas") }
            items(lists, key = { "list_${it.stableKey}" }) { item ->
                MusicCard(item) { onOpenCollection(item) }
            }
        }
    }
}

@Composable
private fun ExploreHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun MusicCard(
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

@Composable
private fun YouTubeSearchDialog(
    state: YouTubeSectionState,
    musicMode: Boolean,
    savedIds: Set<String>,
    subscriptions: List<YtSubscription>,
    onSearch: () -> Unit,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onToggleSubscribe: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("yt_searches", android.content.Context.MODE_PRIVATE) }
    var history by remember { mutableStateOf(prefs.getString("history", "").orEmpty().split("\n").filter { it.isNotBlank() }) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    fun rememberSearch(term: String) {
        if (term.isBlank()) return
        val updated = (listOf(term) + history.filter { it != term }).take(12)
        history = updated
        prefs.edit().putString("history", updated.joinToString("\n")).apply()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                    OutlinedTextField(
                        value = state.query,
                        onValueChange = { state.query = it },
                        modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        singleLine = true,
                        placeholder = { Text(if (musicMode) "Buscar en YouTube Music" else "Buscar en YouTube") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            rememberSearch(state.query.trim())
                            keyboard?.hide()
                            onSearch()
                        }),
                    )
                    IconButton(onClick = {
                        rememberSearch(state.query.trim())
                        keyboard?.hide()
                        onSearch()
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                }

                LaunchedEffect(Unit) { focusRequester.requestFocus() }
                LaunchedEffect(state.query) {
                    if (state.query.trim().length >= 2) {
                        kotlinx.coroutines.delay(450)
                        onSearch()
                    }
                }

                if (state.query.isBlank()) {
                    if (history.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "Escribe para buscar vídeos, canciones, álbumes y artistas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Búsquedas recientes", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    TextButton(onClick = {
                                        history = emptyList()
                                        prefs.edit().remove("history").apply()
                                    }) { Text("Borrar") }
                                }
                            }
                            items(history) { term ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            state.query = term
                                            onSearch()
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(12.dp))
                                    Text(term, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                } else {
                    ResultsList(
                        state = state,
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
        }
    }
}
