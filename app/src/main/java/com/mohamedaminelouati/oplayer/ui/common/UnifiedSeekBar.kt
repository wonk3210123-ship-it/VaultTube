package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Barra de progreso unica para audio, YouTube Music y video: misma estetica,
 * arrastre preciso y una pulsacion haptica al soltar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onSeeking: (Boolean) -> Unit = {},
    showTimes: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = Color.White.copy(alpha = 0.24f),
    waveform: List<Float> = emptyList(),
    style: String = "line",
    seekBarStyle: SeekBarStyle? = null,
    animate: Boolean = true,
    bufferedFraction: Float = 0f,
) {
    val preset = SeekBarPreset.fromKey(style)
    val resolvedStyle = preset?.style ?: seekBarStyle ?: SeekBarStyle.fromKey(style)
    val buffered = bufferedFraction.coerceIn(0f, 1f)
    val thin = preset?.thin == true
    val trackHeight = if (thin) 2.dp else 3.dp
    val drawnWaveform = remember(waveform, preset) {
        if (preset == SeekBarPreset.WAVY && waveform.isEmpty()) syntheticWaveform() else waveform
    }
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }
    val hapticGate = rememberHaptics()
    val currentOnSeek by rememberUpdatedState(onSeek)

    val fraction = when {
        durationMs <= 0L -> 0f
        dragging -> dragFraction
        else -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (preset?.highlightsBuffer == true) {
            BufferSeekBar(
                fraction = fraction,
                bufferedFraction = buffered,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onSeekFraction = { value ->
                    if (durationMs > 0L) {
                        val target = (value * durationMs).toLong()
                        hapticGate.tap()
                        currentOnSeek(target)
                    }
                },
            )
        } else if (resolvedStyle == SeekBarStyle.WAVE && drawnWaveform.isNotEmpty()) {
            WaveformBar(
                waveform = drawnWaveform,
                fraction = fraction,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                animate = animate,
                onScrubStart = { value ->
                    dragging = true
                    dragFraction = value
                    onSeeking(true)
                },
                onScrub = { value -> dragFraction = value },
                onScrubEnd = { value ->
                    if (dragging) {
                        dragFraction = value
                        dragging = false
                        onSeeking(false)
                        if (durationMs > 0L) {
                            val target = (value * durationMs).toLong()
                            hapticGate.tap()
                            currentOnSeek(target)
                        }
                    }
                },
                onScrubCancel = {
                    dragging = false
                    onSeeking(false)
                },
                onSeekFraction = { value ->
                    if (durationMs > 0L) {
                        val target = (value * durationMs).toLong()
                        hapticGate.tap()
                        currentOnSeek(target)
                    }
                },
            )
        } else if (resolvedStyle == SeekBarStyle.DOTS) {
            DotsSeekBar(
                fraction = fraction,
                bufferedFraction = buffered,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onSeekFraction = { value ->
                    val target = (value * durationMs).toLong()
                    hapticGate.tap()
                    currentOnSeek(target)
                },
            )
        } else if (resolvedStyle.isAnimatedEffect) {
            EffectSeekBar(
                style = resolvedStyle,
                fraction = fraction,
                bufferedFraction = buffered,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                animate = animate,
                onSeekFraction = { value ->
                    val target = (value * durationMs).toLong()
                    hapticGate.tap()
                    currentOnSeek(target)
                },
            )
        } else {
            Slider(
            value = fraction,
            onValueChange = { value ->
                dragging = true
                dragFraction = value
                onSeeking(true)
            },
            onValueChangeFinished = {
                val target = (dragFraction * durationMs).toLong()
                hapticGate.tap()
                currentOnSeek(target)
                dragging = false
                onSeeking(false)
            },
            modifier = Modifier.fillMaxWidth(),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(activeColor, CircleShape),
                )
            },
            track = { state ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    SliderDefaults.Track(
                        sliderState = state,
                        colors = SliderDefaults.colors(
                            activeTrackColor = activeColor,
                            inactiveTrackColor = inactiveColor,
                        ),
                        modifier = Modifier.height(trackHeight),
                    )
                    if (buffered > fraction) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val height = trackHeight.toPx()
                            val top = (size.height - height) / 2f
                            drawRoundRect(
                                color = activeColor.copy(alpha = 0.38f),
                                topLeft = Offset(size.width * fraction, top),
                                size = Size(size.width * (buffered - fraction), height),
                                cornerRadius = CornerRadius(height / 2f),
                            )
                        }
                    }
                }
            },
            )
        }
        if (showTimes) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TimeLabel(formatTime(if (dragging) (dragFraction * durationMs).toLong() else positionMs))
                TimeLabel(formatTime(durationMs))
            }
        }
    }
}

private fun syntheticWaveform(points: Int = 64): List<Float> = List(points) { index ->
    val phase = index.toFloat() / points.toFloat() * 4f * Math.PI.toFloat()
    0.45f + 0.35f * kotlin.math.sin(phase)
}

@Composable
private fun DotsSeekBar(
    fraction: Float,
    bufferedFraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    onSeekFraction: (Float) -> Unit,
) {
    val dots = 28
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .pointerInput(dots) {
                detectTapGestures { offset ->
                    onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(dots) { index ->
            val dotFraction = (index + 0.5f) / dots
            val active = dotFraction <= fraction
            val buffered = !active && dotFraction <= bufferedFraction
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(if (active) 12.dp else 6.dp)
                    .background(
                        when {
                            active -> activeColor
                            buffered -> activeColor.copy(alpha = 0.38f)
                            else -> inactiveColor
                        },
                        CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun BufferSeekBar(
    fraction: Float,
    bufferedFraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    onSeekFraction: (Float) -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }
    val played = if (dragging) dragFraction else fraction
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        if (dragging) {
                            dragging = false
                            onSeekFraction(dragFraction.coerceIn(0f, 1f))
                        }
                    },
                    onDragCancel = { dragging = false },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val height = 6.dp.toPx()
            val top = (size.height - height) / 2f
            val radius = CornerRadius(height / 2f)
            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(0f, top),
                size = Size(size.width, height),
                cornerRadius = radius,
            )
            if (bufferedFraction > 0f) {
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.45f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width * bufferedFraction.coerceIn(0f, 1f), height),
                    cornerRadius = radius,
                )
            }
            if (played > 0f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(0f, top),
                    size = Size(size.width * played.coerceIn(0f, 1f), height),
                    cornerRadius = radius,
                )
            }
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = Offset(size.width * played.coerceIn(0f, 1f), size.height / 2f),
            )
        }
    }
}

@Composable
private fun WaveformBar(
    waveform: List<Float>,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    animate: Boolean,
    onScrubStart: (Float) -> Unit,
    onScrub: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit,
    onScrubCancel: () -> Unit,
    onSeekFraction: (Float) -> Unit,
) {
    val currentOnScrubStart by rememberUpdatedState(onScrubStart)
    val currentOnScrub by rememberUpdatedState(onScrub)
    val currentOnScrubEnd by rememberUpdatedState(onScrubEnd)
    val currentOnScrubCancel by rememberUpdatedState(onScrubCancel)
    val currentOnSeekFraction by rememberUpdatedState(onSeekFraction)
    var lastScrubFraction by remember(waveform) { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "waveformPulse")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveformPhase",
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(waveform) {
                detectTapGestures { offset ->
                    currentOnSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(waveform) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val value = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        lastScrubFraction = value
                        currentOnScrubStart(value)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val value = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        lastScrubFraction = value
                        currentOnScrub(value)
                    },
                    onDragEnd = { currentOnScrubEnd(lastScrubFraction) },
                    onDragCancel = { currentOnScrubCancel() },
                )
            },
    ) {
        val bars = waveform.size
        if (bars <= 0) return@Canvas
        val gap = 1.dp.toPx()
        val barWidth = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(1f)
        val phaseValue = if (animate) phase.value else 0f
        for (index in 0 until bars) {
            val amplitude = waveform[index].coerceIn(0.05f, 1f)
            val pulse = if (animate) {
                1f + 0.18f * kotlin.math.sin(phaseValue * 6.2831855f + index * 0.5f)
            } else {
                1f
            }
            val barHeight = (size.height * amplitude * pulse).coerceIn(2.dp.toPx(), size.height)
            val barFraction = index.toFloat() / bars
            val color = if (barFraction <= fraction) activeColor else inactiveColor
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(x, (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
private fun TimeLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

fun formatTime(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}
