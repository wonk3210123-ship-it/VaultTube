package com.mohamedaminelouati.oplayer.ui.navigation

/**
 * Secciones de primer nivel de VaultTube.
 *
 * El orden importa: es el del pager horizontal y el de los indices guardados.
 * SETTINGS no vive en el pager: se abre a pantalla completa desde el engranaje y
 * vuelve a la seccion desde la que se abrio.
 *
 * No se marca Parcelable porque el proyecto no aplica el plugin kotlin-parcelize.
 * Para `rememberSaveable` se guarda el indice como Int y se resuelve con
 * [fromIndex] / [indexOf].
 */
enum class AppSection(
    val label: String,
) {
    PLAYER("Reproductor"),
    YOUTUBE("YouTube"),
    YOUTUBE_MUSIC("YT Music"),
    MY_MUSIC("Mi música"),
    SETTINGS("Ajustes");

    companion object {
        /** Secciones que participan en el swipe, en orden. */
        val paged: List<AppSection> = listOf(PLAYER, YOUTUBE, YOUTUBE_MUSIC, MY_MUSIC)

        fun fromIndex(index: Int): AppSection =
            paged.getOrNull(index) ?: PLAYER

        fun indexOf(section: AppSection): Int =
            paged.indexOf(section).takeIf { it >= 0 } ?: 0
    }
}
