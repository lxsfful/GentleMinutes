package com.lx.gentleminutes.data.asr

import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.Recording
import com.lx.gentleminutes.domain.model.Transcript

class FakeAsrClient : AsrClient {
    override suspend fun transcribe(recording: Recording): AppResult<Transcript> = AppResult.Success(
        Transcript(
            recordingId = recording.id,
            text = "今天我们讨论了项目目标、转写 API 接入和下一步行动项。刘旭负责验证 APK，团队继续完善会议纪要模板。",
            provider = "Fake ASR",
            createdAtMillis = System.currentTimeMillis(),
        ),
    )
}
