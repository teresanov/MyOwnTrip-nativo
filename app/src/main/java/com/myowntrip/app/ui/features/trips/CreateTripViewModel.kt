package com.myowntrip.app.ui.features.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myowntrip.app.data.repository.TripRepository
import com.myowntrip.app.domain.cover.DestinationCoverRepository
import com.myowntrip.app.ui.util.formatTripDestinationDisplay
import com.myowntrip.app.ui.util.pickCoverDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CreateTripUiState(
  val name: String = "",
  val stopNames: List<String> = listOf(""),
  val startDate: LocalDate = LocalDate.now(),
  val endDate: LocalDate = LocalDate.now().plusDays(6),
  val nameError: String? = null,
  val stopsError: String? = null,
  val dateError: String? = null,
  val savedTripId: String? = null,
  val coverPreviewModel: String? = null,
  val isSaving: Boolean = false,
) {
  val destinationSummary: String get() = formatTripDestinationDisplay(stopNames)
}

@HiltViewModel
class CreateTripViewModel @Inject constructor(
  private val tripRepository: TripRepository,
  private val destinationCoverRepository: DestinationCoverRepository,
) : ViewModel() {
  private val _uiState = MutableStateFlow(CreateTripUiState())
  val uiState: StateFlow<CreateTripUiState> = _uiState.asStateFlow()
  private var coverPreviewJob: Job? = null

  fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }

  fun onStopChange(index: Int, value: String) {
    _uiState.update { state ->
      val updated = state.stopNames.toMutableList()
      if (index in updated.indices) {
        updated[index] = value
      }
      state.copy(stopNames = updated, stopsError = null, coverPreviewModel = null)
    }
    scheduleCoverPreview()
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
      state.copy(stopNames = updated, stopsError = null, coverPreviewModel = null)
    }
    scheduleCoverPreview()
  }

  private fun scheduleCoverPreview() {
    coverPreviewJob?.cancel()
    coverPreviewJob = viewModelScope.launch {
      delay(COVER_PREVIEW_DEBOUNCE_MS)
      val state = _uiState.value
      val coverCity = pickCoverDestination(state.stopNames, state.destinationSummary) ?: return@launch
      val preview = destinationCoverRepository.lookupPreviewImage(coverCity)
      _uiState.update { current ->
        val city = pickCoverDestination(current.stopNames, current.destinationSummary)
        if (city == coverCity) current.copy(coverPreviewModel = preview) else current
      }
    }
  }

  fun onStartDateChange(value: LocalDate) =
    _uiState.update { it.copy(startDate = value, dateError = null) }

  fun onEndDateChange(value: LocalDate) =
    _uiState.update { it.copy(endDate = value, dateError = null) }

  fun onDateRangeChange(start: LocalDate, end: LocalDate) {
    _uiState.update { it.copy(startDate = start, endDate = end, dateError = null) }
  }

  fun save(onSuccess: (String) -> Unit) {
    if (_uiState.value.isSaving || !validate()) return
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      try {
        val id = createTripFromState()
        onSuccess(id)
      } finally {
        _uiState.update { it.copy(isSaving = false) }
      }
    }
  }

  fun ensureTripSaved(onReady: (String) -> Unit) {
    val existing = _uiState.value.savedTripId
    if (existing != null) {
      onReady(existing)
      return
    }
    if (_uiState.value.isSaving || !validate()) return
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      try {
        val id = createTripFromState()
        onReady(id)
      } finally {
        _uiState.update { it.copy(isSaving = false) }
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

  private suspend fun createTripFromState(): String {
    val state = _uiState.value
    val stops = state.stopNames.map { it.trim() }.filter { it.isNotEmpty() }
    val id = tripRepository.createTrip(
      name = state.name.trim(),
      stopNames = stops,
      startDate = state.startDate,
      endDate = state.endDate,
    )
    _uiState.update { it.copy(savedTripId = id) }
    viewModelScope.launch {
      runCatching {
        pickCoverDestination(stops, formatTripDestinationDisplay(stops))?.let { city ->
          destinationCoverRepository.attachCoverToTrip(id, city)
        }
      }
    }
    return id
  }

  companion object {
    private const val COVER_PREVIEW_DEBOUNCE_MS = 450L
  }
}