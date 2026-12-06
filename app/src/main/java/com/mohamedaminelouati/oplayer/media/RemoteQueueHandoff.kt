package com.mohamedaminelouati.oplayer.media

/**
 * Traspaso en memoria de la cola remota entre la pantalla de YouTube y el
 * reproductor. Evita serializar URLs firmadas largas dentro de la ruta de
 * navegación (que se hincharía a decenas de KB).
 *
 * Se escribe justo antes de navegar y se consume una sola vez.
 */
object RemoteQueueHandoff {

    @Volatile
    private var items: List<RemoteItem>? = null

    @Volatile
    private var startIndex: Int = 0

    fun put(queue: List<RemoteItem>, start: Int) {
        items = queue
        startIndex = start
    }

    /** Devuelve la cola y la limpia para que no se reutilice por error. */
    fun take(): Pair<List<RemoteItem>, Int>? {
        val current = items
        val index = startIndex
        items = null
        startIndex = 0
        return current?.takeIf { it.isNotEmpty() }?.let { it to index }
    }
}
