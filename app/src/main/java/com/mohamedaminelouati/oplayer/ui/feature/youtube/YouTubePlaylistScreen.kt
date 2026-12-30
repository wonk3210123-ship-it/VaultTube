package com.mohamedaminelouati.oplayer.ui.feature.youtube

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubePlaylistInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F1-D · Página de playlist/mix: portada, título, canal, número de vídeos,
 * Reproducir todo · Aleatorio · Descargar todo y lista infinita de vídeos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubePlaylistScreen(
    playlistId: String,
    initialTitle: String,
    initialChannel: String,
    initialThumbnail: String?,
    musicMode: Boolean = false,
    mixVideoId: String? = null,
    savedIds: Set<String>,
    onPlayItem: (YouTubeItem, List<YouTubeItem>) -> Unit,
    onPlayAll: (List<YouTubeItem>, Boolean) -> Unit,
    onDownload: (YouTubeItem) -> Unit,
    onDownloadAll: (List<YouTubeItem>) -> Unit,
    onToggleSaved: (YouTubeItem) -> Unit,
    onClose: () -> Unit,
) {
    var info by remember(playlistId) { mutableStateOf<YouTubePlaylistInfo?>(null) }
    var items by remember(playlistId) { mutableStateOf<List<YouTubeItem>>(emptyList()) }
    var continuation by remember(playlistId) { mutableStateOf<String?>(null) }
    var loading by remember(playlistId) { mutableStateOf(true) }
    var loadingMore by remember(playlistId) { mutableStateOf(false) }
    var error by remember(playlistId) { mutableStateOf<String?>(null) }
    var retryToken by remember(playlistId) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(playlistId, retryToken) {
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                var page = InnerTubeClient.playlistPage(playlistId, music = musicMode)
                if (page.items.isEmpty() && !mixVideoId.isNullOrBlank()) {
                    val mix = InnerTubeClient.browseMix(mixVideoId)
                    if (mix.isNotEmpty()) page = page.copy(items = mix)
                }
                page
            }
        }
        result.onSuccess { page ->
            info = page
            items = page.items
            continuation = page.continuation
        }.onFailure { failure ->
            if (failure is CancellationException) throw failure
            error = failure.message ?: "No se pudo abrir la lista"
        }
        loading = false
    }

    fun loadMore() {
        val token = continuation ?: return
        if (loading || loadingMore) return
        loadingMore = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.browseContinuationPage(token, music = musicMode) }
            }
            result.onSuccess { page ->
                items = (items + page.items).distinctBy { it.stableKey }
                continuation = page.continuation
                if (page.items.isEmpty()) continuation = null
            }
            loadingMore = false
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(
                    text = info?.title ?: initialTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            when {
                loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                error != null && info == null -> Column(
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
                else -> {
                    val listState = rememberLazyListState()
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
                        item(key = "playlist_header") {
                            PlaylistHeader(
                                title = info?.title ?: initialTitle,
                                channel = info?.channel ?: initialChannel,
                                thumbnail = info?.thumbnailUrl ?: initialThumbnail,
                                countText = info?.countText,
                                itemCount = items.size,
                                onPlayAll = {
                                    val playable = items.filter { it.isPlayable && it.videoId.isNotBlank() }
                                    if (playable.isNotEmpty()) onPlayAll(playable, false)
                                },
                                onShuffle = {
                                    val playable = items.filter { it.isPlayable && it.videoId.isNotBlank() }
                                    if (playable.isNotEmpty()) onPlayAll(playable, true)
                                },
                                onDownloadAll = { onDownloadAll(items) },
                            )
                        }
                        items(items, key = { "pl_${it.stableKey}" }) { item ->
                            PlaylistVideoRow(
                                item = item,
                                saved = savedIds.contains(item.videoId),
                                onClick = { onPlayItem(item, items) },
                                onDownload = { onDownload(item) },
                                onToggleSaved = { onToggleSaved(item) },
                            )
                        }
                        if (loadingMore) {
                            item(key = "playlist_more_spinner") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                        if (!loadingMore && continuation == null && items.isEmpty()) {
                            item(key = "playlist_empty") {
                                Text(
                                    text = "Esta lista no tiene vídeos disponibles.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeader(
    title: String,
    channel: String,
    thumbnail: String?,
    countText: String?,
    itemCount: Int,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onDownloadAll: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (!thumbnail.isNullOrBlank()) {
            AsyncImage(
                model = thumbnail,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (channel.isNotBlank()) {
            Text(
                text = channel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val meta = listOfNotNull(
            countText?.takeIf { it.isNotBlank() },
            if (itemCount > 0) "$itemCount vídeos" else null,
        ).distinct().joinToString(" · ")
        if (meta.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = meta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onPlayAll,
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Text("Reproducir todo", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onShuffle,
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text("Aleatorio")
            }
            OutlinedButton(
                onClick = onDownloadAll,
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text("Descargar todo")
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun PlaylistVideoRow(
    item: YouTubeItem,
    saved: Boolean,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onToggleSaved: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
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
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onToggleSaved, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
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
