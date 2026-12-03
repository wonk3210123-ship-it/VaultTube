package com.mohamedaminelouati.oplayer.data.youtube

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.mohamedaminelouati.oplayer.data.AppDatabase
import com.mohamedaminelouati.oplayer.data.DownloadedMedia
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
 * Descarga flujos ya resueltos por NewPipe a las colecciones públicas del
 * teléfono: audio en Música/VaultTube y vídeo en Películas/VaultTube. Así la
 * biblioteca local los indexa sola y otras apps también los ven.
 */
object YouTubeDownloader {

    data class State(
        val title: String,
        val label: String,
        val progress: Float,
        val done: Boolean = false,
        val message: String? = null,
    )

    private const val AUDIO_FOLDER = "Music/VaultTube"
    private const val VIDEO_FOLDER = "Movies/VaultTube"
    private const val FOLDER_NAME = "VaultTube"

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

    fun start(
        context: Context,
        item: YouTubeItem,
        option: DownloadOption,
        musicMode: Boolean = false,
    ) {
        val appContext = context.applicationContext
        if (_state.value?.done == false) return
        scope.launch {
            val isAudio = option.kind == DownloadKind.AUDIO
            val album = if (musicMode) "YouTube Music" else "YouTube"
            val dao = AppDatabase.getDatabase(appContext).appDao()
            var pendingUri: Uri? = null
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
                        val collection = if (isAudio) {
                            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        } else {
                            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        }
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, option.mime)
                            put(
                                MediaStore.MediaColumns.RELATIVE_PATH,
                                if (isAudio) AUDIO_FOLDER else VIDEO_FOLDER,
                            )
                            put(MediaStore.MediaColumns.TITLE, item.title)
                            put(MediaStore.MediaColumns.IS_PENDING, 1)
                            if (isAudio) {
                                put(MediaStore.Audio.Media.ARTIST, item.channel.ifBlank { album })
                                put(MediaStore.Audio.Media.ALBUM, album)
                                put(MediaStore.Audio.Media.IS_MUSIC, 1)
                            }
                        }
                        val uri = appContext.contentResolver
                            .insert(collection, values)
                            ?: throw IOException("No se pudo crear el archivo")
                        pendingUri = uri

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

                        dao.insertDownloadedMedia(
                            DownloadedMedia(
                                uri = uri.toString(),
                                videoId = item.videoId,
                                title = item.title,
                                channel = item.channel,
                                thumbnailUrl = item.thumbnailUrl,
                                kind = if (isAudio) "audio" else "video",
                            ),
                        )
                        _state.value = State(
                            item.title,
                            option.label,
                            1f,
                            done = true,
                            message = if (isAudio) "Guardado en Música/VaultTube" else "Guardado en Películas/VaultTube",
                        )
                    } else {
                        val baseDir = if (isAudio) {
                            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                        } else {
                            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                        }
                        val dir = File(baseDir, FOLDER_NAME)
                        if (!dir.exists() && !dir.mkdirs()) {
                            throw IOException("No se pudo crear la carpeta ${dir.absolutePath}")
                        }
                        val file = File(dir, fileName)
                        file.outputStream().use { out ->
                            body.byteStream().use { input ->
                                copy(input, out, total) { progress ->
                                    _state.value = State(item.title, option.label, progress)
                                }
                            }
                        }
                        MediaScannerConnection.scanFile(
                            appContext,
                            arrayOf(file.absolutePath),
                            arrayOf(option.mime),
                        ) { _, scanned ->
                            scope.launch {
                                dao.insertDownloadedMedia(
                                    DownloadedMedia(
                                        uri = (scanned ?: Uri.fromFile(file)).toString(),
                                        videoId = item.videoId,
                                        title = item.title,
                                        channel = item.channel,
                                        thumbnailUrl = item.thumbnailUrl,
                                        kind = if (isAudio) "audio" else "video",
                                    ),
                                )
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
                pendingUri?.let { uri ->
                    runCatching { appContext.contentResolver.delete(uri, null, null) }
                }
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
        name.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
            .trim()
            .trimEnd('.')
            .take(80)
            .ifBlank { "VaultTube" }

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120 Mobile Safari/537.36"
}
