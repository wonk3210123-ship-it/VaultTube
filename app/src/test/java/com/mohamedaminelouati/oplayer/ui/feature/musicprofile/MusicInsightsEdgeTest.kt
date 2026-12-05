package com.mohamedaminelouati.oplayer.ui.feature.musicprofile

import com.mohamedaminelouati.oplayer.data.PlayStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.YearMonth

class MusicInsightsEdgeTest {

    private fun stat(
        day: String = "2026-12-04",
        uri: String = "content://media/1",
        artist: String? = "Artista",
        plays: Int = 1,
        lastPlayed: Long = System.currentTimeMillis(),
    ) = PlayStat(day, uri, "Tema", artist, false, plays, lastPlayed, 200_000L)

    private fun lateEpoch(day: String, hour: Int): Long =
        java.time.LocalDate.parse(day).atTime(hour, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun nocturnalCountsDistinctDaysNotRows() {
        val night = "2026-12-01"
        val stats = listOf(
            stat(day = night, uri = "u1", lastPlayed = lateEpoch(night, 2)),
            stat(day = night, uri = "u2", lastPlayed = lateEpoch(night, 3)),
            stat(day = night, uri = "u3", lastPlayed = lateEpoch(night, 4)),
        )
        val trait = MusicInsights.dna(stats).traits.first { it.label == "Noctámbulo" }
        assertTrue("debe decir 1 día, no 3: ${trait.detail}", trait.detail.contains("1 días"))
    }

    @Test
    fun daytimePlaysAreNotNocturnal() {
        val day = "2026-12-01"
        val stats = listOf(stat(lastPlayed = lateEpoch(day, 15)))
        assertFalse(MusicInsights.dna(stats).traits.any { it.label == "Noctámbulo" })
    }

    @Test
    fun corruptDayDoesNotCrashTimeline() {
        val stats = listOf(
            stat(day = "no-es-fecha", uri = "u1"),
            stat(day = "2026-12-04", uri = "u2"),
        )
        val timeline = MusicInsights.timeline(stats)
        assertEquals(listOf(YearMonth.of(2026, 12)), timeline.map { it.month })
    }

    @Test
    fun zeroPlayCountsProduceNoArtificialData() {
        val dna = MusicInsights.dna(listOf(stat(plays = 0)))
        assertEquals("Sin datos", dna.traits.first().label)
    }

    @Test
    fun localAndRemoteSharesSumToOne() {
        val stats = listOf(
            stat(uri = "content://media/1", plays = 3),
            stat(uri = "vaulttube://youtube/xyz", plays = 1),
        )
        val dna = MusicInsights.dna(stats)
        assertEquals(0.75f, dna.localShare, 0.001f)
    }
}
