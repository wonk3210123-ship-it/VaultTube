package com.mohamedaminelouati.oplayer.ui.feature.library

import com.mohamedaminelouati.oplayer.data.RecentPlayback
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryMediaFilterTest {

    private fun recent(uri: String, mediaType: String) = RecentPlayback(
        uri = uri,
        position = 0L,
        duration = 0L,
        mediaType = mediaType,
        name = uri,
    )

    @Test
    fun `audios descarta videos del historial reciente`() {
        val items = listOf(recent("a1", "audio"), recent("v1", "video"))

        val visible = items.forTab(MediaTab.AUDIOS)

        assertEquals(listOf("a1"), visible.map { it.uri })
    }

    @Test
    fun `videos descarta audios del historial reciente`() {
        val items = listOf(recent("a1", "audio"), recent("v1", "video"))

        val visible = items.forTab(MediaTab.VIDEOS)

        assertEquals(listOf("v1"), visible.map { it.uri })
    }

    @Test
    fun `historial y listas no filtran por tipo`() {
        val items = listOf(recent("a1", "audio"), recent("v1", "video"))

        assertEquals(items, items.forTab(MediaTab.HISTORY))
        assertEquals(items, items.forTab(MediaTab.PLAYLISTS))
    }

    @Test
    fun `una lista vacia sigue vacia`() {
        assertEquals(emptyList<RecentPlayback>(), emptyList<RecentPlayback>().forTab(MediaTab.AUDIOS))
    }
}
