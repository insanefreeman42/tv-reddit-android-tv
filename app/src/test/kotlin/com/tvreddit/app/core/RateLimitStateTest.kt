package com.tvreddit.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RateLimitStateTest {
    @Test
    fun parsesRedditRateLimitHeaders() {
        val state = RateLimitState.fromHeaders(
            mapOf(
                "x-ratelimit-used" to "7",
                "x-ratelimit-remaining" to "93.5",
                "x-ratelimit-reset" to "420"
            )
        )

        assertEquals(7.0, state.used, 0.0)
        assertEquals(93.5, state.remaining, 0.0)
        assertEquals(420, state.resetSeconds)
    }

    @Test
    fun blocksRequestsWhenNoBudgetRemainsUntilResetPasses() {
        val now = Instant.parse("2026-04-24T12:00:00Z")
        val state = RateLimitState(used = 100.0, remaining = 0.0, resetSeconds = 60, updatedAt = now)

        assertTrue(state.shouldDelay(now.plusSeconds(30)))
        assertTrue(!state.shouldDelay(now.plusSeconds(61)))
    }
}

