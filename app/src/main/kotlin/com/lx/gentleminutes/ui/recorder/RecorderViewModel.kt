package com.lx.gentleminutes.ui.recorder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.repository.RecordingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecorderUiState(
    val isRecording: Boolean = false,
    val elapsedMillis: Long = 0L,
    val message: String? = null,
)

class RecorderViewModel(private val repository: RecordingRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RecorderUiState())
    val uiState: StateFlow<RecorderUiState> = _uiState.asStateFlow()
    private var tickerJob: Job? = null
    private var startedAtMillis: Long = 0L

    fun startRecording() {
        if (_uiState.value.isRecording) return
        viewModelScope.launch {
            when (val result = repository.startRecording()) {
                is AppResult.Success -> {
                    startedAtMillis = System.currentTimeMillis()
                    _uiState.value = RecorderUiState(isRecording = true, message = "Recording started. Audio stays on this device.")
                    startTicker()
                }
                is AppResult.Failure -> _uiState.update { it.copy(message = result.error.message) }
            }
        }
    }

    fun stopRecording() {
        if (!_uiState.value.isRecording) return
        viewModelScope.launch {
            tickerJob?.cancel()
            when (val result = repository.stopRecording()) {
                is AppResult.Success -> _uiState.value = RecorderUiState(message = "Saved ${result.value.title}.")
                is AppResult.Failure -> _uiState.value = RecorderUiState(message = result.error.message)
            }
        }
    }

    fun onPermissionDenied() {
        _uiState.update { it.copy(message = "Microphone permission is needed before recording.") }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        if (_uiState.value.isRecording) repository.cancelActiveRecording()
        super.onCleared()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                _uiState.update { it.copy(elapsedMillis = System.currentTimeMillis() - startedAtMillis) }
                delay(250)
            }
        }
    }
}
