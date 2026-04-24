package com.tvreddit.app.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RedditAuthRepositoryTest {
    @Test
    fun returnsNullAccessTokenWhenClientIdIsMissing() = runTest {
        val repository = RedditAuthRepository(
            api = FakeAuthApi(),
            tokenStore = InMemoryTokenStore(),
            clientId = "",
            redirectUri = "com.tvreddit.app://oauth2redirect",
        )

        assertNull(repository.accessToken())
    }

    @Test
    fun reusesFreshAppOnlyToken() = runTest {
        val api = FakeAuthApi()
        val repository = RedditAuthRepository(
            api = api,
            tokenStore = InMemoryTokenStore(),
            clientId = "client-id",
            redirectUri = "com.tvreddit.app://oauth2redirect",
        )

        assertEquals("app-token", repository.accessToken())
        assertEquals("app-token", repository.accessToken())
        assertEquals(1, api.tokenCalls)
    }

    private class FakeAuthApi : RedditAuthApi {
        var tokenCalls = 0

        override suspend fun token(
            authorization: String,
            grantType: String,
            deviceId: String?,
            code: String?,
            redirectUri: String?,
            refreshToken: String?,
            duration: String?,
        ): AuthTokenResponse {
            tokenCalls += 1
            assertEquals("https://oauth.reddit.com/grants/installed_client", grantType)
            return AuthTokenResponse(
                accessToken = "app-token",
                refreshToken = null,
                expiresIn = 3600,
                tokenType = "bearer",
                scope = "read",
            )
        }
    }

    private class InMemoryTokenStore : AuthTokenStore {
        private var tokens: StoredTokens? = null

        override fun read(): StoredTokens? = tokens

        override fun write(tokens: StoredTokens) {
            this.tokens = tokens
        }

        override fun clear() {
            tokens = null
        }
    }
}

