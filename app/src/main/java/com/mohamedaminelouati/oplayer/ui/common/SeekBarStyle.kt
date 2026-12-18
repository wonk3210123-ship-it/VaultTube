package com.mohamedaminelouati.oplayer.ui.common

/**
 * Estilos de barra de progreso.
 *
 * Los tres primeros existen desde antes y se conservan tal cual. Los efectos
 * animados (agua, fuego, electricidad, gases y humo) se implementan en la fase 9
 * del plan; aqui solo se declara su contrato para que la preferencia sea tipada y
 * los valores guardados sean estables.
 */
enum class SeekBarStyle(val key: String) {
    LINE("line"),
    DOTS("dots"),
    WAVE("wave"),
    WATER("water"),
    FIRE("fire"),
    ELECTRIC("electric"),
    GAS("gas"),
    SMOKE("smoke");

    val isAnimatedEffect: Boolean
        get() = this == WATER || this == FIRE || this == ELECTRIC || this == GAS || this == SMOKE

    companion object {
        fun fromKey(key: String?): SeekBarStyle =
            entries.firstOrNull { it.key == key } ?: LINE
    }
}

enum class SeekBarPreset(
    val key: String,
    val style: SeekBarStyle,
    val highlightsBuffer: Boolean,
    val thin: Boolean = false,
) {
    STANDARD("standard", SeekBarStyle.LINE, false),
    BUFFER("buffer", SeekBarStyle.LINE, true),
    WAVY("wavy", SeekBarStyle.WAVE, false),
    THIN("thin", SeekBarStyle.LINE, false, thin = true),
    ONDULATED("ondulado", SeekBarStyle.WATER, false);

    companion object {
        fun fromKey(key: String?): SeekBarPreset? =
            entries.firstOrNull { it.key == key }
    }
}
