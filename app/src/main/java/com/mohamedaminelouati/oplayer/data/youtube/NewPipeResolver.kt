package com.mohamedaminelouati.oplayer.data.youtube

import okhttp3.OkHttpClient
import okhttp3.Request as OkRequest
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as ExtractorRequest
import org.schabi.newpipe.extractor.downloader.Response as ExtractorResponse
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization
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
                val progressive = extractor.videoStreams
                    .filter { it.content.isNotBlank() }
                    .maxByOrNull { heightOf(it.resolution) }
                progressive?.content ?: extractor.videoOnlyStreams
                    .filter { it.content.isNotBlank() }
                    .maxByOrNull { heightOf(it.resolution) }
                    ?.content
            }

            if (content.isNullOrBlank()) {
                StreamResult.Failure("YouTube no ofreció un formato reproducible")
            } else {
                StreamResult.Success(content, false)
            }
        } catch (t: Throwable) {
            StreamResult.Failure(t.message ?: "No se pudo resolver el vídeo")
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
