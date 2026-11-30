package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_SOUND_ENABLED = "sound_enabled"
        const val KEY_SOUND_VOLUME = "sound_volume"
        const val KEY_ENABLED_FORMATS = "enabled_formats"

        // New visual settings keys
        const val KEY_VIDEO_PREVIEW_ENABLED = "video_preview_enabled"
        const val KEY_USE_VIDEO_THUMBNAIL = "use_video_thumbnail"
        const val KEY_USE_AUDIO_ARTWORK = "use_audio_artwork"
        const val KEY_USE_DEFAULT_LOGO_FALLBACK = "use_default_logo_fallback"
        const val KEY_FRAME_EXTRACTION_QUALITY = "frame_ext_quality"
        const val KEY_CACHE_MEDIA_PREVIEWS = "cache_media_previews"
        const val KEY_SIMPLIFIED_MODE = "simplified_mode"

        // Background settings keys
        const val KEY_BG_TYPE = "bg_type"
        const val KEY_CUSTOM_BG_URI = "custom_bg_uri"
        const val KEY_BG_BLUR = "bg_blur"
        const val KEY_BG_OPACITY = "bg_opacity"
        const val KEY_BG_MOTION_STRENGTH = "bg_motion"
        const val KEY_BG_DIM = "bg_dim"
        const val KEY_BG_AUTO_THEME = "bg_auto_theme"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_REDUCED_TRANSPARENCY = "reduced_transparency"

        val DEFAULT_AUDIO_FORMATS = listOf("MP3", "WAV", "FLAC", "AAC", "OGG", "OPUS", "M4A", "WMA", "AMR")
        val DEFAULT_VIDEO_FORMATS = listOf("MP4", "MKV", "AVI", "MOV", "WEBM", "FLV", "WMV", "M4V", "3GP", "MPEG", "TS", "3G2", "ASF")
    }

    val isLowEndDevice: Boolean by lazy {
        try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            val isLowRam = activityManager?.isLowRamDevice == true
            val runtime = Runtime.getRuntime()
            val processors = runtime.availableProcessors()
            // Devices with low RAM or single/dual/quad-core processors are considered low-end
            isLowRam || processors <= 4
        } catch (e: Exception) {
            false
        }
    }

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "ar") ?: "ar"
        set(value) {
            prefs.edit().putString(KEY_LANGUAGE, value).apply()
        }

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()
        }

    var soundVolume: Float
        get() = prefs.getFloat(KEY_SOUND_VOLUME, 0.8f)
        set(value) {
            prefs.edit().putFloat(KEY_SOUND_VOLUME, value).apply()
        }

    // Media Display & Visual Identity getters/setters with Adaptive Performance mode
    var videoPreviewEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIDEO_PREVIEW_ENABLED, !isLowEndDevice)
        set(value) = prefs.edit().putBoolean(KEY_VIDEO_PREVIEW_ENABLED, value).apply()

    var useVideoThumbnail: Boolean
        get() = prefs.getBoolean(KEY_USE_VIDEO_THUMBNAIL, true)
        set(value) = prefs.edit().putBoolean(KEY_USE_VIDEO_THUMBNAIL, value).apply()

    var useAudioArtwork: Boolean
        get() = prefs.getBoolean(KEY_USE_AUDIO_ARTWORK, true)
        set(value) = prefs.edit().putBoolean(KEY_USE_AUDIO_ARTWORK, value).apply()

    var useDefaultLogoFallback: Boolean
        get() = prefs.getBoolean(KEY_USE_DEFAULT_LOGO_FALLBACK, true)
        set(value) = prefs.edit().putBoolean(KEY_USE_DEFAULT_LOGO_FALLBACK, value).apply()

    var frameExtractionQuality: String
        get() {
            val defaultQuality = if (isLowEndDevice) "Low" else "Medium"
            return prefs.getString(KEY_FRAME_EXTRACTION_QUALITY, defaultQuality) ?: defaultQuality
        }
        set(value) = prefs.edit().putString(KEY_FRAME_EXTRACTION_QUALITY, value).apply()

    var cacheMediaPreviews: Boolean
        get() = prefs.getBoolean(KEY_CACHE_MEDIA_PREVIEWS, true)
        set(value) = prefs.edit().putBoolean(KEY_CACHE_MEDIA_PREVIEWS, value).apply()

    var simplifiedMode: Boolean
        get() = prefs.getBoolean(KEY_SIMPLIFIED_MODE, isLowEndDevice)
        set(value) = prefs.edit().putBoolean(KEY_SIMPLIFIED_MODE, value).apply()

    // Application Backgrounds getters/setters
    var backgroundType: String
        get() {
            val defaultStyle = if (isLowEndDevice) "Minimal Motion" else "Liquid Motion"
            return prefs.getString(KEY_BG_TYPE, defaultStyle) ?: defaultStyle
        }
        set(value) = prefs.edit().putString(KEY_BG_TYPE, value).apply()

    var customBackgroundUri: String
        get() = prefs.getString(KEY_CUSTOM_BG_URI, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CUSTOM_BG_URI, value).apply()

    var bgBlur: Float
        get() {
            val userBlur = prefs.getFloat(KEY_BG_BLUR, if (isLowEndDevice) 0f else 48f)
            return if (isLowEndDevice) userBlur.coerceAtMost(16f) else userBlur
        }
        set(value) = prefs.edit().putFloat(KEY_BG_BLUR, value).apply()

    var bgOpacity: Float
        get() = prefs.getFloat(KEY_BG_OPACITY, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_BG_OPACITY, value).apply()

    var bgMotionStrength: Float
        get() {
            val defaultMotion = if (isLowEndDevice) 0f else 1.0f
            val userMotion = prefs.getFloat(KEY_BG_MOTION_STRENGTH, defaultMotion)
            return if (isLowEndDevice) userMotion.coerceAtMost(0.2f) else userMotion
        }
        set(value) = prefs.edit().putFloat(KEY_BG_MOTION_STRENGTH, value).apply()

    var bgDim: Float
        get() = prefs.getFloat(KEY_BG_DIM, 0.12f)
        set(value) = prefs.edit().putFloat(KEY_BG_DIM, value).apply()

    var bgAutoTheme: Boolean
        get() = prefs.getBoolean(KEY_BG_AUTO_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_BG_AUTO_THEME, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var reducedTransparency: Boolean
        get() = prefs.getBoolean(KEY_REDUCED_TRANSPARENCY, false)
        set(value) = prefs.edit().putBoolean(KEY_REDUCED_TRANSPARENCY, value).apply()

    fun getEnabledFormats(): Set<String> {
        val allDefaults = (DEFAULT_AUDIO_FORMATS + DEFAULT_VIDEO_FORMATS).toSet()
        return prefs.getStringSet(KEY_ENABLED_FORMATS, allDefaults) ?: allDefaults
    }

    fun setEnabledFormats(formats: Set<String>) {
        prefs.edit().putStringSet(KEY_ENABLED_FORMATS, formats).apply()
    }

    fun setFormatEnabled(format: String, enabled: Boolean) {
        val current = getEnabledFormats().toMutableSet()
        if (enabled) {
            current.add(format.uppercase())
        } else {
            current.remove(format.uppercase())
        }
        setEnabledFormats(current)
    }

    fun isFormatEnabled(format: String): Boolean {
        return getEnabledFormats().contains(format.uppercase())
    }
}
