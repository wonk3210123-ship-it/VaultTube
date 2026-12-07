package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Puerta que decide si el swipe horizontal puede cambiar de seccion.
 *
 * Sin esto, el gesto global chocaria con los pagers internos: las pestanas de la
 * biblioteca, el pager vertical de Shorts, las historias de Mi musica y el cover
 * flow. Regla: el swipe global solo actua en la raiz de cada seccion.
 */
class SectionScrollGate {
    var enabled by mutableStateOf(true)
}

val LocalSectionScrollGate = compositionLocalOf<SectionScrollGate?> { null }

/**
 * Cede o devuelve el gesto segun el estado de la pantalla. El `onDispose` siempre
 * restaura la puerta, para que ninguna pantalla la deje bloqueada al salir.
 */
@Composable
fun GateSectionSwipe(blocked: Boolean) {
    val gate = LocalSectionScrollGate.current ?: return
    DisposableEffect(blocked) {
        gate.enabled = !blocked
        // Al salir se devuelve el gesto SIEMPRE: es mejor que el swipe funcione de
        // mas que dejarlo bloqueado por un onDispose que no se ejecuto.
        onDispose { gate.enabled = true }
    }
}

/** Crea la puerta una sola vez por sesion de pantalla principal. */
@Composable
fun rememberSectionScrollGate(): SectionScrollGate = remember { SectionScrollGate() }
