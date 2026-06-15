package com.lx.gentleminutes.data.recording

import com.lx.gentleminutes.core.audio.AudioRecorder
import com.lx.gentleminutes.core.result.AppError
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.data.db.MinutesDao
import com.lx.gentleminutes.data.db.RecordingDao
import com.lx.gentleminutes.data.db.TranscriptDao
import com.lx.gentleminutes.data.db.toDomain
import com.lx.gentleminutes.data.db.toEntity
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript
import com.lx.gentleminutes.domain.repository.RecordingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class RecordingRepositoryImpl(
    private val audioRecorder: AudioRecorder,
    private val fileStore: RecordingFileStore,
    private val recordingDao: RecordingDao,
    private val transcriptDao: TranscriptDao,
    private val minutesDao: MinutesDao,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : RecordingRepository {
    private var activeRecording: ActiveRecording? = null

    override fun observeRecordings(): Flow<List<Recording>> =
        recordingDao.observeRecordings().map { rows -> rows.map { it.toDomain() } }

    override suspend fun getRecording(id: String): Recording? = recordingDao.getRecording(id)?.toDomain()

    override suspend fun startRecording(): AppResult<Unit> = try {
        check(activeRecording == null) { "A recording is already in progress." }
        val id = UUID.randomUUID().toString()
        val output = fileStore.createFile(id)
        audioRecorder.start(output)
        activeRecording = ActiveRecording(id = id, path = output.absolutePath, startedAtMillis = clock())
        AppResult.Success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        AppResult.Failure(AppError.Unexpected(error.message ?: "Unable to start recording."))
    }

    override suspend fun stopRecording(): AppResult<Recording> = try {
        val active = activeRecording ?: error("No active recording.")
        audioRecorder.stop()
        val stoppedAt = clock()
        activeRecording = null
        val recording = Recording(
            id = active.id,
            title = "Meeting ${formatTitleTime(active.startedAtMillis)}",
            filePath = active.path,
            durationMillis = (stoppedAt - active.startedAtMillis).coerceAtLeast(0L),
            createdAtMillis = active.startedAtMillis,
            transcriptStatus = ProcessingStatus.NotStarted,
            minutesStatus = ProcessingStatus.NotStarted,
        )
        recordingDao.upsert(recording.toEntity())
        AppResult.Success(recording)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        cancelActiveRecording()
        AppResult.Failure(AppError.Unexpected(error.message ?: "Unable to stop recording."))
    }

    override suspend fun deleteRecording(id: String): AppResult<Unit> {
        return try {
            val recording = recordingDao.getRecording(id)?.toDomain()
            if (recording == null) {
                AppResult.Success(Unit)
            } else {
                fileStore.deleteOrThrow(recording.filePath)
                transcriptDao.deleteForRecording(id)
                minutesDao.deleteForRecording(id)
                recordingDao.deleteRecording(id)
                AppResult.Success(Unit)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            AppResult.Failure(AppError.Unexpected(error.message ?: "Unable to delete recording."))
        }
    }

    override fun cancelActiveRecording() {
        val active = activeRecording
        audioRecorder.release()
        activeRecording = null
        if (active != null) fileStore.deleteQuietly(active.path)
    }

    override suspend fun saveTranscript(transcript: Transcript): AppResult<Unit> = try {
        transcriptDao.upsert(transcript.toEntity())
        recordingDao.updateTranscriptStatus(transcript.recordingId, ProcessingStatus.Succeeded.name)
        AppResult.Success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        AppResult.Failure(AppError.Unexpected(error.message ?: "Unable to save transcript."))
    }

    override suspend fun saveMinutes(minutes: MeetingMinutes): AppResult<Unit> = try {
        minutesDao.upsert(minutes.toEntity())
        recordingDao.updateMinutesStatus(minutes.recordingId, ProcessingStatus.Succeeded.name)
        AppResult.Success(Unit)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        AppResult.Failure(AppError.Unexpected(error.message ?: "Unable to save minutes."))
    }

    override suspend fun getTranscript(recordingId: String): Transcript? = transcriptDao.getTranscript(recordingId)?.toDomain()

    override suspend fun getMinutes(recordingId: String): MeetingMinutes? = minutesDao.getMinutes(recordingId)?.toDomain()

    override suspend fun markTranscriptStatus(id: String, status: ProcessingStatus) =
        recordingDao.updateTranscriptStatus(id, status.name)

    override suspend fun markMinutesStatus(id: String, status: ProcessingStatus) =
        recordingDao.updateMinutesStatus(id, status.name)

    private fun formatTitleTime(millis: Long): String =
        SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

    private data class ActiveRecording(val id: String, val path: String, val startedAtMillis: Long)
}
