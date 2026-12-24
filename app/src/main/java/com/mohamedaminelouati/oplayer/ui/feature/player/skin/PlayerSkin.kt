package com.mohamedaminelouati.oplayer.ui.feature.player.skin

import androidx.compose.runtime.compositionLocalOf
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens

/**
 * Piel visual del reproductor.
 *
 * Las tres comparten el mismo estado de reproduccion y las mismas acciones: solo
 * cambia la jerarquia visual. La preferencia se guarda como [key] en DataStore.
 */
enum class PlayerSkin(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    GLASS(
        key = "glass",
        label = "Glass Spatial",
        subtitle = "Cristal, resplandor cian y onda iluminada",
    ),
    EDITORIAL(
        key = "editorial",
        label = "Editorial Capsule",
        subtitle = "Carátula con metadatos y cápsula flotante magenta",
    ),
    SWISS(
        key = "swiss",
        label = "Swiss Grid",
        subtitle = "Mate, líneas finas y naranja eléctrico",
    );

    companion object {
        val DEFAULT = GLASS

        fun fromKey(key: String?): PlayerSkin =
            values().firstOrNull { it.key == key } ?: DEFAULT
    }
}

val LocalPlayerSkin = compositionLocalOf { PlayerSkin.DEFAULT }

/** Acento propio de cada piel; lo comparten el reproductor y las vistas previas. */
val PlayerSkin.accentColor: androidx.compose.ui.graphics.Color
    get() = when (this) {
        PlayerSkin.GLASS -> SpotyRipTokens.Cream
        PlayerSkin.EDITORIAL -> SpotyRipTokens.Cream
        PlayerSkin.SWISS -> SpotyRipTokens.Cream
    }
