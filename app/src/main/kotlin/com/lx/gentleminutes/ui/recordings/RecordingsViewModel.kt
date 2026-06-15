package com.lx.gentleminutes.ui.recordings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.data.asr.AsrClient
import com.lx.gentleminutes.data.llm.MinutesClient
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript
import com.lx.gentleminutes.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecordingsUiState(
    val selectedRecording: Recording? = null,
    val transcript: Transcript? = null,
    val minutes: MeetingMinutes? = null,
    val pendingAction: RemoteAction? = null,
    val isProcessing: Boolean = false,
    val message: String? = null,
)

enum class RemoteAction { Transcribe, GenerateMinutes }

class RecordingsViewModel(
    private val repository: RecordingRepository,
    private val asrClient: AsrClient,
    private val minutesClient: MinutesClient,
) : ViewModel() {
    val recordings: StateFlow<List<Recording>> = repository.observeRecordings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(RecordingsUiState())
    val uiState: StateFlow<RecordingsUiState> = _uiState.asStateFlow()

    fun selectRecording(recording: Recording) {
        viewModelScope.launch {
            _uiState.value = RecordingsUiState(
                selectedRecording = recording,
                transcript = repository.getTranscript(recording.id),
                minutes = repository.getMinutes(recording.id),
            )
        }
    }

    fun requestTranscription(recording: Recording) {
        _uiState.update { it.copy(selectedRecording = recording, pendingAction = RemoteAction.Transcribe, message = null) }
    }

    fun requestMinutes(recording: Recording) {
        _uiState.update { it.copy(selectedRecording = recording, pendingAction = RemoteAction.GenerateMinutes, message = null) }
    }

    fun confirmPendingAction() {
        val action = _uiState.value.pendingAction ?: return
        val recording = _uiState.value.selectedRecording ?: return
        _uiState.update { it.copy(pendingAction = null, isProcessing = true, message = null) }
        when (action) {
            RemoteAction.Transcribe -> transcribe(recording)
            RemoteAction.GenerateMinutes -> generateMinutes(recording)
        }
    }

    fun cancelPendingAction() {
        _uiState.update { it.copy(pendingAction = null) }
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            when (val result = repository.deleteRecording(recording.id)) {
                is AppResult.Success -> _uiState.value = RecordingsUiState(message = "Recording deleted.")
                is AppResult.Failure -> _uiState.update { it.copy(message = result.error.message) }
            }
        }
    }

    private fun transcribe(recording: Recording) {
        viewModelScope.launch {
            repository.markTranscriptStatus(recording.id, ProcessingStatus.InProgress)
            when (val result = asrClient.transcribe(recording)) {
                is AppResult.Success -> {
                    repository.saveTranscript(result.value)
                    _uiState.update {
                        it.copy(transcript = result.value, isProcessing = false, message = "Transcript saved.")
                    }
                }
                is AppResult.Failure -> {
                    repository.markTranscriptStatus(recording.id, ProcessingStatus.Failed)
                    _uiState.update { it.copy(isProcessing = false, message = result.error.message) }
                }
            }
        }
    }

    private fun generateMinutes(recording: Recording) {
        viewModelScope.launch {
            val transcript = repository.getTranscript(recording.id)
            if (transcript == null) {
                _uiState.update { it.copy(isProcessing = false, message = "Transcribe this recording before generating minutes.") }
                return@launch
            }
            repository.markMinutesStatus(recording.id, ProcessingStatus.InProgress)
            when (val result = minutesClient.generateMinutes(transcript)) {
                is AppResult.Success -> {
                    repository.saveMinutes(result.value)
                    _uiState.update { it.copy(minutes = result.value, isProcessing = false, message = "Minutes generated.") }
                }
                is AppResult.Failure -> {
                    repository.markMinutesStatus(recording.id, ProcessingStatus.Failed)
                    _uiState.update { it.copy(isProcessing = false, message = result.error.message) }
                }
            }
        }
    }
}
