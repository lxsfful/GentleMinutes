package com.lx.gentleminutes.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings ORDER BY createdAtMillis DESC")
    fun observeRecordings(): Flow<List<RecordingEntity>>

    @Query("SELECT * FROM recordings WHERE id = :id LIMIT 1")
    suspend fun getRecording(id: String): RecordingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recording: RecordingEntity)

    @Query("UPDATE recordings SET transcriptStatus = :status WHERE id = :id")
    suspend fun updateTranscriptStatus(id: String, status: String)

    @Query("UPDATE recordings SET minutesStatus = :status WHERE id = :id")
    suspend fun updateMinutesStatus(id: String, status: String)

    @Query("DELETE FROM recordings WHERE id = :id")
    suspend fun deleteRecording(id: String)
}

@Dao
interface TranscriptDao {
    @Query("SELECT * FROM transcripts WHERE recordingId = :recordingId LIMIT 1")
    suspend fun getTranscript(recordingId: String): TranscriptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transcript: TranscriptEntity)

    @Query("DELETE FROM transcripts WHERE recordingId = :recordingId")
    suspend fun deleteForRecording(recordingId: String)
}

@Dao
interface MinutesDao {
    @Query("SELECT * FROM minutes WHERE recordingId = :recordingId LIMIT 1")
    suspend fun getMinutes(recordingId: String): MinutesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(minutes: MinutesEntity)

    @Query("DELETE FROM minutes WHERE recordingId = :recordingId")
    suspend fun deleteForRecording(recordingId: String)
}
