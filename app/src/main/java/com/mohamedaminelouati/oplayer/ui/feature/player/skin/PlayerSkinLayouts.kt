package com.mohamedaminelouati.oplayer.ui.feature.player.skin

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.media.PlayerRepeatMode
import com.mohamedaminelouati.oplayer.ui.common.AnimatedHeart
import com.mohamedaminelouati.oplayer.ui.common.MarqueeText
import com.mohamedaminelouati.oplayer.ui.common.UnifiedSeekBar
import com.mohamedaminelouati.oplayer.ui.common.rememberHaptics
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens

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
    val accentSecondary: Color? = null,
    val nextTitle: String? = null,
    // Bloque B: herramientas de video en la piel.
    val showVideoTools: Boolean = false,
    val playbackSpeed: Float = 1f,
    val isVolumeBoost: Boolean = false,
    val isFullscreen: Boolean = false,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isRemoteVideo: Boolean = false,
    val seekBarStyle: String = "line",
    val bufferedFraction: Float = 0f,
    val showModePill: Boolean = true,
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
    val onOpenAddToPlaylist: () -> Unit = {},
    val onToggleMute: () -> Unit = {},
    val onRotate: () -> Unit = {},
    val onLock: () -> Unit = {},
    val onOpenSleepTimer: () -> Unit = {},
    val onOpenMore: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onOpenCast: () -> Unit = {},
)

private val GlassAccent = SpotyRipTokens.Cream
private val GlassIndigo = SpotyRipTokens.Green
private val GlassViolet = SpotyRipTokens.Bordo
private val GlassBackground = SpotyRipTokens.Ink
private val EditorialAccent = SpotyRipTokens.Cream
private val EditorialViolet = SpotyRipTokens.Bordo
private val EditorialBackground = SpotyRipTokens.Ink
private val SwissBackground = SpotyRipTokens.Ink
private val SwissLine = SpotyRipTokens.Green
private val SwissAccent = SpotyRipTokens.Cream

/** Punto de entrada: elige la piel y deja intacto el estado de reproduccion. */
@Composable
fun PlayerSkinBody(
    skin: PlayerSkin,
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    topContent: @Composable () -> Unit = {},
) {
    if (state.isVideoMode && state.showVideoTools && !state.isRemoteVideo) {
        LocalVideoPortraitLayout(state, actions, modifier, topContent, videoContent)
        return
    }
    when (skin) {
        PlayerSkin.GLASS -> GlassSkin(state, actions, modifier, videoContent, topContent)
        PlayerSkin.EDITORIAL -> EditorialSkin(state, actions, modifier, videoContent, topContent)
        PlayerSkin.SWISS -> SwissSkin(state, actions, modifier, videoContent, topContent)
    }
}

/**
 * Bloque B: en modo video la caratula deja su cuadrado y pasa a un marco 16:9 a ancho
 * completo; en audio se mantiene el cuadrado de siempre.
 */
private fun Modifier.mediaFrame(state: PlayerSkinState): Modifier =
    if (state.isVideoMode) {
        if (state.showVideoTools && !state.isRemoteVideo) fillMaxSize()
        else fillMaxWidth().aspectRatio(16f / 9f)
    } else {
        fillMaxWidth().aspectRatio(1f)
    }

// ---------------------------------------------------------------- piezas comunes

private fun syntheticWaveform(): List<Float> =
    List(48) { index -> 0.35f + 0.5f * kotlin.math.abs(kotlin.math.sin(index * 0.6)).toFloat() }

/** Halo pulsante detrás de la carátula: dos acentos de la portada, pulso ligado a isPlaying. */
@Composable
private fun ArtworkHalo(
    isPlaying: Boolean,
    primary: Color,
    secondary: Color,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    spreadFraction: Float = 0.09f,
) {
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "artworkHalo")
    val pulse = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "artworkHaloPulse",
    )
    Canvas(modifier = modifier) {
        val glow = if (isPlaying && !reduceMotion) 0.32f + pulse.value * 0.38f else 0.30f
        val spread = size.minDimension * spreadFraction
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = glow),
                    secondary.copy(alpha = glow * 0.55f),
                    Color.Transparent,
                ),
                center = center,
                radius = size.maxDimension * 0.85f,
            ),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
        )
    }
}

@Composable
private fun VideoControlRow(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    accent: Color,
    contentColor: Color,
    playShape: Shape,
    playContentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        TransportIcon(
            Icons.Default.Fullscreen,
            stringResource(R.string.action_fullscreen),
            true,
            contentColor,
            actions.onToggleFullscreen,
            26.dp,
        )
        TransportIcon(
            Icons.Default.Replay10,
            stringResource(R.string.action_rewind_10),
            true,
            contentColor,
            actions.onRewind,
            28.dp,
        )
        PlayButton(
            isPlaying = state.isPlaying,
            accent = accent,
            contentColor = playContentColor,
            shape = playShape,
            size = 76.dp,
            onClick = actions.onPlayPause,
        )
        TransportIcon(
            Icons.Default.Forward10,
            stringResource(R.string.action_forward_10),
            true,
            contentColor,
            actions.onForward,
            28.dp,
        )
        TransportIcon(
            icon = if (state.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
            contentDescription = stringResource(
                if (state.isMuted) R.string.action_unmute else R.string.action_mute,
            ),
            enabled = true,
            tint = if (state.isMuted) accent else contentColor,
            onClick = actions.onToggleMute,
            size = 28.dp,
        )
    }
}

@Composable
private fun VideoQuickPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
            .border(1.dp, if (selected) accent else Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) accent else contentColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = if (selected) accent else contentColor.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}

@Composable
private fun VideoQuickPills(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    accent: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        VideoQuickPill(
            label = "Audio",
            icon = Icons.Default.Headphones,
            selected = false,
            accent = accent,
            contentColor = contentColor,
            onClick = { actions.onModeChange(false) },
            modifier = Modifier.weight(1f),
        )
        VideoQuickPill(
            label = stringResource(R.string.player_action_rotate),
            icon = Icons.Default.ScreenRotation,
            selected = false,
            accent = accent,
            contentColor = contentColor,
            onClick = actions.onRotate,
            modifier = Modifier.weight(1f),
        )
        VideoQuickPill(
            label = stringResource(R.string.action_lock),
            icon = if (state.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            selected = state.isLocked,
            accent = accent,
            contentColor = contentColor,
            onClick = actions.onLock,
            modifier = Modifier.weight(1f),
        )
        VideoQuickPill(
            label = stringResource(R.string.player_action_videos),
            icon = Icons.AutoMirrored.Filled.QueueMusic,
            selected = false,
            accent = accent,
            contentColor = contentColor,
            onClick = actions.onOpenQueue,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Layout vertical del reproductor de vídeo local (referencia de Hernán, SOL-033). */
@Composable
fun LocalVideoPortraitLayout(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    modifier: Modifier = Modifier,
    topContent: @Composable () -> Unit = {},
    videoContent: @Composable (Modifier) -> Unit = {},
) {
    val primary = GlassAccent
    val secondary = GlassViolet
    val frameShape = RoundedCornerShape(26.dp)
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier.fillMaxSize().background(GlassBackground)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.22f),
                            primary.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .padding(top = (if (statusTop > 0.dp) statusTop else 30.dp) + 4.dp, bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            topContent()
            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ArtworkHalo(
                        isPlaying = state.isPlaying,
                        primary = primary,
                        secondary = secondary,
                        cornerRadius = 26.dp,
                        modifier = Modifier.matchParentSize(),
                        spreadFraction = 0.04f,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(20.dp, frameShape, ambientColor = primary, spotColor = secondary)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(secondary, primary)),
                                shape = frameShape,
                            )
                            .clip(frameShape),
                    ) {
                        videoContent(Modifier.fillMaxSize())
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = primary,
                inactiveColor = Color.White.copy(alpha = 0.18f),
                style = state.seekBarStyle,
                bufferedFraction = state.bufferedFraction,
                animate = state.isPlaying,
            )
            Spacer(Modifier.height(10.dp))
            // A3 (SOL-044): transporte estilo Metrolist — pantalla completa, ±10 s y botón ancho Pausar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TransportIcon(Icons.Default.Fullscreen, stringResource(R.string.action_fullscreen), true, Color.White, actions.onToggleFullscreen, 26.dp)
                TransportIcon(Icons.Default.Replay10, stringResource(R.string.action_rewind_10), true, Color.White, actions.onRewind, 30.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .height(62.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(primary)
                        .clickable(onClick = actions.onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isPlaying) "Pausar" else "Reproducir",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                TransportIcon(Icons.Default.Forward10, stringResource(R.string.action_forward_10), true, Color.White, actions.onForward, 30.dp)
                TransportIcon(
                    icon = if (state.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = stringResource(if (state.isMuted) R.string.action_unmute else R.string.action_mute),
                    enabled = true,
                    tint = if (state.isMuted) primary else Color.White,
                    onClick = actions.onToggleMute,
                    size = 26.dp,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VideoActionPill("Audio", Icons.Default.Headphones, Modifier.weight(1f)) { actions.onModeChange(false) }
                VideoActionPill(stringResource(R.string.player_action_rotate), Icons.Default.ScreenRotation, Modifier.weight(1f), actions.onRotate)
                VideoActionPill(
                    label = stringResource(R.string.action_lock),
                    icon = if (state.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    modifier = Modifier.weight(1f),
                    onClick = actions.onLock,
                )
                VideoActionPill(stringResource(R.string.player_action_videos), Icons.AutoMirrored.Filled.QueueMusic, Modifier.weight(1f), actions.onOpenQueue)
            }
        }
    }
}

@Composable
private fun VideoGradientPlayButton(
    isPlaying: Boolean,
    primary: Color,
    secondary: Color,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (pressed && !reduceMotion) 6.dp else 0.dp,
        animationSpec = tween(90),
        label = "videoPlayShift",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.95f else 1f,
        animationSpec = tween(90),
        label = "videoPlayScale",
    )
    val glowTransition = rememberInfiniteTransition(label = "videoPlayGlow")
    val glowPhase by glowTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "videoPlayGlowPhase",
    )
    val glowAlpha = if (reduceMotion) 0.6f else if (isPlaying || pressed) glowPhase else 0.45f
    val glowPad = size * 0.22f
    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = shift.toPx()
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val spread = glowPad.toPx()
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.55f * glowAlpha),
                            secondary.copy(alpha = 0.55f * glowAlpha),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = this.size.maxDimension * 0.9f,
                    ),
                    topLeft = Offset(-spread, -spread),
                    size = Size(this.size.width + spread * 2f, this.size.height + spread * 2f),
                    cornerRadius = CornerRadius(
                        this.size.minDimension * 0.5f + spread,
                        this.size.minDimension * 0.5f + spread,
                    ),
                )
            }
            .size(size)
            .shadow(18.dp, CircleShape, ambientColor = primary, spotColor = secondary)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(primary, secondary)))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pausa" else "Reproducir",
            tint = Color.White,
            modifier = Modifier.size(size * 0.42f),
        )
    }
}

@Composable
private fun VideoActionPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(SpotyRipTokens.Green)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Fondo con la carátula desenfocada y velo oscuro para toda la app. */
@Composable
private fun ArtworkBackdrop(artwork: Any?) {
    if (artwork == null) return
    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.55f,
            modifier = Modifier
                .fillMaxSize()
                .blur(56.dp)
                .graphicsLayer {
                    scaleX = 1.25f
                    scaleY = 1.25f
                },
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.30f),
                            Color.Black.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )
    }
}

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
        // A5: clave estable para que el gesto no se reinicie en cada recomposición
        // (mientras suena, el reproductor se redibuja sin parar).
        val currentActions by rememberUpdatedState(actions)
        Box(
            modifier = modifier.pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        val third = size.width / 3f
                        when {
                            offset.x < third -> currentActions.onRewind()
                            offset.x > size.width - third -> currentActions.onForward()
                            else -> currentActions.onPlayPauseCenter()
                        }
                    },
                )
            }
                // A5 (SOL-044): deslizar la portada cambia de cancion, como en Metrolist.
                .pointerInput(Unit) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onHorizontalDrag = { _, dragAmount -> total += dragAmount },
                        onDragEnd = {
                            if (total <= -COVER_SWIPE_THRESHOLD) currentActions.onNext()
                            else if (total >= COVER_SWIPE_THRESHOLD) currentActions.onPrevious()
                        },
                    )
                },
        ) {
            CoverArt(state, Modifier.fillMaxSize())
        }
    }
}

private const val COVER_SWIPE_THRESHOLD = 90f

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
    val labels = listOf(
        false to stringResource(R.string.player_mode_song),
        true to stringResource(R.string.player_mode_video),
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEach { (video, label) ->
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
fun PlayerAudioHeader(
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AudioVideoPill(
            state = state,
            actions = actions,
            container = Color.White.copy(alpha = 0.10f),
            contentColor = Color.White,
            accent = accent,
        )
        Spacer(Modifier.width(6.dp))
        IconButton(onClick = actions.onOpenCast) {
            Icon(
                Icons.Default.Cast,
                contentDescription = stringResource(R.string.action_cast),
                tint = Color.White.copy(alpha = 0.85f),
            )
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
    accentSecondary: Color = accent,
) {
    val reduceMotion = rememberReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressShift by animateDpAsState(
        targetValue = if (pressed && !reduceMotion) 10.dp else 0.dp,
        animationSpec = tween(90),
        label = "playPressShift",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
        animationSpec = tween(90),
        label = "playPressScale",
    )
    val buttonColor by animateColorAsState(
        targetValue = if (pressed) lerp(accent, Color.Black, 0.45f) else accent,
        animationSpec = tween(120),
        label = "playButtonColor",
    )
    val iconColor by animateColorAsState(
        targetValue = if (pressed) Color.Black else contentColor,
        animationSpec = tween(120),
        label = "playIconColor",
    )
    val glowTransition = rememberInfiniteTransition(label = "playGlow")
    val glowPhase by glowTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "playGlowPhase",
    )
    val glowAlpha = if (reduceMotion) 0.5f else if (pressed || isPlaying) glowPhase else 0.35f
    val glowPad = size * 0.16f
    val cornerPx = size * 0.5f
    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = pressShift.toPx()
                scaleX = pressScale
                scaleY = pressScale
            }
            .drawBehind {
                val spread = glowPad.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.55f * glowAlpha),
                            accentSecondary.copy(alpha = 0.70f * glowAlpha),
                            accent.copy(alpha = 0.55f * glowAlpha),
                        ),
                    ),
                    topLeft = Offset(-spread, -spread),
                    size = Size(this.size.width + spread * 2f, this.size.height + spread * 2f),
                    cornerRadius = CornerRadius(cornerPx.toPx(), cornerPx.toPx()),
                )
            }
            .size(size)
            .clip(shape)
            .background(buttonColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = isPlaying,
            animationSpec = tween(if (reduceMotion) 0 else 180),
            label = "playPauseIcon",
        ) { playing ->
            Icon(
                if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playing) "Pausa" else "Reproducir",
                tint = iconColor,
                modifier = Modifier.size(size * 0.44f),
            )
        }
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
    // A6 (SOL-044): muelle al pulsar + ripple y vibracion ligera; con «reducir movimiento»
    // el boton no se escala pero sigue funcionando.
    val reduceMotion = rememberReduceMotion()
    val haptics = rememberHaptics()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.86f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "transportPressScale",
    )
    IconButton(
        onClick = {
            haptics.tap()
            onClick()
        },
        enabled = enabled,
        interactionSource = interaction,
        modifier = Modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
    ) {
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
    val secondary = state.accentSecondary ?: accent
    val videoRedesign = state.isVideoMode && state.showVideoTools && !state.isRemoteVideo
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haloPrimary = if (videoRedesign) GlassAccent else accent
    val haloSecondary = if (videoRedesign) GlassViolet else secondary
    val shape = RoundedCornerShape(28.dp)
    val waveform = remember(state.waveform, state.isVideoMode) {
        if (state.isVideoMode) emptyList<Float>() else state.waveform.ifEmpty { syntheticWaveform() }
    }
    Box(modifier.fillMaxSize().background(GlassBackground)) {
        ArtworkBackdrop(state.artwork)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(haloPrimary.copy(alpha = 0.20f), haloSecondary.copy(alpha = 0.12f), Color.Transparent),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = (if (state.isVideoMode) 14.dp else 6.dp) + navBottom),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            topContent()
            if (state.showModePill && state.isVideoMode && !videoRedesign) {
                AudioVideoPill(
                    state = state,
                    actions = actions,
                    container = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White,
                    accent = accent,
                )
            }
            Spacer(Modifier.height(if (state.isVideoMode) 8.dp else 2.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.mediaFrame(state)) {
                    ArtworkHalo(
                        isPlaying = state.isPlaying,
                        primary = haloPrimary,
                        secondary = haloSecondary,
                        cornerRadius = 28.dp,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(
                                if (videoRedesign) 30.dp else 26.dp,
                                shape,
                                ambientColor = haloPrimary,
                                spotColor = haloSecondary,
                            )
                            .border(
                                width = if (videoRedesign) 2.dp else 1.5.dp,
                                brush = Brush.linearGradient(listOf(haloPrimary, haloSecondary)),
                                shape = shape,
                            )
                            .clip(shape),
                    ) {
                        MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
                    }
                }
            }
            Spacer(Modifier.height(if (videoRedesign) 12.dp else 4.dp))
            if (!videoRedesign) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        MarqueeText(
                            text = state.title,
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.subtitle,
                            color = accent.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (state.showFavorite) {
                        AnimatedHeart(
                            isFavorite = state.isFavorite,
                            onCheckedChange = { next ->
                                if (next != state.isFavorite) actions.onToggleFavorite()
                            },
                            activeColor = accent,
                            inactiveColor = Color.White.copy(alpha = 0.75f),
                        )
                    }
                    if (!state.isVideoMode) {
                        IconButton(onClick = actions.onOpenLyrics) {
                            Icon(
                                Icons.Default.Lyrics,
                                contentDescription = "Letras",
                                tint = Color.White.copy(alpha = 0.75f),
                            )
                        }
                    }
                    IconButton(onClick = actions.onShare) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = Color.White.copy(alpha = 0.75f),
                        )
                    }
                    IconButton(onClick = actions.onOpenQueue) {
                        Icon(
                            Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = stringResource(R.string.queue),
                            tint = Color.White.copy(alpha = 0.75f),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = accent,
                inactiveColor = Color.White.copy(alpha = 0.22f),
                waveform = waveform,
                style = state.seekBarStyle,
                bufferedFraction = state.bufferedFraction,
                animate = state.isPlaying,
            )
            Spacer(Modifier.height(8.dp))
            if (videoRedesign) {
                VideoControlRow(
                    state = state,
                    actions = actions,
                    accent = accent,
                    contentColor = Color.White,
                    playShape = CircleShape,
                    playContentColor = Color.Black,
                )
                Spacer(Modifier.height(12.dp))
                VideoQuickPills(state, actions, accent, Color.White)
            } else {
                // A2 (SOL-044): controles estilo Metrolist — Anterior · Pausar ancho · Siguiente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TransportIcon(
                        icon = Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onPrevious,
                        size = 36.dp,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(accent)
                            .clickable(onClick = actions.onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Crossfade(
                                targetState = state.isPlaying,
                                animationSpec = tween(180),
                                label = "widePlayPauseIcon",
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (state.isPlaying) "Pausar" else "Reproducir",
                                color = Color.Black,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    TransportIcon(
                        icon = Icons.Default.SkipNext,
                        contentDescription = "Siguiente",
                        enabled = state.hasNext,
                        tint = Color.White,
                        onClick = actions.onNext,
                        size = 36.dp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    TransportIcon(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Fila",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenQueue,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Timer,
                        contentDescription = "Temporizador",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenSleepTimer,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Shuffle,
                        contentDescription = "Aleatorio",
                        enabled = true,
                        tint = if (state.isShuffle) accent else Color.White.copy(alpha = 0.6f),
                        onClick = actions.onToggleShuffle,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Lyrics,
                        contentDescription = "Letras",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenLyrics,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = repeatIcon(state.repeatMode),
                        contentDescription = "Repetir",
                        enabled = true,
                        tint = if (state.repeatMode.isActive) accent else Color.White.copy(alpha = 0.6f),
                        onClick = actions.onCycleRepeat,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = "Añadir a la lista",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenAddToPlaylist,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "Más",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenMore,
                        size = 26.dp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                VideoToolsRow(state, actions, accent, Color.White, Modifier.fillMaxWidth())
                if (state.isVideoMode) {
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
    val videoRedesign = state.isVideoMode && state.showVideoTools && !state.isRemoteVideo
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haloPrimary = if (videoRedesign) EditorialAccent else state.accent
    val haloSecondary = if (videoRedesign) EditorialViolet else (state.accentSecondary ?: EditorialViolet)
    val shape = RoundedCornerShape(26.dp)
    Box(modifier.fillMaxSize().background(EditorialBackground)) {
        ArtworkBackdrop(state.artwork)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.radialGradient(
                        listOf(haloSecondary.copy(alpha = 0.28f), haloPrimary.copy(alpha = 0.16f), Color.Transparent),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = (if (state.isVideoMode) 14.dp else 6.dp) + navBottom),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            topContent()
            if (state.showModePill && state.isVideoMode && !videoRedesign) {
                AudioVideoPill(
                    state = state,
                    actions = actions,
                    container = Color.White.copy(alpha = 0.10f),
                    contentColor = Color.White,
                    accent = EditorialAccent,
                )
            }
            Spacer(Modifier.height(if (state.isVideoMode) 8.dp else 2.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.mediaFrame(state)) {
                    ArtworkHalo(
                        isPlaying = state.isPlaying,
                        primary = haloPrimary,
                        secondary = haloSecondary,
                        cornerRadius = 26.dp,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(24.dp, shape, ambientColor = haloPrimary, spotColor = haloSecondary)
                            .border(
                                width = if (videoRedesign) 2.dp else 1.dp,
                                brush = Brush.linearGradient(listOf(haloPrimary, haloSecondary)),
                                shape = shape,
                            )
                            .clip(shape),
                    ) {
                        MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
                        if (!videoRedesign) {
                            // Franja de cristal con los metadatos dentro de la carátula.
                            // Velo casi opaco para que el texto impreso de la portada no
                            // compita con el titulo ni con los iconos.
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(SpotyRipTokens.Ink.copy(alpha = 0.88f))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        MarqueeText(
                                            text = state.title,
                                            modifier = Modifier.fillMaxWidth(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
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
                                        AnimatedHeart(
                                            isFavorite = state.isFavorite,
                                            onCheckedChange = { next ->
                                                if (next != state.isFavorite) actions.onToggleFavorite()
                                            },
                                            size = 22,
                                            activeColor = EditorialAccent,
                                            inactiveColor = Color.White,
                                        )
                                    }
                                    if (!state.isVideoMode) {
                                        IconButton(onClick = actions.onOpenLyrics) {
                                            Icon(
                                                Icons.Default.Lyrics,
                                                contentDescription = "Letras",
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    IconButton(onClick = actions.onShare) {
                                        Icon(
                                            Icons.Default.Share,
                                            contentDescription = stringResource(R.string.action_share),
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    IconButton(onClick = actions.onOpenQueue) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.QueueMusic,
                                            contentDescription = stringResource(R.string.queue),
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(if (videoRedesign) 12.dp else 4.dp))
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = EditorialAccent,
                inactiveColor = Color.White.copy(alpha = 0.18f),
                waveform = state.waveform,
                style = state.seekBarStyle,
                bufferedFraction = state.bufferedFraction,
                animate = state.isPlaying,
            )
            if (!videoRedesign) {
                Spacer(Modifier.height(8.dp))
                // A2 (SOL-044): controles estilo Metrolist — Anterior · Pausar ancho · Siguiente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TransportIcon(
                        icon = Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onPrevious,
                        size = 34.dp,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(EditorialAccent)
                            .clickable(onClick = actions.onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (state.isPlaying) "Pausar" else "Reproducir",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    TransportIcon(
                        icon = Icons.Default.SkipNext,
                        contentDescription = "Siguiente",
                        enabled = state.hasNext,
                        tint = Color.White,
                        onClick = actions.onNext,
                        size = 34.dp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    TransportIcon(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Fila",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenQueue,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Timer,
                        contentDescription = "Temporizador",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenSleepTimer,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Shuffle,
                        contentDescription = "Aleatorio",
                        enabled = true,
                        tint = if (state.isShuffle) EditorialAccent else Color.White.copy(alpha = 0.65f),
                        onClick = actions.onToggleShuffle,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.Lyrics,
                        contentDescription = "Letras",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenLyrics,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = repeatIcon(state.repeatMode),
                        contentDescription = "Repetir",
                        enabled = true,
                        tint = if (state.repeatMode.isActive) EditorialAccent else Color.White.copy(alpha = 0.65f),
                        onClick = actions.onCycleRepeat,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = "Añadir a la lista",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenAddToPlaylist,
                        size = 26.dp,
                    )
                    TransportIcon(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "Más",
                        enabled = true,
                        tint = Color.White,
                        onClick = actions.onOpenMore,
                        size = 26.dp,
                    )
                }
                Spacer(Modifier.height(12.dp))
                VideoToolsRow(state, actions, EditorialAccent, Color.White, Modifier.fillMaxWidth())
                if (state.isVideoMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DockItem(Icons.Default.GraphicEq, "Ecualizador", Color.White.copy(alpha = 0.8f), actions.onOpenEqualizer)
                        DockItem(Icons.Default.Lyrics, "Letras", Color.White.copy(alpha = 0.8f), actions.onOpenLyrics)
                        DockItem(Icons.AutoMirrored.Filled.QueueMusic, "Cola", Color.White.copy(alpha = 0.8f), actions.onOpenQueue)
                    }
                }
            } else {
                Spacer(Modifier.height(12.dp))
                VideoControlRow(
                    state = state,
                    actions = actions,
                    accent = EditorialAccent,
                    contentColor = Color.White,
                    playShape = RoundedCornerShape(20.dp),
                    playContentColor = Color.White,
                )
                Spacer(Modifier.height(12.dp))
                VideoQuickPills(state, actions, EditorialAccent, Color.White)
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
    val videoRedesign = state.isVideoMode && state.showVideoTools && !state.isRemoteVideo
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haloPrimary = if (videoRedesign) SwissAccent else state.accent
    val haloSecondary = if (videoRedesign) EditorialViolet else (state.accentSecondary ?: EditorialViolet)
    val shape = RoundedCornerShape(2.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SwissBackground)
            .padding(horizontal = 16.dp)
            .padding(bottom = navBottom),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(Modifier.height(10.dp))
        topContent()
        if (state.showModePill && state.isVideoMode && !videoRedesign) {
            AudioVideoPill(
                state = state,
                actions = actions,
                container = SwissLine,
                contentColor = Color.White,
                accent = SwissAccent,
            )
        }
        Spacer(Modifier.height(if (state.isVideoMode) 8.dp else 8.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.mediaFrame(state)) {
                ArtworkHalo(
                    isPlaying = state.isPlaying,
                    primary = haloPrimary,
                    secondary = haloSecondary,
                    cornerRadius = 2.dp,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = if (videoRedesign) 2.dp else 1.dp,
                            brush = Brush.linearGradient(listOf(haloPrimary, haloSecondary)),
                            shape = shape,
                        )
                        .clip(shape),
                ) {
                    MediaContainer(state, actions, videoContent, Modifier.fillMaxSize())
                }
            }
        }
        Spacer(Modifier.height(if (videoRedesign) 12.dp else 4.dp))
        if (!videoRedesign) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MarqueeText(
                        text = state.title,
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                    )
                    if (state.showFavorite) {
                        AnimatedHeart(
                            isFavorite = state.isFavorite,
                            onCheckedChange = { next ->
                                if (next != state.isFavorite) actions.onToggleFavorite()
                            },
                            activeColor = SwissAccent,
                            inactiveColor = Color.White.copy(alpha = 0.6f),
                        )
                    }
                    IconButton(onClick = actions.onShare) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row {
                    Text(
                        text = listOfNotNull(state.subtitle, state.badge)
                            .filter { it.isNotBlank() }
                            .joinToString("  ·  "),
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = com.mohamedaminelouati.oplayer.ui.theme.Figtree,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = SwissAccent,
                inactiveColor = SwissLine,
                waveform = state.waveform,
                style = state.seekBarStyle,
                bufferedFraction = state.bufferedFraction,
                animate = state.isPlaying,
            )
            Spacer(Modifier.height(8.dp))
            // A2 (SOL-044): controles estilo Metrolist — Anterior · Pausar ancho · Siguiente
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TransportIcon(Icons.Default.SkipPrevious, "Anterior", true, Color.White, actions.onPrevious, 34.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .height(62.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SwissAccent)
                        .clickable(onClick = actions.onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isPlaying) "Pausar" else "Reproducir",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                TransportIcon(Icons.Default.SkipNext, "Siguiente", state.hasNext, Color.White, actions.onNext, 34.dp)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TransportIcon(Icons.AutoMirrored.Filled.QueueMusic, "Fila", true, Color.White, actions.onOpenQueue, 26.dp)
                TransportIcon(Icons.Default.Timer, "Temporizador", true, Color.White, actions.onOpenSleepTimer, 26.dp)
                TransportIcon(
                    Icons.Default.Shuffle, "Aleatorio", true,
                    if (state.isShuffle) SwissAccent else Color.White.copy(alpha = 0.6f),
                    actions.onToggleShuffle, 26.dp,
                )
                TransportIcon(Icons.Default.Lyrics, "Letras", true, Color.White, actions.onOpenLyrics, 26.dp)
                TransportIcon(
                    repeatIcon(state.repeatMode), "Repetir", true,
                    if (state.repeatMode.isActive) SwissAccent else Color.White.copy(alpha = 0.6f),
                    actions.onCycleRepeat, 26.dp,
                )
                TransportIcon(Icons.AutoMirrored.Filled.PlaylistAdd, "Añadir a la lista", true, Color.White, actions.onOpenAddToPlaylist, 26.dp)
                TransportIcon(Icons.Default.MoreVert, "Más", true, Color.White, actions.onOpenMore, 26.dp)
            }
            Spacer(Modifier.height(12.dp))
            VideoToolsRow(state, actions, SwissAccent, Color.White, Modifier.fillMaxWidth())
            if (state.isVideoMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SwissLine),
                ) {
                    SwissStripItem(Modifier.weight(1f), Icons.Default.Lyrics, "Letras", actions.onOpenLyrics)
                    SwissStripItem(
                        Modifier.weight(1f),
                        Icons.AutoMirrored.Filled.QueueMusic,
                        "Cola",
                        actions.onOpenQueue,
                    )
                    SwissStripItem(Modifier.weight(1f), Icons.Default.GraphicEq, "Ecualizador", actions.onOpenEqualizer)
                }
            }
        } else {
            UnifiedSeekBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = actions.onSeek,
                activeColor = SwissAccent,
                inactiveColor = SwissLine,
                waveform = state.waveform,
                style = state.seekBarStyle,
                bufferedFraction = state.bufferedFraction,
                animate = state.isPlaying,
            )
            Spacer(Modifier.height(14.dp))
            VideoControlRow(
                state = state,
                actions = actions,
                accent = SwissAccent,
                contentColor = Color.White,
                playShape = RoundedCornerShape(22.dp),
                playContentColor = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            VideoQuickPills(state, actions, SwissAccent, Color.White)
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

    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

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
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (durationMs > 0) {
                                dragging = true
                                dragFraction = fractionAt(offset.x, size.width.toFloat())
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (durationMs > 0) {
                                dragFraction = fractionAt(change.position.x, size.width.toFloat())
                            }
                        },
                        onDragEnd = {
                            if (dragging) {
                                val target = (dragFraction * durationMs).toLong()
                                dragging = false
                                if (durationMs > 0) onSeek(target)
                            }
                        },
                        onDragCancel = { dragging = false },
                    )
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val y = size.height / 2f
                val fraction = when {
                    durationMs <= 0L -> 0f
                    dragging -> dragFraction
                    else -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                }
                drawLine(track, Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), StrokeCap.Round)
                drawLine(accent, Offset(0f, y), Offset(size.width * fraction, y), 3.dp.toPx(), StrokeCap.Round)
                drawCircle(accent, 7.dp.toPx(), Offset(size.width * fraction, y))
                drawCircle(Color.White, 3.5.dp.toPx(), Offset(size.width * fraction, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                timeText(if (dragging) (dragFraction * durationMs).toLong() else positionMs),
                color = Color.White.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelSmall,
            )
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
    animate: Boolean,
) {
    val transition = rememberInfiniteTransition(label = "waveformStripPulse")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveformStripPhase",
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
        val bars = if (waveform.isEmpty()) 48 else waveform.size
        val barWidth = size.width / (bars * 1.8f)
        val step = size.width / bars
        val phaseValue = if (animate) phase.value else 0f
        for (index in 0 until bars) {
            val value = if (waveform.isEmpty()) {
                0.35f + 0.5f * kotlin.math.abs(kotlin.math.sin(index * 0.6f))
            } else {
                waveform[index].coerceIn(0.05f, 1f)
            }
            val pulse = if (animate) {
                1f + 0.18f * kotlin.math.sin(phaseValue * 6.2831855f + index * 0.5f)
            } else {
                1f
            }
            val height = (size.height * value * pulse).coerceIn(2.dp.toPx(), size.height)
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

    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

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
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (durationMs > 0) {
                                dragging = true
                                dragFraction = fractionAt(offset.x, size.width.toFloat())
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (durationMs > 0) {
                                dragFraction = fractionAt(change.position.x, size.width.toFloat())
                            }
                        },
                        onDragEnd = {
                            if (dragging) {
                                val target = (dragFraction * durationMs).toLong()
                                dragging = false
                                if (durationMs > 0) onSeek(target)
                            }
                        },
                        onDragCancel = { dragging = false },
                    )
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val fraction = when {
                    durationMs <= 0L -> 0f
                    dragging -> dragFraction
                    else -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                }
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
            Text(
                timeText(if (dragging) (dragFraction * durationMs).toLong() else positionMs),
                color = accent,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = com.mohamedaminelouati.oplayer.ui.theme.Figtree,
            )
            Text(timeText(durationMs), color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelMedium, fontFamily = com.mohamedaminelouati.oplayer.ui.theme.Figtree)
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
