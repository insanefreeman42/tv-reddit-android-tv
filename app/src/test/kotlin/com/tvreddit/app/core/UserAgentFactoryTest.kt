package com.tvreddit.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

class UserAgentFactoryTest {
    @Test
    fun buildsRedditCompliantAndroidUserAgent() {
        val userAgent = UserAgentFactory(
            packageName = "com.tvreddit.app",
            versionName = "0.1.0",
            contact = "u/example"
        ).value

        assertEquals("android:com.tvreddit.app:v0.1.0 (by /u/example)", userAgent)
    }
}

