package com.mohamedaminelouati.oplayer.data.youtube

import android.content.ContentValues
import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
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
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max

enum class DownloadKind { VIDEO, AUDIO }

data class DownloadOption(
    val kind: DownloadKind,
    val label: String,
    val url: String,
    val suffix: String,
    val mime: String,
    val audioUrl: String? = null,
    val audioSuffix: String? = null,
    val height: Int = 0,
    val codec: String? = null,
    val estimatedBytes: Long = 0L,
)

/**
 * Descarga flujos resueltos por NewPipe a las colecciones públicas del
 * teléfono: audio en Música/VaultTube y vídeo en Películas/VaultTube.
 * Si el vídeo viene sin audio, descarga la pista de audio y las une en MP4.
 */
object YouTubeDownloader {

    data class State(
        val title: String,
        val label: String,
        val progress: Float,
        val done: Boolean = false,
        val failed: Boolean = false,
        val message: String? = null,
    )

    private const val AUDIO_FOLDER = "Music/VaultTube"
    private const val VIDEO_FOLDER = "Movies/VaultTube"
    private const val FOLDER_NAME = "VaultTube"
    private const val MIN_FREE_BYTES = 32L * 1024 * 1024
    private const val SPACE_HEADROOM = 1.15

    private val _state = MutableStateFlow<State?>(null)
    val state: StateFlow<State?> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val running = AtomicBoolean(false)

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
        if (!running.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            try {
                perform(appContext, item, option, musicMode)
            } catch (t: Throwable) {
                _state.value = State(
                    item.title,
                    option.label,
                    0f,
                    done = true,
                    failed = true,
                    message = t.message ?: "No se pudo descargar",
                )
            } finally {
                running.set(false)
            }
        }
    }

    private suspend fun perform(
        appContext: Context,
        item: YouTubeItem,
        option: DownloadOption,
        musicMode: Boolean,
    ) {
        val isAudio = option.kind == DownloadKind.AUDIO
        val album = if (musicMode) "YouTube Music" else "YouTube"
        val dao = AppDatabase.getDatabase(appContext).appDao()
        val cache = File(appContext.cacheDir, "yt_download_${System.currentTimeMillis()}")
        cache.mkdirs()
        val videoFile = File(cache, "video.${option.suffix}")
        val audioFile = File(cache, "audio.${option.audioSuffix ?: "m4a"}")
        var outputFile = File(cache, "output.${option.suffix}")
        var suffix = option.suffix
        var mime = option.mime

        _state.value = State(item.title, option.label, 0.02f)
        try {
            if (option.audioUrl != null && !isAudio) {
                downloadBoth(appContext, option, videoFile, audioFile)
                _state.value = State(item.title, option.label, 0.70f)
                val container = muxContainer(videoFile, audioFile)
                    ?: throw IOException("Este formato no se puede unir con audio en este teléfono. Elige otra calidad.")
                val muxed = File(cache, "muxed.${container.suffix}")
                if (!muxTracks(videoFile, audioFile, muxed, container.format)) {
                    throw IOException("Este formato no se pudo unir con su audio. Elige otra calidad.")
                }
                suffix = container.suffix
                mime = container.mime
                outputFile = File(cache, "output.$suffix")
                if (!muxed.renameTo(outputFile)) {
                    muxed.copyTo(outputFile, overwrite = true)
                    muxed.delete()
                }
                _state.value = State(item.title, option.label, 0.92f)
            } else {
                downloadSingle(appContext, option.url, outputFile, 0.05f, 0.92f)
            }

            validateSpace(appContext, outputFile.length())
            publish(appContext, item, option.copy(suffix = suffix, mime = mime), isAudio, album, outputFile, dao)
            _state.value = State(
                item.title,
                option.label,
                1f,
                done = true,
                message = if (isAudio) "Guardado en Música/VaultTube" else "Guardado en Películas/VaultTube",
            )
        } finally {
            runCatching { cache.deleteRecursively() }
        }
    }

    private fun downloadBoth(
        appContext: Context,
        option: DownloadOption,
        videoFile: File,
        audioFile: File,
    ) {
        val videoRequest = Request.Builder().url(option.url).header("User-Agent", USER_AGENT).build()
        val audioRequest = Request.Builder().url(option.audioUrl!!).header("User-Agent", USER_AGENT).build()
        http.newCall(videoRequest).execute().use { videoResponse ->
            if (!videoResponse.isSuccessful) throw IOException("Vídeo: HTTP ${videoResponse.code}")
            val videoBody = videoResponse.body ?: throw IOException("Respuesta de vídeo vacía")
            http.newCall(audioRequest).execute().use { audioResponse ->
                if (!audioResponse.isSuccessful) throw IOException("Audio: HTTP ${audioResponse.code}")
                val audioBody = audioResponse.body ?: throw IOException("Respuesta de audio vacía")
                val total = max(0L, videoBody.contentLength()) + max(0L, audioBody.contentLength())
                ensureSpace(appContext, total)

                videoBody.byteStream().use { input ->
                    writeFile(input, videoFile, videoBody.contentLength(), 0.05f, 0.40f)
                }
                audioBody.byteStream().use { input ->
                    writeFile(input, audioFile, audioBody.contentLength(), 0.40f, 0.68f)
                }
            }
        }
    }

    private fun downloadSingle(
        appContext: Context,
        url: String,
        target: File,
        start: Float,
        end: Float,
    ) {
        val request = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("El servidor respondió ${response.code}")
            val body = response.body ?: throw IOException("Respuesta vacía")
            ensureSpace(appContext, body.contentLength())
            body.byteStream().use { input ->
                writeFile(input, target, body.contentLength(), start, end)
            }
        }
    }

    private fun writeFile(input: InputStream, target: File, total: Long, start: Float, end: Float) {
        val part = File(target.parentFile, target.name + ".part")
        var copied = 0L
        part.outputStream().use { out ->
            val buffer = ByteArray(128 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                out.write(buffer, 0, read)
                copied += read
                if (total > 0) {
                    val fraction = (copied.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    _state.value = _state.value?.copy(progress = start + (end - start) * fraction)
                }
            }
            out.flush()
        }
        if (total > 0 && copied != total) {
            part.delete()
            throw IOException("La descarga se interrumpió ($copied de $total bytes)")
        }
        if (!part.renameTo(target)) {
            part.delete()
            throw IOException("No se pudo finalizar el archivo")
        }
    }

    /** Volumen donde realmente se escriben los archivos. */
    private fun storageRoot(appContext: Context): File =
        appContext.getExternalFilesDir(null) ?: appContext.filesDir

    private fun freeBytes(appContext: Context): Long =
        runCatching { StatFs(storageRoot(appContext).absolutePath).availableBytes }.getOrDefault(0L)

    /**
     * Comprueba espacio en el volumen de destino con un margen realista.
     * El archivo se escribe en caché y luego se copia a MediaStore, pero ambas
     * rutas viven en el mismo volumen de almacenamiento externo.
     */
    private fun ensureSpace(appContext: Context, total: Long) {
        val available = freeBytes(appContext)
        val extra = if (total > 0) (total * (SPACE_HEADROOM - 1.0)).toLong() else 0L
        val needed = if (total > 0) total + extra + MIN_FREE_BYTES else MIN_FREE_BYTES
        if (available < needed) {
            throw IOException(
                "Espacio insuficiente: hay ${formatMb(available)} MB libres y se necesitan " +
                    "${formatMb(needed)} MB. Libera espacio o elige una calidad menor.",
            )
        }
    }

    private fun validateSpace(appContext: Context, size: Long) {
        val available = freeBytes(appContext)
        if (available < size + MIN_FREE_BYTES) {
            throw IOException(
                "No queda espacio para guardar el archivo: hay ${formatMb(available)} MB libres " +
                    "y se necesitan ${formatMb(size + MIN_FREE_BYTES)} MB.",
            )
        }
    }

    private fun formatMb(bytes: Long): Long = bytes / (1024 * 1024)

    private data class Container(val suffix: String, val format: Int, val mime: String)

    private fun containerFor(videoMime: String, audioMime: String): Container? =
        when (MuxContainer.formatFor(videoMime, audioMime)) {
            MuxContainer.Format.MP4 -> Container(
                "mp4",
                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
                "video/mp4",
            )
            MuxContainer.Format.WEBM -> Container(
                "webm",
                MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM,
                "video/webm",
            )
            null -> null
        }

    private fun muxContainer(video: File, audio: File): Container? {
        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        return try {
            videoExtractor.setDataSource(video.absolutePath)
            audioExtractor.setDataSource(audio.absolutePath)
            val videoMime = firstMime(videoExtractor, "video/")
            val audioMime = firstMime(audioExtractor, "audio/")
            if (videoMime == null || audioMime == null) null else containerFor(videoMime, audioMime)
        } catch (t: Throwable) {
            null
        } finally {
            runCatching { videoExtractor.release() }
            runCatching { audioExtractor.release() }
        }
    }

    private fun firstMime(extractor: MediaExtractor, prefix: String): String? =
        (0 until extractor.trackCount).firstOrNull { index ->
            extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith(prefix) == true
        }?.let { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME) }

    private fun muxTracks(video: File, audio: File, output: File, outputFormat: Int): Boolean {
        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        return try {
            videoExtractor.setDataSource(video.absolutePath)
            audioExtractor.setDataSource(audio.absolutePath)

            val videoTrack = (0 until videoExtractor.trackCount).firstOrNull { index ->
                videoExtractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("video/") == true
            } ?: return false
            val audioTrack = (0 until audioExtractor.trackCount).firstOrNull { index ->
                audioExtractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: return false

            val videoFormat = videoExtractor.getTrackFormat(videoTrack)
            val audioFormat = audioExtractor.getTrackFormat(audioTrack)
            val supported = containerFor(
                videoFormat.getString(MediaFormat.KEY_MIME).orEmpty(),
                audioFormat.getString(MediaFormat.KEY_MIME).orEmpty(),
            )
            if (supported == null || supported.format != outputFormat) return false

            muxer = MediaMuxer(output.absolutePath, outputFormat)
            val outVideo = muxer.addTrack(videoFormat)
            val outAudio = muxer.addTrack(audioFormat)
            muxer.start()

            val buffer = ByteBuffer.allocateDirect(1 shl 20)
            val info = android.media.MediaCodec.BufferInfo()

            videoExtractor.selectTrack(videoTrack)
            while (true) {
                buffer.clear()
                val size = videoExtractor.readSampleData(buffer, 0)
                if (size < 0) break
                info.set(0, size, videoExtractor.sampleTime, videoExtractor.sampleFlags)
                muxer.writeSampleData(outVideo, buffer, info)
                videoExtractor.advance()
            }

            audioExtractor.selectTrack(audioTrack)
            while (true) {
                buffer.clear()
                val size = audioExtractor.readSampleData(buffer, 0)
                if (size < 0) break
                info.set(0, size, audioExtractor.sampleTime, audioExtractor.sampleFlags)
                muxer.writeSampleData(outAudio, buffer, info)
                audioExtractor.advance()
            }

            muxer.stop()
            output.length() > 0
        } catch (t: Throwable) {
            runCatching { muxer?.stop() }
            false
        } finally {
            runCatching { muxer?.release() }
            runCatching { videoExtractor.release() }
            runCatching { audioExtractor.release() }
        }
    }

    private suspend fun publish(
        context: Context,
        item: YouTubeItem,
        option: DownloadOption,
        isAudio: Boolean,
        album: String,
        file: File,
        dao: com.mohamedaminelouati.oplayer.data.AppDao,
    ) {
        val suffix = if (option.audioUrl != null && !isAudio) "mp4" else option.suffix
        val mime = if (option.audioUrl != null && !isAudio) "video/mp4" else option.mime
        val baseName = sanitize(item.title)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val collection = if (isAudio) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$baseName.$suffix")
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, if (isAudio) AUDIO_FOLDER else VIDEO_FOLDER)
                put(MediaStore.MediaColumns.TITLE, item.title)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
                if (isAudio) {
                    put(MediaStore.Audio.Media.ARTIST, item.channel.ifBlank { album })
                    put(MediaStore.Audio.Media.ALBUM, album)
                    put(MediaStore.Audio.Media.IS_MUSIC, 1)
                }
            }
            val uri = context.contentResolver.insert(collection, values)
                ?: throw IOException("No se pudo crear el archivo")
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out, 128 * 1024) }
                } ?: throw IOException("No se pudo abrir el archivo")
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            } catch (t: Throwable) {
                runCatching { context.contentResolver.delete(uri, null, null) }
                throw t
            }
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
            val target = uniqueFile(dir, baseName, suffix)
            file.inputStream().use { input ->
                target.outputStream().use { out -> input.copyTo(out, 128 * 1024) }
            }
            MediaScannerConnection.scanFile(context, arrayOf(target.absolutePath), arrayOf(mime)) { _, scanned ->
                scope.launch {
                    dao.insertDownloadedMedia(
                        DownloadedMedia(
                            uri = (scanned ?: Uri.fromFile(target)).toString(),
                            videoId = item.videoId,
                            title = item.title,
                            channel = item.channel,
                            thumbnailUrl = item.thumbnailUrl,
                            kind = if (isAudio) "audio" else "video",
                        ),
                    )
                }
            }
        }
    }

    private fun uniqueFile(dir: File, base: String, suffix: String): File {
        var candidate = File(dir, "$base.$suffix")
        var index = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base ($index).$suffix")
            index++
        }
        return candidate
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
