package com.tvreddit.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRowsBuilderTest {
    private val channels = listOf(
        Channel("popular", "Popular", FeedSource.Listing(ListingType.Popular)),
        Channel("android", "Android", FeedSource.Subreddit("android")),
        Channel("compose", "Compose", FeedSource.Subreddit("JetpackCompose")),
    )

    @Test
    fun guestHomeRowsKeepPersonalRowsOut() {
        val rows = HomeRowsBuilder().build(isLoggedIn = false, channels = channels, subscriptions = emptyList())

        assertEquals(listOf("Popular", "Videos", "Images", "Text discussions", "Your channels"), rows.map { it.title })
        assertFalse(rows.any { it.isPersonal })
    }

    @Test
    fun loggedInHomeRowsAddSubscriptions() {
        val rows = HomeRowsBuilder().build(
            isLoggedIn = true,
            channels = channels,
            subscriptions = listOf(Channel("sub-android", "r/android", FeedSource.Subreddit("android"), isPersonal = true))
        )

        assertTrue(rows.any { it.title == "Your subscriptions" && it.isPersonal })
    }
}

