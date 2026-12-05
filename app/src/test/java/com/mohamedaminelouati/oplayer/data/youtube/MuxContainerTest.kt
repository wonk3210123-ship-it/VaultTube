package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MuxContainerTest {

    @Test
    fun h264WithAacGoesToMp4() {
        assertEquals(MuxContainer.Format.MP4, MuxContainer.formatFor("video/avc", "audio/mp4a-latm"))
        assertEquals("mp4", MuxContainer.suffix(MuxContainer.Format.MP4))
    }

    @Test
    fun vp9WithOpusGoesToWebm() {
        assertEquals(MuxContainer.Format.WEBM, MuxContainer.formatFor("video/vp9", "audio/opus"))
        assertEquals("webm", MuxContainer.suffix(MuxContainer.Format.WEBM))
    }

    @Test
    fun av1WithVorbisGoesToWebm() {
        assertEquals(MuxContainer.Format.WEBM, MuxContainer.formatFor("video/av01", "audio/vorbis"))
    }

    @Test
    fun vp9WithAacIsRejected() {
        assertNull(MuxContainer.formatFor("video/vp9", "audio/mp4a-latm"))
    }

    @Test
    fun h264WithOpusIsRejected() {
        assertNull(MuxContainer.formatFor("video/avc", "audio/opus"))
    }

    @Test
    fun unknownMixturesAreRejected() {
        assertNull(MuxContainer.formatFor("", ""))
        assertNull(MuxContainer.formatFor("video/hevc", "audio/mp4a-latm"))
        assertNull(MuxContainer.formatFor("video/mp4", "audio/mp4"))
    }
}
