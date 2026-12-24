package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.OptIn as AndroidOptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.clip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedaminelouati.oplayer.R
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import java.util.Locale
import com.mohamedaminelouati.oplayer.util.MediaUtils.formatDuration

@Composable
fun PlaybackErrorOverlay(error: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(R.string.playback_error),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                error,
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun PlayerTopHUD(
    showClock: Boolean,
    currentTime: String,
    showBattery: Boolean,
    batteryPercentage: Int,
    showVolume: Boolean,
    volumePercentage: Int,
    showBrightness: Boolean,
    brightnessPercentage: Int,
    showMediaInfo: Boolean,
    resolution: String?,
    modifier: Modifier = Modifier,
    mediaIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.HighQuality
) {
    val itemsVisible = (showClock && currentTime.isNotEmpty()) ||
            showBattery ||
            showVolume ||
            showBrightness ||
            (showMediaInfo && !resolution.isNullOrBlank())

    if (!itemsVisible) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showClock && currentTime.isNotEmpty()) {
            HudBadge(
                icon = Icons.Default.AccessTime,
                text = currentTime
            )
        }
        if (showBattery) {
            HudBadge(
                icon = Icons.Default.BatteryChargingFull,
                text = "$batteryPercentage%"
            )
        }
        if (showVolume) {
            HudBadge(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                text = "$volumePercentage%"
            )
        }
        if (showBrightness) {
            HudBadge(
                icon = Icons.Default.BrightnessMedium,
                text = "$brightnessPercentage%"
            )
        }
        if (showMediaInfo && !resolution.isNullOrBlank()) {
            HudBadge(
                icon = mediaIcon,
                text = resolution
            )
        }
    }
}

@Composable
private fun HudBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.95f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun PlayerDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    playbackSpeed: Float,
    sleepTimerActive: Boolean,
    sleepTimerTimeLeft: Long,
    onPlaylistClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onEqualizerClick: () -> Unit,
    onBookmarksClick: () -> Unit = {},
    onInfoClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: (() -> Unit)? = null,
    onRepeatVideoClick: (() -> Unit)? = null,
    onSubtitlesClick: (() -> Unit)? = null,
    onQualityClick: (() -> Unit)? = null,
    onPipClick: (() -> Unit)? = null,
    onCastClick: (() -> Unit)? = null,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        if (onRepeatVideoClick != null) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_repeat_video)) },
                onClick = {
                    onDismiss()
                    onRepeatVideoClick()
                },
                leadingIcon = { Icon(Icons.Default.Replay, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        if (onShareClick != null) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_share)) },
                onClick = {
                    onDismiss()
                    onShareClick()
                },
                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_add_to_playlist)) },
            onClick = {
                onDismiss()
                onPlaylistClick()
            },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        DropdownMenuItem(
            text = {
                val text = if (sleepTimerActive) stringResource(R.string.sleep_timer_format, formatDuration(sleepTimerTimeLeft))
                else stringResource(R.string.sleep_timer)
                Text(text)
            },
            onClick = {
                onDismiss()
                onSleepTimerClick()
            },
            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.playback_speed_format, String.format(java.util.Locale.US, "%.2f", playbackSpeed))) },
            onClick = {
                onDismiss()
                onSpeedClick()
            },
            leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.equalizer)) },
            onClick = {
                onDismiss()
                onEqualizerClick()
            },
            leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        if (onSubtitlesClick != null) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.subtitles_title)) },
                onClick = {
                    onDismiss()
                    onSubtitlesClick()
                },
                leadingIcon = { Icon(Icons.Default.Subtitles, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        if (onQualityClick != null) {
            DropdownMenuItem(
                text = { Text("Calidad") },
                onClick = {
                    onDismiss()
                    onQualityClick()
                },
                leadingIcon = { Icon(Icons.Default.Hd, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        if (onPipClick != null) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_pip)) },
                onClick = {
                    onDismiss()
                    onPipClick()
                },
                leadingIcon = { Icon(Icons.Default.PictureInPictureAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        if (onCastClick != null) {
            DropdownMenuItem(
                text = { Text("Transmitir") },
                onClick = {
                    onDismiss()
                    onCastClick()
                },
                leadingIcon = { Icon(Icons.Default.Cast, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            )
        }
        DropdownMenuItem(
            text = { Text("Marcadores") },
            onClick = {
                onDismiss()
                onBookmarksClick()
            },
            leadingIcon = { Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_information)) },
            onClick = {
                onDismiss()
                onInfoClick()
            },
            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.delete_from_device)) },
            onClick = {
                onDismiss()
                onDeleteClick()
            },
            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        )
    }
}

@Composable
fun VerticalIndicator(
    value: Float, 
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    visible: Boolean, 
    text: String,
    color: Color = Color.White,
    modifier: Modifier = Modifier,
    onEqualizerClick: (() -> Unit)? = null,
) {
    val animatedValue by animateFloatAsState(targetValue = value)
    AnimatedVisibility(
        visible = visible, 
        enter = fadeIn() + slideInHorizontally { if (modifier.toString().contains("CenterStart")) -20 else 20 }, 
        exit = fadeOut() + slideOutHorizontally { if (modifier.toString().contains("CenterStart")) -20 else 20 }, 
        modifier = modifier.padding(horizontal = 24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally, 
            modifier = Modifier
                .width(40.dp)
                .height(200.dp)
                .background(SpotyRipTokens.Ink, RoundedCornerShape(20.dp))
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(16.dp)
                    .weight(1f)
                    .background(SpotyRipTokens.Green, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp)), 
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(animatedValue)
                        .background(color)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
            if (onEqualizerClick != null) {
                androidx.compose.material3.IconButton(
                    onClick = onEqualizerClick,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.GraphicEq,
                        contentDescription = "Ecualizador",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
