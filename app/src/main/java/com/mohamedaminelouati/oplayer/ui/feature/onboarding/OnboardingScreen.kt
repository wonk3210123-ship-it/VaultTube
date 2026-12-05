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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.mohamedaminelouati.oplayer.data.UserProfile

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
                    repeat(5) { index ->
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
                            if (step < 4) step++ else finish()
                        },
                    ) {
                        Text(if (step < 4) "Siguiente" else "Empezar")
                    }
                }
            }
        }
    }
}
