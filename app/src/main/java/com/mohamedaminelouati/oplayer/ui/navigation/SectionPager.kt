package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs

private val EDGE_SWIPE_WIDTH = 24.dp
private const val EDGE_SWIPE_DISTANCE_FRACTION = 0.10f

/**
 * Pager horizontal de las cuatro secciones de primer nivel.
 *
 * Decisiones de diseño:
 * - `beyondViewportPageCount = 0`: no se compone la seccion que no se ve. YouTube es
 *   pesada y componer cuatro pantallas a la vez costaria memoria y arranque.
 * - El arrastre del pager esta desactivado. El cambio de seccion solo se acepta si el
 *   gesto nace dentro de [EDGE_SWIPE_WIDTH] de un borde lateral; en el centro se deja
 *   pasar a la pantalla para que un video o un carrusel no cambien de seccion.
 * - `SectionScrollGate` sigue apagando el gesto en pantallas internas.
 * - `SaveableStateProvider` conserva el scroll de cada seccion al volver.
 * - En RTL el pager se invierte solo; el orden logico no cambia.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SectionPager(
    pagerState: PagerState,
    gate: SectionScrollGate,
    modifier: Modifier = Modifier,
    onBarShow: () -> Unit = {},
    onBottomSwipeUp: () -> Unit = {},
    content: @Composable (AppSection, Boolean) -> Unit,
) {
    CompositionLocalProvider(LocalSectionScrollGate provides gate) {
        val scope = rememberCoroutineScope()
        Box(
            modifier = modifier
                .fillMaxSize()
                .pointerInput(pagerState, gate.enabled) {
                    if (!gate.enabled) return@pointerInput
                    val edgeWidth = EDGE_SWIPE_WIDTH.toPx()
                    val bottomZonePx = 96.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial,
                        )
                        val fromLeft = down.position.x <= edgeWidth
                        val fromRight = down.position.x >= size.width - edgeWidth
                        val fromBottom = down.position.y >= size.height - bottomZonePx
                        if (!fromLeft && !fromRight && !fromBottom) return@awaitEachGesture
                        var totalDx = 0f
                        var totalDy = 0f
                        var active = false
                        var bottomActive = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            if (!active && !bottomActive &&
                                (abs(totalDx) > viewConfiguration.touchSlop ||
                                    abs(totalDy) > viewConfiguration.touchSlop)
                            ) {
                                // F0B: desde abajo hacia arriba asoma la barra minimizada.
                                if (fromBottom && totalDy < 0f && abs(totalDy) > abs(totalDx)) {
                                    bottomActive = true
                                    onBarShow()
                                } else if (abs(totalDx) <= abs(totalDy)) {
                                    // VT-501: el gesto vertical pertenece a la lista o al video que
                                    // hay debajo; solo el horizontal cambia de seccion.
                                    break
                                } else if (fromLeft || fromRight) {
                                    active = true
                                    onBarShow()
                                } else {
                                    break
                                }
                            }
                            if (active || bottomActive) change.consume()
                        }
                        if (bottomActive) {
                            if (totalDy < -size.height * 0.025f) onBottomSwipeUp()
                            return@awaitEachGesture
                        }
                        if (!active) return@awaitEachGesture
                        if (abs(totalDx) <= abs(totalDy)) return@awaitEachGesture
                        if (abs(totalDx) < size.width * EDGE_SWIPE_DISTANCE_FRACTION) {
                            return@awaitEachGesture
                        }
                        val direction = if (totalDx < 0) 1 else -1
                        val target = (pagerState.currentPage + direction)
                            .coerceIn(0, pagerState.pageCount - 1)
                        if (target != pagerState.currentPage) {
                            scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    }
                },
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 0,
                userScrollEnabled = false,
                key = { index -> AppSection.fromIndex(index).name },
            ) { index ->
                val section = AppSection.fromIndex(index)
                content(section, index == pagerState.currentPage)
            }
        }
    }
}
