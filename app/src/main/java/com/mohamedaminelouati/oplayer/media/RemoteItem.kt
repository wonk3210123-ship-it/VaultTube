package com.mohamedaminelouati.oplayer.media

/** Entrada de una cola remota ya resuelta (YouTube / YouTube Music). */
data class RemoteItem(
    val url: String,
    val title: String,
    val artist: String? = null,
    val artworkUrl: String? = null,
    val mediaId: String? = null,
)
