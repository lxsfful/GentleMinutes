package com.lx.gentleminutes.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transcripts")
data class TranscriptEntity(
    @PrimaryKey val recordingId: String,
    val text: String,
    val provider: String,
    val createdAtMillis: Long,
)
