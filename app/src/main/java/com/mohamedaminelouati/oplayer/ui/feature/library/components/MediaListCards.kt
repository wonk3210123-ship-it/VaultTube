package com.mohamedaminelouati.oplayer.ui.feature.library.components

import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.data.VideoModel
import com.mohamedaminelouati.oplayer.ui.theme.LocalTextTruncationMode
import com.mohamedaminelouati.oplayer.ui.theme.maxLines
import com.mohamedaminelouati.oplayer.ui.theme.overflow
import com.mohamedaminelouati.oplayer.ui.common.videoThumbImageRequest
import com.mohamedaminelouati.oplayer.ui.common.MarqueeText
import com.mohamedaminelouati.oplayer.ui.common.rememberHaptics
import com.mohamedaminelouati.oplayer.util.MediaUtils
import com.mohamedaminelouati.oplayer.util.MediaUtils.formatDuration
import com.mohamedaminelouati.oplayer.ui.theme.LocalPlaybackProgress
import com.mohamedaminelouati.oplayer.ui.theme.LocalSavePositionOnQuit
import kotlin.math.roundToInt

/**
 * Fila que se puede arrastrar en horizontal para lanzar una accion rapida:
 * a la izquierda se anade al final de la cola y a la derecha se reproduce a
 * continuacion (o se quita de la lista en las listas que lo permiten).
 */
@Composable
fun SwipeableMediaRow(
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeRight: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    leftLabel: String? = null,
    rightLabel: String? = null,
    leftIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    rightIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> Unit,
) {
    if (onSwipeLeft == null && onSwipeRight == null) {
        Box(modifier = modifier) { content() }
        return
    }
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val threshold = with(density) { 96.dp.toPx() }
    val maxReveal = with(density) { 140.dp.toPx() }
    var offsetX by remember { mutableFloatStateOf(0f) }
    val resolvedLeftLabel = leftLabel ?: stringResource(R.string.menu_add_to_queue)
    val resolvedRightLabel = rightLabel ?: stringResource(R.string.action_play_next)
    val resolvedLeftIcon = leftIcon ?: Icons.AutoMirrored.Filled.PlaylistAdd
    val resolvedRightIcon = rightIcon ?: Icons.Default.SkipNext
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (offsetX < 0f && onSwipeLeft != null) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = resolvedLeftIcon,
                        contentDescription = resolvedLeftLabel,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = resolvedLeftLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (offsetX > 0f && onSwipeRight != null) {
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = resolvedRightLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = resolvedRightIcon,
                        contentDescription = resolvedRightLabel,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(onSwipeLeft, onSwipeRight, threshold, maxReveal) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount).coerceIn(-maxReveal, maxReveal)
                        },
                        onDragEnd = {
                            val dx = offsetX
                            offsetX = 0f
                            if (dx <= -threshold && onSwipeLeft != null) {
                                haptics.tap()
                                onSwipeLeft.invoke()
                            } else if (dx >= threshold && onSwipeRight != null) {
                                haptics.tap()
                                onSwipeRight.invoke()
                            }
                        },
                        onDragCancel = { offsetX = 0f },
                    )
                }
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun VideoListItem(
    video: VideoModel,
    coverUrl: String? = null,
    isPlaying: Boolean = false,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    onRename: (String) -> Unit = {},
    isInPlaylistView: Boolean = false,
    isLocked: Boolean = false,
    onToggleLock: () -> Unit = {},
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    
    var showInfoDialog by remember { mutableStateOf(false) }
    var detailedInfo by remember { mutableStateOf<com.mohamedaminelouati.oplayer.util.DetailedMediaInfo?>(null) }

    if (showInfoDialog && detailedInfo != null) {
        MediaInfoDialog(
            info = detailedInfo!!,
            onDismiss = { showInfoDialog = false }
        )
    }

    if (showRenameDialog) {
        MediaRenameDialog(
            currentName = video.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { onRename(it) }
        )
    }

    with(sharedTransitionScope) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) onToggleSelect() else onClick()
                    },
                    onLongClick = onToggleSelect
                )
                .sharedBounds(
                    rememberSharedContentState(key = "video_bounds_${video.uri}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
                ),
            shape = RoundedCornerShape(24.dp),
            border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
                                else if (isPlaying) MaterialTheme.colorScheme.surfaceVariant 
                                else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.Center).size(24.dp),
                    )
                    val context = LocalContext.current
                    val imageRequest = remember(video.id, coverUrl) {
                        if (coverUrl != null) {
                            ImageRequest.Builder(context).data(coverUrl).build()
                        } else {
                            videoThumbImageRequest(context, video.uri, "thumb_${video.id}")
                        }
                    }
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .sharedElement(
                                rememberSharedContentState(key = "video_thumb_${video.uri}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            ),
                        contentScale = ContentScale.Crop,
                        error = ColorPainter(Color.Transparent),
                        placeholder = ColorPainter(Color.Transparent),
                    )

                    if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            PlayingVisualizer()
                        }
                    }

                    if (isLocked) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = formatDuration(video.duration),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                }
                
                val truncation = LocalTextTruncationMode.current
                val savePositionOnQuit = LocalSavePositionOnQuit.current
                val playbackProgress = if (savePositionOnQuit) LocalPlaybackProgress.current[video.uri.toString()] ?: 0f else 0f
                Column(modifier = Modifier.padding(start = 10.dp, end = 4.dp).weight(1f)) {
                    MarqueeText(
                        text = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(video.name),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (playbackProgress > 0f) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { playbackProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSelectionMode) {
                        IconButton(onClick = onToggleSelect) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.action_more),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_play)) },
                                onClick = {
                                    showMenu = false
                                    onClick()
                                },
                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isInPlaylistView) stringResource(R.string.menu_remove_from_playlist) else stringResource(R.string.menu_add_to_playlist)) },
                                onClick = { 
                                    showMenu = false
                                    onPlaylistClick() 
                                },
                                leadingIcon = { 
                                    Icon(
                                        if (isInPlaylistView) Icons.Default.PlaylistRemove else Icons.AutoMirrored.Filled.PlaylistAdd, 
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    ) 
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_rename)) },
                                onClick = { 
                                    showMenu = false
                                    showRenameDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_share)) },
                                onClick = { 
                                    showMenu = false
                                    MediaUtils.shareMedia(context, listOf(video.uri), "video/*")
                                },
                                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text("Ocultar") },
                                onClick = {
                                    showMenu = false
                                    com.mohamedaminelouati.oplayer.data.HiddenMediaStore.toggle(
                                        context,
                                        video.uri.toString(),
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text("Mover a papelera") },
                                onClick = {
                                    showMenu = false
                                    com.mohamedaminelouati.oplayer.data.TrashStore.moveToTrash(
                                        context,
                                        video.uri.toString(),
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_information)) },
                                onClick = { 
                                    showMenu = false
                                    coroutineScope.launch {
                                        detailedInfo = com.mohamedaminelouati.oplayer.util.extractDetailedMediaInfo(
                                            context = context,
                                            uri = video.uri,
                                            fileName = video.name,
                                            path = video.path,
                                            sizeBytes = video.size,
                                            durationMs = video.duration
                                        )
                                        showInfoDialog = true
                                    }
                                },
                                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isLocked) stringResource(R.string.action_unlock_media) else stringResource(R.string.action_lock_media)) },
                                onClick = {
                                    showMenu = false
                                    onToggleLock()
                                },
                                leadingIcon = { Icon(if (isLocked) Icons.Default.LockOpen else Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_from_device)) },
                                onClick = { 
                                    showMenu = false
                                    onDeleteClick() 
                                },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

/**
 * Calidad aproximada del archivo: kbps calculados con tamano y duracion + extension.
 * MediaStore no guarda el bitrate, asi que se estima para mostrarlo en la fila.
 */
private fun audioQualityLabel(audio: AudioModel): String? {
    val extension = audio.name.substringAfterLast('.', "").uppercase().takeIf { it.isNotBlank() }
    val kbps = if (audio.duration > 0 && audio.size > 0) {
        ((audio.size * 8) / (audio.duration / 1000).coerceAtLeast(1) / 1000).toInt()
    } else {
        0
    }
    return when {
        kbps > 0 && extension != null -> "$kbps kbps $extension"
        extension != null -> extension
        else -> null
    }
}

/** Origen de la pista segun la ruta; el color coral lo pone la fila. */
private fun audioSourceLabel(audio: AudioModel): String {
    val path = audio.path
    return when {
        path.contains("YT Music", ignoreCase = true) -> "YT Music"
        path.contains("YouTube", ignoreCase = true) -> "YouTube"
        path.contains("VaultTube", ignoreCase = true) -> "VaultTube"
        else -> "Local"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioListItem(
    audio: AudioModel,
    isFavorite: Boolean = false,
    isDownloaded: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onPlayNext: (() -> Unit)? = null,
    onAddToQueue: (() -> Unit)? = null,
    coverUrl: String? = null,
    isPlaying: Boolean = false,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    onRename: (String) -> Unit = {},
    isInPlaylistView: Boolean = false,
    isLocked: Boolean = false,
    onToggleLock: () -> Unit = {},
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var detailedInfo by remember { mutableStateOf<com.mohamedaminelouati.oplayer.util.DetailedMediaInfo?>(null) }

    if (showInfoDialog && detailedInfo != null) {
        MediaInfoDialog(
            info = detailedInfo!!,
            onDismiss = { showInfoDialog = false }
        )
    }

    if (showRenameDialog) {
        MediaRenameDialog(
            currentName = audio.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { onRename(it) }
        )
    }

    val albumArtUri = remember(audio) {
        MediaUtils.albumArtUri(audio.albumId)
    }

    // SOL-2026-12-12-022: fila plana como la referencia, sin tarjeta ni sombra.
    SwipeableMediaRow(
        onSwipeLeft = if (!isSelectionMode) onAddToQueue else null,
        onSwipeRight = if (!isSelectionMode) onPlayNext else null,
        leftLabel = stringResource(R.string.menu_add_to_queue),
        rightLabel = stringResource(R.string.action_play_next),
        modifier = Modifier.fillMaxWidth(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
                    isPlaying -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    else -> Color.Transparent
                },
            )
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) onToggleSelect() else onClick()
                },
                onLongClick = onToggleSelect
            ),
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                )

                val context = LocalContext.current
                val imageRequest = remember(albumArtUri, coverUrl) {
                    ImageRequest.Builder(context)
                        .data(coverUrl ?: albumArtUri)
                        .build()
                }
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        PlayingVisualizer()
                    }
                }

                if (isLocked) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = formatDuration(audio.duration),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        fontWeight = FontWeight.Bold
                    )
                }

            }
            
            val truncation = LocalTextTruncationMode.current
            val savePositionOnQuit = LocalSavePositionOnQuit.current
            val playbackProgress = if (savePositionOnQuit) LocalPlaybackProgress.current[audio.uri.toString()] ?: 0f else 0f
            Column(modifier = Modifier.padding(start = 10.dp, end = 4.dp).weight(1f)) {
                MarqueeText(
                    text = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(audio.name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )
                // SOL-2026-12-12-022: titulo + artista, duracion, calidad y origen.
                val metaLine = buildList {
                    add(com.mohamedaminelouati.oplayer.util.MediaUtils.formatDuration(audio.duration))
                    audioQualityLabel(audio)?.let { add(it) }
                }.joinToString(" • ")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (audio.artist.isNotBlank()) {
                        Text(
                            text = audio.artist,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = " • ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                    Text(
                        text = audioSourceLabel(audio),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                if (playbackProgress > 0f) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { playbackProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSelectionMode) {
                    IconButton(onClick = onToggleSelect) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    if (isPlaying) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = "Reproduciendo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    if (isDownloaded) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Descargada",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(16.dp),
                        )
                    }
                    // En la referencia el corazon solo se ve cuando la pista ya es favorita.
                    if (isFavorite && onToggleFavorite != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Favorito",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.action_more),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_play)) },
                            onClick = {
                                showMenu = false
                                onClick()
                            },
                            leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        if (onPlayNext != null) {
                            DropdownMenuItem(
                                text = { Text("Reproducir a continuación") },
                                onClick = {
                                    showMenu = false
                                    onPlayNext()
                                },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                        }
                        if (onAddToQueue != null) {
                            DropdownMenuItem(
                                text = { Text("Añadir a la cola") },
                                onClick = {
                                    showMenu = false
                                    onAddToQueue()
                                },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                        }
                        if (onToggleFavorite != null) {
                            DropdownMenuItem(
                                text = { Text(if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos") },
                                onClick = {
                                    showMenu = false
                                    onToggleFavorite()
                                },
                                leadingIcon = {
                                    Icon(
                                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(if (isInPlaylistView) stringResource(R.string.menu_remove_from_playlist) else stringResource(R.string.menu_add_to_playlist)) },
                            onClick = {
                                showMenu = false
                                onPlaylistClick()
                            },
                            leadingIcon = { Icon(if (isInPlaylistView) Icons.Default.PlaylistRemove else Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_rename)) },
                            onClick = {
                                showMenu = false
                                showRenameDialog = true
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_share)) },
                            onClick = {
                                showMenu = false
                                MediaUtils.shareMedia(context, listOf(audio.uri), "audio/*")
                            },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text("Ocultar") },
                            onClick = {
                                showMenu = false
                                com.mohamedaminelouati.oplayer.data.HiddenMediaStore.toggle(
                                    context,
                                    audio.uri.toString(),
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text("Mover a papelera") },
                            onClick = {
                                showMenu = false
                                com.mohamedaminelouati.oplayer.data.TrashStore.moveToTrash(
                                    context,
                                    audio.uri.toString(),
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_information)) },
                            onClick = {
                                showMenu = false
                                coroutineScope.launch {
                                    detailedInfo = com.mohamedaminelouati.oplayer.util.extractDetailedMediaInfo(
                                        context = context,
                                        uri = audio.uri,
                                        fileName = audio.name,
                                        path = audio.path,
                                        sizeBytes = audio.size,
                                        durationMs = audio.duration
                                    )
                                    showInfoDialog = true
                                }
                            },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text(if (isLocked) stringResource(R.string.action_unlock_media) else stringResource(R.string.action_lock_media)) },
                            onClick = {
                                showMenu = false
                                onToggleLock()
                            },
                            leadingIcon = { Icon(if (isLocked) Icons.Default.LockOpen else Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_from_device)) },
                            onClick = {
                                showMenu = false
                                onDeleteClick()
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                    }
                }
                }
            }
        }
    }
    }
}
