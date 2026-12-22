package com.mohamedaminelouati.oplayer.ui.theme

import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.view.WindowCompat
import com.mohamedaminelouati.oplayer.data.AppTheme
import com.mohamedaminelouati.oplayer.data.TextTruncationMode
import com.mohamedaminelouati.oplayer.util.findActivity

val TextTruncationMode.maxLines: Int
    get() = when (this) {
        TextTruncationMode.ONE_LINE -> 1
        TextTruncationMode.TWO_LINES -> 2
        TextTruncationMode.THREE_LINES -> 3
        TextTruncationMode.FULL_NAME -> Int.MAX_VALUE
    }

/**
 * Heuristica de pantalla AMOLED: modelos conocidos o densidades muy altas con
 * negros profundos. Se conserva para compatibilidad; la identidad SpotyRip usa
 * tinta #071A18 por defecto.
 */
fun isLikelyAmoledScreen(context: android.content.Context): Boolean {
    val device = "${Build.MANUFACTURER} ${Build.MODEL}".lowercase()
    val knownAmoled = listOf("samsung", "sm-", "pixel", "oneplus", "xiaomi", "redmi", "poco", "oppo", "vivo")
    if (knownAmoled.any { device.contains(it) } && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return true
    }
    val wm = context.getSystemService(android.content.Context.WINDOW_SERVICE) as? WindowManager
    val metrics = DisplayMetrics()
    @Suppress("DEPRECATION")
    wm?.defaultDisplay?.getRealMetrics(metrics)
    val ppi = if (metrics.xdpi > 0f) metrics.xdpi else 0f
    return ppi >= 380f
}

val TextTruncationMode.overflow: TextOverflow
    get() = when (this) {
        TextTruncationMode.ONE_LINE,
        TextTruncationMode.TWO_LINES,
        TextTruncationMode.THREE_LINES -> TextOverflow.Ellipsis
        TextTruncationMode.FULL_NAME -> TextOverflow.Clip
    }

val LocalTextTruncationMode = compositionLocalOf { TextTruncationMode.TWO_LINES }
val LocalSavePositionOnQuit = compositionLocalOf { true }
val LocalShowHistoryDate = compositionLocalOf { true }
val LocalPlaybackProgress = compositionLocalOf { emptyMap<String, Float>() }

/** SOL-058: el color de portada es opcional y viene apagado de fabrica. */
val LocalArtworkColorsEnabled = compositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = VaultPalette.PrimaryDark,
    onPrimary = VaultPalette.OnPrimaryDark,
    primaryContainer = VaultPalette.PrimaryContainerDark,
    onPrimaryContainer = VaultPalette.OnPrimaryContainerDark,
    secondary = VaultPalette.SecondaryDark,
    onSecondary = VaultPalette.OnSecondaryDark,
    secondaryContainer = VaultPalette.SecondaryContainerDark,
    onSecondaryContainer = VaultPalette.OnSecondaryContainerDark,
    tertiary = VaultPalette.TertiaryDark,
    onTertiary = VaultPalette.OnTertiaryDark,
    tertiaryContainer = VaultPalette.TertiaryContainerDark,
    onTertiaryContainer = VaultPalette.OnTertiaryContainerDark,
    background = VaultPalette.BackgroundDark,
    onBackground = VaultPalette.OnSurfaceDark,
    surface = VaultPalette.SurfaceDark,
    onSurface = VaultPalette.OnSurfaceDark,
    surfaceVariant = VaultPalette.SurfaceVariantDark,
    onSurfaceVariant = VaultPalette.OnSurfaceVariantDark,
    surfaceContainerLowest = VaultPalette.SurfaceContainerLowestDark,
    surfaceContainerLow = VaultPalette.SurfaceContainerLowDark,
    surfaceContainer = VaultPalette.SurfaceContainerDark,
    surfaceContainerHigh = VaultPalette.SurfaceContainerHighDark,
    surfaceContainerHighest = VaultPalette.SurfaceContainerHighestDark,
    outline = VaultPalette.OutlineDark,
    outlineVariant = VaultPalette.OutlineVariantDark,
    inverseSurface = VaultPalette.InverseSurfaceDark,
    inverseOnSurface = VaultPalette.InverseOnSurfaceDark,
    inversePrimary = VaultPalette.InversePrimaryDark,
    error = VaultPalette.ErrorDark,
    onError = VaultPalette.OnErrorDark,
    errorContainer = VaultPalette.ErrorContainerDark,
    onErrorContainer = VaultPalette.OnErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = VaultPalette.PrimaryLight,
    onPrimary = VaultPalette.OnPrimaryLight,
    primaryContainer = VaultPalette.PrimaryContainerLight,
    onPrimaryContainer = VaultPalette.OnPrimaryContainerLight,
    secondary = VaultPalette.SecondaryLight,
    onSecondary = VaultPalette.OnSecondaryLight,
    secondaryContainer = VaultPalette.SecondaryContainerLight,
    onSecondaryContainer = VaultPalette.OnSecondaryContainerLight,
    tertiary = VaultPalette.TertiaryLight,
    onTertiary = VaultPalette.OnTertiaryLight,
    tertiaryContainer = VaultPalette.TertiaryContainerLight,
    onTertiaryContainer = VaultPalette.OnTertiaryContainerLight,
    background = VaultPalette.BackgroundLight,
    onBackground = VaultPalette.OnSurfaceLight,
    surface = VaultPalette.SurfaceLight,
    onSurface = VaultPalette.OnSurfaceLight,
    surfaceVariant = VaultPalette.SurfaceVariantLight,
    onSurfaceVariant = VaultPalette.OnSurfaceVariantLight,
    surfaceContainerLowest = VaultPalette.SurfaceContainerLowestLight,
    surfaceContainerLow = VaultPalette.SurfaceContainerLowLight,
    surfaceContainer = VaultPalette.SurfaceContainerLight,
    surfaceContainerHigh = VaultPalette.SurfaceContainerHighLight,
    surfaceContainerHighest = VaultPalette.SurfaceContainerHighestLight,
    outline = VaultPalette.OutlineLight,
    outlineVariant = VaultPalette.OutlineVariantLight,
    inverseSurface = VaultPalette.InverseSurfaceLight,
    inverseOnSurface = VaultPalette.InverseOnSurfaceLight,
    inversePrimary = VaultPalette.InversePrimaryLight,
    error = VaultPalette.ErrorLight,
    onError = VaultPalette.OnErrorLight,
    errorContainer = VaultPalette.ErrorContainerLight,
    onErrorContainer = VaultPalette.OnErrorContainerLight,
)

@Composable
fun OMediaPlayerTheme(
    appTheme: AppTheme = AppTheme.DARK,
    dynamicColor: Boolean = false,
    oledBlack: Boolean = false,
    textTruncationMode: TextTruncationMode = TextTruncationMode.TWO_LINES,
    savePositionOnQuit: Boolean = true,
    showHistoryDate: Boolean = true,
    playbackProgressMap: Map<String, Float> = emptyMap(),
    darkPrimaryColor: androidx.compose.ui.graphics.Color = PrimaryDark,
    darkSecondaryColor: androidx.compose.ui.graphics.Color = SecondaryDark,
    lightPrimaryColor: androidx.compose.ui.graphics.Color = PrimaryLight,
    lightSecondaryColor: androidx.compose.ui.graphics.Color = SecondaryLight,
    artworkPrimary: androidx.compose.ui.graphics.Color? = null,
    artworkSecondary: androidx.compose.ui.graphics.Color? = null,
    artworkColorsEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (appTheme) {
        AppTheme.SYSTEM -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }

    val effDarkPrimary = artworkPrimary ?: darkPrimaryColor
    val effDarkSecondary = artworkSecondary ?: darkSecondaryColor
    val effLightPrimary = artworkPrimary ?: lightPrimaryColor
    val effLightSecondary = artworkSecondary ?: lightSecondaryColor

    val customDarkScheme = DarkColorScheme.copy(
        primary = effDarkPrimary,
        onPrimary = if (effDarkPrimary.luminance() > 0.5f) VaultPalette.BordoDeep else Color.White,
        secondary = effDarkSecondary,
        onSecondary = if (effDarkSecondary.luminance() > 0.5f) VaultPalette.BordoDeep else Color.White,
    )

    val customLightScheme = LightColorScheme.copy(
        primary = effLightPrimary,
        onPrimary = if (effLightPrimary.luminance() > 0.5f) VaultPalette.BordoDeep else Color.White,
        secondary = effLightSecondary,
        onSecondary = if (effLightSecondary.luminance() > 0.5f) VaultPalette.BordoDeep else Color.White,
    )

    val rawColorScheme = when {
        artworkPrimary != null && artworkColorsEnabled -> if (darkTheme) customDarkScheme else customLightScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> customDarkScheme
        else -> customLightScheme
    }
    val oledScheme = if (oledBlack && darkTheme) {
        rawColorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceContainer = Color.Black,
            surfaceContainerHigh = VaultPalette.GreenDeep,
            surfaceContainerHighest = VaultPalette.GreenDeep,
        )
    } else {
        rawColorScheme
    }
    val colorScheme = oledScheme.copy(
        error = if (darkTheme) VaultPalette.ErrorDark else VaultPalette.ErrorLight,
        onError = if (darkTheme) VaultPalette.OnErrorDark else VaultPalette.OnErrorLight,
        errorContainer = if (darkTheme) VaultPalette.ErrorContainerDark else VaultPalette.ErrorContainerLight,
        onErrorContainer = if (darkTheme) VaultPalette.OnErrorContainerDark else VaultPalette.OnErrorContainerLight,
    )

    CompositionLocalProvider(
        LocalTextTruncationMode provides textTruncationMode,
        LocalSavePositionOnQuit provides savePositionOnQuit,
        LocalShowHistoryDate provides showHistoryDate,
        LocalPlaybackProgress provides playbackProgressMap,
        LocalArtworkColorsEnabled provides artworkColorsEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = !darkTheme
            windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
