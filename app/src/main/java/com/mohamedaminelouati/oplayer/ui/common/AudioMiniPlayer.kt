package com.mohamedaminelouati.oplayer.ui.common

import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.mohamedaminelouati.oplayer.util.MediaUtils
import kotlinx.coroutines.delay

private val AUDIO_MINI_HEIGHT = 48.dp
private val AUDIO_MINI_CORNER = 16.dp
private val AUDIO_MINI_ARTWORK = 40.dp

@Composable
fun AudioMiniPlayer(
    mediaItem: MediaItem,
    isPlaying: Boolean,
    mediaController: MediaController?,
    onBarClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var hasNext by remember { mutableStateOf(mediaController?.hasNextMediaItem() ?: false) }
    var hasPrevious by remember { mutableStateOf(mediaController?.hasPreviousMediaItem() ?: false) }
    var shuffleEnabled by remember { mutableStateOf(mediaController?.shuffleModeEnabled ?: false) }
    var showRemaining by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying, mediaItem, mediaController) {
        val player = mediaController ?: return@LaunchedEffect
        hasNext = player.hasNextMediaItem()
        hasPrevious = player.hasPreviousMediaItem()
        while (isPlaying) {
            position = player.currentPosition
            duration = player.duration.coerceAtLeast(0L)
            delay(500)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "artworkPulse")
    val artworkScale by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
    } else {
        remember { mutableFloatStateOf(1.0f) }
    }

    val reduceMotion = rememberReduceMotion()
    // A2 (SOL-044): giro continuo de la ilustración mientras suena.
    val artworkRotation by if (isPlaying && !reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "artworkRotation",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val metadata = mediaItem.mediaMetadata

    // VT-266: rebote corto de la caratula al cambiar de pista.
    var bounce by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(mediaItem.mediaId) {
        if (reduceMotion) return@LaunchedEffect
        animate(
            initialValue = 0.86f,
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        ) { value, _ -> bounce = value }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(AUDIO_MINI_HEIGHT)
            .shadow(
                elevation = 0.dp,
                shape = RoundedCornerShape(topStart = AUDIO_MINI_CORNER, topEnd = AUDIO_MINI_CORNER)
            )
            .clip(RoundedCornerShape(topStart = AUDIO_MINI_CORNER, topEnd = AUDIO_MINI_CORNER))
            .clickable { onBarClick() }
            .pointerInput(Unit) {
                var totalDragX = 0f
                var totalDragY = 0f
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y
                    },
                    onDragEnd = {
                        if (totalDragY < -80f) {
                            onBarClick()
                        } else if (totalDragX > 120f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            mediaController?.seekToPrevious()
                        } else if (totalDragX < -120f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            mediaController?.seekToNext()
                        }
                        totalDragX = 0f
                        totalDragY = 0f
                    },
                    onDragCancel = {
                        totalDragX = 0f
                        totalDragY = 0f
                    }
                )
            },
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
        shape = RoundedCornerShape(topStart = AUDIO_MINI_CORNER, topEnd = AUDIO_MINI_CORNER),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (duration > 0) {
                LinearProgressIndicator(
                    progress = { (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent,
                    strokeCap = StrokeCap.Round
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // A2 (SOL-044): mini reproductor «expresivo» estilo Metrolist — anillo de
                // progreso alrededor de la ilustración, giro al reproducir y tap = play/pausa.
                Box(
                    modifier = Modifier.size(AUDIO_MINI_ARTWORK + 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        progress = { if (duration > 0) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                        strokeWidth = 2.dp,
                        strokeCap = StrokeCap.Round,
                    )
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = artworkRotation
                                scaleX = bounce
                                scaleY = bounce
                            }
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isPlaying) mediaController?.pause() else mediaController?.play()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val isVideo = remember(mediaItem) { MediaUtils.isVideoMediaItem(mediaItem) }
                        if (isVideo) {
                            val imageRequest = ImageRequest.Builder(LocalContext.current)
                                .data(mediaItem.localConfiguration?.uri ?: Uri.EMPTY)
                                .videoFrameMillis(VIDEO_THUMB_FRAME_MS)
                                .crossfade(true)
                                .build()
                            AsyncImage(
                                model = imageRequest,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = rememberVectorPainter(Icons.Default.Movie),
                                fallback = rememberVectorPainter(Icons.Default.Movie)
                            )
                        } else {
                            AsyncImage(
                                model = metadata.artworkUri ?: metadata.artworkData,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = rememberVectorPainter(Icons.Default.MusicNote),
                                fallback = rememberVectorPainter(Icons.Default.MusicNote)
                            )
                        }
                    }
                }

                val defaultTitle = stringResource(R.string.unknown_track)
                val mediaTitle = metadata.title?.toString()
                    ?: mediaItem.localConfiguration?.uri?.lastPathSegment
                    ?: defaultTitle
                val mediaArtist = com.mohamedaminelouati.oplayer.util.MetadataCleaner
                    .cleanArtist(metadata.artist?.toString(), "")

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    // VT-265: una linea con elipsis al final. Antes la marquesina dejaba
                    // el titulo a medio desplazar y parecia cortado por la izquierda.
                    MarqueeText(
                        text = mediaTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        behaviour = MarqueeBehaviour.ELLIPSIS_ONLY,
                    )
                    val timeText = MediaUtils.formatDuration(
                        if (showRemaining) (duration - position).coerceAtLeast(0L) else position,
                    )
                    Text(
                        text = if (mediaArtist.isNotBlank()) "$mediaArtist · $timeText" else timeText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { showRemaining = !showRemaining },
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mediaController?.let { player ->
                                val next = !player.shuffleModeEnabled
                                player.shuffleModeEnabled = next
                                shuffleEnabled = next
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = stringResource(R.string.action_shuffle),
                            modifier = Modifier.size(18.dp),
                            tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mediaController?.seekToPrevious()
                        },
                        modifier = Modifier.size(34.dp),
                        enabled = hasPrevious
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = stringResource(R.string.previous_track),
                            modifier = Modifier.size(20.dp),
                            tint = if (hasPrevious) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isPlaying) mediaController?.pause() else mediaController?.play()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) stringResource(R.string.state_paused) else stringResource(R.string.now_playing),
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mediaController?.seekToNext()
                        },
                        modifier = Modifier.size(34.dp),
                        enabled = hasNext
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = stringResource(R.string.next_track),
                            modifier = Modifier.size(20.dp),
                            tint = if (hasNext) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                    }

                    IconButton(
                        onClick = onCloseClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close_mini_player),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
