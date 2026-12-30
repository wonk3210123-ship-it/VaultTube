package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeChaptersTest {

    @Test
    fun `parsea capitulos simples en orden`() {
        val description = """
            Escucha el álbum completo.
            0:00 Intro
            1:23 Primer tema
            10:05 Cierre
            Sígueme en redes.
        """.trimIndent()

        val chapters = YouTubeChapters.parse(description)

        assertEquals(3, chapters.size)
        assertEquals(YouTubeChapter("Intro", 0), chapters[0])
        assertEquals(YouTubeChapter("Primer tema", 83), chapters[1])
        assertEquals(YouTubeChapter("Cierre", 605), chapters[2])
    }

    @Test
    fun `parsea horas y separadores tras el timestamp`() {
        val description = """
            00:00:00 - Inicio
            00:01:05 · Parte dos
            01:02:03 | Final
        """.trimIndent()

        val chapters = YouTubeChapters.parse(description)

        assertEquals(3, chapters.size)
        assertEquals(0, chapters[0].startSeconds)
        assertEquals("Inicio", chapters[0].title)
        assertEquals(65, chapters[1].startSeconds)
        assertEquals("Parte dos", chapters[1].title)
        assertEquals(3723, chapters[2].startSeconds)
        assertEquals("Final", chapters[2].title)
    }

    @Test
    fun `un solo timestamp suelto no es un indice de capitulos`() {
        val description = """
            Grabado a las 15:30
            Un minuto interesante en 2:10
        """.trimIndent()

        assertTrue(YouTubeChapters.parse(description).isEmpty())
        assertTrue(YouTubeChapters.parse("2:10 solo").isEmpty())
    }

    @Test
    fun `ignora entradas vacias duplicadas y descripcion nula`() {
        val description = """
            0:00 Intro
            0:00 Intro repetido
            : :
            0:30
            0:45
            5:00 Outro
        """.trimIndent()

        val chapters = YouTubeChapters.parse(description)

        assertEquals(2, chapters.size)
        assertEquals("Intro", chapters[0].title)
        assertEquals(300, chapters[1].startSeconds)
        assertTrue(YouTubeChapters.parse(null).isEmpty())
        assertTrue(YouTubeChapters.parse("").isEmpty())
    }
}
