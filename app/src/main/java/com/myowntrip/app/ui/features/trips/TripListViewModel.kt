package com.myowntrip.app.ui.features.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myowntrip.app.BuildConfig
import com.myowntrip.app.data.demo.PastTripsDemoLoader
import com.myowntrip.app.data.repository.AppDataRepository
import com.myowntrip.app.data.repository.PendingDeletions
import com.myowntrip.app.data.repository.TripRepository
import com.myowntrip.app.domain.cover.DestinationCoverRepository
import com.myowntrip.app.domain.model.Trip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TripListUiState(
  val trips: List<Trip> = emptyList(),
  val searchQuery: String = "",
  val filterPhase: TripFilterPhase = TripFilterPhase.All,
  val sortOrder: TripSortOrder = TripSortOrder.DateUpcoming,
  val filterMenuExpanded: Boolean = false,
)

@HiltViewModel
class TripListViewModel @Inject constructor(
  private val tripRepository: TripRepository,
  private val appDataRepository: AppDataRepository,
  private val destinationCoverRepository: DestinationCoverRepository,
  private val pastTripsDemoLoader: PastTripsDemoLoader,
  private val pendingDeletions: PendingDeletions,
) : ViewModel() {
  private val controls = MutableStateFlow(
    TripListUiState(),
  )

  val uiState: StateFlow<TripListUiState> = combine(
    tripRepository.observeTrips(),
    controls,
    pendingDeletions.hidden,
  ) { trips, state, hidden ->
    state.copy(trips = trips.filterNot { it.id in hidden })
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripListUiState())

  init {
    if (BuildConfig.DEBUG) {
      viewModelScope.launch {
        pastTripsDemoLoader.seedIfAbsent()
      }
    }
    viewModelScope.launch {
      uiState
        .map { it.trips }
        .distinctUntilChanged()
        .collect { trips ->
          trips
            .filter { trip ->
              val city = com.myowntrip.app.ui.util.pickCoverDestination(
                emptyList(),
                trip.destination,
              ) ?: trip.destination
              destinationCoverRepository.shouldRefreshCover(trip, city)
            }
            .forEach { trip ->
              launch {
                runCatching {
                  val city = com.myowntrip.app.ui.util.pickCoverDestination(
                    emptyList(),
                    trip.destination,
                  ) ?: trip.destination
                  destinationCoverRepository.attachCoverToTrip(trip.id, city)
                }
              }
            }
        }
    }
  }

  fun onSearchQueryChange(query: String) {
    controls.update { it.copy(searchQuery = query) }
  }

  fun onFilterPhaseChange(phase: TripFilterPhase) {
    controls.update { it.copy(filterPhase = phase, filterMenuExpanded = false) }
  }

  fun onSortOrderChange(order: TripSortOrder) {
    controls.update { it.copy(sortOrder = order, filterMenuExpanded = false) }
  }

  fun onFilterMenuExpandedChange(expanded: Boolean) {
    controls.update { it.copy(filterMenuExpanded = expanded) }
  }

  fun resolveJournalDayId(
    tripId: String,
    today: LocalDate = LocalDate.now(),
    onResult: (String?) -> Unit,
  ) {
    viewModelScope.launch {
      onResult(tripRepository.defaultJournalDayId(tripId, today))
    }
  }

  fun clearAllUserData(onDone: () -> Unit) {
    viewModelScope.launch {
      appDataRepository.clearAllUserData()
      controls.value = TripListUiState()
      onDone()
    }
  }

  fun archiveTrip(tripId: String, onArchived: (String) -> Unit) {
    viewModelScope.launch {
      val trip = tripRepository.getTrip(tripId) ?: return@launch
      tripRepository.archiveTrip(tripId)
      onArchived(trip.name)
    }
  }

  fun unarchiveTrip(tripId: String) {
    viewModelScope.launch {
      tripRepository.unarchiveTrip(tripId)
    }
  }

  /** Oculta el viaje al momento; se borra de verdad en [confirmDeleteTrip] (sin «Deshacer»). */
  fun deleteTrip(tripId: String) {
    pendingDeletions.hide(tripId) { tripRepository.deleteTrip(tripId) }
  }

  fun undoDeleteTrip(tripId: String) = pendingDeletions.undo(tripId)

  fun confirmDeleteTrip(tripId: String) = pendingDeletions.commit(tripId)

  fun seedPastDemoTrips(onResult: (String) -> Unit) {
    if (!BuildConfig.DEBUG) return
    viewModelScope.launch {
      val result = pastTripsDemoLoader.seed(force = false)
      onResult(result.message)
    }
  }
}
