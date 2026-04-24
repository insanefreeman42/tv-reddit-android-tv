package com.tvreddit.app.core

import java.time.Instant

object SampleContent {
    val defaultChannels = listOf(
        Channel(
            id = "popular",
            title = "Popular",
            source = FeedSource.Listing(ListingType.Popular),
            description = "Top public Reddit stories.",
        ),
        Channel(
            id = "android",
            title = "r/android",
            source = FeedSource.Subreddit("android"),
            description = "Android news and discussion.",
        ),
        Channel(
            id = "television",
            title = "r/television",
            source = FeedSource.Subreddit("television"),
            description = "TV, streaming, and shows.",
        ),
        Channel(
            id = "pics",
            title = "r/pics",
            source = FeedSource.Subreddit("pics"),
            description = "Image-heavy public feed.",
        ),
    )

    val posts = listOf(
        Post(
            id = "sample-text",
            redditName = "t3_sample_text",
            subreddit = "android",
            title = "Welcome to TV Reddit",
            author = "tvreddit",
            score = 125,
            commentCount = 18,
            selfText = "Add a Reddit client ID in gradle.properties to replace this demo row with live Reddit content.",
            url = "",
            permalink = "/r/android/comments/sample/welcome/",
            media = MediaAsset.Text("Add a Reddit client ID in gradle.properties to replace this demo row with live Reddit content."),
            createdUtc = Instant.parse("2026-04-24T12:00:00Z"),
            isOver18 = false,
        ),
        Post(
            id = "sample-image",
            redditName = "t3_sample_image",
            subreddit = "pics",
            title = "Image and gallery cards render as wide TV tiles",
            author = "tvreddit",
            score = 421,
            commentCount = 64,
            selfText = "",
            url = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3",
            permalink = "/r/pics/comments/sample/image/",
            media = MediaAsset.Image("https://images.unsplash.com/photo-1516321318423-f06f85e504b3"),
            createdUtc = Instant.parse("2026-04-24T12:10:00Z"),
            isOver18 = false,
        ),
        Post(
            id = "sample-video",
            redditName = "t3_sample_video",
            subreddit = "television",
            title = "Reddit-hosted videos play through Media3 when HLS is available",
            author = "tvreddit",
            score = 88,
            commentCount = 9,
            selfText = "",
            url = "https://v.redd.it/sample",
            permalink = "/r/television/comments/sample/video/",
            media = MediaAsset.RedditVideo("https://v.redd.it/sample/HLSPlaylist.m3u8", null),
            createdUtc = Instant.parse("2026-04-24T12:20:00Z"),
            isOver18 = false,
        ),
    )
}

