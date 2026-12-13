package com.mohamedaminelouati.oplayer.ui.feature.player.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import com.mohamedaminelouati.oplayer.ui.common.UnifiedSeekBar

@Immutable
data class PlayerSkinState(
    val title: String,
    val subtitle: String,
    val badge: String? = null,
    val artwork: Any? = null,
    val isPlaying: Boolean = false,
    val hasPrevious: Boolean = true,
    val hasNext: Boolean = true,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffle: Boolean = false,
    val repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF,
    val isFavorite: Boolean = false,
    val showFavorite: Boolean = false,
    val waveform: List<Float> = emptyList(),
    val isVideoMode: Boolean = false,
    val videoAvailable: Boolean = false,
    val accent: Color = GlassAccent,
    val nextTitle: String? = null,
    // Bloque B: herramientas de video en la piel.
    val showVideoTools: Boolean = false,
    val playbackSpeed: Float = 1f,
    val isVolumeBoost: Boolean = false,
    val isFullscreen: Boolean = false,
)

class PlayerSkinActions(
    val onPlayPause: () -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onSeek: (Long) -> Unit,
    val onToggleShuffle: () -> Unit,
    val onCycleRepeat: () -> Unit,
    val onOpenQueue: () -> Unit,
    val onToggleFavorite: () -> Unit = {},
    val onOpenEqualizer: () -> Unit = {},
    val onOpenLyrics: () -> Unit = {},
    val onModeChange: (Boolean) -> Unit = {},
    val onRewind: () -> Unit = {},
    val onForward: () -> Unit = {},
    val onPlayPauseCenter: () -> Unit = {},
    val onToggleFullscreen: () -> Unit = {},
    val onOpenSpeed: () -> Unit = {},
    val onToggleVolumeBoost: () -> Unit = {},
)

private val GlassAccent = Color(0xFF00E5FF)
private val GlassIndigo = Color(0xFF6366F1)
private val GlassBackground = Color(0xFF050508)
private val EditorialAccent = Color(0xFFFF2D9B)
private val EditorialViolet = Color(0xFFB14BFF)
private val EditorialBackground = Color(0xFF000000)
private val SwissBackground = Color(0xFF0D0D0D)
private val SwissLine = Color(0xFF262626)
private val SwissAccent = Color(0xFFFF4D00)

/** Punto de entrada: elige la piel y deja intacto el estado de reproduccion. */
@Composable
fun PlayerSkinBody(
    skin: PlayerSkin,
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    topContent: @Composable () -> Unit = {},
) = when (skin) {
    PlayerSkin.GLASS -> GlassSkin(state, actions, modifier, videoContent, topContent)
    PlayerSkin.EDITORIAL -> EditorialSkin(state, actions, modifier, videoContent, topContent)
    PlayerSkin.SWISS -> SwissSkin(state, actions, modifier, videoContent, topContent)
}

/**
 * Bloque B: en modo video la caratula deja su cuadrado y pasa a un marco 16:9 a ancho
 * completo; en audio se mantiene el cuadrado de siempre.
 */
private fun Modifier.mediaFrame(state: PlayerSkinState, fraction: Float): Modifier =
    if (state.isVideoMode) {
        fillMaxWidth().aspectRatio(16f / 9f)
    } else {
        fillMaxWidth(fraction).aspectRatio(1f)
    }

// ---------------------------------------------------------------- piezas comunes

@Composable
private fun CoverArt(state: PlayerSkinState, modifier: Modifier = Modifier) {
    if (state.artwork != null) {
        AsyncImage(
            model = state.artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(
            modifier = modifier.background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

@Composable
private fun MediaContainer(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    videoContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isVideoMode) {
        Box(modifier.background(Color.Black), contentAlignment = Alignment.Center) {
            if (state.videoAvailable) {
                videoContent(Modifier.fillMaxSize())
            } else {
                Text(
                    text = "Esta pista no tiene vídeo",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    } else {
        Box(
            modifier = modifier.pointerInput(actions) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        val third = size.width / 3f
                        when {
                            offset.x < third -> actions.onRewind()
                            offset.x > size.width - third -> actions.onForward()
                            else -> actions.onPlayPauseCenter()
                        }
                    },
                )
            },
        ) {
            CoverArt(state, Modifier.fillMaxSize())
        }
    }
}

/** Píldora Audio | Video. */
@Composable
private fun AudioVideoPill(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    container: Color,
    contentColor: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(false to "Audio", true to "Vídeo").forEach { (video, label) ->
            val selected = state.isVideoMode == video
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) accent else Color.Transparent)
                    .clickable { actions.onModeChange(video) }
                    .padding(horizontal = 18.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    color = if (selected) Color.Black else contentColor.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun PlayButton(
    isPlaying: Boolean,
    accent: Color,
    contentColor: Color,
    shape: androidx.compose.ui.graphics.Shape,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(18.dp, shape, ambientColor = accent, spotColor = accent)
            .clip(shape)
            .background(accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pausa" else "Reproducir",
            tint = contentColor,
            modifier = Modifier.size(size * 0.44f),
        )
    }
}

@Composable
private fun TransportIcon(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 30.dp,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.3f),
            modifier = Modifier.size(size),
        )
    }
}

private fun repeatIcon(mode: PlayerRepeatMode): ImageVector = when (mode) {
    PlayerRepeatMode.OFF, PlayerRepeatMode.ALL -> Icons.Default.Repeat
    else -> Icons.Default.RepeatOne
}

private fun timeText(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = tint.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
    }
}

/** Bloque B: herramientas de video (−10, +10, velocidad, pantalla completa y refuerzo). */
@Composable
private fun VideoToolsRow(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    accent: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (!state.showVideoTools) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        TransportIcon(
            Icons.Default.Replay10,
            "Retroceder 10 s",
            true,
            contentColor,
            actions.onRewind,
            24.dp,
        )
        TransportIcon(
            Icons.Default.Forward10,
            "Avanzar 10 s",
            true,
            contentColor,
            actions.onForward,
            24.dp,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = actions.onOpenSpeed)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = "${state.playbackSpeed}x",
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        TransportIcon(
            Icons.Default.Fullscreen,
            "Pantalla completa",
            true,
            contentColor,
            actions.onToggleFullscreen,
            24.dp,
        )
        TransportIcon(
            if (state.isVolumeBoost) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
            "Refuerzo de audio",
            true,
            if (state.isVolumeBoost) accent else contentColor,
            actions.onToggleVolumeBoost,
            24.dp,
        )
    }
}

// ---------------------------------------------------------------- Tema 1: Glass
@Composable
private fun GlassSkin(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    topContent: @Composable () -> Unit = {},
) {
    val accent = state.accent
    Box(modifier.fillMaxSize().background(GlassBackground)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.20f), GlassIndigo.copy(alpha = 0.10f), Color.Transparent),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            topContent()
            AudioVideoPill(
                state = state,
                actions = actions,
                container = Color.White.copy(alpha = 0.08f),
                contentColor = Color.White,
                accent = accent,
            )
            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .mediaFrame(state, 0.88f)
                        .shadow(26.dp, RoundedCornerShape(28.dp), ambientColor = accent, spotColor = accent)
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp)),
                ) {
                    MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.subtitle,
                        color = accent.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (state.showFavorite) {
                    IconButton(onClick = actions.onToggleFavorite) {
                        Icon(
                            if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (state.isFavorite) accent else Color.White.copy(alpha = 0.75f),
                        )
                    }
                }
                IconButton(onClick = actions.onOpenQueue) {
                    Icon(
                        Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = "Añadir a la cola",
                        tint = Color.White.copy(alpha = 0.75f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = accent,
                inactiveColor = Color.White.copy(alpha = 0.22f),
                waveform = state.waveform,
                animate = state.isPlaying,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TransportIcon(
                    icon = Icons.Default.Shuffle,
                    contentDescription = "Aleatorio",
                    enabled = true,
                    tint = if (state.isShuffle) accent else Color.White.copy(alpha = 0.6f),
                    onClick = actions.onToggleShuffle,
                )
                TransportIcon(
                    icon = Icons.Default.SkipPrevious,
                    contentDescription = "Anterior",
                    enabled = state.hasPrevious,
                    tint = Color.White,
                    onClick = actions.onPrevious,
                    size = 34.dp,
                )
                PlayButton(
                    isPlaying = state.isPlaying,
                    accent = accent,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    size = 74.dp,
                    onClick = actions.onPlayPause,
                )
                TransportIcon(
                    icon = Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
                    enabled = state.hasNext,
                    tint = Color.White,
                    onClick = actions.onNext,
                    size = 34.dp,
                )
                TransportIcon(
                    icon = repeatIcon(state.repeatMode),
                    contentDescription = "Repetir",
                    enabled = true,
                    tint = if (state.repeatMode.isActive) accent else Color.White.copy(alpha = 0.6f),
                    onClick = actions.onCycleRepeat,
                )
            }
            Spacer(Modifier.height(12.dp))
            VideoToolsRow(state, actions, accent, Color.White, Modifier.fillMaxWidth())
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                DockItem(Icons.Default.GraphicEq, "Ecualizador", Color.White, actions.onOpenEqualizer)
                DockItem(Icons.Default.Lyrics, "Letras", Color.White, actions.onOpenLyrics)
                DockItem(Icons.AutoMirrored.Filled.QueueMusic, "Cola", Color.White, actions.onOpenQueue)
            }
        }
    }
}

// ------------------------------------------------------------ Tema 2: Editorial

@Composable
private fun EditorialSkin(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    topContent: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxSize().background(EditorialBackground)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.radialGradient(
                        listOf(EditorialViolet.copy(alpha = 0.28f), EditorialAccent.copy(alpha = 0.16f), Color.Transparent),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            topContent()
            AudioVideoPill(
                state = state,
                actions = actions,
                container = Color.White.copy(alpha = 0.10f),
                contentColor = Color.White,
                accent = EditorialAccent,
            )
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .mediaFrame(state, 0.88f)
                        .shadow(24.dp, RoundedCornerShape(26.dp), ambientColor = EditorialAccent)
                        .clip(RoundedCornerShape(26.dp)),
                ) {
                    MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
                    // Franja de cristal con los metadatos dentro de la carátula.
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = listOfNotNull(state.subtitle, state.badge)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    color = Color.White.copy(alpha = 0.75f),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (state.showFavorite) {
                                IconButton(onClick = actions.onToggleFavorite) {
                                    Icon(
                                        if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorito",
                                        tint = if (state.isFavorite) EditorialAccent else Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            IconButton(onClick = actions.onOpenQueue) {
                                Icon(
                                    Icons.AutoMirrored.Filled.PlaylistAdd,
                                    contentDescription = "Añadir a la cola",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // Progreso fino iluminado + onda reactiva encima de la cápsula.
            LineScrubber(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                accent = EditorialAccent,
                track = Color.White.copy(alpha = 0.18f),
                onSeek = actions.onSeek,
            )
            Spacer(Modifier.height(10.dp))
            WaveformStrip(
                waveform = state.waveform,
                fraction = if (state.durationMs > 0) {
                    state.positionMs.toFloat() / state.durationMs.toFloat()
                } else 0f,
                accent = EditorialAccent,
                idle = Color.White.copy(alpha = 0.18f),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, EditorialAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TransportIcon(
                    icon = Icons.Default.Shuffle,
                    contentDescription = "Aleatorio",
                    enabled = true,
                    tint = if (state.isShuffle) EditorialAccent else Color.White.copy(alpha = 0.65f),
                    onClick = actions.onToggleShuffle,
                )
                TransportIcon(
                    icon = Icons.Default.SkipPrevious,
                    contentDescription = "Anterior",
                    enabled = state.hasPrevious,
                    tint = Color.White,
                    onClick = actions.onPrevious,
                )
                PlayButton(
                    isPlaying = state.isPlaying,
                    accent = EditorialAccent,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    size = 64.dp,
                    onClick = actions.onPlayPause,
                )
                TransportIcon(
                    icon = Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
                    enabled = state.hasNext,
                    tint = Color.White,
                    onClick = actions.onNext,
                )
                TransportIcon(
                    icon = repeatIcon(state.repeatMode),
                    contentDescription = "Repetir",
                    enabled = true,
                    tint = if (state.repeatMode.isActive) EditorialAccent else Color.White.copy(alpha = 0.65f),
                    onClick = actions.onCycleRepeat,
                )
            }
            Spacer(Modifier.height(12.dp))
            VideoToolsRow(state, actions, EditorialAccent, Color.White, Modifier.fillMaxWidth())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                DockItem(Icons.Default.GraphicEq, "Ecualizador", Color.White.copy(alpha = 0.8f), actions.onOpenEqualizer)
                DockItem(Icons.Default.Lyrics, "Letras", Color.White.copy(alpha = 0.8f), actions.onOpenLyrics)
                DockItem(Icons.AutoMirrored.Filled.QueueMusic, "Cola", Color.White.copy(alpha = 0.8f), actions.onOpenQueue)
            }
        }
    }
}

// --------------------------------------------------------------- Tema 3: Swiss

@Composable
private fun SwissSkin(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    topContent: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SwissBackground)
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(10.dp))
        topContent()
        AudioVideoPill(
            state = state,
            actions = actions,
            container = SwissLine,
            contentColor = Color.White,
            accent = SwissAccent,
        )
        Spacer(Modifier.height(16.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .mediaFrame(state, 0.86f)
                    .border(1.dp, SwissLine)
                    .clip(RoundedCornerShape(2.dp)),
            ) {
                MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = state.title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Row {
                Text(
                    text = listOfNotNull(state.subtitle, state.badge)
                        .filter { it.isNotBlank() }
                        .joinToString("  ·  "),
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        RulerScrubber(
            positionMs = state.positionMs,
            durationMs = state.durationMs,
            accent = SwissAccent,
            line = SwissLine,
            onSeek = actions.onSeek,
        )
        Spacer(Modifier.height(14.dp))
        // Bloque asimetrico: play masivo a la izquierda y matriz 3x2 a la derecha.
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PlayButton(
                isPlaying = state.isPlaying,
                accent = SwissAccent,
                contentColor = Color.White,
                shape = RoundedCornerShape(22.dp),
                size = 108.dp,
                onClick = actions.onPlayPause,
                modifier = Modifier.weight(0.4f),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(0.6f)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SwissCell(Modifier.weight(1f)) {
                        TransportIcon(Icons.Default.SkipPrevious, "Anterior", state.hasPrevious, Color.White, actions.onPrevious, 24.dp)
                    }
                    SwissCell(Modifier.weight(1f)) {
                        TransportIcon(Icons.Default.SkipNext, "Siguiente", state.hasNext, Color.White, actions.onNext, 24.dp)
                    }
                    SwissCell(Modifier.weight(1f)) {
                        TransportIcon(
                            Icons.Default.Shuffle, "Aleatorio", true,
                            if (state.isShuffle) SwissAccent else Color.White.copy(alpha = 0.6f),
                            actions.onToggleShuffle, 24.dp,
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SwissCell(Modifier.weight(1f)) {
                        TransportIcon(
                            repeatIcon(state.repeatMode), "Repetir", true,
                            if (state.repeatMode.isActive) SwissAccent else Color.White.copy(alpha = 0.6f),
                            actions.onCycleRepeat, 24.dp,
                        )
                    }
                    SwissCell(Modifier.weight(1f)) {
                        TransportIcon(Icons.AutoMirrored.Filled.PlaylistAdd, "Añadir a la cola", true, Color.White, actions.onOpenQueue, 24.dp)
                    }
                    SwissCell(Modifier.weight(1f)) {
                        IconButton(onClick = actions.onOpenEqualizer) {
                            Icon(Icons.Default.GraphicEq, "Ecualizador", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        VideoToolsRow(state, actions, SwissAccent, Color.White, Modifier.fillMaxWidth())
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SwissLine),
        ) {
            SwissStripItem(Modifier.weight(1f), Icons.Default.Lyrics, "Letras", actions.onOpenLyrics)
            SwissStripItem(Modifier.weight(1f), Icons.AutoMirrored.Filled.QueueMusic, "Cola", actions.onOpenQueue)
            SwissStripItem(Modifier.weight(1f), Icons.Default.GraphicEq, "Ecualizador", actions.onOpenEqualizer)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SwissCell(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .border(1.dp, SwissLine)
            .height(52.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun SwissStripItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    hidden: Boolean = false,
) {
    if (hidden) return
    Box(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
        }
    }
}

// ------------------------------------------------------------- scrubbers propios

@Composable
private fun LineScrubber(
    positionMs: Long,
    durationMs: Long,
    accent: Color,
    track: Color,
    onSeek: (Long) -> Unit,
) {
    fun fractionAt(x: Float, width: Float): Float =
        if (width <= 0f) 0f else (x / width).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        if (durationMs > 0) onSeek((fractionAt(offset.x, size.width.toFloat()) * durationMs).toLong())
                    }
                }
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures { change, _ ->
                        if (durationMs > 0) onSeek((fractionAt(change.position.x, size.width.toFloat()) * durationMs).toLong())
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val y = size.height / 2f
                val fraction = if (durationMs > 0) {
                    (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                drawLine(track, Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), StrokeCap.Round)
                drawLine(accent, Offset(0f, y), Offset(size.width * fraction, y), 3.dp.toPx(), StrokeCap.Round)
                drawCircle(accent, 7.dp.toPx(), Offset(size.width * fraction, y))
                drawCircle(Color.White, 3.5.dp.toPx(), Offset(size.width * fraction, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(timeText(positionMs), color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall)
            Text(timeText(durationMs), color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun WaveformStrip(
    waveform: List<Float>,
    fraction: Float,
    accent: Color,
    idle: Color,
) {
    Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
        val bars = if (waveform.isEmpty()) 48 else waveform.size
        val barWidth = size.width / (bars * 1.8f)
        val step = size.width / bars
        for (index in 0 until bars) {
            val value = if (waveform.isEmpty()) {
                0.35f + 0.5f * kotlin.math.abs(kotlin.math.sin(index * 0.6f))
            } else {
                waveform[index].coerceIn(0.05f, 1f)
            }
            val height = size.height * value
            val x = index * step + (step - barWidth) / 2f
            val color = if (index.toFloat() / bars <= fraction) accent else idle
            drawLine(
                color = color,
                start = Offset(x, (size.height - height) / 2f),
                end = Offset(x, (size.height + height) / 2f),
                strokeWidth = barWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun RulerScrubber(
    positionMs: Long,
    durationMs: Long,
    accent: Color,
    line: Color,
    onSeek: (Long) -> Unit,
) {
    fun fractionAt(x: Float, width: Float): Float =
        if (width <= 0f) 0f else (x / width).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        if (durationMs > 0) onSeek((fractionAt(offset.x, size.width.toFloat()) * durationMs).toLong())
                    }
                }
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures { change, _ ->
                        if (durationMs > 0) onSeek((fractionAt(change.position.x, size.width.toFloat()) * durationMs).toLong())
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val fraction = if (durationMs > 0) {
                    (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val ticks = 40
                val step = size.width / ticks
                for (index in 0..ticks) {
                    val x = index * step
                    val major = index % 5 == 0
                    val height = if (major) size.height * 0.65f else size.height * 0.35f
                    val color = if (index.toFloat() / ticks <= fraction) accent else line
                    drawLine(
                        color = color,
                        start = Offset(x, size.height - height),
                        end = Offset(x, size.height),
                        strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
                    )
                }
                drawLine(
                    color = accent,
                    start = Offset(size.width * fraction, 0f),
                    end = Offset(size.width * fraction, size.height),
                    strokeWidth = 3.dp.toPx(),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(timeText(positionMs), color = accent, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
            Text(timeText(durationMs), color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
        }
    }
}

// ------------------------------------------------------------- tarjeta de vista previa

/** Miniatura viva de una piel: se usa en el onboarding y en Ajustes. */
@Composable
fun PlayerSkinPreviewCard(
    skin: PlayerSkin,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (skin) {
        PlayerSkin.GLASS -> GlassAccent
        PlayerSkin.EDITORIAL -> EditorialAccent
        PlayerSkin.SWISS -> SwissAccent
    }
    val background = when (skin) {
        PlayerSkin.GLASS -> GlassBackground
        PlayerSkin.EDITORIAL -> EditorialBackground
        PlayerSkin.SWISS -> SwissBackground
    }
    val radius = when (skin) {
        PlayerSkin.GLASS -> 20.dp
        PlayerSkin.EDITORIAL -> 18.dp
        PlayerSkin.SWISS -> 2.dp
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(background)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(radius),
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = skin.label,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else Color.White.copy(alpha = 0.2f)),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row {
            // carátula
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(if (skin == PlayerSkin.SWISS) 2.dp else 12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.55f), if (skin == PlayerSkin.EDITORIAL) EditorialViolet else GlassIndigo),
                        ),
                    ),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.65f)),
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent.copy(alpha = 0.8f)),
                )
                Spacer(Modifier.height(8.dp))
                // scrubber
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (skin == PlayerSkin.SWISS) 10.dp else 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(if (skin == PlayerSkin.SWISS) 10.dp else 4.dp)
                            .background(accent),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        // controles: circulo / squircle / squircle grande a la izquierda
        when (skin) {
            PlayerSkin.SWISS -> Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent),
                )
                Spacer(Modifier.width(8.dp))
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(18.dp)
                            .border(1.dp, SwissLine, RoundedCornerShape(2.dp)),
                    )
                }
            }
            else -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(2) {
                    Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(if (skin == PlayerSkin.GLASS) CircleShape else RoundedCornerShape(9.dp))
                        .background(accent),
                )
                repeat(2) {
                    Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = skin.subtitle,
            color = Color.White.copy(alpha = 0.6f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Fila de selección con las tres pieles y su vista previa. */
@Composable
fun PlayerSkinSelector(
    selected: PlayerSkin,
    onSelect: (PlayerSkin) -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = true,
) {
    if (horizontal) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlayerSkin.values().forEach { skin ->
                PlayerSkinPreviewCard(
                    skin = skin,
                    selected = skin == selected,
                    onClick = { onSelect(skin) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayerSkin.values().forEach { skin ->
                PlayerSkinPreviewCard(
                    skin = skin,
                    selected = skin == selected,
                    onClick = { onSelect(skin) },
                )
            }
        }
    }
}
