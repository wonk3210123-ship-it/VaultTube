package com.mohamedaminelouati.oplayer.media

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SleepTimerController(
    private val scope: CoroutineScope,
    private val onExpire: suspend () -> Unit,
    private val onFade: suspend (Float) -> Unit = {},
) {
    private val _active = MutableStateFlow(false)
    val active: StateFlow<Boolean> = _active.asStateFlow()

    private val _timeLeftMillis = MutableStateFlow(0L)
    val timeLeftMillis: StateFlow<Long> = _timeLeftMillis.asStateFlow()

    private var countdownJob: Job? = null

    /** Segundos de bajada progresiva antes de pausar (30 s por defecto). */
    private val fadeSeconds = 30

    fun start(minutes: Int) {
        countdownJob?.cancel()
        if (minutes <= 0) {
            deactivate()
            return
        }
        _active.value = true
        _timeLeftMillis.value = minutes * 60 * 1000L
        countdownJob = scope.launch {
            var faded = false
            while (_timeLeftMillis.value > 0) {
                delay(1000)
                _timeLeftMillis.value -= 1000
                val left = _timeLeftMillis.value
                if (!faded && left <= fadeSeconds * 1000L) {
                    faded = true
                    // Bajada progresiva en tramos de un segundo.
                    for (step in 1..fadeSeconds) {
                        if (_timeLeftMillis.value <= 0) break
                        runCatching { onFade((1f - step.toFloat() / fadeSeconds).coerceIn(0f, 1f)) }
                        delay(1000)
                        _timeLeftMillis.value = (_timeLeftMillis.value - 1000).coerceAtLeast(0L)
                    }
                    break
                }
            }
            _timeLeftMillis.value = 0
            onExpire()
            _active.value = false
        }
    }

    fun activateWithoutCountdown() {
        countdownJob?.cancel()
        _active.value = true
        _timeLeftMillis.value = 0
    }

    fun deactivate() {
        countdownJob?.cancel()
        _active.value = false
        _timeLeftMillis.value = 0
    }
}
