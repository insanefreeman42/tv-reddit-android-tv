package com.tvreddit.app.reddit

import com.tvreddit.app.core.CommentNode
import com.tvreddit.app.core.MediaDetector
import com.tvreddit.app.core.Post
import java.time.Instant

class RedditListingMapper(
    private val mediaDetector: MediaDetector,
) {
    fun mapListing(response: RedditListingResponse, includeNsfw: Boolean): List<Post> {
        return response.data?.children.orEmpty()
            .asSequence()
            .mapNotNull { it.data }
            .filter { includeNsfw || it.over18 != true }
            .map { dto ->
                val fallback = dto.secureMedia?.redditVideo?.hlsUrl ?: dto.secureMedia?.redditVideo?.fallbackUrl
                val preview = dto.preview?.images?.firstOrNull()?.source?.url?.htmlDecode()
                val galleryUrls = galleryUrls(dto)
                Post(
                    id = dto.id.orEmpty(),
                    redditName = dto.name.orEmpty(),
                    subreddit = dto.subreddit.orEmpty(),
                    title = dto.title.orEmpty(),
                    author = dto.author ?: "unknown",
                    score = dto.score ?: 0,
                    commentCount = dto.numComments ?: 0,
                    selfText = dto.selftext.orEmpty(),
                    url = dto.url.orEmpty(),
                    permalink = dto.permalink.orEmpty(),
                    media = mediaDetector.detect(
                        url = dto.url,
                        previewUrl = preview,
                        fallbackUrl = fallback,
                        galleryImageUrls = galleryUrls,
                        selfText = dto.selftext,
                    ),
                    createdUtc = Instant.ofEpochSecond(dto.createdUtc?.toLong() ?: 0L),
                    isOver18 = dto.over18 == true,
                    isUnavailable = dto.title == "[deleted]" || dto.title == "[removed]",
                )
            }
            .filter { it.id.isNotBlank() }
            .toList()
    }

    fun mapComments(response: List<RedditCommentListingResponse>): List<CommentNode> {
        return response.drop(1)
            .flatMap { it.data?.children.orEmpty() }
            .mapNotNull { child ->
                val data = child.data ?: return@mapNotNull null
                val body = data.body?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                CommentNode(
                    id = data.id.orEmpty(),
                    author = data.author ?: "unknown",
                    body = body,
                    score = data.score ?: 0,
                    depth = data.depth ?: 0,
                )
            }
    }

    private fun galleryUrls(dto: RedditPostDto): List<String> {
        if (dto.galleryImageUrls.isNotEmpty()) return dto.galleryImageUrls
        val metadata = dto.mediaMetadata.orEmpty()
        val orderedIds = dto.galleryData?.items.orEmpty().mapNotNull { it.mediaId }
        val ids = orderedIds.ifEmpty { metadata.keys.toList() }
        return ids.mapNotNull { id -> metadata[id]?.s?.u?.htmlDecode() }
    }

    private fun String.htmlDecode(): String {
        return replace("&amp;", "&")
    }
}

