package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeComment
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeVideoAbout
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * F1-B · Página de detalle estilo SnapTube: player arriba, cabecera con canal y
 * Suscribir, barra Descargar 36 dp, capítulos (pendiente) y pestañas
 * Recomendados · Comentarios · Acerca de.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeVideoDetailScreen(
    item: YouTubeItem,
    recommended: List<YouTubeItem>,
    saved: Boolean,
    subscribed: Boolean,
    resolving: Boolean,
    message: String? = null,
    onClose: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onToggleSaved: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onOpenRecommended: (YouTubeItem) -> Unit,
    onDownloadRecommended: (YouTubeItem) -> Unit,
) {
    var tab by remember(item.videoId) { mutableIntStateOf(0) }
    var comments by remember(item.videoId) { mutableStateOf<List<YouTubeComment>>(emptyList()) }
    var commentsLoading by remember(item.videoId) { mutableStateOf(false) }
    var commentsError by remember(item.videoId) { mutableStateOf<String?>(null) }
    var about by remember(item.videoId) { mutableStateOf<YouTubeVideoAbout?>(null) }
    LaunchedEffect(item.videoId, tab) {
        if (tab == 2 && about == null) {
            about = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.videoAbout(item.videoId) }.getOrNull()
            }
        }
    }
    val context = LocalContext.current
    // Decisión de entrevista: el vídeo arranca a reproducir al abrir el detalle.
    LaunchedEffect(item.videoId) { onPlay() }
    LaunchedEffect(item.videoId, tab) {
        if (tab == 1 && comments.isEmpty() && !commentsLoading) {
            commentsLoading = true
            commentsError = null
            val result = withContext(Dispatchers.IO) {
                runCatching { InnerTubeClient.comments(item.videoId) }
            }
            comments = result.getOrDefault(emptyList())
            commentsError = result.exceptionOrNull()?.message
            commentsLoading = false
        }
    }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                )
                val shareUrl = "https://www.youtube.com/watch?v=${item.videoId}"
                fun shareVideo() {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareUrl)
                    }
                    context.startActivity(Intent.createChooser(share, "Compartir vídeo"))
                }
                var showMoreMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más")
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Compartir") },
                            onClick = { showMoreMenu = false; shareVideo() },
                        )
                        DropdownMenuItem(
                            text = { Text("Copiar enlace") },
                            onClick = {
                                showMoreMenu = false
                                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("YouTube", shareUrl))
                                android.widget.Toast.makeText(context, "Enlace copiado", android.widget.Toast.LENGTH_SHORT).show()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Abrir en YouTube") },
                            onClick = {
                                showMoreMenu = false
                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(shareUrl)))
                            },
                        )
                    }
                }
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                item(key = "player") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                            .clickable(enabled = !resolving) { onPlay() },
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Reproducir",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }
                        if (resolving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
                        }
                        item.duration?.let { duration ->
                            Surface(
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                            ) {
                                Text(
                                    text = duration,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
                item(key = "header") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 12.dp)) {
                        if (!message.isNullOrBlank()) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val meta = listOfNotNull(
                            item.channel.takeIf { it.isNotBlank() },
                            item.viewsText?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.channel.trim().take(1).uppercase().ifBlank { "?" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = item.channel.ifBlank { "Canal" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (!item.channelId.isNullOrBlank()) {
                                Button(
                                    onClick = onToggleSubscribe,
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (subscribed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                        contentColor = if (subscribed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary,
                                    ),
                                ) {
                                    Text(if (subscribed) "Siguiendo" else "Suscribir", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = onDownload,
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Descargar", fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    android.widget.Toast.makeText(context, "Inicia sesión en YouTube para dar me gusta", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ThumbUp,
                                    contentDescription = "Me gusta",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    android.widget.Toast.makeText(context, "Inicia sesión en YouTube para valorar", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ThumbDown,
                                    contentDescription = "No me gusta",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = onToggleSaved, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (saved) "Quitar de guardados" else "Guardar",
                                    tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "https://www.youtube.com/watch?v=${item.videoId}")
                                    }
                                    context.startActivity(Intent.createChooser(share, "Compartir vídeo"))
                                },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Compartir",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                item(key = "tabs") {
                    TabRow(selectedTabIndex = tab, modifier = Modifier.padding(top = 8.dp)) {
                        listOf("Recomendados", "Comentarios", "Acerca de").forEachIndexed { index, label ->
                            Tab(
                                selected = tab == index,
                                onClick = { tab = index },
                                text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
                when (tab) {
                    0 -> {
                        if (recommended.isEmpty()) {
                            item(key = "rec_empty") {
                                Text(
                                    text = "No hay recomendaciones por ahora.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                        items(recommended, key = { "rec_${it.stableKey}" }) { rec ->
                            DetailRecommendedRow(
                                item = rec,
                                onClick = { onOpenRecommended(rec) },
                                onDownload = { onDownloadRecommended(rec) },
                            )
                        }
                    }
                    1 -> {
                        when {
                            commentsLoading -> item(key = "c_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                                }
                            }
                            commentsError != null -> item(key = "c_error") {
                                Text(
                                    text = "No se pudieron cargar los comentarios.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                            comments.isEmpty() -> item(key = "c_empty") {
                                Text(
                                    text = "Sin comentarios todavía.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                            else -> items(comments) { comment ->
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = comment.author,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    comment.likeCount?.let { likes ->
                                        Text(
                                            text = "♥ $likes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> item(key = "about") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Canal: ${item.channel.ifBlank { "—" }}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            about?.published?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            item.viewsText?.let {
                                Text(text = "Vistas: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            item.duration?.let {
                                Text(text = "Duración: $it", style = MaterialTheme.typography.bodySmall)
                            }
                            if (!item.channelId.isNullOrBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = item.channel.trim().take(1).uppercase().ifBlank { "?" },
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = item.channel.ifBlank { "Canal" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = onToggleSubscribe,
                                        modifier = Modifier.height(36.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    ) {
                                        Text(if (subscribed) "Siguiendo" else "Suscribir", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            val desc = about?.description?.takeIf { it.isNotBlank() }
                            if (desc != null) {
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 16.dp),
                                )
                            } else {
                                Text(
                                    text = "Sin descripción disponible.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRecommendedRow(
    item: YouTubeItem,
    onClick: () -> Unit,
    onDownload: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            item.duration?.let { duration ->
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                ) {
                    Text(
                        text = duration,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = listOfNotNull(
                item.channel.takeIf { it.isNotBlank() },
                item.viewsText?.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onDownload, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Descargar",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
