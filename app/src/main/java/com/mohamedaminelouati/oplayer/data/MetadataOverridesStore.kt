package com.mohamedaminelouati.oplayer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class MediaMetadataOverride(
    val title: String,
    val artist: String,
    val album: String,
)

/**
 * Sobrescritura local de metadatos por URI. No modifica el archivo ni la base
 * de datos: solo cambia lo que la app muestra.
 */
object MetadataOverridesStore {
    private const val PREFS = "metadata_overrides"

    private val _overrides = MutableStateFlow<Map<String, MediaMetadataOverride>>(emptyMap())
    val overrides: StateFlow<Map<String, MediaMetadataOverride>> = _overrides.asStateFlow()

    fun init(context: Context) {
        _overrides.value = readAll(context)
    }

    fun get(context: Context, uri: String): MediaMetadataOverride? = readAll(context)[uri]

    fun save(context: Context, uri: String, value: MediaMetadataOverride) {
        val json = JSONObject()
            .put("title", value.title)
            .put("artist", value.artist)
            .put("album", value.album)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(uri, json.toString())
            .apply()
        _overrides.value = readAll(context)
    }

    private fun readAll(context: Context): Map<String, MediaMetadataOverride> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.all.mapNotNull { (uri, raw) ->
            val text = raw as? String ?: return@mapNotNull null
            runCatching {
                val json = JSONObject(text)
                uri to MediaMetadataOverride(
                    title = json.optString("title"),
                    artist = json.optString("artist"),
                    album = json.optString("album"),
                )
            }.getOrNull()
        }.toMap()
    }
}
