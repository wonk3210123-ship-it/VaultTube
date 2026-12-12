package com.mohamedaminelouati.oplayer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Marca listas como privadas sin migrar la tabla: guarda sus ids en
 * SharedPreferences y la UI muestra el sello «Privado».
 */
object PrivatePlaylistStore {
    private const val PREFS = "private_playlists"
    private const val KEY = "ids"

    private val _ids = MutableStateFlow<Set<String>>(emptySet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _ids.value = prefs.getStringSet(KEY, emptySet()).orEmpty().toSet()
    }

    fun isPrivate(context: Context, playlistId: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY, emptySet()).orEmpty().contains(playlistId.toString())
    }

    fun toggle(context: Context, playlistId: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        if (!current.add(playlistId.toString())) current.remove(playlistId.toString())
        prefs.edit().putStringSet(KEY, current).apply()
        _ids.value = current.toSet()
    }
}
