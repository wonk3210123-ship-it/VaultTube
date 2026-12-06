package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class EmptyArt { MUSIC, VIDEO, SEARCH, DOWNLOADS, OFFLINE }

/**
 * Estado vacio con ilustracion vectorial propia (sin assets): un disco, una
 * pantalla, una lupa, una flecha de descarga o una nube tachada, dibujados con
 * los colores del tema.
 */
@Composable
fun IllustratedEmptyState(
    art: EmptyArt,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val outline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)

    Column(
        modifier = modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(modifier = Modifier.size(128.dp)) {
            val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            when (art) {
                EmptyArt.MUSIC -> {
                    drawCircle(color = secondary, radius = size.minDimension * 0.44f, center = center)
                    drawCircle(color = primary, radius = size.minDimension * 0.10f, center = center, style = stroke)
                    drawCircle(color = primary, radius = size.minDimension * 0.03f, center = center)
                }
                EmptyArt.VIDEO -> {
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(size.width * 0.12f, size.height * 0.20f),
                        size = Size(size.width * 0.76f, size.height * 0.56f),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = stroke,
                    )
                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.44f, size.height * 0.38f)
                            lineTo(size.width * 0.44f, size.height * 0.62f)
                            lineTo(size.width * 0.64f, size.height * 0.50f)
                            close()
                        },
                        color = primary,
                    )
                }
                EmptyArt.SEARCH -> {
                    drawCircle(
                        color = primary,
                        radius = size.minDimension * 0.26f,
                        center = Offset(size.width * 0.44f, size.height * 0.44f),
                        style = stroke,
                    )
                    drawLine(
                        color = primary,
                        start = Offset(size.width * 0.63f, size.height * 0.63f),
                        end = Offset(size.width * 0.82f, size.height * 0.82f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                EmptyArt.DOWNLOADS -> {
                    drawLine(
                        color = primary,
                        start = Offset(size.width * 0.5f, size.height * 0.18f),
                        end = Offset(size.width * 0.5f, size.height * 0.62f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.34f, size.height * 0.48f)
                            lineTo(size.width * 0.5f, size.height * 0.64f)
                            lineTo(size.width * 0.66f, size.height * 0.48f)
                        },
                        color = primary,
                        style = stroke,
                    )
                    drawLine(
                        color = outline,
                        start = Offset(size.width * 0.26f, size.height * 0.80f),
                        end = Offset(size.width * 0.74f, size.height * 0.80f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                EmptyArt.OFFLINE -> {
                    drawCircle(color = primary.copy(alpha = 0.25f), radius = size.minDimension * 0.34f, center = center)
                    drawLine(
                        color = primary,
                        start = Offset(size.width * 0.28f, size.height * 0.28f),
                        end = Offset(size.width * 0.72f, size.height * 0.72f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}
