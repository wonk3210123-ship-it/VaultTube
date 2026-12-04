package com.mohamedaminelouati.oplayer.ui.feature.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.PlayStat
import java.time.LocalDate

enum class ReportPeriod(val label: String) {
    WEEK("Semana"),
    MONTH("Mes"),
    YEAR("Año"),
}

private fun startOfPeriod(period: ReportPeriod): String {
    val today = LocalDate.now()
    val from = when (period) {
        ReportPeriod.WEEK -> today.minusDays(6)
        ReportPeriod.MONTH -> today.withDayOfMonth(1)
        ReportPeriod.YEAR -> today.withDayOfYear(1)
    }
    return from.toString()
}

private data class RankedMedia(
    val uri: String,
    val title: String,
    val artist: String?,
    val playCount: Int,
)

@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onSettingsClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val dao = remember(context) { AppDatabase.getDatabase(context).appDao() }
    var period by rememberSaveable { mutableStateOf(ReportPeriod.WEEK) }

    val fromDay = remember(period) { startOfPeriod(period) }
    val stats by remember(dao, fromDay) { dao.getPlayStatsSinceFlow(fromDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList<PlayStat>())

    val ranked = remember(stats) {
        stats.groupBy { it.mediaUri }
            .map { (uri, entries) ->
                val latest = entries.maxByOrNull { it.lastPlayed }
                RankedMedia(
                    uri = uri,
                    title = latest?.title ?: entries.first().title,
                    artist = latest?.artist ?: entries.first().artist,
                    playCount = entries.sumOf { it.playCount },
                )
            }
            .sortedByDescending { it.playCount }
    }
    val totalPlays = ranked.sumOf { it.playCount }
    val maxPlays = ranked.maxOfOrNull { it.playCount } ?: 1

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Lo más escuchado",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                }
            }
            Text(
                text = "Cuenta todo lo reproducido en VaultTube: biblioteca, YouTube y YouTube Music.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportPeriod.entries.forEach { option ->
                    FilterChip(
                        selected = option == period,
                        onClick = { period = option },
                        label = { Text(option.label) },
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "$totalPlays reproducciones",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${ranked.size} títulos distintos · ${period.label.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (ranked.isEmpty()) {
            item {
                Text(
                    text = "Todavía no hay reproducciones en este período. Pon música y vuelve a mirar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            itemsIndexed(ranked.take(20)) { index, media ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = media.title,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            media.artist?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { media.playCount.toFloat() / maxPlays },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text(
                            text = "${media.playCount}×",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                }
            }
        }
    }
}
