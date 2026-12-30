package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class SapisidAuthTest {

    private fun sha1(text: String): String =
        MessageDigest.getInstance("SHA-1").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    @Test
    fun `arma SAPISIDHASH con el hash esperado`() {
        val cookie = "SAPISID=abc123; __Secure-3PAPISID=abc123; HSID=zzz"
        val ts = 1_700_000_000L

        val header = SapisidAuth.headerFromCookies(cookie, ts)

        val expected = "SAPISIDHASH ${ts}_${sha1("$ts abc123 https://www.youtube.com")}"
        assertTrue(header.orEmpty().contains(expected))
        assertTrue(header.orEmpty().contains("SAPISID1PHASH"))
        assertTrue(header.orEmpty().contains("SAPISID3PHASH"))
    }

    @Test
    fun `parseCookies tolera valores con igual y espacios`() {
        val cookies = SapisidAuth.parseCookies(" SAPISID=abc=def ; HSID=1 ; ; roto")

        assertEquals("abc=def", cookies["SAPISID"])
        assertEquals("1", cookies["HSID"])
        assertEquals(2, cookies.size)
    }

    @Test
    fun `sin SAPISID no hay cabecera de autorizacion`() {
        assertNull(SapisidAuth.headerFromCookies("HSID=1; PREF=es"))
        assertNull(SapisidAuth.headerFromCookies(""))
    }

    @Test
    fun `usa __Secure-3PAPISID si falta SAPISID`() {
        val cookie = "__Secure-3PAPISID=s3cr3t"
        val ts = 1_700_000_000L

        val header = SapisidAuth.headerFromCookies(cookie, ts)

        val expected = "SAPISIDHASH ${ts}_${sha1("$ts s3cr3t https://www.youtube.com")}"
        assertTrue(header.orEmpty().contains(expected))
    }
}
