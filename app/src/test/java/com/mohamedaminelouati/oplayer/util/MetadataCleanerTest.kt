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

    @Test
    fun decodesHtmlEntities() {
        assertEquals(
            "Dices (Remix) (feat. Arcangel & Wisin)",
            MetadataCleaner.clean("Dices (Remix) (feat. Arcangel &amp; Wisin)"),
        )
        assertEquals("Rock & Roll", MetadataCleaner.clean("Rock &amp; Roll.mp3"))
        assertEquals("Comillas' simples", MetadataCleaner.clean("Comillas&#39; simples.mp3"))
    }

    @Test
    fun removesBracketedIdSuffix() {
        assertEquals(
            "Pases Bien",
            MetadataCleaner.clean("Pases Bien [251].mp3"),
        )
    }

    @Test
    fun removesCompactDateOnlyWithRecordingPrefix() {
        assertEquals("Pista sin título", MetadataCleaner.clean("VID_20261208_124713.mp4"))
        assertEquals("Nota de voz", MetadataCleaner.clean("AUD-20261203-WA0175.opus"))
    }

    @Test
    fun keepsLegitimateYearsInTitles() {
        assertEquals("1984", MetadataCleaner.clean("1984.mp3"))
        assertEquals("1984 - Van Halen", MetadataCleaner.clean("1984 - Van Halen.mp3"))
        assertEquals("Blink-182", MetadataCleaner.clean("Blink-182.mp3"))
    }

    @Test
    fun handlesUnicodeAndEmoji() {
        assertEquals("Canción de verano", MetadataCleaner.clean("Canción de verano.mp3"))
        assertEquals("Fiesta 🎉", MetadataCleaner.clean("Fiesta 🎉.mp3"))
    }

    @Test
    fun decodesDoubleEscapedHtmlEntities() {
        assertEquals(
            "Dices (Remix) (feat. Arcangel & Wisin)",
            MetadataCleaner.clean("Dices (Remix) (feat. Arcangel &amp;amp; Wisin) [251].mp3"),
        )
        assertEquals("A & B & C", MetadataCleaner.clean("A &amp;amp; B &amp; C"))
        assertEquals("Rock & Roll", MetadataCleaner.clean("Rock &amp;amp;amp; Roll"))
    }

    @Test
    fun cleanArtistDecodesHtmlEntities() {
        assertEquals("Simon & Garfunkel", MetadataCleaner.cleanArtist("Simon &amp; Garfunkel"))
        assertEquals("AC/DC & Co", MetadataCleaner.cleanArtist("AC/DC &amp;amp; Co"))
    }

    @Test
    fun emptyAfterCleaningFallsBack() {
        assertEquals("Pista sin título", MetadataCleaner.clean("[251].mp3"))
        assertEquals("Pista sin título", MetadataCleaner.clean("AUD-.mp3"))
    }
}
