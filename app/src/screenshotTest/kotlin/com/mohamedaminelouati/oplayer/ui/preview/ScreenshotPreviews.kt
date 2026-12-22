package com.mohamedaminelouati.oplayer.ui.preview

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.mohamedaminelouati.oplayer.data.AppTheme
import com.mohamedaminelouati.oplayer.data.AudioModel
import com.mohamedaminelouati.oplayer.ui.feature.library.components.AudioListItem
import com.mohamedaminelouati.oplayer.ui.theme.OMediaPlayerTheme

private val sampleAudio = AudioModel(
    id = 1L,
    albumId = 10L,
    uri = Uri.parse("content://media/external/audio/media/1"),
    name = "Blinding Lights",
    artist = "The Weeknd",
    album = "After Hours",
    duration = 200_040L,
    size = 7_850_240L,
    path = "/storage/emulated/0/Music/VaultTube/Blinding Lights.mp3",
)

@PreviewTest
@Preview(name = "Captura · Audios", widthDp = 412, heightDp = 260, showBackground = true)
@Composable
fun ScreenshotAudiosPreview() {
    OMediaPlayerTheme(appTheme = AppTheme.DARK, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AudioListItem(
                    audio = sampleAudio,
                    isFavorite = true,
                    isDownloaded = true,
                    isPlaying = true,
                    onClick = {},
                    onDeleteClick = {},
                    onPlaylistClick = {},
                )
            }
        }
    }
}
