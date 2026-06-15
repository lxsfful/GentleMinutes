package com.lx.gentleminutes.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "minutes")
data class MinutesEntity(
    @PrimaryKey val recordingId: String,
    val markdown: String,
    val provider: String,
    val createdAtMillis: Long,
)
