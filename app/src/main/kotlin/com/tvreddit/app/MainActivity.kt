package com.tvreddit.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.tvreddit.app.ui.TvRedditApp
import com.tvreddit.app.ui.TvRedditViewModel

class MainActivity : ComponentActivity() {
    private val container: AppContainer by lazy { (application as TvRedditApplication).container }
    private val viewModel: TvRedditViewModel by viewModels {
        TvRedditViewModel.Factory(container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.data?.let(viewModel::handleOAuthRedirect)
        setContent {
            TvRedditApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let(viewModel::handleOAuthRedirect)
    }
}

