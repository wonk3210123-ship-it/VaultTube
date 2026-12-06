package com.mohamedaminelouati.oplayer.domain.taste

import com.mohamedaminelouati.oplayer.data.PlayStat
import com.mohamedaminelouati.oplayer.data.UserProfile
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Una semilla de recomendación con su puntuación. */
data class TasteSeed(val value: String, val score: Double)

data class TasteProfile(
    val topArtists: List<TasteSeed>,
    val topTitles: List<TasteSeed>,
    val seeds: List<String>,
)

/**
 * Motor de gustos: puntúa artistas y pistas a partir del historial real con
 * decaimiento por recencia y añade el perfil del onboarding. Todo es puro para
 * poder testearlo sin Android.
 */
object TasteEngine {

    /** Vida media del interés: cada 14 días el peso de una escucha se reduce a la mitad. */
    private const val HALF_LIFE_DAYS = 14.0
    private const val PROFILE_BOOST = 2.5
    private const val SAVED_BOOST = 3.0

    fun profile(
        stats: List<PlayStat>,
        userProfile: UserProfile? = null,
        savedTitles: List<String> = emptyList(),
        today: LocalDate = LocalDate.now(),
    ): TasteProfile {
        val artistScores = mutableMapOf<String, Double>()
        val titleScores = mutableMapOf<String, Double>()

        stats.forEach { stat ->
            val weight = weightFor(stat, today)
            val plays = stat.playCount.coerceAtLeast(1)
            val artist = stat.artist?.trim().orEmpty()
            if (artist.isNotBlank()) {
                artistScores[artist] = (artistScores[artist] ?: 0.0) + weight * plays
            }
            val title = stat.title.trim()
            if (title.isNotBlank()) {
                titleScores[title] = (titleScores[title] ?: 0.0) + weight * plays
            }
        }

        userProfile?.let { profile ->
            profile.artists.forEach { artist ->
                artistScores[artist] = (artistScores[artist] ?: 0.0) + PROFILE_BOOST
            }
            profile.genres.forEach { genre ->
                artistScores[genre] = (artistScores[genre] ?: 0.0) + PROFILE_BOOST / 2
            }
        }

        savedTitles.forEach { saved ->
            titleScores[saved] = (titleScores[saved] ?: 0.0) + SAVED_BOOST
        }

        val artists = artistScores.toSeedList()
        val titles = titleScores.toSeedList()

        val seeds = buildList {
            addAll(artists.take(3).map { it.value })
            addAll(titles.take(2).map { it.value })
            userProfile?.interests?.take(2)?.let { addAll(it) }
        }.distinct()

        return TasteProfile(artists, titles, seeds)
    }

    /** Peso de una escucha según cuántos días han pasado. */
    fun weightFor(stat: PlayStat, today: LocalDate): Double {
        val day = runCatching { LocalDate.parse(stat.day) }.getOrNull() ?: return 0.5
        val days = ChronoUnit.DAYS.between(day, today).coerceAtLeast(0)
        val decay = Math.pow(0.5, days / HALF_LIFE_DAYS)
        return decay.coerceIn(0.05, 1.0)
    }

    private fun Map<String, Double>.toSeedList(): List<TasteSeed> =
        entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
            .take(10)
            .map { TasteSeed(it.key, it.value) }
}
