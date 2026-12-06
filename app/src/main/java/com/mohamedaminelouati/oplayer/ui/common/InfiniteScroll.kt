package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * Precarga la siguiente página cuando el usuario ha recorrido el [triggerAt]
 * por ciento de la lista, para que la transición sea invisible.
 *
 * Antes se disparaba al llegar al último elemento menos tres: con elementos
 * altos eso solo ocurría al final y la lista se sentía cortada. El criterio
 * ahora es la fracción recorrida, no el índice del último visible.
 *
 * Solo reacciona cuando la condición pasa de falso a verdadero, así que no se
 * recompone en bucle. El llamador puede usar `isLoadingMore` en [enabled] para
 * bloquear peticiones duplicadas.
 */
@Composable
fun InfiniteScrollEffect(
    listState: LazyListState,
    enabled: Boolean = true,
    triggerAt: Float = 0.75f,
    onLoadMore: () -> Unit,
) {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            total > 0 && last >= 0 && (last + 1).toFloat() / total.toFloat() >= triggerAt
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { if (currentEnabled) currentOnLoadMore() }
    }
}

/** Variante para cuadrículas, con el mismo criterio de porcentaje. */
@Composable
fun InfiniteGridScrollEffect(
    gridState: LazyGridState,
    enabled: Boolean = true,
    triggerAt: Float = 0.75f,
    onLoadMore: () -> Unit,
) {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val total = info.totalItemsCount
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            total > 0 && last >= 0 && (last + 1).toFloat() / total.toFloat() >= triggerAt
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { if (currentEnabled) currentOnLoadMore() }
    }
}
