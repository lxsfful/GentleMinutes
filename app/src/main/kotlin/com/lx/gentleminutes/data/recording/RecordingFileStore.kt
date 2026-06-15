package com.lx.gentleminutes.data.recording

import android.content.Context
import java.io.File

class RecordingFileStore(context: Context) {
    private val recordingsDir = File(context.filesDir, "recordings")

    fun createFile(recordingId: String): File {
        recordingsDir.mkdirs()
        return File(recordingsDir, "$recordingId.m4a")
    }

    fun deleteOrThrow(path: String) {
        val file = File(path)
        if (!file.exists()) return
        check(file.canonicalFile.path.startsWith(recordingsDir.canonicalFile.path)) { "Refusing to delete outside recordings directory." }
        check(file.delete()) { "Unable to delete local audio file." }
    }

    fun deleteQuietly(path: String) {
        runCatching { deleteOrThrow(path) }
    }
}
