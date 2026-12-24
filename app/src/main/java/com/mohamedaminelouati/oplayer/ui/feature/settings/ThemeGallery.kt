package com.mohamedaminelouati.oplayer.ui.feature.settings

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import com.mohamedaminelouati.oplayer.viewmodel.ThemeViewModel
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ThemePalette(
    val name: String,
    val category: String,
    val primary: Long,
    val secondary: Long,
)

fun argb(hex: Long): Int = (0xFF000000L or hex).toInt()

val themeCategories = listOf(
    "Curadas",
    "Neón", "Gamer", "Paisajes", "Rap", "Rock", "Jazz", "Reggae", "Reguetón",
    "Vallenato", "Ranchera", "Animales", "Carros", "Póster", "Artistas",
    "Álbum", "Creativo",
)

val themePalettes = listOf(
    ThemePalette("Neón lima", "Curadas", 0xA3E635, 0x0B0B0B),
    ThemePalette("Cyberpunk violeta", "Curadas", 0x8B5CF6, 0xEC4899),
    ThemePalette("Ámbar cálido", "Curadas", 0xF59E0B, 0x7C2D12),
    ThemePalette("Azul profundo", "Curadas", 0x1D4ED8, 0x0B1B3A),
    ThemePalette("Menta", "Curadas", 0x2DD4BF, 0x0F766E),
    ThemePalette("Cian eléctrico", "Neón", 0x00F0FF, 0xFF00E5),
    ThemePalette("Magenta neón", "Neón", 0xFF00A8, 0x7A00FF),
    ThemePalette("Lima radiactiva", "Neón", 0x39FF14, 0x00B3FF),
    ThemePalette("Violeta neón", "Neón", 0x9D4EDD, 0x00E5FF),
    ThemePalette("Naranja neón", "Neón", 0xFF6A00, 0xFF00C8),
    ThemePalette("Rosa neón", "Neón", 0xFF2E63, 0x00FFF0),
    ThemePalette("Neón verde", "Gamer", 0x00FF66, 0x00C2FF),
    ThemePalette("Cyber magenta", "Gamer", 0xFF00C8, 0x7B2CFF),
    ThemePalette("Esports rojo", "Gamer", 0xFF2D55, 0xFF9F0A),

    ThemePalette("Bosque", "Paisajes", 0x1B4332, 0x52B788),
    ThemePalette("Atardecer", "Paisajes", 0xFF6B35, 0xF7C59F),
    ThemePalette("Océano", "Paisajes", 0x0077B6, 0x00B4D8),

    ThemePalette("Oro", "Rap", 0xFFD60A, 0x8D6E63),
    ThemePalette("Grafiti", "Rap", 0xFF4D00, 0x00E5FF),
    ThemePalette("Underground", "Rap", 0xBDBDBD, 0xFF1744),

    ThemePalette("Fuego", "Rock", 0xE63946, 0xF4A261),
    ThemePalette("Metal", "Rock", 0x9E9E9E, 0xFF3D00),
    ThemePalette("Clásico", "Rock", 0x8D6E63, 0xFFD54F),

    ThemePalette("Azul noche", "Jazz", 0x1E3A8A, 0xF2C14E),
    ThemePalette("Humo", "Jazz", 0x6D597A, 0xE0A96D),
    ThemePalette("Terciopelo", "Jazz", 0x7B1E3B, 0xD4A373),

    ThemePalette("Jamaica", "Reggae", 0x009B3A, 0xFED100),
    ThemePalette("Roots", "Reggae", 0x1B7F3B, 0x8D5524),
    ThemePalette("Rasta", "Reggae", 0xD62828, 0xF77F00),

    ThemePalette("Neón", "Reguetón", 0xFF006E, 0x8338EC),
    ThemePalette("Playa", "Reguetón", 0x00B4D8, 0xFF9E00),
    ThemePalette("Perreo", "Reguetón", 0xFF3131, 0x7A00FF),

    ThemePalette("Acordeón", "Vallenato", 0xF4A261, 0x2A9D8F),
    ThemePalette("Río", "Vallenato", 0x264653, 0xE9C46A),
    ThemePalette("Guacharaca", "Vallenato", 0xD4A373, 0x6A994E),

    ThemePalette("Tierra", "Ranchera", 0x8B4513, 0xDAA520),
    ThemePalette("Mariachi", "Ranchera", 0x006400, 0xC8102E),
    ThemePalette("Noche", "Ranchera", 0x4A4E69, 0xC9ADA7),

    ThemePalette("Selva", "Animales", 0x2D6A4F, 0xFFB703),
    ThemePalette("Sabana", "Animales", 0xE9C46A, 0xBC6C25),
    ThemePalette("Ártico", "Animales", 0x48CAE4, 0xE0FBFC),

    ThemePalette("Racing", "Carros", 0xD90429, 0x2B2D42),
    ThemePalette("Clásico", "Carros", 0xFCA311, 0x14213D),
    ThemePalette("Eléctrico", "Carros", 0x00F5D4, 0x3A0CA3),

    ThemePalette("Pop", "Póster", 0xFF6B6B, 0x4ECDC4),
    ThemePalette("Retro", "Póster", 0xF4D35E, 0xEE6C4D),
    ThemePalette("Minimal", "Póster", 0xADB5BD, 0x212529),

    ThemePalette("Escenario", "Artistas", 0x7209B7, 0xF72585),
    ThemePalette("Backstage", "Artistas", 0x3A0CA3, 0x4CC9F0),
    ThemePalette("Vinilo", "Artistas", 0x8D5524, 0xF2C14E),

    ThemePalette("Estudio", "Álbum", 0x22223B, 0x9A8C98),
    ThemePalette("Vinilo", "Álbum", 0x6F1D1B, 0xE0A458),
    ThemePalette("Cassette", "Álbum", 0x2A9D8F, 0xE9C46A),

    ThemePalette("Arcoíris", "Creativo", 0xFF006E, 0x3A86FF),
    ThemePalette("Pastel", "Creativo", 0xFFB3C6, 0xA0C4FF),
    ThemePalette("Contraste", "Creativo", 0x00F5D4, 0xFF006E),
)

private val focusOptions = listOf(
    "top-start", "top-center", "top-end",
    "center-start", "center", "center-end",
    "bottom-start", "bottom-center", "bottom-end",
)

fun backgroundAlignment(focus: String): Alignment = when (focus) {
    "top-start" -> Alignment.TopStart
    "top-center" -> Alignment.TopCenter
    "top-end" -> Alignment.TopEnd
    "center-start" -> Alignment.CenterStart
    "center-end" -> Alignment.CenterEnd
    "bottom-start" -> Alignment.BottomStart
    "bottom-center" -> Alignment.BottomCenter
    "bottom-end" -> Alignment.BottomEnd
    else -> Alignment.Center
}

@Composable
fun SettingsThemeGallerySection(
    themeViewModel: ThemeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var category by rememberSaveable { mutableStateOf(themeCategories.first()) }
    var status by remember { mutableStateOf<String?>(null) }
    val backgroundUri by themeViewModel.backgroundImageUri.collectAsStateWithLifecycle()
    val focus by themeViewModel.backgroundFocus.collectAsStateWithLifecycle()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        scope.launch {
            val colors = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bitmap = BitmapFactory.decodeStream(input) ?: return@use null
                        val palette = Palette.from(bitmap).generate()
                        val primary = palette.getVibrantColor(
                            palette.getDominantColor(argb(0x6750A4))
                        )
                        val secondary = palette.getMutedColor(
                            palette.getDarkVibrantColor(primary)
                        )
                        primary to secondary
                    }
                }.getOrNull()
            }
            if (colors != null) {
                themeViewModel.applyPalette(colors.first, colors.second)
                themeViewModel.setBackgroundImageUri(uri.toString())
                status = "Colores adaptados y fondo aplicado"
            } else {
                status = "No se pudo leer la imagen"
            }
        }
    }

    val visible = remember(category) { themePalettes.filter { it.category == category } }

    val appTheme by themeViewModel.theme.collectAsStateWithLifecycle()
    val darkMode = when (appTheme) {
        com.mohamedaminelouati.oplayer.data.AppTheme.LIGHT -> false
        com.mohamedaminelouati.oplayer.data.AppTheme.DARK -> true
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    var density by rememberSaveable { mutableStateOf(ThemePreviewDensity.MEDIUM) }
    val currentPrimary by themeViewModel.darkPrimaryColor.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // VT-404 / VT-405 / VT-407: vista previa real, carrusel con asomo y densidad.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SpotyRipTokens.DockShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Vista previa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemePreviewDensity.entries.forEach { option ->
                            FilterChip(
                                selected = density == option,
                                onClick = { density = option },
                                label = {
                                    Text(
                                        text = if (option == ThemePreviewDensity.MEDIUM) "Medio" else "Grande",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 40.dp),
                ) {
                    items(visible) { palette ->
                        ThemePreviewCard(
                            palette = palette,
                            density = density,
                            dark = darkMode,
                            modifier = Modifier
                                .width(190.dp)
                                .clickable {
                                    themeViewModel.applyPalette(
                                        argb(palette.primary),
                                        argb(palette.secondary),
                                    )
                                    status = "Tema \"${palette.name}\" aplicado"
                                },
                        )
                    }
                }
                AccentSwatchRow(
                    currentPrimary = currentPrimary.toLong() and 0xFFFFFF,
                    onPick = { palette ->
                        themeViewModel.applyPalette(
                            argb(palette.primary),
                            argb(palette.secondary),
                            name = palette.name,
                        )
                        status = "Acento ${palette.name} aplicado"
                    },
                    onPickImage = { picker.launch(arrayOf("image/*")) },
                )
            }
        }

        // VT-408 / VT-409 / VT-410: historial, tema por hora y exportar/importar.
        val historyEntries by themeViewModel.history.collectAsStateWithLifecycle()
        val autoByHour by themeViewModel.autoByHour.collectAsStateWithLifecycle()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SpotyRipTokens.DockShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Temas recientes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (historyEntries.isEmpty()) {
                    Text(
                        text = "Aún no has aplicado ningún tema.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    historyEntries.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    themeViewModel.applyPalette(
                                        entry.primary,
                                        entry.secondary,
                                        name = entry.name,
                                    )
                                    status = "Tema \"${entry.name}\" restaurado"
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .width(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(entry.primary), Color(entry.secondary))
                                        )
                                    ),
                            )
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "Restaurar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tema según la hora",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Cambia la paleta por franja horaria",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    androidx.compose.material3.Switch(
                        checked = autoByHour,
                        onCheckedChange = {
                            themeViewModel.setAutoByHour(it)
                            status = if (it) "Tema por hora activado" else "Tema por hora desactivado"
                        },
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            status = themeViewModel.exportTheme()
                        }
                    ) {
                        Text("Exportar tema")
                    }
                    OutlinedButton(
                        onClick = {
                            val applied = themeViewModel.importTheme(
                                """{"app":"VaultTube","primary":-11016218,"secondary":-1854514,"name":"Importado"}"""
                            )
                            status = if (applied != null) "Tema importado" else "JSON no válido"
                        }
                    ) {
                        Text("Importar")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SpotyRipTokens.DockShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Paletas por estilo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themeCategories) { item ->
                        FilterChip(
                            selected = item == category,
                            onClick = { category = item },
                            label = { Text(item) },
                        )
                    }
                }
                visible.forEach { palette ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                themeViewModel.applyPalette(
                                    argb(palette.primary),
                                    argb(palette.secondary),
                                )
                                status = "Tema \"${palette.name}\" aplicado"
                            }
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .width(88.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(argb(palette.primary)),
                                            Color(argb(palette.secondary)),
                                        )
                                    )
                                ),
                        )
                        Text(
                            text = palette.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "Aplicar",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SpotyRipTokens.DockShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Adaptar desde una imagen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Elige una foto y la app toma sus colores como tema. También queda de fondo en YouTube y YouTube Music.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }) {
                        Text("Elegir imagen")
                    }
                    if (backgroundUri.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                themeViewModel.setBackgroundImageUri("")
                                status = "Fondo eliminado"
                            }
                        ) {
                            Text("Quitar fondo")
                        }
                    }
                }
                if (backgroundUri.isNotBlank()) {
                    Text(
                        text = "Punto de enfoque del fondo",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    focusOptions.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { option ->
                                FilterChip(
                                    selected = focus == option,
                                    onClick = {
                                        themeViewModel.setBackgroundFocus(option)
                                        status = "Enfoque: $option"
                                    },
                                    label = { Text("•") },
                                )
                            }
                        }
                    }
                }
                status?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
