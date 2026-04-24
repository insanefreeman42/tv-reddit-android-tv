package com.tvreddit.app.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class CachePolicyTest {
    private val policy = CachePolicy(ttl = Duration.ofHours(48))
    private val now = Instant.parse("2026-04-24T12:00:00Z")

    @Test
    fun treatsCachedContentYoungerThanTtlAsFresh() {
        assertTrue(policy.isFresh(cachedAt = now.minus(Duration.ofHours(47)), now = now))
    }

    @Test
    fun expiresCachedContentAfterTtl() {
        assertFalse(policy.isFresh(cachedAt = now.minus(Duration.ofHours(49)), now = now))
    }
}

