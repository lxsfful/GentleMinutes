package com.lx.gentleminutes.core.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class MediaRecorderAudioRecorder(private val context: Context) : AudioRecorder {
    private var recorder: MediaRecorder? = null

    override fun start(outputFile: File) {
        check(recorder == null) { "Recorder is already active." }
        outputFile.parentFile?.mkdirs()
        val nextRecorder = createRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44_100)
            setAudioEncodingBitRate(128_000)
            setOutputFile(outputFile.absolutePath)
            prepare()
            start()
        }
        recorder = nextRecorder
    }

    override fun stop() {
        val activeRecorder = recorder ?: return
        try {
            activeRecorder.stop()
        } finally {
            release()
        }
    }

    override fun release() {
        recorder?.release()
        recorder = null
    }

    private fun createRecorder(): MediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
    }
}
