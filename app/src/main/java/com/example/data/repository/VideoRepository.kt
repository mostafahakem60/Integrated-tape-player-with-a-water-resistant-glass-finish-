package com.example.data.repository

import android.content.ContentResolver
import android.content.Context
import android.provider.MediaStore
import com.example.data.local.FavoriteVideo
import com.example.data.local.VideoDao
import com.example.data.local.VideoProgress
import com.example.data.model.LocalVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class VideoRepository(
    private val context: Context,
    private val videoDao: VideoDao
) {
    // Flow of favorite records from DB
    val favoriteVideosFlow: Flow<List<FavoriteVideo>> = videoDao.getAllFavorites()

    // Flow of playback progress records from DB
    val progressFlow: Flow<List<VideoProgress>> = videoDao.getAllProgress()

    // Scans local device storage for videos & audios of any format
    suspend fun scanLocalVideos(query: String = ""): List<LocalVideo> = withContext(Dispatchers.IO) {
        val mediaList = mutableListOf<LocalVideo>()
        val contentResolver: ContentResolver = context.contentResolver

        // 1. SCAN VIDEOS
        val videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val videoProjection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED
        )

        try {
            contentResolver.query(
                videoUri,
                videoProjection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(nameColumn) ?: "Video_$id"
                    val path = cursor.getString(pathColumn) ?: ""
                    val duration = cursor.getLong(durationColumn)
                    val size = cursor.getLong(sizeColumn)
                    val dateAdded = cursor.getLong(dateAddedColumn)

                    val file = File(path)
                    val folderName = file.parentFile?.name ?: "Downloads"
                    val folderPath = file.parentFile?.absolutePath ?: ""

                    if (path.isNotEmpty() && size > 1024) {
                        mediaList.add(
                            LocalVideo(
                                id = id,
                                title = title,
                                path = path,
                                duration = duration,
                                size = size,
                                folder = folderName,
                                dateAdded = dateAdded,
                                folderPath = folderPath
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. SCAN AUDIOS
        val audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val audioProjection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED
        )
        try {
            contentResolver.query(
                audioUri,
                audioProjection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(nameColumn) ?: "Audio_$id"
                    val path = cursor.getString(pathColumn) ?: ""
                    val duration = cursor.getLong(durationColumn)
                    val size = cursor.getLong(sizeColumn)
                    val dateAdded = cursor.getLong(dateAddedColumn)

                    val file = File(path)
                    val folderName = file.parentFile?.name ?: "Music"
                    val folderPath = file.parentFile?.absolutePath ?: ""

                    if (path.isNotEmpty() && size > 10240 && duration > 2000) {
                        if (mediaList.none { it.path == path }) {
                            mediaList.add(
                                LocalVideo(
                                    id = id + 1000000000L, // avoid ID collision with videos
                                    title = title,
                                    path = path,
                                    duration = duration,
                                    size = size,
                                    folder = folderName,
                                    dateAdded = dateAdded,
                                    folderPath = folderPath
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Seeding standard high-fidelity reference streams if physical storage scan returns blank
        if (mediaList.isEmpty()) {
            mediaList.addAll(getDemoStreamingVideos())
        }

        if (query.isNotEmpty()) {
            mediaList.filter { it.title.contains(query, ignoreCase = true) }
        } else {
            mediaList
        }
    }

    // Standard open-source high-fidelity demo cinematic clips for testing instantly on emulators
    fun getDemoStreamingVideos(): List<LocalVideo> {
        return listOf(
            LocalVideo(
                id = -1,
                title = "Big Buck Bunny (Cinema HD)",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = 596000,
                size = 12 * 1024 * 1024,
                folder = "Cinema Streams",
                dateAdded = System.currentTimeMillis() / 1000,
                folderPath = "/demo_streams/cinema"
            ),
            LocalVideo(
                id = -2,
                title = "Sintel Cinematic Trailer",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                duration = 52000,
                size = 6 * 1024 * 1024,
                folder = "Cinema Streams",
                dateAdded = (System.currentTimeMillis() / 1000) - 3600,
                folderPath = "/demo_streams/cinema"
            ),
            LocalVideo(
                id = -3,
                title = "Tears of Steel (Sci-Fi Demo)",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                duration = 734000,
                size = 45 * 1024 * 1024,
                folder = "Sci-Fi Loops",
                dateAdded = (System.currentTimeMillis() / 1000) - 7200,
                folderPath = "/demo_streams/scifi"
            ),
            LocalVideo(
                id = -4,
                title = "Elephant's Dream Movie",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                duration = 653000,
                size = 38 * 1024 * 1024,
                folder = "Retro CGI",
                dateAdded = (System.currentTimeMillis() / 1000) - 86400,
                folderPath = "/demo_streams/retrocgi"
            ),
            LocalVideo(
                id = -5,
                title = "For Bigger Blazes (Action Trailer)",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                duration = 15000,
                size = 3 * 1024 * 1024,
                folder = "Cinema Streams",
                dateAdded = (System.currentTimeMillis() / 1000) - 172800,
                folderPath = "/demo_streams/cinema"
            )
        )
    }

    // Favorite Actions
    suspend fun isFavorite(path: String): Boolean = videoDao.isFavorite(path)

    fun observeIsFavorite(path: String): Flow<Boolean> = videoDao.observeIsFavorite(path)

    suspend fun toggleFavorite(video: LocalVideo) {
        if (isFavorite(video.path)) {
            videoDao.removeFavorite(video.path)
        } else {
            videoDao.addFavorite(
                FavoriteVideo(
                    path = video.path,
                    title = video.title,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // Playback Progress Actions
    suspend fun saveProgress(path: String, position: Long, duration: Long) {
        if (position >= 0 && duration > 0) {
            videoDao.saveProgress(
                VideoProgress(
                    path = path,
                    position = position,
                    duration = duration,
                    lastWatched = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun getProgressForVideo(path: String): Long {
        return videoDao.getProgressForVideo(path)?.position ?: 0L
    }
}
