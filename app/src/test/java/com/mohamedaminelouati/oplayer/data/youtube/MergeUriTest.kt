package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MergeUriTest {

    private val video =
        "https://rr1---sn-x.googlevideo.com/videoplayback?expire=1&mime=video%2Fmp4&sparams=a%2Cb&sig=x%3D%3D"
    private val audio =
        "https://rr1---sn-x.googlevideo.com/videoplayback?expire=1&mime=audio%2Fwebm&itag=251&sig=y%3D%3D"

    @Test
    fun roundTripKeepsBothUrls() {
        val decoded = MergeUri.decode(MergeUri.encode(video, audio))
        assertEquals(video to audio, decoded)
    }

    @Test
    fun payloadIsUrlSafe() {
        val uri = MergeUri.encode(video, audio)
        val body = uri.removePrefix("vaulttube-merge://")
        assertTrue(body.isNotEmpty())
        assertTrue("base64 no debe tener + / = : $body", body.none { it == '+' || it == '/' || it == '=' })
    }

    @Test
    fun recognisesOnlyMergeUris() {
        assertTrue(MergeUri.isMerge(MergeUri.encode(video, audio)))
        assertFalse(MergeUri.isMerge("https://example.com/a.mp4"))
        assertFalse(MergeUri.isMerge(null))
    }

    @Test
    fun rejectsForeignAndBrokenUris() {
        assertNull(MergeUri.decode("https://example.com/a.mp4"))
        assertNull(MergeUri.decode(null))
        assertNull(MergeUri.decode("vaulttube-merge://"))
        assertNull(MergeUri.decode("vaulttube-merge://@@@not-base64@@@"))
        assertNull(MergeUri.decode("vaulttube-merge://" + java.util.Base64.getUrlEncoder().withoutPadding()
            .encodeToString("usa".toByteArray())))
    }

    @Test
    fun rejectsBlankTracks() {
        assertNull(MergeUri.decode(MergeUri.encode("", audio)))
        assertNull(MergeUri.decode(MergeUri.encode(video, "   ")))
    }

    @Test
    fun survivesUnicodeAndLongUrls() {
        val longUrl = video + "&título=" + "ñ".repeat(500)
        val decoded = MergeUri.decode(MergeUri.encode(longUrl, "audio-🎵"))
        assertEquals(longUrl to "audio-🎵", decoded)
    }
}
