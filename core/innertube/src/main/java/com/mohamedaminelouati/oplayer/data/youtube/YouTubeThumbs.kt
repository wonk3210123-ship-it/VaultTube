package com.mohamedaminelouati.oplayer.data.youtube

/**
 * F1-F (US-20): pide la miniatura al tamaño real del slot en lugar de la
 * original gigante. Para i.ytimg.com usa mqdefault (320x180) en filas
 * pequeñas, hqdefault (480x360) en tamaños medios y hq720 (1280x720) en
 * tarjetas a ancho completo.
 */
object YouTubeThumbs {

    private val videoPath = Regex("""/vi(?:_webp)?/([A-Za-z0-9_-]{11})/""")

    fun sized(url: String?, slotWidthPx: Int): String? {
        if (url.isNullOrBlank()) return url
        val id = videoPath.find(url)?.groupValues?.get(1) ?: return url
        val file = when {
            slotWidthPx >= 900 -> "hq720.jpg"
            slotWidthPx >= 400 -> "hqdefault.jpg"
            else -> "mqdefault.jpg"
        }
        return "https://i.ytimg.com/vi/$id/$file"
    }
}
