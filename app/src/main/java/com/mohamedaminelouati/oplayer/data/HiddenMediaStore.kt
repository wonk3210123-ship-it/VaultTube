package com.mohamedaminelouati.oplayer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Almacén ligero de medios ocultos. Guarda solo los URI y vive en
 * SharedPreferences para no exigir una migración de Room.
 */
object HiddenMediaStore {
    private const val PREFS = "hidden_media"
    private const val KEY = "uris"

    private val _hidden = MutableStateFlow<Set<String>>(emptySet())
    val hidden: StateFlow<Set<String>> = _hidden.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _hidden.value = prefs.getStringSet(KEY, emptySet()).orEmpty().toSet()
    }

    fun isHidden(context: Context, uri: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY, emptySet()).orEmpty().contains(uri)
    }

    fun toggle(context: Context, uri: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        if (!current.add(uri)) current.remove(uri)
        prefs.edit().putStringSet(KEY, current).apply()
        _hidden.value = current.toSet()
    }

    fun restore(context: Context, uri: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        current.remove(uri)
        prefs.edit().putStringSet(KEY, current).apply()
        _hidden.value = current.toSet()
    }
}
