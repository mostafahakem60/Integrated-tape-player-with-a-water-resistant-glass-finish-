package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    // Playback Progress Records
    @Query("SELECT * FROM video_progress ORDER BY lastWatched DESC")
    fun getAllProgress(): Flow<List<VideoProgress>>

    @Query("SELECT * FROM video_progress WHERE path = :path LIMIT 1")
    suspend fun getProgressForVideo(path: String): VideoProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: VideoProgress)

    @Query("DELETE FROM video_progress WHERE path = :path")
    suspend fun deleteProgress(path: String)

    @Query("DELETE FROM video_progress")
    suspend fun clearAllProgress()

    // Favorite Video Statuses
    @Query("SELECT * FROM favorite_videos ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteVideo>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_videos WHERE path = :path LIMIT 1)")
    fun observeIsFavorite(path: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_videos WHERE path = :path LIMIT 1)")
    suspend fun isFavorite(path: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteVideo)

    @Query("DELETE FROM favorite_videos WHERE path = :path")
    suspend fun removeFavorite(path: String)
}
