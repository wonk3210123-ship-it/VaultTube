package com.mohamedaminelouati.oplayer.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Historial de los ultimos temas aplicados (VT-408) y tema automatico por hora
 * (VT-409). Se guarda en SharedPreferences para no tocar el esquema de Room.
 */
@Singleton
class ThemeHistoryPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs by lazy {
        context.getSharedPreferences("vaulttube_theme_history", Context.MODE_PRIVATE)
    }

    data class Entry(val name: String, val primary: Int, val secondary: Int, val at: Long)

    fun history(): List<Entry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                runCatching {
                    val item = array.getJSONObject(index)
                    Entry(
                        name = item.optString("name", ""),
                        primary = item.optInt("primary", 0),
                        secondary = item.optInt("secondary", 0),
                        at = item.optLong("at", 0L),
                    )
                }.getOrNull()
            }
        }.getOrElse { emptyList() }
    }

    fun record(name: String, primary: Int, secondary: Int) {
        val current = history().toMutableList()
        current.removeAll { it.primary == primary && it.secondary == secondary }
        current.add(0, Entry(name, primary, secondary, System.currentTimeMillis()))
        val trimmed = current.take(MAX_ENTRIES)
        val array = JSONArray()
        trimmed.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("name", entry.name)
                    put("primary", entry.primary)
                    put("secondary", entry.secondary)
                    put("at", entry.at)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    var autoByHour: Boolean
        get() = prefs.getBoolean(KEY_AUTO_HOUR, false)
        set(value) {
            prefs.edit().putBoolean(KEY_AUTO_HOUR, value).apply()
        }

    companion object {
        private const val KEY_HISTORY = "history"
        private const val KEY_AUTO_HOUR = "auto_by_hour"
        const val MAX_ENTRIES = 5

        /** Paleta sugerida segun la hora: calida temprano, neutra al mediodia, oscura de noche. */
        fun paletteForHour(hour: Int): Pair<Int, Int> = when (hour) {
            in 5..11 -> 0xFFFF8A65.toInt() to 0xFFFFB74D.toInt()
            in 12..17 -> 0xFF1D4ED8.toInt() to 0xFF38BDF8.toInt()
            in 18..21 -> 0xFF8B5CF6.toInt() to 0xFFEC4899.toInt()
            else -> 0xFF3A0CA3.toInt() to 0xFF4361EE.toInt()
        }
    }
}
