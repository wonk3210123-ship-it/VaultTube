package com.mohamedaminelouati.oplayer.data.youtube

import android.content.Context
import android.webkit.CookieManager

/**
 * Sesión de YouTube capturada por el login WebView: solo cookies de
 * youtube.com (nunca usuario/contraseña). Se guardan localmente y se usan para
 * likes, comentarios, suscripciones e historial.
 */
object YouTubeAccount {

    private const val PREFS = "yt_account_session"
    private const val KEY_COOKIES = "cookies"
    private const val KEY_NAME = "display_name"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun cookies(context: Context): String? =
        prefs(context).getString(KEY_COOKIES, null)?.takeIf { it.isNotBlank() }

    fun displayName(context: Context): String? =
        prefs(context).getString(KEY_NAME, null)?.takeIf { it.isNotBlank() }

    fun setDisplayName(context: Context, name: String?) {
        if (name.isNullOrBlank()) prefs(context).edit().remove(KEY_NAME).apply()
        else prefs(context).edit().putString(KEY_NAME, name.trim()).apply()
    }

    fun isLoggedIn(context: Context): Boolean = hasSessionCookie(cookies(context))

    fun hasSessionCookie(cookieHeader: String?): Boolean {
        if (cookieHeader.isNullOrBlank()) return false
        val cookies = SapisidAuth.parseCookies(cookieHeader)
        return !cookies["SAPISID"].isNullOrBlank() ||
            !cookies["__Secure-3PAPISID"].isNullOrBlank() ||
            !cookies["__Secure-1PAPISID"].isNullOrBlank()
    }

    fun captureFromCookies(context: Context, cookieHeader: String?): Boolean {
        if (!hasSessionCookie(cookieHeader)) return false
        prefs(context).edit().putString(KEY_COOKIES, cookieHeader).apply()
        return true
    }

    fun captureFromWebView(context: Context): Boolean {
        val raw = runCatching {
            CookieManager.getInstance().getCookie("https://www.youtube.com")
        }.getOrNull()
        val saved = captureFromCookies(context, raw)
        if (saved) {
            runCatching { CookieManager.getInstance().flush() }
        }
        return saved
    }

    fun authHeaders(context: Context): Map<String, String>? {
        val cookie = cookies(context) ?: return null
        val authorization = SapisidAuth.headerFromCookies(cookie) ?: return null
        return mapOf(
            "Cookie" to cookie,
            "Authorization" to authorization,
            "X-Goog-AuthUser" to "0",
            "X-Origin" to "https://www.youtube.com",
        )
    }

    fun logout(context: Context) {
        prefs(context).edit().clear().apply()
        runCatching {
            val manager = CookieManager.getInstance()
            val urls = listOf(
                "https://www.youtube.com",
                "https://m.youtube.com",
                "https://music.youtube.com",
                "https://accounts.google.com",
                "https://www.google.com",
            )
            urls.forEach { url ->
                manager.getCookie(url)?.split(";")?.forEach { pair ->
                    val name = pair.substringBefore("=").trim()
                    if (name.isNotEmpty()) {
                        manager.setCookie(url, "$name=; Max-Age=0; path=/")
                    }
                }
            }
            manager.flush()
        }
    }
}
