package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerTubeParserTest {

    @Test
    fun `parsea richGrid con richItemRenderer y videoRenderer`() {
        val json = """
            {"richItemRenderer":{"content":{"videoRenderer":{
              "videoId":"abc123",
              "title":{"runs":[{"text":"Vídeo de prueba"}]},
              "ownerText":{"runs":[{"text":"Canal X","navigationEndpoint":{"browseEndpoint":{"browseId":"UC123"}}}]},
              "thumbnail":{"thumbnails":[{"url":"https://img/1.jpg"}]},
              "lengthText":{"simpleText":"10:05"}
            }}}}
        """.trimIndent()

        val shelves = InnerTubeClient.parseShelvesForTest(json)
        assertEquals(1, shelves.size)
        assertEquals(1, shelves.first().items.size)
        val item = shelves.first().items.first()
        assertEquals("abc123", item.videoId)
        assertEquals("Vídeo de prueba", item.title)
        assertEquals("Canal X", item.channel)
        assertEquals("UC123", item.channelId)
        assertEquals("10:05", item.duration)
        assertTrue(item.isPlayable)
    }

    @Test
    fun `parsea lockupViewModel del formato nuevo`() {
        val json = """
            {"lockupViewModel":{
              "contentId":"vid999",
              "contentType":"LOCKUP_CONTENT_TYPE_VIDEO",
              "metadata":{"lockupMetadataViewModel":{
                "title":{"content":"Título lockup"},
                "metadata":{"contentMetadataViewModel":{"metadataRows":[{"metadataParts":[
                  {"text":{"content":"Canal Y"}},
                  {"text":{"content":"1,2 M de vistas"}}
                ]}]}}
              }},
              "contentImage":{"thumbnailViewModel":{"image":{"sources":[{"url":"https://img/2.jpg"}]}}}
            }}
        """.trimIndent()

        val items = InnerTubeClient.parseItemsForTest(json)
        assertEquals(1, items.size)
        val item = items.first()
        assertEquals("vid999", item.videoId)
        assertEquals("Título lockup", item.title)
        assertEquals("https://img/2.jpg", item.thumbnailUrl)
        assertEquals("Canal Y", item.channel)
    }

    @Test
    fun `parsea albumes y artistas de YouTube Music`() {
        val json = """
            {"musicCarouselShelfRenderer":{
              "header":{"musicCarouselShelfBasicHeaderRenderer":{"title":{"runs":[{"text":"Álbumes"}]}}},
              "contents":[
                {"musicTwoRowItemRenderer":{
                  "title":{"runs":[{"text":"Álbum 1"}]},
                  "subtitle":{"runs":[{"text":"Artista 1"}]},
                  "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[{"url":"https://img/a.jpg"}]}}},
                  "navigationEndpoint":{"browseEndpoint":{"browseId":"OLAK5uy_abc"}}
                }},
                {"musicTwoRowItemRenderer":{
                  "title":{"runs":[{"text":"Artista 1"}]},
                  "subtitle":{"runs":[{"text":"Artista"}]},
                  "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[{"url":"https://img/b.jpg"}]}}},
                  "navigationEndpoint":{"browseEndpoint":{"browseId":"UCartist"}}
                }}
              ]
            }}
        """.trimIndent()

        val shelves = InnerTubeClient.parseShelvesForTest(json)
        assertEquals(1, shelves.size)
        assertEquals("Álbumes", shelves.first().title)
        assertEquals(2, shelves.first().items.size)
        assertEquals(YouTubeKind.ALBUM, shelves.first().items[0].kind)
        assertEquals("OLAK5uy_abc", shelves.first().items[0].browseId)
        assertEquals(YouTubeKind.ARTIST, shelves.first().items[1].kind)
        assertEquals("UCartist", shelves.first().items[1].browseId)
    }

    @Test
    fun `parsea canciones de musicResponsiveListItemRenderer`() {
        val json = """
            {"musicShelfRenderer":{
              "title":{"runs":[{"text":"Canciones"}]},
              "contents":[{"musicResponsiveListItemRenderer":{
                "flexColumns":[
                  {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Canción 1"}]}}},
                  {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Cantante"}]}}}
                ],
                "fixedColumns":[{"musicResponsiveListItemFixedColumnRenderer":{"text":{"runs":[{"text":"3:21"}]}}}],
                "thumbnail":{"musicThumbnailRenderer":{"thumbnail":{"thumbnails":[{"url":"https://img/c.jpg"}]}}},
                "overlay":{"musicItemThumbnailOverlayRenderer":{"content":{"musicPlayButtonRenderer":{"playNavigationEndpoint":{"watchEndpoint":{"videoId":"song123"}}}}}}
              }}]
            }}
        """.trimIndent()

        val shelves = InnerTubeClient.parseShelvesForTest(json)
        assertEquals(1, shelves.size)
        val item = shelves.first().items.first()
        assertEquals("song123", item.videoId)
        assertEquals("Canción 1", item.title)
        assertEquals("Cantante", item.channel)
        assertEquals(YouTubeKind.SONG, item.kind)
        assertTrue(item.isPlayable)
    }

    @Test
    fun `musicOnlyItems descarta tarjetas de video y conserva canciones`() {
        val items = listOf(
            YouTubeItem("v1", "Video suelto", "", null, null, kind = YouTubeKind.VIDEO),
            YouTubeItem("s1", "Canción", "", null, null, kind = YouTubeKind.SONG),
            YouTubeItem("a1", "Álbum", "", null, null, kind = YouTubeKind.ALBUM, browseId = "OLAK5uy_a1"),
        )

        val music = items.musicOnlyItems()

        assertEquals(listOf("s1", "a1"), music.map { it.videoId })
    }

    @Test
    fun `musicOnlyShelves elimina estantes que quedan sin musica`() {
        val shelves = listOf(
            YouTubeShelf("Solo videos", listOf(YouTubeItem("v1", "Video", "", null, null, kind = YouTubeKind.VIDEO))),
            YouTubeShelf("Mix", listOf(YouTubeItem("s1", "Canción", "", null, null, kind = YouTubeKind.SONG))),
        )

        val music = shelves.musicOnlyShelves()

        assertEquals(1, music.size)
        assertEquals("Mix", music.first().title)
        assertEquals(listOf("s1"), music.first().items.map { it.videoId })
    }
}
