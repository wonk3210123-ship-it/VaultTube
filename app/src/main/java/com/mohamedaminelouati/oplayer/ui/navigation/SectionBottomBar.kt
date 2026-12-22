package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.ThemePreferences
import com.mohamedaminelouati.oplayer.ui.common.rememberHaptics
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion

/**
 * Un apartado de la barra inferior de una seccion.
 *
 * No navega a otra pantalla: mueve el indice interno de la seccion, que es lo que
 * ya hacian los chips y las pestanas. El swipe y el long-press son los que cambian
 * de seccion.
 */
data class SectionBarItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * Barra inferior propia de cada seccion.
 *
 * Long-press en cualquier apartado abre el selector de las cuatro secciones, para
 * que se pueda saltar sin deslizar. La pildora de la pestana activa se desliza
 * animada al cambiar de indice; el ajuste de Ajustes decide si muestra etiquetas y
 * si flota sobre el area del sistema.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SectionBottomBar(
    section: AppSection,
    items: List<SectionBarItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    val prefs = remember(context) { ThemePreferences(context) }
    val showLabels by prefs.navBarLabels.collectAsStateWithLifecycle(initialValue = true)
    val floating by prefs.navBarFloating.collectAsStateWithLifecycle(initialValue = false)
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberHaptics()

    val bar: @Composable (Modifier) -> Unit = { barModifier ->
        BoxWithConstraints(
            modifier = barModifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val itemWidth = maxWidth / items.size.toFloat()
            val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
            val pillOffset by animateDpAsState(
                targetValue = itemWidth * safeIndex.toFloat(),
                animationSpec = if (reduceMotion) {
                    tween(0)
                } else {
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    )
                },
                label = "sectionTabPill",
            )
            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .combinedClickable(
                                onClick = {
                                    haptics.tap()
                                    onItemSelected(index)
                                },
                                onLongClick = {
                                    haptics.select()
                                    onLongPress()
                                },
                            )
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp),
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (showLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    if (floating) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                bar(Modifier)
            }
        }
    } else {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Box(Modifier.navigationBarsPadding()) {
                bar(Modifier)
            }
        }
    }
}

/** Apartados de cada seccion, con los mismos indices que ya usan sus pantallas. */
fun sectionBarItems(section: AppSection): List<SectionBarItem> = when (section) {
    AppSection.PLAYER -> listOf(
        SectionBarItem("Audios", Icons.Default.MusicNote),
        SectionBarItem("Vídeos", Icons.Default.PlayArrow),
        SectionBarItem("Listas", Icons.Default.MusicNote),
        SectionBarItem("Historial", Icons.Default.History),
    )
    AppSection.YOUTUBE -> listOf(
        SectionBarItem("Inicio", Icons.Default.Home),
        SectionBarItem("Shorts", Icons.Default.PlayArrow),
        SectionBarItem("Suscripciones", Icons.Default.Person),
        SectionBarItem("Historial", Icons.Default.History),
    )
    AppSection.YOUTUBE_MUSIC -> listOf(
        SectionBarItem("Inicio", Icons.Default.Home),
        SectionBarItem("Explorar", Icons.Default.Search),
        SectionBarItem("Artistas", Icons.Default.Person),
        SectionBarItem("Historial", Icons.Default.History),
    )
    AppSection.MY_MUSIC -> listOf(
        SectionBarItem("Resumen", Icons.Default.Person),
        SectionBarItem("Canciones", Icons.Default.MusicNote),
        SectionBarItem("Artistas", Icons.Default.Person),
        SectionBarItem("Recuerdos", Icons.Default.PlayArrow),
    )
    AppSection.SETTINGS -> emptyList()
}

/** Contenedor de la barra con el mini reproductor encima, ya montado en MainActivity. */
@Composable
fun SectionBarContainer(
    section: AppSection,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionBottomBar(
            section = section,
            items = sectionBarItems(section),
            selectedIndex = selectedIndex,
            onItemSelected = onItemSelected,
            onLongPress = onLongPress,
        )
    }
}
