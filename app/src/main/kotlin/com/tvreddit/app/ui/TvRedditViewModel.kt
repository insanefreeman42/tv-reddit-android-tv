package com.tvreddit.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tvreddit.app.AppContainer
import com.tvreddit.app.core.AuthSession
import com.tvreddit.app.core.Channel
import com.tvreddit.app.core.CommentNode
import com.tvreddit.app.core.FeedSource
import com.tvreddit.app.core.HomeContentFilter
import com.tvreddit.app.core.HomeRow
import com.tvreddit.app.core.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RailDestination(val label: String) {
    Home("Home"),
    Channels("Channels"),
    Search("Search"),
    Profile("Profile"),
    Settings("Settings"),
}

data class PostRowUi(
    val title: String,
    val posts: List<Post>,
    val isPersonal: Boolean = false,
)

data class TvRedditUiState(
    val destination: RailDestination = RailDestination.Home,
    val session: AuthSession = AuthSession(username = null, isLoggedIn = false),
    val channels: List<Channel> = emptyList(),
    val subscriptions: List<Channel> = emptyList(),
    val rows: List<PostRowUi> = emptyList(),
    val selectedPost: Post? = null,
    val comments: List<CommentNode> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
    val isClientConfigured: Boolean = false,
)

class TvRedditViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val _state = MutableStateFlow(
        TvRedditUiState(isClientConfigured = container.authRepository.isClientConfigured())
    )
    val state: StateFlow<TvRedditUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.authRepository.session.collect { session ->
                _state.update { it.copy(session = session) }
            }
        }
        refreshHome()
    }

    fun selectDestination(destination: RailDestination) {
        _state.update { it.copy(destination = destination, selectedPost = null, message = null) }
    }

    fun refreshHome() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = null) }
            val channels = container.channelRepository.defaultChannels()
            val subscriptions = container.channelRepository.subscriptions()
            val rowSpecs = container.homeRowsBuilder.build(
                isLoggedIn = container.authRepository.session.value.isLoggedIn,
                channels = channels,
                subscriptions = subscriptions,
            )
            val rows = rowSpecs.map { spec ->
                PostRowUi(
                    title = spec.title,
                    posts = container.redditRepository.postsForRow(spec),
                    isPersonal = spec.isPersonal,
                )
            }
            _state.update {
                it.copy(
                    channels = channels,
                    subscriptions = subscriptions,
                    rows = rows,
                    isLoading = false,
                    message = if (container.authRepository.isClientConfigured()) null else "Set redditClientId in gradle.properties for live Reddit data.",
                )
            }
        }
    }

    fun openPost(post: Post) {
        _state.update { it.copy(selectedPost = post, comments = emptyList()) }
        viewModelScope.launch {
            val comments = container.redditRepository.comments(post)
            _state.update { it.copy(comments = comments) }
        }
    }

    fun closePost() {
        _state.update { it.copy(selectedPost = null, comments = emptyList()) }
    }

    fun startLogin(context: Context) {
        if (!container.authRepository.isClientConfigured()) {
            _state.update { it.copy(message = "Add redditClientId before signing in.") }
            return
        }

        val intent = Intent(Intent.ACTION_VIEW, container.authRepository.authUrl()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { _state.update { state -> state.copy(message = "No browser is available for Reddit login on this device.") } }
    }

    fun handleOAuthRedirect(uri: Uri) {
        viewModelScope.launch {
            val handled = container.authRepository.handleOAuthRedirect(uri)
            if (handled) {
                refreshHome()
            } else {
                _state.update { it.copy(message = "Reddit login did not return an access code.") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            container.authRepository.logout { container.redditRepository.clearPersonalCache() }
            refreshHome()
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun searchSubreddit() {
        val query = state.value.searchQuery.trim().removePrefix("r/").removePrefix("/r/")
        if (query.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = null) }
            val channel = Channel(
                id = "search-$query",
                title = "r/$query",
                source = FeedSource.Subreddit(query),
            )
            val posts = container.redditRepository.postsForChannel(channel, HomeContentFilter.All)
            _state.update {
                it.copy(
                    destination = RailDestination.Search,
                    searchResults = posts,
                    isLoading = false,
                )
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TvRedditViewModel(container) as T
        }
    }
}

