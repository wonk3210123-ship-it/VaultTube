package com.mohamedaminelouati.oplayer.media

import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.util.Log
import com.mohamedaminelouati.oplayer.data.ThemePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EqManager @Inject constructor(
    private val themePreferences: ThemePreferences
) {
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private var equalizer: Equalizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var currentBoostScale: Float = 1.0f
    private var isNormalizationEnabled: Boolean = false
    private var normalizationGainDb: Float = 6.0f

    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    private val _bands = MutableStateFlow<List<EqBand>>(emptyList())
    val bands: StateFlow<List<EqBand>> = _bands.asStateFlow()

    private val _presets = MutableStateFlow<List<String>>(emptyList())
    val presets: StateFlow<List<String>> = _presets.asStateFlow()

    init {
        scope.launch {
            combine(
                themePreferences.audioNormalizationEnabled,
                themePreferences.audioNormalizationDb
            ) { enabled, db ->
                enabled to db
            }.collect { (enabled, db) ->
                isNormalizationEnabled = enabled
                normalizationGainDb = db
                updateLoudnessEnhancer()
            }
        }
    }

    fun setupEqualizer(audioSessionId: Int) {
        if (audioSessionId == 0) return
        val previousBands = _bands.value
        try {
            equalizer?.release()
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = _enabled.value
            }
            if (previousBands.isNotEmpty()) {
                previousBands.forEach { band ->
                    equalizer?.setBandLevel(band.id, band.level)
                }
            }
            loadBands()
            loadPresets()
        } catch (e: Exception) {
            Log.e("EqManager", "Failed to setup Equalizer", e)
        }

        try {
            loudnessEnhancer?.release()
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                applyGain(this)
            }
        } catch (e: Exception) {
            Log.e("EqManager", "Failed to setup LoudnessEnhancer", e)
        }
    }

    private fun applyGain(enhancer: LoudnessEnhancer) {
        val normGainMb = if (isNormalizationEnabled) (normalizationGainDb * 100f).toInt() else 0
        val boostGainMb = if (currentBoostScale > 1.0f) ((currentBoostScale - 1.0f) * 1000f).toInt() else 0
        val totalGainMb = normGainMb + boostGainMb
        enhancer.setTargetGain(totalGainMb)
        enhancer.enabled = totalGainMb > 0
    }

    private fun updateLoudnessEnhancer() {
        val enhancer = loudnessEnhancer ?: return
        try {
            applyGain(enhancer)
        } catch (e: Exception) {
            Log.e("EqManager", "Failed to update LoudnessEnhancer", e)
        }
    }

    /**
     * VT-222 / VT-513: refuerzo hasta 300 %.
     *
     * El LoudnessEnhancer suma decibelios sobre la senal; cada 100 % extra son
     * ~6 dB, asi que 3.0 corresponde a +12 dB. Por encima de 1.0 la UI avisa.
     */
    fun setVolumeBoostScale(scale: Float) {
        currentBoostScale = scale.coerceIn(1.0f, MAX_VOLUME_BOOST)
        updateLoudnessEnhancer()
    }

    fun release() {
        equalizer?.release()
        equalizer = null
        loudnessEnhancer?.release()
        loudnessEnhancer = null
    }

    fun setEnabled(enabled: Boolean) {
        _enabled.value = enabled
        equalizer?.enabled = enabled
    }

    fun setBandLevel(band: Short, level: Short) {
        equalizer?.setBandLevel(band, level)
        val currentBands = _bands.value.toMutableList()
        val index = currentBands.indexOfFirst { it.id == band }
        if (index != -1) {
            currentBands[index] = currentBands[index].copy(level = level)
            _bands.value = currentBands
        }
    }

    fun usePreset(preset: Short) {
        equalizer?.usePreset(preset)
        loadBands()
    }

    /**
     * Presets propios expresados como ganancia relativa por banda (-1..1).
     * Se aplican sobre el rango real que reporte el dispositivo.
     */
    fun applyCustomPreset(name: String) {
        val eq = equalizer ?: return
        val curve = CUSTOM_PRESETS[name] ?: return
        val range = eq.bandLevelRange
        val min = range[0].toFloat()
        val max = range[1].toFloat()
        val bands = _bands.value
        bands.forEachIndexed { index, band ->
            val factor = curve.getOrElse(index) { curve.last() }
            val clamped = factor.coerceIn(-1f, 1f)
            val level = if (clamped >= 0f) {
                (clamped * max).toInt()
            } else {
                (-clamped * min).toInt()
            }
            runCatching { eq.setBandLevel(band.id, level.coerceIn(range[0].toInt(), range[1].toInt()).toShort()) }
        }
        loadBands()
    }

    companion object {
        /** VT-222 / VT-513: tope del refuerzo de volumen (300 %). */
        const val MAX_VOLUME_BOOST = 3.0f

        /** Ganancia en dB del refuerzo; 300 % son +12 dB. */
        fun boostToDecibels(scale: Float): Float =
            20f * kotlin.math.log10(scale.coerceIn(1f, MAX_VOLUME_BOOST))

        /** Perfiles curados: graves, medios y agudos en orden de banda. */
        val CUSTOM_PRESETS: Map<String, List<Float>> = linkedMapOf(
            "Rap" to listOf(0.9f, 0.7f, 0.2f, -0.2f, 0.3f),
            "Rock" to listOf(0.5f, 0.25f, -0.1f, 0.3f, 0.6f),
            "Pop" to listOf(-0.1f, 0.3f, 0.5f, 0.3f, -0.1f),
            "Bajos" to listOf(1.0f, 0.8f, 0.3f, 0.0f, 0.0f),
            "Voz" to listOf(-0.4f, 0.1f, 0.7f, 0.6f, 0.1f),
        )

        val CUSTOM_PRESET_NAMES: List<String> get() = CUSTOM_PRESETS.keys.toList()
    }

    private fun loadBands() {
        val eq = equalizer ?: return
        val numBands = eq.numberOfBands
        val newBands = mutableListOf<EqBand>()
        val range = eq.bandLevelRange
        for (i in 0 until numBands) {
            val band = i.toShort()
            newBands.add(
                EqBand(
                    id = band,
                    centerFreq = eq.getCenterFreq(band),
                    minLevel = range[0],
                    maxLevel = range[1],
                    level = eq.getBandLevel(band)
                )
            )
        }
        _bands.value = newBands
    }

    private fun loadPresets() {
        val eq = equalizer ?: return
        val numPresets = eq.numberOfPresets
        val newPresets = mutableListOf<String>()
        for (i in 0 until numPresets) {
            newPresets.add(eq.getPresetName(i.toShort()))
        }
        _presets.value = newPresets
    }
}

data class EqBand(
    val id: Short,
    val centerFreq: Int,
    val minLevel: Short,
    val maxLevel: Short,
    val level: Short
)
