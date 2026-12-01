package com.myowntrip.app.data.cover

import com.myowntrip.app.data.local.dao.TripDao
import com.myowntrip.app.domain.cover.DestinationCoverRepository
import com.myowntrip.app.domain.model.Trip
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DestinationCoverRepositoryImpl @Inject constructor(
  private val remote: WikimediaDestinationCoverRemoteDataSource,
  private val fileStore: DestinationCoverFileStore,
  private val tripDao: TripDao,
) : DestinationCoverRepository {

  override suspend fun lookupPreviewImage(destination: String): String? {
    val trimmed = destination.trim()
    if (trimmed.isEmpty()) return null
    val cacheKey = DestinationCoverNormalizer.cacheKey(trimmed)
    fileStore.existingPath(cacheKey)?.let { return it }
    return remote.findThumbnailUrl(trimmed)
  }

  override suspend fun attachCoverToTrip(tripId: String, destination: String) {
    val trimmed = destination.trim()
    if (trimmed.isEmpty()) return
    val localPath = resolveLocalPath(trimmed) ?: return
    tripDao.updateCoverPhoto(tripId, localPath)
  }

  override fun shouldRefreshCover(trip: Trip, searchCity: String): Boolean {
    val trimmed = searchCity.trim()
    if (trimmed.isEmpty()) return false
    val canonical = fileStore.existingPath(DestinationCoverNormalizer.cacheKey(trimmed))
    val current = trip.coverPhoto
    if (current.isNullOrBlank()) return true
    if (!File(current).isFile) return true
    return current != canonical
  }

  override suspend fun ensureCoversForTrips(trips: List<Trip>) {
    trips
      .filter { trip ->
        val city = com.myowntrip.app.ui.util.pickCoverDestination(emptyList(), trip.destination)
          ?: trip.destination
        shouldRefreshCover(trip, city)
      }
      .forEach { trip ->
        val city = com.myowntrip.app.ui.util.pickCoverDestination(emptyList(), trip.destination)
          ?: trip.destination
        attachCoverToTrip(trip.id, city)
      }
  }

  private suspend fun resolveLocalPath(destination: String): String? {
    val cacheKey = DestinationCoverNormalizer.cacheKey(destination)
    fileStore.existingPath(cacheKey)?.let { return it }
    val remoteUrl = remote.findThumbnailUrl(destination) ?: return null
    return fileStore.download(cacheKey, remoteUrl)
  }
}
