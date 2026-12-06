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
 * Dispara [onLoadMore] una sola vez cada vez que el usuario llega al final de
 * la lista. A diferencia de un `LaunchedEffect(Unit)` dentro de un `item`, no
 * se recompone en bucle: solo reacciona cuando la condición pasa de falso a
 * verdadero.
 */
@Composable
fun InfiniteScrollEffect(
    listState: LazyListState,
    enabled: Boolean = true,
    threshold: Int = 3,
    onLoadMore: () -> Unit,
) {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 1 - threshold
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { if (currentEnabled) currentOnLoadMore() }
    }
}

/** Variante para cuadrículas. */
@Composable
fun InfiniteGridScrollEffect(
    gridState: LazyGridState,
    enabled: Boolean = true,
    threshold: Int = 6,
    onLoadMore: () -> Unit,
) {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 1 - threshold
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { if (currentEnabled) currentOnLoadMore() }
    }
}
