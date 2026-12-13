package com.mohamedaminelouati.oplayer.ui.common

import android.view.LayoutInflater
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaMetadata
import androidx.media3.ui.PlayerView
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import kotlin.math.roundToInt

/**
 * Bloque E: mini ventana de video dentro de la app.
 *
 * Solo aparece cuando hay un video reproduciendose y el usuario esta en la pantalla
 * principal. Se puede arrastrar, pausar, expandir al reproductor completo o cerrar.
 * Usa el mismo MediaController que el reproductor: nunca hay dos fuentes de audio.
 */
@Composable
fun FloatingVideoWindow(
    playbackConnection: PlaybackConnection,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller by playbackConnection.mediaController.collectAsStateWithLifecycle()
    val mediaItem by playbackConnection.currentMediaItem.collectAsStateWithLifecycle()
    val isPlaying by playbackConnection.isPlaying.collectAsStateWithLifecycle()

    val isVideo = mediaItem?.mediaMetadata?.mediaType == MediaMetadata.MEDIA_TYPE_VIDEO
    var dismissed by remember(mediaItem?.mediaId) { mutableStateOf(false) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    if (!isVideo || dismissed || controller == null) return

    Box(
        modifier = modifier
            .size(width = 184.dp, height = 112.dp)
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
    ) {
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.player_view, null) as PlayerView).apply {
                    player = controller
                    useController = false
                }
            },
            update = { view ->
                view.player = controller
                view.useController = false
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                },
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.55f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pausa" else "Reproducir",
                    tint = Color.White,
                )
            }
            IconButton(onClick = onExpand, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Fullscreen,
                    contentDescription = "Expandir",
                    tint = Color.White,
                )
            }
            IconButton(
                onClick = {
                    dismissed = true
                    controller?.pause()
                },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                )
            }
        }
    }
}
