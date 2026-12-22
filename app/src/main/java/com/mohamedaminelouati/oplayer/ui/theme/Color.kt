package com.mohamedaminelouati.oplayer.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Identidad SpotyRip (SOL-057 / SOL-058).
 *
 * Tres anclas de la paleta:
 *   Bordo  #6C151E  -> acentos, contenedores y portadas
 *   Green  #0F3D3A  -> superficies, tarjetas y paneles
 *   Cream  #F5DABF  -> texto, botones y estados activos
 *
 * Los derivados (tinta #071A18, bordo profundo #4A0E15 y green profundo #0A2826)
 * solo se usan como fondo/sombra/separacion. Todos los pares de texto que la app
 * usa por defecto cumplen contraste AA (>= 4.5:1).
 */
object VaultPalette {
    // --- Anclas ---
    val Bordo = Color(0xFF6C151E)
    val Green = Color(0xFF0F3D3A)
    val Cream = Color(0xFFF5DABF)

    // --- Derivados ---
    val Ink = Color(0xFF071A18)
    val BordoDeep = Color(0xFF4A0E15)
    val GreenDeep = Color(0xFF0A2826)

    // --- Oscuro ---
    val PrimaryDark = Cream
    val OnPrimaryDark = BordoDeep
    val PrimaryContainerDark = Bordo
    val OnPrimaryContainerDark = Cream

    val SecondaryDark = Cream
    val OnSecondaryDark = BordoDeep
    val SecondaryContainerDark = Green
    val OnSecondaryContainerDark = Cream

    val TertiaryDark = Cream
    val OnTertiaryDark = BordoDeep
    val TertiaryContainerDark = Green
    val OnTertiaryContainerDark = Cream

    val BackgroundDark = Ink
    val SurfaceDark = Ink
    val OnSurfaceDark = Cream
    val SurfaceVariantDark = Green
    val OnSurfaceVariantDark = Color(0xFFD8C2A8)
    val OutlineDark = Color(0xFF9A8670)
    val OutlineVariantDark = Color(0xFF35504A)

    val SurfaceContainerLowestDark = Color(0xFF041110)
    val SurfaceContainerLowDark = Color(0xFF0A2422)
    val SurfaceContainerDark = Color(0xFF0D2F2C)
    val SurfaceContainerHighDark = Green
    val SurfaceContainerHighestDark = Color(0xFF174845)

    val InverseSurfaceDark = Cream
    val InverseOnSurfaceDark = Ink
    val InversePrimaryDark = Bordo

    // --- Claro ---
    val PrimaryLight = Bordo
    val OnPrimaryLight = Cream
    val PrimaryContainerLight = Color(0xFFEAD1B5)
    val OnPrimaryContainerLight = BordoDeep

    val SecondaryLight = Green
    val OnSecondaryLight = Cream
    val SecondaryContainerLight = Green
    val OnSecondaryContainerLight = Cream

    val TertiaryLight = Green
    val OnTertiaryLight = Cream
    val TertiaryContainerLight = Bordo
    val OnTertiaryContainerLight = Cream

    val BackgroundLight = Cream
    val SurfaceLight = Cream
    val OnSurfaceLight = Ink
    val SurfaceVariantLight = Color(0xFFECD3B7)
    val OnSurfaceVariantLight = Color(0xFF4E4032)
    val OutlineLight = Color(0xFF7A6A58)
    val OutlineVariantLight = Color(0xFFCDB69B)

    val SurfaceContainerLowestLight = Color(0xFFFBEDDD)
    val SurfaceContainerLowLight = Color(0xFFF8E5CF)
    val SurfaceContainerLight = Color(0xFFF3DCC3)
    val SurfaceContainerHighLight = Color(0xFFEDD3B8)
    val SurfaceContainerHighestLight = Color(0xFFE6CBAD)

    val InverseSurfaceLight = Ink
    val InverseOnSurfaceLight = Cream
    val InversePrimaryLight = Cream

    // --- Error real, separado del acento ---
    val ErrorDark = Color(0xFFF05252)
    val OnErrorDark = Color(0xFF3D0000)
    val ErrorContainerDark = Color(0xFF5C151A)
    val OnErrorContainerDark = Color(0xFFFFDAD6)

    val ErrorLight = Color(0xFFBA1A1A)
    val OnErrorLight = Color(0xFFFFFFFF)
    val ErrorContainerLight = Color(0xFFFFDAD6)
    val OnErrorContainerLight = Color(0xFF410002)
}

// Alias heredados: se mantienen para no romper las referencias existentes del fork.
val OmegaOrange = VaultPalette.PrimaryDark
val OmegaBlue = VaultPalette.SecondaryDark
val OmegaBlack = VaultPalette.SurfaceDark
val OmegaDarkGrey = VaultPalette.SurfaceVariantDark

val PrimaryDark = VaultPalette.PrimaryDark
val OnPrimaryDark = VaultPalette.OnPrimaryDark
val PrimaryContainerDark = VaultPalette.PrimaryContainerDark
val OnPrimaryContainerDark = VaultPalette.OnPrimaryContainerDark

val SecondaryDark = VaultPalette.SecondaryDark
val OnSecondaryDark = VaultPalette.OnSecondaryDark
val SecondaryContainerDark = VaultPalette.SecondaryContainerDark
val OnSecondaryContainerDark = VaultPalette.OnSecondaryContainerDark

val SurfaceDark = VaultPalette.SurfaceDark
val OnSurfaceDark = VaultPalette.OnSurfaceDark
val SurfaceVariantDark = VaultPalette.SurfaceVariantDark
val OnSurfaceVariantDark = VaultPalette.OnSurfaceVariantDark

val PrimaryLight = VaultPalette.PrimaryLight
val OnPrimaryLight = VaultPalette.OnPrimaryLight
val PrimaryContainerLight = VaultPalette.PrimaryContainerLight
val OnPrimaryContainerLight = VaultPalette.OnPrimaryContainerLight

val SecondaryLight = VaultPalette.SecondaryLight
val OnSecondaryLight = VaultPalette.OnSecondaryLight
val SecondaryContainerLight = VaultPalette.SecondaryContainerLight
val OnSecondaryContainerLight = VaultPalette.OnSecondaryContainerLight

val SurfaceLight = VaultPalette.SurfaceLight
val OnSurfaceLight = VaultPalette.OnSurfaceLight
val SurfaceVariantLight = VaultPalette.SurfaceVariantLight
val OnSurfaceVariantLight = VaultPalette.OnSurfaceVariantLight

val Error = VaultPalette.ErrorDark
val OnError = VaultPalette.OnErrorDark

const val DefaultDarkPrimaryInt = 0xFFF5DABF.toInt()
const val DefaultDarkSecondaryInt = 0xFFF5DABF.toInt()
const val DefaultLightPrimaryInt = 0xFF6C151E.toInt()
const val DefaultLightSecondaryInt = 0xFF0F3D3A.toInt()

/**
 * Acentos rapidos para el onboarding y la galeria. Empiezan por la paleta
 * SpotyRip y siguen con opciones existentes del selector de temas.
 */
val PresetThemeColors = listOf(
    VaultPalette.Cream,
    VaultPalette.Bordo,
    VaultPalette.Green,
    VaultPalette.BordoDeep,
    Color(0xFF8B5CF6),
    Color(0xFF14B8A6),
    Color(0xFF6366F1),
    Color(0xFFEC4899),
    Color(0xFF0EA5E9),
    Color(0xFF84CC16),
    Color(0xFFF59E0B),
    Color(0xFF94A3B8),
)
