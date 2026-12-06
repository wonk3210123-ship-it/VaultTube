package com.mohamedaminelouati.oplayer.ui.theme

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extrae dos colores dominantes de la carátula para teñir el reproductor.
 * Se cachea por URI en memoria para no decodificar la imagen en cada frame.
 */
object ArtworkColors {
    private val cache = android.util.LruCache<String, Pair<Color, Color>>(24)

    fun from(uri: String?): Pair<Color, Color>? {
        if (uri.isNullOrBlank()) return null
        return cache.get(uri)
    }

    suspend fun load(context: Context, uri: String?): Pair<Color, Color>? {
        if (uri.isNullOrBlank()) return null
        cache.get(uri)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(Uri.parse(uri))
                    .allowHardware(false)
                    .build()
                val result = context.imageLoader.execute(request)
                if (result !is SuccessResult) return@runCatching null
                val bitmap = result.drawable.toBitmap()
                val palette = Palette.from(bitmap)
                    .maximumColorCount(16)
                    .generate()
                val primary = palette.getVibrantColor(0).takeIf { it != 0 }
                    ?: palette.getDominantColor(0)
                val secondary = palette.getMutedColor(0).takeIf { it != 0 }
                    ?: palette.getDarkMutedColor(0)
                if (primary == 0) return@runCatching null
                val pair = Color(primary) to Color(if (secondary != 0) secondary else primary)
                cache.put(uri, pair)
                pair
            }.getOrNull()
        }
    }

    @Composable
    fun rememberArtworkColors(uri: String?): Pair<Color, Color>? {
        val context = LocalContext.current
        var colors by remember(uri) { mutableStateOf(from(uri)) }
        LaunchedEffect(uri) {
            if (colors == null) colors = load(context, uri)
        }
        return colors
    }
}
