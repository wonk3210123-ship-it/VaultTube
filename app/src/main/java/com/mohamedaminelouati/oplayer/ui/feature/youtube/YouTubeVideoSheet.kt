package com.mohamedaminelouati.oplayer.ui.feature.youtube

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.YtSavedVideo
import com.mohamedaminelouati.oplayer.data.YtSubscription
import com.mohamedaminelouati.oplayer.data.youtube.InnerTubeClient
import com.mohamedaminelouati.oplayer.data.youtube.VideoStats
import com.mohamedaminelouati.oplayer.data.youtube.VideoStatsClient
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeComment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeVideoSheet(
    videoId: String,
    title: String,
    channel: String,
    channelId: String?,
    thumbnailUrl: String?,
    duration: String? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val dao = remember(context) { AppDatabase.getDatabase(context).appDao() }
    val saved by dao.getSavedVideosFlow().collectAsStateWithLifecycle(emptyList())
    val subscriptions by dao.getSubscriptionsFlow().collectAsStateWithLifecycle(emptyList())

    var stats by remember(videoId) { mutableStateOf<VideoStats?>(null) }
    var comments by remember(videoId) { mutableStateOf<List<YouTubeComment>>(emptyList()) }
    var loadingComments by remember(videoId) { mutableStateOf(true) }
    var upNext by remember(videoId) { mutableStateOf<List<com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem>>(emptyList()) }
    var descriptionExpanded by remember(videoId) { mutableStateOf(false) }

    val isSaved = saved.any { it.videoId == videoId }
    val isSubscribed = channelId != null && subscriptions.any { it.channelId == channelId }

    LaunchedEffect(videoId) {
        stats = withContext(Dispatchers.IO) { VideoStatsClient.fetch(videoId) }
    }
    LaunchedEffect(videoId) {
        upNext = withContext(Dispatchers.IO) {
            runCatching { InnerTubeClient.browseMix(videoId) }.getOrDefault(emptyList())
                .filter { it.videoId.isNotBlank() && it.videoId != videoId }
                .distinctBy { it.videoId }
                .take(15)
        }
    }
    LaunchedEffect(videoId) {
        comments = withContext(Dispatchers.IO) { InnerTubeClient.comments(videoId) }
        loadingComments = false
    }

    fun toggleSaved() {
        scope.launch(Dispatchers.IO) {
            if (dao.getSavedVideo(videoId) != null) {
                dao.deleteSavedVideo(videoId)
            } else {
                dao.upsertSavedVideo(
                    YtSavedVideo(
                        videoId = videoId,
                        title = title,
                        channel = channel,
                        thumbnailUrl = thumbnailUrl,
                    ),
                )
            }
        }
    }

    fun toggleSubscribe() {
        val id = channelId ?: return
        scope.launch(Dispatchers.IO) {
            if (dao.getSubscription(id) != null) {
                dao.deleteSubscription(id)
            } else {
                dao.upsertSubscription(
                    YtSubscription(
                        channelId = id,
                        name = channel.ifBlank { "Canal" },
                        avatarUrl = thumbnailUrl,
                    ),
                )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxHeight(0.82f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (channel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            channel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (channelId != null) {
                            Button(
                                onClick = { toggleSubscribe() },
                                shape = CircleShape,
                            ) {
                                Text(if (isSubscribed) "Siguiendo" else "Suscribirse")
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatPill(Icons.Default.ThumbUp, stats?.likes?.formatCount() ?: "—")
                    StatPill(Icons.Default.ThumbDown, stats?.dislikes?.formatCount() ?: "—")
                    Text(
                        text = stats?.views?.let { "${it.formatCount()} vistas" } ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!duration.isNullOrBlank()) {
                        Text(
                            text = duration,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { toggleSaved() }, shape = CircleShape) {
                        Icon(
                            if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSaved) "Guardado" else "Guardar")
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "https://youtu.be/$videoId")
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartir vídeo"))
                        },
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Compartir")
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Descripción",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildString {
                                append(channel.ifBlank { "Canal de YouTube" })
                                stats?.views?.let { append("\n${it.formatCount()} vistas") }
                                if (!duration.isNullOrBlank()) append(" · $duration")
                                append("\n\nVídeo de YouTube reproducido en VaultTube.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        androidx.compose.material3.TextButton(
                            onClick = { descriptionExpanded = !descriptionExpanded },
                        ) {
                            Text(if (descriptionExpanded) "Mostrar menos" else "Mostrar más")
                        }
                    }
                }
            }

            if (upNext.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Text(
                        "A continuación",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(upNext, key = { it.videoId }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(68.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),
                        ) {
                            coil.compose.AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            item.duration?.let { d ->
                                Text(
                                    d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .background(
                                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f),
                                            androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                        ) {
                            Text(
                                item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.channel.isNotBlank()) {
                                Text(
                                    item.channel,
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

            item {
                HorizontalDivider()
                Text(
                    "Comentarios",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (loadingComments) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Cargando comentarios…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (comments.isEmpty()) {
                item {
                    Text(
                        "No se pudieron cargar los comentarios.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(comments) { comment ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                comment.author,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            comment.likeCount?.let {
                                Text(
                                    " · $it",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(comment.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    OutlinedButton(onClick = {}, shape = CircleShape, enabled = false) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text)
    }
}

private fun Long.formatCount(): String = when {
    this >= 1_000_000 -> String.format(Locale.US, "%.1fM", this / 1_000_000.0)
    this >= 1_000 -> String.format(Locale.US, "%.1fK", this / 1_000.0)
    else -> toString()
}
