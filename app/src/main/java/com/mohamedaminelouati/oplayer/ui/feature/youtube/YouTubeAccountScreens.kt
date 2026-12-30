package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.YtSavedVideo
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** F1-E: modos de la pantalla de biblioteca de YouTube. */
internal enum class YouTubeLibraryMode(val title: String) {
    WATCH_LATER("Ver más tarde"),
    PLAYLISTS("Mis listas"),
}

@Composable
internal fun LoginRequiredBanner(
    text: String,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onLogin) { Text("Iniciar sesión") }
    }
}

/** Lista simple de vídeos/canales de la cuenta (historial, suscripciones). */
@Composable
internal fun AccountVideoList(
    items: List<YouTubeItem>,
    onOpen: (YouTubeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        items(items, key = { it.stableKey }) { item ->
            LibraryRow(
                item = item,
                onClick = { onOpen(item) },
            )
        }
    }
}

@Composable
private fun LibraryRow(
    item: YouTubeItem,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = com.mohamedaminelouati.oplayer.data.youtube.YouTubeThumbs.sized(item.thumbnailUrl, 420),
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
        trailing?.invoke()
    }
}

/**
 * F1-E · «Ver más tarde» y «Mis listas»: datos de la cuenta si hay sesión
 * (playlist WL / FEplaylists) con respaldo de los guardados locales, y crear
 * lista nueva con nombre.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeLibraryScreen(
    mode: YouTubeLibraryMode,
    loggedIn: Boolean,
    saved: List<YtSavedVideo>,
    onRequestLogin: () -> Unit,
    onOpenVideo: (YouTubeItem) -> Unit,
    onOpenPlaylist: (YouTubeItem) -> Unit,
    onRemoveSaved: (YouTubeItem) -> Unit,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var accountItems by remember(mode) { mutableStateOf<List<YouTubeItem>>(emptyList()) }
    var loading by remember(mode) { mutableStateOf(loggedIn) }
    var error by remember(mode) { mutableStateOf<String?>(null) }
    var reloadToken by remember(mode) { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var creating by remember { mutableStateOf(false) }

    LaunchedEffect(mode, loggedIn, reloadToken) {
        if (!loggedIn) {
            accountItems = emptyList()
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                when (mode) {
                    YouTubeLibraryMode.WATCH_LATER -> InnerTubeClient.playlistPage("WL").items
                    YouTubeLibraryMode.PLAYLISTS -> InnerTubeClient.accountPlaylists()
                }
            }
        }
        result.onSuccess { accountItems = it }
            .onFailure { failure ->
                if (failure is CancellationException) throw failure
                error = failure.message ?: "No se pudo cargar la biblioteca"
            }
        loading = false
    }

    val savedItems = saved.map {
        YouTubeItem(
            videoId = it.videoId,
            title = it.title,
            channel = it.channel,
            thumbnailUrl = it.thumbnailUrl,
            duration = it.duration,
        )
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
                    text = mode.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (mode == YouTubeLibraryMode.PLAYLISTS && loggedIn) {
                    TextButton(onClick = { showCreateDialog = true }) { Text("Nueva lista") }
                }
            }
            if (!loggedIn) {
                LoginRequiredBanner(
                    text = if (mode == YouTubeLibraryMode.WATCH_LATER) {
                        "Inicia sesión para ver tu «Ver más tarde» de YouTube. Mientras tanto se muestran tus guardados."
                    } else {
                        "Inicia sesión para ver y crear tus listas de YouTube. Mientras tanto se muestran tus guardados."
                    },
                    onLogin = onRequestLogin,
                )
            }
            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                when {
                    loading -> item(key = "lib_loading") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                        }
                    }
                    error != null -> item(key = "lib_error") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = error.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            TextButton(onClick = { reloadToken++ }) { Text("Reintentar") }
                        }
                    }
                    accountItems.isNotEmpty() -> {
                        if (mode == YouTubeLibraryMode.PLAYLISTS) {
                            item(key = "lib_lists_header") {
                                Text(
                                    text = "Mis listas",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                        items(accountItems, key = { "acc_${it.stableKey}" }) { item ->
                            val isCollection = !item.isPlayable &&
                                (item.kind == YouTubeKind.PLAYLIST || item.kind == YouTubeKind.MIX)
                            LibraryRow(
                                item = item,
                                onClick = {
                                    if (isCollection) onOpenPlaylist(item) else onOpenVideo(item)
                                },
                            )
                        }
                    }
                    loggedIn -> item(key = "lib_empty") {
                        Text(
                            text = if (mode == YouTubeLibraryMode.WATCH_LATER) {
                                "Tu «Ver más tarde» está vacío."
                            } else {
                                "Aún no tienes listas en tu cuenta."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                if (savedItems.isNotEmpty()) {
                    item(key = "lib_local_header") {
                        Text(
                            text = "Guardados en el dispositivo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    items(savedItems, key = { "saved_${it.videoId}" }) { item ->
                        LibraryRow(
                            item = item,
                            onClick = { onOpenVideo(item) },
                            trailing = {
                                IconButton(
                                    onClick = { onRemoveSaved(item) },
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = "Quitar de guardados",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { if (!creating) showCreateDialog = false },
            title = { Text("Nueva lista") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = { Text("Nombre de la lista") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank() && !creating,
                    onClick = {
                        creating = true
                        scope.launch {
                            val id = withContext(Dispatchers.IO) {
                                InnerTubeClient.createPlaylist(newTitle)
                            }
                            creating = false
                            if (id != null) {
                                message = "Lista «${newTitle.trim()}» creada"
                                newTitle = ""
                                showCreateDialog = false
                                reloadToken++
                            } else {
                                message = "No se pudo crear la lista. Comprueba la sesión de YouTube."
                            }
                        }
                    },
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            },
        )
    }
}
