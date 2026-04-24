package com.tvreddit.app.core

import java.time.Instant
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference

data class RateLimitState(
    val used: Double,
    val remaining: Double,
    val resetSeconds: Long,
    val updatedAt: Instant = Instant.now(),
) {
    fun shouldDelay(now: Instant = Instant.now()): Boolean {
        if (remaining > 0.0) return false
        return now.isBefore(updatedAt.plusSeconds(resetSeconds))
    }

    companion object {
        val Empty = RateLimitState(used = 0.0, remaining = 100.0, resetSeconds = 0)

        fun fromHeaders(headers: Map<String, String>, now: Instant = Instant.now()): RateLimitState {
            val normalized = headers.mapKeys { it.key.lowercase(Locale.US) }
            return RateLimitState(
                used = normalized["x-ratelimit-used"]?.toDoubleOrNull() ?: 0.0,
                remaining = normalized["x-ratelimit-remaining"]?.toDoubleOrNull() ?: 100.0,
                resetSeconds = normalized["x-ratelimit-reset"]?.toLongOrNull() ?: 0L,
                updatedAt = now,
            )
        }
    }
}

class RateLimitStore {
    private val state = AtomicReference(RateLimitState.Empty)

    fun current(): RateLimitState = state.get()

    fun update(headers: Map<String, String>) {
        if (headers.keys.any { it.equals("x-ratelimit-remaining", ignoreCase = true) }) {
            state.set(RateLimitState.fromHeaders(headers))
        }
    }
}

