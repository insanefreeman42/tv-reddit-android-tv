package com.tvreddit.app.cache

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PostDao {
    @Query(
        """
        SELECT * FROM cached_posts
        WHERE feedKey = :feedKey AND cachedAtEpochMillis >= :freshAfterEpochMillis
        ORDER BY sortIndex ASC
        """
    )
    suspend fun freshPosts(feedKey: String, freshAfterEpochMillis: Long): List<CachedPostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<CachedPostEntity>)

    @Query("DELETE FROM cached_posts WHERE feedKey = :feedKey")
    suspend fun clearFeed(feedKey: String)

    @Query("DELETE FROM cached_posts WHERE personal = 1")
    suspend fun clearPersonal()

    @Transaction
    suspend fun replaceFeed(feedKey: String, posts: List<CachedPostEntity>) {
        clearFeed(feedKey)
        insertAll(posts)
    }
}

