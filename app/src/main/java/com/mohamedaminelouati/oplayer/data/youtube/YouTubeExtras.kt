package com.mohamedaminelouati.oplayer.data.youtube

import android.util.Xml
import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.concurrent.TimeUnit

/** Likes y dislikes de un vídeo. YouTube ya no publica el dislike. */
data class VideoStats(
    val likes: Long? = null,
    val dislikes: Long? = null,
    val views: Long? = null,
)

object VideoStatsClient {

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun fetch(videoId: String): VideoStats? = try {
        val request = Request.Builder()
            .url("https://returnyoutubedislikeapi.com/votes?videoId=$videoId")
            .header("User-Agent", "VaultTube/1.2")
            .build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val json = JsonParser.parseString(response.body?.string().orEmpty()).asJsonObject
            VideoStats(
                likes = json.get("likes")?.takeIf { it.isJsonPrimitive }?.asLong,
                dislikes = json.get("dislikes")?.takeIf { it.isJsonPrimitive }?.asLong,
                views = json.get("viewCount")?.takeIf { it.isJsonPrimitive }?.asLong,
            )
        }
    } catch (t: Throwable) {
        null
    }
}

/** Últimos vídeos de un canal desde su feed RSS público. */
object ChannelFeedClient {

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun latestVideos(channelId: String, limit: Int = 5): List<YouTubeItem> = try {
        val request = Request.Builder()
            .url("https://www.youtube.com/feeds/videos.xml?channel_id=$channelId")
            .header("User-Agent", "Mozilla/5.0")
            .build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            parseFeed(response.body?.string().orEmpty(), limit)
        }
    } catch (t: Throwable) {
        emptyList()
    }

    private fun parseFeed(xml: String, limit: Int): List<YouTubeItem> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val items = mutableListOf<YouTubeItem>()
        var channelName = ""
        var videoId: String? = null
        var title: String? = null
        var thumbnail: String? = null
        var insideEntry = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && items.size < limit) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "entry" -> {
                            insideEntry = true
                            videoId = null
                            title = null
                            thumbnail = null
                        }
                        "author" -> if (!insideEntry) channelName = ""
                        "name" -> if (!insideEntry) channelName = parser.nextText().orEmpty()
                        "videoId" -> if (insideEntry) videoId = parser.nextText().orEmpty()
                        "title" -> if (insideEntry) title = parser.nextText().orEmpty()
                        "thumbnail" -> if (insideEntry) thumbnail = parser.getAttributeValue(null, "url")
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry") {
                        insideEntry = false
                        val id = videoId
                        if (!id.isNullOrBlank()) {
                            items.add(
                                YouTubeItem(
                                    videoId = id,
                                    title = title.orEmpty(),
                                    channel = channelName,
                                    thumbnailUrl = thumbnail,
                                    duration = null,
                                ),
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return items
    }
}
