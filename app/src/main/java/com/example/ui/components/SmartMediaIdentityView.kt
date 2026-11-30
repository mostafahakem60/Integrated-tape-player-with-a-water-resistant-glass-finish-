package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SettingsManager
import com.example.data.model.LocalVideo
import com.example.data.utility.MediaMetadataExtractor
import com.example.ui.theme.LocalAppGlassTokens
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun SmartMediaIdentityView(
    video: LocalVideo,
    settingsManager: SettingsManager,
    modifier: Modifier = Modifier,
    isGridView: Boolean = true
) {
    val context = LocalContext.current
    val extension = video.fileExtension.uppercase()
    val isAudio = SettingsManager.DEFAULT_AUDIO_FORMATS.contains(extension)

    if (settingsManager.simplifiedMode) {
        SimplifiedPlaceholderView(
            isAudio = isAudio,
            extension = extension,
            modifier = modifier
        )
        return
    }

    var displayBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewFrames by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var currentFrameIndex by remember { mutableIntStateOf(0) }
    var showFallback by remember { mutableStateOf(false) }

    val isPreviewEnabled = settingsManager.videoPreviewEnabled && !isAudio

    LaunchedEffect(video.path, isPreviewEnabled) {
        delay(120)
        showFallback = false
        displayBitmap = null
        previewFrames = emptyList()

        if (isAudio) {
            if (settingsManager.useAudioArtwork) {
                val artwork = MediaMetadataExtractor.getAudioArtwork(context, video.path, settingsManager.cacheMediaPreviews)
                if (artwork != null) {
                    displayBitmap = artwork
                } else {
                    showFallback = settingsManager.useDefaultLogoFallback
                }
            } else {
                showFallback = settingsManager.useDefaultLogoFallback
            }
        } else {
            if (isPreviewEnabled) {
                val frames = MediaMetadataExtractor.getVideoPreviewSequence(
                    context,
                    video.path,
                    quality = settingsManager.frameExtractionQuality,
                    cacheEnabled = settingsManager.cacheMediaPreviews
                )
                if (frames.isNotEmpty()) {
                    previewFrames = frames
                } else if (settingsManager.useVideoThumbnail) {
                    val poster = MediaMetadataExtractor.getPosterFrame(
                        context,
                        video.path,
                        quality = settingsManager.frameExtractionQuality,
                        cacheEnabled = settingsManager.cacheMediaPreviews
                    )
                    if (poster != null) {
                        displayBitmap = poster
                    } else {
                        showFallback = settingsManager.useDefaultLogoFallback
                    }
                } else {
                    showFallback = settingsManager.useDefaultLogoFallback
                }
            } else if (settingsManager.useVideoThumbnail) {
                val poster = MediaMetadataExtractor.getPosterFrame(
                    context,
                    video.path,
                    quality = settingsManager.frameExtractionQuality,
                    cacheEnabled = settingsManager.cacheMediaPreviews
                )
                if (poster != null) {
                    displayBitmap = poster
                } else {
                    showFallback = settingsManager.useDefaultLogoFallback
                }
            } else {
                showFallback = settingsManager.useDefaultLogoFallback
            }
        }
    }

    if (previewFrames.isNotEmpty()) {
        LaunchedEffect(previewFrames) {
            currentFrameIndex = 0
            while (isActive) {
                delay(1200)
                currentFrameIndex = (currentFrameIndex + 1) % previewFrames.size
            }
        }
    }

    Box(modifier = modifier) {
        Crossfade(
            targetState = when {
                showFallback -> VisualState.FALLBACK
                previewFrames.isNotEmpty() -> VisualState.PREVIEW
                displayBitmap != null -> VisualState.STATIC_BITMAP
                else -> VisualState.DEFAULT_GRADIENT
            },
            animationSpec = tween(400),
            label = "MediaCrossfade"
        ) { state ->
            when (state) {
                VisualState.FALLBACK -> FallbackBrandingView(isAudio = isAudio, isGridView = isGridView)
                VisualState.PREVIEW -> {
                    val frame = previewFrames.getOrNull(currentFrameIndex)
                    if (frame != null) {
                        Image(
                            bitmap = frame.asImageBitmap(),
                            contentDescription = "Looping Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        DefaultAnimatedGradientView(isAudio = isAudio)
                    }
                }
                VisualState.STATIC_BITMAP -> {
                    displayBitmap?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Media Artwork Thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: DefaultAnimatedGradientView(isAudio = isAudio)
                }
                VisualState.DEFAULT_GRADIENT -> DefaultAnimatedGradientView(isAudio = isAudio)
            }
        }

        if (!isAudio) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Play",
                    tint = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.size(if (isGridView) 38.dp else 26.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(20.dp)
                    .background(Color(0x99060B18), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Audio Item Indicator",
                    tint = NeonMagenta,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

enum class VisualState {
    FALLBACK, PREVIEW, STATIC_BITMAP, DEFAULT_GRADIENT
}

@Composable
fun SimplifiedPlaceholderView(
    isAudio: Boolean,
    extension: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppGlassTokens.current
    val baseEnd = if (tokens.isDark) Color(0xFF131B2E) else Color(0xFFE2E8F0)
    val accent = if (isAudio) tokens.accentSecondary else tokens.accentPrimary

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(accent.copy(alpha = 0.25f), baseEnd)
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (isAudio) Icons.Default.AudioFile else Icons.Default.VideoLibrary,
                contentDescription = "Simplified Media Indicator",
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = extension,
                color = tokens.textSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun DefaultAnimatedGradientView(isAudio: Boolean) {
    val tokens = LocalAppGlassTokens.current
    val baseEnd = if (tokens.isDark) Color(0xFF0E172A) else Color(0xFFDCE7F5)
    val accent = if (isAudio) tokens.accentSecondary else tokens.accentPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), baseEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isAudio) Icons.Default.MusicNote else Icons.Default.VideoLibrary,
            contentDescription = "Media placeholder",
            tint = tokens.textTertiary.copy(alpha = 0.45f),
            modifier = Modifier.size(34.dp)
        )
    }
}

@Composable
fun FallbackBrandingView(
    isAudio: Boolean,
    isGridView: Boolean
) {
    val tokens = LocalAppGlassTokens.current
    val baseColor = if (tokens.isDark) Color(0xFF0D1322) else Color(0xFFE6EEF8)
    val accent = if (isAudio) tokens.accentSecondary else tokens.accentPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseColor)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                        radius = size.minDimension * 0.8f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isAudio) Icons.Default.AudioFile else Icons.Default.PlayArrow,
                contentDescription = "Liquid Brand Logo Fallback",
                tint = accent,
                modifier = Modifier
                    .size(if (isGridView) 34.dp else 24.dp)
                    .alpha(0.9f)
            )
            if (isGridView) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "LIQUID",
                    color = tokens.textTertiary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}
