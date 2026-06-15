package com.lx.gentleminutes.data.db

import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript

fun RecordingEntity.toDomain(): Recording = Recording(
    id = id,
    title = title,
    filePath = filePath,
    durationMillis = durationMillis,
    createdAtMillis = createdAtMillis,
    transcriptStatus = runCatching { ProcessingStatus.valueOf(transcriptStatus) }.getOrDefault(ProcessingStatus.NotStarted),
    minutesStatus = runCatching { ProcessingStatus.valueOf(minutesStatus) }.getOrDefault(ProcessingStatus.NotStarted),
)

fun Recording.toEntity(): RecordingEntity = RecordingEntity(
    id = id,
    title = title,
    filePath = filePath,
    durationMillis = durationMillis,
    createdAtMillis = createdAtMillis,
    transcriptStatus = transcriptStatus.name,
    minutesStatus = minutesStatus.name,
)

fun TranscriptEntity.toDomain(): Transcript = Transcript(recordingId, text, provider, createdAtMillis)
fun Transcript.toEntity(): TranscriptEntity = TranscriptEntity(recordingId, text, provider, createdAtMillis)
fun MinutesEntity.toDomain(): MeetingMinutes = MeetingMinutes(recordingId, markdown, provider, createdAtMillis)
fun MeetingMinutes.toEntity(): MinutesEntity = MinutesEntity(recordingId, markdown, provider, createdAtMillis)
