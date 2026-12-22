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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val PillShape = RoundedCornerShape(50)
    val CardShape = RoundedCornerShape(22.dp)
    val CoverShape = RoundedCornerShape(14.dp)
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
