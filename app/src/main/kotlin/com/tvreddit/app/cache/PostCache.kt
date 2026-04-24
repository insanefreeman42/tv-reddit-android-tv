package com.tvreddit.app.cache

import com.tvreddit.app.core.CachePolicy
import com.tvreddit.app.core.MediaAsset
import com.tvreddit.app.core.Post
import java.time.Instant

class PostCache(
    private val dao: PostDao,
    private val cachePolicy: CachePolicy = CachePolicy(),
) {
    suspend fun freshPosts(feedKey: String): List<Post> {
        val freshAfter = cachePolicy.freshAfter().toEpochMilli()
        return dao.freshPosts(feedKey, freshAfter).map { it.toPost() }
    }

    suspend fun replace(feedKey: String, posts: List<Post>, personal: Boolean) {
        val cachedAt = Instant.now().toEpochMilli()
        dao.replaceFeed(
            feedKey = feedKey,
            posts = posts.mapIndexed { index, post -> post.toEntity(feedKey, index, cachedAt, personal) },
        )
    }

    suspend fun clearPersonal() {
        dao.clearPersonal()
    }

    private fun Post.toEntity(feedKey: String, sortIndex: Int, cachedAt: Long, personal: Boolean): CachedPostEntity {
        val (mediaType, mediaUrl, mediaPreview, galleryUrls) = when (val asset = media) {
            MediaAsset.None -> listOf("none", null, null, "")
            is MediaAsset.Text -> listOf("text", null, null, "")
            is MediaAsset.Image -> listOf("image", asset.url, null, "")
            is MediaAsset.Gallery -> listOf("gallery", null, null, asset.imageUrls.joinToString("|"))
            is MediaAsset.RedditVideo -> listOf("reddit_video", asset.hlsUrl, asset.previewUrl, "")
            is MediaAsset.YouTube -> listOf("youtube", asset.url, null, "")
            is MediaAsset.External -> listOf("external", asset.url, asset.previewUrl, "")
        }

        return CachedPostEntity(
            feedKey = feedKey,
            postId = id,
            sortIndex = sortIndex,
            redditName = redditName,
            subreddit = subreddit,
            title = title,
            author = author,
            score = score,
            commentCount = commentCount,
            selfText = selfText,
            url = url,
            permalink = permalink,
            mediaType = mediaType.orEmpty(),
            mediaUrl = mediaUrl,
            mediaPreviewUrl = mediaPreview,
            galleryUrls = galleryUrls.orEmpty(),
            createdUtcEpochSeconds = createdUtc.epochSecond,
            over18 = isOver18,
            unavailable = isUnavailable,
            cachedAtEpochMillis = cachedAt,
            personal = personal,
        )
    }

    private fun CachedPostEntity.toPost(): Post {
        val media = when (mediaType) {
            "text" -> MediaAsset.Text(selfText)
            "image" -> MediaAsset.Image(mediaUrl.orEmpty())
            "gallery" -> MediaAsset.Gallery(galleryUrls.split("|").filter { it.isNotBlank() })
            "reddit_video" -> MediaAsset.RedditVideo(mediaUrl.orEmpty(), mediaPreviewUrl)
            "youtube" -> MediaAsset.YouTube(mediaUrl.orEmpty())
            "external" -> MediaAsset.External(mediaUrl.orEmpty(), mediaPreviewUrl)
            else -> MediaAsset.None
        }

        return Post(
            id = postId,
            redditName = redditName,
            subreddit = subreddit,
            title = title,
            author = author,
            score = score,
            commentCount = commentCount,
            selfText = selfText,
            url = url,
            permalink = permalink,
            media = media,
            createdUtc = Instant.ofEpochSecond(createdUtcEpochSeconds),
            isOver18 = over18,
            isUnavailable = unavailable,
        )
    }
}
