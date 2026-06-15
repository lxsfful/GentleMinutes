package com.lx.gentleminutes.data.asr

import org.junit.Assert.assertEquals
import org.junit.Test

class IflytekSignerTest {
    @Test
    fun `standard signa is deterministic for same inputs`() {
        val first = IflytekSigner.createStandardSigna("test-app", 1_700_000_000L, "secret")
        val second = IflytekSigner.createStandardSigna("test-app", 1_700_000_000L, "secret")

        assertEquals(first, second)
        assertEquals("IsC9MTisuU156dK75xvgNwgNg7U=", first)
    }
}
