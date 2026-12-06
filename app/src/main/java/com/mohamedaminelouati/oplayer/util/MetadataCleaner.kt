package com.mohamedaminelouati.oplayer.util

/**
 * Limpia nombres de archivo para MOSTRARLOS, sin tocar el archivo real ni sus
 * etiquetas ID3. Convierte cosas como `AUD-20261128-WA0069.mp3` o
 * `WhatsApp Audio 2026-11-28 at 18.32.11` en un texto legible.
 */
object MetadataCleaner {

    private val whatsappPattern = Regex("(?i)^(aud|vid|ptt|stk)[-_ ]?\\d{8}[-_ ]?wa\\d+$")
    private val whatsappAudioPattern = Regex("(?i)^whatsapp (audio|video|ptt)")
    private val dateStampPattern = Regex("\\b\\d{4}[-_]\\d{2}[-_]\\d{2}\\b")
    private val timeStampPattern = Regex("\\b\\d{2}[.:-]\\d{2}([.:-]\\d{2})?\\b")
    private val whatsappAudioStamp = Regex("(?i)^whatsapp (audio|video|ptt).*\\d{4}[-_]\\d{2}[-_]\\d{2}.*$")
    private val leadingTrackNumber = Regex("^\\s*\\d{1,3}\\s*[-._)]\\s+")
    private val duplicateSpaces = Regex("\\s{2,}")
    private val extensionPattern = Regex("\\.[a-z0-9]{2,5}$", RegexOption.IGNORE_CASE)

    fun clean(rawName: String?, fallbackTitle: String = "Pista sin título"): String {
        val original = rawName?.trim().orEmpty()
        var name = original
        if (name.isEmpty()) return fallbackTitle

        name = name.replace(extensionPattern, "")
        name = name.replace(leadingTrackNumber, "")

        if (whatsappAudioStamp.matches(name)) {
            return fallbackTitle
        }
        if (whatsappPattern.matches(name)) {
            return "Nota de voz"
        }
        name = name.replace(whatsappAudioPattern, "")

        name = name.replace(dateStampPattern, " ")
        name = name.replace(timeStampPattern, " ")
        name = name.replace('_', ' ')
        name = duplicateSpaces.replace(name, " ")
        name = name.trim().trim('-', '.', '–', '—').trim()

        if (name.isBlank() || name.length < 2) return fallbackTitle
        return name
    }

    fun cleanArtist(rawArtist: String?, fallback: String = "Artista desconocido"): String {
        val artist = rawArtist?.trim().orEmpty()
        if (artist.isBlank() || artist == "<unknown>" || artist.equals("unknown", true)) return fallback
        return artist
    }
}
