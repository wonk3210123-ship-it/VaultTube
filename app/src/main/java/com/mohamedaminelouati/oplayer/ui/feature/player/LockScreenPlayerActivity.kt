package com.mohamedaminelouati.oplayer.ui.feature.player

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.MainActivity
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors
import com.mohamedaminelouati.oplayer.ui.theme.OMediaPlayerTheme
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.util.MediaUtils
import com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel
import dagger.hilt.android.AndroidEntryPoint

private val RingCyan = SpotyRipTokens.Cream
private val RingViolet = SpotyRipTokens.Bordo
private val RingBlue = SpotyRipTokens.Cream

@AndroidEntryPoint
class LockScreenPlayerActivity : ComponentActivity() {

    private val unlockReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
            if (intent?.action == android.content.Intent.ACTION_USER_PRESENT) finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
        )
        enableEdgeToEdge()
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            unlockReceiver,
            android.content.IntentFilter(android.content.Intent.ACTION_USER_PRESENT),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        setContent {
            OMediaPlayerTheme {
                val viewModel: AudioViewModel = hiltViewModel()
                LockScreenPlayerScreen(
                    viewModel = viewModel,
                    onClose = { finish() },
                    onOpenApp = {
                        startActivity(
                            Intent(this@LockScreenPlayerActivity, MainActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                        )
                        finish()
                    },
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(unlockReceiver) }
        super.onDestroy()
    }
}

@Composable
private fun LockScreenPlayerScreen(
    viewModel: AudioViewModel,
    onClose: () -> Unit,
    onOpenApp: () -> Unit,
) {
    val context = LocalContext.current
    val controller by viewModel.mediaController.collectAsStateWithLifecycle()
    val activeUri by viewModel.activeAudioUri.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val favoriteUris by viewModel.favoriteUris.collectAsStateWithLifecycle()
    val queue by viewModel.activeQueue.collectAsStateWithLifecycle()

    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var shuffle by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var fingerprintHintVisible by remember { mutableStateOf(false) }

    LaunchedEffect(controller, activeUri) {
        controller?.let { c ->
            shuffle = c.shuffleModeEnabled
            while (true) {
                position = c.currentPosition.coerceAtLeast(0L)
                duration = c.duration.coerceAtLeast(0L)
                shuffle = c.shuffleModeEnabled
                kotlinx.coroutines.delay(500)
            }
        }
    }

    val currentUri = activeUri ?: controller?.currentMediaItem?.localConfiguration?.uri?.toString()
    val queueMatch = queue.firstOrNull { it.uri == currentUri }
    val title = controller?.currentMediaItem?.mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() }
        ?: queueMatch?.title?.takeIf { it.isNotBlank() }
        ?: "Sin reproducción"
    val artist = controller?.currentMediaItem?.mediaMetadata?.artist?.toString()?.takeIf { it.isNotBlank() }
        ?: queueMatch?.artist.orEmpty()
    val artworkUri = controller?.currentMediaItem?.mediaMetadata?.artworkUri
    val artworkModel: Any? = artworkUri ?: queueMatch?.albumId?.takeIf { it > 0L }
        ?.let { MediaUtils.albumArtUri(it) }
    val artworkPalette = if (com.mohamedaminelouati.oplayer.ui.theme.LocalArtworkColorsEnabled.current) {
        ArtworkColors.rememberArtworkPalette(artworkModel?.toString())
    } else null
    val haloPrimary = artworkPalette?.first ?: RingCyan
    val haloSecondary = artworkPalette?.second ?: RingViolet
    val isFavorite = currentUri != null && favoriteUris.contains(currentUri)
    val fraction = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val discSize = if (showQueue) 128.dp else 232.dp
    val innerDiscSize = discSize - 36.dp
    val ringStroke = if (showQueue) 4.dp else 7.dp

    fun requestUnlock() {
        val activity = context as? android.app.Activity ?: return
        val keyguard = context.getSystemService(android.app.KeyguardManager::class.java)
        if (keyguard != null) {
            keyguard.requestDismissKeyguard(activity, null)
        } else {
            activity.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotyRipTokens.Ink)
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        if (totalDrag < -160f) requestUnlock()
                    },
                )
            },
    ) {
        if (artworkModel != null) {
            AsyncImage(
                model = artworkModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.45f,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(60.dp)
                    .graphicsLayer {
                        scaleX = 1.3f
                        scaleY = 1.3f
                    },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.82f),
                            ),
                        ),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                }
                Text(
                    text = "Reproduciendo",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más", tint = Color.White)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Abrir reproductor") },
                            onClick = {
                                showMenu = false
                                onOpenApp()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Permisos de pantalla de bloqueo") },
                            onClick = {
                                showMenu = false
                                com.mohamedaminelouati.oplayer.util.MiuiPermissions
                                    .openLockScreenPermissionSettings(context)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Cerrar") },
                            onClick = {
                                showMenu = false
                                onClose()
                            },
                        )
                    }
                }
            }
            if (showQueue) {
                Spacer(Modifier.height(6.dp))
            } else {
                Spacer(Modifier.weight(1f))
            }
            Box(
                modifier = Modifier.size(discSize),
                contentAlignment = Alignment.Center,
            ) {
                LockArtworkHalo(
                    isPlaying = isPlaying,
                    primary = haloPrimary,
                    secondary = haloSecondary,
                    modifier = Modifier.matchParentSize(),
                )
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokeWidth = ringStroke.toPx()
                    val inset = strokeWidth / 2f
                    drawArc(
                        color = Color.White.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (fraction > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(haloSecondary, RingBlue, haloPrimary, haloSecondary),
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - strokeWidth, size.height - strokeWidth),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(innerDiscSize)
                        .shadow(20.dp, CircleShape, ambientColor = haloPrimary, spotColor = haloSecondary)
                        .border(
                            2.dp,
                            Brush.linearGradient(listOf(haloPrimary, haloSecondary)),
                            CircleShape,
                        )
                        .clip(CircleShape)
                        .background(SpotyRipTokens.Green),
                    contentAlignment = Alignment.Center,
                ) {
                    if (artworkModel != null) {
                        AsyncImage(
                            model = artworkModel,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(if (showQueue) 44.dp else 64.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${formatLockTime(position)} / ${formatLockTime(duration)}",
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = artist.ifBlank { "SpotyRip" },
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                IconButton(
                    onClick = {
                        controller?.let { c ->
                            if (c.currentPosition > 3_000L) c.seekTo(0L)
                            else c.seekToPreviousMediaItem()
                        }
                    },
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.width(18.dp))
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(18.dp, CircleShape, ambientColor = RingCyan, spotColor = RingViolet)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RingCyan, RingViolet)))
                        .clickable {
                            controller?.let { c ->
                                if (c.isPlaying) c.pause() else c.play()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pausa" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(Modifier.width(18.dp))
                IconButton(
                    onClick = { controller?.seekToNextMediaItem() },
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { viewModel.cycleRepeatMode() }) {
                    Icon(
                        if (repeatMode == PlayerRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Repetir",
                        tint = if (repeatMode.isActive) RingCyan else Color.White.copy(alpha = 0.62f),
                    )
                }
                IconButton(onClick = {
                    val next = !shuffle
                    shuffle = next
                    controller?.shuffleModeEnabled = next
                }) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = "Aleatorio",
                        tint = if (shuffle) RingCyan else Color.White.copy(alpha = 0.62f),
                    )
                }
                IconButton(onClick = {
                    if (!currentUri.isNullOrBlank()) {
                        viewModel.toggleFavorite(
                            mediaUri = currentUri!!,
                            title = title,
                            artist = artist,
                            artworkUri = artworkModel?.toString(),
                            isVideo = false,
                        )
                    }
                }) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                        tint = if (isFavorite) SpotyRipTokens.Cream else Color.White.copy(alpha = 0.8f),
                    )
                }
                IconButton(onClick = {
                    if (!currentUri.isNullOrBlank()) {
                        MediaUtils.shareMedia(
                            context,
                            listOf(android.net.Uri.parse(currentUri)),
                            "audio/*",
                        )
                    }
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir", tint = Color.White.copy(alpha = 0.8f))
                }
                IconButton(onClick = { showQueue = !showQueue }) {
                    Icon(
                        Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Cola",
                        tint = if (showQueue) haloPrimary else Color.White.copy(alpha = 0.8f),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            if (showQueue) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "A continuación",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp)),
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(queue) { index, item ->
                            val selected = item.uri == currentUri
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        controller?.seekTo(index, 0L)
                                        controller?.play()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    color = if (selected) haloPrimary else Color.White.copy(alpha = 0.55f),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.width(26.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(
                                            item.title.ifBlank { item.uri },
                                            item.uri,
                                        ),
                                        color = if (selected) haloPrimary else Color.White,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val sub = item.artist.orEmpty()
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            color = Color.White.copy(alpha = 0.62f),
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Text(
                                    text = formatLockTime(item.duration),
                                    color = Color.White.copy(alpha = 0.6f),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
        if (!showQueue) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 52.dp)
                    .size(width = 168.dp, height = 92.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                fingerprintHintVisible = true
                                requestUnlock()
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (fingerprintHintVisible) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .shadow(16.dp, CircleShape, ambientColor = haloPrimary, spotColor = haloSecondary)
                            .border(2.dp, Brush.linearGradient(listOf(haloPrimary, haloSecondary)), CircleShape)
                            .clip(CircleShape)
                            .background(SpotyRipTokens.Green.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Fingerprint,
                            contentDescription = "Desbloquear con huella",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
            }
        }
    }
    LaunchedEffect(fingerprintHintVisible) {
        if (fingerprintHintVisible) {
            kotlinx.coroutines.delay(1600)
            fingerprintHintVisible = false
        }
    }
}

@Composable
private fun LockArtworkHalo(
    isPlaying: Boolean,
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "lockHalo")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lockHaloPulse",
    )
    Canvas(modifier = modifier) {
        val glow = if (isPlaying) 0.32f + pulse * 0.38f else 0.30f
        val spread = size.minDimension * 0.10f
        val radius = size.minDimension * 0.55f + spread
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = glow),
                    secondary.copy(alpha = glow * 0.55f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
}

private fun formatLockTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
