package com.mohamedaminelouati.oplayer.ui.feature.musicprofile

import com.mohamedaminelouati.oplayer.data.PlayStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MusicInsightsTest {

    private fun stat(
        day: String = "2026-12-04",
        uri: String = "content://media/1",
        artist: String? = "Artista",
        plays: Int = 1,
        duration: Long = 200_000L,
    ) = PlayStat(
        day = day,
        mediaUri = uri,
        title = "Tema",
        artist = artist,
        isVideo = false,
        playCount = plays,
        durationMs = duration,
    )

    @Test
    fun emptyHistoryHasNoTraits() {
        val dna = MusicInsights.dna(emptyList())
        assertEquals(0f, dna.variety)
        assertEquals("Sin datos", dna.traits.first().label)
        assertTrue(MusicInsights.timeline(emptyList()).isEmpty())
        assertEquals(0L, MusicInsights.totalMinutes(emptyList()))
    }

    @Test
    fun singleArtistIsFaithful() {
        val dna = MusicInsights.dna(List(5) { stat() })
        assertTrue(dna.traits.any { it.label == "Fiel" })
        assertTrue(dna.traits.any { it.label == "Fan declarado" })
    }

    @Test
    fun manyArtistsIsExplorer() {
        val stats = (1..6).map { stat(uri = "content://media/$it", artist = "Artista $it") }
        val dna = MusicInsights.dna(stats)
        assertTrue(dna.traits.any { it.label == "Explorador" })
    }

    @Test
    fun blankOrNullArtistFallsBackToUnknown() {
        val dna = MusicInsights.dna(listOf(stat(artist = null), stat(uri = "content://2", artist = "   ")))
        assertEquals(listOf("Desconocido"), dna.topArtists.map { it.first })
    }

    @Test
    fun youtubeCountsAsStreaming() {
        val local = stat(uri = "content://media/1", plays = 1)
        val remote = stat(uri = "vaulttube://youtube/abc", plays = 9)
        val dna = MusicInsights.dna(listOf(local, remote))
        assertTrue(dna.traits.any { it.label == "De streaming" })
    }

    @Test
    fun missingDurationUsesFallbackInsteadOfZero() {
        val minutes = MusicInsights.totalMinutes(listOf(stat(duration = 0L, plays = 1)))
        assertEquals(3L, minutes) // 210 000 ms de respaldo
    }

    @Test
    fun timelineGroupsByMonthInOrder() {
        val stats = listOf(
            stat(day = "2026-10-02", uri = "u1"),
            stat(day = "2026-12-04", uri = "u2", plays = 4),
            stat(day = "2026-12-05", uri = "u3", plays = 2),
        )
        val timeline = MusicInsights.timeline(stats)
        assertEquals(listOf(YearMonth.of(2026, 10), YearMonth.of(2026, 12)), timeline.map { it.month })
        assertEquals(6, timeline.last().plays)
    }

    @Test
    fun timelineLimitsWindow() {
        val stats = (1..10).map { month ->
            val m = month.toString().padStart(2, '0')
            stat(day = "2026-$m-01", uri = "u$month")
        }
        assertEquals(6, MusicInsights.timeline(stats, months = 6).size)
    }
}
