package com.myowntrip.app.ui.features.trips

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myowntrip.app.data.repository.PackingRepository
import com.myowntrip.app.data.repository.TripRepository
import com.myowntrip.app.domain.cover.DestinationCoverRepository
import com.myowntrip.app.ui.util.formatTripDestinationDisplay
import com.myowntrip.app.ui.util.parseTripDestinationDisplay
import com.myowntrip.app.ui.util.pickCoverDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EditTripUiState(
  val isLoading: Boolean = true,
  val name: String = "",
  val stopNames: List<String> = listOf(""),
  val startDate: LocalDate = LocalDate.now(),
  val endDate: LocalDate = LocalDate.now().plusDays(6),
  val originalDayCount: Int = 0,
  val nameError: String? = null,
  val stopsError: String? = null,
  val dateError: String? = null,
  val isSaving: Boolean = false,
  val isDeleting: Boolean = false,
) {
  val willShrinkDays: Boolean
    get() = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1 < originalDayCount
}

@HiltViewModel
class EditTripViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val tripRepository: TripRepository,
  private val packingRepository: PackingRepository,
  private val destinationCoverRepository: DestinationCoverRepository,
) : ViewModel() {
  private val tripId: String = checkNotNull(savedStateHandle["tripId"])
  private val _uiState = MutableStateFlow(EditTripUiState())
  val uiState: StateFlow<EditTripUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val trip = tripRepository.observeTrip(tripId).filterNotNull().first()
      val days = tripRepository.getDaysForTrip(tripId)
      val stops = packingRepository.getStops(tripId).map { it.name }
      val stopNames = stops.ifEmpty { parseTripDestinationDisplay(trip.destination) }
      _uiState.update {
        it.copy(
          isLoading = false,
          name = trip.name,
          stopNames = stopNames.ifEmpty { listOf("") },
          startDate = trip.startDate,
          endDate = trip.endDate,
          originalDayCount = days.size,
        )
      }
    }
  }

  fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }

  fun onStopChange(index: Int, value: String) {
    _uiState.update { state ->
      val updated = state.stopNames.toMutableList()
      if (index in updated.indices) {
        updated[index] = value
      }
      state.copy(stopNames = updated, stopsError = null)
    }
  }

  fun addStop() {
    _uiState.update { it.copy(stopNames = it.stopNames + "", stopsError = null) }
  }

  fun removeStop(index: Int) {
    _uiState.update { state ->
      if (state.stopNames.size <= 1) return@update state
      val updated = state.stopNames.toMutableList()
      if (index in updated.indices) {
        updated.removeAt(index)
      }
      state.copy(stopNames = updated, stopsError = null)
    }
  }

  fun onDateRangeChange(start: LocalDate, end: LocalDate) {
    _uiState.update { it.copy(startDate = start, endDate = end, dateError = null) }
  }

  fun save(onSuccess: () -> Unit) {
    if (_uiState.value.isSaving || _uiState.value.isDeleting || !validate()) return
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      try {
        val state = _uiState.value
        val stops = state.stopNames.map { it.trim() }.filter { it.isNotEmpty() }
        tripRepository.updateTrip(
          tripId = tripId,
          name = state.name,
          stopNames = stops,
          startDate = state.startDate,
          endDate = state.endDate,
        )
        pickCoverDestination(stops, formatTripDestinationDisplay(stops))?.let { city ->
          runCatching {
            destinationCoverRepository.attachCoverToTrip(tripId, city)
          }
        }
        onSuccess()
      } finally {
        _uiState.update { it.copy(isSaving = false) }
      }
    }
  }

  fun delete(onSuccess: () -> Unit) {
    if (_uiState.value.isSaving || _uiState.value.isDeleting) return
    viewModelScope.launch {
      _uiState.update { it.copy(isDeleting = true) }
      try {
        tripRepository.deleteTrip(tripId)
        onSuccess()
      } finally {
        _uiState.update { it.copy(isDeleting = false) }
      }
    }
  }

  private fun validate(): Boolean {
    val state = _uiState.value
    var valid = true
    if (state.name.isBlank()) {
      _uiState.update { it.copy(nameError = "Obligatorio") }
      valid = false
    }
    val stops = state.stopNames.map { it.trim() }.filter { it.isNotEmpty() }
    if (stops.isEmpty()) {
      _uiState.update { it.copy(stopsError = "Añade al menos un destino") }
      valid = false
    }
    if (state.endDate.isBefore(state.startDate)) {
      _uiState.update { it.copy(dateError = "La fecha de fin debe ser posterior al inicio") }
      valid = false
    }
    return valid
  }
}