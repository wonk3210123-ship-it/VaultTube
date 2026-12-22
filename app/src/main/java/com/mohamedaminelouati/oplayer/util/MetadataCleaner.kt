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
    // Sufijos tipo "[251]", "(Official Audio)" duplicados al descargar.
    private val bracketedIdSuffix = Regex("\\s*\\[\\d{1,6}\\]\\s*$")
    // Fecha compacta de WhatsApp: 20261208
    private val compactDateStamp = Regex("\\b(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\b")
    // Prefijos de grabadora / WhatsApp: AUD-, VID-, PTT-, REC_
    private val recordedPrefix = Regex("(?i)^(aud|vid|ptt|rec|stk)[-_ ]")
    // Bloques numéricos largos que quedan de fechas/horas de grabación.
    private val numericStamp = Regex("\\b\\d{6,}\\b")

    private fun unescapeHtml(value: String): String {
        var current = value
        while (true) {
            val next = current
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
            if (next == current) return current
            current = next
        }
    }

    fun clean(rawName: String?, fallbackTitle: String = "Pista sin título"): String {
        val original = rawName?.trim().orEmpty()
        if (original.isEmpty()) return fallbackTitle
        var name = unescapeHtml(original)

        name = name.replace(extensionPattern, "")
        name = name.replace(leadingTrackNumber, "")

        if (whatsappAudioStamp.matches(name)) {
            return fallbackTitle
        }
        if (whatsappPattern.matches(name)) {
            return "Nota de voz"
        }
        name = name.replace(whatsappAudioPattern, "")

        // La fecha compacta solo se borra si viene con prefijo de grabación, para no
        // destruir títulos legítimos como "1984" o "Blink-182".
        val hadRecordedPrefix = recordedPrefix.containsMatchIn(name)
        name = name.replace(recordedPrefix, " ")
        if (hadRecordedPrefix) {
            name = name.replace(compactDateStamp, " ")
            // Restos como "20261208 124713" cuando la fecha no es un mes/día válido.
            name = name.replace(numericStamp, " ")
        }

        name = name.replace(dateStampPattern, " ")
        name = name.replace(timeStampPattern, " ")
        name = name.replace(bracketedIdSuffix, "")
        name = name.replace('_', ' ')
        name = duplicateSpaces.replace(name, " ")
        name = name.trim().trim('-', '.', '–', '—').trim()

        if (name.isBlank() || name.length < 2) return fallbackTitle
        // Solo se descarta un resultado sin letras si venia de una grabacion:
        // "1984" es un titulo legitimo, "20261208 124713" no.
        if (hadRecordedPrefix && name.none { it.isLetter() }) return fallbackTitle
        return name
    }

    fun cleanArtist(rawArtist: String?, fallback: String = "Artista desconocido"): String {
        val artist = unescapeHtml(rawArtist?.trim().orEmpty())
        if (artist.isBlank() || artist == "<unknown>" || artist.equals("unknown", true)) return fallback
        return artist
    }
}
