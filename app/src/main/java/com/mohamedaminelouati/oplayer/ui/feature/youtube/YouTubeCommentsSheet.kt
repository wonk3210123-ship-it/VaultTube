package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeComment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F1-E · Comentarios de un Short en hoja inferior: lectura y escritura con
 * sesión (o invitación a iniciar sesión si no la hay).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YouTubeCommentsSheet(
    videoId: String,
    loggedIn: Boolean,
    onRequestLogin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var comments by remember(videoId) { mutableStateOf<List<YouTubeComment>>(emptyList()) }
    var loading by remember(videoId) { mutableStateOf(true) }
    var error by remember(videoId) { mutableStateOf<String?>(null) }
    var text by remember(videoId) { mutableStateOf("") }
    var posting by remember(videoId) { mutableStateOf(false) }
    var notice by remember(videoId) { mutableStateOf<String?>(null) }

    LaunchedEffect(videoId) {
        val result = withContext(Dispatchers.IO) {
            runCatching { InnerTubeClient.comments(videoId) }
        }
        result.onSuccess { comments = it }
            .onFailure { error = it.message ?: "No se pudieron cargar los comentarios" }
        loading = false
    }

    fun publish() {
        if (!loggedIn) {
            onRequestLogin()
            return
        }
        val body = text.trim()
        if (body.isEmpty() || posting) return
        posting = true
        notice = null
        scope.launch {
            val result = withContext(Dispatchers.IO) { InnerTubeClient.postComment(videoId, body) }
            posting = false
            result.onSuccess {
                comments = listOf(YouTubeComment("Tú", body, null)) + comments
                text = ""
                notice = "Comentario publicado"
            }.onFailure { failure ->
                notice = failure.message ?: "No se pudo publicar el comentario"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(
                text = "Comentarios",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.size(8.dp))
            if (!loggedIn) {
                TextButton(onClick = onRequestLogin) {
                    Text("Inicia sesión para comentar")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Agrega un comentario…") },
                        maxLines = 3,
                    )
                    IconButton(
                        onClick = { publish() },
                        enabled = text.isNotBlank() && !posting,
                    ) {
                        if (posting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar comentario")
                        }
                    }
                }
            }
            notice?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(Modifier.size(8.dp))
            when {
                loading -> Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
                error != null -> Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
                comments.isEmpty() -> Text(
                    text = "Sin comentarios todavía.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(comments) { comment ->
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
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
        }
    }
}
