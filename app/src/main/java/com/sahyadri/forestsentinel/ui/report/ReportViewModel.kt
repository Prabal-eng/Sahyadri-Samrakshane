package com.sahyadri.forestsentinel.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahyadri.forestsentinel.data.local.AlertEntity
import com.sahyadri.forestsentinel.data.local.SyncStatus
import com.sahyadri.forestsentinel.data.remote.GeminiVisionService
import com.sahyadri.forestsentinel.data.repository.AlertRepository
import com.sahyadri.forestsentinel.data.repository.LocationRepository
import com.sahyadri.forestsentinel.data.repository.LocationResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ReportState {
    object Idle : ReportState()
    data class Classifying(val photoPath: String) : ReportState()
    data class Ready(val photoPath: String, val label: String, val confidence: Float) : ReportState()
    object Submitting : ReportState()
    data class Success(val id: String) : ReportState()
    data class Error(val msg: String) : ReportState()
}

class ReportViewModel(
    private val repo: AlertRepository,
    private val gemini: GeminiVisionService,
    locationRepo: LocationRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ReportState>(ReportState.Idle)
    val state: StateFlow<ReportState> = _state.asStateFlow()

    val location: StateFlow<LocationResult?> = locationRepo.updates()
        .catch { emit(LocationResult(0.0, 0.0, 0f)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun onPhoto(path: String) {
        _state.value = ReportState.Classifying(path)
        viewModelScope.launch {
            val r = gemini.classify(path)
            _state.value = ReportState.Ready(path, r.label, r.confidence)
        }
    }

    fun submit(type: String, notes: String, photoPath: String,
               lat: Double, lng: Double, acc: Float,
               aiLabel: String?, aiConf: Float?) {
        _state.value = ReportState.Submitting
        viewModelScope.launch {
            try {
                val alert = AlertEntity(
                    id = UUID.randomUUID().toString(),
                    alertType = type, latitude = lat, longitude = lng,
                    accuracy = acc, photoPath = photoPath,
                    aiSuggestion = aiLabel, aiConfidence = aiConf,
                    notes = notes.ifBlank { null },
                    syncStatus = SyncStatus.PENDING
                )
                repo.submit(alert)
                _state.value = ReportState.Success(alert.id)
            } catch (e: Exception) {
                _state.value = ReportState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun reset() { _state.value = ReportState.Idle }

    class Factory(
        private val repo: AlertRepository,
        private val gemini: GeminiVisionService,
        private val locRepo: LocationRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>) = ReportViewModel(repo, gemini, locRepo) as T
    }
}
