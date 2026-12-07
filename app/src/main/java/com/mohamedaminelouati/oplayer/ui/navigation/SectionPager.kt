package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * Pager horizontal de las cuatro secciones de primer nivel.
 *
 * Decisiones de diseño:
 * - `beyondViewportPageCount = 0`: no se compone la seccion que no se ve. YouTube es
 *   pesada y componer cuatro pantallas a la vez costaria memoria y arranque.
 * - `userScrollEnabled` lo gobierna `SectionScrollGate`: el swipe solo actua en la
 *   raiz de cada seccion, para no chocar con los pagers internos (pestanas de la
 *   biblioteca, Shorts, historias, cover flow).
 * - `SaveableStateProvider` conserva el scroll de cada seccion al volver.
 * - En RTL el pager se invierte solo; el orden logico no cambia.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SectionPager(
    pagerState: PagerState,
    gate: SectionScrollGate,
    modifier: Modifier = Modifier,
    content: @Composable (AppSection, Boolean) -> Unit,
) {
    CompositionLocalProvider(LocalSectionScrollGate provides gate) {
        HorizontalPager(
            state = pagerState,
            modifier = modifier.fillMaxSize(),
            beyondViewportPageCount = 0,
            userScrollEnabled = gate.enabled,
            key = { index -> AppSection.fromIndex(index).name },
        ) { index ->
            val section = AppSection.fromIndex(index)
            content(section, index == pagerState.currentPage)
        }
    }
}
