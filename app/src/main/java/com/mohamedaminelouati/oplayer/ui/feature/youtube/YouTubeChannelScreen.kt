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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.mohamedaminelouati.oplayer.data.youtube.ChannelTab
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeChannelInfo
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F1-D · Ficha de canal: cabecera (banner, avatar, nombre, suscriptores +
 * Suscribir 36 dp), pestañas Inicio · Vídeos · Shorts · Playlists · Acerca de y
 * rejilla infinita con vídeos y listas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeChannelScreen(
    channelId: String,
    initialTitle: String,
    subscribed: Boolean,
    onToggleSubscribe: (channelId: String, name: String, avatarUrl: String?) -> Unit,
    onOpenVideo: (YouTubeItem) -> Unit,
    onOpenPlaylist: (YouTubeItem) -> Unit,
    onOpenChannel: (YouTubeItem) -> Unit = {},
    onDownload: (YouTubeItem) -> Unit,
    onClose: () -> Unit,
) {
    var info by remember(channelId) { mutableStateOf<YouTubeChannelInfo?>(null) }
    var tab by remember(channelId) { mutableStateOf(ChannelTab.HOME) }
    val tabItems = remember(channelId) { mutableStateMapOf<ChannelTab, List<YouTubeItem>>() }
    val tabContinuation = remember(channelId) { mutableStateMapOf<ChannelTab, String?>() }
    val tabLoaded = remember(channelId) { mutableStateMapOf<ChannelTab, Boolean>() }
    var loading by remember(channelId) { mutableStateOf(true) }
    var error by remember(channelId) { mutableStateOf<String?>(null) }
    var loadingMore by remember(channelId) { mutableStateOf(false) }
    var retryToken by remember(channelId) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(channelId, retryToken) {
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) {
            runCatching { InnerTubeClient.channelPage(channelId) }
        }
        result.onSuccess { page ->
            info = page.info
            tabItems[ChannelTab.HOME] = page.items
            tabContinuation[ChannelTab.HOME] = page.continuation
            tabLoaded[ChannelTab.HOME] = true
        }.onFailure { failure ->
            if (failure is CancellationException) throw failure
            error = failure.message ?: "No se pudo cargar el canal"
        }
        loading = false
    }

    LaunchedEffect(tab, channelId) {
        if (tab == ChannelTab.HOME || tab == ChannelTab.ABOUT) return@LaunchedEffect
        if (tabLoaded[tab] == true) return@LaunchedEffect
        val selected = tab
        val result = withContext(Dispatchers.IO) {
            runCatching { InnerTubeClient.browseChannelTab(channelId, selected) }
        }
        result.onSuccess { page ->
            tabItems[selected] = page.items
            tabContinuation[selected] = page.continuation
            tabLoaded[selected] = true
        }.onFailure { failure ->
            if (failure is CancellationException) throw failure
            tabItems[selected] = emptyList()
            tabLoaded[selected] = true
        }
    }

    fun loadMore() {
        val token = tabContinuation[tab] ?: return
        if (loadingMore || loading) return
        val currentTab = tab
        loadingMore = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.browseContinuationPage(token) }
            }
            result.onSuccess { page ->
                if (tab == currentTab) {
                    tabItems[currentTab] = (tabItems[currentTab].orEmpty() + page.items)
                        .distinctBy { it.stableKey }
                    tabContinuation[currentTab] = page.continuation
                }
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
                    val channelInfo = info
                    if (channelInfo != null) {
                        ChannelHeader(
                            info = channelInfo,
                            subscribed = subscribed,
                            onToggleSubscribe = {
                                onToggleSubscribe(channelInfo.id, channelInfo.title, channelInfo.avatarUrl)
                            },
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        items(ChannelTab.entries.toList(), key = { it.name }) { option ->
                            FilterChip(
                                selected = tab == option,
                                onClick = { tab = option },
                                label = { Text(option.label) },
                            )
                        }
                    }
                    val content: List<YouTubeItem> = tabItems[tab].orEmpty()
                    val gridState = rememberLazyGridState()
                    com.mohamedaminelouati.oplayer.ui.common.InfiniteGridScrollEffect(
                        gridState = gridState,
                        enabled = !loadingMore && !loading,
                        onLoadMore = { loadMore() },
                    )
                    if (tab == ChannelTab.ABOUT) {
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Text(
                                text = channelInfo?.title ?: initialTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            channelInfo?.subscribersText?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = channelInfo?.description?.takeIf { it.isNotBlank() }
                                    ?: "Este canal no tiene descripción pública.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = gridState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (content.isEmpty()) {
                                item(span = { GridItemSpan(2) }) {
                                    Text(
                                        text = "No hay contenido en «${tab.label}».",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 24.dp),
                                    )
                                }
                            }
                            items(content, key = { it.stableKey }) { item ->
                                val isCollection = !item.isPlayable
                                ChannelGridCard(
                                    item = item,
                                    badge = when {
                                        item.kind == YouTubeKind.SHORT || item.isShort -> "Short"
                                        isCollection && !item.browseId.isNullOrBlank() &&
                                            item.kind != YouTubeKind.ARTIST -> "Lista"
                                        else -> null
                                    },
                                    onClick = {
                                        when {
                                            item.isPlayable -> onOpenVideo(item)
                                            item.kind == YouTubeKind.ARTIST && !item.browseId.isNullOrBlank() ->
                                                onOpenChannel(item)
                                            else -> onOpenPlaylist(item)
                                        }
                                    },
                                )
                            }
                            if (loadingMore) {
                                item(span = { GridItemSpan(2) }) {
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

@Composable
private fun ChannelHeader(
    info: YouTubeChannelInfo,
    subscribed: Boolean,
    onToggleSubscribe: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!info.bannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = info.bannerUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(110.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = info.avatarUrl,
                contentDescription = info.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                info.subscribersText?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(
                onClick = onToggleSubscribe,
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (subscribed) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.primary,
                    contentColor = if (subscribed) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(if (subscribed) "Siguiendo" else "Suscribir", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ChannelGridCard(
    item: YouTubeItem,
    badge: String?,
    onClick: () -> Unit,
) {
    Column(modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = com.mohamedaminelouati.oplayer.data.youtube.YouTubeThumbs.sized(item.thumbnailUrl, 540),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            badge?.let {
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                ) {
                    Text(
                        text = it,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
            item.duration?.let { duration ->
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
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
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodySmall,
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
}
