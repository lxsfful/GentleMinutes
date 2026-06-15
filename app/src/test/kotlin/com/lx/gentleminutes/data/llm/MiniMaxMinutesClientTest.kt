package com.lx.gentleminutes.data.llm

import com.lx.gentleminutes.core.credentials.FakeCredentialStore
import com.lx.gentleminutes.core.result.AppError
import com.lx.gentleminutes.core.result.AppResult
import com.lx.gentleminutes.domain.model.Transcript
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniMaxMinutesClientTest {
    @Test
    fun `missing credentials returns typed error without network call`() = runTest {
        val client = MiniMaxMinutesClient(FakeCredentialStore(), OkHttpClient())

        val result = client.generateMinutes(Transcript("recording-1", "讨论了预算。", "test", 1L))

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.MissingCredential("MiniMax"), (result as AppResult.Failure).error)
    }
}
