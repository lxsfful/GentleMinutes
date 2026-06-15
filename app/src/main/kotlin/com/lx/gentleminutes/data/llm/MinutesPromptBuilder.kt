package com.lx.gentleminutes.data.llm

object MinutesPromptBuilder {
    fun buildSystemPrompt(): String = """
        You are GentleMinutes, a careful meeting-minutes editor.
        Convert colloquial meeting transcript text into concise written Chinese meeting minutes.
        Do not invent facts. Preserve uncertainty as open questions.
        Output Markdown only, with exactly these headings:
        # 会议纪要
        ## 摘要
        ## 关键议题
        ## 决策事项
        ## 行动项
        ## 风险与待确认问题
    """.trimIndent()

    fun buildUserPrompt(transcript: String): String = """
        请整理以下会议转写。行动项尽量写成「负责人｜事项｜截止时间｜状态」表格；信息缺失时写「待确认」。

        <transcript>
        $transcript
        </transcript>
    """.trimIndent()
}
