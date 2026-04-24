package com.tvreddit.app.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.time.Instant

data class StoredTokens(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Instant,
    val username: String?,
)

interface AuthTokenStore {
    fun read(): StoredTokens?
    fun write(tokens: StoredTokens)
    fun clear()
}

class EncryptedAuthTokenStore(context: Context) : AuthTokenStore {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "tv_reddit_auth",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    override fun read(): StoredTokens? {
        val accessToken = prefs.getString("access_token", null) ?: return null
        val expiresAt = prefs.getLong("expires_at", 0L).takeIf { it > 0L } ?: return null
        return StoredTokens(
            accessToken = accessToken,
            refreshToken = prefs.getString("refresh_token", null),
            expiresAt = Instant.ofEpochMilli(expiresAt),
            username = prefs.getString("username", null),
        )
    }

    override fun write(tokens: StoredTokens) {
        prefs.edit()
            .putString("access_token", tokens.accessToken)
            .putString("refresh_token", tokens.refreshToken)
            .putLong("expires_at", tokens.expiresAt.toEpochMilli())
            .putString("username", tokens.username)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}

