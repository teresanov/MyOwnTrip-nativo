package com.myowntrip.app.data.repository

import com.myowntrip.app.data.local.dao.PackingCheckDao
import com.myowntrip.app.data.local.dao.PackingItemDao
import com.myowntrip.app.data.local.dao.TripStopDao
import com.myowntrip.app.data.local.toDomain
import com.myowntrip.app.data.local.toEntity
import com.myowntrip.app.domain.model.PackingCheck
import com.myowntrip.app.domain.model.PackingItem
import com.myowntrip.app.domain.model.PackingRow
import com.myowntrip.app.domain.model.TripStop
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class PackingRepository @Inject constructor(
  private val tripStopDao: TripStopDao,
  private val packingItemDao: PackingItemDao,
  private val packingCheckDao: PackingCheckDao,
) {
  fun observeStops(tripId: String): Flow<List<TripStop>> =
    tripStopDao.observeByTrip(tripId).map { list -> list.map { it.toDomain() } }

  fun observeItems(tripId: String): Flow<List<PackingItem>> =
    packingItemDao.observeByTrip(tripId).map { list -> list.map { it.toDomain() } }

  fun observeRows(tripId: String, tripStopId: String): Flow<List<PackingRow>> =
    combine(
      observeItems(tripId),
      packingCheckDao.observeByStop(tripStopId).map { checks -> checks.map { it.toDomain() } },
    ) { items, checks ->
      val checkedByItem = checks.associateBy { it.packingItemId }
      items.map { item ->
        PackingRow(
          item = item,
          isChecked = checkedByItem[item.id]?.isChecked == true,
        )
      }
    }

  suspend fun ensureStopsForTrip(tripId: String, primaryDestination: String) {
    if (tripStopDao.countForTrip(tripId) == 0) {
      insertStop(tripId, primaryDestination.trim().ifBlank { "Destino" }, sortOrder = 0)
    }
  }

  suspend fun syncSingleStopName(tripId: String, destination: String) {
    val stops = tripStopDao.getByTrip(tripId)
    if (stops.size == 1) {
      val only = stops.first()
      tripStopDao.insert(only.copy(name = destination.trim().ifBlank { only.name }))
    }
  }

  suspend fun insertStop(tripId: String, name: String, sortOrder: Int? = null): String {
    val order = sortOrder ?: (tripStopDao.getByTrip(tripId).maxOfOrNull { it.sortOrder }?.plus(1) ?: 0)
    val stopId = UUID.randomUUID().toString()
    tripStopDao.insert(
      TripStop(id = stopId, tripId = tripId, name = name.trim(), sortOrder = order).toEntity(),
    )
    ensureChecksForStop(stopId, tripId)
    return stopId
  }

  suspend fun addItem(tripId: String, label: String): String {
    val trimmed = label.trim()
    require(trimmed.isNotEmpty())
    val nextOrder = packingItemDao.maxSortOrder(tripId) + 1
    val itemId = UUID.randomUUID().toString()
    packingItemDao.insert(
      PackingItem(id = itemId, tripId = tripId, label = trimmed, sortOrder = nextOrder).toEntity(),
    )
    tripStopDao.getByTrip(tripId).forEach { stop ->
      packingCheckDao.insert(
        PackingCheck(tripStopId = stop.id, packingItemId = itemId, isChecked = false, checkedAt = null).toEntity(),
      )
    }
    return itemId
  }

  suspend fun setChecked(tripStopId: String, packingItemId: String, checked: Boolean) {
    packingCheckDao.insert(
      PackingCheck(
        tripStopId = tripStopId,
        packingItemId = packingItemId,
        isChecked = checked,
        checkedAt = if (checked) System.currentTimeMillis() else null,
      ).toEntity(),
    )
  }

  suspend fun setAllCheckedForStop(tripStopId: String, tripId: String, checked: Boolean) {
    ensureChecksForStop(tripStopId, tripId)
    packingCheckDao.updateAllForStop(
      tripStopId,
      checked,
      if (checked) System.currentTimeMillis() else null,
    )
  }

  suspend fun deleteItem(itemId: String) {
    packingItemDao.deleteById(itemId)
  }

  private suspend fun ensureChecksForStop(stopId: String, tripId: String) {
    val items = packingItemDao.getByTrip(tripId)
    val existing = packingCheckDao.getByStop(stopId).map { it.packingItemId }.toSet()
    items.filter { it.id !in existing }.forEach { item ->
      packingCheckDao.insert(
        PackingCheck(
          tripStopId = stopId,
          packingItemId = item.id,
          isChecked = false,
          checkedAt = null,
        ).toEntity(),
      )
    }
  }
}