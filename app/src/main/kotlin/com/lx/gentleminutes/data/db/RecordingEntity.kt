package com.lx.gentleminutes.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val filePath: String,
    val durationMillis: Long,
    val createdAtMillis: Long,
    val transcriptStatus: String,
    val minutesStatus: String,
)
