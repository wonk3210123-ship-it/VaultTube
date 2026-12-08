package com.mohamedaminelouati.oplayer.ui.feature.settings

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * VT-417: respaldo de ajustes en JSON, exportar e importar.
 * Se guarda en el archivo que elija el usuario; nunca en el repo ni en la nube.
 */
@Composable
fun SettingsBackupSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }

    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(readSettingsJson(context).toByteArray())
                    }
                    true
                }.getOrDefault(false)
            }
            status = if (ok) "Respaldo guardado" else "No se pudo guardar"
        }
    }

    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readText() } ?: return@runCatching false
                    restoreSettingsJson(context, text)
                }.getOrDefault(false)
            }
            status = if (ok) "Ajustes restaurados" else "Archivo no válido"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Respaldo de ajustes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Guarda tus preferencias en un archivo JSON y restáuralas en otro teléfono.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { exporter.launch("vaulttube-ajustes.json") }) {
                    androidx.compose.material3.Icon(Icons.Default.Backup, contentDescription = null)
                    Text("  Exportar")
                }
                OutlinedButton(onClick = { importer.launch(arrayOf("application/json")) }) {
                    androidx.compose.material3.Icon(Icons.Default.Restore, contentDescription = null)
                    Text("  Importar")
                }
            }
            status?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private fun readSettingsJson(context: Context): String {
    val obj = JSONObject()
    obj.put("app", "VaultTube")
    obj.put("version", 1)
    val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
    val stored = JSONObject()
    prefs.all.forEach { (key, value) ->
        when (value) {
            is Boolean, is Int, is Long, is Float, is String -> stored.put(key, value)
        }
    }
    obj.put("preferences", stored)
    return obj.toString(2)
}

private fun restoreSettingsJson(context: Context, json: String): Boolean = runCatching {
    val obj = JSONObject(json)
    if (obj.optString("app") != "VaultTube") return@runCatching false
    val stored = obj.optJSONObject("preferences") ?: return@runCatching false
    val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
    val editor = prefs.edit()
    stored.keys().forEach { key ->
        when (val value = stored.get(key)) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is String -> editor.putString(key, value)
        }
    }
    editor.apply()
    true
}.getOrDefault(false)
