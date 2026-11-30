package com.example.data.utility

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.Log
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

object MediaMetadataExtractor {
    private const val TAG = "MediaExtractor"

    // Multi-tier in-memory LruCache:
    // 1. Poster Frame cache (Stores up to 60 bitmaps of sizes determined by quality)
    private val posterCache = LruCache<String, Bitmap>(60)
    // 2. Audio Cover Art cache (Stores up to 40 decodings of embedded album arts)
    private val audioArtCache = LruCache<String, Bitmap>(40)
    // 3. Multi-frame Animated Preview cache (Stores up to 12 sets of 5-frame animations)
    private val previewCache = LruCache<String, List<Bitmap>>(12)

    // Disk Cache Directory helpers
    private fun getThumbCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "media_thumbnails")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getPreviewCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "media_previews")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun hashPath(path: String): String {
        return try {
            val digest = MessageDigest.getInstance("MD5")
            digest.update(path.toByteArray())
            val messageDigest = digest.digest()
            val hexString = StringBuilder()
            for (b in messageDigest) {
                val octet = b.toInt() and 0xff
                val hex = Integer.toHexString(octet)
                if (hex.length == 1) hexString.append('0')
                hexString.append(hex)
            }
            hexString.toString()
        } catch (e: Exception) {
            path.hashCode().toString()
        }
    }

    private fun getTargetSize(quality: String): Pair<Int, Int> {
        return when (quality.uppercase()) {
            "LOW" -> Pair(160, 90)
            "HIGH" -> Pair(640, 360)
            else -> Pair(320, 180) // MEDIUM (default)
        }
    }

    /**
     * Extracts a single high-quality poster frame from a video file.
     * Uses disk caching to persist extracted frames over app sessions.
     */
    suspend fun getPosterFrame(
        context: Context,
        path: String,
        quality: String = "Medium",
        cacheEnabled: Boolean = true
    ): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${hashPath(path)}_$quality"

        // Step 1: Memory Cache Hit
        if (cacheEnabled) {
            posterCache.get(key)?.let { return@withContext it }
        }

        // Step 2: Disk Cache Hit
        val cacheFile = File(getThumbCacheDir(context), "$key.jpg")
        if (cacheEnabled && cacheFile.exists()) {
            try {
                val bitmap = BitmapFactory.decodeFile(cacheFile.absolutePath)
                if (bitmap != null) {
                    posterCache.put(key, bitmap)
                    return@withContext bitmap
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to decode disk-cached thumbnail: ${e.message}")
            }
        }

        // Step 3: Run Extraction using MediaMetadataRetriever
        val retriever = MediaMetadataRetriever()
        var bitmap: Bitmap? = null
        try {
            if (path.startsWith("http://") || path.startsWith("https://")) {
                retriever.setDataSource(path, HashMap())
            } else {
                retriever.setDataSource(path)
            }

            // Extract frame at 10% of duration to bypass black screen intro
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val duration = durationStr?.toLongOrNull() ?: 0L
            val targetTimeUs = if (duration > 2000L) {
                (duration * 0.1).toLong() * 1000 // 10% point
            } else {
                1000000L // 1 second fallback
            }

            val targetSize = getTargetSize(quality)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                try {
                    bitmap = retriever.getScaledFrameAtTime(
                        targetTimeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        targetSize.first,
                        targetSize.second
                    )
                } catch (e: Throwable) {
                    // Fallback if scaling method fails or throws
                    bitmap = retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
            } else {
                bitmap = retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }

            // Scale if needed (for older versions or if ScaledFrame was unavailable)
            if (bitmap != null && (bitmap.width > targetSize.first || bitmap.height > targetSize.second)) {
                bitmap = Bitmap.createScaledBitmap(bitmap, targetSize.first, targetSize.second, true)
            }

            // Save to cache
            if (bitmap != null) {
                if (cacheEnabled) {
                    posterCache.put(key, bitmap)
                    // Write to Disk Cache asynchronously path
                    try {
                        FileOutputStream(cacheFile).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed saving disk cache frame: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Retriever failed on path: $path, error: ${e.message}")
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // Ignore release errors
            }
        }

        return@withContext bitmap
    }

    /**
     * Extracts embedded album artwork (Cover Art) from an audio file container.
     */
    suspend fun getAudioArtwork(
        context: Context,
        path: String,
        cacheEnabled: Boolean = true
    ): Bitmap? = withContext(Dispatchers.IO) {
        val key = hashPath(path)

        // Step 1: Memory Cache Hit
        if (cacheEnabled) {
            audioArtCache.get(key)?.let { return@withContext it }
        }

        // Step 2: Disk Cache Hit
        val cacheFile = File(getThumbCacheDir(context), "audio_$key.jpg")
        if (cacheEnabled && cacheFile.exists()) {
            try {
                val bitmap = BitmapFactory.decodeFile(cacheFile.absolutePath)
                if (bitmap != null) {
                    audioArtCache.put(key, bitmap)
                    return@withContext bitmap
                }
            } catch (e: Exception) {
                Log.e(TAG, "Decoding disk cover art failed: ${e.message}")
            }
        }

        // Step 3: Extract from Audio File
        val retriever = MediaMetadataRetriever()
        var bitmap: Bitmap? = null
        try {
            if (path.startsWith("http://") || path.startsWith("https://")) {
                retriever.setDataSource(path, HashMap())
            } else {
                retriever.setDataSource(path)
            }

            val artBytes = retriever.embeddedPicture
            if (artBytes != null) {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 2 // Optimize scale decoder
                }
                bitmap = BitmapFactory.decodeByteArray(artBytes, 0, artBytes.size, options)
            }

            // Save elements
            if (bitmap != null) {
                if (cacheEnabled) {
                    audioArtCache.put(key, bitmap)
                    try {
                        FileOutputStream(cacheFile).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Writing audio disk cache failed: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Audio Artwork extraction error: ${e.message}")
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // Ignore
            }
        }

        return@withContext bitmap
    }

    /**
     * Generates a 5-frame animation sequence representation for direct video previews.
     */
    suspend fun getVideoPreviewSequence(
        context: Context,
        path: String,
        quality: String = "Medium",
        cacheEnabled: Boolean = true
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val key = "${hashPath(path)}_prepreview_$quality"

        // Memory cache hit
        if (cacheEnabled) {
            previewCache.get(key)?.let { return@withContext it }
        }

        // Disk cache hit check for all 5 frames
        val previewsList = mutableListOf<Bitmap>()
        var foundOnDisk = true
        for (i in 0 until 5) {
            val cacheFile = File(getPreviewCacheDir(context), "${key}_$i.jpg")
            if (cacheFile.exists()) {
                val b = BitmapFactory.decodeFile(cacheFile.absolutePath)
                if (b != null) {
                    previewsList.add(b)
                } else {
                    foundOnDisk = false
                    break
                }
            } else {
                foundOnDisk = false
                break
            }
        }

        if (cacheEnabled && foundOnDisk && previewsList.size == 5) {
            previewCache.put(key, previewsList)
            return@withContext previewsList
        }

        // Fresh Extraction of 5 frames
        previewsList.clear()
        val retriever = MediaMetadataRetriever()
        try {
            if (path.startsWith("http://") || path.startsWith("https://")) {
                retriever.setDataSource(path, HashMap())
            } else {
                retriever.setDataSource(path)
            }

            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val duration = durationStr?.toLongOrNull() ?: 0L

            val targetSize = getTargetSize(quality)

            // Extract frames across intervals e.g. 10%, 20%, 30%, 40%, 50%
            val intervals = listOf(0.12f, 0.22f, 0.32f, 0.42f, 0.52f)

            for (i in 0 until 5) {
                val pct = intervals[i]
                val timeUs = if (duration > 2000L) {
                    (duration * pct).toLong() * 1000
                } else {
                    (i * 1000000L) // 1s spacing fallback
                }

                var frame: Bitmap? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    try {
                        frame = retriever.getScaledFrameAtTime(
                            timeUs,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                            targetSize.first,
                            targetSize.second
                        )
                    } catch (t: Throwable) {
                        frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    }
                } else {
                    frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }

                if (frame != null && (frame.width > targetSize.first || frame.height > targetSize.second)) {
                    frame = Bitmap.createScaledBitmap(frame, targetSize.first, targetSize.second, true)
                }

                if (frame != null) {
                    previewsList.add(frame)
                    // Disk save
                    if (cacheEnabled) {
                        val cacheFile = File(getPreviewCacheDir(context), "${key}_$i.jpg")
                        try {
                            FileOutputStream(cacheFile).use { out ->
                                frame.compress(Bitmap.CompressFormat.JPEG, 80, out)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Saving frame sequence failed: ${e.message}")
                        }
                    }
                } else {
                    // Fallback to previous frame if one fails, or poster thumbnail
                    val fallback = previewsList.lastOrNull() ?: getPosterFrame(context, path, quality, cacheEnabled)
                    if (fallback != null) {
                        previewsList.add(fallback)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed extracting preview frames sequence list: ${e.message}")
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // Ignore
            }
        }

        // Return whatever frames we got, fallback if empty
        if (previewsList.isNotEmpty()) {
            if (cacheEnabled && previewsList.size == 5) {
                previewCache.put(key, previewsList)
            }
            return@withContext previewsList
        }

        // Complete empty fallback
        return@withContext emptyList()
    }
}
