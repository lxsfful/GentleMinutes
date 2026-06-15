package com.lx.gentleminutes.data.llm

import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.Transcript

interface MinutesClient {
    suspend fun generateMinutes(transcript: Transcript): AppResult<MeetingMinutes>
}
