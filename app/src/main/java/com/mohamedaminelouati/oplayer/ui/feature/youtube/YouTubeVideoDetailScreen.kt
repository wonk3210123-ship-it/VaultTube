package com.mohamedaminelouati.oplayer.ui.feature.youtube

import android.content.Intent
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.youtube.DownloadKind
import com.mohamedaminelouati.oplayer.data.youtube.DownloadOption
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.MergeUri
import com.mohamedaminelouati.oplayer.data.youtube.NewPipeResolver
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeChapters
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeComment
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeStreamPrefetch
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeThumbs
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeVideoAbout
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import com.mohamedaminelouati.oplayer.media.RemoteItem
import com.mohamedaminelouati.oplayer.media.RemoteNowPlaying
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F1-B · Página de detalle estilo SnapTube: player embebido (ExoPlayer) con
 * auto-play al abrir, cabecera con canal y Suscribir, barra Descargar 36 dp +
 * 2.º plano + ⋮ (velocidad/calidad), capítulos con seek y pestañas
 * Recomendados · Comentarios · Acerca de.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeVideoDetailScreen(
    item: YouTubeItem,
    recommended: List<YouTubeItem>,
    saved: Boolean,
    subscribed: Boolean,
    resolving: Boolean,
    message: String? = null,
    playbackConnection: PlaybackConnection? = null,
    loggedIn: Boolean = false,
    onRequestLogin: () -> Unit = {},
    onClose: () -> Unit,
    onPlay: (backgroundAudio: Boolean) -> Unit,
    onDownload: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onOpenRecommended: (YouTubeItem) -> Unit,
    onDownloadRecommended: (YouTubeItem) -> Unit,
) {
    var tab by remember(item.videoId) { mutableIntStateOf(0) }
    var comments by remember(item.videoId) { mutableStateOf<List<YouTubeComment>>(emptyList()) }
    var commentsLoading by remember(item.videoId) { mutableStateOf(false) }
    var commentsError by remember(item.videoId) { mutableStateOf<String?>(null) }
    var about by remember(item.videoId) { mutableStateOf<YouTubeVideoAbout?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val controllerFlow = remember(playbackConnection) {
        playbackConnection?.mediaController ?: MutableStateFlow<MediaController?>(null)
    }
    val controller by controllerFlow.collectAsStateWithLifecycle()

    val mediaId = "vaulttube://youtube/${item.videoId}"
    var isCurrentItem by remember(item.videoId) { mutableStateOf(false) }
    var isPlaying by remember(item.videoId) { mutableStateOf(false) }
    var playbackState by remember(item.videoId) { mutableIntStateOf(Player.STATE_IDLE) }
    var positionMs by remember(item.videoId) { mutableLongStateOf(0L) }
    var durationMs by remember(item.videoId) { mutableLongStateOf(0L) }
    var playerError by remember(item.videoId) { mutableStateOf<String?>(null) }
    var backgroundAudio by remember(item.videoId) { mutableStateOf(false) }
    var playbackSpeed by remember(item.videoId) { mutableFloatStateOf(1f) }
    // F1-B: likes reales y comentarios (con o sin sesión).
    var liked by remember(item.videoId) { mutableStateOf(false) }
    var disliked by remember(item.videoId) { mutableStateOf(false) }
    var likeBusy by remember(item.videoId) { mutableStateOf(false) }
    var commentText by remember(item.videoId) { mutableStateOf("") }
    var postingComment by remember(item.videoId) { mutableStateOf(false) }
    var commentNotice by remember(item.videoId) { mutableStateOf<String?>(null) }
    var replyingTo by remember(item.videoId) { mutableStateOf<YouTubeComment?>(null) }
    var replyText by remember(item.videoId) { mutableStateOf("") }
    var replies by remember(item.videoId) { mutableStateOf<Map<String, List<YouTubeComment>>>(emptyMap()) }
    var loadingReplies by remember(item.videoId) { mutableStateOf<Set<String>>(emptySet()) }

    fun toggleLike(targetLike: Boolean) {
        if (!loggedIn) {
            onRequestLogin()
            return
        }
        if (likeBusy) return
        val action = when {
            targetLike && liked -> InnerTubeClient.LikeAction.REMOVE
            targetLike -> InnerTubeClient.LikeAction.LIKE
            disliked -> InnerTubeClient.LikeAction.REMOVE
            else -> InnerTubeClient.LikeAction.DISLIKE
        }
        val nextLiked = when {
            targetLike -> !liked
            disliked -> liked
            else -> false
        }
        val nextDisliked = when {
            targetLike -> false
            else -> !disliked
        }
        val prevLiked = liked
        val prevDisliked = disliked
        liked = nextLiked
        disliked = nextDisliked
        likeBusy = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { InnerTubeClient.setLike(item.videoId, action) }
            likeBusy = false
            if (!ok) {
                liked = prevLiked
                disliked = prevDisliked
                android.widget.Toast.makeText(
                    context,
                    "No se pudo registrar tu valoración",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    fun submitComment(raw: String, parentId: String? = null) {
        if (!loggedIn) {
            onRequestLogin()
            return
        }
        val body = raw.trim()
        if (body.isEmpty() || postingComment) return
        postingComment = true
        commentNotice = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                InnerTubeClient.postComment(item.videoId, body, parentId)
            }
            postingComment = false
            result.onSuccess {
                if (parentId == null) {
                    comments = listOf(YouTubeComment(author = "Tú", text = body, likeCount = null)) + comments
                    commentText = ""
                } else {
                    val current = replies[parentId].orEmpty()
                    replies = replies + (parentId to (current + YouTubeComment(author = "Tú", text = body, likeCount = null)))
                    replyText = ""
                    replyingTo = null
                }
                commentNotice = "Comentario publicado"
            }.onFailure { error ->
                commentNotice = error.message ?: "No se pudo publicar el comentario"
            }
        }
    }

    fun loadReplies(comment: YouTubeComment) {
        val id = comment.commentId ?: return
        val token = comment.replyToken ?: return
        if (id in loadingReplies || replies.containsKey(id)) return
        loadingReplies = loadingReplies + id
        scope.launch {
            val list = withContext(Dispatchers.IO) { InnerTubeClient.commentReplies(token) }
                .filterNot { it.commentId == id }
            replies = replies + (id to list)
            loadingReplies = loadingReplies - id
            if (list.isEmpty()) commentNotice = "No se pudieron cargar las respuestas"
        }
    }

    // Descripción y fecha reales: se piden al abrir (también alimentan los capítulos).
    LaunchedEffect(item.videoId) {
        about = withContext(Dispatchers.IO) {
            runCatching { InnerTubeClient.videoAbout(item.videoId) }.getOrNull()
        }
    }
    // Decisión de entrevista: el vídeo arranca a reproducir al abrir el detalle.
    LaunchedEffect(item.videoId) {
        val alreadyPlayingThis = controller?.currentMediaItem?.mediaId == mediaId
        if (!alreadyPlayingThis) onPlay(false)
    }
    LaunchedEffect(item.videoId, tab) {
        if (tab == 1 && comments.isEmpty() && !commentsLoading) {
            commentsLoading = true
            commentsError = null
            val result = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.comments(item.videoId) }
            }
            comments = result.getOrDefault(emptyList())
            commentsError = result.exceptionOrNull()?.message
            commentsLoading = false
        }
    }

    DisposableEffect(controller, item.videoId) {
        val c = controller
        if (c == null) return@DisposableEffect onDispose { }
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playerError = error.message ?: "No se pudo reproducir este vídeo"
            }
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_READY) {
                    playerError = null
                    if (c.currentMediaItem?.mediaId == mediaId) {
                        com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(item.videoId, "t2")
                    }
                }
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                if (playing && c.currentMediaItem?.mediaId == mediaId) {
                    com.mohamedaminelouati.oplayer.util.YouTubePerf.mark(item.videoId, "t3")
                }
            }
        }
        c.addListener(listener)
        onDispose { c.removeListener(listener) }
    }

    // Estado del player reflejado cada 300 ms (posición, duración, si es este vídeo).
    LaunchedEffect(controller, item.videoId) {
        val c = controller ?: return@LaunchedEffect
        while (true) {
            val currentId = c.currentMediaItem?.mediaId
            isCurrentItem = currentId == mediaId
            isPlaying = c.isPlaying
            playbackState = c.playbackState
            if (isCurrentItem) {
                positionMs = c.currentPosition.coerceAtLeast(0L)
                val d = c.duration
                if (d > 0L) durationMs = d
            }
            delay(300L)
        }
    }

    LaunchedEffect(controller, playbackSpeed) {
        controller?.setPlaybackSpeed(playbackSpeed)
    }

    val chapters = remember(about) { YouTubeChapters.parse(about?.description) }

    // F1-F (US-20): prefetch del siguiente vídeo al 30 % del actual.
    var prefetchedNext by remember(item.videoId) { mutableStateOf(false) }
    LaunchedEffect(positionMs, durationMs) {
        if (!prefetchedNext && durationMs > 0L && positionMs >= durationMs * 3L / 10L) {
            prefetchedNext = true
            recommended.firstOrNull { it.isPlayable && it.videoId.isNotBlank() }?.let { next ->
                withContext(Dispatchers.IO) { YouTubeStreamPrefetch.prefetch(next.videoId, audioOnly = false) }
            }
        }
    }

    // ---- diálogos de velocidad y calidad ----
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var qualityOptions by remember(item.videoId) { mutableStateOf<List<DownloadOption>>(emptyList()) }
    var qualityLoading by remember(item.videoId) { mutableStateOf(false) }
    var qualityError by remember(item.videoId) { mutableStateOf<String?>(null) }
    var currentQuality by remember(item.videoId) { mutableStateOf<String?>(null) }

    LaunchedEffect(showQualityDialog, item.videoId) {
        if (showQualityDialog && qualityOptions.isEmpty() && !qualityLoading && playbackConnection != null) {
            qualityLoading = true
            qualityError = null
            val result = withContext(Dispatchers.IO) {
                runCatching { NewPipeResolver.listDownloadOptions(item.videoId) }
            }
            result
                .onSuccess { all ->
                    qualityOptions = all
                        .filter { it.kind == DownloadKind.VIDEO }
                        .sortedByDescending { it.height }
                }
                .onFailure { qualityError = it.message ?: "No se pudieron leer las calidades" }
            qualityLoading = false
        }
    }

    fun playWithUrl(url: String) {
        val connection = playbackConnection ?: return
        val entry = RemoteItem(
            url = url,
            title = item.title,
            artist = item.channel,
            artworkUrl = item.thumbnailUrl,
            mediaId = mediaId,
        )
        RemoteNowPlaying.set(listOf(entry))
        connection.playRemoteQueue(listOf(entry), 0, isVideo = !backgroundAudio)
    }

    fun shareVideo() {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "https://www.youtube.com/watch?v=${item.videoId}")
        }
        context.startActivity(Intent.createChooser(share, "Compartir vídeo"))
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
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                )
                var showMoreMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más")
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Compartir") },
                            onClick = { showMoreMenu = false; shareVideo() },
                        )
                        DropdownMenuItem(
                            text = { Text("Copiar enlace") },
                            onClick = {
                                showMoreMenu = false
                                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("YouTube", "https://www.youtube.com/watch?v=${item.videoId}"))
                                android.widget.Toast.makeText(context, "Enlace copiado", android.widget.Toast.LENGTH_SHORT).show()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Abrir en YouTube") },
                            onClick = {
                                showMoreMenu = false
                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com/watch?v=${item.videoId}")))
                            },
                        )
                    }
                }
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                item(key = "player") {
                    DetailPlayer(
                        item = item,
                        controller = controller,
                        isCurrentItem = isCurrentItem,
                        isPlaying = isPlaying,
                        playbackState = playbackState,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        resolving = resolving,
                        playerError = playerError,
                        onPlayRequest = { onPlay(backgroundAudio) },
                        onSeek = { ms -> controller?.seekTo(ms) },
                        onRepeat = {
                            controller?.seekTo(0L)
                            controller?.play()
                        },
                        onNext = recommended.firstOrNull()?.let { next -> { onOpenRecommended(next) } },
                    )
                }
                item(key = "header") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 12.dp)) {
                        if (!message.isNullOrBlank()) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        val meta = listOfNotNull(
                            item.channel.takeIf { it.isNotBlank() },
                            item.viewsText?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.channel.trim().take(1).uppercase().ifBlank { "?" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = item.channel.ifBlank { "Canal" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (!item.channelId.isNullOrBlank()) {
                                Button(
                                    onClick = onToggleSubscribe,
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (subscribed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                        contentColor = if (subscribed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary,
                                    ),
                                ) {
                                    Text(if (subscribed) "Siguiendo" else "Suscribir", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = onDownload,
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Descargar", fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    val next = !backgroundAudio
                                    backgroundAudio = next
                                    onPlay(next)
                                    if (next) {
                                        android.widget.Toast.makeText(
                                            context,
                                            "Reproduciendo en segundo plano (solo audio)",
                                            android.widget.Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureInPictureAlt,
                                    contentDescription = "Reproducir en 2.º plano",
                                    tint = if (backgroundAudio) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            var showActionMenu by remember { mutableStateOf(false) }
                            Box {
                                IconButton(onClick = { showActionMenu = true }, modifier = Modifier.size(40.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Calidad y velocidad",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                DropdownMenu(expanded = showActionMenu, onDismissRequest = { showActionMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Velocidad (${formatSpeed(playbackSpeed)})") },
                                        onClick = { showActionMenu = false; showSpeedDialog = true },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (currentQuality != null) "Calidad ($currentQuality)" else "Calidad") },
                                        onClick = { showActionMenu = false; showQualityDialog = true },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Recargar vídeo") },
                                        onClick = {
                                            showActionMenu = false
                                            playerError = null
                                            onPlay(backgroundAudio)
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { toggleLike(true) },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ThumbUp,
                                    contentDescription = "Me gusta",
                                    tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(
                                onClick = { toggleLike(false) },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ThumbDown,
                                    contentDescription = "No me gusta",
                                    tint = if (disliked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = onToggleSaved, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (saved) "Quitar de guardados" else "Guardar",
                                    tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = ::shareVideo, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Compartir",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (chapters.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            val positionSeconds = (positionMs / 1000L).toInt()
                            val currentChapter = chapters.indexOfLast { positionSeconds >= it.startSeconds }
                            Text(
                                text = "Capítulos",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 6.dp),
                            ) {
                                itemsIndexed(chapters, key = { _, chapter -> chapter.startSeconds }) { index, chapter ->
                                    FilterChip(
                                        selected = index == currentChapter,
                                        onClick = {
                                            controller?.seekTo(chapter.startSeconds * 1000L)
                                            if (controller?.isPlaying != true) controller?.play()
                                        },
                                        label = {
                                            Text(
                                                text = chapter.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "tabs") {
                    TabRow(selectedTabIndex = tab, modifier = Modifier.padding(top = 8.dp)) {
                        listOf("Recomendados", "Comentarios", "Acerca de").forEachIndexed { index, label ->
                            Tab(
                                selected = tab == index,
                                onClick = { tab = index },
                                text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
                when (tab) {
                    0 -> {
                        if (recommended.isEmpty()) {
                            item(key = "rec_empty") {
                                Text(
                                    text = "No hay recomendaciones por ahora.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                        items(recommended, key = { "rec_${it.stableKey}" }) { rec ->
                            DetailRecommendedRow(
                                item = rec,
                                onClick = { onOpenRecommended(rec) },
                                onDownload = { onDownloadRecommended(rec) },
                            )
                        }
                    }
                    1 -> {
                        item(key = "comment_composer") {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                if (!loggedIn) {
                                    TextButton(onClick = onRequestLogin) {
                                        Text("Inicia sesión para comentar o responder")
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = commentText,
                                            onValueChange = { commentText = it },
                                            modifier = Modifier.weight(1f),
                                            placeholder = { Text("Agrega un comentario…") },
                                            maxLines = 3,
                                        )
                                        IconButton(
                                            onClick = { submitComment(commentText) },
                                            enabled = commentText.isNotBlank() && !postingComment,
                                        ) {
                                            if (postingComment) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                                    contentDescription = "Enviar comentario",
                                                )
                                            }
                                        }
                                    }
                                }
                                commentNotice?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                            }
                        }
                        when {
                            commentsLoading -> item(key = "c_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                                }
                            }
                            commentsError != null -> item(key = "c_error") {
                                Text(
                                    text = "No se pudieron cargar los comentarios.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                            comments.isEmpty() -> item(key = "c_empty") {
                                Text(
                                    text = "Sin comentarios todavía.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                            else -> items(comments) { comment ->
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = comment.author,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    comment.likeCount?.let { likes ->
                                        Text(
                                            text = "♥ $likes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!comment.commentId.isNullOrBlank()) {
                                            TextButton(onClick = {
                                                if (!loggedIn) onRequestLogin()
                                                else {
                                                    replyingTo = comment
                                                    replyText = ""
                                                }
                                            }) { Text("Responder") }
                                        }
                                        if (!comment.replyToken.isNullOrBlank() && comment.replyCount > 0) {
                                            val loading = comment.commentId in loadingReplies
                                            TextButton(
                                                onClick = { loadReplies(comment) },
                                                enabled = !loading,
                                            ) {
                                                Text(
                                                    if (loading) "Cargando respuestas…"
                                                    else "Ver ${comment.replyCount} respuestas",
                                                )
                                            }
                                        }
                                    }
                                    val key = comment.commentId
                                    val threadReplies = if (key != null) replies[key].orEmpty() else emptyList()
                                    threadReplies.forEach { reply ->
                                        Column(modifier = Modifier.padding(start = 16.dp, top = 4.dp)) {
                                            Text(
                                                text = reply.author,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = reply.text,
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                            reply.likeCount?.let { likes ->
                                                Text(
                                                    text = "♥ $likes",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                    if (key != null && replyingTo?.commentId == key) {
                                        Row(
                                            modifier = Modifier.padding(top = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            OutlinedTextField(
                                                value = replyText,
                                                onValueChange = { replyText = it },
                                                placeholder = { Text("Responder a ${comment.author}…") },
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                            )
                                            IconButton(
                                                onClick = { submitComment(replyText, key) },
                                                enabled = replyText.isNotBlank() && !postingComment,
                                            ) {
                                                if (postingComment) {
                                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                                        contentDescription = "Enviar respuesta",
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> item(key = "about") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Canal: ${item.channel.ifBlank { "—" }}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            about?.published?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            item.viewsText?.let {
                                Text(text = "Vistas: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            item.duration?.let {
                                Text(text = "Duración: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            if (!item.channelId.isNullOrBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = item.channel.trim().take(1).uppercase().ifBlank { "?" },
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = item.channel.ifBlank { "Canal" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = onToggleSubscribe,
                                        modifier = Modifier.height(36.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    ) {
                                        Text(if (subscribed) "Siguiendo" else "Suscribir", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            val desc = about?.description?.takeIf { it.isNotBlank() }
                            if (desc != null) {
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 16.dp),
                                )
                            } else {
                                Text(
                                    text = "Sin descripción disponible.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeedDialog) {
        val speeds = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            title = { Text("Velocidad de reproducción") },
            text = {
                Column {
                    speeds.forEach { speed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackSpeed = speed
                                    controller?.setPlaybackSpeed(speed)
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = playbackSpeed == speed,
                                onClick = {
                                    playbackSpeed = speed
                                    controller?.setPlaybackSpeed(speed)
                                    showSpeedDialog = false
                                },
                            )
                            Text(formatSpeed(speed))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) { Text("Cerrar") }
            },
        )
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Calidad del vídeo") },
            text = {
                when {
                    qualityLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Buscando calidades…")
                    }
                    qualityError != null -> Text(qualityError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    qualityOptions.isEmpty() -> Text("Sin calidades disponibles.")
                    else -> LazyColumn(modifier = Modifier.height(280.dp)) {
                        items(qualityOptions, key = { it.height.toString() + it.label }) { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val url = if (!option.audioUrl.isNullOrBlank()) {
                                            MergeUri.encode(option.url, option.audioUrl!!)
                                        } else {
                                            option.url
                                        }
                                        currentQuality = option.label
                                        playWithUrl(url)
                                        showQualityDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = currentQuality == option.label,
                                    onClick = {
                                        val url = if (!option.audioUrl.isNullOrBlank()) {
                                            MergeUri.encode(option.url, option.audioUrl!!)
                                        } else {
                                            option.url
                                        }
                                        currentQuality = option.label
                                        playWithUrl(url)
                                        showQualityDialog = false
                                    },
                                )
                                Text(option.label)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) { Text("Cerrar") }
            },
        )
    }
}

private fun formatSpeed(speed: Float): String {
    val asInt = speed.toInt()
    return if (speed == asInt.toFloat()) "${asInt}×" else "$speed×"
}

/** Player 16:9 embebido con controles mínimos (tap, barra de progreso y error). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailPlayer(
    item: YouTubeItem,
    controller: MediaController?,
    isCurrentItem: Boolean,
    isPlaying: Boolean,
    playbackState: Int,
    positionMs: Long,
    durationMs: Long,
    resolving: Boolean,
    playerError: String?,
    onPlayRequest: () -> Unit,
    onSeek: (Long) -> Unit,
    onRepeat: () -> Unit,
    onNext: (() -> Unit)?,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    val totalMs = durationMs.coerceAtLeast(1L)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = controller
                }
            },
            update = { view ->
                view.player = controller
                view.useController = false
                view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            },
            modifier = Modifier.fillMaxSize(),
        )
        if (!isCurrentItem) {
            AsyncImage(
                model = YouTubeThumbs.sized(item.thumbnailUrl, 1080),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Tap sobre el vídeo: play/pausa cuando es el vídeo actual.
        if (isCurrentItem && controller != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        if (controller.isPlaying) controller.pause() else controller.play()
                    },
            )
        }
        if (!isCurrentItem && !resolving) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp).clickable { onPlayRequest() },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            item.duration?.let { duration ->
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                ) {
                    Text(
                        text = duration,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
        if (isCurrentItem) {
            if (playbackState == Player.STATE_BUFFERING) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
            } else if (!isPlaying && playerError == null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.size(56.dp).clickable { controller?.play() },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Reanudar",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }
            // Barra de progreso con tiempos.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatTime(if (dragging) dragValue.toLong() else positionMs),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Slider(
                        value = if (dragging) dragValue else positionMs.coerceIn(0L, totalMs).toFloat(),
                        valueRange = 0f..totalMs.toFloat(),
                        onValueChange = {
                            dragging = true
                            dragValue = it
                        },
                        onValueChangeFinished = {
                            onSeek(dragValue.toLong())
                            dragging = false
                        },
                        modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                    )
                    Text(
                        text = formatTime(durationMs),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
        if (resolving && !isCurrentItem) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
            }
        }
        if (isCurrentItem && playbackState == Player.STATE_ENDED && playerError == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onRepeat) { Text("Repetir", color = Color.White) }
                    onNext?.let { next ->
                        Spacer(Modifier.width(12.dp))
                        TextButton(onClick = next) { Text("Ver ahora", color = Color.White) }
                    }
                }
            }
        }
        playerError?.let { error ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = error,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onPlayRequest) { Text("Reintentar") }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.US, "%d:%02d", minutes, seconds)
    }
}

@Composable
private fun DetailRecommendedRow(
    item: YouTubeItem,
    onClick: () -> Unit,
    onDownload: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = YouTubeThumbs.sized(item.thumbnailUrl, 420),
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
