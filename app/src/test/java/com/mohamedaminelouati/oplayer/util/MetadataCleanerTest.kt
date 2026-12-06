package com.mohamedaminelouati.oplayer.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadataCleanerTest {

    @Test
    fun stripsWhatsAppVoiceNotePattern() {
        assertEquals("Nota de voz", MetadataCleaner.clean("AUD-20261128-WA0069.mp3"))
        assertEquals("Nota de voz", MetadataCleaner.clean("PTT-20260101-WA0001.opus"))
    }

    @Test
    fun removesExtensionAndUnderscores() {
        assertEquals("Mi cancion favorita", MetadataCleaner.clean("Mi_cancion_favorita.mp3"))
    }

    @Test
    fun removesLeadingTrackNumber() {
        assertEquals("Bohemian Rhapsody", MetadataCleaner.clean("01 - Bohemian Rhapsody.flac"))
        assertEquals("Intro", MetadataCleaner.clean("3) Intro.wav"))
    }

    @Test
    fun removesWhatsAppAudioPrefixAndDates() {
        assertEquals(
            "Pista sin título",
            MetadataCleaner.clean("WhatsApp Audio 2026-11-28 at 18.32.11"),
        )
    }

    @Test
    fun keepsNormalTitlesUntouched() {
        assertEquals("Blinding Lights", MetadataCleaner.clean("Blinding Lights.mp3"))
    }

    @Test
    fun fallsBackWhenNameIsEmptyOrBroken() {
        assertEquals("Pista sin título", MetadataCleaner.clean(null))
        assertEquals("Pista sin título", MetadataCleaner.clean("   "))
        assertEquals("Pista sin título", MetadataCleaner.clean("x.mp3"))
    }

    @Test
    fun cleanArtistHandlesUnknown() {
        assertEquals("Artista desconocido", MetadataCleaner.cleanArtist(null))
        assertEquals("Artista desconocido", MetadataCleaner.cleanArtist("<unknown>"))
        assertEquals("Artista desconocido", MetadataCleaner.cleanArtist("unknown"))
        assertEquals("Daft Punk", MetadataCleaner.cleanArtist("Daft Punk"))
    }
}
