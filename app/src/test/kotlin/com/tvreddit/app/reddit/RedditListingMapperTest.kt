package com.tvreddit.app.reddit

import com.tvreddit.app.core.MediaAsset
import com.tvreddit.app.core.MediaDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RedditListingMapperTest {
    private val mapper = RedditListingMapper(MediaDetector())

    @Test
    fun filtersNsfwPostsByDefault() {
        val posts = mapper.mapListing(
            response = RedditListingResponse(
                data = RedditListingData(
                    after = null,
                    children = listOf(
                        RedditChild(kind = "t3", data = postDto(id = "safe", over18 = false)),
                        RedditChild(kind = "t3", data = postDto(id = "nsfw", over18 = true))
                    )
                )
            ),
            includeNsfw = false
        )

        assertEquals(listOf("safe"), posts.map { it.id })
    }

    @Test
    fun mapsGalleryPostsToGalleryMedia() {
        val posts = mapper.mapListing(
            response = RedditListingResponse(
                data = RedditListingData(
                    after = null,
                    children = listOf(
                        RedditChild(
                            kind = "t3",
                            data = postDto(
                                id = "gallery",
                                url = "https://www.reddit.com/gallery/gallery",
                                galleryImageUrls = listOf("https://i.redd.it/a.jpg", "https://i.redd.it/b.jpg")
                            )
                        )
                    )
                )
            ),
            includeNsfw = false
        )

        assertEquals(MediaAsset.Gallery(listOf("https://i.redd.it/a.jpg", "https://i.redd.it/b.jpg")), posts.single().media)
    }

    @Test
    fun marksDeletedPostsAsUnavailable() {
        val posts = mapper.mapListing(
            response = RedditListingResponse(
                data = RedditListingData(
                    after = null,
                    children = listOf(RedditChild(kind = "t3", data = postDto(id = "deleted", title = "[deleted]")))
                )
            ),
            includeNsfw = false
        )

        assertTrue(posts.single().isUnavailable)
    }

    private fun postDto(
        id: String,
        title: String = "A post",
        over18: Boolean = false,
        url: String = "https://i.redd.it/post.jpg",
        galleryImageUrls: List<String> = emptyList(),
    ) = RedditPostDto(
        id = id,
        name = "t3_$id",
        subreddit = "android",
        title = title,
        author = "someone",
        score = 42,
        numComments = 3,
        selftext = "",
        url = url,
        permalink = "/r/android/comments/$id/a_post/",
        over18 = over18,
        thumbnail = null,
        postHint = null,
        createdUtc = 1_777_000_000.0,
        secureMedia = null,
        preview = null,
        galleryImageUrls = galleryImageUrls,
    )
}

