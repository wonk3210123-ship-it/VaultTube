package com.mohamedaminelouati.oplayer.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Selector de las cuatro secciones, que se abre con long-press en la barra
 * inferior. Existe para que se pueda cambiar de seccion sin deslizar.
 */
@OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
)
@Composable
fun SectionSwitcherSheet(
    current: AppSection,
    onSelect: (AppSection) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            Text(
                text = "Ir a",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            AppSection.paged.forEach { section ->
                ListItem(
                    headlineContent = {
                        Text(
                            text = section.label,
                            fontWeight = if (section == current) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = sectionIcon(section),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = if (section == current) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    supportingContent = {
                        if (section == current) {
                            Text("Estás aquí", style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    modifier = Modifier.clickable { onSelect(section) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun sectionIcon(section: AppSection): ImageVector = when (section) {
    AppSection.PLAYER -> Icons.Default.PlayArrow
    AppSection.YOUTUBE -> Icons.Default.SmartDisplay
    AppSection.YOUTUBE_MUSIC -> Icons.Default.MusicNote
    AppSection.MY_MUSIC -> Icons.Default.Person
    AppSection.SETTINGS -> Icons.Default.PlayArrow
}
