package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.mohamedaminelouati.oplayer.util.MediaUtils.formatDuration
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.ui.common.WaveformVisualizer
import com.mohamedaminelouati.oplayer.ui.common.MarqueeText
import android.net.Uri
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.ui.graphics.graphicsLayer
import androidx.media3.session.MediaController
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.mohamedaminelouati.oplayer.ui.theme.LocalTextTruncationMode
import com.mohamedaminelouati.oplayer.ui.theme.maxLines
import com.mohamedaminelouati.oplayer.ui.theme.overflow
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerTopBar(
    onBack: () -> Unit,
    showMoreOptions: Boolean,
    onMoreOptionsChange: (Boolean) -> Unit,
    stopAfterCurrent: Boolean,
    sleepTimerActive: Boolean,
    sleepTimerTimeLeft: Long,
    playbackSpeed: Float,
    onShowQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onSleepTimer: () -> Unit,
    onPlaybackSpeed: () -> Unit,
    onEqualizer: () -> Unit,
    onBookmarks: () -> Unit = {},
    onAbLoop: () -> Unit = {},
    onLyrics: () -> Unit = {},
    onInfo: () -> Unit,
    onDeleteRequested: () -> Unit
) {
    TopAppBar(
        title = { Text(stringResource(R.string.now_playing), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
            }
        },
        actions = {
            IconButton(onClick = { onShowQueue() }) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = stringResource(R.string.queue), tint = Color.White)
            }
            IconButton(onClick = { onMoreOptionsChange(true) }) {
                Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.action_more), tint = Color.White)
            }
            DropdownMenu(
                expanded = showMoreOptions,
                onDismissRequest = { onMoreOptionsChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_add_to_playlist)) },
                    onClick = {
                        onMoreOptionsChange(false)
                        onAddToPlaylist()
                    },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = {
                        val text = if (stopAfterCurrent) stringResource(R.string.sleep_timer_end_of_track)
                                  else if (sleepTimerActive) stringResource(R.string.sleep_timer_format, formatDuration(sleepTimerTimeLeft))
                                  else stringResource(R.string.sleep_timer)
                        Text(text)
                    },
                    onClick = {
                        onMoreOptionsChange(false)
                        onSleepTimer()
                    },
                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.playback_speed_format, String.format(java.util.Locale.US, "%.2f", playbackSpeed))) },
                    onClick = {
                        onMoreOptionsChange(false)
                        onPlaybackSpeed()
                    },
                    leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.equalizer)) },
                    onClick = {
                        onMoreOptionsChange(false)
                        onEqualizer()
                    },
                    leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text("Marcadores") },
                    onClick = {
                        onMoreOptionsChange(false)
                        onBookmarks()
                    },
                    leadingIcon = { Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text("Bucle A-B") },
                    onClick = {
                        onMoreOptionsChange(false)
                        onAbLoop()
                    },
                    leadingIcon = { Icon(Icons.Default.RepeatOne, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text("Letras") },
                    onClick = {
                        onMoreOptionsChange(false)
                        onLyrics()
                    },
                    leadingIcon = { Icon(Icons.Default.Lyrics, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_information)) },
                    onClick = {
                        onMoreOptionsChange(false)
                        onInfo()
                    },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.delete_from_device)) },
                    onClick = {
                        onMoreOptionsChange(false)
                        onDeleteRequested()
                    },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@Composable
fun AudioPlayerContent(
    padding: PaddingValues,
    controller: MediaController?,
    currentAudio: AudioModel?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    pendingSeekPosition: Long,
    repeatMode: PlayerRepeatMode,
    isShuffle: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    artScale: Float,
    albumArtUri: Uri?,
    onSeekPreview: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onCyclePlaybackMode: () -> Unit,
    activeCenterAction: CenterActionType = CenterActionType.NONE,
    playPausePulse: Int = 0,
    seekBackwardPulse: Int = 0,
    seekForwardPulse: Int = 0,
    consumedSeekBackwardPulse: Int = 0,
    consumedSeekForwardPulse: Int = 0,
    onConsumeSeekBackward: (Int) -> Unit = {},
    onConsumeSeekForward: (Int) -> Unit = {},
    lastSeekAmountSeconds: Int = 10,
    onRewindClick: () -> Unit = {},
    onForwardClick: () -> Unit = {},
    onPlayPauseCenterClick: () -> Unit = {},
    controlsTimeout: Int = 3,
    gestureTapControlsEnabled: Boolean = true,
    onOpenQueue: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenLyrics: () -> Unit = {},
    onRetryController: () -> Unit = {},
    onExitWithoutController: () -> Unit = {}
) {
    if (controller == null) {
        var slowStart by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(8_000)
            slowStart = true
        }
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (!slowStart) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp),
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.playback_error),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onRetryController) {
                        Text(stringResource(R.string.action_retry))
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onExitWithoutController) {
                        Text(stringResource(R.string.action_back), color = Color.White.copy(alpha = 0.7f))
                    }
                }
            }
        }
    } else {
        val player = controller
        val configuration = androidx.compose.ui.platform.LocalConfiguration.current
        val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

        var isCenterControlsVisible by remember { mutableStateOf(false) }
        var lastInteractionTime by remember { mutableLongStateOf(0L) }

        LaunchedEffect(lastInteractionTime, isCenterControlsVisible) {
            if (isCenterControlsVisible && controlsTimeout > 0) {
                delay(controlsTimeout * 1000L)
                isCenterControlsVisible = false
            }
        }

        val mediaInfo: @Composable () -> Unit = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MarqueeText(
                    text = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(
                        currentAudio?.name,
                        stringResource(R.string.unknown_title),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                val artist = com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(
                    currentAudio?.artist,
                    "",
                )
                if (artist.isNotBlank()) {
                    Text(
                        text = artist,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }

        val visualizer: @Composable () -> Unit = {
            if (isLandscape) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (gestureTapControlsEnabled) {
                                        isCenterControlsVisible = !isCenterControlsVisible
                                        lastInteractionTime = System.currentTimeMillis()
                                    }
                                },
                                onDoubleTap = { offset ->
                                    if (offset.x < size.width * 0.35f) {
                                        onRewindClick()
                                    } else if (offset.x > size.width * 0.65f) {
                                        onForwardClick()
                                    } else {
                                        onPlayPauseCenterClick()
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    WaveformVisualizer(
                        isPlaying = isPlaying,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    CenterPlaybackControlsRow(
                        isPlaying = isPlaying,
                        activeCenterAction = activeCenterAction,
                        isCenterControlsVisible = isCenterControlsVisible,
                        playPausePulse = playPausePulse,
                        seekBackwardPulse = seekBackwardPulse,
                        seekForwardPulse = seekForwardPulse,
                        consumedSeekBackwardPulse = consumedSeekBackwardPulse,
                        consumedSeekForwardPulse = consumedSeekForwardPulse,
                        onConsumeSeekBackward = onConsumeSeekBackward,
                        onConsumeSeekForward = onConsumeSeekForward,
                        lastSeekAmountSeconds = lastSeekAmountSeconds,
                        onRewindClick = {
                            onRewindClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        onForwardClick = {
                            onForwardClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        onPlayPauseClick = {
                            onPlayPauseCenterClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        modifier = Modifier.align(Alignment.Center),
                        spacing = 56.dp
                    )
                }
            } else {
                WaveformVisualizer(
                    isPlaying = isPlaying,
                    modifier = Modifier.padding(vertical = 24.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        val seekBar: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxWidth()) {
                @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
                androidx.compose.material3.Slider(
                    value = if (duration > 0) {
                        val pos = if (pendingSeekPosition >= 0) pendingSeekPosition else currentPosition
                        pos.toFloat() / duration.toFloat()
                    } else 0f,
                    onValueChange = onSeekPreview,
                    onValueChangeFinished = onSeekFinished,
                    valueRange = 0f..1f,
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color.White, CircleShape)
                        )
                    },
                    track = { sliderState ->
                        androidx.compose.material3.SliderDefaults.Track(
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                            ),
                            sliderState = sliderState,
                            modifier = Modifier.height(6.dp)
                        )
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDuration(currentPosition),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = formatDuration(duration),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }

        val controls: @Composable () -> Unit = {
            MusicPlayerControls(
                isPlaying = isPlaying,
                hasPrevious = hasPrevious,
                hasNext = hasNext,
                onPlayPauseClick = onPlayPauseClick,
                onPreviousClick = { player.seekToPrevious() },
                onNextClick = { player.seekToNext() },
                playbackMode = PlaybackMode.of(isShuffle, repeatMode),
                onCyclePlaybackMode = onCyclePlaybackMode,
                modifier = Modifier.padding(bottom = if (isLandscape) 8.dp else 32.dp),
            )
        }

        val secondaryActions: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onOpenEqualizer) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = stringResource(R.string.equalizer),
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(16.dp))
                androidx.compose.material3.Surface(
                    onClick = onOpenLyrics,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "Letras",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                    )
                }
                Spacer(Modifier.width(16.dp))
                IconButton(onClick = onOpenQueue) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = stringResource(R.string.queue),
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        if (isLandscape) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 48.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                mediaInfo()
                visualizer()
                seekBar()
                controls()
                secondaryActions()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f)
                        .shadow(28.dp, RoundedCornerShape(32.dp))
                        .graphicsLayer {
                            scaleX = artScale
                            scaleY = artScale
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (gestureTapControlsEnabled) {
                                        isCenterControlsVisible = !isCenterControlsVisible
                                        lastInteractionTime = System.currentTimeMillis()
                                    }
                                },
                                onDoubleTap = { offset ->
                                    if (offset.x < size.width * 0.35f) {
                                        onRewindClick()
                                    } else if (offset.x > size.width * 0.65f) {
                                        onForwardClick()
                                    } else {
                                        onPlayPauseCenterClick()
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = albumArtUri,
                        contentDescription = stringResource(R.string.album_art),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = rememberVectorPainter(Icons.Default.MusicNote),
                        fallback = rememberVectorPainter(Icons.Default.MusicNote)
                    )
                    CenterPlaybackControlsRow(
                        isPlaying = isPlaying,
                        activeCenterAction = activeCenterAction,
                        isCenterControlsVisible = isCenterControlsVisible,
                        playPausePulse = playPausePulse,
                        seekBackwardPulse = seekBackwardPulse,
                        seekForwardPulse = seekForwardPulse,
                        consumedSeekBackwardPulse = consumedSeekBackwardPulse,
                        consumedSeekForwardPulse = consumedSeekForwardPulse,
                        onConsumeSeekBackward = onConsumeSeekBackward,
                        onConsumeSeekForward = onConsumeSeekForward,
                        lastSeekAmountSeconds = lastSeekAmountSeconds,
                        onRewindClick = {
                            onRewindClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        onForwardClick = {
                            onForwardClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        onPlayPauseClick = {
                            onPlayPauseCenterClick()
                            lastInteractionTime = System.currentTimeMillis()
                        },
                        modifier = Modifier.align(Alignment.Center),
                        spacing = 24.dp
                    )
                }
                mediaInfo()
                visualizer()
                seekBar()
                controls()
                secondaryActions()
            }
        }
    }
}
