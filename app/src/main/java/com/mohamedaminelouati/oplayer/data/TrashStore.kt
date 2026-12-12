package com.mohamedaminelouati.oplayer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Papelera lógica: guarda los URI en lugar de borrar el archivo. Permite
 * restaurarlos o vaciar la papelera sin tocar MediaStore.
 */
object TrashStore {
    private const val PREFS = "media_trash"
    private const val KEY = "uris"

    private val _trashed = MutableStateFlow<Set<String>>(emptySet())
    val trashed: StateFlow<Set<String>> = _trashed.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _trashed.value = prefs.getStringSet(KEY, emptySet()).orEmpty().toSet()
    }

    fun moveToTrash(context: Context, uri: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        current.add(uri)
        prefs.edit().putStringSet(KEY, current).apply()
        _trashed.value = current.toSet()
    }

    fun restore(context: Context, uri: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        current.remove(uri)
        prefs.edit().putStringSet(KEY, current).apply()
        _trashed.value = current.toSet()
    }

    fun empty(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY).apply()
        _trashed.value = emptySet()
    }
}
