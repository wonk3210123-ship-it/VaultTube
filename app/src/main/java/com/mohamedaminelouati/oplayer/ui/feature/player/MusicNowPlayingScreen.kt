package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import kotlinx.coroutines.delay

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MusicNowPlayingScreen(
    playbackConnection: PlaybackConnection,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller by playbackConnection.mediaController.collectAsStateWithLifecycle()
    val currentItem by playbackConnection.currentMediaItem.collectAsStateWithLifecycle()
    val isPlaying by playbackConnection.isPlaying.collectAsStateWithLifecycle()

    var position by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(controller, currentItem) {
        while (true) {
            val c = controller
            if (c != null) {
                duration = c.duration.coerceAtLeast(0L).toFloat()
                position = c.currentPosition.coerceAtLeast(0L).toFloat()
            }
            delay(500)
        }
    }

    val artwork = currentItem?.mediaMetadata?.artworkUri
    val artworkColors = com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors
        .rememberArtworkColors(artwork?.toString())
    val tintPrimary = artworkColors?.first ?: MaterialTheme.colorScheme.primary
    val tintSecondary = artworkColors?.second ?: MaterialTheme.colorScheme.secondary
    val animatedTint by androidx.compose.animation.animateColorAsState(
        targetValue = tintPrimary,
        animationSpec = androidx.compose.animation.core.tween(700),
        label = "artTint",
    )
    val beat = rememberBeatPulse(isPlaying)
    val title = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(
        currentItem?.mediaMetadata?.title?.toString(),
        "Reproduciendo",
    )
    val artist = currentItem?.mediaMetadata?.artist?.toString().orEmpty()
    val album = currentItem?.mediaMetadata?.albumTitle?.toString().orEmpty()

    val localContext = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(localContext) }
    val seekBarStyle by prefs.seekBarStyle.collectAsStateWithLifecycle(initialValue = "line")
    val audioViewModel: com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel =
        androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
    val favoriteUris by audioViewModel.favoriteUris.collectAsStateWithLifecycle()
    val artworkShape by audioViewModel.artworkShape.collectAsStateWithLifecycle()
    var isFavorite by remember { mutableStateOf(false) }
    var waveform by remember { mutableStateOf<List<Float>>(emptyList()) }
    androidx.compose.runtime.LaunchedEffect(currentItem) {
        val local = currentItem?.localConfiguration?.uri?.toString()
        waveform = if (local != null) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                com.mohamedaminelouati.oplayer.util.WaveformGenerator.generate(localContext, local)
            }
        } else {
            emptyList()
        }
    }

    var appeared by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { appeared = true }
    var showCoverFlow by remember { mutableStateOf(false) }
    var focusMode by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        if (artwork != null) {
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(60.dp),
            )
        }
        com.mohamedaminelouati.oplayer.ui.common.MeshGradientBackground(
            primary = animatedTint,
            secondary = tintSecondary,
            beat = beat,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!focusMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                    Text(
                        "YouTube Music",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { focusMode = true }) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Modo Focus")
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { focusMode = false },
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    IconButton(onClick = { focusMode = false }) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Salir del modo Focus")
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            val coverScale by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (appeared) 1f else 0.82f,
                animationSpec = androidx.compose.animation.core.tween(420),
                label = "coverIn",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = coverScale
                        scaleY = coverScale
                        alpha = coverScale
                    }
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { showCoverFlow = true },
                    )
                    // VT-509: forma de caratula elegida en Ajustes.
                    .clip(
                        when (artworkShape) {
                            "square" -> androidx.compose.ui.graphics.RectangleShape
                            "circle" -> androidx.compose.foundation.shape.CircleShape
                            "vinyl" -> androidx.compose.foundation.shape.CircleShape
                            else -> RoundedCornerShape(24.dp)
                        }
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (artwork != null) {
                    AsyncImage(
                        model = artwork,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(96.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (focusMode) {
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.height(28.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    // VT-223: corazon de favorito en el reproductor.
                    val favoriteUri = currentItem?.localConfiguration?.uri?.toString()
                    if (favoriteUri != null) {
                        androidx.compose.runtime.LaunchedEffect(favoriteUri, favoriteUris) {
                            isFavorite = favoriteUris.contains(favoriteUri)
                        }
                        com.mohamedaminelouati.oplayer.ui.common.AnimatedHeart(
                            isFavorite = isFavorite,
                            onCheckedChange = {
                                isFavorite = it
                                audioViewModel.toggleFavorite(
                                    mediaUri = favoriteUri,
                                    title = title,
                                    artist = artist.ifBlank { null },
                                    artworkUri = artwork?.toString(),
                                    isVideo = false,
                                )
                            },
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                if (artist.isNotBlank()) {
                    Text(
                        artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (album.isNotBlank()) {
                    Text(
                        album,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            com.mohamedaminelouati.oplayer.ui.common.UnifiedSeekBar(
                positionMs = position.toLong(),
                durationMs = duration.toLong(),
                onSeek = { target ->
                    controller?.seekTo(target)
                    position = target.toFloat()
                },
                activeColor = animatedTint,
                waveform = waveform,
                style = seekBarStyle,
                seekBarStyle = com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle.fromKey(seekBarStyle),
                // VT-425: los efectos se congelan en pausa.
                animate = isPlaying,
            )

            Spacer(Modifier.height(12.dp))

            MusicPlayerControls(
                isPlaying = isPlaying,
                hasPrevious = (controller?.mediaItemCount ?: 0) > 1 ||
                    (controller?.hasPreviousMediaItem() ?: false),
                hasNext = (controller?.mediaItemCount ?: 0) > 1 ||
                    (controller?.hasNextMediaItem() ?: false),
                onPlayPauseClick = { if (isPlaying) controller?.pause() else controller?.play() },
                onPreviousClick = {
                    if ((controller?.mediaItemCount ?: 0) > 1) {
                        controller?.seekToPreviousMediaItem()
                    } else {
                        controller?.seekToPrevious()
                    }
                },
                onNextClick = {
                    if ((controller?.mediaItemCount ?: 0) > 1) {
                        controller?.seekToNextMediaItem()
                    } else {
                        controller?.seekToNext()
                    }
                },
                playbackMode = controller.currentPlaybackMode(),
                onCyclePlaybackMode = { controller?.cyclePlaybackMode() },
                activeColor = animatedTint,
                showNavigationBarPadding = true,
            )
        }
    }

    if (showCoverFlow) {
        CoverFlowDialog(
            items = listOf(
                CoverFlowItem(
                    title = title,
                    subtitle = artist,
                    artworkUrl = artwork?.toString(),
                ),
            ),
            startIndex = 0,
            onDismiss = { showCoverFlow = false },
            onSelect = { showCoverFlow = false },
        )
    }
}

@Composable
private fun rememberBeatPulse(isPlaying: Boolean): Float {
    if (!isPlaying) return 0f
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "beat")
    val value by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 620,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "beatPulse",
    )
    return value
}

private fun androidx.media3.common.Player?.currentPlaybackMode(): PlaybackMode {
    val shuffle = this?.shuffleModeEnabled == true
    val repeat = when (this?.repeatMode) {
        androidx.media3.common.Player.REPEAT_MODE_ONE -> com.mohamedaminelouati.oplayer.media.PlayerRepeatMode.ONE
        androidx.media3.common.Player.REPEAT_MODE_ALL -> com.mohamedaminelouati.oplayer.media.PlayerRepeatMode.ALL
        else -> com.mohamedaminelouati.oplayer.media.PlayerRepeatMode.OFF
    }
    return PlaybackMode.of(shuffle = shuffle, repeatMode = repeat)
}

private fun androidx.media3.common.Player.cyclePlaybackMode() {
    when (currentPlaybackMode().next()) {
        PlaybackMode.SHUFFLE -> {
            shuffleModeEnabled = true
            repeatMode = androidx.media3.common.Player.REPEAT_MODE_OFF
        }
        PlaybackMode.REPEAT_ALL -> {
            shuffleModeEnabled = false
            repeatMode = androidx.media3.common.Player.REPEAT_MODE_ALL
        }
        PlaybackMode.REPEAT_ONE -> {
            shuffleModeEnabled = false
            repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
        }
        PlaybackMode.OFF -> {
            shuffleModeEnabled = false
            repeatMode = androidx.media3.common.Player.REPEAT_MODE_OFF
        }
    }
}

