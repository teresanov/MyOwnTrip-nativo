package com.myowntrip.app.ui.util

fun formatTripDestinationDisplay(stopNames: List<String>): String =
  stopNames.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" · ")

fun parseTripDestinationDisplay(destination: String): List<String> {
  val parts = destination.split("·").map { it.trim() }.filter { it.isNotEmpty() }
  return parts.ifEmpty { listOf(destination.trim()).filter { it.isNotEmpty() } }
}

/** Portada del cuaderno: un solo destino, no el resumen multiparada. */
fun pickCoverDestination(stopNames: List<String>, destinationSummary: String): String? {
  val fromStops = stopNames.map { it.trim() }.filter { it.isNotEmpty() }
  val candidates = fromStops.ifEmpty { parseTripDestinationDisplay(destinationSummary) }
  return candidates.randomOrNull()
}