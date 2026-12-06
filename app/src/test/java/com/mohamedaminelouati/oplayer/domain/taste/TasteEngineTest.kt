package com.mohamedaminelouati.oplayer.domain.taste

import com.mohamedaminelouati.oplayer.data.PlayStat
import com.mohamedaminelouati.oplayer.data.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TasteEngineTest {

    private val today = LocalDate.of(2026, 12, 6)

    private fun stat(
        artist: String?,
        title: String,
        plays: Int,
        daysAgo: Long,
    ) = PlayStat(
        day = today.minusDays(daysAgo).toString(),
        mediaUri = "file:///music/$title.mp3",
        title = title,
        artist = artist,
        isVideo = false,
        playCount = plays,
    )

    @Test
    fun recentPlaysOutweighOldOnes() {
        val stats = listOf(
            stat("Reciente", "A", plays = 2, daysAgo = 1),
            stat("Viejo", "B", plays = 2, daysAgo = 120),
        )
        val profile = TasteEngine.profile(stats, today = today)
        assertEquals("Reciente", profile.topArtists.first().value)
    }

    @Test
    fun onboardingArtistsAppearWithoutHistory() {
        val profile = TasteEngine.profile(
            stats = emptyList(),
            userProfile = UserProfile(artists = setOf("Bad Bunny")),
            today = today,
        )
        assertEquals("Bad Bunny", profile.topArtists.first().value)
    }

    @Test
    fun savedTitlesBoostScore() {
        val stats = listOf(stat("X", "Normal", plays = 1, daysAgo = 20))
        val profile = TasteEngine.profile(
            stats = stats,
            savedTitles = listOf("Guardada"),
            today = today,
        )
        assertEquals("Guardada", profile.topTitles.first().value)
    }

    @Test
    fun decayStaysWithinBounds() {
        val fresh = TasteEngine.weightFor(stat("A", "t", 1, 0), today)
        val ancient = TasteEngine.weightFor(stat("A", "t", 1, 3650), today)
        assertEquals(1.0, fresh, 0.001)
        assertTrue(ancient >= 0.05)
        assertTrue(ancient < fresh)
    }

    @Test
    fun seedsAreDistinctAndLimited() {
        val stats = (1..20).map { stat("Artista $it", "Tema $it", 5, 1) }
        val profile = TasteEngine.profile(stats, today = today)
        assertEquals(profile.seeds.distinct().size, profile.seeds.size)
        assertTrue(profile.seeds.size <= 7)
    }

    @Test
    fun handlesMissingArtistAndBadDay() {
        val broken = PlayStat(
            day = "no-es-fecha",
            mediaUri = "x",
            title = "Suelta",
            artist = null,
            isVideo = false,
            playCount = 1,
        )
        val profile = TasteEngine.profile(listOf(broken), today = today)
        assertTrue(profile.topArtists.isEmpty())
        assertEquals("Suelta", profile.topTitles.first().value)
    }
}
