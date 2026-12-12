package com.mohamedaminelouati.oplayer.ui.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.data.model.FolderNode

private data class CollectionEntry(
    val name: String,
    val count: Int,
    val tracks: List<AudioModel> = emptyList(),
)

@Composable
internal fun FolderCollections(
    videoFolders: List<FolderNode>,
    audioFolders: List<FolderNode>,
    onOpenVideoFolder: (FolderNode) -> Unit,
    onOpenAudioFolder: (FolderNode) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (videoFolders.isNotEmpty()) {
            item { CollectionHeader("Carpetas de vídeos") }
            items(videoFolders, key = { "video_${it.path}" }) { folder ->
                CollectionRow(Icons.Default.Folder, folder.name, "${folder.videoCount} elementos") {
                    onOpenVideoFolder(folder)
                }
            }
        }
        if (audioFolders.isNotEmpty()) {
            item { CollectionHeader("Carpetas de audio") }
            items(audioFolders, key = { "audio_${it.path}" }) { folder ->
                CollectionRow(Icons.Default.Folder, folder.name, "${folder.videoCount} elementos") {
                    onOpenAudioFolder(folder)
                }
            }
        }
        if (videoFolders.isEmpty() && audioFolders.isEmpty()) {
            item { EmptyCollection("No hay carpetas") }
        }
    }
}

@Composable
internal fun ArtistCollections(audios: List<AudioModel>, onPlay: (List<AudioModel>) -> Unit) {
    val entries = remember(audios) { audios.groupedBy { it.artist } }
    CollectionList("Artistas", entries, Icons.Default.Person, onPlay)
}

@Composable
internal fun AlbumCollections(audios: List<AudioModel>, onPlay: (List<AudioModel>) -> Unit) {
    val entries = remember(audios) { audios.groupedBy { it.album } }
    CollectionList("Álbumes", entries, Icons.Default.MusicNote, onPlay)
}

@Composable
private fun CollectionList(
    title: String,
    entries: List<CollectionEntry>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onPlay: (List<AudioModel>) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { CollectionHeader(title) }
        if (entries.isEmpty()) {
            item { EmptyCollection("Todavía no hay $title") }
        } else {
            items(entries, key = { it.name }) { entry ->
                CollectionRow(icon, entry.name, "${entry.count} canciones") { onPlay(entry.tracks) }
            }
        }
    }
}

private fun List<AudioModel>.groupedBy(nameOf: (AudioModel) -> String): List<CollectionEntry> =
    groupBy { nameOf(it).trim().ifBlank { "Desconocido" } }
        .map { (name, tracks) -> CollectionEntry(name, tracks.size, tracks) }
        .sortedBy { it.name.lowercase() }

@Composable
private fun CollectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun CollectionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    name: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyCollection(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
