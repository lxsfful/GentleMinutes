package com.lx.gentleminutes.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RecordingEntity::class, TranscriptEntity::class, MinutesEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class GentleMinutesDatabase : RoomDatabase() {
    abstract fun recordingDao(): RecordingDao
    abstract fun transcriptDao(): TranscriptDao
    abstract fun minutesDao(): MinutesDao
}
