package com.mohamedaminelouati.oplayer.ui.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class MascotStyle(
    val name: String,
    val body: Color,
    val accent: Color,
    val background: Color,
)

val mascotStyles = listOf(
    MascotStyle("Neón", Color(0xFF7C4DFF), Color(0xFF00E5FF), Color(0xFF1A1030)),
    MascotStyle("Fuego", Color(0xFFFF7043), Color(0xFFFFD54F), Color(0xFF2A1408)),
    MascotStyle("Océano", Color(0xFF29B6F6), Color(0xFFB3E5FC), Color(0xFF071C2A)),
    MascotStyle("Bosque", Color(0xFF66BB6A), Color(0xFFFFF176), Color(0xFF0C1F12)),
    MascotStyle("Galaxia", Color(0xFFAB47BC), Color(0xFF80DEEA), Color(0xFF160B1F)),
    MascotStyle("Cereza", Color(0xFFEC407A), Color(0xFFFFF59D), Color(0xFF260B16)),
    MascotStyle("Sol", Color(0xFFFFCA28), Color(0xFFFF8A65), Color(0xFF2A1C06)),
    MascotStyle("Hielo", Color(0xFF90CAF9), Color(0xFFE1F5FE), Color(0xFF0A1A26)),
    MascotStyle("Violeta", Color(0xFF9575CD), Color(0xFFFFCC80), Color(0xFF170F24)),
    MascotStyle("Dorado", Color(0xFFFFB300), Color(0xFF8D6E63), Color(0xFF241A07)),
)

/**
 * Mascotas originales dibujadas en vectorial (sin imágenes de artistas reales).
 * Cada variante cambia paleta y un accesorio distinto.
 */
@Composable
fun MascotAvatar(
    index: Int,
    modifier: Modifier = Modifier,
    size: Int = 72,
) {
    val style = mascotStyles[index.coerceIn(0, mascotStyles.lastIndex)]
    Canvas(modifier = modifier.size(size.dp)) {
        drawMascot(index.coerceIn(0, mascotStyles.lastIndex), style)
    }
}

private fun DrawScope.drawMascot(index: Int, style: MascotStyle) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val radius = minOf(w, h) * 0.34f

    drawCircle(color = style.background, radius = minOf(w, h) * 0.5f)

    when (index % 5) {
        0, 3 -> {
            val ear = Path().apply {
                moveTo(cx - radius * 0.9f, cy - radius * 0.6f)
                lineTo(cx - radius * 0.35f, cy - radius * 1.15f)
                lineTo(cx - radius * 0.05f, cy - radius * 0.65f)
                close()
            }
            val ear2 = Path().apply {
                moveTo(cx + radius * 0.9f, cy - radius * 0.6f)
                lineTo(cx + radius * 0.35f, cy - radius * 1.15f)
                lineTo(cx + radius * 0.05f, cy - radius * 0.65f)
                close()
            }
            drawPath(ear, style.body)
            drawPath(ear2, style.body)
        }
        1, 4 -> {
            drawOval(
                color = style.body,
                topLeft = Offset(cx - radius * 1.15f, cy - radius * 1.0f),
                size = Size(radius * 0.55f, radius * 0.75f),
            )
            drawOval(
                color = style.body,
                topLeft = Offset(cx + radius * 0.6f, cy - radius * 1.0f),
                size = Size(radius * 0.55f, radius * 0.75f),
            )
        }
        else -> {
            drawLine(
                color = style.body,
                start = Offset(cx - radius * 0.4f, cy - radius * 0.95f),
                end = Offset(cx - radius * 0.25f, cy - radius * 1.35f),
                strokeWidth = radius * 0.12f,
            )
            drawLine(
                color = style.body,
                start = Offset(cx + radius * 0.4f, cy - radius * 0.95f),
                end = Offset(cx + radius * 0.25f, cy - radius * 1.35f),
                strokeWidth = radius * 0.12f,
            )
            drawCircle(style.accent, radius * 0.1f, Offset(cx - radius * 0.25f, cy - radius * 1.38f))
            drawCircle(style.accent, radius * 0.1f, Offset(cx + radius * 0.25f, cy - radius * 1.38f))
        }
    }

    drawCircle(color = style.body, radius = radius, center = Offset(cx, cy))

    // Ojos
    val eyeY = cy - radius * 0.12f
    drawCircle(Color.White, radius * 0.20f, Offset(cx - radius * 0.35f, eyeY))
    drawCircle(Color.White, radius * 0.20f, Offset(cx + radius * 0.35f, eyeY))
    drawCircle(Color(0xFF1B1B1B), radius * 0.10f, Offset(cx - radius * 0.33f, eyeY))
    drawCircle(Color(0xFF1B1B1B), radius * 0.10f, Offset(cx + radius * 0.37f, eyeY))
    drawCircle(Color.White, radius * 0.04f, Offset(cx - radius * 0.30f, eyeY - radius * 0.04f))
    drawCircle(Color.White, radius * 0.04f, Offset(cx + radius * 0.40f, eyeY - radius * 0.04f))

    // Boca
    drawArc(
        color = Color(0xFF1B1B1B),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - radius * 0.22f, cy + radius * 0.18f),
        size = Size(radius * 0.44f, radius * 0.30f),
        style = Stroke(width = radius * 0.06f),
    )

    // Accesorio por variante
    when (index % 10) {
        0 -> { // auriculares
            drawArc(
                color = style.accent,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - radius * 1.05f, cy - radius * 1.0f),
                size = Size(radius * 2.1f, radius * 2.0f),
                style = Stroke(width = radius * 0.14f),
            )
            drawCircle(style.accent, radius * 0.20f, Offset(cx - radius * 1.02f, cy + radius * 0.05f))
            drawCircle(style.accent, radius * 0.20f, Offset(cx + radius * 1.02f, cy + radius * 0.05f))
        }
        1 -> { // gafas
            drawCircle(style.accent, radius * 0.32f, Offset(cx - radius * 0.36f, eyeY), style = Stroke(radius * 0.08f))
            drawCircle(style.accent, radius * 0.32f, Offset(cx + radius * 0.36f, eyeY), style = Stroke(radius * 0.08f))
            drawLine(style.accent, Offset(cx - radius * 0.04f, eyeY), Offset(cx + radius * 0.04f, eyeY), radius * 0.06f)
        }
        2 -> { // gorra
            drawArc(
                color = style.accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - radius * 0.95f, cy - radius * 1.15f),
                size = Size(radius * 1.9f, radius * 0.9f),
            )
            drawRect(
                color = style.accent,
                topLeft = Offset(cx + radius * 0.6f, cy - radius * 0.65f),
                size = Size(radius * 0.55f, radius * 0.16f),
            )
        }
        3 -> { // corona
            val crown = Path().apply {
                moveTo(cx - radius * 0.55f, cy - radius * 0.95f)
                lineTo(cx - radius * 0.35f, cy - radius * 1.3f)
                lineTo(cx - radius * 0.1f, cy - radius * 0.95f)
                lineTo(cx + radius * 0.15f, cy - radius * 1.35f)
                lineTo(cx + radius * 0.35f, cy - radius * 0.95f)
                lineTo(cx + radius * 0.55f, cy - radius * 1.25f)
                lineTo(cx + radius * 0.65f, cy - radius * 0.9f)
                close()
            }
            drawPath(crown, style.accent)
        }
        4 -> { // antena
            drawLine(style.accent, Offset(cx, cy - radius), Offset(cx, cy - radius * 1.45f), radius * 0.1f)
            drawCircle(style.accent, radius * 0.14f, Offset(cx, cy - radius * 1.5f))
        }
        5 -> { // lazo
            drawCircle(style.accent, radius * 0.16f, Offset(cx + radius * 0.55f, cy - radius * 0.85f))
            drawOval(style.accent, Offset(cx + radius * 0.55f, cy - radius * 0.95f), Size(radius * 0.35f, radius * 0.22f))
            drawOval(style.accent, Offset(cx + radius * 0.55f, cy - radius * 0.75f), Size(radius * 0.35f, radius * 0.22f))
        }
        6 -> { // bufanda
            drawArc(
                color = style.accent,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - radius * 0.75f, cy + radius * 0.55f),
                size = Size(radius * 1.5f, radius * 0.7f),
                style = Stroke(width = radius * 0.18f),
            )
        }
        7 -> { // máscara
            drawRect(
                color = style.accent.copy(alpha = 0.9f),
                topLeft = Offset(cx - radius * 0.7f, eyeY - radius * 0.28f),
                size = Size(radius * 1.4f, radius * 0.42f),
            )
        }
        8 -> { // estrella
            val star = Path().apply {
                for (i in 0 until 10) {
                    val angle = Math.toRadians((i * 36 - 90).toDouble())
                    val r = if (i % 2 == 0) radius * 0.22f else radius * 0.10f
                    val x = (cx + r * Math.cos(angle)).toFloat()
                    val y = (cy - radius * 1.2f + r * Math.sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, style.accent)
        }
        else -> { // gorro
            drawArc(
                color = style.accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - radius * 0.8f, cy - radius * 1.25f),
                size = Size(radius * 1.6f, radius * 1.0f),
            )
            drawCircle(Color.White, radius * 0.14f, Offset(cx + radius * 0.35f, cy - radius * 1.28f))
        }
    }
}
