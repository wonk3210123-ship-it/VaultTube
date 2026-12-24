package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Barras de progreso con efecto (VT-420 a VT-425).
 *
 * Las particulas no se acumulan: cada fotograma se calcula con la posicion
 * analitica de un numero fijo de elementos, asi el coste no crece con el tiempo.
 * El reloj se detiene cuando `animate` es falso (pausa) y cuando el sistema pide
 * reducir movimiento, de modo que la barra queda en un fotograma fijo.
 */
@Composable
internal fun EffectSeekBar(
    style: SeekBarStyle,
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    animate: Boolean,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    bufferedFraction: Float = 0f,
) {
    val reduceMotion = rememberReduceMotion()
    var timeMs by remember { mutableFloatStateOf(0f) }
    val running = animate && !reduceMotion

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var previous = 0L
        while (true) {
            withFrameNanos { now ->
                if (previous != 0L) {
                    val delta = (now - previous) / 1_000_000f
                    // Tope de 50 ms por fotograma: tras un paron no salta la animacion.
                    timeMs += delta.coerceAtMost(50f)
                }
                previous = now
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            },
    ) {
        val t = timeMs / 1000f
        val f = fraction.coerceIn(0f, 1f)
        drawBaseTrack(f, activeColor, inactiveColor, bufferedFraction)
        when (style) {
            SeekBarStyle.WATER -> drawWater(t, f, activeColor)
            SeekBarStyle.FIRE -> drawFire(t, f)
            SeekBarStyle.ELECTRIC -> drawElectric(t, f)
            SeekBarStyle.GAS -> drawGas(t, f, activeColor)
            SeekBarStyle.SMOKE -> drawSmoke(t, f)
            else -> Unit
        }
    }
}

private fun DrawScope.drawBaseTrack(
    fraction: Float,
    activeColor: Color,
    inactiveColor: Color,
    bufferedFraction: Float,
) {
    val height = 6.dp.toPx()
    val top = (size.height - height) / 2f
    val radius = CornerRadius(height / 2f)
    drawRoundRect(
        color = inactiveColor,
        topLeft = Offset(0f, top),
        size = Size(size.width, height),
        cornerRadius = radius,
    )
    val buffered = bufferedFraction.coerceIn(0f, 1f)
    if (buffered > 0f) {
        drawRoundRect(
            color = activeColor.copy(alpha = 0.22f),
            topLeft = Offset(0f, top),
            size = Size(size.width * buffered, height),
            cornerRadius = radius,
        )
    }
    if (fraction <= 0f) return
    clipRect(right = size.width * fraction) {
        drawRoundRect(
            color = activeColor.copy(alpha = 0.30f),
            topLeft = Offset(0f, top),
            size = Size(size.width, height),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = activeColor.copy(alpha = 0.50f),
            topLeft = Offset(0f, top + height * 0.28f),
            size = Size(size.width, height * 0.44f),
            cornerRadius = CornerRadius(height * 0.22f),
        )
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = height * 0.55f,
        center = Offset(size.width * fraction, size.height / 2f),
    )
}

/** VT-420: agua. Onda doble en la superficie y burbujas que suben. */
private fun DrawScope.drawWater(t: Float, fraction: Float, activeColor: Color) {
    val filled = size.width * fraction
    if (filled <= 0f) return
    val centerY = size.height / 2f
    val amplitude = 4.dp.toPx()

    val surface = Path().apply {
        moveTo(0f, centerY)
        var x = 0f
        val step = 4.dp.toPx()
        while (x <= filled) {
            val y = centerY + sin((x / size.width) * 6f * PI.toFloat() + t * 2.4f) * amplitude
            lineTo(x, y)
            x += step
        }
    }
    drawPath(surface, activeColor, style = Stroke(width = 2.dp.toPx()))

    val bubbleColor = activeColor.copy(alpha = 0.45f)
    repeat(8) { index ->
        val phase = (t * 0.55f + index * 0.17f) % 1f
        val x = ((index * 37) % 100) / 100f * filled
        val y = centerY - phase * 12.dp.toPx()
        val radius = (1.2f + (index % 3) * 0.7f) * density
        drawCircle(
            color = bubbleColor.copy(alpha = (1f - phase) * 0.6f),
            radius = radius,
            center = Offset(x, y),
        )
    }
}

/** VT-421: fuego. Lenguas que oscilan con distinta fase. */
private fun DrawScope.drawFire(t: Float, fraction: Float) {
    val filled = size.width * fraction
    if (filled <= 0f) return
    val base = size.height * 0.68f
    val tongues = 18
    repeat(tongues) { index ->
        val x = (index + 0.5f) / tongues * filled
        val flicker = 0.55f + 0.45f * sin(t * 4.2f + index * 0.9f)
        val height = (10f + 14f * flicker) * density
        val width = (filled / tongues) * 0.9f
        val color = lerpColor(
            SpotyRipTokens.Cream,
            SpotyRipTokens.Bordo,
            (index.toFloat() / tongues + 0.15f * sin(t * 3f + index)).coerceIn(0f, 1f),
        )
        drawRoundRect(
            color = color.copy(alpha = 0.5f + 0.4f * flicker),
            topLeft = Offset(x - width / 2f, base - height),
            size = Size(width, height),
            cornerRadius = CornerRadius(width / 2f),
        )
    }
    drawRoundRect(
        color = SpotyRipTokens.Bordo.copy(alpha = 0.85f),
        topLeft = Offset(0f, base - 3.dp.toPx()),
        size = Size(filled, 3.dp.toPx()),
        cornerRadius = CornerRadius(1.5f.dp.toPx()),
    )
}

/** VT-422: electricidad. Rayo que recorre la parte activa con destello. */
private fun DrawScope.drawElectric(t: Float, fraction: Float) {
    val filled = size.width * fraction
    if (filled <= 0f) return
    val centerY = size.height / 2f
    val segments = 14
    val bolt = Path().apply {
        moveTo(0f, centerY)
        for (index in 1..segments) {
            val x = index.toFloat() / segments * filled
            val jitter = sin(t * 14f + index * 2.3f) * 6.dp.toPx()
            lineTo(x, centerY + jitter)
        }
    }
    drawPath(bolt, SpotyRipTokens.Green.copy(alpha = 0.35f), style = Stroke(width = 7.dp.toPx()))
    drawPath(bolt, SpotyRipTokens.Cream.copy(alpha = 0.9f), style = Stroke(width = 1.6.dp.toPx()))
}

/** VT-423: gases. Nubes translucidas que se desplazan. */
private fun DrawScope.drawGas(t: Float, fraction: Float, activeColor: Color) {
    val filled = size.width * fraction
    if (filled <= 0f) return
    val centerY = size.height / 2f
    clipRect(right = filled) {
        repeat(3) { index ->
            val drift = (sin(t * 0.7f + index * 2.1f) * 0.5f + 0.5f) * filled
            val radius = (12f + index * 4f) * density
            drawCircle(
                color = activeColor.copy(alpha = 0.18f),
                radius = radius,
                center = Offset(drift, centerY + sin(t + index) * 4.dp.toPx()),
            )
        }
    }
}

/** VT-424: humo. Hebras onduladas que se disipan hacia la derecha. */
private fun DrawScope.drawSmoke(t: Float, fraction: Float) {
    val filled = size.width * fraction
    if (filled <= 0f) return
    val centerY = size.height / 2f
    clipRect(right = filled) {
        repeat(4) { strand ->
            val path = Path().apply {
                moveTo(0f, centerY)
                var x = 0f
                val step = 5.dp.toPx()
                while (x <= filled) {
                    val y = centerY + sin((x / size.width) * 5f * PI.toFloat() + t * 1.6f + strand) *
                        (3f + strand) * density
                    lineTo(x, y)
                    x += step
                }
            }
            drawPath(
                path,
                Color.White.copy(alpha = 0.10f + 0.05f * strand),
                style = Stroke(width = (1f + strand * 0.6f) * density),
            )
        }
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val f = abs(fraction).coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * f,
        green = start.green + (end.green - start.green) * f,
        blue = start.blue + (end.blue - start.blue) * f,
        alpha = start.alpha + (end.alpha - start.alpha) * f,
    )
}
