package com.tvreddit.app.auth

import com.google.gson.annotations.SerializedName
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface RedditAuthApi {
    @FormUrlEncoded
    @POST("access_token")
    suspend fun token(
        @Header("Authorization") authorization: String,
        @Field("grant_type") grantType: String,
        @Field("device_id") deviceId: String? = null,
        @Field("code") code: String? = null,
        @Field("redirect_uri") redirectUri: String? = null,
        @Field("refresh_token") refreshToken: String? = null,
        @Field("duration") duration: String? = null,
    ): AuthTokenResponse
}

data class AuthTokenResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    @SerializedName("expires_in") val expiresIn: Long?,
    @SerializedName("token_type") val tokenType: String?,
    @SerializedName("scope") val scope: String?,
)

