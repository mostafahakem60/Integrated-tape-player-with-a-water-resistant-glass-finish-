package com.example.data.model

import java.io.File
import java.io.Serializable

data class LocalVideo(
    val id: Long,
    val title: String,
    val path: String,
    val duration: Long,
    val size: Long,
    val folder: String,
    val dateAdded: Long,
    val isFavorite: Boolean = false,
    val lastProgress: Long = 0L,
    val folderPath: String = "",
    val resolutionWidth: Int = 0,
    val resolutionHeight: Int = 0,
    val playCount: Int = 0,
    val lastModified: Long = 0L,
    val lastWatched: Long = 0L
) : Serializable {
    val durationString: String
        get() {
            val totalSeconds = duration / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                String.format("%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }

    val sizeString: String
        get() {
            val kb = size / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            return when {
                gb >= 1.0 -> String.format("%.2f GB", gb)
                mb >= 1.0 -> String.format("%.2f MB", mb)
                else -> String.format("%.2f KB", kb)
            }
        }

    val fileExtension: String
        get() = File(path).extension.uppercase()
}
