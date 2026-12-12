package com.mohamedaminelouati.oplayer.ui.feature.library

import com.mohamedaminelouati.oplayer.data.RecentPlayback
import com.mohamedaminelouati.oplayer.data.SearchMediaItem

private const val VIDEO_MEDIA_TYPE = "video"

internal fun List<SearchMediaItem>.forTab(tab: MediaTab): List<SearchMediaItem> = when (tab) {
    MediaTab.AUDIOS -> filterIsInstance<SearchMediaItem.Audio>()
    MediaTab.VIDEOS -> filterIsInstance<SearchMediaItem.Video>()
    MediaTab.PLAYLISTS, MediaTab.HISTORY, MediaTab.FOLDERS, MediaTab.ARTISTS, MediaTab.ALBUMS -> this
}

@JvmName("recentPlaybackForTab")
internal fun List<RecentPlayback>.forTab(tab: MediaTab): List<RecentPlayback> = when (tab) {
    MediaTab.AUDIOS -> filterNot { it.mediaType == VIDEO_MEDIA_TYPE }
    MediaTab.VIDEOS -> filter { it.mediaType == VIDEO_MEDIA_TYPE }
    MediaTab.PLAYLISTS, MediaTab.HISTORY, MediaTab.FOLDERS, MediaTab.ARTISTS, MediaTab.ALBUMS -> this
}
