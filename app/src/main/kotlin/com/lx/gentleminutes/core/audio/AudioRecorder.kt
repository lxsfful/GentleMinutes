package com.lx.gentleminutes.core.audio

import java.io.File

interface AudioRecorder {
    fun start(outputFile: File)
    fun stop()
    fun release()
}
