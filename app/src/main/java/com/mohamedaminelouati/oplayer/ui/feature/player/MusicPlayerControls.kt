package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode

/**
 * Fila de controles de reproduccion compartida por el reproductor local y el de
 * YouTube Music.
 *
 * El boton de play/pausa va anclado al centro real de la pantalla con un Box y no
 * dentro de un Row con SpaceEvenly: con cuatro o cinco elementos, el reparto
 * uniforme desplazaba el play unos 100 px a la derecha (medido en el Xiaomi 12).
 *
 * Los laterales ocupan el mismo ancho (`weight`), asi que el centro geometrico
 * coincide con el centro del boton.
 */
@Composable
fun MusicPlayerControls(
    isPlaying: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    playbackMode: PlaybackMode = PlaybackMode.OFF,
    onCyclePlaybackMode: (() -> Unit)? = null,
    repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF,
    onCycleRepeatMode: (() -> Unit)? = null,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    onPrimaryColor: Color = Color.Black,
    showNavigationBarPadding: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onCyclePlaybackMode != null) {
                    PlaybackModeButton(
                        mode = playbackMode,
                        onClick = onCyclePlaybackMode,
                        activeColor = activeColor,
                    )
                } else if (onCycleRepeatMode != null) {
                    RepeatModeButton(
                        repeatMode = repeatMode,
                        onClick = onCycleRepeatMode,
                        activeColor = activeColor,
                    )
                }
                // VT-436: el icono mide 36 dp pero el boton conserva las 48 dp
                // minimas de area tactil que pide la guia de accesibilidad.
                IconButton(
                    onClick = onPreviousClick,
                    enabled = hasPrevious,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = stringResource(R.string.action_previous),
                        modifier = Modifier.size(36.dp),
                        tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.3f),
                    )
                }
            }

            Spacer(modifier = Modifier.size(84.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onNextClick,
                    enabled = hasNext,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = stringResource(R.string.action_next),
                        modifier = Modifier.size(36.dp),
                        tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.3f),
                    )
                }
            }
        }

        FilledIconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier
                .align(Alignment.Center)
                .size(76.dp),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Color.White,
                contentColor = onPrimaryColor,
            ),
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = stringResource(R.string.action_play_pause),
                modifier = Modifier.size(40.dp),
            )
        }

    }
}

/** Repetir con su ciclo propio, separado del aleatorio (VT-221). */
@Composable
private fun RepeatModeButton(
    repeatMode: PlayerRepeatMode,
    onClick: () -> Unit,
    activeColor: Color = MaterialTheme.colorScheme.primary,
) {
    IconButton(onClick = onClick) {
        Icon(
            painter = androidx.compose.ui.res.painterResource(repeatMode.iconRes),
            contentDescription = stringResource(R.string.action_repeat),
            tint = if (repeatMode.isActive) activeColor else Color.White.copy(alpha = 0.5f),
        )
    }
}
