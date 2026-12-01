package com.myowntrip.app.data.cover

import com.myowntrip.app.data.cover.WikimediaDestinationCoverRemoteDataSource.Companion.pickBestThumbnail
import com.myowntrip.app.data.cover.WikimediaDestinationCoverRemoteDataSource.Companion.parsePageHits
import com.myowntrip.app.data.cover.WikimediaDestinationCoverRemoteDataSource.Companion.scoreTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WikimediaDestinationCoverRemoteDataSourceTest {

  private val dataSource = WikimediaDestinationCoverRemoteDataSource()

  @Test
  fun `parse thumbnail from wikimedia response`() {
    val json = sampleJson(
      "File:Example.jpg" to "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Example.jpg/800px-Example.jpg",
    )
    assertEquals(
      "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Example.jpg/800px-Example.jpg",
      dataSource.parseThumbnailUrl(json),
    )
  }

  @Test
  fun `parse returns null on empty pages`() {
    assertNull(dataSource.parseThumbnailUrl("""{"query":{"pages":{}}}"""))
  }

  @Test
  fun `prefers photograph over engraving when both have thumbnails`() {
    val json = sampleJson(
      "File:Vienna city engraving 1850.jpg" to "https://example.org/engraving.jpg",
      "File:Vienna skyline photograph.jpg" to "https://example.org/photo.jpg",
    )
    assertEquals("https://example.org/photo.jpg", pickBestThumbnail(parsePageHits(json)))
  }

  @Test
  fun `prefers cityscape over map`() {
    val json = sampleJson(
      "File:Map of Salzburg.svg" to "https://example.org/map.svg",
      "File:Salzburg old town cityscape.jpg" to "https://example.org/town.jpg",
    )
    assertEquals("https://example.org/town.jpg", pickBestThumbnail(parsePageHits(json)))
  }

  @Test
  fun `scoreTitle penalizes illustration and rewards photograph`() {
    assertTrue(scoreTitle("File:Paris engraving 1800.jpg") < scoreTitle("File:Paris skyline photograph.jpg"))
  }

  private fun sampleJson(vararg files: Pair<String, String>): String {
    val pages = files.mapIndexed { index, (title, source) ->
      """
        "$index": {
          "title": "$title",
          "thumbnail": {
            "source": "$source"
          }
        }
      """.trimIndent()
    }.joinToString(",\n")
    return """
      {
        "query": {
          "pages": {
            $pages
          }
        }
      }
    """.trimIndent()
  }
}