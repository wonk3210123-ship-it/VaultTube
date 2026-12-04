package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba en vivo del motor. Requiere red; igual que el smoke test de NewPipe.
 * Verifica que el respaldo del inicio y los estantes de música devuelven datos.
 */
class InnerTubeLiveTest {

    @Test
    fun `la busqueda de respaldo devuelve videos`() {
        val items = InnerTubeClient.searchVideos("tendencias")
        assertTrue("searchVideos devolvió ${items.size}", items.isNotEmpty())
        assertTrue(items.any { it.isPlayable })
    }

    @Test
    fun `la busqueda de musica devuelve resultados`() {
        val items = InnerTubeClient.searchMusic("música")
        assertTrue("searchMusic devolvió ${items.size}", items.isNotEmpty())
    }

    @Test
    fun `el home de YouTube Music trae albumes o artistas`() {
        val shelves = InnerTubeClient.browseMusicShelves()
        val items = shelves.flatMap { it.items }
        assertTrue("shelves=${shelves.size} items=${items.size}", items.isNotEmpty())
        assertTrue(
            "kinds=${items.map { it.kind }.distinct()}",
            items.any { it.kind == YouTubeKind.ALBUM } || items.any { it.kind == YouTubeKind.ARTIST },
        )
    }
}
