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

    /**
     * `FEshorts` está retirado (HTTP 400), así que este test fija la ruta que sí
     * funciona: búsqueda con filtro de Shorts. Si YouTube la cambia otra vez,
     * falla aquí y no en la cara del usuario.
     */
    @Test
    fun `el feed de Shorts devuelve shorts con id y token`() {
        val page = InnerTubeClient.browseShortsPage(null, 0)
        assertTrue("browseShortsPage devolvió ${page.items.size}", page.items.isNotEmpty())
        assertTrue(
            "todos deben tener videoId",
            page.items.all { it.videoId.isNotBlank() },
        )
        assertTrue("debería traer token de continuación", page.continuation != null)
    }

    @Test
    fun `los Shorts paginan sin devolver todo repetido`() {
        val first = InnerTubeClient.browseShortsPage(null, 0)
        val token = first.continuation
        assertTrue("sin token no hay paginación", token != null)
        val second = InnerTubeClient.browseShortsPage(token, 0)
        val firstIds = first.items.map { it.videoId }.toSet()
        val fresh = second.items.count { it.videoId !in firstIds }
        assertTrue("la página 2 trajo ${second.items.size} items, ${fresh} nuevos", second.items.isNotEmpty())
        assertTrue("la página 2 no aportó nada nuevo", fresh > 0)
    }

    /** El inicio sin cuenta no puede quedarse en silencio con cero resultados. */
    @Test
    fun `una busqueda sin consulta falla con un error util`() {
        val error = runCatching { InnerTubeClient.searchVideosPage(null, null) }.exceptionOrNull()
        assertTrue("debería lanzar InnerTubeException, lanzó $error", error is InnerTubeException)
    }

    @Test
    fun `el inicio paginable devuelve items y token`() {
        val page = InnerTubeClient.searchVideosPage("tendencias", null)
        assertTrue("searchVideosPage devolvió ${page.items.size}", page.items.isNotEmpty())
        assertTrue("sin token no hay scroll infinito", page.continuation != null)
    }
}
