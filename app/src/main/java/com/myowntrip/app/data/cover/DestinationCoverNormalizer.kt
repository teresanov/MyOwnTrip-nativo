package com.myowntrip.app.data.cover

import java.text.Normalizer
import java.util.Locale

object DestinationCoverNormalizer {
  private val Spanish = Locale("es", "ES")

  fun normalize(input: String): String {
    val trimmed = input.trim().lowercase(Spanish)
    if (trimmed.isEmpty()) return ""
    return Normalizer.normalize(trimmed, Normalizer.Form.NFD)
      .replace(Regex("\\p{M}+"), "")
  }

  /** Sufijo de versión al cambiar criterios de búsqueda en Commons (p. ej. filtrar grabados). */
  private const val CACHE_KEY_VERSION = "v2_photo"

  fun cacheKey(destination: String): String {
    val slug = normalize(destination).replace(Regex("[^a-z0-9]+"), "_").take(48)
    return "${CACHE_KEY_VERSION}_$slug"
  }
}
