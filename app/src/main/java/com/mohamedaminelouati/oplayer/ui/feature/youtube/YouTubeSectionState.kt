package com.mohamedaminelouati.oplayer.ui.feature.youtube

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeItem
import com.mohamedaminelouati.oplayer.data.youtube.YouTubeShelf

/**
 * Estado de una pestaña de YouTube. Vive en `MainScreen`, así que la búsqueda,
 * el inicio y los resultados se conservan al cambiar de sección.
 */
class YouTubeSectionState {
    companion object {
        const val SHORTS_TAB = 1
    }

    var query by mutableStateOf("")
    var items by mutableStateOf<List<YouTubeItem>>(emptyList())
    var shelves by mutableStateOf<List<YouTubeShelf>>(emptyList())
    var isLoading by mutableStateOf(false)
    var isSearching by mutableStateOf(false)
    var isLoadingMore by mutableStateOf(false)
    var continuation by mutableStateOf<String?>(null)
    var homeContinuation by mutableStateOf<String?>(null)
    var shorts by mutableStateOf<List<YouTubeItem>>(emptyList())
    var shortsContinuation by mutableStateOf<String?>(null)
    var shortsError by mutableStateOf<String?>(null)
    var searchQuery by mutableStateOf("")
    var searchError by mutableStateOf<String?>(null)
    var resolvingId by mutableStateOf<String?>(null)
    var message by mutableStateOf<String?>(null)
    var selectedTab by mutableStateOf(0)
    var searchExpanded by mutableStateOf(false)
    var homeLoaded by mutableStateOf(false)
    /** Bloque C: el feed ya no tiene mas paginas. */
    var homeExhausted by mutableStateOf(false)
    /** F1-A: error de la siguiente pagina del feed (se reintenta desde el pie). */
    var homeLoadMoreError by mutableStateOf<String?>(null)
    var lastUpdatesCheck by mutableStateOf(0L)

    /**
     * Solo se usa en YouTube Music. La seccion musical no comparte el concepto
     * de suscripciones de YouTube: aqui solo se siguen artistas.
     */
    var followedArtists by mutableStateOf<List<YouTubeItem>>(emptyList())
    var artistsLoaded by mutableStateOf(false)

    /** Artista abierto en el momento, para poder seguirlo desde su ficha. */
    var lastOpenedArtist by mutableStateOf<YouTubeItem?>(null)

    fun toggleFollowedArtist(artist: YouTubeItem) {
        followedArtists = if (followedArtists.any { it.stableKey == artist.stableKey }) {
            followedArtists.filterNot { it.stableKey == artist.stableKey }
        } else {
            followedArtists + artist
        }
    }

    fun isFollowing(artist: YouTubeItem): Boolean =
        followedArtists.any { it.stableKey == artist.stableKey }
}
