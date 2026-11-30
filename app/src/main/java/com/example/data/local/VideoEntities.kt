package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_progress")
data class VideoProgress(
    @PrimaryKey val path: String,
    val position: Long,
    val duration: Long,
    val lastWatched: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_videos")
data class FavoriteVideo(
    @PrimaryKey val path: String,
    val title: String,
    val addedAt: Long = System.currentTimeMillis()
)
