package com.mohamedaminelouati.oplayer.ui.common

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * VT-435: respeta la escala de animaciones del sistema.
 *
 * Android no expone un interruptor "reducir movimiento" como tal; la forma
 * documentada de detectarlo es `ANIMATOR_DURATION_SCALE == 0`, que es lo que
 * ponen las opciones de desarrollador y los modos de ahorro de algunos
 * fabricantes. Con la escala a 0 el sistema no anima nada, asi que la app
 * tampoco debe hacerlo.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    }
}

/** Duracion efectiva de una animacion: 0 si el sistema pide no animar. */
fun reducedDuration(reduceMotion: Boolean, durationMs: Int): Int =
    if (reduceMotion) 0 else durationMs
