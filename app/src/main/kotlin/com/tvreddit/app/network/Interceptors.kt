package com.tvreddit.app.network

import com.tvreddit.app.auth.RedditAuthRepository
import com.tvreddit.app.core.RateLimitStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.time.Instant

class UserAgentInterceptor(private val userAgent: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("User-Agent", userAgent)
            .build()
        return chain.proceed(request)
    }
}

class OAuthInterceptor(private val authRepository: RedditAuthRepository) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { authRepository.accessToken() }
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}

class RedditRateLimitInterceptor(private val store: RateLimitStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val current = store.current()
        if (current.shouldDelay()) {
            val delayMs = current.updatedAt
                .plusSeconds(current.resetSeconds)
                .toEpochMilli() - Instant.now().toEpochMilli()
            Thread.sleep(delayMs.coerceIn(0L, 5_000L))
        }

        val response = chain.proceed(chain.request())
        store.update(response.headers.names().associateWith { response.header(it).orEmpty() })
        return response
    }
}

