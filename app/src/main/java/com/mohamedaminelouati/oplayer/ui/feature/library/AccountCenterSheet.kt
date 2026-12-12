package com.mohamedaminelouati.oplayer.ui.feature.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.UserProfilePreferences
import kotlinx.coroutines.launch

private enum class AccountPage { MAIN, ACCOUNTS, BACKUP, STATS, STORAGE }

/**
 * Centro de cuenta y sincronizacion.
 *
 * SOL-2026-12-12-022: el avatar deja de abrir Ajustes. Cada apartado hace lo que dice:
 * cuentas (datos de YouTube y borrado), respaldo JSON real, estadisticas calculadas y
 * almacenamiento con limpieza de cache.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountCenterSheet(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDownloads: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profile by UserProfilePreferences.state.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember(context) { AppDatabase.getDatabase(context) }
    val dao = database.appDao()
    val scope = rememberCoroutineScope()

    var page by remember { mutableStateOf(AccountPage.MAIN) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var cacheBytes by remember { mutableStateOf(AccountCenterActions.cacheSizeBytes(context)) }

    val downloads by dao.getDownloadedMediaFlow()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val subscriptions by dao.getSubscriptionsFlow()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val savedVideos by dao.getSavedVideosFlow()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mostPlayed by dao.getMostPlayedFlow(500)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val audios by dao.getAllAudios()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                val imported = AccountCenterActions.importBackup(context, database, uri)
                busy = false
                message = if (imported == null) {
                    "El archivo no es un respaldo válido de VaultTube"
                } else {
                    "Importados $imported registros"
                }
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            if (page == AccountPage.MAIN) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = profile.name.take(1).uppercase().ifBlank { "V" },
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(
                            text = profile.name.ifBlank { "Cuenta de VaultTube" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Centro de cuentas, respaldo y almacenamiento",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(Modifier.height(8.dp))

                AccountRow(
                    icon = Icons.Default.AccountCircle,
                    title = "Cuentas vinculadas",
                    subtitle = "${subscriptions.size} canales · ${savedVideos.size} vídeos guardados",
                    onClick = { page = AccountPage.ACCOUNTS },
                )
                AccountRow(
                    icon = Icons.Default.CloudSync,
                    title = "Sincronización y respaldo",
                    subtitle = "Exportar o importar listas, favoritos e historial (.json)",
                    onClick = { page = AccountPage.BACKUP },
                )
                AccountRow(
                    icon = Icons.Default.Insights,
                    title = "Estadísticas de escucha",
                    subtitle = "${mostPlayed.sumOf { it.playCount }} reproducciones registradas",
                    onClick = { page = AccountPage.STATS },
                )
                AccountRow(
                    icon = Icons.Default.Download,
                    title = "Almacenamiento offline",
                    subtitle = "%d archivos · %s".format(
                        downloads.size,
                        formatBytes(downloads.sumOf { it.sizeBytes }),
                    ) + " · caché " + formatBytes(cacheBytes),
                    onClick = { page = AccountPage.STORAGE },
                )
                AccountRow(
                    icon = Icons.Default.Settings,
                    title = "Ajustes técnicos",
                    subtitle = "Audio, escaneo de biblioteca y apariencia",
                    onClick = onOpenSettings,
                )
                message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { page = AccountPage.MAIN; message = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    Text(
                        text = when (page) {
                            AccountPage.ACCOUNTS -> "Cuentas vinculadas"
                            AccountPage.BACKUP -> "Sincronización y respaldo"
                            AccountPage.STATS -> "Estadísticas de escucha"
                            AccountPage.STORAGE -> "Almacenamiento offline"
                            AccountPage.MAIN -> ""
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))

                when (page) {
                    AccountPage.ACCOUNTS -> {
                        InfoLine("Sesión local de YouTube", "sin OAuth")
                        InfoLine("Canales suscritos", subscriptions.size.toString())
                        InfoLine("Vídeos guardados", savedVideos.size.toString())
                        InfoLine("Reproducciones de YouTube", mostPlayed.count { it.isVideo }.toString())
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    busy = true
                                    subscriptions.forEach { dao.deleteSubscription(it.channelId) }
                                    message = "Suscripciones borradas"
                                    busy = false
                                }
                            },
                            enabled = !busy && subscriptions.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Borrar suscripciones") }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    busy = true
                                    savedVideos.forEach { dao.deleteSavedVideo(it.videoId) }
                                    message = "Vídeos guardados borrados"
                                    busy = false
                                }
                            },
                            enabled = !busy && savedVideos.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Borrar vídeos guardados") }
                    }

                    AccountPage.BACKUP -> {
                        Text(
                            text = "El respaldo incluye listas, favoritos, canales, vídeos guardados e historial de reproducción.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    busy = true
                                    val path = AccountCenterActions.exportBackup(context, dao)
                                    message = if (path == null) {
                                        "No se pudo escribir el respaldo"
                                    } else {
                                        "Respaldo guardado en $path"
                                    }
                                    busy = false
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(if (busy) "Trabajando…" else "Exportar respaldo (.json)") }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Importar respaldo (.json)") }
                    }

                    AccountPage.STATS -> {
                        val totalPlays = mostPlayed.sumOf { it.playCount }
                        val totalMinutes = mostPlayed.sumOf { it.playCount * it.durationMs } / 60_000L
                        val topArtist = mostPlayed
                            .filter { !it.artist.isNullOrBlank() }
                            .groupBy { it.artist.orEmpty() }
                            .maxByOrNull { entry -> entry.value.sumOf { it.playCount } }
                        InfoLine("Reproducciones totales", totalPlays.toString())
                        InfoLine("Tiempo estimado", "${totalMinutes} min")
                        InfoLine("Pistas distintas", mostPlayed.size.toString())
                        InfoLine("Artista más escuchado", topArtist?.key ?: "—")
                        InfoLine("Local", mostPlayed.count { !it.mediaUri.startsWith("vaulttube://") }.toString())
                        InfoLine("Streaming", mostPlayed.count { it.mediaUri.startsWith("vaulttube://") }.toString())
                        Spacer(Modifier.height(12.dp))
                        mostPlayed.take(5).forEachIndexed { index, stat ->
                            Text(
                                text = "${index + 1}. ${stat.title} · ${stat.playCount}×",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }

                    AccountPage.STORAGE -> {
                        InfoLine("Descargas", "${downloads.size} archivos")
                        InfoLine("Peso descargas", formatBytes(downloads.sumOf { it.sizeBytes }))
                        InfoLine("Caché temporal", formatBytes(cacheBytes))
                        InfoLine("Biblioteca", "${formatBytes(audios.sumOf { it.size })} en audio")
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val freed = AccountCenterActions.clearCache(context)
                                cacheBytes = AccountCenterActions.cacheSizeBytes(context)
                                message = "Caché liberada: ${formatBytes(freed)}"
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Limpiar caché") }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenDownloads,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Ver descargas") }
                    }

                    AccountPage.MAIN -> Unit
                }
                message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AccountRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1024 -> "%.2f GB".format(mb / 1024.0)
        mb >= 1 -> "%.1f MB".format(mb)
        else -> "%.0f KB".format(kb)
    }
}
