package com.lx.gentleminutes.domain.repository

import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript
import kotlinx.coroutines.flow.Flow

interface RecordingRepository {
    fun observeRecordings(): Flow<List<Recording>>
    suspend fun getRecording(id: String): Recording?
    suspend fun startRecording(): AppResult<Unit>
    suspend fun stopRecording(): AppResult<Recording>
    suspend fun deleteRecording(id: String): AppResult<Unit>
    fun cancelActiveRecording()
    suspend fun saveTranscript(transcript: Transcript): AppResult<Unit>
    suspend fun saveMinutes(minutes: MeetingMinutes): AppResult<Unit>
    suspend fun getTranscript(recordingId: String): Transcript?
    suspend fun getMinutes(recordingId: String): MeetingMinutes?
    suspend fun markTranscriptStatus(id: String, status: ProcessingStatus)
    suspend fun markMinutesStatus(id: String, status: ProcessingStatus)
}
