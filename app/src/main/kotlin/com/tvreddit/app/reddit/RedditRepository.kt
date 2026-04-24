package com.tvreddit.app.reddit

import com.tvreddit.app.auth.RedditAuthRepository
import com.tvreddit.app.cache.PostCache
import com.tvreddit.app.core.Channel
import com.tvreddit.app.core.CommentNode
import com.tvreddit.app.core.FeedSource
import com.tvreddit.app.core.HomeContentFilter
import com.tvreddit.app.core.HomeRow
import com.tvreddit.app.core.ListingType
import com.tvreddit.app.core.MediaAsset
import com.tvreddit.app.core.Post
import com.tvreddit.app.core.SampleContent

class RedditRepository(
    private val api: RedditApi,
    private val authRepository: RedditAuthRepository,
    private val mapper: RedditListingMapper,
    private val cache: PostCache,
) {
    suspend fun postsForRow(row: HomeRow): List<Post> {
        val channels = row.channels.ifEmpty { SampleContent.defaultChannels }
        val loaded = channels.take(3).flatMap { postsForChannel(it, row.filter, row.isPersonal) }
        return loaded.distinctBy { it.id }.take(25)
    }

    suspend fun postsForChannel(
        channel: Channel,
        filter: HomeContentFilter = HomeContentFilter.All,
        personal: Boolean = channel.isPersonal,
    ): List<Post> {
        if (!authRepository.isClientConfigured()) {
            return SampleContent.posts.filterFor(filter)
        }

        val feedKey = "${channel.id}:${filter.name.lowercase()}"
        val cached = cache.freshPosts(feedKey)
        if (cached.isNotEmpty()) return cached.filterFor(filter)

        val posts = runCatching {
            val response = api.listing(pathFor(channel.source))
            mapper.mapListing(response, includeNsfw = false).filterFor(filter)
        }.getOrElse {
            cached.ifEmpty { SampleContent.posts.filterFor(filter) }
        }

        if (posts.isNotEmpty() && posts !== cached) {
            cache.replace(feedKey, posts, personal)
        }
        return posts
    }

    suspend fun comments(post: Post): List<CommentNode> {
        if (!authRepository.isClientConfigured()) {
            return listOf(
                CommentNode("sample-comment", "tvreddit", "Live read-only comments appear here after Reddit API credentials are configured.", 12),
            )
        }

        val article = post.redditName.removePrefix("t3_").ifBlank { post.id }
        return runCatching { mapper.mapComments(api.comments(article)) }.getOrDefault(emptyList())
    }

    suspend fun clearPersonalCache() {
        cache.clearPersonal()
    }

    private fun pathFor(source: FeedSource): String {
        return when (source) {
            is FeedSource.Subreddit -> "r/${source.name}/${source.sort.path}"
            is FeedSource.LocalMultiReddit -> "r/${source.subreddits.joinToString("+")}/${source.sort.path}"
            is FeedSource.Listing -> when (source.type) {
                ListingType.Best -> "best"
                else -> "${source.type.path}/${source.sort.path}"
            }
        }
    }

    private fun List<Post>.filterFor(filter: HomeContentFilter): List<Post> {
        return when (filter) {
            HomeContentFilter.All -> this
            HomeContentFilter.Videos -> filter { it.media is MediaAsset.RedditVideo || it.media is MediaAsset.YouTube }
            HomeContentFilter.Images -> filter { it.media is MediaAsset.Image || it.media is MediaAsset.Gallery }
            HomeContentFilter.Text -> filter { it.media is MediaAsset.Text }
        }
    }
}

