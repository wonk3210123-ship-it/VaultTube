package com.mohamedaminelouati.oplayer.ui.feature.downloads

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.DownloadTask
import com.mohamedaminelouati.oplayer.data.DownloadedMedia
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeDownloader
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    onBack: () -> Unit,
    onPlay: (uri: String, isVideo: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember(context) { AppDatabase.getDatabase(context).appDao() }
    val downloads by remember(dao) { dao.getDownloadedMediaFlow() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val tasks by remember(dao) { dao.getDownloadTasksFlow() }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var tab by remember { mutableIntStateOf(0) }
    var onlyInProgress by remember { mutableStateOf(false) }

    val active = tasks.filter {
        it.status == DownloadTask.STATUS_PENDING || it.status == DownloadTask.STATUS_RUNNING
    }
    val musicDownloads = downloads.filter { it.kind == "audio" }
    val videoDownloads = downloads.filter { it.kind != "audio" }
    val musicTasks = tasks.filter {
        it.kind == "audio" && it.status != DownloadTask.STATUS_DONE && it.status != DownloadTask.STATUS_CANCELED
    }
    val videoTasks = tasks.filter {
        it.kind != "audio" && it.status != DownloadTask.STATUS_DONE && it.status != DownloadTask.STATUS_CANCELED
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Descargas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (active.isNotEmpty()) {
                        Text(
                            "${active.size} en curso",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Música") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Vídeos") })
            }

            if (active.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (onlyInProgress) "Mostrando solo descargas en curso" else "Toca para ver solo las descargas en curso",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onlyInProgress = !onlyInProgress }) {
                        Text(if (onlyInProgress) "Ver todas" else "Filtrar")
                    }
                }
            }

            val currentTasks = if (tab == 0) musicTasks else videoTasks
            val currentDownloads = if (tab == 0) musicDownloads else videoDownloads
            val visibleDownloads = if (onlyInProgress) emptyList() else currentDownloads

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (currentTasks.isNotEmpty()) {
                    item(key = "hdr_tasks") {
                        Text(
                            "En curso",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(currentTasks, key = { "task_${it.id}" }) { task ->
                        TaskRow(
                            task = task,
                            onCancel = { YouTubeDownloader.cancel(context, task.id) },
                            onRetry = {
                                scope.launch {
                                    dao.updateDownloadStatus(task.id, DownloadTask.STATUS_PENDING, null)
                                }
                            },
                        )
                    }
                }

                if (visibleDownloads.isNotEmpty()) {
                    item(key = "hdr_done") {
                        Text(
                            "Descargados",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(visibleDownloads, key = { it.uri }) { media ->
                        DownloadRow(
                            media = media,
                            onClick = { onPlay(media.uri, media.kind == "video") },
                            onDelete = {
                                scope.launch {
                                    runCatching { context.contentResolver.delete(android.net.Uri.parse(media.uri), null, null) }
                                    dao.deleteDownloadedMedia(media.uri)
                                }
                            },
                        )
                    }
                }

                if (currentTasks.isEmpty() && visibleDownloads.isEmpty()) {
                    item(key = "empty") {
                        com.mohamedaminelouati.oplayer.ui.common.IllustratedEmptyState(
                            art = com.mohamedaminelouati.oplayer.ui.common.EmptyArt.DOWNLOADS,
                            title = "Sin descargas todavía",
                            message = if (tab == 0) {
                                "Descarga una canción desde YouTube Music y aparecerá aquí."
                            } else {
                                "Descarga un vídeo desde YouTube y aparecerá aquí."
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskRow(
    task: DownloadTask,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
) {
    val running = task.status == DownloadTask.STATUS_RUNNING
    val failed = task.status == DownloadTask.STATUS_FAILED
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.width(72.dp).height(48.dp).clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (task.thumbnailUrl.isNullOrBlank()) {
                        Icon(
                            imageVector = if (task.kind == "video") Icons.Default.SmartDisplay else Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        AsyncImage(
                            model = task.thumbnailUrl,
                            contentDescription = task.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when {
                            failed -> task.error ?: "Error al descargar"
                            running -> "${task.quality} · ${percent(task)}% · ${formatBytes(task.downloadedBytes)} de ${formatBytes(task.sizeBytes)}"
                            else -> "${task.quality} · En espera"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (failed) {
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                } else if (task.status != DownloadTask.STATUS_DONE) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Delete, contentDescription = "Cancelar")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (failed) {
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.error,
                )
            } else {
                LinearProgressIndicator(
                    progress = { if (task.sizeBytes > 0) (task.downloadedBytes.toFloat() / task.sizeBytes) else 0f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun percent(task: DownloadTask): Int =
    if (task.sizeBytes > 0) ((task.downloadedBytes * 100) / task.sizeBytes).toInt().coerceIn(0, 100) else 0

private fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return when {
        bytes <= 0 -> "0 MB"
        mb >= 1024 -> String.format(Locale.US, "%.1f GB", mb / 1024.0)
        mb >= 10 -> "${mb.toInt()} MB"
        else -> String.format(Locale.US, "%.1f MB", mb)
    }
}

@Composable
private fun DownloadRow(
    media: DownloadedMedia,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(112.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (media.thumbnailUrl.isNullOrBlank()) {
                    Icon(
                        imageVector = if (media.kind == "video") Icons.Default.SmartDisplay else Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                } else {
                    AsyncImage(
                        model = media.thumbnailUrl,
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(if (media.kind == "video") "Vídeo" else "Audio")
                        if (media.channel.isNotBlank()) append(" · ${media.channel}")
                        if (media.sizeBytes > 0) append(" · ${formatBytes(media.sizeBytes)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Borrar descarga",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
