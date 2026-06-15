package com.lx.gentleminutes.domain.model

data class MeetingMinutes(
    val recordingId: String,
    val markdown: String,
    val provider: String,
    val createdAtMillis: Long,
)
