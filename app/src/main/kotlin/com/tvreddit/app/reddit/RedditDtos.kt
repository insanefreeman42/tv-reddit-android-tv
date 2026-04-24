package com.tvreddit.app.reddit

import com.google.gson.annotations.SerializedName

data class RedditListingResponse(
    val data: RedditListingData? = null,
)

data class RedditListingData(
    val after: String? = null,
    val children: List<RedditChild> = emptyList(),
)

data class RedditChild(
    val kind: String? = null,
    val data: RedditPostDto? = null,
)

data class RedditPostDto(
    val id: String? = null,
    val name: String? = null,
    val subreddit: String? = null,
    val title: String? = null,
    val author: String? = null,
    val score: Int? = null,
    @SerializedName("num_comments") val numComments: Int? = null,
    val selftext: String? = null,
    val url: String? = null,
    val permalink: String? = null,
    @SerializedName("over_18") val over18: Boolean? = null,
    val thumbnail: String? = null,
    @SerializedName("post_hint") val postHint: String? = null,
    @SerializedName("created_utc") val createdUtc: Double? = null,
    @SerializedName("secure_media") val secureMedia: SecureMediaDto? = null,
    val preview: PreviewDto? = null,
    @SerializedName("media_metadata") val mediaMetadata: Map<String, MediaMetadataDto>? = null,
    @SerializedName("gallery_data") val galleryData: GalleryDataDto? = null,
    val galleryImageUrls: List<String> = emptyList(),
)

data class SecureMediaDto(
    @SerializedName("reddit_video") val redditVideo: RedditVideoDto? = null,
)

data class RedditVideoDto(
    @SerializedName("hls_url") val hlsUrl: String? = null,
    @SerializedName("fallback_url") val fallbackUrl: String? = null,
)

data class PreviewDto(
    val images: List<PreviewImageDto> = emptyList(),
)

data class PreviewImageDto(
    val source: PreviewSourceDto? = null,
)

data class PreviewSourceDto(
    val url: String? = null,
)

data class GalleryDataDto(
    val items: List<GalleryItemDto> = emptyList(),
)

data class GalleryItemDto(
    @SerializedName("media_id") val mediaId: String? = null,
)

data class MediaMetadataDto(
    val s: MediaSourceDto? = null,
)

data class MediaSourceDto(
    val u: String? = null,
)

data class SubredditListingResponse(
    val data: SubredditListingData? = null,
)

data class SubredditListingData(
    val children: List<SubredditChild> = emptyList(),
)

data class SubredditChild(
    val data: SubredditDto? = null,
)

data class SubredditDto(
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("display_name_prefixed") val displayNamePrefixed: String? = null,
    @SerializedName("public_description") val publicDescription: String? = null,
    @SerializedName("over18") val over18: Boolean? = null,
)

data class RedditCommentListingResponse(
    val data: RedditCommentListingData? = null,
)

data class RedditCommentListingData(
    val children: List<RedditCommentChild> = emptyList(),
)

data class RedditCommentChild(
    val kind: String? = null,
    val data: RedditCommentDto? = null,
)

data class RedditCommentDto(
    val id: String? = null,
    val author: String? = null,
    val body: String? = null,
    val score: Int? = null,
    val depth: Int? = null,
)

