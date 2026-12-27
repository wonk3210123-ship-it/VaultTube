package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import com.mohamedaminelouati.oplayer.ui.common.rememberHaptics
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens

enum class ControlsStyle { CLASSIC, COMPACT }

val LocalControlsStyle = compositionLocalOf { ControlsStyle.CLASSIC }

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
    onPrimaryColor: Color = MaterialTheme.colorScheme.onPrimary,
    showNavigationBarPadding: Boolean = false,
    onShuffleClick: (() -> Unit)? = null,
    onRepeatClick: (() -> Unit)? = null,
) {
    val compact = LocalControlsStyle.current == ControlsStyle.COMPACT
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberHaptics()
    val prevInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val pressSpec: androidx.compose.animation.core.AnimationSpec<Float> = if (reduceMotion) tween(0) else spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val prevScale by animateFloatAsState(
        targetValue = if (prevPressed && !reduceMotion) 0.90f else 1f,
        animationSpec = pressSpec,
        label = "ytmPrevPressScale",
    )
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed && !reduceMotion) 0.90f else 1f,
        animationSpec = pressSpec,
        label = "ytmNextPressScale",
    )
    val playScale by animateFloatAsState(
        targetValue = if (playPressed && !reduceMotion) 0.94f else 1f,
        animationSpec = pressSpec,
        label = "ytmPlayPressScale",
    )
    // SOL-060 etapa B: medidas del mockup SpotyRip conservando 48 dp de area
    // tactil en todos los botones (VT-436).
    val playSize = if (compact) 46.dp else 54.dp
    val playIconSize = if (compact) 20.dp else 23.dp
    val sideIconSize = if (compact) 16.dp else 18.dp
    val sideButtonSize = 48.dp
    val centerSpacer = playSize
    val verticalPadding = if (compact) 6.dp else 12.dp
    val shuffleActive = playbackMode == PlaybackMode.SHUFFLE
    val repeatIconRes = when {
        repeatMode != PlayerRepeatMode.OFF -> repeatMode.iconRes
        playbackMode == PlaybackMode.REPEAT_ALL -> PlayerRepeatMode.ALL.iconRes
        playbackMode == PlaybackMode.REPEAT_ONE -> PlayerRepeatMode.ONE.iconRes
        else -> PlayerRepeatMode.OFF.iconRes
    }
    val repeatActive = repeatMode.isActive ||
        playbackMode == PlaybackMode.REPEAT_ALL ||
        playbackMode == PlaybackMode.REPEAT_ONE
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 8.dp, vertical = verticalPadding),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceXs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onShuffleClick != null) {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                onShuffleClick()
                            },
                            modifier = Modifier.size(sideButtonSize),
                        ) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = stringResource(R.string.action_shuffle),
                                modifier = Modifier.size(sideIconSize),
                                tint = if (shuffleActive) activeColor else SpotyRipTokens.Cream.copy(alpha = 0.72f),
                            )
                        }
                    }
                    // VT-436: el icono mide 18 dp pero el boton conserva las 48 dp
                    // minimas de area tactil que pide la guia de accesibilidad.
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onPreviousClick()
                        },
                        enabled = hasPrevious,
                        interactionSource = prevInteraction,
                        modifier = Modifier
                            .size(sideButtonSize)
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                            },
                    ) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            contentDescription = stringResource(R.string.action_previous),
                            modifier = Modifier.size(sideIconSize),
                            tint = if (hasPrevious) SpotyRipTokens.Cream else SpotyRipTokens.Cream.copy(alpha = 0.3f),
                        )
                    }
                }

                Spacer(modifier = Modifier.size(centerSpacer))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceXs, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onNextClick()
                        },
                        enabled = hasNext,
                        interactionSource = nextInteraction,
                        modifier = Modifier
                            .size(sideButtonSize)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                            },
                    ) {
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = stringResource(R.string.action_next),
                            modifier = Modifier.size(sideIconSize),
                            tint = if (hasNext) SpotyRipTokens.Cream else SpotyRipTokens.Cream.copy(alpha = 0.3f),
                        )
                    }
                    if (onRepeatClick != null) {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                onRepeatClick()
                            },
                            modifier = Modifier.size(sideButtonSize),
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(repeatIconRes),
                                contentDescription = stringResource(R.string.action_repeat),
                                modifier = Modifier.size(sideIconSize),
                                tint = if (repeatActive) activeColor else SpotyRipTokens.Cream.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }

            FilledIconButton(
                onClick = {
                    haptics.tap()
                    onPlayPauseClick()
                },
                interactionSource = playInteraction,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(playSize)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = onPrimaryColor,
                ),
            ) {
                Crossfade(
                    targetState = isPlaying,
                    animationSpec = tween(if (reduceMotion) 0 else 180),
                    label = "ytmPlayPauseIcon",
                ) { playing ->
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.action_play_pause),
                        modifier = Modifier.size(playIconSize),
                    )
                }
            }
        }

        if (onShuffleClick == null && onRepeatClick == null &&
            (onCyclePlaybackMode != null || onCycleRepeatMode != null)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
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
            }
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
