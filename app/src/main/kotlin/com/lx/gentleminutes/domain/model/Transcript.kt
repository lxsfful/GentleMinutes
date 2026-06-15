package com.lx.gentleminutes.domain.model

data class Transcript(
    val recordingId: String,
    val text: String,
    val provider: String,
    val createdAtMillis: Long,
)
