package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Háptica centralizada: respeta el ajuste del usuario y ofrece atajos para los
 * gestos frecuentes (toque suave, selección y acción destructiva).
 */
@Composable
fun rememberHaptics(): Haptics {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = remember { com.mohamedaminelouati.oplayer.data.ThemePreferences(context) }
    val enabled by prefs.hapticsEnabled.collectAsStateWithLifecycle(initialValue = true)
    return remember(haptic, enabled) { Haptics(haptic, enabled) }
}

class Haptics(
    private val feedback: androidx.compose.ui.hapticfeedback.HapticFeedback,
    private val enabled: Boolean,
) {
    fun tap() {
        if (enabled) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun select() {
        if (enabled) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun warn() {
        if (enabled) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}
