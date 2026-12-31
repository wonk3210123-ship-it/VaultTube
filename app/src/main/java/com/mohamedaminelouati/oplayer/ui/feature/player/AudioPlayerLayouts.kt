package com.mohamedaminelouati.oplayer.ui.feature.player

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.session.MediaController
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerAudioHeader
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkin
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinActions
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinBody
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinState
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.accentColor
import com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.util.MediaUtils.formatDuration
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
    onDeleteRequested: () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(R.string.now_playing), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
            }
        },
        actions = {
            Row(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .clip(SpotyRipTokens.PillShape)
                    .background(Color.White.copy(alpha = 0.10f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onEqualizer, modifier = Modifier.size(38.dp)) {
                    Icon(
                        Icons.Default.GraphicEq,
                        contentDescription = stringResource(R.string.equalizer),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onAddToPlaylist, modifier = Modifier.size(38.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = stringResource(R.string.menu_add_to_playlist),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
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

/**
 * Contenido del reproductor.
 *
 * Desde SOL-2026-12-12-020 el cuerpo lo pinta [PlayerSkinBody]: las tres pieles
 * comparten este mismo estado y estas mismas acciones, y solo cambia la jerarquia
 * visual. `controlsStyle` (clasico/compacto) sigue existiendo para no romper a los
 * llamadores antiguos, pero la piel es la que manda.
 */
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
    albumArtUri: Uri?,
    onSeekPreview: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onCyclePlaybackMode: () -> Unit,
    controlsStyle: ControlsStyle = ControlsStyle.CLASSIC,
    skin: PlayerSkin = PlayerSkin.DEFAULT,
    waveform: List<Float> = emptyList(),
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onOpenAddToPlaylist: () -> Unit = onOpenQueue,
    onOpenSleepTimer: () -> Unit = {},
    onOpenMore: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenLyrics: () -> Unit = {},
    onToggleShuffle: (() -> Unit)? = null,
    onCycleRepeat: (() -> Unit)? = null,
    onSeekTo: ((Long) -> Unit)? = null,
    videoMode: Boolean = false,
    videoAvailable: Boolean = false,
    onVideoModeChange: (Boolean) -> Unit = {},
    onRewindClick: () -> Unit = {},
    onForwardClick: () -> Unit = {},
    onPlayPauseCenterClick: () -> Unit = {},
    onRetryController: () -> Unit = {},
    onExitWithoutController: () -> Unit = {},
    videoContent: @Composable (Modifier) -> Unit = {},
    onShare: () -> Unit = {},
    onOpenCast: () -> Unit = {},
    seekBarStyle: String = "line",
    bufferedFraction: Float = 0f,
    onSectionSelected: (com.mohamedaminelouati.oplayer.ui.navigation.AppSection) -> Unit = {},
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
        return
    }

    val player = controller
    val title = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(
        currentAudio?.name,
        stringResource(R.string.unknown_title),
    )
    val artist = com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(currentAudio?.artist, "")
    val album = com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(currentAudio?.album, "")
    val subtitle = listOf(artist, album).filter { it.isNotBlank() }.joinToString(" • ")
    val badge = currentAudio?.name
        ?.substringAfterLast('.', "")
        ?.uppercase()
        ?.takeIf { it.isNotEmpty() }
    val accent = skin.accentColor
    val artworkPalette = if (com.mohamedaminelouati.oplayer.ui.theme.LocalArtworkColorsEnabled.current) {
        ArtworkColors.rememberArtworkPalette(albumArtUri?.toString())
    } else null
    val paletteAccent = artworkPalette?.first ?: accent
    val paletteAccentSecondary = artworkPalette?.second ?: paletteAccent
    val shownPosition = if (pendingSeekPosition >= 0) pendingSeekPosition else currentPosition

    val state = PlayerSkinState(
        title = title,
        subtitle = subtitle,
        badge = badge,
        artwork = albumArtUri,
        isPlaying = isPlaying,
        hasPrevious = hasPrevious,
        hasNext = hasNext,
        positionMs = shownPosition,
        durationMs = duration,
        isShuffle = isShuffle,
        repeatMode = repeatMode,
        isFavorite = isFavorite,
        showFavorite = true,
        waveform = waveform,
        isVideoMode = videoMode,
        videoAvailable = videoAvailable,
        accent = paletteAccent,
        accentSecondary = paletteAccentSecondary,
        seekBarStyle = seekBarStyle,
        bufferedFraction = bufferedFraction,
        showModePill = false,
    )
    val actions = PlayerSkinActions(
        onPlayPause = onPlayPauseClick,
        onPrevious = {
            if (player.currentPosition > 3_000L) player.seekTo(0L)
            else if (player.mediaItemCount > 1) player.seekToPreviousMediaItem()
            else player.seekToPrevious()
        },
        onNext = {
            if (player.mediaItemCount > 1) player.seekToNextMediaItem() else player.seekToNext()
        },
        onSeek = { target ->
            if (onSeekTo != null) {
                onSeekTo(target)
            } else {
                onSeekPreview(if (duration > 0) target.toFloat() / duration.toFloat() else 0f)
                onSeekFinished()
            }
        },
        onToggleShuffle = onToggleShuffle ?: onCyclePlaybackMode,
        onCycleRepeat = onCycleRepeat ?: onCyclePlaybackMode,
        onOpenQueue = onOpenQueue,
        onOpenAddToPlaylist = onOpenAddToPlaylist,
        onToggleFavorite = onToggleFavorite,
        onOpenEqualizer = onOpenEqualizer,
        onOpenLyrics = onOpenLyrics,
        onOpenSleepTimer = onOpenSleepTimer,
        onOpenMore = onOpenMore,
        onModeChange = onVideoModeChange,
        onRewind = onRewindClick,
        onForward = onForwardClick,
        onPlayPauseCenter = onPlayPauseCenterClick,
        onShare = onShare,
        onOpenCast = onOpenCast,
    )

    // A3 (SOL-044): mismo reproductor compartido estilo Metrolist; en musica el apartado
    // de la barra inferior es el de Reproductor.
    MetrolistPlayer(
        skin = skin,
        state = state,
        actions = actions,
        section = com.mohamedaminelouati.oplayer.ui.navigation.AppSection.PLAYER,
        onSectionSelected = onSectionSelected,
        modifier = Modifier.padding(padding),
        videoContent = videoContent,
        header = { PlayerAudioHeader(state = state, actions = actions, accent = paletteAccent) },
        showSectionBar = false,
    )
}
