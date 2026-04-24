package com.tvreddit.app.cache

import androidx.room.Entity

@Entity(tableName = "cached_posts", primaryKeys = ["feedKey", "postId"])
data class CachedPostEntity(
    val feedKey: String,
    val postId: String,
    val sortIndex: Int,
    val redditName: String,
    val subreddit: String,
    val title: String,
    val author: String,
    val score: Int,
    val commentCount: Int,
    val selfText: String,
    val url: String,
    val permalink: String,
    val mediaType: String,
    val mediaUrl: String?,
    val mediaPreviewUrl: String?,
    val galleryUrls: String,
    val createdUtcEpochSeconds: Long,
    val over18: Boolean,
    val unavailable: Boolean,
    val cachedAtEpochMillis: Long,
    val personal: Boolean,
)

