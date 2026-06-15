package com.lx.gentleminutes.core.credentials

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialModelTest {
    @Test
    fun `iflytek credentials are complete for standard transcription secret key`() {
        val credentials = IFlytekCredentials(appId = "app", apiKey = "", apiSecret = "", secretKey = "secret")

        assertTrue(credentials.isComplete)
    }

    @Test
    fun `minimax credentials require api key`() {
        assertFalse(MiniMaxCredentials(apiKey = "").isComplete)
        assertTrue(MiniMaxCredentials(apiKey = "key").isComplete)
    }
}
