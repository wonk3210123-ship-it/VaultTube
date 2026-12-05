package com.mohamedaminelouati.oplayer.ui.feature.musicprofile

import com.mohamedaminelouati.oplayer.data.PlayStat
import java.time.LocalDate
import java.time.YearMonth

/** Rasgo del perfil calculado a partir del historial. */
data class MusicTrait(val label: String, val detail: String)

/** Un punto de la línea de tiempo mensual. */
data class MonthBucket(
    val month: YearMonth,
    val plays: Int,
    val distinctArtists: Int,
    val topArtist: String?,
)

data class MusicDna(
    val traits: List<MusicTrait>,
    val topArtists: List<Pair<String, Int>>,
    val variety: Float,
    val localShare: Float,
)

/**
 * Cálculos del ADN musical y de la línea de tiempo. Todos son puros para poder
 * probarlos sin Android; reciben ya los datos leídos de `play_stats`.
 */
object MusicInsights {

    private const val COVER_ASSUMED_MS = 210_000L

    fun totalMinutes(stats: List<PlayStat>): Long = stats.sumOf { stat ->
        val duration = if (stat.durationMs > 0L) stat.durationMs else COVER_ASSUMED_MS
        duration * stat.playCount
    } / 60_000L

    fun dna(stats: List<PlayStat>): MusicDna {
        val totalPlays = stats.sumOf { it.playCount }
        val byArtist = stats
            .groupBy { it.artist?.trim().orEmpty().ifBlank { "Desconocido" } }
            .mapValues { (_, rows) -> rows.sumOf { it.playCount } }
            .toList()
            .sortedByDescending { it.second }
        val distinctArtists = byArtist.size
        val localPlays = stats.filterNot { isRemoteUri(it.mediaUri) }.sumOf { it.playCount }
        val localShare = if (totalPlays == 0) 0f else localPlays.toFloat() / totalPlays
        val variety = if (totalPlays == 0) 0f else (distinctArtists.toFloat() / totalPlays).coerceIn(0f, 1f)
        val topShare = byArtist.firstOrNull()?.second?.let { plays ->
            if (totalPlays == 0) 0f else plays.toFloat() / totalPlays
        } ?: 0f

        val traits = mutableListOf<MusicTrait>()
        traits.add(
            when {
                totalPlays == 0 -> MusicTrait("Sin datos", "Escucha algo para crear tu ADN")
                variety >= 0.5f -> MusicTrait("Explorador", "Casi cada reproducción es de un artista distinto")
                variety >= 0.25f -> MusicTrait("Curioso", "Alternas artistas con frecuencia")
                else -> MusicTrait("Fiel", "Vuelves una y otra vez a los tuyos")
            },
        )
        if (topShare >= 0.4f && byArtist.isNotEmpty()) {
            traits.add(MusicTrait("Fan declarado", "${byArtist.first().first} es el ${(topShare * 100).toInt()} % de lo que oyes"))
        }
        traits.add(
            if (localShare >= 0.5f) {
                MusicTrait("De biblioteca", "El ${(localShare * 100).toInt()} % suena desde tus archivos")
            } else {
                MusicTrait("De streaming", "El ${((1 - localShare) * 100).toInt()} % viene de YouTube")
            },
        )
        val lateDays = stats.filter { isLate(it.lastPlayed) }.map { it.day }.distinct().size
        if (lateDays > 0) {
            traits.add(MusicTrait("Noctámbulo", "$lateDays días con música de madrugada"))
        }
        return MusicDna(traits, byArtist.take(5), variety, localShare)
    }

    fun timeline(stats: List<PlayStat>, months: Int = 6): List<MonthBucket> {
        if (stats.isEmpty()) return emptyList()
        val byMonth = stats
            .mapNotNull { stat -> parseDay(stat.day)?.let { YearMonth.from(it) to stat } }
            .groupBy({ it.first }, { it.second })
        return byMonth.entries
            .sortedByDescending { it.key }
            .take(months)
            .sortedBy { it.key }
            .map { (month, rows) ->
                val top = rows.groupBy { it.artist?.trim().orEmpty().ifBlank { "Desconocido" } }
                    .maxByOrNull { entry -> entry.value.sumOf { it.playCount } }
                    ?.key
                MonthBucket(
                    month = month,
                    plays = rows.sumOf { it.playCount },
                    distinctArtists = rows.mapNotNull { it.artist?.trim()?.takeIf(String::isNotBlank) }.distinct().size,
                    topArtist = top,
                )
            }
    }

    /** Un `day` no ISO (restauración o migración) no puede tumbar la pantalla. */
    private fun parseDay(day: String): LocalDate? = runCatching { LocalDate.parse(day) }.getOrNull()

    /** Una reproducción es remota si vino de YouTube (vídeo, música o pista unida). */
    fun isRemoteUri(uri: String): Boolean =
        uri.startsWith("vaulttube://youtube/") ||
            uri.startsWith("vaulttube-merge://") ||
            uri.startsWith("http://") ||
            uri.startsWith("https://")

    private fun isLate(epochMillis: Long): Boolean {
        val hour = java.time.Instant.ofEpochMilli(epochMillis)
            .atZone(java.time.ZoneId.systemDefault())
            .hour
        return hour in 0..5
    }
}
