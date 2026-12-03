package com.mohamedaminelouati.oplayer.data.youtube

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.TimeUnit

enum class DownloadKind { VIDEO, AUDIO }

data class DownloadOption(
    val kind: DownloadKind,
    val label: String,
    val url: String,
    val suffix: String,
    val mime: String,
)

/**
 * Descarga flujos ya resueltos por NewPipe a la carpeta pública de Descargas
 * (MediaStore en Android 10+). No depende de la pantalla, así que sigue
 * avanzando aunque el usuario cambie de pestaña.
 */
object YouTubeDownloader {

    data class State(
        val title: String,
        val label: String,
        val progress: Float,
        val done: Boolean = false,
        val message: String? = null,
    )

    private val _state = MutableStateFlow<State?>(null)
    val state: StateFlow<State?> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.SECONDS)
        .build()

    fun clear() {
        _state.value = null
    }

    fun start(context: Context, item: YouTubeItem, option: DownloadOption) {
        val appContext = context.applicationContext
        if (_state.value?.done == false) return
        scope.launch {
            _state.value = State(item.title, option.label, 0f)
            try {
                val request = Request.Builder()
                    .url(option.url)
                    .header("User-Agent", USER_AGENT)
                    .build()

                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("El servidor respondió ${response.code}")
                    }
                    val body = response.body ?: throw IOException("Respuesta vacía")
                    val total = body.contentLength()
                    val fileName = sanitize(item.title) + "." + option.suffix

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, option.mime)
                            put(MediaStore.MediaColumns.IS_PENDING, 1)
                        }
                        val uri = appContext.contentResolver
                            .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            ?: throw IOException("No se pudo crear el archivo")

                        appContext.contentResolver.openOutputStream(uri)?.use { out ->
                            body.byteStream().use { input ->
                                copy(input, out, total) { progress ->
                                    _state.value = State(item.title, option.label, progress)
                                }
                            }
                        } ?: throw IOException("No se pudo abrir el archivo")

                        values.clear()
                        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        appContext.contentResolver.update(uri, values, null, null)
                        _state.value = State(
                            item.title,
                            option.label,
                            1f,
                            done = true,
                            message = "Guardado en Descargas",
                        )
                    } else {
                        val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                            ?: appContext.filesDir
                        dir.mkdirs()
                        val file = File(dir, fileName)
                        file.outputStream().use { out ->
                            body.byteStream().use { input ->
                                copy(input, out, total) { progress ->
                                    _state.value = State(item.title, option.label, progress)
                                }
                            }
                        }
                        _state.value = State(
                            item.title,
                            option.label,
                            1f,
                            done = true,
                            message = "Guardado en ${file.absolutePath}",
                        )
                    }
                }
            } catch (t: Throwable) {
                _state.value = State(
                    item.title,
                    option.label,
                    0f,
                    done = true,
                    message = t.message ?: "No se pudo descargar",
                )
            }
        }
    }

    private fun copy(
        input: InputStream,
        out: OutputStream,
        total: Long,
        onProgress: (Float) -> Unit,
    ) {
        val buffer = ByteArray(64 * 1024)
        var copied = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            out.write(buffer, 0, read)
            copied += read
            if (total > 0) onProgress((copied.toFloat() / total).coerceIn(0f, 1f))
        }
        out.flush()
    }

    private fun sanitize(name: String): String =
        name.replace(Regex("[^a-zA-Z0-9 ._-]"), "_").trim().take(60).ifBlank { "VaultTube" }

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120 Mobile Safari/537.36"
}
