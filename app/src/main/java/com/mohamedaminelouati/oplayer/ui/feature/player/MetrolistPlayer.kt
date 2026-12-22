package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerAudioHeader
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkin
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinActions
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinBody
import com.mohamedaminelouati.oplayer.ui.feature.player.skin.PlayerSkinState
import com.mohamedaminelouati.oplayer.ui.navigation.AppSection
import com.mohamedaminelouati.oplayer.ui.navigation.SectionBarItem
import com.mohamedaminelouati.oplayer.ui.navigation.SectionBottomBar

/**
 * A3 (SOL-044): reproductor compartido estilo Metrolist.
 *
 * Un solo reproductor para musica (audio local) y videos (YouTube): cabecera con la
 * pildora Cancion | Video y el boton TV, portada/portada-video, titulo, Compartir, Me
 * gusta, barra unificada con estilo y buffer, transporte Anterior · Pausar ancho ·
 * Siguiente y la fila inferior de la piel.
 *
 * Lo unico distinto entre los dos es [section], el apartado de la barra inferior que
 * queda resaltado: `AppSection.PLAYER` en musica y `AppSection.YOUTUBE` en videos.
 */
@Composable
fun MetrolistPlayer(
    skin: PlayerSkin,
    state: PlayerSkinState,
    actions: PlayerSkinActions,
    section: AppSection,
    onSectionSelected: (AppSection) -> Unit,
    modifier: Modifier = Modifier,
    videoContent: @Composable (Modifier) -> Unit = {},
    header: @Composable () -> Unit = {
        PlayerAudioHeader(state = state, actions = actions, accent = state.accent)
    },
    showSectionBar: Boolean = true,
) {
    Column(modifier = modifier.fillMaxSize()) {
        PlayerSkinBody(
            skin = skin,
            state = state,
            actions = actions,
            modifier = Modifier.weight(1f),
            videoContent = videoContent,
            topContent = header,
        )
        if (showSectionBar) {
            SectionBottomBar(
                section = section,
                items = metrolistSectionItems,
                selectedIndex = AppSection.indexOf(section),
                onItemSelected = { index -> onSectionSelected(AppSection.fromIndex(index)) },
                onLongPress = {},
            )
        }
    }
}

/** Las cuatro secciones de la barra inferior, en el orden del pager. */
val metrolistSectionItems: List<SectionBarItem> = listOf(
    SectionBarItem(AppSection.PLAYER.label, Icons.Default.PlayArrow),
    SectionBarItem(AppSection.YOUTUBE.label, Icons.Default.SmartDisplay),
    SectionBarItem(AppSection.YOUTUBE_MUSIC.label, Icons.Default.MusicNote),
    SectionBarItem(AppSection.MY_MUSIC.label, Icons.Default.Person),
)
