package com.mohamedaminelouati.oplayer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mohamedaminelouati.oplayer.R

/**
 * Figtree (SIL Open Font License 1.1): sans geometrica de la identidad SpotyRip.
 * Pesos empaquetados en res/font/figtree_*.ttf.
 */
val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold),
    Font(R.font.figtree_extrabold, FontWeight.ExtraBold),
    Font(R.font.figtree_black, FontWeight.Black),
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Black,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

/**
 * Estilo para tiempos, contadores y porcentajes: numeros de ancho fijo
 * (tnum) para que el texto no salte al cambiar de segundo o de cifra.
 */
val TabularNumbers = TextStyle(
    fontFamily = Figtree,
    fontFeatureSettings = "tnum",
    fontWeight = FontWeight.Medium,
)

/**
 * Escalera tipografica expresiva, para las historias de Mi musica (fase 11).
 * Se separa de MaterialTheme.Typography a proposito: estos estilos rompen la
 * escala normal y solo deben usarse en pantallas a sangre.
 */
object DisplayType {
    /** Cifras gigantes: "1.284", "42 000". */
    val heroNumber = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Black,
        fontSize = 150.sp,
        lineHeight = 128.sp,
        letterSpacing = (-6).sp,
        fontFeatureSettings = "tnum",
    )

    /** Una palabra a tamano poster: "RECUERDOS". */
    val posterTitle = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Black,
        fontSize = 96.sp,
        lineHeight = 88.sp,
        letterSpacing = (-4).sp,
    )

    /** Etiqueta de capitulo en caja alta: "TU ARTISTA #1". */
    val chapterTag = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 2.sp,
    )

    /** Linea de creditos del cierre. */
    val creditsLine = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
    )
}

/** Formatea cifras grandes como "1,2 mil" o "42 000", nunca "1234". */
fun formatCompactCount(value: Int): String = when {
    value < 1_000 -> value.toString()
    value < 1_000_000 -> {
        val thousands = value / 1000.0
        val rounded = kotlin.math.round(thousands * 10) / 10
        if (rounded % 1.0 == 0.0) "${rounded.toInt()} mil"
        else "${rounded.toString().replace('.', ',')} mil"
    }
    else -> {
        val millions = value / 1_000_000.0
        val rounded = kotlin.math.round(millions * 10) / 10
        "${rounded.toString().replace('.', ',')} M"
    }
}
