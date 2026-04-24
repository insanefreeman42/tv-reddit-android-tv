package com.tvreddit.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaDetectorTest {
    private val detector = MediaDetector()

    @Test
    fun detectsRedditHostedVideoBeforeGenericExternalLinks() {
        val media = detector.detect(
            url = "https://v.redd.it/abc123",
            previewUrl = "https://preview.redd.it/post.jpg",
            fallbackUrl = "https://v.redd.it/abc123/HLSPlaylist.m3u8",
            galleryImageUrls = emptyList(),
            selfText = ""
        )

        assertTrue(media is MediaAsset.RedditVideo)
        assertEquals("https://v.redd.it/abc123/HLSPlaylist.m3u8", (media as MediaAsset.RedditVideo).hlsUrl)
    }

    @Test
    fun detectsImageGalleriesWhenGalleryUrlsArePresent() {
        val media = detector.detect(
            url = "https://www.reddit.com/gallery/abc123",
            previewUrl = null,
            fallbackUrl = null,
            galleryImageUrls = listOf("https://i.redd.it/one.jpg", "https://i.redd.it/two.jpg"),
            selfText = ""
        )

        assertEquals(MediaAsset.Gallery(listOf("https://i.redd.it/one.jpg", "https://i.redd.it/two.jpg")), media)
    }

    @Test
    fun detectsYoutubeLinksAsExternalYoutubeAssets() {
        val media = detector.detect(
            url = "https://youtu.be/dQw4w9WgXcQ",
            previewUrl = null,
            fallbackUrl = null,
            galleryImageUrls = emptyList(),
            selfText = ""
        )

        assertEquals(MediaAsset.YouTube("https://youtu.be/dQw4w9WgXcQ"), media)
    }
}

