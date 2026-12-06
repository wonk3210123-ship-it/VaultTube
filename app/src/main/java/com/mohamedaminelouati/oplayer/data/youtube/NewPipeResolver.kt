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

            val audio = extractor.audioStreams
                .filter { it.content.isNotBlank() }
                .maxByOrNull { it.averageBitrate }
                ?.content
            val progressive = extractor.videoStreams
                .filter { it.content.isNotBlank() }
                .maxByOrNull { heightOf(it.resolution) }
                ?.content
            val videoOnly = extractor.videoOnlyStreams
                .filter { it.content.isNotBlank() }
                .maxByOrNull { heightOf(it.resolution) }
                ?.content

            when {
                audioOnly && !audio.isNullOrBlank() ->
                    StreamResult.Success(audio, false)

                !progressive.isNullOrBlank() ->
                    StreamResult.Success(progressive, false)

                !videoOnly.isNullOrBlank() && !audio.isNullOrBlank() ->
                    StreamResult.Merged(videoOnly, audio)

                !audio.isNullOrBlank() ->
                    StreamResult.Success(audio, false, audioOnlyFallback = true)

                else -> StreamResult.Failure("Este vídeo no ofrece un formato reproducible")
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

        val audioStreams = extractor.audioStreams.filter { it.content.isNotBlank() }
        val durationSeconds = extractor.length.coerceAtLeast(0L)
        val muxAudioMp4 = audioStreams
            .filter { isMp4(it.format?.suffix, it.format?.mimeType) }
            .maxByOrNull { it.averageBitrate }
        val muxAudioWebm = audioStreams
            .filter { isWebm(it.format?.suffix, it.format?.mimeType) }
            .maxByOrNull { it.averageBitrate }

        val progressive = extractor.videoStreams.filter { it.content.isNotBlank() }
        val videoOnly = extractor.videoOnlyStreams.filter { it.content.isNotBlank() }

        val byHeight = LinkedHashMap<Int, DownloadOption>()
        progressive.forEach { stream ->
            val height = heightOf(stream.resolution)
            if (height in 144..4320) {
                byHeight[height] = DownloadOption(
                    kind = DownloadKind.VIDEO,
                    label = videoLabel(height),
                    url = stream.content,
                    suffix = stream.format?.suffix ?: "mp4",
                    mime = stream.format?.mimeType ?: "video/mp4",
                    height = height,
                    codec = stream.format?.suffix,
                    estimatedBytes = estimateBytes(stream.averageBitrate, durationSeconds),
                )
            }
        }
        videoOnly
            .filter { heightOf(it.resolution) in 144..4320 }
            .sortedByDescending { it.format?.mimeType == "video/mp4" }
            .forEach { stream ->
                val height = heightOf(stream.resolution)
                if (byHeight[height] != null) return@forEach
                val suffix = stream.format?.suffix
                val mime = stream.format?.mimeType
                val audio = when {
                    isMp4(suffix, mime) -> muxAudioMp4
                    isWebm(suffix, mime) -> muxAudioWebm
                    else -> null
                } ?: return@forEach
                byHeight[height] = DownloadOption(
                    kind = DownloadKind.VIDEO,
                    label = videoLabel(height),
                    url = stream.content,
                    suffix = suffix ?: "mp4",
                    mime = mime ?: "video/mp4",
                    audioUrl = audio.content,
                    audioSuffix = audio.format?.suffix ?: if (isMp4(suffix, mime)) "m4a" else "webm",
                    height = height,
                    codec = suffix,
                    estimatedBytes = estimateBytes(stream.averageBitrate, durationSeconds) +
                        estimateBytes(audio.averageBitrate, durationSeconds),
                )
            }

        val videos = byHeight.values.sortedByDescending { it.height }
        val audios = audioStreams
            .distinctBy { it.averageBitrate }
            .sortedByDescending { it.averageBitrate }
            .map { stream ->
                DownloadOption(
                    kind = DownloadKind.AUDIO,
                    label = "Audio ${stream.averageBitrate} kbps · ${stream.format?.suffix ?: "m4a"}",
                    url = stream.content,
                    suffix = stream.format?.suffix ?: "m4a",
                    mime = stream.format?.mimeType ?: "audio/mp4",
                    estimatedBytes = estimateBytes(stream.averageBitrate, durationSeconds),
                )
            }

        return videos + audios
    }

    private fun isMp4(suffix: String?, mime: String?): Boolean =
        suffix == "mp4" || suffix == "m4a" || mime == "video/mp4" || mime == "audio/mp4"

    private fun isWebm(suffix: String?, mime: String?): Boolean =
        suffix == "webm" || mime?.contains("webm") == true

    private fun videoLabel(height: Int): String = when {
        height >= 2160 -> "Vídeo 4K ($height p)"
        height >= 1440 -> "Vídeo 2K ($height p)"
        else -> "Vídeo ${height}p"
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

    /** Peso aproximado: bitrate medio (kbps) por la duración. */
    private fun estimateBytes(bitrateKbps: Int, durationSeconds: Long): Long {
        if (bitrateKbps <= 0 || durationSeconds <= 0) return 0L
        return bitrateKbps.toLong() * 1000L / 8L * durationSeconds
    }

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
