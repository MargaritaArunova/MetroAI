package com.hacaton.metroai.ui.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hacaton.metroai.data.location.LocationHelper
import com.hacaton.metroai.data.location.MetroStation
import com.hacaton.metroai.data.location.StationsDataSource
import com.hacaton.metroai.data.model.DefectCategory
import com.hacaton.metroai.data.model.DefectReport
import com.hacaton.metroai.data.repository.DefectRepository
import com.hacaton.metroai.util.ImageUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.io.File

data class ReportUiState(
    val step: ReportStep = ReportStep.CAMERA,
    val photoFile: File? = null,
    val photoBase64: String? = null,
    val category: DefectCategory = DefectCategory.OTHER,
    val description: String = "",
    val metroLine: String? = null,
    val metroStation: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val stations: List<MetroStation> = emptyList(),
    val selectedStation: MetroStation? = null,
    val isLocationLoading: Boolean = false,
    val isSending: Boolean = false,
    val sendSuccess: Boolean? = null,
    val errorMessage: String? = null,
    val savedAsDraft: Boolean = false
)

enum class ReportStep {
    CAMERA,
    FORM,
    LOCATION
}

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DefectRepository(application)
    private val locationHelper = LocationHelper(application)

    private val _state = MutableStateFlow(ReportUiState())
    val state: StateFlow<ReportUiState> = _state.asStateFlow()

    fun onPhotoCaptured(file: File) {
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) { ImageUtils.compressAndEncode(file) }
            _state.update {
                it.copy(
                    step = ReportStep.FORM,
                    photoFile = file,
                    photoBase64 = base64
                )
            }
        }
    }

    fun onCategorySelected(category: DefectCategory) {
        _state.update { it.copy(category = category) }
    }

    fun onDescriptionChange(text: String) {
        _state.update { it.copy(description = text.take(200)) }
    }

    fun retakePhoto() {
        _state.update {
            it.copy(
                step = ReportStep.CAMERA,
                photoFile = null,
                photoBase64 = null
            )
        }
    }

    fun loadLocationAndStations() {
        _state.update { it.copy(isLocationLoading = true, stations = StationsDataSource.stations) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { locationHelper.getLastLocation() }
            _state.update {
                it.copy(
                    isLocationLoading = false,
                    latitude = result?.latitude,
                    longitude = result?.longitude,
                    metroLine = result?.metroStation?.lineName,
                    metroStation = result?.metroStation?.name,
                    selectedStation = result?.metroStation
                )
            }
        }
    }

    fun onStationSelected(station: MetroStation?) {
        _state.update {
            it.copy(
                selectedStation = station,
                metroLine = station?.lineName,
                metroStation = station?.name
            )
        }
    }

    fun submitReport() {
        val s = _state.value
        val report = DefectReport(
            photoPath = s.photoFile?.absolutePath,
            photoBase64 = s.photoBase64,
            category = s.category,
            description = s.description,
            metroLine = s.metroLine,
            metroStation = s.metroStation,
            latitude = s.latitude,
            longitude = s.longitude
        )

        viewModelScope.launch {
            _state.update { it.copy(isSending = true, errorMessage = null) }
            val result = repository.submitReport(report)
            _state.update {
                it.copy(
                    isSending = false,
                    sendSuccess = result.isSuccess,
                    savedAsDraft = result.isSuccess,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun clearSuccessAndDraft() {
        _state.update { it.copy(sendSuccess = null, savedAsDraft = false) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
