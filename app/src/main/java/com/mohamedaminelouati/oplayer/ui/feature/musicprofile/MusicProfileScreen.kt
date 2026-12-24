package com.mohamedaminelouati.oplayer.ui.feature.musicprofile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.PlayStat
import com.mohamedaminelouati.oplayer.data.UserProfilePreferences
import com.mohamedaminelouati.oplayer.ui.feature.onboarding.MascotAvatar
import com.mohamedaminelouati.oplayer.ui.feature.onboarding.OnboardingScreen
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.time.LocalDate

enum class ProfilePeriod(val label: String, val storyLabel: String) {
    DAY("Día", "Tu día"),
    WEEK("Semana", "Tu semana"),
    MONTH("Mes", "Tu mes"),
    YEAR("Año", "Tu año"),
}

private fun periodStart(period: ProfilePeriod): String {
    val today = LocalDate.now()
    val from = when (period) {
        ProfilePeriod.DAY -> today
        ProfilePeriod.WEEK -> today.minusDays(6)
        ProfilePeriod.MONTH -> today.withDayOfMonth(1)
        ProfilePeriod.YEAR -> today.withDayOfYear(1)
    }
    return from.toString()
}

private data class ArtistStat(
    val name: String,
    val plays: Int,
    val topTitle: String,
    /** Caratula de su pista mas escuchada, si se guardo al reproducir. */
    val artworkUri: String? = null,
)

private data class TrackStat(
    val title: String,
    val artist: String,
    val plays: Int,
    /** Caratula real de la pista, si se guardo al reproducir. */
    val artworkUri: String? = null,
)

@Composable
fun MusicProfileScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onSettingsClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val dao = remember(context) { AppDatabase.getDatabase(context).appDao() }
    var period by rememberSaveable { mutableStateOf(ProfilePeriod.MONTH) }
    var showStories by remember { mutableStateOf(false) }
    var editProfile by remember { mutableStateOf(false) }
    val profile by UserProfilePreferences.state.collectAsStateWithLifecycle()

    val fromDay = remember(period) { periodStart(period) }
    val stats by remember(dao, fromDay) { dao.getPlayStatsSinceFlow(fromDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // VT-223: los favoritos tienen su apartado en Mi musica.
    val favorites by remember(dao) { dao.getFavoritesFlow() }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val artists = remember(stats) { aggregateArtists(stats) }
    val tracks = remember(stats) { aggregateTracks(stats) }
    val totalPlays = remember(stats) { stats.sumOf { it.playCount } }
    val minutes = remember(stats) { MusicInsights.totalMinutes(stats) }
    val youtubePlays = remember(stats) {
        stats.filter { MusicInsights.isRemoteUri(it.mediaUri) }.sumOf { it.playCount }
    }
    val localPlays = remember(stats) { totalPlays - youtubePlays }
    val dna = remember(stats) { MusicInsights.dna(stats) }
    val timeline = remember(stats) { MusicInsights.timeline(stats) }

    // VT-501: con las historias o el editor de perfil abiertos, el gesto es suyo.
    com.mohamedaminelouati.oplayer.ui.navigation.GateSectionSwipe(
        blocked = showStories || editProfile,
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (profile.photoUri != null) {
                    AsyncImage(
                        model = profile.photoUri,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.size(64.dp).clip(CircleShape),
                    )
                } else {
                    MascotAvatar(index = profile.mascot, size = 64)
                }
                Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(
                        profile.name.ifBlank { "Tu música" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (profile.genres.isNotEmpty()) {
                            profile.genres.joinToString(" · ")
                        } else {
                            "Lo que escuchas en SpotyRip"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { editProfile = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar perfil")
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfilePeriod.entries.forEach { option ->
                    androidx.compose.material3.FilterChip(
                        selected = period == option,
                        onClick = { period = option },
                        label = { Text(option.label) },
                    )
                }
            }
        }

        item {
            BentoSummary(
                totalPlays = totalPlays,
                minutes = minutes,
                tracks = tracks.size,
                artists = artists.size,
                localPlays = localPlays,
                youtubePlays = youtubePlays,
            )
        }

        item {
            FilledTonalButton(
                onClick = { showStories = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ver ${period.storyLabel.lowercase()} en historias")
            }
        }

        item {
            MusicDnaCard(dna = dna, profile = profile)
        }

        if (timeline.size > 1) {
            item {
                TimelineCard(timeline)
            }
        }

        if (favorites.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Favoritos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${favorites.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(favorites.take(20), key = { it.mediaUri }) { favorite ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (favorite.artworkUri != null) {
                            AsyncImage(
                                model = favorite.artworkUri,
                                contentDescription = favorite.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
                            )
                        } else {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(
                                favorite.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!favorite.artist.isNullOrBlank()) {
                                Text(
                                    favorite.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        item {
            Text("Artistas más escuchados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (artists.isEmpty()) {
            item {
                Text(
                    "Todavía no hay reproducciones en este período. Pon música y vuelve.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            }
        } else {
            itemsIndexed(artists.take(10)) { index, artist ->
                ArtistRow(index + 1, artist, maxPlays = artists.first().plays)
            }
        }

        if (tracks.isNotEmpty()) {
            item {
                Text("Canciones más escuchadas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            itemsIndexed(tracks.take(10)) { index, track ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (track.artist.isNotBlank()) {
                                Text(
                                    track.artist,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                        Text("${track.plays}×", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (editProfile) {
        Dialog(
            onDismissRequest = { editProfile = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            OnboardingScreen(
                initial = profile,
                onDone = {
                    UserProfilePreferences.save(it)
                    editProfile = false
                },
                onSkip = { editProfile = false },
            )
        }
    }

    if (showStories) {
        StoryDialog(
            period = period,
            totalPlays = totalPlays,
            minutes = minutes,
            artists = artists,
            tracks = tracks,
            onClose = { showStories = false },
        )
    }
}

@Composable
private fun BentoSummary(
    totalPlays: Int,
    minutes: Long,
    tracks: Int,
    artists: Int,
    localPlays: Int,
    youtubePlays: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BentoCard(modifier = Modifier.weight(1.4f)) {
                Text(
                    "$totalPlays",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "reproducciones",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BentoCard(modifier = Modifier.weight(1f)) {
                Text(
                    formatMinutes(minutes),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "de escucha",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BentoCard(modifier = Modifier.weight(1f)) {
                Text("$tracks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "títulos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BentoCard(modifier = Modifier.weight(1f)) {
                Text("$artists", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "artistas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BentoCard(modifier = Modifier.weight(1.2f)) {
                Text(
                    "${sourceShare(localPlays, youtubePlays)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "local · YouTube",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BentoCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

private fun formatMinutes(minutes: Long): String = when {
    minutes >= 6000 -> "${minutes / 60}h"
    minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
    else -> "${minutes}m"
}

private fun sourceShare(local: Int, youtube: Int): String {
    val total = local + youtube
    if (total <= 0) return "0 %"
    val localPercent = (local * 100 / total).coerceIn(0, 100)
    return "$localPercent %"
}

@Composable
private fun MusicDnaCard(
    dna: com.mohamedaminelouati.oplayer.ui.feature.musicprofile.MusicDna,
    profile: com.mohamedaminelouati.oplayer.data.UserProfile,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        ),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MascotAvatar(index = profile.mascot, size = 44)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("Tu ADN musical", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Calculado con lo que suena en SpotyRip",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            dna.traits.forEach { trait ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Column(modifier = Modifier.padding(start = 10.dp)) {
                        Text(trait.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            trait.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (dna.topArtists.isNotEmpty()) {
                Text(
                    "Top: " + dna.topArtists.take(3).joinToString(" · ") { it.first },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TimelineCard(buckets: List<com.mohamedaminelouati.oplayer.ui.feature.musicprofile.MonthBucket>) {
    val max = buckets.maxOf { it.plays }.coerceAtLeast(1)
    val months = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic",
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Línea de tiempo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                buckets.forEach { bucket ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text("${bucket.plays}", style = MaterialTheme.typography.labelSmall)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((96f * bucket.plays / max).coerceAtLeast(4f).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiary,
                                        ),
                                    ),
                                ),
                        )
                        Text(
                            months[bucket.month.monthValue - 1],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            buckets.lastOrNull()?.topArtist?.let { top ->
                Text(
                    "Este mes manda $top",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SourceChip(label: String, plays: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .padding(10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("$plays", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ArtistRow(rank: Int, artist: ArtistStat, maxPlays: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(colorsFor(artist.name))),
                contentAlignment = Alignment.Center,
            ) {
                Text(artist.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(artist.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${artist.plays} reproducciones · ${artist.topTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { artist.plays.toFloat() / maxPlays.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text("#$rank", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 10.dp))
        }
    }
}

@Composable
private fun StoryDialog(
    period: ProfilePeriod,
    totalPlays: Int,
    minutes: Long,
    artists: List<ArtistStat>,
    tracks: List<TrackStat>,
    onClose: () -> Unit,
) {
    val pages = remember(period, artists, tracks) {
        buildList {
            add(StoryPage.Intro(period.storyLabel, totalPlays, minutes, artists.size))
            artists.take(5).forEachIndexed { index, artist -> add(StoryPage.Artist(index + 1, artist)) }
            tracks.firstOrNull()?.let { add(StoryPage.TopTrack(it)) }
            add(StoryPage.Outro(totalPlays))
        }
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(pagerState.currentPage) {
        tick = 0
        repeat(50) {
            delay(100)
            tick += 1
        }
        if (pagerState.currentPage < pages.lastIndex) {
            pagerState.animateScrollToPage(pagerState.currentPage + 1)
        } else {
            onClose()
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(modifier = Modifier.fillMaxSize().background(SpotyRipTokens.Ink)) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { index ->
                val page = pages[index]
                val gradient = when (page) {
                    is StoryPage.Artist -> colorsFor(page.artist.name)
                    else -> listOf(SpotyRipTokens.Bordo, SpotyRipTokens.Green)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(gradient)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AnimatedContent(
                            targetState = page,
                            transitionSpec = {
                                (fadeIn(tween(400)) + slideInVertically(initialOffsetY = { it / 6 })) togetherWith
                                    (fadeOut(tween(200)) + slideOutVertically(targetOffsetY = { -it / 6 }))
                            },
                            label = "story",
                        ) { current ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                when (current) {
                                    is StoryPage.Intro -> {
                                        Text(
                                            current.title.uppercase(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = 0.75f),
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            "${current.totalPlays}",
                                            style = MaterialTheme.typography.displayLarge,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                        )
                                        Text("reproducciones", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.8f))
                                        Spacer(Modifier.height(18.dp))
                                        Text(
                                            "${current.minutes} minutos con ${current.artists} artistas",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    is StoryPage.Artist -> {
                                        Text(
                                            "TU ARTISTA #${current.rank}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = 0.75f),
                                        )
                                        Spacer(Modifier.height(18.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(150.dp)
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(colorsFor(current.artist.name))),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            val art = current.artist.artworkUri
                                            if (!art.isNullOrBlank()) {
                                                coil.compose.AsyncImage(
                                                    model = art,
                                                    contentDescription = current.artist.name,
                                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            } else {
                                                Text(
                                                    current.artist.name.take(1).uppercase(),
                                                    style = MaterialTheme.typography.displayMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(18.dp))
                                        Text(
                                            current.artist.name,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            "${current.artist.plays} reproducciones",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White.copy(alpha = 0.8f),
                                        )
                                    }
                                    is StoryPage.TopTrack -> {
                                        Text("TU CANCIÓN", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.75f))
                                        Spacer(Modifier.height(14.dp))
                                        val trackArt = current.track.artworkUri
                                        if (!trackArt.isNullOrBlank()) {
                                            coil.compose.AsyncImage(
                                                model = trackArt,
                                                contentDescription = current.track.title,
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(150.dp)
                                                    .clip(RoundedCornerShape(18.dp)),
                                            )
                                        } else {
                                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(80.dp))
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        Text(
                                            current.track.title,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            "${current.track.artist} · ${current.track.plays} reproducciones",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White.copy(alpha = 0.8f),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    is StoryPage.Outro -> {
                                        Text("SIGUE ASÍ", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.75f))
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            "Tu música te acompaña",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            "${current.totalPlays} reproducciones y contando",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                pages.indices.forEach { index ->
                    val progress = when {
                        index < pagerState.currentPage -> 1f
                        index > pagerState.currentPage -> 0f
                        else -> tick / 50f
                    }
                    val animated by animateFloatAsState(progress, tween(120), label = "story_progress")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animated)
                                .height(3.dp)
                                .background(Color.White),
                        )
                    }
                }
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 30.dp, end = 12.dp),
            ) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
            }
        }
    }
}

private sealed interface StoryPage {
    data class Intro(val title: String, val totalPlays: Int, val minutes: Long, val artists: Int) : StoryPage
    data class Artist(val rank: Int, val artist: ArtistStat) : StoryPage
    data class TopTrack(val track: TrackStat) : StoryPage
    data class Outro(val totalPlays: Int) : StoryPage
}

private fun aggregateArtists(stats: List<PlayStat>): List<ArtistStat> {
    return stats
        .groupBy { it.artist?.takeIf { artist -> artist.isNotBlank() } ?: "Desconocido" }
        .map { (name, entries) ->
            val top = entries.maxByOrNull { it.playCount }
            ArtistStat(
                name = name,
                plays = entries.sumOf { it.playCount },
                topTitle = top?.title.orEmpty(),
                artworkUri = top?.artworkUri?.takeIf { it.isNotBlank() }
                    ?: entries.firstOrNull { !it.artworkUri.isNullOrBlank() }?.artworkUri,
            )
        }
        .sortedByDescending { it.plays }
}

private fun aggregateTracks(stats: List<PlayStat>): List<TrackStat> {
    return stats
        .groupBy { it.mediaUri }
        .map { (_, entries) ->
            val latest = entries.maxByOrNull { it.lastPlayed }
            TrackStat(
                title = latest?.title ?: entries.first().title,
                artist = latest?.artist.orEmpty(),
                plays = entries.sumOf { it.playCount },
                artworkUri = entries.firstOrNull { !it.artworkUri.isNullOrBlank() }?.artworkUri,
            )
        }
        .sortedByDescending { it.plays }
}

private fun colorsFor(name: String): List<Color> {
    val hash = name.hashCode()
    val hue = ((hash % 360) + 360) % 360
    return listOf(
        Color.hsv((hue + 20f) % 360f, 0.65f, 0.45f),
        Color.hsv(hue.toFloat(), 0.8f, 0.25f),
    )
}
