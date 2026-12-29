package com.mohamedaminelouati.oplayer.ui.feature.library

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mohamedaminelouati.oplayer.R
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.VideoModel
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.data.Playlist
import com.mohamedaminelouati.oplayer.data.PlaylistItem
import com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel
import com.mohamedaminelouati.oplayer.viewmodel.VideoViewModel
import com.mohamedaminelouati.oplayer.data.RecentPlayback
import com.mohamedaminelouati.oplayer.ui.feature.playlists.SmartPlaylistCard
import com.mohamedaminelouati.oplayer.ui.feature.playlists.SmartPlaylistKind
import com.mohamedaminelouati.oplayer.ui.feature.playlists.SmartPlaylistPreview
import androidx.compose.ui.text.font.FontWeight
import com.mohamedaminelouati.oplayer.ui.feature.library.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.unit.Dp
import com.mohamedaminelouati.oplayer.data.MediaSortOrder
import com.mohamedaminelouati.oplayer.data.SearchScope
import com.mohamedaminelouati.oplayer.data.SearchMediaItem
import com.mohamedaminelouati.oplayer.data.SecurityLockType
import com.mohamedaminelouati.oplayer.data.model.FolderNode
import com.mohamedaminelouati.oplayer.ui.feature.security.SecurityAuthDialog
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyListRow
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyMediaCard
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyMediaGrid
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotySectionHeader

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VideoRail(
    videos: List<VideoModel>,
    onVideoClick: (VideoModel) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        SpotySectionHeader(
            title = "Tus vídeos",
            count = "${videos.size}",
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
        )
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(videos, key = { it.id }) { video ->
                Column(
                    modifier = Modifier
                        .width(168.dp)
                        .clickable { onVideoClick(video) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        coil.compose.AsyncImage(
                            model = video.uri,
                            contentDescription = video.name,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Text(
                        video.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

private val LIBRARY_CONTENT_TOP = 4.dp
private val LIBRARY_ITEM_SPACING = 8.dp
private const val AUDIO_TAB_VIEW_MODE = 1
private const val VIDEO_TAB_VIEW_MODE = 2

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HomeTabPager(
    pagerState: PagerState,
    activeTabs: List<MediaTab>,
    isLoading: Boolean,
    searchQuery: String,
    searchScope: SearchScope = SearchScope.CURRENT_TYPE,
    sortedAllMedia: List<SearchMediaItem> = emptyList(),
    bottomPadding: Dp,
    showRecentHistoryOnHome: Boolean,
    currentSortOrder: MediaSortOrder,
    currentSelectedFolder: String?,
    selectedVideoFolder: String?,
    selectedAudioFolder: String?,
    selectedPlaylistForDetails: Playlist?,
    recentPlayback: List<RecentPlayback>,
    sortedVideoFolders: List<FolderNode>,
    sortedAudioFolders: List<FolderNode>,
    sortedVideos: List<VideoModel>,
    sortedAudios: List<AudioModel>,
    sortedPlaylists: List<Playlist>,
    favoriteUris: Set<String> = emptySet(),
    favoriteArtworks: List<String> = emptyList(),
    favoriteTitles: List<String> = emptyList(),
    mostPlayed: List<com.mohamedaminelouati.oplayer.data.PlayStat> = emptyList(),
    withLyrics: List<com.mohamedaminelouati.oplayer.data.AudioModel> = emptyList(),
    onOpenSmartPlaylist: (com.mohamedaminelouati.oplayer.ui.feature.playlists.SmartPlaylistKind) -> Unit = {},
    sortedHistory: List<RecentPlayback>,
    sortedPlaylistItems: List<PlaylistItem>,
    videos: List<VideoModel>,
    audios: List<AudioModel>,
    videosByUri: Map<String, VideoModel>,
    audiosByUri: Map<String, AudioModel>,
    downloadCovers: Map<String, String> = emptyMap(),
    downloadedTitles: Set<String> = emptySet(),
    scrollToTopTick: Int = 0,
    isVideoPlaying: Boolean,
    isAudioPlaying: Boolean,
    activeVideoUri: String?,
    activeAudioUri: String?,
    padding: PaddingValues,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: VideoViewModel? = null,
    audioViewModel: AudioViewModel? = null,
    onVideoClick: (String, Long, String?) -> Unit,
    onAudioClick: (String, Long, String?) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenHistory: () -> Unit,
    onMediaPendingPlaylist: (String, String) -> Unit,
    onFolderPendingPlaylist: (String, String) -> Unit,
    onFolderExclude: (String, Boolean) -> Unit,
    onHistoryDeviceDelete: (RecentPlayback) -> Unit,
    onFolderDeviceDelete: (String, Boolean) -> Unit,
    onVideoDeviceDelete: (VideoModel) -> Unit,
    onAudioDeviceDelete: (AudioModel) -> Unit,
    onVideoRename: (VideoModel, String) -> Unit = { _, _ -> },
    onAudioRename: (AudioModel, String) -> Unit = { _, _ -> },
    onFolderRename: (String, String, Boolean) -> Unit = { _, _, _ -> },
    selectedKeys: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    onToggleSelect: (String) -> Unit = {}
) {
    var preloadNeighborPages by remember { mutableStateOf(0) }
    LaunchedEffect(videos.isNotEmpty(), audios.isNotEmpty()) {
        if (videos.isEmpty() && audios.isEmpty()) return@LaunchedEffect
        delay(1200)
        preloadNeighborPages = 1
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val emptyLockType = remember { MutableStateFlow(SecurityLockType.NONE) }
    val emptyLockedFolders = remember { MutableStateFlow<Set<String>>(emptySet()) }
    val emptyLockedMedia = remember { MutableStateFlow<Set<String>>(emptySet()) }
    val securityLockType by (viewModel?.securityLockType ?: emptyLockType).collectAsStateWithLifecycle()
    val securityLockedFolders by (viewModel?.securityLockedFolders ?: emptyLockedFolders).collectAsStateWithLifecycle()
    val securityLockedMedia by (viewModel?.securityLockedMedia ?: emptyLockedMedia).collectAsStateWithLifecycle()
    val privatePlaylistIds by com.mohamedaminelouati.oplayer.data.PrivatePlaylistStore.ids
        .collectAsStateWithLifecycle()

    var pendingAuthAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val authViewModel = viewModel
    if (pendingAuthAction != null && securityLockType != SecurityLockType.NONE && authViewModel != null) {
        SecurityAuthDialog(
            lockType = securityLockType,
            videoViewModel = authViewModel,
            onSuccess = {
                val action = pendingAuthAction
                pendingAuthAction = null
                action?.invoke()
            },
            onDismiss = {
                pendingAuthAction = null
            }
        )
    }

    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }

    playlistToDelete?.let { playlist ->
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            title = { Text(stringResource(R.string.action_delete_playlist)) },
            text = { Text(stringResource(R.string.delete_playlist_confirm, playlist.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val p = playlistToDelete
                        playlistToDelete = null
                        p?.let { audioViewModel?.deletePlaylist(it) }
                    }
                ) {
                    Text(stringResource(R.string.action_delete_playlist), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val getParentFolderForUri: (String) -> String? = { uri ->
        videosByUri[uri]?.path?.substringBeforeLast("/", "")
            ?: audiosByUri[uri]?.path?.substringBeforeLast("/", "")
    }

    val isFolderProtected: (String) -> Boolean = { path ->
        if (securityLockType == SecurityLockType.NONE || securityLockedFolders.isEmpty()) false
        else securityLockedFolders.any { path == it || path.startsWith("$it/") }
    }

    val isMediaProtected: (String, String?) -> Boolean = { uri, parentFolder ->
        if (securityLockType == SecurityLockType.NONE) false
        else if (securityLockedMedia.contains(uri)) true
        else if (!parentFolder.isNullOrEmpty() && securityLockedFolders.isNotEmpty()) {
            securityLockedFolders.any { parentFolder == it || parentFolder.startsWith("$it/") }
        } else false
    }

    val runWithFolderAuth: (String, () -> Unit) -> Unit = { path, action ->
        if (isFolderProtected(path)) {
            pendingAuthAction = action
        } else {
            action()
        }
    }

    val runWithMediaAuth: (String, () -> Unit) -> Unit = { uri, action ->
        val parentFolder = getParentFolderForUri(uri)
        if (isMediaProtected(uri, parentFolder)) {
            pendingAuthAction = action
        } else {
            action()
        }
    }

    val handleToggleFolderLock: (String) -> Unit = { path ->
        if (securityLockedFolders.contains(path)) {
            runWithFolderAuth(path) {
                viewModel?.unlockFolder(path)
                Toast.makeText(context, context.getString(R.string.folder_unlocked_toast), Toast.LENGTH_SHORT).show()
            }
        } else {
            if (securityLockType == SecurityLockType.NONE) {
                Toast.makeText(context, context.getString(R.string.security_setup_required), Toast.LENGTH_LONG).show()
            } else {
                viewModel?.toggleFolderLock(path)
                Toast.makeText(context, context.getString(R.string.folder_locked_toast), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val handleToggleMediaLock: (String) -> Unit = { uri ->
        if (securityLockedMedia.contains(uri)) {
            runWithMediaAuth(uri) {
                viewModel?.unlockMedia(uri)
                Toast.makeText(context, context.getString(R.string.media_unlocked_toast), Toast.LENGTH_SHORT).show()
            }
        } else {
            if (securityLockType == SecurityLockType.NONE) {
                Toast.makeText(context, context.getString(R.string.security_setup_required), Toast.LENGTH_LONG).show()
            } else {
                viewModel?.toggleMediaLock(uri)
                Toast.makeText(context, context.getString(R.string.media_locked_toast), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val handlePlayFolder: (String, Boolean) -> Unit = { path, isVideo ->
        runWithFolderAuth(path) {
            scope.launch {
                if (isVideo) {
                    val videosInFolder = viewModel?.getSortedVideosInFolder(path).orEmpty()
                    if (videosInFolder.isNotEmpty()) {
                        viewModel?.setSelectedFolder(path)
                        viewModel?.playVideos(videosInFolder, 0)
                        val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(videosInFolder.first().uri.toString())
                        onVideoClick(encodedUri, -1L, "folder")
                    }
                } else {
                    val audiosInFolder = audioViewModel?.getSortedAudiosInFolder(path).orEmpty()
                    if (audiosInFolder.isNotEmpty()) {
                        audioViewModel?.setSelectedFolder(path)
                        audioViewModel?.playAudios(audiosInFolder, 0)
                        val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(audiosInFolder.first().uri.toString())
                        onAudioClick(encodedUri, -1L, "folder")
                    }
                }
            }
        }
    }

    val isSearchingGlobal = searchQuery.isNotEmpty() && (searchScope == SearchScope.CURRENT_TYPE || searchScope == SearchScope.ALL_MEDIA)
    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize().padding(padding), beyondViewportPageCount = preloadNeighborPages, userScrollEnabled = currentSelectedFolder == null && selectedPlaylistForDetails == null && !isSearchingGlobal && !isSelectionMode) { page ->
        val pageTab = activeTabs.getOrNull(page) ?: activeTabs.first()
        when (pageTab) {
            MediaTab.FOLDERS -> {
                FolderCollections(
                    videoFolders = sortedVideoFolders,
                    audioFolders = sortedAudioFolders,
                    onOpenVideoFolder = { folder ->
                        runWithFolderAuth(folder.path) {
                            if (folder.subFolders.isNotEmpty() && !folder.isFlattened) {
                                viewModel?.navigateIntoFolder(folder.path)
                            } else {
                                viewModel?.setSelectedFolder(folder.path)
                            }
                            val target = activeTabs.indexOf(MediaTab.VIDEOS)
                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    },
                    onOpenAudioFolder = { folder ->
                        runWithFolderAuth(folder.path) {
                            if (folder.subFolders.isNotEmpty() && !folder.isFlattened) {
                                audioViewModel?.navigateIntoFolder(folder.path)
                            } else {
                                audioViewModel?.setSelectedFolder(folder.path)
                            }
                            val target = activeTabs.indexOf(MediaTab.AUDIOS)
                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    },
                )
                return@HorizontalPager
            }
            MediaTab.ARTISTS -> {
                val artists = remember(audios) {
                    audios.groupBy { it.artist.trim().ifBlank { "Desconocido" } }
                        .map { (name, tracks) -> name to tracks }
                        .sortedBy { it.first.lowercase() }
                }
                CollectionListRows(
                    entries = artists,
                    icon = Icons.Default.Person,
                    onPlay = { tracks ->
                        if (tracks.isNotEmpty()) {
                            audioViewModel?.playAudios(tracks, 0)
                            onAudioClick(tracks.first().uri.toString(), -1L, "artist")
                        }
                    },
                )
                return@HorizontalPager
            }
            MediaTab.ALBUMS -> {
                val albums = remember(audios) {
                    audios.groupBy { it.album.trim().ifBlank { "Desconocido" } }
                        .map { (name, tracks) -> name to tracks }
                        .sortedBy { it.first.lowercase() }
                }
                CollectionListRows(
                    entries = albums,
                    icon = Icons.Default.MusicNote,
                    onPlay = { tracks ->
                        if (tracks.isNotEmpty()) {
                            audioViewModel?.playAudios(tracks, 0)
                            onAudioClick(tracks.first().uri.toString(), -1L, "album")
                        }
                    },
                )
                return@HorizontalPager
            }
            else -> Unit
        }
        val isSearchingAllMedia = searchQuery.isNotEmpty() && (pageTab == MediaTab.VIDEOS || pageTab == MediaTab.AUDIOS) && searchScope == SearchScope.ALL_MEDIA
        val isSearchingTabMedia = searchQuery.isNotEmpty() && (pageTab == MediaTab.VIDEOS || pageTab == MediaTab.AUDIOS) && searchScope == SearchScope.CURRENT_TYPE
        // Vídeos y audios muestran sus archivos directamente; solo listas e historial viven en "nivel carpeta".
        val isHomeRoot = currentSelectedFolder == null &&
            selectedPlaylistForDetails == null &&
            !isSearchingAllMedia &&
            !isSearchingTabMedia &&
            pageTab != MediaTab.PLAYLISTS &&
            pageTab != MediaTab.HISTORY
        val isFolderLevel = currentSelectedFolder == null &&
            selectedPlaylistForDetails == null &&
            !isSearchingAllMedia &&
            !isSearchingTabMedia &&
            pageTab != MediaTab.VIDEOS &&
            pageTab != MediaTab.AUDIOS
        val pageContextKey = when {
            pageTab == MediaTab.VIDEOS && selectedVideoFolder != null -> "folder_video_$selectedVideoFolder"
            pageTab == MediaTab.VIDEOS -> "tab_videos"
            pageTab == MediaTab.AUDIOS && selectedAudioFolder != null -> "folder_audio_$selectedAudioFolder"
            pageTab == MediaTab.AUDIOS -> "tab_audios"
            pageTab == MediaTab.PLAYLISTS && selectedPlaylistForDetails != null -> "playlist_${selectedPlaylistForDetails.id}"
            pageTab == MediaTab.PLAYLISTS -> "tab_playlists"
            pageTab == MediaTab.HISTORY -> "tab_history"
            else -> "default"
        }
        val pageViewMode by remember(pageContextKey) {
            val studyDefault = when (pageContextKey) {
                "tab_audios" -> AUDIO_TAB_VIEW_MODE
                "tab_videos" -> VIDEO_TAB_VIEW_MODE
                else -> null
            }
            viewModel?.getFolderViewMode(pageContextKey, studyDefault) ?: flowOf(studyDefault ?: 0)
        }.collectAsStateWithLifecycle(initialValue = viewModel?.defaultViewMode?.value ?: 0)

        val pageSortedFolders = remember(pageTab, sortedVideoFolders, sortedAudioFolders) {
            if (pageTab == MediaTab.VIDEOS) sortedVideoFolders else if (pageTab == MediaTab.AUDIOS) sortedAudioFolders else emptyList()
        }
        val pageRecentPlayback = remember(recentPlayback, pageTab) { recentPlayback.forTab(pageTab) }
        val pageAllMedia = remember(sortedAllMedia, pageTab) { sortedAllMedia.forTab(pageTab) }

        val scrollContextKey = remember(pageTab, currentSelectedFolder, selectedPlaylistForDetails, currentSortOrder) {
            "${pageTab.name}_${currentSelectedFolder ?: "root"}_${selectedPlaylistForDetails?.id ?: "none"}_${currentSortOrder.name}"
        }
        val listState = remember(scrollContextKey) { LazyListState() }
        val gridState = remember(scrollContextKey) { LazyGridState() }

        LaunchedEffect(currentSortOrder, currentSelectedFolder, selectedPlaylistForDetails, searchQuery, searchScope) {
            listState.scrollToItem(0)
            gridState.scrollToItem(0)
        }

        // SOL-2026-12-12-022: tocar el logo devuelve la lista al inicio.
        LaunchedEffect(scrollToTopTick) {
            if (scrollToTopTick > 0) {
                listState.animateScrollToItem(0)
                gridState.animateScrollToItem(0)
            }
        }

        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = {
                if (pageTab == MediaTab.VIDEOS) viewModel?.manualRefresh()
                else audioViewModel?.manualRefresh()
            },
            modifier = Modifier.fillMaxSize()
        ) {
            if (isFolderLevel && pageSortedFolders.isEmpty() && pageTab != MediaTab.PLAYLISTS && pageTab != MediaTab.HISTORY) {
                EmptyState(searchQuery.isNotEmpty(), true)
            } else if (isSearchingAllMedia && pageAllMedia.isEmpty()) {
                EmptyState(searchQuery.isNotEmpty(), false)
            } else if (selectedPlaylistForDetails != null && sortedPlaylistItems.isEmpty()) {
                EmptyState(searchQuery.isNotEmpty(), false)
            } else if (!isFolderLevel && !isSearchingAllMedia && selectedPlaylistForDetails == null && (if (pageTab == MediaTab.VIDEOS) sortedVideos.isEmpty() else sortedAudios.isEmpty())) {
                EmptyState(searchQuery.isNotEmpty(), false)
            } else {
                if (pageViewMode == 1 || pageViewMode == 2) {
                    val cols = if (pageViewMode == 1) 2 else 1
                    val ratio = if (pageViewMode == 1) 1f else (16f / 9f)
                    LazyVerticalGrid(state = gridState, columns = GridCells.Fixed(cols), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, top = LIBRARY_CONTENT_TOP, end = 16.dp, bottom = 16.dp + bottomPadding), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(LIBRARY_ITEM_SPACING)) {
                        if (isHomeRoot) {
                            if (showRecentHistoryOnHome && pageRecentPlayback.isNotEmpty()) {
                                item(span = { GridItemSpan(cols) }) {
                                    RecentPlaybackSection(
                                        recentPlayback = pageRecentPlayback,
                                        onItemClick = { item, index ->
                                            runWithMediaAuth(item.uri) {
                                                viewModel?.playHistory(pageRecentPlayback, index, videos, audios, audiosByUri = audiosByUri)
                                                val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(item.uri)
                                                if (item.mediaType == "video") onVideoClick(encodedUri, item.position, "history") else onAudioClick(encodedUri, item.position, "history")
                                            }
                                        },
                                        onViewAllClick = {
                                            onOpenHistory()
                                        }
                                    )
                                }
                            }
                            if (sortedPlaylists.isNotEmpty()) {
                                item(span = { GridItemSpan(cols) }) {
                                    MadeForYouSection(
                                        playlists = sortedPlaylists,
                                        onOpenPlaylist = { playlist -> onOpenPlaylist(playlist) },
                                        onViewAll = {
                                            val target = activeTabs.indexOf(MediaTab.PLAYLISTS)
                                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                                        },
                                    )
                                }
                            } else {
                                item(span = { GridItemSpan(cols) }) {
                                    MadeForYouEmpty(
                                        onOpenPlaylists = {
                                            val target = activeTabs.indexOf(MediaTab.PLAYLISTS)
                                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                                        },
                                    )
                                }
                            }
                        }
                        if (isFolderLevel) {
                            if (pageTab == MediaTab.HISTORY) {
                                if (sortedHistory.isEmpty()) {
                                    item(span = { GridItemSpan(cols) }) { EmptyState(searchQuery.isNotEmpty(), false) }
                                } else {
                                    items(sortedHistory, key = { it.uri }) { item ->
                                        HistoryGridCard(
                                            item = item,
                                            onClick = {
                                                runWithMediaAuth(item.uri) {
                                                    val index = sortedHistory.indexOfFirst { it.uri == item.uri }.coerceAtLeast(0)
                                                    viewModel?.playHistory(sortedHistory, index, videos, audios, audiosByUri = audiosByUri)
                                                    val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(item.uri)
                                                    if (item.mediaType == "video") onVideoClick(encodedUri, item.position, "history") else onAudioClick(encodedUri, item.position, "history")
                                                }
                                            },
                                            onDelete = { viewModel?.deleteHistoryItem(item.uri) },
                                            onDeleteFromDevice = { onHistoryDeviceDelete(item) },
                                            onAddToPlaylist = { onMediaPendingPlaylist(item.uri, item.mediaType) },
                                            aspectRatio = ratio,
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(item.uri),
                                            onToggleSelect = { onToggleSelect(item.uri) }
                                        )
                                    }
                                }
                            } else if (pageTab == MediaTab.PLAYLISTS) {
                                if (sortedPlaylists.isNotEmpty()) {
                                    items(sortedPlaylists, key = { it.id }) { playlist ->
                                        PlaylistGridCard(
                                            playlist = playlist,
                                            onClick = { onOpenPlaylist(playlist) },
                                            onDelete = { playlistToDelete = playlist },
                                            isPrivate = privatePlaylistIds.contains(playlist.id.toString()),
                                            onTogglePrivate = {
                                                com.mohamedaminelouati.oplayer.data.PrivatePlaylistStore.toggle(
                                                    context,
                                                    playlist.id,
                                                )
                                            },
                                            aspectRatio = ratio,
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(playlist.id.toString()),
                                            onToggleSelect = { onToggleSelect(playlist.id.toString()) }
                                        )
                                    }
                                }
                            } else {
                                items(pageSortedFolders, key = { it.path }) { folderNode ->
                                    FolderGridItem(
                                        name = folderNode.name,
                                        path = folderNode.path,
                                        count = folderNode.videoCount,
                                        onClick = {
                                            runWithFolderAuth(folderNode.path) {
                                                if (folderNode.subFolders.isNotEmpty() && !folderNode.isFlattened) {
                                                    if (pageTab == MediaTab.VIDEOS) viewModel?.navigateIntoFolder(folderNode.path)
                                                    else audioViewModel?.navigateIntoFolder(folderNode.path)
                                                } else {
                                                    if (pageTab == MediaTab.VIDEOS) viewModel?.setSelectedFolder(folderNode.path)
                                                    else audioViewModel?.setSelectedFolder(folderNode.path)
                                                }
                                            }
                                        },
                                        onPlay = { handlePlayFolder(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onExclude = { onFolderExclude(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onAddToPlaylist = { onFolderPendingPlaylist(folderNode.path, if (pageTab == MediaTab.VIDEOS) "video" else "audio") },
                                        onDelete = { onFolderDeviceDelete(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onRename = { newName -> onFolderRename(folderNode.path, newName, pageTab == MediaTab.VIDEOS) },
                                        isLocked = isFolderProtected(folderNode.path),
                                        onToggleLock = { handleToggleFolderLock(folderNode.path) },
                                        aspectRatio = ratio,
                                        isSelectionMode = isSelectionMode,
                                        isSelected = selectedKeys.contains(folderNode.path),
                                        onToggleSelect = { onToggleSelect(folderNode.path) }
                                    )
                                }
                            }
                        } else if (selectedPlaylistForDetails != null) {
                            val currentPlaylist = selectedPlaylistForDetails
                            items(sortedPlaylistItems, key = { it.id }) { item ->
                                PlaylistGridItem(
                                    item = item,
                                    videosByUri = videosByUri,
                                    audiosByUri = audiosByUri,
                                    isPlaying = if (item.mediaType == "video") isVideoPlaying && activeVideoUri == item.mediaUri else isAudioPlaying && activeAudioUri == item.mediaUri,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onPlayItem = { clickedItem ->
                                        runWithMediaAuth(clickedItem.mediaUri) {
                                            val index = sortedPlaylistItems.indexOfFirst { it.id == clickedItem.id }.coerceAtLeast(0)
                                            audioViewModel?.playPlaylist(sortedPlaylistItems, index, videos, audios, videosByUri = videosByUri, audiosByUri = audiosByUri)
                                            val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(clickedItem.mediaUri)
                                            if (clickedItem.mediaType == "video") onVideoClick(encodedUri, -1L, "playlist_${currentPlaylist.id}") else onAudioClick(encodedUri, -1L, "playlist_${currentPlaylist.id}")
                                        }
                                    },
                                    playlist = currentPlaylist,
                                    audioViewModel = audioViewModel,
                                    onVideoDelete = { video -> onVideoDeviceDelete(video) },
                                    onAudioDelete = { audio -> onAudioDeviceDelete(audio) },
                                    onVideoRename = onVideoRename,
                                    onAudioRename = onAudioRename,
                                    aspectRatio = ratio,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(item.id.toString()),
                                    onToggleSelect = { onToggleSelect(item.id.toString()) }
                                )
                            }
                        } else if (isSearchingAllMedia) {
                            items(pageAllMedia, key = { it.searchKey }) { item ->
                                when (item) {
                                    is SearchMediaItem.Video -> {
                                        val uriStr = item.uri.toString()
                                        val isLocked = isMediaProtected(uriStr, item.model.path.substringBeforeLast("/", ""))
                                        VideoGridItem(
                                            video = item.model,
                                            coverUrl = downloadCovers[uriStr],
                                            isPlaying = isVideoPlaying && activeVideoUri == uriStr,
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            onClick = { uri ->
                                                runWithMediaAuth(uriStr) {
                                                    val index = pageAllMedia.indexOf(item).coerceAtLeast(0)
                                                    viewModel?.playMixedMedia(pageAllMedia, index)
                                                    onVideoClick(uri, -1L, "search")
                                                }
                                            },
                                            onDelete = { onVideoDeviceDelete(item.model) },
                                            onPlaylist = { onMediaPendingPlaylist(uriStr, "video") },
                                            onRename = { newName -> onVideoRename(item.model, newName) },
                                            isLocked = isLocked,
                                            onToggleLock = { handleToggleMediaLock(uriStr) },
                                            aspectRatio = ratio,
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(uriStr),
                                            onToggleSelect = { onToggleSelect(uriStr) }
                                        )
                                    }
                                    is SearchMediaItem.Audio -> {
                                        val uriStr = item.uri.toString()
                                        val isLocked = isMediaProtected(uriStr, item.model.path.substringBeforeLast("/", ""))
                                        AudioGridItem(
                                            audio = item.model,
                                            coverUrl = downloadCovers[uriStr],
                                            isPlaying = isAudioPlaying && activeAudioUri == uriStr,
                                            onClick = { uri ->
                                                runWithMediaAuth(uriStr) {
                                                    val index = pageAllMedia.indexOf(item).coerceAtLeast(0)
                                                    audioViewModel?.playMixedMedia(pageAllMedia, index)
                                                    onAudioClick(uri, -1L, "search")
                                                }
                                            },
                                            onDelete = { onAudioDeviceDelete(item.model) },
                                            onPlaylist = { onMediaPendingPlaylist(uriStr, "audio") },
                                            onRename = { newName -> onAudioRename(item.model, newName) },
                                            isLocked = isLocked,
                                            onToggleLock = { handleToggleMediaLock(uriStr) },
                                            aspectRatio = ratio,
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(uriStr),
                                            onToggleSelect = { onToggleSelect(uriStr) }
                                        )
                                    }
                                }
                            }
                        } else if (pageTab == MediaTab.VIDEOS) {
                            items(sortedVideos, key = { it.id }) { video ->
                                val uriStr = video.uri.toString()
                                val isLocked = isMediaProtected(uriStr, video.path.substringBeforeLast("/", ""))
                                VideoGridItem(
                                    video = video,
                                    coverUrl = downloadCovers[uriStr],
                                    isPlaying = isVideoPlaying && activeVideoUri == uriStr,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onClick = { uri ->
                                        runWithMediaAuth(uriStr) {
                                            val index = sortedVideos.indexOfFirst { it.id == video.id }.coerceAtLeast(0)
                                            viewModel?.playVideos(sortedVideos, index)
                                            onVideoClick(uri, -1L, "folder")
                                        }
                                    },
                                    onDelete = { onVideoDeviceDelete(video) },
                                    onPlaylist = { onMediaPendingPlaylist(uriStr, "video") },
                                    onRename = { newName -> onVideoRename(video, newName) },
                                    isLocked = isLocked,
                                    onToggleLock = { handleToggleMediaLock(uriStr) },
                                    aspectRatio = ratio,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(uriStr),
                                    onToggleSelect = { onToggleSelect(uriStr) }
                                )
                            }
                        } else {
                            // VT-270: la pestana Audios solo muestra audio; el carril
                            // "Tus videos" se quito de aqui para no mezclar tipos.
                            items(sortedAudios, key = { it.id }) { audio ->
                                val uriStr = audio.uri.toString()
                                val isLocked = isMediaProtected(uriStr, audio.path.substringBeforeLast("/", ""))
                                AudioGridItem(
                                    audio = audio,
                                    coverUrl = downloadCovers[uriStr],
                                    isPlaying = isAudioPlaying && activeAudioUri == uriStr,
                                    onClick = { uri ->
                                        runWithMediaAuth(uriStr) {
                                            val index = sortedAudios.indexOfFirst { it.id == audio.id }.coerceAtLeast(0)
                                            audioViewModel?.playAudios(sortedAudios, index)
                                            onAudioClick(uri, -1L, "folder")
                                        }
                                    },
                                    onDelete = { onAudioDeviceDelete(audio) },
                                    onPlaylist = { onMediaPendingPlaylist(uriStr, "audio") },
                                    onRename = { newName -> onAudioRename(audio, newName) },
                                    isLocked = isLocked,
                                    onToggleLock = { handleToggleMediaLock(uriStr) },
                                    aspectRatio = ratio,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(uriStr),
                                    onToggleSelect = { onToggleSelect(uriStr) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, top = LIBRARY_CONTENT_TOP, end = 16.dp, bottom = 16.dp + bottomPadding), verticalArrangement = Arrangement.spacedBy(LIBRARY_ITEM_SPACING)) {
                        if (isHomeRoot) {
                            if (showRecentHistoryOnHome && pageRecentPlayback.isNotEmpty()) {
                                item {
                                    RecentPlaybackSection(
                                        recentPlayback = pageRecentPlayback,
                                        onItemClick = { item, index ->
                                            runWithMediaAuth(item.uri) {
                                                viewModel?.playHistory(pageRecentPlayback, index, videos, audios, audiosByUri = audiosByUri)
                                                val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(item.uri)
                                                if (item.mediaType == "video") onVideoClick(encodedUri, item.position, "history") else onAudioClick(encodedUri, item.position, "history")
                                            }
                                        },
                                        onViewAllClick = {
                                            onOpenHistory()
                                        }
                                    )
                                }
                            }
                            if (sortedPlaylists.isNotEmpty()) {
                                item {
                                    MadeForYouSection(
                                        playlists = sortedPlaylists,
                                        onOpenPlaylist = { playlist -> onOpenPlaylist(playlist) },
                                        onViewAll = {
                                            val target = activeTabs.indexOf(MediaTab.PLAYLISTS)
                                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                                        },
                                    )
                                }
                            } else {
                                item {
                                    MadeForYouEmpty(
                                        onOpenPlaylists = {
                                            val target = activeTabs.indexOf(MediaTab.PLAYLISTS)
                                            if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                                        },
                                    )
                                }
                            }
                        }
                        if (isFolderLevel) {
                            if (pageTab == MediaTab.HISTORY) {
                                if (sortedHistory.isEmpty()) {
                                    item { EmptyState(searchQuery.isNotEmpty(), false) }
                                } else {
                                    items(sortedHistory, key = { it.uri }) { item ->
                                        HistoryItem(
                                            item = item,
                                            onClick = {
                                                runWithMediaAuth(item.uri) {
                                                    val index = sortedHistory.indexOfFirst { it.uri == item.uri }.coerceAtLeast(0)
                                                    viewModel?.playHistory(sortedHistory, index, videos, audios, audiosByUri = audiosByUri)
                                                    val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(item.uri)
                                                    if (item.mediaType == "video") onVideoClick(encodedUri, item.position, "history") else onAudioClick(encodedUri, item.position, "history")
                                                }
                                            },
                                            onDelete = {
                                                viewModel?.deleteHistoryItem(item.uri)
                                            },
                                            onDeleteFromDevice = { onHistoryDeviceDelete(item) },
                                            onAddToPlaylist = { onMediaPendingPlaylist(item.uri, item.mediaType) },
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(item.uri),
                                            onToggleSelect = { onToggleSelect(item.uri) }
                                        )
                                    }
                                }
                            } else if (pageTab == MediaTab.PLAYLISTS) {
                                // Bloque 4: playlists inteligentes automaticas, siempre presentes.
                                item {
                                    val favCount = favoriteUris.size
                                    val recentCount = recentPlayback.size
                                    val mostPlayedCount = mostPlayed.size
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        SmartPlaylistCard(
                                            preview = SmartPlaylistPreview(
                                                kind = SmartPlaylistKind.FAVORITES,
                                                count = favCount,
                                                artworkUris = favoriteArtworks,
                                                trackTitles = favoriteTitles,
                                            ),
                                            onOpen = { onOpenSmartPlaylist(SmartPlaylistKind.FAVORITES) },
                                        )
                                        SmartPlaylistCard(
                                            preview = SmartPlaylistPreview(
                                                kind = SmartPlaylistKind.RECENT,
                                                count = recentCount,
                                                artworkUris = recentPlayback.take(4).mapNotNull { it.uri },
                                                trackTitles = recentPlayback.take(2).map { it.name ?: "" },
                                            ),
                                            onOpen = { onOpenSmartPlaylist(SmartPlaylistKind.RECENT) },
                                        )
                                        SmartPlaylistCard(
                                            preview = SmartPlaylistPreview(
                                                kind = SmartPlaylistKind.MOST_PLAYED,
                                                count = mostPlayedCount,
                                                artworkUris = mostPlayed.take(4).mapNotNull { it.artworkUri },
                                                trackTitles = mostPlayed.take(2).map { it.title },
                                            ),
                                            onOpen = { onOpenSmartPlaylist(SmartPlaylistKind.MOST_PLAYED) },
                                        )
                                        SmartPlaylistCard(
                                            preview = SmartPlaylistPreview(
                                                kind = SmartPlaylistKind.WITH_LYRICS,
                                                count = withLyrics.size,
                                                artworkUris = withLyrics.take(4).mapNotNull { it.albumId?.let { id -> com.mohamedaminelouati.oplayer.util.MediaUtils.albumArtUri(id).toString() } },
                                                trackTitles = withLyrics.take(2).map { it.name },
                                            ),
                                            onOpen = { onOpenSmartPlaylist(SmartPlaylistKind.WITH_LYRICS) },
                                        )
                                        Text(
                                            text = "Tus listas",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(top = 6.dp),
                                        )
                                    }
                                }
                                if (sortedPlaylists.isEmpty()) { item { Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.no_playlists_yet), color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
                                else {
                                    items(sortedPlaylists, key = { it.id }) { playlist ->
                                        PlaylistListItem(
                                            playlist = playlist,
                                            onClick = { onOpenPlaylist(playlist) },
                                            onDelete = { playlistToDelete = playlist },
                                            isPrivate = privatePlaylistIds.contains(playlist.id.toString()),
                                            onTogglePrivate = {
                                                com.mohamedaminelouati.oplayer.data.PrivatePlaylistStore.toggle(
                                                    context,
                                                    playlist.id,
                                                )
                                            },
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(playlist.id.toString()),
                                            onToggleSelect = { onToggleSelect(playlist.id.toString()) }
                                        )
                                    }
                                }
                            } else {
                                items(pageSortedFolders, key = { it.path }) { folderNode ->
                                    FolderListItem(
                                        name = folderNode.name,
                                        path = folderNode.path,
                                        count = folderNode.videoCount,
                                        onClick = {
                                            runWithFolderAuth(folderNode.path) {
                                                if (folderNode.subFolders.isNotEmpty() && !folderNode.isFlattened) {
                                                    if (pageTab == MediaTab.VIDEOS) viewModel?.navigateIntoFolder(folderNode.path)
                                                    else audioViewModel?.navigateIntoFolder(folderNode.path)
                                                } else {
                                                    if (pageTab == MediaTab.VIDEOS) viewModel?.setSelectedFolder(folderNode.path)
                                                    else audioViewModel?.setSelectedFolder(folderNode.path)
                                                }
                                            }
                                        },
                                        onPlay = { handlePlayFolder(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onDelete = { onFolderDeviceDelete(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onExclude = { onFolderExclude(folderNode.path, pageTab == MediaTab.VIDEOS) },
                                        onAddToPlaylist = { onFolderPendingPlaylist(folderNode.path, if (pageTab == MediaTab.VIDEOS) "video" else "audio") },
                                        onRename = { newName -> onFolderRename(folderNode.path, newName, pageTab == MediaTab.VIDEOS) },
                                        isLocked = isFolderProtected(folderNode.path),
                                        onToggleLock = { handleToggleFolderLock(folderNode.path) },
                                        isSelectionMode = isSelectionMode,
                                        isSelected = selectedKeys.contains(folderNode.path),
                                        onToggleSelect = { onToggleSelect(folderNode.path) },
                                        previewTitles = previewTitlesForFolder(folderNode.path, pageTab, sortedVideos, sortedAudios)
                                    )
                                }
                            }
                        } else if (selectedPlaylistForDetails != null) {
                            val currentPlaylist = selectedPlaylistForDetails
                            items(sortedPlaylistItems, key = { it.id }) { item ->
                                MediaListItemInPlaylist(
                                    item = item,
                                    videosByUri = videosByUri,
                                    audiosByUri = audiosByUri,
                                    audioViewModel = audioViewModel,
                                    isPlaying = if (item.mediaType == "video") isVideoPlaying && activeVideoUri == item.mediaUri else isAudioPlaying && activeAudioUri == item.mediaUri,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onPlayItem = { clickedItem ->
                                        runWithMediaAuth(clickedItem.mediaUri) {
                                            val index = sortedPlaylistItems.indexOfFirst { it.id == clickedItem.id }.coerceAtLeast(0)
                                            audioViewModel?.playPlaylist(sortedPlaylistItems, index, videos, audios, videosByUri = videosByUri, audiosByUri = audiosByUri)
                                            val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(clickedItem.mediaUri)
                                            if (clickedItem.mediaType == "video") onVideoClick(encodedUri, -1L, "playlist_${currentPlaylist.id}") else onAudioClick(encodedUri, -1L, "playlist_${currentPlaylist.id}")
                                        }
                                    },
                                    playlist = currentPlaylist,
                                    onVideoDelete = { video -> onVideoDeviceDelete(video) },
                                    onAudioDelete = { audio -> onAudioDeviceDelete(audio) },
                                    onVideoRename = onVideoRename,
                                    onAudioRename = onAudioRename,
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(item.id.toString()),
                                    onToggleSelect = { onToggleSelect(item.id.toString()) }
                                )
                            }
                        } else if (isSearchingAllMedia) {
                            items(pageAllMedia, key = { it.searchKey }) { item ->
                                when (item) {
                                    is SearchMediaItem.Video -> {
                                        val uriStr = item.uri.toString()
                                        val isLocked = isMediaProtected(uriStr, item.model.path.substringBeforeLast("/", ""))
                                        VideoListItem(
                                            video = item.model,
                                            coverUrl = downloadCovers[uriStr],
                                            isPlaying = isVideoPlaying && activeVideoUri == uriStr,
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            onClick = {
                                                runWithMediaAuth(uriStr) {
                                                    val index = pageAllMedia.indexOf(item).coerceAtLeast(0)
                                                    viewModel?.playMixedMedia(pageAllMedia, index)
                                                    val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(uriStr)
                                                    onVideoClick(encodedUri, -1L, "search")
                                                }
                                            },
                                            onDeleteClick = { onVideoDeviceDelete(item.model) },
                                            onPlaylistClick = { onMediaPendingPlaylist(uriStr, "video") },
                                            onRename = { newName -> onVideoRename(item.model, newName) },
                                            isLocked = isLocked,
                                            onToggleLock = { handleToggleMediaLock(uriStr) },
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(uriStr),
                                            onToggleSelect = { onToggleSelect(uriStr) }
                                        )
                                    }
                                    is SearchMediaItem.Audio -> {
                                        val uriStr = item.uri.toString()
                                        val isLocked = isMediaProtected(uriStr, item.model.path.substringBeforeLast("/", ""))
                                        AudioListItem(
                                            audio = item.model,
                                            coverUrl = downloadCovers[uriStr],
                                            isPlaying = isAudioPlaying && activeAudioUri == uriStr,
                                            onPlayNext = { audioViewModel?.enqueueNext(uriStr, item.model.name) },
                                            onAddToQueue = { audioViewModel?.enqueueEnd(uriStr, item.model.name) },
                                            onClick = {
                                                runWithMediaAuth(uriStr) {
                                                    val index = pageAllMedia.indexOf(item).coerceAtLeast(0)
                                                    audioViewModel?.playMixedMedia(pageAllMedia, index)
                                                    val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(uriStr)
                                                    onAudioClick(encodedUri, -1L, "search")
                                                }
                                            },
                                            onDeleteClick = { onAudioDeviceDelete(item.model) },
                                            onPlaylistClick = { onMediaPendingPlaylist(uriStr, "audio") },
                                            onRename = { newName -> onAudioRename(item.model, newName) },
                                            isLocked = isLocked,
                                            onToggleLock = { handleToggleMediaLock(uriStr) },
                                            isSelectionMode = isSelectionMode,
                                            isSelected = selectedKeys.contains(uriStr),
                                            onToggleSelect = { onToggleSelect(uriStr) }
                                        )
                                    }
                                }
                            }
                        } else if (pageTab == MediaTab.VIDEOS) {
                            items(sortedVideos, key = { it.id }) { video ->
                                val uriStr = video.uri.toString()
                                val isLocked = isMediaProtected(uriStr, video.path.substringBeforeLast("/", ""))
                                VideoListItem(
                                    video = video,
                                    coverUrl = downloadCovers[uriStr],
                                    isPlaying = isVideoPlaying && activeVideoUri == uriStr,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onClick = {
                                        runWithMediaAuth(uriStr) {
                                            val index = sortedVideos.indexOfFirst { it.id == video.id }.coerceAtLeast(0)
                                            viewModel?.playVideos(sortedVideos, index)
                                            val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(uriStr)
                                            onVideoClick(encodedUri, -1L, "folder")
                                        }
                                    },
                                    onDeleteClick = { onVideoDeviceDelete(video) },
                                    onPlaylistClick = { onMediaPendingPlaylist(uriStr, "video") },
                                    onRename = { newName -> onVideoRename(video, newName) },
                                    isLocked = isLocked,
                                    onToggleLock = { handleToggleMediaLock(uriStr) },
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(uriStr),
                                    onToggleSelect = { onToggleSelect(uriStr) }
                                )
                            }
                        } else {
                            // VT-270: el carril "Tus videos" ya no se mezcla en Audios.
                            items(sortedAudios, key = { it.id }) { audio ->
                                val uriStr = audio.uri.toString()
                                val isLocked = isMediaProtected(uriStr, audio.path.substringBeforeLast("/", ""))
                                AudioListItem(
                                    audio = audio,
                                    coverUrl = downloadCovers[uriStr],
                                    isPlaying = isAudioPlaying && activeAudioUri == uriStr,
                                    // SOL-2026-12-12-022: favorito y cola desde la propia fila.
                                    isFavorite = favoriteUris.contains(uriStr),
                                    isDownloaded = downloadedTitles.contains(audio.name),
                                    onToggleFavorite = {
                                        audioViewModel?.toggleFavorite(
                                            mediaUri = uriStr,
                                            title = com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(audio.name, audio.name),
                                            artist = audio.artist,
                                            artworkUri = com.mohamedaminelouati.oplayer.util.MediaUtils
                                                .albumArtUri(audio.albumId)?.toString(),
                                            isVideo = false,
                                        )
                                    },
                                    onPlayNext = { audioViewModel?.enqueueNext(uriStr, audio.name) },
                                    onAddToQueue = { audioViewModel?.enqueueEnd(uriStr, audio.name) },
                                    onClick = {
                                        runWithMediaAuth(uriStr) {
                                            val index = sortedAudios.indexOfFirst { it.id == audio.id }.coerceAtLeast(0)
                                            audioViewModel?.playAudios(sortedAudios, index)
                                            val encodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeEncodeUri(uriStr)
                                            onAudioClick(encodedUri, -1L, "folder")
                                        }
                                    },
                                    onDeleteClick = { onAudioDeviceDelete(audio) },
                                    onPlaylistClick = { onMediaPendingPlaylist(uriStr, "audio") },
                                    onRename = { newName -> onAudioRename(audio, newName) },
                                    isLocked = isLocked,
                                    onToggleLock = { handleToggleMediaLock(uriStr) },
                                    isSelectionMode = isSelectionMode,
                                    isSelected = selectedKeys.contains(uriStr),
                                    onToggleSelect = { onToggleSelect(uriStr) }
                                )
                            }
                        }
                    }
                }
        }
    }
    }
}

/** Seccion "Hecho para ti" de Inicio: tarjetas de listas con el kit SpotyRip. */
@Composable
private fun MadeForYouSection(
    playlists: List<Playlist>,
    onOpenPlaylist: (Playlist) -> Unit,
    onViewAll: () -> Unit,
) {
    val cards = playlists.take(4)
    if (cards.isEmpty()) return
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        SpotySectionHeader(
            title = stringResource(R.string.home_made_for_you),
            modifier = Modifier.padding(horizontal = 4.dp),
            uppercase = false,
            trailing = {
                TextButton(onClick = onViewAll) {
                    Text(stringResource(R.string.view_all), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
        SpotyMediaGrid(
            itemCount = cards.size,
            columns = 2,
            spacing = 12.dp,
        ) { index ->
            val playlist = cards[index]
            SpotyMediaCard(
                title = playlist.name,
                subtitle = stringResource(R.string.tab_playlists),
                modifier = Modifier.clickable { onOpenPlaylist(playlist) },
                cover = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer,
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                },
            )
        }
    }
}

/** Estado vacio de "Hecho para ti": invita a abrir Listas cuando no hay playlists. */
@Composable
private fun MadeForYouEmpty(onOpenPlaylists: () -> Unit) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        SpotySectionHeader(
            title = stringResource(R.string.home_made_for_you),
            modifier = Modifier.padding(horizontal = 4.dp),
            uppercase = false,
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .clickable(onClick = onOpenPlaylists),
            shape = SpotyRipTokens.RowShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ) {
            Text(
                text = stringResource(R.string.no_playlists_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            )
        }
    }
}

/** Filas de biblioteca (albumes o artistas) con [SpotyListRow]. */
@Composable
private fun CollectionListRows(
    entries: List<Pair<String, List<AudioModel>>>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onPlay: (List<AudioModel>) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(LIBRARY_ITEM_SPACING),
    ) {
        if (entries.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.library_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(entries, key = { it.first }) { (name, tracks) ->
                SpotyListRow(
                    title = name,
                    subtitle = stringResource(R.string.songs_count, tracks.size),
                    modifier = Modifier.clickable { onPlay(tracks) },
                    leading = {
                        Box(
                            modifier = Modifier
                                .size(SpotyRipTokens.LibraryCoverSize)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    container = false,
                )
            }
        }
    }
}

/** Bloque 3: dos pistas de vista previa por carpeta, como en Lark. */
private fun previewTitlesForFolder(
    folderPath: String,
    tab: MediaTab,
    videos: List<VideoModel>,
    audios: List<AudioModel>,
): List<String> = if (tab == MediaTab.VIDEOS) {
    videos.filter { it.path.startsWith(folderPath) }
        .take(2)
        .map { it.name }
} else {
    audios.filter { it.path.startsWith(folderPath) }
        .take(2)
        .map { it.name }
}
