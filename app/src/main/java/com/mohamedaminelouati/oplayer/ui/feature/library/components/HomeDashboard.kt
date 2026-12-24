package com.mohamedaminelouati.oplayer.ui.feature.library.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.mohamedaminelouati.oplayer.data.RecentPlayback
import com.mohamedaminelouati.oplayer.ui.feature.library.MediaTab
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyChip
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotySectionHeader

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeDashboard(
    pagerState: androidx.compose.foundation.pager.PagerState,
    selectedTab: MediaTab,
    onTabSelected: (MediaTab) -> Unit,
    showHistoryTab: Boolean = false
) {
    val availableTabs = remember(showHistoryTab) {
        if (showHistoryTab) MediaTab.entries else MediaTab.entries.filter { it != MediaTab.HISTORY }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(availableTabs) { index, tab ->
                val isSelected = pagerState.targetPage == index
                val tabLabel = when (tab) {
                    MediaTab.VIDEOS -> stringResource(R.string.tab_videos)
                    MediaTab.AUDIOS -> stringResource(R.string.tab_audios)
                    MediaTab.PLAYLISTS -> stringResource(R.string.tab_playlists)
                    MediaTab.FOLDERS -> "Carpetas"
                    MediaTab.ARTISTS -> "Artistas"
                    MediaTab.ALBUMS -> "Álbumes"
                    MediaTab.HISTORY -> stringResource(R.string.tab_history)
                }
                // SpotyRip: chips tipo pildora; activo en crema con texto bordo.
                SpotyChip(
                    label = tabLabel,
                    selected = isSelected,
                    modifier = Modifier
                        .height(36.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) },
                        ),
                )
            }
        }
    }
}

@Composable
fun RecentPlaybackSection(
    recentPlayback: List<RecentPlayback>,
    onItemClick: (RecentPlayback, Int) -> Unit,
    onViewAllClick: () -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        SpotySectionHeader(
            title = stringResource(R.string.watch_history),
            modifier = Modifier.padding(horizontal = 4.dp),
            trailing = {
                TextButton(onClick = onViewAllClick) {
                    Text(stringResource(R.string.view_all), color = MaterialTheme.colorScheme.primary)
                }
            },
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(recentPlayback, key = { it.uri }) { item ->
                RecentPlaybackItem(
                    item = item,
                    onClick = {
                        val index = recentPlayback.indexOfFirst { it.uri == item.uri }.coerceAtLeast(0)
                        onItemClick(item, index)
                    }
                )
            }
        }
    }
}

@Composable
fun ModernOmegaIcon(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
                    .size(48.dp)
            .clip(CircleShape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.primaryContainer,
                    )
                )
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ModernOmegaIconPreview() {
    MaterialTheme { Box(modifier = Modifier.padding(16.dp)) { ModernOmegaIcon() } }
}
