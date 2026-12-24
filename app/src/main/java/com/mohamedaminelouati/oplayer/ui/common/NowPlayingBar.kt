package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import com.mohamedaminelouati.oplayer.util.MediaUtils
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyDock

@Composable
fun NowPlayingBar(
    playbackConnection: PlaybackConnection,
    onAudioClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMediaItem by playbackConnection.currentMediaItem.collectAsStateWithLifecycle()
    val isPlaying by playbackConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaController by playbackConnection.mediaController.collectAsStateWithLifecycle()
    var hidden by rememberSaveable { mutableStateOf(false) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val isVideo = remember(currentMediaItem) {
        MediaUtils.isVideoMediaItem(currentMediaItem)
    }

    // Al cambiar de pista el mini reproductor vuelve a mostrarse: antes quedaba oculto
    // para siempre y dejaba su franja vacia (DEC-01).
    androidx.compose.runtime.LaunchedEffect(currentMediaItem?.mediaId) {
        hidden = false
    }

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = currentMediaItem != null && !hidden,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(currentMediaItem) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, delta ->
                                change.consume()
                                dragY += delta
                            },
                            onDragEnd = {
                                if (dragY > 70f) {
                                    hidden = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                dragY = 0f
                            },
                            onDragCancel = { dragY = 0f },
                        )
                    },
            ) {
                val item = currentMediaItem ?: return@Box
                val uriString = item.localConfiguration?.uri?.toString() ?: ""
                // A5/A3: en cola remota el título del ítem viene de RemoteNowPlaying.
                val remoteTitleOverride = if (item.mediaId.startsWith("vaulttube://youtube/")) {
                    com.mohamedaminelouati.oplayer.media.RemoteNowPlaying
                        .itemAt(mediaController?.currentMediaItemIndex ?: 0)?.title
                        ?.takeIf { it.isNotBlank() }
                } else null
                val onClick = if (isVideo) {
                    { if (uriString.isNotEmpty()) onVideoClick(uriString) }
                } else {
                    { if (uriString.isNotEmpty()) onAudioClick(uriString) }
                }

                if (isVideo) {
                    VideoMiniPlayer(
                        mediaItem = item,
                        isPlaying = isPlaying,
                        mediaController = mediaController,
                        onExpandClick = onClick,
                        titleOverride = remoteTitleOverride,
                        onCloseClick = {
                            mediaController?.stop()
                            mediaController?.clearMediaItems()
                        }
                    )
                } else {
                    AudioMiniPlayer(
                        mediaItem = item,
                        isPlaying = isPlaying,
                        mediaController = mediaController,
                        onBarClick = onClick,
                        titleOverride = remoteTitleOverride,
                        onCloseClick = {
                            mediaController?.stop()
                            mediaController?.clearMediaItems()
                        }
                    )
                }
            }
        }

        if (currentMediaItem != null && hidden) {
            SpotyDock(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, delta ->
                                change.consume()
                                dragY += delta
                            },
                            onDragEnd = {
                                if (dragY < -10f) hidden = false
                                dragY = 0f
                            },
                            onDragCancel = { dragY = 0f },
                        )
                    }
                    .clickable { hidden = false },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)),
                    )
                }
            }
        }
    }
}
