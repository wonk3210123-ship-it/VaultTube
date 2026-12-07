package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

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
 * que se pueda saltar sin deslizar.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SectionBottomBar(
    section: AppSection,
    items: List<SectionBarItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            NavigationBarItem(
                selected = selected,
                onClick = { onItemSelected(index) },
                icon = {
                    // El long-press va en el icono y no en el item: NavigationBarItem
                    // solo expone onClick, y envolver el item entero anularia el
                    // indicador de seleccion.
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier
                            .size(24.dp)
                            .combinedClickable(
                                onClick = { onItemSelected(index) },
                                onLongClick = onLongPress,
                            ),
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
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
