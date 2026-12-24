package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mohamedaminelouati.oplayer.data.lyrics.LyricRole
import com.mohamedaminelouati.oplayer.data.lyrics.Lyrics
import com.mohamedaminelouati.oplayer.ui.theme.spotirip.SpotyRipTokens

/**
 * Resuelve la fuente configurada de las letras. Si la familia no existe o falla
 * al cargarse se usa la fuente por defecto, sin lanzar ninguna excepcion.
 */
fun resolveLyricsFontFamily(family: String): FontFamily {
    val name = family.trim()
    if (name.isEmpty()) return com.mohamedaminelouati.oplayer.ui.theme.Figtree
    return runCatching {
        when (name.lowercase()) {
            "serif" -> FontFamily.Serif
            "monospace" -> FontFamily.Monospace
            "cursive" -> FontFamily.Cursive
            "sans" -> FontFamily.SansSerif
            "default" -> com.mohamedaminelouati.oplayer.ui.theme.Figtree
            else -> {
                val typeface = android.graphics.Typeface.create(name, android.graphics.Typeface.NORMAL)
                if (typeface == null || typeface == android.graphics.Typeface.DEFAULT) {
                    com.mohamedaminelouati.oplayer.ui.theme.Figtree
                } else {
                    FontFamily(typeface)
                }
            }
        }
    }.getOrDefault(com.mohamedaminelouati.oplayer.ui.theme.Figtree)
}

/**
 * Letras a pantalla completa: resalta la linea actual y hace scroll automatico
 * cuando las letras son sincronizadas.
 */
@Composable
fun LyricsDialog(
    lyrics: Lyrics?,
    currentPositionMs: Long,
    loading: Boolean,
    onDismiss: () -> Unit,
    onSaveLocal: (() -> Unit)? = null,
    respectPerformer: Boolean = false,
    fontFamily: FontFamily = com.mohamedaminelouati.oplayer.ui.theme.Figtree,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Velo casi opaco de la paleta: la portada y los metadatos del
                // reproductor no deben transparentarse tras la letra.
                .background(SpotyRipTokens.Ink.copy(alpha = 0.97f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Letras",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            TextButton(onClick = onDismiss) { Text("Cerrar") }

            when {
                loading -> Text("Buscando letras…", color = Color.White.copy(alpha = 0.7f))
                lyrics == null -> Text(
                    "No se encontraron letras para esta canción.\nPuedes guardar un archivo .lrc junto al audio.",
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
                else -> {
                    val synced = lyrics.synced && lyrics.lines.any { it.timeMs >= 0 }
                    val activeIndex = remember(lyrics, currentPositionMs, synced) {
                        if (!synced) -1 else lyrics.lines.indexOfLast { it.timeMs <= currentPositionMs }
                    }
                    val state = rememberLazyListState()
                    LaunchedEffect(activeIndex) {
                        if (activeIndex >= 0) {
                            runCatching { state.animateScrollToItem((activeIndex - 2).coerceAtLeast(0)) }
                        }
                    }
                    LazyColumn(
                        state = state,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 40.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(lyrics.lines) { index, line ->
                            val alignment = if (respectPerformer) {
                                when (line.role) {
                                    LyricRole.CHORUS -> TextAlign.End
                                    LyricRole.SECONDARY -> TextAlign.Start
                                    else -> TextAlign.Center
                                }
                            } else {
                                TextAlign.Center
                            }
                            Text(
                                text = line.text,
                                color = if (index == activeIndex) Color.White else Color.White.copy(alpha = 0.55f),
                                fontWeight = if (index == activeIndex) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = fontFamily),
                                textAlign = alignment,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
