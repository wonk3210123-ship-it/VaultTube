package com.mohamedaminelouati.oplayer.ui.theme

import android.app.Activity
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
 * Heurística de pantalla AMOLED: modelos conocidos o densidades muy altas con
 * negros profundos. Se usa para activar el negro puro sin preguntar.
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

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = VaultPalette.TertiaryDark,
    onTertiary = VaultPalette.OnTertiaryDark,
    tertiaryContainer = VaultPalette.TertiaryContainerDark,
    onTertiaryContainer = VaultPalette.OnTertiaryContainerDark,
    outline = VaultPalette.OutlineDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = Error,
    onError = OnError
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = VaultPalette.TertiaryLight,
    onTertiary = VaultPalette.OnTertiaryLight,
    tertiaryContainer = VaultPalette.TertiaryContainerLight,
    onTertiaryContainer = VaultPalette.OnTertiaryContainerLight,
    outline = VaultPalette.OutlineLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    error = Error,
    onError = OnError
)

@Composable
fun OMediaPlayerTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    dynamicColor: Boolean = true,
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
        onPrimary = if (effDarkPrimary.luminance() > 0.5f) Color.Black else Color.White,
        primaryContainer = effDarkPrimary.copy(alpha = 0.25f),
        onPrimaryContainer = Color.White,
        secondary = effDarkSecondary,
        onSecondary = if (effDarkSecondary.luminance() > 0.5f) Color.Black else Color.White,
        secondaryContainer = effDarkSecondary.copy(alpha = 0.25f),
        onSecondaryContainer = Color.White
    )

    val customLightScheme = LightColorScheme.copy(
        primary = effLightPrimary,
        onPrimary = if (effLightPrimary.luminance() > 0.5f) Color.Black else Color.White,
        primaryContainer = effLightPrimary.copy(alpha = 0.15f),
        onPrimaryContainer = effLightPrimary,
        secondary = effLightSecondary,
        onSecondary = if (effLightSecondary.luminance() > 0.5f) Color.Black else Color.White,
        secondaryContainer = effLightSecondary.copy(alpha = 0.15f),
        onSecondaryContainer = effLightSecondary
    )

    val rawColorScheme = when {
        artworkPrimary != null -> if (darkTheme) customDarkScheme else customLightScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> customDarkScheme
        else -> customLightScheme
    }
    val oledScheme = if (oledBlack && darkTheme) {
        (if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) rawColorScheme else customDarkScheme)
            .copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceVariant = Color(0xFF0A0A0A),
                surfaceContainer = Color.Black,
                surfaceContainerLow = Color(0xFF050505),
                surfaceContainerHigh = Color(0xFF111111),
                surfaceContainerHighest = Color(0xFF161616),
            )
    } else {
        rawColorScheme
    }
    // El color de error ya no se sobrescribe con el acento: los errores tienen que
    // leerse como errores. Solo se ajusta el onError si el esquema dinamico lo deja
    // con poco contraste sobre el fondo oscuro.
    val colorScheme = oledScheme.copy(
        error = if (darkTheme) VaultPalette.ErrorDark else VaultPalette.ErrorLight,
        onError = if (darkTheme) VaultPalette.OnErrorDark else VaultPalette.OnErrorLight,
    )

    CompositionLocalProvider(
        LocalTextTruncationMode provides textTruncationMode,
        LocalSavePositionOnQuit provides savePositionOnQuit,
        LocalShowHistoryDate provides showHistoryDate,
        LocalPlaybackProgress provides playbackProgressMap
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