package com.mohamedaminelouati.oplayer.ui.theme.spotirip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Kit de componentes de presentacion SpotyRip (SOL-059, fase F2').
 *
 * Solo estilos: ningun componente guarda estado ni conoce viewmodels. El color sale
 * siempre de [SpotyRipTokens] o de MaterialTheme.colorScheme, nunca de un hex suelto.
 * La interaccion (click, long-press) la pone quien usa el componente con su Modifier.
 */

/** Titulo de pantalla con subtitulo opcional y hueco para una accion a la derecha. */
@Composable
fun SpotyScreenTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceMd),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SpotyRipTokens.ScreenTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = SpotyRipTokens.Meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

/** Cabecera de seccion: etiqueta en caja alta, contador opcional y accion opcional. */
@Composable
fun SpotySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    uppercase: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceSm),
    ) {
        Text(
            text = if (uppercase) title.uppercase() else title,
            style = SpotyRipTokens.Eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (count != null) {
            Text(
                text = count,
                style = SpotyRipTokens.Meta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        if (trailing != null) trailing()
    }
}

/** Chip de filtro o de pestana. */
@Composable
fun SpotyChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = SpotyRipTokens.PillShape,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = SpotyRipTokens.SpaceMd,
                vertical = 7.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceXs),
        ) {
            if (leading != null) leading()
            Text(
                text = label,
                style = SpotyRipTokens.CardTitle,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Tarjeta de portada para cuadriculas: caratula cuadrada, titulo y meta. */
@Composable
fun SpotyMediaCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    cover: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceXs),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(SpotyRipTokens.CoverShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            if (cover != null) cover()
        }
        Text(
            text = title,
            style = SpotyRipTokens.CardTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = SpotyRipTokens.Meta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Cuadricula de tarjetas: reparte [itemCount] celdas en [columns] columnas iguales. */
@Composable
fun SpotyMediaGrid(
    itemCount: Int,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    spacing: Dp = SpotyRipTokens.SpaceMd,
    content: @Composable (Int) -> Unit,
) {
    if (itemCount <= 0 || columns <= 0) return
    val rows = (itemCount + columns - 1) / columns
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                repeat(columns) { column ->
                    val index = row * columns + column
                    if (index < itemCount) {
                        Box(modifier = Modifier.weight(1f)) { content(index) }
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Fila de lista: hueco para caratula o icono, titulo y meta, y hueco final. */
@Composable
fun SpotyListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    container: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (container) {
                    Modifier
                        .clip(SpotyRipTokens.RowShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = if (container) SpotyRipTokens.SpaceMd else 0.dp,
                vertical = SpotyRipTokens.SpaceSm,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpotyRipTokens.SpaceMd),
    ) {
        if (leading != null) leading()
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SpotyRipTokens.CardTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = SpotyRipTokens.Meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

/** Contenedor del mini reproductor sobre la barra inferior. */
@Composable
fun SpotyDock(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SpotyRipTokens.DockShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = SpotyRipTokens.ElevationDock,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        content()
    }
}

/** Contenedor de la barra de navegacion inferior; fija o flotante. */
@Composable
fun SpotyNavigationBar(
    modifier: Modifier = Modifier,
    floating: Boolean = false,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = if (floating) SpotyRipTokens.NavBarFloatingShape else SpotyRipTokens.NavBarShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = SpotyRipTokens.ElevationNavBar,
        shadowElevation = if (floating) 10.dp else SpotyRipTokens.ElevationFlat,
    ) {
        content()
    }
}
