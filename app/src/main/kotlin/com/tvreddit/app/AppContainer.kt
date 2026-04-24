package com.tvreddit.app

import android.content.Context
import androidx.room.Room
import com.tvreddit.app.auth.EncryptedAuthTokenStore
import com.tvreddit.app.auth.RedditAuthApi
import com.tvreddit.app.auth.RedditAuthRepository
import com.tvreddit.app.cache.PostCache
import com.tvreddit.app.cache.TvRedditDatabase
import com.tvreddit.app.core.CachePolicy
import com.tvreddit.app.core.HomeRowsBuilder
import com.tvreddit.app.core.MediaDetector
import com.tvreddit.app.core.RateLimitStore
import com.tvreddit.app.core.UserAgentFactory
import com.tvreddit.app.network.OAuthInterceptor
import com.tvreddit.app.network.RedditRateLimitInterceptor
import com.tvreddit.app.network.UserAgentInterceptor
import com.tvreddit.app.reddit.ChannelRepository
import com.tvreddit.app.reddit.RedditApi
import com.tvreddit.app.reddit.RedditListingMapper
import com.tvreddit.app.reddit.RedditRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val userAgent = UserAgentFactory(
        packageName = BuildConfig.APPLICATION_ID,
        versionName = BuildConfig.VERSION_NAME,
        contact = BuildConfig.REDDIT_CONTACT,
    ).value

    private val authHttpClient = OkHttpClient.Builder()
        .addInterceptor(UserAgentInterceptor(userAgent))
        .build()

    private val authApi = Retrofit.Builder()
        .baseUrl("https://www.reddit.com/api/v1/")
        .client(authHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RedditAuthApi::class.java)

    val database: TvRedditDatabase = Room.databaseBuilder(
        appContext,
        TvRedditDatabase::class.java,
        "tv-reddit.db",
    ).build()

    val postCache = PostCache(database.postDao(), CachePolicy())

    val authRepository = RedditAuthRepository(
        api = authApi,
        tokenStore = EncryptedAuthTokenStore(appContext),
        clientId = BuildConfig.REDDIT_CLIENT_ID,
        redirectUri = BuildConfig.REDDIT_REDIRECT_URI,
    )

    private val rateLimitStore = RateLimitStore()

    private val redditHttpClient = OkHttpClient.Builder()
        .addInterceptor(UserAgentInterceptor(userAgent))
        .addInterceptor(OAuthInterceptor(authRepository))
        .addInterceptor(RedditRateLimitInterceptor(rateLimitStore))
        .build()

    private val redditApi = Retrofit.Builder()
        .baseUrl("https://oauth.reddit.com/")
        .client(redditHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RedditApi::class.java)

    private val mediaDetector = MediaDetector()
    private val listingMapper = RedditListingMapper(mediaDetector)

    val channelRepository = ChannelRepository(redditApi, authRepository)
    val redditRepository = RedditRepository(redditApi, authRepository, listingMapper, postCache)
    val homeRowsBuilder = HomeRowsBuilder()
}

