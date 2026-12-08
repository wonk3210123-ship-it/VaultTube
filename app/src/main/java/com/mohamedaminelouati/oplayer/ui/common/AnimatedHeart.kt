package com.mohamedaminelouati.oplayer.ui.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.R

/**
 * VT-512: corazon de favorito con rebote.
 *
 * El mismo boton se usa en el reproductor, en el mini reproductor y en las filas
 * de listas. El `onCheckedChange` recibe el estado nuevo, no el actual, para que
 * quien lo conecte no tenga que invertirlo.
 */
@Composable
fun AnimatedHeart(
    isFavorite: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 26,
    activeColor: Color = MaterialTheme.colorScheme.error,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1f,
        animationSpec = if (reduceMotion) spring(stiffness = Spring.StiffnessHigh) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "heartScale",
    )
    val interaction = remember { MutableInteractionSource() }

    Icon(
        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = stringResource(
            if (isFavorite) R.string.action_remove_favorite else R.string.action_add_favorite,
        ),
        tint = if (isFavorite) activeColor else inactiveColor,
        modifier = modifier
            .size(size.dp)
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Checkbox,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(!isFavorite)
            },
    )
}
