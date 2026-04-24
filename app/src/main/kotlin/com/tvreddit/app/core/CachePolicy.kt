package com.tvreddit.app.core

import java.time.Duration
import java.time.Instant

class CachePolicy(
    private val ttl: Duration = Duration.ofHours(48),
) {
    fun isFresh(cachedAt: Instant, now: Instant = Instant.now()): Boolean {
        return cachedAt.plus(ttl).isAfter(now)
    }

    fun freshAfter(now: Instant = Instant.now()): Instant = now.minus(ttl)
}

