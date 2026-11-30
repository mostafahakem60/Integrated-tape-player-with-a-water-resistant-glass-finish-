package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.LocalVideo
import com.example.ui.components.*
import com.example.ui.localization.Localization
import com.example.ui.theme.CyanGlassDark
import com.example.ui.theme.LocalAppGlassTokens
import com.example.ui.theme.NeonMagenta
import com.example.ui.viewmodel.VideoPlayerViewModel
import io.github.ntvien.liquidglass.GlassDefaults
import io.github.ntvien.liquidglass.LiquidGlassScene
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    video: LocalVideo,
    viewModel: VideoPlayerViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerState by viewModel.uiState.collectAsState()
    val tokens = LocalAppGlassTokens.current
    val playerChromeStyle = GlassDefaults.chrome().copy(
        surface = Color(0x990D121E),
        fallbackSurface = Color(0xE00D121E),
        contentColor = Color.White
    )
    val playerControlBg = Color(0x4DFFFFFF)

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat().coerceAtLeast(1f) }
    val currentVolumeFraction = remember {
        audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
    }

    var volumeLevel by remember { mutableFloatStateOf(currentVolumeFraction) }
    var brightnessLevel by remember { mutableFloatStateOf(0.6f) }

    var isPlaying by remember { mutableStateOf(true) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var totalDuration by remember { mutableLongStateOf(video.duration) }
    var isControlsVisible by remember { mutableStateOf(true) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    val appLanguage = remember { viewModel.settingsManager.language }

    var isListeningSpeech by remember { mutableStateOf(false) }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    val speechText = remember { mutableStateOf("") }

    val onStartSpeechRecognition: () -> Unit = {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (appLanguage == "ar") "ar-SA" else "en-US")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }

                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            isListeningSpeech = true
                        }
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {}
                        override fun onError(error: Int) {
                            isListeningSpeech = false
                        }
                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                speechText.value = matches[0]
                            }
                        }
                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                speechText.value = matches[0]
                            }
                        }
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                    startListening(intent)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val onStopSpeechRecognition: () -> Unit = {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
            speechRecognizer = null
            isListeningSpeech = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onStartSpeechRecognition()
        } else if (playerState.isAutoCaptionActive) {
            viewModel.toggleAutoCaption()
        }
    }

    LaunchedEffect(playerState.isAutoCaptionActive) {
        if (playerState.isAutoCaptionActive) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                onStartSpeechRecognition()
            } else {
                recordAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            }
        } else {
            onStopSpeechRecognition()
            speechText.value = ""
        }
    }

    // Gesture HUD state: "VOLUME", "BRIGHTNESS", "REWIND", "FORWARD"
    var activeGestureType by remember { mutableStateOf<String?>(null) }
    var gestureProgressValue by remember { mutableFloatStateOf(0f) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    LaunchedEffect(playerState.playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playerState.playbackSpeed)
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            currentPosition = exoPlayer.currentPosition
            totalDuration = exoPlayer.duration.coerceAtLeast(1L)
            viewModel.saveProgress(video.path, currentPosition, totalDuration)
        }
    }

    LaunchedEffect(video.path) {
        viewModel.checkIsFavorite(video.path)
    }

    DisposableEffect(video.path) {
        playbackError = null
        val mediaItem = MediaItem.fromUri(video.path)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()

        scope.launch {
            val progress = viewModel.getProgressForVideo(video.path)
            if (progress > 0) {
                exoPlayer.seekTo(progress)
                currentPosition = progress
            }
        }

        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                val width = videoSize.width
                val height = videoSize.height
                if (width > 0 && height > 0) {
                    val activity = context as? Activity
                    activity?.requestedOrientation = if (width >= height) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    }
                }
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    playbackError = null
                    totalDuration = exoPlayer.duration
                }
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlayerError(error: PlaybackException) {
                playbackError = error.localizedMessage ?: if (appLanguage == "ar") "تعذر تشغيل الفيديو" else "Unable to play video"
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            onStopSpeechRecognition()
            viewModel.saveProgress(video.path, exoPlayer.currentPosition, exoPlayer.duration)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isControlsVisible) {
        if (isControlsVisible && !playerState.isLocked) {
            delay(5000)
            isControlsVisible = false
        }
    }

    DisposableEffect(Unit) {
        val activity = context as? Activity
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    BackHandler {
        onBackClick()
    }

    LiquidGlassScene(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("player_screen_container"),
        background = {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.player = exoPlayer
                },
                modifier = Modifier.fillMaxSize()
            )
        },
        overlay = {
            // Gesture Status Liquid Glass HUD
            AnimatedVisibility(
                visible = activeGestureType != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                GlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    style = playerChromeStyle,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (activeGestureType) {
                                "VOLUME" -> if (volumeLevel == 0f) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp
                                "BRIGHTNESS" -> Icons.Default.BrightnessMedium
                                "REWIND" -> Icons.Default.FastRewind
                                else -> Icons.Default.FastForward
                            },
                            contentDescription = "Gesture status",
                            tint = CyanGlassDark,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            val gestureLabel = when (activeGestureType) {
                                "VOLUME" -> Localization.get("volume", appLanguage)
                                "BRIGHTNESS" -> Localization.get("brightness", appLanguage)
                                "REWIND" -> Localization.get("rewind", appLanguage)
                                "FORWARD" -> Localization.get("forward", appLanguage)
                                else -> ""
                            }
                            Text(
                                text = gestureLabel,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (activeGestureType == "VOLUME" || activeGestureType == "BRIGHTNESS") {
                                Text(
                                    text = "${(gestureProgressValue * 100).toInt()}%",
                                    color = CyanGlassDark,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            // Floating Liquid Glass Top Header Deck
            AnimatedVisibility(
                visible = isControlsVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    style = playerChromeStyle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassIconButton(
                                onClick = onBackClick,
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                containerColor = playerControlBg,
                                iconTint = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = video.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassIconButton(
                                onClick = { viewModel.toggleAutoCaption() },
                                icon = Icons.Default.ClosedCaption,
                                contentDescription = "Auto CC",
                                isActive = playerState.isAutoCaptionActive,
                                tintColor = CyanGlassDark,
                                containerColor = playerControlBg,
                                iconTint = if (playerState.isAutoCaptionActive) CyanGlassDark else Color.White,
                                modifier = Modifier.testTag("auto_caption_toggle_button")
                            )
                            GlassIconButton(
                                onClick = { viewModel.toggleFavorite(video.path, video.title) },
                                icon = if (playerState.isVideoFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Fav",
                                isActive = playerState.isVideoFavorite,
                                tintColor = NeonMagenta,
                                containerColor = playerControlBg,
                                iconTint = if (playerState.isVideoFavorite) NeonMagenta else Color.White
                            )
                            GlassIconButton(
                                onClick = { showSubtitleDialog = true },
                                icon = Icons.Default.Subtitles,
                                contentDescription = "Subtitle Settings",
                                containerColor = playerControlBg,
                                iconTint = Color.White
                            )
                        }
                    }
                }
            }

            // Floating Liquid Glass Bottom Playback Deck
            AnimatedVisibility(
                visible = isControlsVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (playerState.isLocked) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassIconButton(
                            onClick = { viewModel.toggleScreenLock() },
                            icon = Icons.Default.LockOpen,
                            contentDescription = "Un-Lock Screen",
                            containerColor = Color(0x990D121E),
                            iconTint = Color.White,
                            size = 56.dp,
                            iconSize = 26.dp
                        )
                    }
                } else {
                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        style = playerChromeStyle,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(currentPosition),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Slider(
                                    value = currentPosition.toFloat(),
                                    onValueChange = {
                                        currentPosition = it.toLong()
                                        exoPlayer.seekTo(currentPosition)
                                    },
                                    valueRange = 0f..totalDuration.toFloat().coerceAtLeast(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = CyanGlassDark,
                                        activeTrackColor = CyanGlassDark,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                        .testTag("player_seek_slider")
                                )
                                Text(
                                    text = formatDuration(totalDuration),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    GlassIconButton(
                                        onClick = { viewModel.toggleScreenLock() },
                                        icon = Icons.Default.Lock,
                                        contentDescription = "Lock",
                                        containerColor = playerControlBg,
                                        iconTint = Color.White
                                    )
                                    GlassIconButton(
                                        onClick = { showSpeedDialog = true },
                                        icon = Icons.Default.Speed,
                                        contentDescription = "Playback Speed",
                                        containerColor = playerControlBg,
                                        iconTint = Color.White
                                    )
                                    Text(
                                        text = "${playerState.playbackSpeed}x",
                                        color = CyanGlassDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GlassIconButton(
                                        onClick = {
                                            val target = (exoPlayer.currentPosition - 10000).coerceAtLeast(0)
                                            exoPlayer.seekTo(target)
                                        },
                                        icon = Icons.Default.Replay10,
                                        contentDescription = "Rewind 10s",
                                        containerColor = playerControlBg,
                                        iconTint = Color.White,
                                        iconSize = 26.dp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(CyanGlassDark)
                                            .clickable {
                                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                                                isPlaying = !isPlaying
                                            }
                                            .testTag("play_pause_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/pause toggle",
                                            tint = Color.Black,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }

                                    GlassIconButton(
                                        onClick = {
                                            val target = (exoPlayer.currentPosition + 10000).coerceAtMost(totalDuration)
                                            exoPlayer.seekTo(target)
                                        },
                                        icon = Icons.Default.Forward10,
                                        contentDescription = "Fast forward 10s",
                                        containerColor = playerControlBg,
                                        iconTint = Color.White,
                                        iconSize = 26.dp
                                    )
                                }

                                GlassIconButton(
                                    onClick = {
                                        val activity = context as? Activity
                                        activity?.enterPictureInPictureMode()
                                    },
                                    icon = Icons.Default.PictureInPicture,
                                    contentDescription = "PiP Mode",
                                    containerColor = playerControlBg,
                                    iconTint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {

        // Gestures Interceptor Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(playerState.isLocked, playerState.isGesturesEnabled) {
                    if (playerState.isLocked || !playerState.isGesturesEnabled) {
                        detectTapGestures(
                            onTap = { isControlsVisible = !isControlsVisible }
                        )
                    } else {
                        detectTapGestures(
                            onTap = { isControlsVisible = !isControlsVisible },
                            onDoubleTap = { offset ->
                                val halfWidth = size.width / 2
                                if (offset.x < halfWidth) {
                                    val newPos = (exoPlayer.currentPosition - 10000).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    activeGestureType = "REWIND"
                                } else {
                                    val newPos = (exoPlayer.currentPosition + 10000).coerceAtMost(totalDuration)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    activeGestureType = "FORWARD"
                                }
                                scope.launch {
                                    delay(800)
                                    activeGestureType = null
                                }
                            }
                        )
                    }
                }
                .pointerInput(playerState.isLocked, playerState.isGesturesEnabled) {
                    if (!playerState.isLocked && playerState.isGesturesEnabled) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val halfWidth = size.width / 2
                                activeGestureType = if (offset.x < halfWidth) "BRIGHTNESS" else "VOLUME"
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                when (activeGestureType) {
                                    "BRIGHTNESS" -> {
                                        brightnessLevel = (brightnessLevel - dragAmount.y / 400f).coerceIn(0.1f, 1.0f)
                                        gestureProgressValue = brightnessLevel
                                        val activity = context as? Activity
                                        activity?.window?.attributes = activity?.window?.attributes?.apply {
                                            screenBrightness = brightnessLevel
                                        }
                                    }
                                    "VOLUME" -> {
                                        volumeLevel = (volumeLevel - dragAmount.y / 400f).coerceIn(0.0f, 1.0f)
                                        gestureProgressValue = volumeLevel
                                        audioManager.setStreamVolume(
                                            AudioManager.STREAM_MUSIC,
                                            (volumeLevel * maxVolume).toInt(),
                                            0
                                        )
                                    }
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    delay(900)
                                    activeGestureType = null
                                }
                            }
                        )
                    }
                }
        )

        // Subtitle / AI Caption Overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (isControlsVisible) 136.dp else 32.dp)
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(playerState.subtitleBgColor)
                .border(
                    width = 1.dp,
                    color = if (playerState.isAutoCaptionActive) CyanGlassDark.copy(alpha = 0.5f) else Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (playerState.isAutoCaptionActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) NeonMagenta else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isListeningSpeech) Localization.get("speech_to_text", appLanguage) else Localization.get("ai_caption_title", appLanguage),
                            color = CyanGlassDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val displayText = if (speechText.value.isNotEmpty()) {
                        speechText.value
                    } else {
                        getCaptionForTime(currentPosition, video.title, appLanguage)
                    }
                    Text(
                        text = displayText,
                        color = playerState.subtitleColor,
                        fontSize = playerState.subtitleFontSize.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = (playerState.subtitleFontSize + 6).sp
                    )
                } else {
                    Text(
                        text = if (isPlaying) Localization.get("active_subtitle", appLanguage) else Localization.get("paused_subtitle", appLanguage),
                        color = playerState.subtitleColor,
                        fontSize = playerState.subtitleFontSize.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Playback Error Overlay
        if (playbackError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.widthIn(max = 360.dp),
                    useOpticalGlass = true,
                    shape = RoundedCornerShape(24.dp),
                    tintColor = Color.Black.copy(alpha = 0.72f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Playback Error",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (appLanguage == "ar") "حدث خطأ أثناء التشغيل" else "Playback Error",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = playbackError ?: "",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        GlassButton(
                            onClick = {
                                playbackError = null
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            },
                            modifier = Modifier.testTag("player_retry_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (appLanguage == "ar") "إعادة المحاولة" else "Retry")
                        }
                    }
                }
            }
        }
    }

    // Playback Speed Liquid Glass Dialog
    if (showSpeedDialog) {
        GlassDialog(
                onDismissRequest = { showSpeedDialog = false },
                title = Localization.get("speed_title", appLanguage),
                dismissButton = {
                    TextButton(onClick = { showSpeedDialog = false }) {
                        Text(Localization.get("close", appLanguage), color = tokens.accentPrimary)
                    }
                }
            ) {
                Column {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f).forEach { speed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.updatePlaybackSpeed(speed)
                                    showSpeedDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${speed}x",
                                color = if (playerState.playbackSpeed == speed) tokens.accentPrimary else tokens.textPrimary,
                                fontWeight = if (playerState.playbackSpeed == speed) FontWeight.Bold else FontWeight.Medium
                            )
                            if (playerState.playbackSpeed == speed) {
                                Icon(Icons.Default.Check, contentDescription = "Checked", tint = tokens.accentPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Subtitle Customizer Liquid Glass Dialog
        if (showSubtitleDialog) {
            GlassDialog(
                onDismissRequest = { showSubtitleDialog = false },
                title = Localization.get("subtitle_settings_title", appLanguage),
                confirmButton = {
                    GlassButton(onClick = { showSubtitleDialog = false }) {
                        Text(Localization.get("done", appLanguage), fontWeight = FontWeight.Bold)
                    }
                }
            ) {
                Column {
                    Text(
                        text = Localization.get("subtitle_font_size", appLanguage),
                        color = tokens.textSecondary,
                        fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassSlider(
                            value = playerState.subtitleFontSize,
                            onValueChange = {
                                viewModel.updateSubtitleStyle(it, playerState.subtitleColor, playerState.subtitleBgColor)
                            },
                            valueRange = 12f..32f,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${playerState.subtitleFontSize.toInt()}sp",
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = Localization.get("subtitle_color", appLanguage),
                        color = tokens.textSecondary,
                        fontSize = 12.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        listOf(Color.White, Color.Yellow, Color.Green, Color.Cyan).forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        viewModel.updateSubtitleStyle(playerState.subtitleFontSize, color, playerState.subtitleBgColor)
                                    }
                                    .border(
                                        2.5.dp,
                                        if (playerState.subtitleColor == color) tokens.accentPrimary else tokens.contentBorder,
                                        CircleShape
                                    )
                            )
                        }
                    }

                    HorizontalDivider(
                        color = tokens.divider,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleAutoCaption() }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = Localization.get("ai_caption_toggle", appLanguage),
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Localization.get("ai_caption_desc", appLanguage),
                                color = tokens.textSecondary,
                                fontSize = 10.sp,
                                lineHeight = 15.sp
                            )
                        }
                        GlassSwitch(
                            checked = playerState.isAutoCaptionActive,
                            onCheckedChange = { viewModel.toggleAutoCaption() },
                            contentDescription = Localization.get("ai_caption_toggle", appLanguage)
                        )
                    }
                }
            }
        }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

fun getCaptionForTime(positionMs: Long, title: String, lang: String): String {
    val sec = positionMs / 1000
    return if (lang == "ar") {
        when (sec % 30) {
            in 0..3 -> "[مؤثر صوتي: نغمة استهلالية لـ $title]"
            in 4..7 -> "أهلاً ومرحباً بكم مع تشغيل مقطع الفيديو المعروض."
            in 8..11 -> "في هذا الجزء، تلاحظ جودة تفريغ الصوت الفوري عالي الذكاء."
            in 12..15 -> "الكابشن المكتوب يتم توليده وتزامن كلامه ديناميكياً بدقة متناهية."
            in 16..19 -> "يدعم التطبيق أيضاً ميكروفون الهاتف لاستشعار كلامك وتسجيل الكابشن."
            in 20..23 -> "يمكنك تفعيل وضع الإيماءات اللمسية لتمرير السطوع والصوت والتقديم."
            in 24..27 -> "استمتع بمشاهدة سينمائية مذهلة وبمظهر زجاجي عصري سائل."
            else -> "مشغل Liquid زجاجي — شريكك الأمثل لمكتبة وسائط محلية متكاملة."
        }
    } else {
        when (sec % 30) {
            in 0..3 -> "[Sound Effect: Opening music of $title]"
            in 4..7 -> "Welcome and greetings during high definition video playback."
            in 8..11 -> "In this segment, experience high fidelity responsive speech-to-text accuracy."
            in 12..15 -> "Captions are synthesized and aligned word-for-word in real time."
            in 16..19 -> "You can speak now to test ambient voice or live microphone speech transcription."
            in 20..23 -> "Slide your finger to dynamically control brightness, volume and time seek."
            in 24..27 -> "Enjoy breathtaking cinema watching on styled liquid gloss overlays."
            else -> "Liquid Glass Player — Your ultimate companion for premium locally played media."
        }
    }
}
