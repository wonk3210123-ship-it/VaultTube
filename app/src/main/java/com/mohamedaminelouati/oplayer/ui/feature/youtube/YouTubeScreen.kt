package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.youtube.DownloadKind
import com.mohamedaminelouati.oplayer.data.youtube.DownloadOption
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.NewPipeResolver
import com.mohamedaminelouati.oplayer.data.youtube.StreamResult
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeDownloader
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun YouTubeScreen(
    musicMode: Boolean,
    state: YouTubeSectionState,
    onPlay: (YouTubeItem, String) -> Unit,
    onOpenDownloads: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var downloadTarget by remember { mutableStateOf<YouTubeItem?>(null) }
    var downloadOptions by remember { mutableStateOf<List<DownloadOption>>(emptyList()) }
    var optionsLoading by remember { mutableStateOf(false) }
    var optionsError by remember { mutableStateOf<String?>(null) }
    var selectedOption by remember { mutableStateOf<DownloadOption?>(null) }
    val downloadState by YouTubeDownloader.state.collectAsStateWithLifecycle()

    fun openDownload(item: YouTubeItem) {
        downloadTarget = item
        downloadOptions = emptyList()
        selectedOption = null
        optionsError = null
        optionsLoading = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { NewPipeResolver.listDownloadOptions(item.videoId) }
            }
            optionsLoading = false
            result
                .onSuccess {
                    downloadOptions = it
                    if (it.isEmpty()) optionsError = "Sin formatos disponibles"
                }
                .onFailure {
                    optionsError = it.message ?: "No se pudieron leer las calidades"
                }
        }
    }

    fun search() {
        val term = state.query.trim()
        if (term.isEmpty() || state.isLoading) return
        state.isLoading = true
        state.message = null
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (musicMode) InnerTubeClient.searchMusic(term)
                    else InnerTubeClient.searchVideos(term)
                }
                state.items = result
                if (result.isEmpty()) state.message = "Sin resultados"
            } catch (t: Throwable) {
                state.message = t.message ?: "No se pudo conectar con YouTube"
            } finally {
                state.isLoading = false
            }
        }
    }

    fun play(item: YouTubeItem) {
        if (state.resolvingId != null) return
        state.resolvingId = item.videoId
        state.message = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                InnerTubeClient.resolveStream(item.videoId, audioOnly = musicMode)
            }
            state.resolvingId = null
            when (result) {
                is StreamResult.Success -> onPlay(item, result.url)
                is StreamResult.Failure -> state.message = result.message
            }
        }
    }

    LaunchedEffect(musicMode) {
        if (state.items.isNotEmpty() || state.isLoading) return@LaunchedEffect
        state.isLoading = true
        state.message = null
        try {
            val result = withContext(Dispatchers.IO) {
                if (musicMode) InnerTubeClient.browseMusicHome()
                else NewPipeResolver.trending()
            }
            if (state.items.isEmpty()) state.items = result
            if (result.isEmpty() && state.items.isEmpty()) {
                state.message = "No se pudo cargar el inicio"
            }
        } catch (t: Throwable) {
            if (state.items.isEmpty()) {
                state.message = t.message ?: "No se pudo cargar el inicio"
            }
        } finally {
            state.isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (musicMode) "YouTube Music" else "YouTube",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenDownloads) {
                Icon(Icons.Default.Folder, contentDescription = "Descargas")
            }
        }
        if (state.query.isBlank() && state.items.isNotEmpty()) {
            Text(
                text = if (musicMode) "Inicio" else "Tendencias",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        downloadState?.let { ds ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (ds.done) "Descarga: ${ds.label}" else "Descargando: ${ds.label}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { YouTubeDownloader.clear() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                    if (!ds.done && ds.message == null) {
                        LinearProgressIndicator(
                            progress = { ds.progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ds.message?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { state.query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text(if (musicMode) "Buscar en YouTube Music" else "Buscar en YouTube") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = { search() }) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                }
            }
        }

        state.message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (state.items.isEmpty() && !state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Busca un vídeo o una canción para empezar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.items, key = { it.videoId }) { item ->
                    YouTubeRow(
                        item = item,
                        resolving = state.resolvingId == item.videoId,
                        musicMode = musicMode,
                        onClick = { play(item) },
                        onDownload = { openDownload(item) },
                    )
                }
            }
        }
    }

    downloadTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!optionsLoading) downloadTarget = null },
            title = { Text("Descargar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (optionsLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Buscando calidades…",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    optionsError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    val videos = downloadOptions.filter { it.kind == DownloadKind.VIDEO }
                    val audios = downloadOptions.filter { it.kind == DownloadKind.AUDIO }
                    if (videos.isNotEmpty()) {
                        Text("Vídeo", style = MaterialTheme.typography.labelLarge)
                    }
                    videos.forEach { option ->
                        DownloadOptionRow(option, selectedOption == option) {
                            selectedOption = option
                        }
                    }
                    if (audios.isNotEmpty()) {
                        Text("Audio", style = MaterialTheme.typography.labelLarge)
                    }
                    audios.forEach { option ->
                        DownloadOptionRow(option, selectedOption == option) {
                            selectedOption = option
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedOption != null && !optionsLoading,
                    onClick = {
                        selectedOption?.let { YouTubeDownloader.start(context, item, it, musicMode) }
                        downloadTarget = null
                    },
                ) { Text("Descargar") }
            },
            dismissButton = {
                TextButton(onClick = { downloadTarget = null }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun DownloadOptionRow(
    option: DownloadOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(option.label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun YouTubeRow(
    item: YouTubeItem,
    resolving: Boolean,
    musicMode: Boolean,
    onClick: () -> Unit,
    onDownload: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !resolving, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(if (musicMode) 76.dp else 132.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(if (musicMode) 12.dp else 10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (resolving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    strokeWidth = 2.dp,
                )
            }
            item.duration?.let { duration ->
                Text(
                    text = duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.channel.isNotBlank()) {
                Text(
                    text = item.channel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onDownload, enabled = !resolving) {
            Icon(Icons.Default.Download, contentDescription = "Descargar")
        }
    }
}
