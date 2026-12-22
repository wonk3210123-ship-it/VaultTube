package com.mohamedaminelouati.oplayer.ui.common

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Háptica centralizada: respeta el ajuste del usuario y ofrece atajos para los
 * gestos frecuentes (toque suave, selección y acción destructiva).
 *
 * Vibra con el Vibrator de la app (no con el haptic feedback del sistema), así
 * la vibración queda atribuida a VaultTube y responde al interruptor de Ajustes.
 */
@Composable
fun rememberHaptics(): Haptics {
    val context = LocalContext.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(context) }
    val enabled by prefs.hapticsEnabled.collectAsStateWithLifecycle(initialValue = true)
    return remember(context, enabled) { Haptics(context.applicationContext, enabled) }
}

class Haptics(
    private val context: Context,
    private val enabled: Boolean,
) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private fun buzz(durationMs: Long, amplitude: Int) {
        if (!enabled) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    fun tap() = buzz(18L, 90)

    fun select() = buzz(35L, 140)

    fun warn() = buzz(60L, 200)
}
