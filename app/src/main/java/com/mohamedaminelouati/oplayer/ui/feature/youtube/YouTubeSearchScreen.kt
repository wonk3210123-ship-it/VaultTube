package com.mohamedaminelouati.oplayer.ui.feature.youtube

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind
import com.mohamedaminelouati.oplayer.data.youtube.YouTubePage
import com.mohamedaminelouati.oplayer.data.youtube.musicOnlyItems
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F1-C · Búsqueda a pantalla completa: campo con voz, historial local,
 * sugerencias, chips Todo · Vídeos · Cortos · Canales · Listas, resultados con
 * paginación infinita y debounce 280 ms con cancelación automática.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeSearchScreen(
    musicMode: Boolean,
    savedIds: Set<String>,
    onPlay: (YouTubeItem) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onOpenCollection: (YouTubeItem) -> Unit,
    onOpenChannel: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("yt_searches", Context.MODE_PRIVATE) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(InnerTubeClient.SearchFilter.ALL) }
    var items by remember { mutableStateOf<List<YouTubeItem>>(emptyList()) }
    var continuation by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchedTerm by remember { mutableStateOf("") }
    var history by remember {
        mutableStateOf(prefs.getString("history", "").orEmpty().split("\n").filter { it.isNotBlank() })
    }
    var retryToken by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    fun rememberSearch(term: String) {
        val clean = term.trim()
        if (clean.isBlank()) return
        val updated = (listOf(clean) + history.filter { it != clean }).take(12)
        history = updated
        prefs.edit().putString("history", updated.joinToString("\n")).apply()
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            query = spoken
            rememberSearch(spoken)
        }
    }

    // Debounce 280 ms: LaunchedEffect cancela la búsqueda anterior al cambiar
    // query o filtro (peticiones obsoletas abortadas).
    LaunchedEffect(query, filter, retryToken) {
        val term = query.trim()
        if (term.isBlank()) {
            items = emptyList()
            continuation = null
            loading = false
            loadingMore = false
            error = null
            searchedTerm = ""
            return@LaunchedEffect
        }
        delay(280L)
        searchedTerm = term
        loading = true
        loadingMore = false
        error = null
        continuation = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                if (musicMode) {
                    YouTubePage(InnerTubeClient.searchMusic(term).musicOnlyItems(), null)
                } else {
                    InnerTubeClient.searchVideosPage(term, null, filter)
                }
            }
        }
        result.onSuccess { page ->
            items = page.items
            continuation = page.continuation
        }.onFailure { failure ->
            if (failure is CancellationException) throw failure
            items = emptyList()
            error = failure.message ?: "No se pudo conectar con YouTube"
        }
        loading = false
    }

    fun loadMore() {
        val token = continuation ?: return
        if (loading || loadingMore) return
        val term = searchedTerm
        val currentFilter = filter
        loadingMore = true
        scope.launch {
            val page = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.searchVideosPage(null, token, currentFilter) }
            }
            page.onSuccess { result ->
                if (searchedTerm == term && filter == currentFilter) {
                    items = (items + result.items).distinctBy { it.stableKey }
                    continuation = result.continuation
                    if (result.items.isEmpty()) continuation = null
                }
            }
            loadingMore = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        singleLine = true,
                        placeholder = { Text(if (musicMode) "Buscar en YouTube Music" else "Buscar en YouTube") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            rememberSearch(query)
                            keyboard?.hide()
                            retryToken++
                        }),
                    )
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault().toString())
                        }
                        runCatching { voiceLauncher.launch(intent) }
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = "Buscar por voz")
                    }
                    IconButton(onClick = {
                        rememberSearch(query)
                        keyboard?.hide()
                        retryToken++
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                }
                LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

                val term = query.trim()
                if (term.isBlank()) {
                    SearchHistory(
                        history = history,
                        musicMode = musicMode,
                        onTerm = { chosen ->
                            query = chosen
                        },
                        onClear = {
                            history = emptyList()
                            prefs.edit().remove("history").apply()
                        },
                        onDismissKeyboard = { keyboard?.hide() },
                    )
                } else {
                    if (!musicMode) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            items(InnerTubeClient.SearchFilter.entries.toList(), key = { it.name }) { option ->
                                FilterChip(
                                    selected = filter == option,
                                    onClick = { filter = option },
                                    label = { Text(option.label) },
                                )
                            }
                        }
                    }
                    val suggestions = history
                        .filter { it != term && it.contains(term, ignoreCase = true) }
                        .take(4)
                    if (suggestions.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            items(suggestions, key = { "sug_$it" }) { suggestion ->
                                AssistChip(
                                    onClick = {
                                        query = suggestion
                                        rememberSearch(suggestion)
                                        keyboard?.hide()
                                    },
                                    label = { Text(suggestion) },
                                )
                            }
                        }
                    }
                    when {
                        loading -> LoadingSkeleton()
                        error != null -> Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = error.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { retryToken++ }) { Text("Reintentar") }
                        }
                        items.isEmpty() -> Box(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Sin resultados para «$term».",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        else -> {
                            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                            com.mohamedaminelouati.oplayer.ui.common.InfiniteScrollEffect(
                                listState = listState,
                                enabled = !loadingMore && !loading,
                                onLoadMore = { loadMore() },
                            )
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 24.dp),
                            ) {
                                items(items, key = { it.stableKey }) { item ->
                                    SearchResultRow(
                                        item = item,
                                        saved = savedIds.contains(item.videoId),
                                        onClick = {
                                            when {
                                                item.isPlayable -> onPlay(item)
                                                item.kind == YouTubeKind.ARTIST && !item.browseId.isNullOrBlank() ->
                                                    onOpenChannel(item.browseId!!, item.title)
                                                else -> onOpenCollection(item)
                                            }
                                        },
                                        onDownload = { onDownload(item) },
                                        onToggleSaved = { onToggleSaved(item) },
                                        onOpenChannel = {
                                            if (!item.browseId.isNullOrBlank()) onOpenChannel(item.browseId!!, item.title)
                                        },
                                    )
                                }
                                if (loadingMore) {
                                    item(key = "search_more_spinner") {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHistory(
    history: List<String>,
    musicMode: Boolean,
    onTerm: (String) -> Unit,
    onClear: () -> Unit,
    onDismissKeyboard: () -> Unit,
) {
    if (!musicMode) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Nuevos", "Rankings", "Estados de ánimo").forEach { term ->
                AssistChip(
                    onClick = {
                        onDismissKeyboard()
                        onTerm(term)
                    },
                    label = { Text(term) },
                )
            }
        }
    }
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Escribe para buscar vídeos, canciones, álbumes y artistas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "history_header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Búsquedas recientes",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClear) { Text("Borrar") }
            }
        }
        items(history, key = { "hist_$it" }) { term ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismissKeyboard()
                        onTerm(term)
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(12.dp))
                Text(term, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    item: YouTubeItem,
    saved: Boolean,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onToggleSaved: () -> Unit,
    onOpenChannel: () -> Unit,
) {
    val isChannel = !item.isPlayable &&
        item.kind == YouTubeKind.ARTIST &&
        !item.browseId.isNullOrBlank()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = if (isChannel) onOpenChannel else onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChannel) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.channel.isNotBlank()) {
                    Text(
                        text = item.channel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            TextButton(onClick = onOpenChannel) { Text("Ver canal") }
            return
        }
        Box(
            modifier = Modifier
                .width(140.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = com.mohamedaminelouati.oplayer.data.youtube.YouTubeThumbs.sized(item.thumbnailUrl, 420),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (item.kind == YouTubeKind.SHORT || item.isShort) {
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                ) {
                    Text(
                        text = "Short",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
            item.duration?.let { duration ->
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                ) {
                    Text(
                        text = duration,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = listOfNotNull(
                item.channel.takeIf { it.isNotBlank() },
                item.viewsText?.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            Text(
                text = meta.ifBlank { if (item.isPlayable) "YouTube" else "Lista" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.isPlayable) {
            IconButton(onClick = onToggleSaved, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (saved) Icons.Default.Bookmark
                    else Icons.Default.BookmarkBorder,
                    contentDescription = if (saved) "Quitar de guardados" else "Guardar",
                    tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onDownload, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Descargar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
