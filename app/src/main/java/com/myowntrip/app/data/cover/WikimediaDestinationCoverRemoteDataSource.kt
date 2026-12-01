package com.myowntrip.app.data.cover

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wikimedia Commons — sin API key; requiere User-Agent identificable.
 * Prefiere fotografías reales del lugar; penaliza grabados, mapas e ilustraciones en el título del archivo.
 *
 * @see <a href="https://foundation.wikimedia.org/wiki/Policy:Wikimedia_Foundation_User-Agent_Policy">User-Agent policy</a>
 */
@Singleton
class WikimediaDestinationCoverRemoteDataSource @Inject constructor() {

  private val client = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()

  suspend fun findThumbnailUrl(destination: String): String? = withContext(Dispatchers.IO) {
    val dest = destination.trim()
    if (dest.isEmpty()) return@withContext null
    for (search in searchQueriesFor(dest)) {
      val json = fetchSearchJson(search) ?: continue
      pickBestThumbnail(parsePageHits(json))?.let { return@withContext it }
    }
    null
  }

  private fun fetchSearchJson(gsrsearch: String): String? {
    val url = buildString {
      append("https://commons.wikimedia.org/w/api.php?")
      append("action=query&format=json&origin=*")
      append("&generator=search&gsrnamespace=6")
      append("&gsrsearch=").append(URLEncoder.encode(gsrsearch, Charsets.UTF_8))
      append("&gsrlimit=").append(RESULT_LIMIT)
      append("&prop=pageimages&piprop=thumbnail&pithumbsize=800")
    }
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", USER_AGENT)
      .get()
      .build()
    client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) return null
      return response.body?.string()?.takeIf { it.isNotBlank() }
    }
  }

  internal fun parseThumbnailUrl(json: String): String? =
    pickBestThumbnail(parsePageHits(json))

  companion object {
    private const val RESULT_LIMIT = 18
    private const val THUMBNAIL_SOURCE_KEY = """"source":"""
    const val USER_AGENT = "MyOwnTrip/0.1 (Android; travel app; offline-first)"

    internal fun searchQueriesFor(destination: String): List<String> = listOf(
      "\"$destination\" skyline photograph",
      "\"$destination\" cityscape photograph",
      "$destination city panorama",
      "$destination old town photograph",
      "$destination city travel",
    )

    private val TITLE_PENALTIES = listOf(
      "engraving", "engraved", "etching", "lithograph", "woodcut", "copperplate",
      "illustration", "drawing", "sketch", "painting", "watercolor", "poster",
      "map", "locator", "diagram", "chart", "plan of", "floor plan",
      "coat of arms", "emblem", "flag", "logo", "seal of", "stamp", "coin",
      "historic print", "antique print", "old print", "facsimile",
      "svg", "vector", "icon", "pictogram", "cartoon", "caricature",
      "postcard", "curiosity card",
    )

    private val TITLE_BONUSES = listOf(
      "photograph", "photo", "panorama", "panoramic", "skyline", "cityscape",
      "aerial view", "drone", "street view", "downtown", "view of",
    )

    internal fun parsePageHits(json: String): List<WikimediaPageHit> {
      val hits = mutableListOf<WikimediaPageHit>()
      var index = 0
      while (true) {
        val titleKey = json.indexOf("\"title\"", index)
        if (titleKey < 0) break
        val titleStart = json.indexOf('"', titleKey + 7) + 1
        if (titleStart <= 0) break
        val titleEnd = json.indexOf('"', titleStart)
        if (titleEnd < 0) break
        val title = json.substring(titleStart, titleEnd)
        val blockEnd = json.indexOf("\"title\"", titleEnd).let { if (it < 0) json.length else it }
        val block = json.substring(titleEnd, blockEnd)
        val thumb = parseFirstThumbnailSource(block)
        if (title.startsWith("File:", ignoreCase = true)) {
          hits.add(WikimediaPageHit(title = title, thumbnailUrl = thumb))
        }
        index = titleEnd + 1
      }
      return hits
    }

    private fun parseFirstThumbnailSource(fragment: String): String? {
      val sourceIndex = fragment.indexOf(THUMBNAIL_SOURCE_KEY)
      if (sourceIndex < 0) return null
      val valueStart = fragment.indexOf('"', sourceIndex + THUMBNAIL_SOURCE_KEY.length) + 1
      if (valueStart <= 0) return null
      val valueEnd = fragment.indexOf('"', valueStart)
      if (valueEnd < 0) return null
      return fragment.substring(valueStart, valueEnd).takeIf { it.isNotBlank() }
    }

    internal fun scoreTitle(title: String): Int {
      val t = title.lowercase()
      var score = 0
      TITLE_PENALTIES.forEach { if (t.contains(it)) score -= 40 }
      TITLE_BONUSES.forEach { if (t.contains(it)) score += 12 }
      when {
        t.endsWith(".svg") || t.contains(".svg?") -> score -= 120
        t.contains(".tif") || t.contains(".tiff") -> score -= 8
        t.contains(".jpg") || t.contains(".jpeg") -> score += 8
        t.contains(".png") && !t.contains("map") -> score += 4
      }
      return score
    }

    internal fun pickBestCover(hits: List<WikimediaPageHit>): WikimediaPageHit? =
      hits
        .filter { !it.thumbnailUrl.isNullOrBlank() }
        .filter { scoreTitle(it.title) >= MIN_ACCEPTABLE_SCORE }
        .maxWithOrNull(compareBy<WikimediaPageHit> { scoreTitle(it.title) }.thenBy { it.title })

    internal fun pickBestThumbnail(hits: List<WikimediaPageHit>): String? {
      pickBestCover(hits)?.thumbnailUrl?.let { return it }
      // Respaldo: mejor puntuación aunque esté por debajo del umbral (evita sin portada).
      return hits
        .filter { !it.thumbnailUrl.isNullOrBlank() }
        .maxByOrNull { scoreTitle(it.title) }
        ?.thumbnailUrl
    }

    private const val MIN_ACCEPTABLE_SCORE = 0
  }
}

internal data class WikimediaPageHit(
  val title: String,
  val thumbnailUrl: String?,
)