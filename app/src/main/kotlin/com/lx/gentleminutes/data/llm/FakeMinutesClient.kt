package com.lx.gentleminutes.data.llm

import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.MeetingMinutes
import com.lx.gentleminutes.domain.model.Transcript

class FakeMinutesClient : MinutesClient {
    override suspend fun generateMinutes(transcript: Transcript): AppResult<MeetingMinutes> = AppResult.Success(
        MeetingMinutes(
            recordingId = transcript.recordingId,
            provider = "Fake MiniMax",
            createdAtMillis = System.currentTimeMillis(),
            markdown = """
                # 会议纪要

                ## 摘要
                本次会议确认了 GentleMinutes 的录音、转写和纪要结构化方向。

                ## 关键议题
                - 录音文件保存在本机私有目录。
                - 转写前需要明确告知会上传音频。
                - 纪要生成前需要明确告知会发送转写文本。

                ## 决策事项
                - 首版采用简洁温和的本地录音体验。

                ## 行动项
                | 负责人 | 事项 | 截止时间 | 状态 |
                | --- | --- | --- | --- |
                | 刘旭 | 验证 APK 录音和构建结果 | 待确认 | 待办 |

                ## 风险与待确认问题
                - 需要确认真实 iFlytek 凭证和 MiniMax API Key。
            """.trimIndent(),
        ),
    )
}
