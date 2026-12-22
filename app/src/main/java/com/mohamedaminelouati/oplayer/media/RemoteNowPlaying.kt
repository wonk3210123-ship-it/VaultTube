package com.mohamedaminelouati.oplayer.media

/**
 * Cola remota que está sonando: permite al reproductor de YouTube mostrar el
 * título del elemento actual de la cola y al mini reproductor volver al
 * reproductor compartido con el videoId correcto.
 */
object RemoteNowPlaying {

    @Volatile
    var items: List<RemoteItem> = emptyList()
        private set

    fun set(queue: List<RemoteItem>) {
        items = queue
    }

    fun itemAt(index: Int): RemoteItem? = items.getOrNull(index)

    fun clear() {
        items = emptyList()
    }
}
