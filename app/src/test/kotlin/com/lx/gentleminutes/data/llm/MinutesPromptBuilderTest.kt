package com.lx.gentleminutes.data.llm

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MinutesPromptBuilderTest {
    @Test
    fun `system prompt requests fixed meeting minutes sections`() {
        val prompt = MinutesPromptBuilder.buildSystemPrompt()

        assertTrue(prompt.contains("# 会议纪要"))
        assertTrue(prompt.contains("## 行动项"))
        assertTrue(prompt.contains("Markdown"))
    }

    @Test
    fun `user prompt wraps transcript without credentials`() {
        val prompt = MinutesPromptBuilder.buildUserPrompt("大家讨论了预算和排期。")

        assertTrue(prompt.contains("<transcript>"))
        assertTrue(prompt.contains("预算和排期"))
        assertFalse(prompt.contains("api_key"))
    }
}
