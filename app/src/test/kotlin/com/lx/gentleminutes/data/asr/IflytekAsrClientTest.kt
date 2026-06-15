package com.lx.gentleminutes.data.asr

import com.lx.gentleminutes.core.credentials.FakeCredentialStore
import com.lx.gentleminutes.core.result.AppError
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.ProcessingStatus
import com.lx.gentleminutes.domain.model.Recording
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IflytekAsrClientTest {
    @Test
    fun `missing credentials returns typed error without network call`() = runTest {
        val client = IflytekAsrClient(FakeCredentialStore(), OkHttpClient())

        val result = client.transcribe(sampleRecording())

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.MissingCredential("iFlytek"), (result as AppResult.Failure).error)
    }

    @Test
    fun `parse transcript falls back to raw result text`() {
        val client = IflytekAsrClient(FakeCredentialStore(), OkHttpClient())
        val payload = """{"code":"000000","content":{"result":"大家讨论了项目排期。"}}"""

        assertEquals("大家讨论了项目排期。", client.parseTranscript(payload))
    }

    private fun sampleRecording(): Recording = Recording(
        id = "recording-1",
        title = "Meeting",
        filePath = "missing.m4a",
        durationMillis = 1000L,
        createdAtMillis = 1L,
        transcriptStatus = ProcessingStatus.NotStarted,
        minutesStatus = ProcessingStatus.NotStarted,
    )
}
