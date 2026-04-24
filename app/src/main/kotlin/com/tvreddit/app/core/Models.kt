package com.tvreddit.app.core

import java.time.Instant

data class Channel(
    val id: String,
    val title: String,
    val source: FeedSource,
    val description: String = "",
    val isPersonal: Boolean = false,
)

sealed interface FeedSource {
    data class Subreddit(val name: String, val sort: Sort = Sort.Hot) : FeedSource
    data class LocalMultiReddit(val id: String, val subreddits: List<String>, val sort: Sort = Sort.Hot) : FeedSource
    data class Listing(val type: ListingType, val sort: Sort = Sort.Hot) : FeedSource
}

enum class ListingType(val path: String) {
    Popular("r/popular"),
    All("r/all"),
    Best("best"),
}

enum class Sort(val path: String) {
    Hot("hot"),
    New("new"),
    Top("top"),
    Rising("rising"),
}

enum class HomeContentFilter {
    All,
    Videos,
    Images,
    Text,
}

data class HomeRow(
    val title: String,
    val channels: List<Channel>,
    val filter: HomeContentFilter = HomeContentFilter.All,
    val isPersonal: Boolean = false,
)

data class Post(
    val id: String,
    val redditName: String,
    val subreddit: String,
    val title: String,
    val author: String,
    val score: Int,
    val commentCount: Int,
    val selfText: String,
    val url: String,
    val permalink: String,
    val media: MediaAsset,
    val createdUtc: Instant,
    val isOver18: Boolean,
    val isUnavailable: Boolean = false,
)

sealed interface MediaAsset {
    data object None : MediaAsset
    data class Text(val text: String) : MediaAsset
    data class Image(val url: String) : MediaAsset
    data class Gallery(val imageUrls: List<String>) : MediaAsset
    data class RedditVideo(val hlsUrl: String, val previewUrl: String?) : MediaAsset
    data class YouTube(val url: String) : MediaAsset
    data class External(val url: String, val previewUrl: String?) : MediaAsset
}

data class CommentThread(
    val postId: String,
    val comments: List<CommentNode>,
)

data class CommentNode(
    val id: String,
    val author: String,
    val body: String,
    val score: Int,
    val depth: Int = 0,
)

data class AuthSession(
    val username: String?,
    val isLoggedIn: Boolean,
)

