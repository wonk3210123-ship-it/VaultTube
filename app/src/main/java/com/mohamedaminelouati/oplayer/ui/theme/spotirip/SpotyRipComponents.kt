package com.mohamedaminelouati.oplayer.ui.theme.spotirip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedaminelouati.oplayer.ui.theme.Figtree
import com.mohamedaminelouati.oplayer.ui.theme.VaultPalette

/**
 * Tokens y componentes de presentacion SpotyRip (SOL-058).
 * Solo estilos: no contienen logica de negocio ni estado.
 */
object SpotyRipTokens {
    val Bordo: Color = VaultPalette.Bordo
    val Green: Color = VaultPalette.Green
    val Cream: Color = VaultPalette.Cream
    val Ink: Color = VaultPalette.Ink
    val BordoDeep: Color = VaultPalette.BordoDeep
    val GreenDeep: Color = VaultPalette.GreenDeep
    val SurfaceVariantLight: Color = VaultPalette.SurfaceVariantLight

    val PillShape = RoundedCornerShape(50)
    val CardShape = RoundedCornerShape(22.dp)
    val CoverShape = RoundedCornerShape(14.dp)
    val RowShape = RoundedCornerShape(18.dp)
    val DockShape = RoundedCornerShape(24.dp)
    val NavBarShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val NavBarFloatingShape = RoundedCornerShape(28.dp)

    val SpaceXs: Dp = 4.dp
    val SpaceSm: Dp = 8.dp
    val SpaceMd: Dp = 12.dp
    val SpaceLg: Dp = 16.dp
    val SpaceXl: Dp = 24.dp

    val ElevationFlat: Dp = 0.dp
    val ElevationDock: Dp = 6.dp
    val ElevationNavBar: Dp = 3.dp
    val ElevationCard: Dp = 2.dp

    /** Medidas del mockup SpotyRip (SOL-060 etapa B). */
    val RecentCircleSize: Dp = 54.dp
    val LibraryCoverSize: Dp = 47.dp
    val IconSize: Dp = 27.dp
    val CategoryHeight: Dp = 66.dp
    val SwitchWidth: Dp = 28.dp
    val SwitchHeight: Dp = 16.dp
    val ProgressBarHeight: Dp = 3.dp

    /** Escala Figtree propia de los componentes SpotyRip. */
    val Eyebrow = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 1.6.sp,
    )
    val ScreenTitle = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    )
    val CardTitle = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val Meta = TextStyle(
        fontFamily = Figtree,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
    )
}

/** Pastilla de marca que identifica SpotyRip en cabeceras de seccion. */
@Composable
fun SpotyBrandPill(
    label: String = "SpotyRip",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer, SpotyRipTokens.PillShape)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), SpotyRipTokens.PillShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(SpotyRipTokens.Green, CircleShape)
                .border(1.dp, SpotyRipTokens.Cream, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
