package com.mohamedaminelouati.oplayer.data.youtube

import java.security.MessageDigest

/**
 * Cabeceras SAPISIDHASH que YouTube exige en InnerTube para acciones de cuenta
 * (like/dislike, comentar, listas). Las cookies las captura el login WebView;
 * aquí solo se calcula el hash localmente, sin tocar credenciales.
 */
object SapisidAuth {

    private const val ORIGIN = "https://www.youtube.com"

    fun parseCookies(cookieHeader: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (part in cookieHeader.split(";")) {
            val index = part.indexOf('=')
            if (index <= 0) continue
            val name = part.substring(0, index).trim()
            val value = part.substring(index + 1).trim()
            if (name.isNotEmpty()) out[name] = value
        }
        return out
    }

    fun headerFromCookies(cookieHeader: String, timestampSeconds: Long = System.currentTimeMillis() / 1000): String? {
        val cookies = parseCookies(cookieHeader)
        val sapi = cookies["SAPISID"]
            ?: cookies["__Secure-3PAPISID"]
            ?: cookies["__Secure-1PAPISID"]
            ?: return null
        val sapi1p = cookies["__Secure-1PAPISID"] ?: sapi
        val sapi3p = cookies["__Secure-3PAPISID"] ?: sapi
        return listOf(
            "SAPISIDHASH ${timestampSeconds}_${sha1("$timestampSeconds $sapi $ORIGIN")}",
            "SAPISID1PHASH ${timestampSeconds}_${sha1("$timestampSeconds $sapi1p $ORIGIN")}",
            "SAPISID3PHASH ${timestampSeconds}_${sha1("$timestampSeconds $sapi3p $ORIGIN")}",
        ).joinToString(" ")
    }

    private fun sha1(text: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
