package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.animation.core.animateFloat
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import kotlinx.coroutines.delay

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MusicNowPlayingScreen(
    playbackConnection: PlaybackConnection,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller by playbackConnection.mediaController.collectAsStateWithLifecycle()
    val currentItem by playbackConnection.currentMediaItem.collectAsStateWithLifecycle()
    val isPlaying by playbackConnection.isPlaying.collectAsStateWithLifecycle()
    var powerSave by remember { mutableStateOf(false) }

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
    val artworkColors = if (com.mohamedaminelouati.oplayer.ui.theme.LocalArtworkColorsEnabled.current) {
        com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors.rememberArtworkColors(artwork?.toString())
    } else null
    val tintPrimary = artworkColors?.first ?: MaterialTheme.colorScheme.primary
    val tintSecondary = artworkColors?.second ?: MaterialTheme.colorScheme.secondary
    val animatedTint by androidx.compose.animation.animateColorAsState(
        targetValue = tintPrimary,
        animationSpec = androidx.compose.animation.core.tween(700),
        label = "artTint",
    )
    val beat = rememberBeatPulse(isPlaying)
    val vinylTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "vinyl")
    val vinylRotation by vinylTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 12000,
                easing = androidx.compose.animation.core.LinearEasing,
            ),
        ),
        label = "vinylRotation",
    )
    val overrides by com.mohamedaminelouati.oplayer.data.MetadataOverridesStore.overrides
        .collectAsStateWithLifecycle()
    val currentUri = currentItem?.localConfiguration?.uri?.toString()
    val metadataOverride = currentUri?.let { overrides[it] }
    val title = metadataOverride?.title?.takeIf { it.isNotBlank() }
        ?: com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(
            currentItem?.mediaMetadata?.title?.toString(),
            "Reproduciendo",
        )
    val artist = metadataOverride?.artist?.takeIf { it.isNotBlank() }
        ?: currentItem?.mediaMetadata?.artist?.toString().orEmpty()
    val album = metadataOverride?.album?.takeIf { it.isNotBlank() }
        ?: currentItem?.mediaMetadata?.albumTitle?.toString().orEmpty()

    val localContext = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(localContext) }
    val seekBarStyle by prefs.seekBarStyle.collectAsStateWithLifecycle(initialValue = "line")
    val audioViewModel: com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel =
        androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
    val controlsStyleRaw by audioViewModel.controlsStyle.collectAsStateWithLifecycle(initialValue = "classic")
    val controlsStyle = if (controlsStyleRaw == "compact") ControlsStyle.COMPACT else ControlsStyle.CLASSIC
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
    var showSpeedDialog by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    var volumeVisible by remember { mutableStateOf(false) }
    var volumeFraction by remember { mutableFloatStateOf(0f) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var queueRefresh by remember { mutableIntStateOf(0) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showMetadataDialog by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editArtist by remember { mutableStateOf("") }
    var editAlbum by remember { mutableStateOf("") }

    val toggleFavorite: () -> Unit = {
        val favoriteUri = currentItem?.localConfiguration?.uri?.toString()
        if (favoriteUri != null) {
            val next = !isFavorite
            isFavorite = next
            audioViewModel.toggleFavorite(
                mediaUri = favoriteUri,
                title = title,
                artist = artist.ifBlank { null },
                artworkUri = artwork?.toString(),
                isVideo = false,
            )
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val powerManager = localContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        while (true) {
            powerSave = powerManager.isPowerSaveMode
            delay(2000)
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        val resolver = localContext.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                val audioManager = localContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                volumeFraction = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
                volumeVisible = true
            }
        }
        resolver.registerContentObserver(Settings.System.CONTENT_URI, true, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    androidx.compose.runtime.LaunchedEffect(volumeVisible) {
        if (volumeVisible) {
            delay(1500)
            volumeVisible = false
        }
    }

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
            beat = if (powerSave) 0f else beat,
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
                    IconButton(onClick = { showMoreSheet = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                    }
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
                        if (artworkShape == "vinyl" && isPlaying) rotationZ = vinylRotation
                    }
                    .pointerInput(controller) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumulator = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumulator += dragAmount
                            },
                            onDragEnd = {
                                if (dragAccumulator > 120f) {
                                    controller?.seekToPreviousMediaItem()
                                } else if (dragAccumulator < -120f) {
                                    controller?.seekToNextMediaItem()
                                }
                                dragAccumulator = 0f
                            },
                        )
                    }
                    .combinedClickable(
                        onClick = {},
                        onDoubleClick = { toggleFavorite() },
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
                            onCheckedChange = { toggleFavorite() },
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

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(
                    onClick = { showSpeedDialog = true },
                    label = {
                        Text(
                            String.format(java.util.Locale.US, "%.2f×", playbackSpeed),
                        )
                    },
                )
                val nextTitle = controller?.let { player ->
                    val nextIndex = player.currentMediaItemIndex + 1
                    if (nextIndex < player.mediaItemCount) {
                        player.getMediaItemAt(nextIndex).mediaMetadata.title?.toString()
                    } else {
                        null
                    }
                }
                if (!nextTitle.isNullOrBlank()) {
                    Text(
                        text = "A continuación: $nextTitle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            androidx.compose.runtime.CompositionLocalProvider(LocalControlsStyle provides controlsStyle) {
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

        VerticalIndicator(
            value = volumeFraction,
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            visible = volumeVisible,
            text = (volumeFraction * 100).toInt().toString(),
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }

    if (showMetadataDialog) {
        AlertDialog(
            onDismissRequest = { showMetadataDialog = false },
            title = { Text("Editar metadatos") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Título") },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editArtist,
                        onValueChange = { editArtist = it },
                        label = { Text("Artista") },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAlbum,
                        onValueChange = { editAlbum = it },
                        label = { Text("Álbum") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = currentUri
                        if (uri != null) {
                            com.mohamedaminelouati.oplayer.data.MetadataOverridesStore.save(
                                localContext,
                                uri,
                                com.mohamedaminelouati.oplayer.data.MediaMetadataOverride(
                                    title = editTitle.trim(),
                                    artist = editArtist.trim(),
                                    album = editAlbum.trim(),
                                ),
                            )
                        }
                        showMetadataDialog = false
                    },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showMetadataDialog = false }) { Text("Cancelar") }
            },
        )
    }

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            currentSpeed = playbackSpeed,
            onDismiss = { showSpeedDialog = false },
            onConfirm = { newSpeed, _, _ ->
                playbackSpeed = newSpeed
                controller?.setPlaybackSpeed(newSpeed)
                showSpeedDialog = false
            },
        )
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (artist.isNotBlank()) {
                    Text(artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(12.dp))
                SheetAction("Cola de reproducción") {
                    showMoreSheet = false
                    showQueueSheet = true
                }
                SheetAction("Temporizador de sueño") {
                    showMoreSheet = false
                    showSleepDialog = true
                }
                SheetAction("Editar metadatos") {
                    showMoreSheet = false
                    editTitle = title
                    editArtist = artist
                    editAlbum = album
                    showMetadataDialog = true
                }
                SheetAction("Compartir") {
                    showMoreSheet = false
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$title · $artist")
                    }
                    send.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    localContext.startActivity(Intent.createChooser(send, "Compartir"))
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }, sheetState = sheetState) {
            queueRefresh
            val count = controller?.mediaItemCount ?: 0
            val currentIndex = controller?.currentMediaItemIndex ?: 0
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                item {
                    Text(
                        "Cola de reproducción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                items(count) { index ->
                    val item = controller?.getMediaItemAt(index)
                    val isCurrent = index == currentIndex
                    val removeItem: () -> Unit = {
                        if (index in 0 until (controller?.mediaItemCount ?: 0)) {
                            controller?.removeMediaItem(index)
                            queueRefresh++
                        }
                    }
                    com.mohamedaminelouati.oplayer.ui.feature.library.components.SwipeableMediaRow(
                        onSwipeLeft = removeItem,
                        onSwipeRight = removeItem,
                        leftLabel = "Quitar de la cola",
                        rightLabel = "Quitar de la cola",
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = item?.mediaMetadata?.title?.toString() ?: "Pista ${index + 1}",
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller?.seekTo(index, 0L)
                                    showQueueSheet = false
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }

    if (showSleepDialog) {
        SleepTimerDialog(
            currentMinutes = 0,
            stopAfterCurrent = false,
            onDismiss = { showSleepDialog = false },
            onConfirm = { minutes ->
                audioViewModel.setSleepTimer(minutes)
                showSleepDialog = false
            },
            onStopAfterCurrentToggle = { enabled -> audioViewModel.setStopAfterCurrent(enabled) },
        )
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
private fun SheetAction(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    )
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

