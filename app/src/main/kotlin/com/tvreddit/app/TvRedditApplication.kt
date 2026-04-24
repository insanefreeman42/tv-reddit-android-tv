package com.tvreddit.app

import android.app.Application

class TvRedditApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

