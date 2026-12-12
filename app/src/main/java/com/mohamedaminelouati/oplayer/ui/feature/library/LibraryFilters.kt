package com.mohamedaminelouati.oplayer.ui.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.data.AudioModel

enum class OriginFilter(val label: String) {
    ALL("Todos"),
    LOCAL("Local"),
    YOUTUBE("YouTube"),
    YT_MUSIC("YT Music"),
    DOWNLOADED("Descargados"),
}

enum class DurationFilter(val label: String) {
    ALL("Todo"),
    SHORT("Cortos (< 5 min)"),
    LONG("Largos (> 15 min)"),
}

/** SOL-2026-12-12-022 (Bloque A): filtros de biblioteca aplicados una sola vez. */
data class LibraryFilters(
    val origin: OriginFilter = OriginFilter.ALL,
    val extension: String? = null,
    val duration: DurationFilter = DurationFilter.ALL,
) {
    val isActive: Boolean
        get() = origin != OriginFilter.ALL || extension != null || duration != DurationFilter.ALL
}

fun List<AudioModel>.filteredBy(filters: LibraryFilters): List<AudioModel> = filter { audio ->
    val extension = audio.name.substringAfterLast('.', "").uppercase()
    val originOk = when (filters.origin) {
        OriginFilter.ALL -> true
        OriginFilter.LOCAL -> !audio.path.contains("VaultTube", true) &&
            !audio.path.contains("YouTube", true)
        OriginFilter.YOUTUBE -> audio.path.contains("YouTube", true) &&
            !audio.path.contains("YT Music", true)
        OriginFilter.YT_MUSIC -> audio.path.contains("YT Music", true)
        OriginFilter.DOWNLOADED -> audio.path.contains("VaultTube", true)
    }
    val extensionOk = filters.extension == null || when (filters.extension) {
        "320" -> audio.estimatedKbps() >= 300
        else -> extension == filters.extension
    }
    val durationOk = when (filters.duration) {
        DurationFilter.ALL -> true
        DurationFilter.SHORT -> audio.duration in 1 until 5 * 60_000L
        DurationFilter.LONG -> audio.duration > 15 * 60_000L
    }
    originOk && extensionOk && durationOk
}

private fun AudioModel.estimatedKbps(): Int =
    if (duration > 0 && size > 0) {
        ((size * 8) / (duration / 1000).coerceAtLeast(1) / 1000).toInt()
    } else {
        0
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LibraryFiltersSheet(
    filters: LibraryFilters,
    onChange: (LibraryFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Filtros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onChange(LibraryFilters()) }) { Text("Limpiar") }
            }
            FilterGroupTitle("Origen")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OriginFilter.entries.forEach { origin ->
                    FilterChip(
                        selected = filters.origin == origin,
                        onClick = { onChange(filters.copy(origin = origin)) },
                        label = { Text(origin.label) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            FilterGroupTitle("Formato / calidad")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MP3", "FLAC", "M4A", "320").forEach { extension ->
                    FilterChip(
                        selected = filters.extension == extension,
                        onClick = {
                            onChange(filters.copy(extension = if (filters.extension == extension) null else extension))
                        },
                        label = { Text(if (extension == "320") "320 kbps" else extension) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            FilterGroupTitle("Duración")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DurationFilter.entries.forEach { duration ->
                    FilterChip(
                        selected = filters.duration == duration,
                        onClick = { onChange(filters.copy(duration = duration)) },
                        label = { Text(duration.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}
