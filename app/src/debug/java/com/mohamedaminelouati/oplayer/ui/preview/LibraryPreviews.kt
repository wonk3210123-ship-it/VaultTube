package com.mohamedaminelouati.oplayer.ui.preview

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.data.AppTheme
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.data.MediaSortOrder
import com.mohamedaminelouati.oplayer.data.Playlist
import com.mohamedaminelouati.oplayer.data.RecentPlayback
import com.mohamedaminelouati.oplayer.data.VideoModel
import com.mohamedaminelouati.oplayer.ui.feature.library.HomeHeader
import com.mohamedaminelouati.oplayer.ui.feature.library.HomeTabPager
import com.mohamedaminelouati.oplayer.ui.feature.library.MediaTab
import com.mohamedaminelouati.oplayer.ui.feature.library.components.AudioListItem
import com.mohamedaminelouati.oplayer.ui.feature.library.components.HomeDashboard
import com.mohamedaminelouati.oplayer.ui.feature.library.components.HistoryItem
import com.mohamedaminelouati.oplayer.ui.feature.library.components.PlaylistListItem
import com.mohamedaminelouati.oplayer.ui.theme.OMediaPlayerTheme

private val sampleAudio = AudioModel(
    id = 1L,
    albumId = 10L,
    uri = Uri.parse("content://media/external/audio/media/1"),
    name = "Blinding Lights",
    artist = "The Weeknd",
    album = "After Hours",
    duration = 200_040L,
    size = 7_850_240L,
    path = "/storage/emulated/0/Music/VaultTube/Blinding Lights.mp3",
)

private val sampleVideo = AudioModel(
    id = 2L,
    albumId = 11L,
    uri = Uri.parse("content://media/external/audio/media/2"),
    name = "Bohemian Rhapsody",
    artist = "Queen",
    album = "A Night at the Opera",
    duration = 354_000L,
    size = 12_400_000L,
    path = "/storage/emulated/0/Music/VaultTube/Bohemian Rhapsody.m4a",
)

private val samplePlaylist = Playlist(id = 1, name = "Favoritas")

private val sampleHistoryItem = RecentPlayback(
    uri = "content://media/external/audio/media/1",
    position = 42_000L,
    duration = 200_040L,
    mediaType = "audio",
    name = "Blinding Lights",
    artist = "The Weeknd",
    size = 7_850_240L,
)

@Preview(name = "Biblioteca · Audios", widthDp = 412, heightDp = 500, showBackground = true)
@Composable
fun LibraryAudiosPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AudioListItem(
                    audio = sampleAudio,
                    isFavorite = true,
                    isDownloaded = true,
                    isPlaying = true,
                    onClick = {},
                    onDeleteClick = {},
                    onPlaylistClick = {},
                )
                AudioListItem(
                    audio = sampleVideo,
                    isFavorite = false,
                    isDownloaded = false,
                    onClick = {},
                    onDeleteClick = {},
                    onPlaylistClick = {},
                )
            }
        }
    }
}

@Preview(name = "Biblioteca · Listas", widthDp = 412, heightDp = 300, showBackground = true)
@Composable
fun LibraryPlaylistPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlaylistListItem(
                    playlist = samplePlaylist,
                    onClick = {},
                    onDelete = {},
                )
            }
        }
    }
}

@Preview(name = "Biblioteca · Historial", widthDp = 412, heightDp = 300, showBackground = true)
@Composable
fun LibraryHistoryPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HistoryItem(
                    item = sampleHistoryItem,
                    onClick = {},
                    onDelete = {},
                    onDeleteFromDevice = {},
                )
            }
        }
    }
}

@Preview(name = "Biblioteca · Pestañas", widthDp = 412, heightDp = 120, showBackground = true)
@Composable
fun LibraryTabsPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val pagerState = rememberPagerState(initialPage = 0, pageCount = { MediaTab.entries.size })
            HomeDashboard(
                pagerState = pagerState,
                selectedTab = MediaTab.AUDIOS,
                onTabSelected = {},
                showHistoryTab = true,
            )
        }
    }
}

private val sampleAudios = listOf(
    sampleAudio,
    sampleVideo,
    AudioModel(
        id = 3L,
        albumId = 12L,
        uri = Uri.parse("content://media/external/audio/media/3"),
        name = "Golden Hour",
        artist = "JVKE",
        album = "this is what ____ feels like",
        duration = 209_000L,
        size = 8_100_000L,
        path = "/storage/emulated/0/Music/VaultTube/Golden Hour.m4a",
    ),
)

private val sampleVideoModels = listOf(
    VideoModel(
        id = 101L,
        uri = Uri.parse("content://media/external/video/media/101"),
        name = "Viaje a la costa",
        duration = 92_000L,
        size = 48_000_000L,
        path = "/storage/emulated/0/Movies/VaultTube/Viaje a la costa.mp4",
    ),
    VideoModel(
        id = 102L,
        uri = Uri.parse("content://media/external/video/media/102"),
        name = "Concierto completo",
        duration = 3_600_000L,
        size = 1_200_000_000L,
        path = "/storage/emulated/0/Movies/VaultTube/Concierto completo.mp4",
    ),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Preview(name = "Biblioteca · Pantalla completa", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun LibraryFullScreenPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        val activeTabs = remember { MediaTab.entries.filter { it != MediaTab.HISTORY } }
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { activeTabs.size })
        val videosByUri = remember(sampleVideoModels) { sampleVideoModels.associateBy { it.uri.toString() } }
        val audiosByUri = remember(sampleAudios) { sampleAudios.associateBy { it.uri.toString() } }
        SharedTransitionLayout {
            val sharedTransitionScope = this
            AnimatedVisibility(visible = true) {
                val animatedVisibilityScope = this
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        HomeHeader(
                            pagerState = pagerState,
                            selectedTab = MediaTab.AUDIOS,
                            onTabSelected = {},
                            showHistoryTab = false,
                            searchQuery = "",
                            onSearchQueryChange = {},
                            isCurrentFolderOpen = false,
                            isNavPathOpen = false,
                            showFullHistoryScreen = false,
                            currentSelectedFolder = null,
                            selectedPlaylistForDetails = null,
                            videoNavPath = null,
                            audioNavPath = null,
                            currentContextKey = "tab_audios",
                            currentSortOrder = MediaSortOrder.DATE_DESC,
                            currentTabViewMode = 1,
                            itemCount = sampleAudios.size,
                            totalBytes = sampleAudios.sumOf { it.size },
                            onBackClick = {},
                            onSettingsClick = {},
                        )
                    },
                ) { padding ->
                    HomeTabPager(
                        pagerState = pagerState,
                        activeTabs = activeTabs,
                        isLoading = false,
                        searchQuery = "",
                        bottomPadding = 0.dp,
                        showRecentHistoryOnHome = false,
                        currentSortOrder = MediaSortOrder.DATE_DESC,
                        currentSelectedFolder = null,
                        selectedVideoFolder = null,
                        selectedAudioFolder = null,
                        selectedPlaylistForDetails = null,
                        recentPlayback = emptyList(),
                        sortedVideoFolders = emptyList(),
                        sortedAudioFolders = emptyList(),
                        sortedVideos = sampleVideoModels,
                        sortedAudios = sampleAudios,
                        sortedPlaylists = emptyList(),
                        favoriteUris = emptySet(),
                        sortedHistory = emptyList(),
                        sortedPlaylistItems = emptyList(),
                        videos = sampleVideoModels,
                        audios = sampleAudios,
                        videosByUri = videosByUri,
                        audiosByUri = audiosByUri,
                        isVideoPlaying = false,
                        isAudioPlaying = false,
                        activeVideoUri = null,
                        activeAudioUri = null,
                        padding = padding,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onVideoClick = { _, _, _ -> },
                        onAudioClick = { _, _, _ -> },
                        onOpenPlaylist = {},
                        onOpenHistory = {},
                        onMediaPendingPlaylist = { _, _ -> },
                        onFolderPendingPlaylist = { _, _ -> },
                        onFolderExclude = { _, _ -> },
                        onHistoryDeviceDelete = {},
                        onFolderDeviceDelete = { _, _ -> },
                        onVideoDeviceDelete = {},
                        onAudioDeviceDelete = {},
                    )
                }
            }
        }
    }
}
