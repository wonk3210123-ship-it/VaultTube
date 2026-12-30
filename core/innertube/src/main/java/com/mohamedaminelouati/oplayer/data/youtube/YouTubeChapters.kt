package com.mohamedaminelouati.oplayer.data.youtube

/**
 * F1-B: capítulos extraídos de la descripción del vídeo. YouTube permite marcar
 * capítulos como líneas «minuto:segundo Título» (también «h:mm:ss Título») y
 * a veces con un guion o punto tras la marca de tiempo.
 */
data class YouTubeChapter(
    val title: String,
    val startSeconds: Int,
)

object YouTubeChapters {

    private const val MAX_TITLE_LENGTH = 80

    private val timestampLine = Regex(
        """^\s*[\(\[•·\-–—]*\s*(\d{1,2}:\d{2}(?::\d{2})?)\s*[\)\]]*\s*(?:[-–—•·:|]\s*)?(.+?)\s*$""",
    )

    /**
     * Devuelve la lista ordenada de capítulos si hay al menos [minChapters]
     * válidos. Si no, lista vacía (un solo timestamp suelto no es un índice).
     */
    fun parse(description: String?, minChapters: Int = 2): List<YouTubeChapter> {
        if (description.isNullOrBlank()) return emptyList()
        val byStart = LinkedHashMap<Int, String>()
        for (rawLine in description.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            val match = timestampLine.matchEntire(line) ?: continue
            val timeText = match.groupValues[1]
            val seconds = toSeconds(timeText) ?: continue
            val title = match.groupValues[2].trim()
            if (!isUsableTitle(title)) continue
            if (seconds in byStart) continue
            byStart[seconds] = title.take(MAX_TITLE_LENGTH)
        }
        val chapters = byStart.entries
            .sortedBy { it.key }
            .map { YouTubeChapter(title = it.value, startSeconds = it.key) }
        return if (chapters.size >= minChapters) chapters else emptyList()
    }

    private fun toSeconds(text: String): Int? {
        val parts = text.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }
    }

    private fun isUsableTitle(title: String): Boolean {
        if (title.isBlank()) return false
        // Otro timestamp o solo separadores no es un título de capítulo.
        if (title.matches(Regex("""^[\d\s:.\-–—]+$"""))) return false
        // Las líneas de la descripción generadas por YouTube («Únete a…», etc.)
        // se dejan pasar si tienen número solo cuando hay varios capítulos; el
        // filtro mínimo por cantidad ya descarta un índice falso de una línea.
        return title.any { it.isLetter() || it.isDigit() }
    }
}
