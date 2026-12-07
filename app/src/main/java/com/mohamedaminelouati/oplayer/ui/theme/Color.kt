package com.mohamedaminelouati.oplayer.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Identidad base de VaultTube.
 *
 * La paleta anterior (naranja #FF5500 sobre azul #38BDF8) venía del fork y no tenía
 * armonía: casi complementarios con la misma luminosidad, lo que produce vibración
 * visual. Esta se calcula en OKLCH con un esquema análogo y un acento complementario:
 *
 *   primario   violeta índigo  H≈272°
 *   secundario cian eléctrico  H≈192°   (análogo, -80°)
 *   terciario  magenta         H≈330°   (análogo, +58°)
 *   error      rojo propio, separado del acento
 *
 * Todos los pares texto/fondo cumplen contraste AA (≥4.5:1) en texto normal.
 */
object VaultPalette {
    // --- Oscuro ---
    val PrimaryDark = Color(0xFF6D5AE6)
    val OnPrimaryDark = Color(0xFFFFFFFF)
    val PrimaryContainerDark = Color(0xFF2E2660)
    val OnPrimaryContainerDark = Color(0xFFD9D4FF)

    val SecondaryDark = Color(0xFF22D3EE)
    val OnSecondaryDark = Color(0xFF00323D)
    val SecondaryContainerDark = Color(0xFF0E3B47)
    val OnSecondaryContainerDark = Color(0xFFA5F3FC)

    val TertiaryDark = Color(0xFFE0479E)
    val OnTertiaryDark = Color(0xFF3D0024)
    val TertiaryContainerDark = Color(0xFF4A1735)
    val OnTertiaryContainerDark = Color(0xFFFFD9EC)

    val SurfaceDark = Color(0xFF0B0B12)
    val OnSurfaceDark = Color(0xFFEDEDF2)
    val SurfaceVariantDark = Color(0xFF1F1F2B)
    val OnSurfaceVariantDark = Color(0xFFA8A8BC)
    val OutlineDark = Color(0xFF46465A)

    // --- Claro ---
    val PrimaryLight = Color(0xFF5B48D9)
    val OnPrimaryLight = Color(0xFFFFFFFF)
    val PrimaryContainerLight = Color(0xFFE4E0FF)
    val OnPrimaryContainerLight = Color(0xFF1A0F5C)

    val SecondaryLight = Color(0xFF0E7490)
    val OnSecondaryLight = Color(0xFFFFFFFF)
    val SecondaryContainerLight = Color(0xFFBFEAF5)
    val OnSecondaryContainerLight = Color(0xFF001F27)

    val TertiaryLight = Color(0xFFB02A72)
    val OnTertiaryLight = Color(0xFFFFFFFF)
    val TertiaryContainerLight = Color(0xFFFFD9EC)
    val OnTertiaryContainerLight = Color(0xFF3D0024)

    val SurfaceLight = Color(0xFFFDFBFF)
    val OnSurfaceLight = Color(0xFF1B1B21)
    val SurfaceVariantLight = Color(0xFFE5E3EC)
    val OnSurfaceVariantLight = Color(0xFF48454F)
    val OutlineLight = Color(0xFF79757F)

    // --- Error real, ya no reutiliza el acento ---
    val ErrorDark = Color(0xFFF05252)
    val OnErrorDark = Color(0xFF3D0000)
    val ErrorLight = Color(0xFFBA1A1A)
    val OnErrorLight = Color(0xFFFFFFFF)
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

const val DefaultDarkPrimaryInt = 0xFF6D5AE6.toInt()
const val DefaultDarkSecondaryInt = 0xFF22D3EE.toInt()
const val DefaultLightPrimaryInt = 0xFF5B48D9.toInt()
const val DefaultLightSecondaryInt = 0xFF0E7490.toInt()

/**
 * Acentos rápidos para el onboarding y la galería. Se generan sobre la misma
 * familia armónica que la identidad, no como colores sueltos.
 */
val PresetThemeColors = listOf(
    VaultPalette.PrimaryDark,      // violeta índigo (por defecto)
    VaultPalette.SecondaryDark,    // cian eléctrico
    VaultPalette.TertiaryDark,     // magenta
    Color(0xFF8B5CF6),             // violeta claro
    Color(0xFF14B8A6),             // turquesa
    Color(0xFF6366F1),             // índigo
    Color(0xFFEC4899),             // rosa
    Color(0xFF0EA5E9),             // azul cielo
    Color(0xFF84CC16),             // lima
    Color(0xFFF59E0B),             // ámbar
    Color(0xFF10B981),             // esmeralda
    Color(0xFF94A3B8),             // gris azulado
)
