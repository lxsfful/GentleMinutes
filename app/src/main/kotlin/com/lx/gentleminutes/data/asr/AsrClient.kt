package com.lx.gentleminutes.data.asr

import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript

interface AsrClient {
    suspend fun transcribe(recording: Recording): AppResult<Transcript>
}
