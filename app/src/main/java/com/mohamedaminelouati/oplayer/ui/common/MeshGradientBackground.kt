package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Fondo "mesh gradient": varias manchas de color que se mueven despacio.
 * Con [beat] > 0 (0..1) el movimiento se acelera y se abre un poco más,
 * simulando que respira al ritmo de la canción.
 */
@Composable
fun MeshGradientBackground(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
    beat: Float = 0f,
) {
    val transition = rememberInfiniteTransition(label = "mesh")
    val speed = 1f - (beat.coerceIn(0f, 1f) * 0.55f)
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (9000 * speed).toInt().coerceAtLeast(2600),
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "meshProgress",
    )

    val pulse = 1f + beat.coerceIn(0f, 1f) * 0.12f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val drift = progress.coerceIn(0f, 1f)

        drawRect(color = Color.Black)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.75f), Color.Transparent),
                center = Offset(
                    x = w * (0.25f + 0.18f * drift),
                    y = h * (0.22f + 0.12f * drift),
                ),
                radius = w * 0.85f * pulse,
            ),
            radius = w * 0.85f * pulse,
            center = Offset(w * (0.25f + 0.18f * drift), h * (0.22f + 0.12f * drift)),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(
                    x = w * (0.78f - 0.20f * drift),
                    y = h * (0.35f + 0.15f * drift),
                ),
                radius = w * 0.80f * pulse,
            ),
            radius = w * 0.80f * pulse,
            center = Offset(w * (0.78f - 0.20f * drift), h * (0.35f + 0.15f * drift)),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(
                    x = w * (0.5f + 0.25f * (drift - 0.5f)),
                    y = h * (0.85f - 0.10f * drift),
                ),
                radius = w * 0.95f * pulse,
            ),
            radius = w * 0.95f * pulse,
            center = Offset(w * (0.5f + 0.25f * (drift - 0.5f)), h * (0.85f - 0.10f * drift)),
        )
    }
}
