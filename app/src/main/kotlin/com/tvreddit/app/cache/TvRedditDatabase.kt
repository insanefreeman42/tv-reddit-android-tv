package com.tvreddit.app.cache

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CachedPostEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TvRedditDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
}

