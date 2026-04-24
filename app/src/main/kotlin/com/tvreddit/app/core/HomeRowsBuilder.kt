package com.tvreddit.app.core

class HomeRowsBuilder {
    fun build(
        isLoggedIn: Boolean,
        channels: List<Channel>,
        subscriptions: List<Channel>,
    ): List<HomeRow> {
        val popular = channels.filter { it.source is FeedSource.Listing }
        val publicChannels = channels.filterNot { it.isPersonal }
        val rows = mutableListOf(
            HomeRow("Popular", popular.ifEmpty { publicChannels }),
            HomeRow("Videos", publicChannels, filter = HomeContentFilter.Videos),
            HomeRow("Images", publicChannels, filter = HomeContentFilter.Images),
            HomeRow("Text discussions", publicChannels, filter = HomeContentFilter.Text),
            HomeRow("Your channels", publicChannels),
        )

        if (isLoggedIn && subscriptions.isNotEmpty()) {
            rows.add(1, HomeRow("Your subscriptions", subscriptions, isPersonal = true))
        }

        return rows
    }
}

