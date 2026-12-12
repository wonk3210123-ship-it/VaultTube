package com.mohamedaminelouati.oplayer.ui.feature.onboarding

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.AppTheme
import com.mohamedaminelouati.oplayer.data.ThemePreferences
import com.mohamedaminelouati.oplayer.data.UserProfile
import com.mohamedaminelouati.oplayer.ui.common.SeekBarStyle
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkin
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinActions
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinBody
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinSelector
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinState
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.accentColor
import kotlinx.coroutines.launch

private val allGenres = listOf(
    "Pop", "Rock", "Urbano", "Electrónica", "Indie", "Rap", "Jazz",
    "Clásica", "Metal", "R&B", "Reguetón", "Folclore", "Salsa", "Cumbia",
)

private val suggestedArtists = listOf(
    "Bad Bunny", "Taylor Swift", "Feid", "Karol G", "Coldplay",
    "Dua Lipa", "Imagine Dragons", "Shakira", "The Weeknd", "Peso Pluma",
)

private val allInterests = listOf(
    "Videojuegos", "Cocina", "Deportes", "Noticias", "Ciencia", "Tecnología",
    "Humor", "Documentales", "Música", "Cine", "Autos", "Viajes", "Anime", "Fitness",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initial: UserProfile,
    onDone: (UserProfile) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initial.name) }
    var mascot by remember { mutableIntStateOf(initial.mascot) }
    var photoUri by remember { mutableStateOf(initial.photoUri) }
    var genres by remember { mutableStateOf(initial.genres) }
    var artists by remember { mutableStateOf(initial.artists) }
    var interests by remember { mutableStateOf(initial.interests) }
    var artistInput by remember { mutableStateOf("") }
    var appTheme by remember { mutableStateOf(AppTheme.SYSTEM) }
    var artworkShape by remember { mutableStateOf("rounded") }
    var controlsStyle by remember { mutableStateOf("classic") }
    var playerSkin by remember { mutableStateOf(PlayerSkin.DEFAULT) }
    var seekBarStyle by remember { mutableStateOf(SeekBarStyle.LINE.key) }

    val context = LocalContext.current
    val prefs = remember { ThemePreferences(context) }
    val scope = rememberCoroutineScope()

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    fun finish() {
        onDone(
            UserProfile(
                name = name.trim(),
                mascot = mascot,
                photoUri = photoUri,
                genres = genres,
                artists = artists,
                interests = interests,
                onboardingDone = true,
            ),
        )
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "VaultTube",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onSkip) { Text("Omitir") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(10) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (index <= step) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (step) {
                        0 -> {
                            Text("¿Cómo te llamas?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Elige una mascota y, si quieres, una foto tuya.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Tu nombre") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                            if (photoUri != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = photoUri,
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(50)),
                                    )
                                    TextButton(onClick = { photoUri = null }) { Text("Quitar foto") }
                                }
                            } else {
                                TextButton(
                                    onClick = {
                                        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                ) { Text("Usar una foto de la galería") }
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(5),
                                modifier = Modifier.fillMaxWidth().height(220.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(mascotStyles) { index, style ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = if (mascot == index) 2.dp else 0.dp,
                                                color = if (mascot == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { mascot = index }
                                            .padding(4.dp),
                                    ) {
                                        MascotAvatar(index = index, size = 44)
                                        Text(
                                            style.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            Text("¿Qué música te gusta?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Con esto afinamos las recomendaciones de YouTube Music.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                allGenres.forEach { genre ->
                                    FilterChip(
                                        selected = genre in genres,
                                        onClick = {
                                            genres = if (genre in genres) genres - genre else genres + genre
                                        },
                                        label = { Text(genre) },
                                    )
                                }
                            }
                        }
                        2 -> {
                            Text("Tus artistas favoritos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Elige algunos o escribe los que quieras.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (suggestedArtists + artists).distinct().forEach { artist ->
                                    FilterChip(
                                        selected = artist in artists,
                                        onClick = {
                                            artists = if (artist in artists) artists - artist else artists + artist
                                        },
                                        label = { Text(artist) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = artistInput,
                                    onValueChange = { artistInput = it },
                                    label = { Text("Otro artista") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        val value = artistInput.trim()
                                        if (value.isNotEmpty()) {
                                            artists = artists + value
                                            artistInput = ""
                                        }
                                    },
                                ) { Text("Añadir") }
                            }
                        }
                        3 -> {
                            Text("¿Qué ves en YouTube?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Elegimos vídeos y canales parecidos a tus intereses.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                allInterests.forEach { interest ->
                                    FilterChip(
                                        selected = interest in interests,
                                        onClick = {
                                            interests = if (interest in interests) interests - interest else interests + interest
                                        },
                                        label = { Text(interest) },
                                    )
                                }
                            }
                        }
                        4 -> {
                            Text("Elige el tema", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Puedes cambiarlo después en Ajustes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            ChoiceChips(
                                options = listOf(
                                    AppTheme.SYSTEM.name to "Sistema",
                                    AppTheme.LIGHT.name to "Claro",
                                    AppTheme.DARK.name to "Oscuro",
                                ),
                                selected = appTheme.name,
                                onSelect = { key ->
                                    appTheme = AppTheme.valueOf(key)
                                    scope.launch { prefs.saveTheme(appTheme) }
                                },
                            )
                            Spacer(Modifier.height(16.dp))
                            com.mohamedaminelouati.oplayer.ui.theme.ThemePreviewCard()
                        }
                        5 -> {
                            Text("Forma de la carátula", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Así se verán las portadas en el reproductor y en la biblioteca.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            ChoiceChips(
                                options = listOf(
                                    "rounded" to "Redondeada",
                                    "square" to "Cuadrada",
                                    "circle" to "Circular",
                                    "vinyl" to "Vinilo",
                                ),
                                selected = artworkShape,
                                onSelect = { shape ->
                                    artworkShape = shape
                                    scope.launch { prefs.saveArtworkShape(shape) }
                                },
                            )
                        }
                        6 -> {
                            Text("Estilo de los controles", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Clásico deja más aire; compacto muestra todo más junto.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            ChoiceChips(
                                options = listOf(
                                    "classic" to "Clásico",
                                    "compact" to "Compacto",
                                ),
                                selected = controlsStyle,
                                onSelect = { style ->
                                    controlsStyle = style
                                    scope.launch { prefs.saveControlsStyle(style) }
                                },
                            )
                        }
                        7 -> {
                            Text("Estilo del reproductor", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Elige la piel del reproductor. Abajo la ves en vivo antes de continuar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                            )
                            PlayerSkinSelector(
                                selected = playerSkin,
                                onSelect = { choice ->
                                    playerSkin = choice
                                    scope.launch { prefs.savePlayerSkin(choice.key) }
                                },
                                horizontal = false,
                            )
                            Spacer(Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                            ) {
                                PlayerSkinBody(
                                    skin = playerSkin,
                                    state = PlayerSkinState(
                                        title = "Nota de voz",
                                        subtitle = "Spatial Audio",
                                        badge = "24-bit FLAC",
                                        isPlaying = true,
                                        positionMs = 3_000L,
                                        durationMs = 56_000L,
                                        isFavorite = true,
                                        showFavorite = true,
                                        accent = playerSkin.accentColor,
                                    ),
                                    actions = PlayerSkinActions(
                                        onPlayPause = {},
                                        onPrevious = {},
                                        onNext = {},
                                        onSeek = {},
                                        onToggleShuffle = {},
                                        onCycleRepeat = {},
                                        onOpenQueue = {},
                                    ),
                                )
                            }
                        }
                        8 -> {
                            Text("Barra de progreso", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Elige el estilo de la barra del reproductor.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                            )
                            ChoiceChips(
                                options = listOf(
                                    SeekBarStyle.LINE.key to "Línea",
                                    SeekBarStyle.DOTS.key to "Puntos",
                                    SeekBarStyle.WAVE.key to "Onda",
                                ),
                                selected = seekBarStyle,
                                onSelect = { style ->
                                    seekBarStyle = style
                                    scope.launch { prefs.saveSeekBarStyle(style) }
                                },
                            )
                        }
                        else -> {
                            Text("Todo listo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Así queda tu perfil. Podrás cambiarlo cuando quieras desde Mi música.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (photoUri != null) {
                                    AsyncImage(
                                        model = photoUri,
                                        contentDescription = null,
                                        modifier = Modifier.size(84.dp).clip(RoundedCornerShape(50)),
                                    )
                                } else {
                                    MascotAvatar(index = mascot, size = 84)
                                }
                                Column(modifier = Modifier.padding(start = 16.dp)) {
                                    Text(name.ifBlank { "Tu perfil" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(mascotStyles[mascot].name, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            Text("Géneros: ${genres.joinToString(", ").ifBlank { "sin elegir" }}")
                            Text("Artistas: ${artists.joinToString(", ").ifBlank { "sin elegir" }}")
                            Text("Intereses: ${interests.joinToString(", ").ifBlank { "sin elegir" }}")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (step > 0) {
                        TextButton(onClick = { step-- }) { Text("Atrás") }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (step < 9) step++ else finish()
                        },
                    ) {
                        Text(if (step < 9) "Siguiente" else "Empezar")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceChips(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (key, label) ->
            FilterChip(
                selected = selected == key,
                onClick = { onSelect(key) },
                label = { Text(label) },
            )
        }
    }
}
