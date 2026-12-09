package com.mohamedaminelouati.oplayer.ui.feature.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Tipo de playlist automatica (bloque 4 de Lark).
 */
enum class SmartPlaylistKind(
    val title: String,
    val icon: ImageVector,
    val accent: Long,
) {
    FAVORITES("Canciones favoritas", Icons.Default.Favorite, 0xFFE0479E),
    RECENT("Recientemente reproducido", Icons.Default.History, 0xFF22D3EE),
    MOST_PLAYED("Más reproducido", Icons.Default.Whatshot, 0xFFFF8A65),
    WITH_LYRICS("Con letras", Icons.Default.Lyrics, 0xFF9D4EDD),
}

/** Datos minimos para pintar la tarjeta. */
data class SmartPlaylistPreview(
    val kind: SmartPlaylistKind,
    val count: Int,
    val artworkUris: List<String>,
    val trackTitles: List<String>,
)

/**
 * Tarjeta grande con caratula collage 2x2, contador y 2 pistas de vista previa.
 * Replica el patron de Playlists de Lark con diseno propio.
 */
@Composable
fun SmartPlaylistCard(
    preview: SmartPlaylistPreview,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(preview.kind.accent).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                if (preview.artworkUris.isEmpty()) {
                    Icon(
                        imageVector = preview.kind.icon,
                        contentDescription = null,
                        tint = Color(preview.kind.accent),
                        modifier = Modifier.size(36.dp),
                    )
                } else {
                    CollageArtwork(uris = preview.artworkUris.take(4))
                }
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(preview.kind.accent).copy(alpha = 0.10f))
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preview.kind.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${preview.count} pistas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                preview.trackTitles.take(2).forEach { rawTitle ->
                    val title = com.mohamedaminelouati.oplayer.util.MetadataCleaner
                        .clean(rawTitle, "Pista sin título")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 1.dp),
                    ) {
                        Icon(
                            imageVector = preview.kind.icon,
                            contentDescription = null,
                            tint = Color(preview.kind.accent).copy(alpha = 0.7f),
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageArtwork(uris: List<String>) {
    if (uris.size == 1) {
        AsyncImage(
            model = uris.first(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.weight(1f)) {
            Cell(uris.getOrNull(0), Modifier.weight(1f))
            Cell(uris.getOrNull(1), Modifier.weight(1f))
        }
        Row(modifier = Modifier.weight(1f)) {
            Cell(uris.getOrNull(2), Modifier.weight(1f))
            Cell(uris.getOrNull(3), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Cell(uri: String?, modifier: Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uri != null) {
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(1f),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
    }
}
