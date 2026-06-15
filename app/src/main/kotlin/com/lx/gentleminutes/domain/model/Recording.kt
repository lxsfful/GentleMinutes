package com.lx.gentleminutes.domain.model

data class Recording(
    val id: String,
    val title: String,
    val filePath: String,
    val durationMillis: Long,
    val createdAtMillis: Long,
    val transcriptStatus: ProcessingStatus,
    val minutesStatus: ProcessingStatus,
)
