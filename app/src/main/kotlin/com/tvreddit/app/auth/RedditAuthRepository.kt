package com.tvreddit.app.auth

import android.net.Uri
import com.tvreddit.app.core.AuthSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.Credentials
import java.time.Instant
import java.util.UUID

class RedditAuthRepository(
    private val api: RedditAuthApi,
    private val tokenStore: AuthTokenStore,
    private val clientId: String,
    private val redirectUri: String,
) {
    private var appOnlyToken: StoredTokens? = null
    private val _session = MutableStateFlow(tokenStore.read()?.toSession() ?: AuthSession(null, false))

    val session: StateFlow<AuthSession> = _session

    fun isClientConfigured(): Boolean = clientId.isNotBlank()

    fun authUrl(state: String = UUID.randomUUID().toString()): Uri {
        return Uri.Builder()
            .scheme("https")
            .authority("www.reddit.com")
            .encodedPath("api/v1/authorize.compact")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("state", state)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("duration", "permanent")
            .appendQueryParameter("scope", "identity read mysubreddits")
            .build()
    }

    suspend fun handleOAuthRedirect(uri: Uri): Boolean {
        val code = uri.getQueryParameter("code") ?: return false
        val response = api.token(
            authorization = Credentials.basic(clientId, ""),
            grantType = "authorization_code",
            code = code,
            redirectUri = redirectUri,
            duration = "permanent",
        )
        val accessToken = response.accessToken ?: return false
        val tokens = StoredTokens(
            accessToken = accessToken,
            refreshToken = response.refreshToken,
            expiresAt = Instant.now().plusSeconds(response.expiresIn ?: 3600L),
            username = null,
        )
        tokenStore.write(tokens)
        _session.value = tokens.toSession()
        return true
    }

    suspend fun accessToken(): String? {
        if (!isClientConfigured()) return null

        val userTokens = tokenStore.read()
        if (userTokens != null) {
            if (userTokens.expiresAt.isAfter(Instant.now().plusSeconds(30))) {
                return userTokens.accessToken
            }
            val refreshed = refreshUserToken(userTokens)
            if (refreshed != null) return refreshed.accessToken
        }

        val appToken = appOnlyToken
        if (appToken != null && appToken.expiresAt.isAfter(Instant.now().plusSeconds(30))) {
            return appToken.accessToken
        }

        val response = api.token(
            authorization = Credentials.basic(clientId, ""),
            grantType = "https://oauth.reddit.com/grants/installed_client",
            deviceId = "DO_NOT_TRACK_THIS_DEVICE",
        )
        val accessToken = response.accessToken ?: return null
        return StoredTokens(
            accessToken = accessToken,
            refreshToken = null,
            expiresAt = Instant.now().plusSeconds(response.expiresIn ?: 3600L),
            username = null,
        ).also { appOnlyToken = it }.accessToken
    }

    suspend fun logout(onClearPersonalCache: suspend () -> Unit) {
        tokenStore.clear()
        appOnlyToken = null
        onClearPersonalCache()
        _session.value = AuthSession(username = null, isLoggedIn = false)
    }

    private suspend fun refreshUserToken(current: StoredTokens): StoredTokens? {
        val refreshToken = current.refreshToken ?: return null
        val response = api.token(
            authorization = Credentials.basic(clientId, ""),
            grantType = "refresh_token",
            refreshToken = refreshToken,
        )
        val accessToken = response.accessToken ?: return null
        return current.copy(
            accessToken = accessToken,
            expiresAt = Instant.now().plusSeconds(response.expiresIn ?: 3600L),
        ).also {
            tokenStore.write(it)
            _session.value = it.toSession()
        }
    }

    private fun StoredTokens.toSession(): AuthSession {
        return AuthSession(username = username, isLoggedIn = refreshToken != null)
    }
}

