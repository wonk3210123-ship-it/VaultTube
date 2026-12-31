package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import kotlin.math.abs

/**
 * Gestos del mini reproductor en un solo detector: toque (abrir el reproductor),
 * deslizar arriba (abrir) y deslizar a izquierda/derecha (siguiente/anterior).
 *
 * Antes se combinaban `clickable` + `detectDragGestures`; el detector de arrastre
 * consumía el toque y el tap sobre la barra no hacía nada.
 */
@Composable
fun rememberMiniPlayerGestures(
    onTap: () -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
): Modifier {
    val tapState = rememberUpdatedState(onTap)
    val upState = rememberUpdatedState(onSwipeUp)
    val rightState = rememberUpdatedState(onSwipeRight)
    val leftState = rememberUpdatedState(onSwipeLeft)
    return Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var childHandled = down.isConsumed
            var totalX = 0f
            var totalY = 0f
            var dragging = false
            val slop = viewConfiguration.touchSlop
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) childHandled = true
                if (!change.pressed) {
                    if (!dragging && !childHandled) {
                        tapState.value()
                    } else if (dragging && totalY < -80f) {
                        upState.value()
                    } else if (totalX > 120f) {
                        rightState.value()
                    } else if (totalX < -120f) {
                        leftState.value()
                    }
                    break
                }
                val delta = change.positionChange()
                totalX += delta.x
                totalY += delta.y
                if (!dragging && (abs(totalX) > slop || abs(totalY) > slop)) dragging = true
                if (dragging) change.consume()
            }
        }
    }
}
