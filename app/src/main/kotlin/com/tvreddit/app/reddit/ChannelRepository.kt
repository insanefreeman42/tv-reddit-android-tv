package com.tvreddit.app.reddit

import com.tvreddit.app.auth.RedditAuthRepository
import com.tvreddit.app.core.Channel
import com.tvreddit.app.core.FeedSource
import com.tvreddit.app.core.SampleContent

class ChannelRepository(
    private val api: RedditApi,
    private val authRepository: RedditAuthRepository,
) {
    fun defaultChannels(): List<Channel> = SampleContent.defaultChannels

    suspend fun subscriptions(): List<Channel> {
        if (!authRepository.session.value.isLoggedIn || !authRepository.isClientConfigured()) {
            return emptyList()
        }

        return runCatching {
            api.subscriptions().data?.children.orEmpty()
                .mapNotNull { it.data }
                .filterNot { it.over18 == true }
                .mapNotNull { dto ->
                    val name = dto.displayName ?: return@mapNotNull null
                    Channel(
                        id = "sub-$name",
                        title = dto.displayNamePrefixed ?: "r/$name",
                        source = FeedSource.Subreddit(name),
                        description = dto.publicDescription.orEmpty(),
                        isPersonal = true,
                    )
                }
        }.getOrDefault(emptyList())
    }
}

