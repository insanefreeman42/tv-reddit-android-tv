package com.tvreddit.app.reddit

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RedditApi {
    @GET("{path}.json")
    suspend fun listing(
        @Path(value = "path", encoded = true) path: String,
        @Query("limit") limit: Int = 25,
        @Query("raw_json") rawJson: Int = 1,
    ): RedditListingResponse

    @GET("subreddits/mine/subscriber.json")
    suspend fun subscriptions(
        @Query("limit") limit: Int = 50,
        @Query("raw_json") rawJson: Int = 1,
    ): SubredditListingResponse

    @GET("comments/{article}.json")
    suspend fun comments(
        @Path("article") article: String,
        @Query("limit") limit: Int = 50,
        @Query("raw_json") rawJson: Int = 1,
    ): List<RedditCommentListingResponse>
}

