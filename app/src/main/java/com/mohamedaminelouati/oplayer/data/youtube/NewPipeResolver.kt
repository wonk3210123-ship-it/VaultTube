package com.mohamedaminelouati.oplayer.data.youtube

import okhttp3.OkHttpClient
import okhttp3.Request as OkRequest
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as ExtractorRequest
import org.schabi.newpipe.extractor.downloader.Response as ExtractorResponse
import org.schabi.newpipe.extractor.kiosk.KioskExtractor
import org.schabi.newpipe.extractor.kiosk.KioskList
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.util.concurrent.TimeUnit

/**
 * Resuelve enlaces de reproducción con NewPipe Extractor (GPL-3.0), que se
 * encarga de las firmas, los tokens y el consentimiento de YouTube. Hablar
 * InnerTube a pelo ya no es suficiente: YouTube exige un token de cliente.
 */
object NewPipeResolver {

    @Volatile
    private var initialized = false

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build()

    fun resolve(videoId: String, audioOnly: Boolean): StreamResult {
        ensureInitialized()
        return try {
            val url = "https://www.youtube.com/watch?v=$videoId"
            val extractor = ServiceList.YouTube.getStreamExtractor(url)
            extractor.fetchPage()

            val content = if (audioOnly) {
                extractor.audioStreams
                    .filter { it.content.isNotBlank() }
                    .maxByOrNull { it.averageBitrate }
                    ?.content
            } else {
                // Solo streams progresivos: incluyen vídeo y audio. Los
                // `videoOnlyStreams` no traen pista de sonido y provocaban
                // vídeos mudos; es mejor avisar que reproducir en silencio.
                extractor.videoStreams
                    .filter { it.content.isNotBlank() }
                    .maxByOrNull { heightOf(it.resolution) }
                    ?.content
            }

            if (content.isNullOrBlank()) {
                StreamResult.Failure("Este vídeo no ofrece un formato con audio")
            } else {
                StreamResult.Success(content, false)
            }
        } catch (t: Throwable) {
            StreamResult.Failure(t.message ?: "No se pudo resolver el vídeo")
        }
    }

    /** Tendencias de YouTube mediante el kiosco de NewPipe. */
    fun trending(): List<YouTubeItem> {
        ensureInitialized()
        val kioskList = ServiceList.YouTube.kioskList
        @Suppress("UNCHECKED_CAST")
        val extractor = kioskList.defaultKioskExtractor as KioskExtractor<StreamInfoItem>
        val page = extractor.initialPage
        return page.items.filterIsInstance<StreamInfoItem>().mapNotNull { item ->
            item.toYouTubeItem()
        }
    }

    /** Vídeos relacionados de un vídeo concreto. */
    fun related(videoId: String): List<YouTubeItem> {
        ensureInitialized()
        return try {
            val extractor = ServiceList.YouTube.getStreamExtractor("https://www.youtube.com/watch?v=$videoId")
            extractor.fetchPage()
            extractor.relatedStreams?.items.orEmpty().mapNotNull { item -> item.toYouTubeItem() }
        } catch (t: Throwable) {
            emptyList()
        }
    }

    private fun StreamInfoItem.toYouTubeItem(): YouTubeItem? {
        val videoId = url.substringAfter("v=", "").substringBefore("&")
        if (videoId.isBlank()) return null
        return YouTubeItem(
            videoId = videoId,
            title = name,
            channel = uploaderName.orEmpty(),
            thumbnailUrl = thumbnails.lastOrNull()?.url,
            duration = formatDuration(duration),
            isShort = duration in 1..60,
        )
    }

    private fun formatDuration(seconds: Long): String? {
        if (seconds <= 0L) return null
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%d:%02d", minutes, secs)
        }
    }

    fun listDownloadOptions(videoId: String): List<DownloadOption> {
        ensureInitialized()
        val url = "https://www.youtube.com/watch?v=$videoId"
        val extractor = ServiceList.YouTube.getStreamExtractor(url)
        extractor.fetchPage()

        val videos = extractor.videoStreams
            .filter { it.content.isNotBlank() }
            .distinctBy { it.resolution }
            .sortedByDescending { heightOf(it.resolution) }
            .map { stream ->
                DownloadOption(
                    kind = DownloadKind.VIDEO,
                    label = "Vídeo ${stream.resolution}",
                    url = stream.content,
                    suffix = stream.format?.suffix ?: "mp4",
                    mime = stream.format?.mimeType ?: "video/mp4",
                )
            }

        val audios = extractor.audioStreams
            .filter { it.content.isNotBlank() }
            .distinctBy { it.averageBitrate }
            .sortedByDescending { it.averageBitrate }
            .map { stream ->
                DownloadOption(
                    kind = DownloadKind.AUDIO,
                    label = "Audio ${stream.averageBitrate} kbps",
                    url = stream.content,
                    suffix = stream.format?.suffix ?: "m4a",
                    mime = stream.format?.mimeType ?: "audio/mp4",
                )
            }

        return videos + audios
    }

    private fun ensureInitialized() {
        if (initialized) return
        synchronized(this) {
            if (!initialized) {
                NewPipe.init(
                    OkHttpDownloader(http),
                    Localization("es", "ES"),
                    ContentCountry("ES"),
                )
                initialized = true
            }
        }
    }

    private fun heightOf(resolution: String): Int =
        resolution.filter { it.isDigit() }.toIntOrNull() ?: 0

    private class OkHttpDownloader(private val client: OkHttpClient) : Downloader() {
        override fun execute(request: ExtractorRequest): ExtractorResponse {
            val builder = OkRequest.Builder().url(request.url())
            request.headers().forEach { (name, values) ->
                values.forEach { value -> builder.addHeader(name, value) }
            }
            val body = request.dataToSend()?.toRequestBody()
            builder.method(request.httpMethod(), body)

            client.newCall(builder.build()).execute().use { response ->
                return ExtractorResponse(
                    response.code,
                    response.message,
                    response.headers.toMultimap(),
                    response.body?.string().orEmpty(),
                    response.request.url.toString(),
                )
            }
        }
    }
}
