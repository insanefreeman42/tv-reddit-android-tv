package com.tvreddit.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.tvreddit.app.core.Channel
import com.tvreddit.app.core.CommentNode
import com.tvreddit.app.core.MediaAsset
import com.tvreddit.app.core.Post

@Composable
fun TvRedditApp(viewModel: TvRedditViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = state.selectedPost != null) {
        viewModel.closePost()
    }

    TvRedditTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = TvRedditColors.Background) {
            Row(modifier = Modifier.fillMaxSize()) {
                Rail(
                    selected = state.destination,
                    onSelect = viewModel::selectDestination,
                    isLoggedIn = state.session.isLoggedIn,
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    val selectedPost = state.selectedPost
                    if (selectedPost != null) {
                        DetailScreen(
                            post = selectedPost,
                            comments = state.comments,
                            onBack = viewModel::closePost,
                            onOpenExternal = { openExternal(context, it) },
                        )
                    } else {
                        when (state.destination) {
                            RailDestination.Home -> HomeScreen(state, viewModel::openPost, viewModel::refreshHome)
                            RailDestination.Channels -> ChannelsScreen(state.channels, state.subscriptions) {
                                viewModel.updateSearchQuery(it)
                                viewModel.searchSubreddit()
                            }
                            RailDestination.Search -> SearchScreen(
                                state = state,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSearch = viewModel::searchSubreddit,
                                onPost = viewModel::openPost,
                            )
                            RailDestination.Profile -> ProfileScreen(
                                state = state,
                                onLogin = { viewModel.startLogin(context) },
                                onLogout = viewModel::logout,
                            )
                            RailDestination.Settings -> SettingsScreen(state)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Rail(
    selected: RailDestination,
    onSelect: (RailDestination) -> Unit,
    isLoggedIn: Boolean,
) {
    Column(
        modifier = Modifier
            .width(152.dp)
            .fillMaxHeight()
            .background(TvRedditColors.Rail)
            .padding(horizontal = 14.dp, vertical = 28.dp)
            .testTag("main-rail"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "TV Reddit",
            color = TvRedditColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 20.dp),
        )
        RailDestination.entries.forEach { item ->
            RailButton(
                label = if (item == RailDestination.Profile && isLoggedIn) "Profile" else item.label,
                selected = item == selected,
                onClick = { onSelect(item) },
            )
        }
    }
}

@Composable
private fun RailButton(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val background by animateColorAsState(
        targetValue = when {
            selected -> TvRedditColors.Accent
            focused -> TvRedditColors.PanelSoft
            else -> Color.Transparent
        },
        label = "railButtonColor",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, color = TvRedditColors.TextPrimary, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
private fun HomeScreen(
    state: TvRedditUiState,
    onPost: (Post) -> Unit,
    onRefresh: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 28.dp, top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            Header(
                title = "Home",
                subtitle = if (state.session.isLoggedIn) "Guest-first browsing with personal rows enabled" else "Guest browsing",
                message = state.message,
                isLoading = state.isLoading,
                actionLabel = "Refresh",
                onAction = onRefresh,
            )
        }
        items(state.rows) { row ->
            PostRow(title = row.title, posts = row.posts, onPost = onPost)
        }
    }
}

@Composable
private fun Header(
    title: String,
    subtitle: String,
    message: String?,
    isLoading: Boolean,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TvRedditColors.TextPrimary, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TvRedditColors.TextMuted, fontSize = 14.sp)
            if (message != null) {
                Text(
                    text = message,
                    color = TvRedditColors.TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        if (isLoading) {
            CircularProgressIndicator(color = TvRedditColors.Accent, modifier = Modifier.size(34.dp))
        } else if (actionLabel != null && onAction != null) {
            TvButton(label = actionLabel, onClick = onAction)
        }
    }
}

@Composable
private fun PostRow(title: String, posts: List<Post>, onPost: (Post) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = TvRedditColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        if (posts.isEmpty()) {
            EmptyStrip()
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(end = 36.dp),
            ) {
                items(posts, key = { it.id }) { post ->
                    PostCard(post = post, onClick = { onPost(post) })
                }
            }
        }
    }
}

@Composable
private fun EmptyStrip() {
    Box(
        modifier = Modifier
            .width(420.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel),
        contentAlignment = Alignment.Center,
    ) {
        Text("No posts", color = TvRedditColors.TextMuted)
    }
}

@Composable
private fun PostCard(post: Post, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val border = if (focused) BorderStroke(3.dp, TvRedditColors.Accent) else BorderStroke(1.dp, Color.Transparent)
    Column(
        modifier = Modifier
            .width(248.dp)
            .height(208.dp)
            .border(border, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
    ) {
        MediaPreview(
            media = post.media,
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
        )
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                post.title,
                color = TvRedditColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "r/${post.subreddit}  ${post.score} pts  ${post.commentCount} comments",
                color = TvRedditColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MediaPreview(media: MediaAsset, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(TvRedditColors.PanelSoft),
        contentAlignment = Alignment.Center,
    ) {
        when (media) {
            is MediaAsset.Gallery -> AsyncImage(
                model = media.imageUrls.firstOrNull(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            is MediaAsset.Image -> AsyncImage(
                model = media.url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            is MediaAsset.RedditVideo -> MediaBadge("Reddit video")
            is MediaAsset.YouTube -> MediaBadge("YouTube")
            is MediaAsset.Text -> TextPreview(media.text)
            is MediaAsset.External -> {
                if (media.previewUrl != null) {
                    AsyncImage(
                        model = media.previewUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    MediaBadge("Link")
                }
            }
            MediaAsset.None -> MediaBadge("Post")
        }
    }
}

@Composable
private fun MediaBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(TvRedditColors.Accent)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TextPreview(text: String) {
    Text(
        text = text.ifBlank { "Text" },
        color = TvRedditColors.TextMuted,
        fontSize = 13.sp,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(14.dp),
    )
}

@Composable
private fun DetailScreen(
    post: Post,
    comments: List<CommentNode>,
    onBack: () -> Unit,
    onOpenExternal: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                TvButton("Back", onBack)
                Text("r/${post.subreddit}", color = TvRedditColors.TextMuted, fontSize = 15.sp)
            }
        }
        item {
            Text(post.title, color = TvRedditColors.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "${post.score} pts  ${post.commentCount} comments  by ${post.author}",
                color = TvRedditColors.TextMuted,
                fontSize = 14.sp,
            )
        }
        item {
            DetailMedia(post.media, post.selfText, onOpenExternal)
        }
        item {
            Text("Comments", color = TvRedditColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }
        items(comments) { comment ->
            CommentCard(comment)
        }
    }
}

@Composable
private fun DetailMedia(media: MediaAsset, selfText: String, onOpenExternal: (String) -> Unit) {
    when (media) {
        is MediaAsset.RedditVideo -> RedditVideoPlayer(media.hlsUrl)
        is MediaAsset.Image -> AsyncImage(
            model = media.url,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .aspectRatio(16 / 9f)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
        )
        is MediaAsset.Gallery -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            media.imageUrls.take(6).forEach { image ->
                AsyncImage(
                    model = image,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(16 / 9f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        is MediaAsset.YouTube -> TvButton("Open YouTube", onClick = { onOpenExternal(media.url) })
        is MediaAsset.External -> TvButton("Open link", onClick = { onOpenExternal(media.url) })
        is MediaAsset.Text -> BodyText(media.text)
        MediaAsset.None -> if (selfText.isNotBlank()) BodyText(selfText)
    }
}

@Composable
private fun RedditVideoPlayer(url: String) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    AndroidView(
        factory = {
            PlayerView(it).apply {
                this.player = player
                useController = true
            }
        },
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .aspectRatio(16 / 9f)
            .clip(RoundedCornerShape(8.dp)),
    )
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        color = TvRedditColors.TextPrimary,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel)
            .padding(18.dp),
    )
}

@Composable
private fun CommentCard(comment: CommentNode) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("${comment.author}  ${comment.score} pts", color = TvRedditColors.TextMuted, fontSize = 12.sp)
        Text(comment.body, color = TvRedditColors.TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun ChannelsScreen(
    channels: List<Channel>,
    subscriptions: List<Channel>,
    onOpen: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Header("Channels", "Public channels and logged-in subscriptions", null, false)
        }
        items(channels + subscriptions) { channel ->
            ChannelCard(channel = channel, onOpen = { onOpen(channel.title) })
        }
    }
}

@Composable
private fun ChannelCard(channel: Channel, onOpen: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .height(78.dp)
            .border(
                if (focused) BorderStroke(3.dp, TvRedditColors.Accent) else BorderStroke(1.dp, Color.Transparent),
                RoundedCornerShape(8.dp),
            )
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onOpen)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column {
            Text(channel.title, color = TvRedditColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(channel.description, color = TvRedditColors.TextMuted, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SearchScreen(
    state: TvRedditUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPost: (Post) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { Header("Search", "Open a subreddit by name", state.message, state.isLoading) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    label = { Text("Subreddit") },
                    modifier = Modifier.width(380.dp),
                )
                TvButton("Open", onSearch)
            }
        }
        item {
            PostRow(title = "Results", posts = state.searchResults, onPost = onPost)
        }
    }
}

@Composable
private fun ProfileScreen(
    state: TvRedditUiState,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Header(
            title = if (state.session.isLoggedIn) "Profile" else "Sign in",
            subtitle = if (state.session.isLoggedIn) "Personal subreddit rows are enabled" else "Read-only Reddit OAuth",
            message = state.message,
            isLoading = state.isLoading,
        )
        if (state.session.isLoggedIn) {
            TvButton("Log out", onLogout)
        } else {
            TvButton("Sign in with Reddit", onLogin)
        }
    }
}

@Composable
private fun SettingsScreen(state: TvRedditUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Header("Settings", "Internal beta defaults", state.message, state.isLoading)
        SettingLine("Mode", "Guest-first, optional login")
        SettingLine("Reddit actions", "Read-only")
        SettingLine("NSFW", "Hidden")
        SettingLine("Cache", "48 hours")
        SettingLine("API client", if (state.isClientConfigured) "Configured" else "Missing redditClientId")
    }
}

@Composable
private fun SettingLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.72f)
            .height(54.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(TvRedditColors.Panel)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TvRedditColors.TextPrimary, fontSize = 15.sp)
        Text(value, color = TvRedditColors.TextMuted, fontSize = 15.sp)
    }
}

@Composable
private fun TvButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = TvRedditColors.Accent),
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

private fun openExternal(context: Context, url: String) {
    val uri = Uri.parse(url)
    val youtubeIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.youtube.tv")
    runCatching { context.startActivity(youtubeIntent) }
        .recoverCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}
