package com.tvreddit.app.core

import java.util.Locale

class MediaDetector {
    fun detect(
        url: String?,
        previewUrl: String?,
        fallbackUrl: String?,
        galleryImageUrls: List<String>,
        selfText: String?,
    ): MediaAsset {
        val cleanUrl = url.orEmpty()
        val cleanFallback = fallbackUrl.orEmpty()

        if (galleryImageUrls.isNotEmpty()) {
            return MediaAsset.Gallery(galleryImageUrls)
        }

        if (cleanFallback.contains(".m3u8", ignoreCase = true) || cleanUrl.contains("v.redd.it", ignoreCase = true)) {
            return MediaAsset.RedditVideo(
                hlsUrl = cleanFallback.ifBlank { cleanUrl },
                previewUrl = previewUrl,
            )
        }

        if (isYouTube(cleanUrl)) {
            return MediaAsset.YouTube(cleanUrl)
        }

        if (isImage(cleanUrl)) {
            return MediaAsset.Image(cleanUrl)
        }

        if (!previewUrl.isNullOrBlank() && (cleanUrl.contains("i.redd.it") || cleanUrl.contains("reddit.com"))) {
            return MediaAsset.Image(previewUrl)
        }

        if (!selfText.isNullOrBlank()) {
            return MediaAsset.Text(selfText)
        }

        return if (cleanUrl.isBlank()) MediaAsset.None else MediaAsset.External(cleanUrl, previewUrl)
    }

    private fun isYouTube(url: String): Boolean {
        val lower = url.lowercase(Locale.US)
        return "youtube.com" in lower || "youtu.be" in lower || "youtube-nocookie.com" in lower
    }

    private fun isImage(url: String): Boolean {
        val lower = url.lowercase(Locale.US).substringBefore("?")
        return lower.endsWith(".jpg") ||
            lower.endsWith(".jpeg") ||
            lower.endsWith(".png") ||
            lower.endsWith(".webp") ||
            lower.endsWith(".gif")
    }
}

