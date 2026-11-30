package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SettingsManager
import com.example.ui.components.*
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.theme.NeonMagenta
import com.example.ui.viewmodel.VideoPlayerViewModel
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.scrollEdgeEffect

@Composable
fun SettingsScreen(
    playerViewModel: VideoPlayerViewModel,
    onNavigateToAbout: () -> Unit,
    appLanguage: String,
    onLanguageChanged: (String) -> Unit,
    onRefreshFormats: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val playerState by playerViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val settingsManager = playerViewModel.settingsManager
    val tokens = LocalVitroTokens.current

    // Appearance & Accessibility states
    var themeMode by remember { mutableStateOf(settingsManager.themeMode) }
    var reducedTransparency by remember { mutableStateOf(settingsManager.reducedTransparency) }

    // Sound local states
    var isSoundEnabled by remember { mutableStateOf(settingsManager.isSoundEnabled) }
    var soundVolume by remember { mutableStateOf(settingsManager.soundVolume) }

    // Media Display & Visual Identity tracking states
    var videoPreviewEnabled by remember { mutableStateOf(settingsManager.videoPreviewEnabled) }
    var useVideoThumbnail by remember { mutableStateOf(settingsManager.useVideoThumbnail) }
    var useAudioArtwork by remember { mutableStateOf(settingsManager.useAudioArtwork) }
    var useDefaultLogoFallback by remember { mutableStateOf(settingsManager.useDefaultLogoFallback) }
    var frameExtractionQuality by remember { mutableStateOf(settingsManager.frameExtractionQuality) }
    var cacheMediaPreviews by remember { mutableStateOf(settingsManager.cacheMediaPreviews) }
    var simplifiedMode by remember { mutableStateOf(settingsManager.simplifiedMode) }

    // Background settings tracking states
    var backgroundType by remember { mutableStateOf(settingsManager.backgroundType) }
    var customBackgroundUri by remember { mutableStateOf(settingsManager.customBackgroundUri) }
    var bgBlur by remember { mutableStateOf(settingsManager.bgBlur) }
    var bgOpacity by remember { mutableStateOf(settingsManager.bgOpacity) }
    var bgMotionStrength by remember { mutableStateOf(settingsManager.bgMotionStrength) }
    var bgDim by remember { mutableStateOf(settingsManager.bgDim) }
    var bgAutoTheme by remember { mutableStateOf(settingsManager.bgAutoTheme) }

    val customWallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val uriStr = uri.toString()
            customBackgroundUri = uriStr
            settingsManager.customBackgroundUri = uriStr
            backgroundType = "Custom Wallpaper"
            settingsManager.backgroundType = "Custom Wallpaper"
        }
    }

    val audioExtensions = listOf("MP3", "WAV", "FLAC", "AAC", "OGG")
    val videoExtensions = listOf("MP4", "MKV", "AVI", "MOV", "WEBM")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        GlassTopBar(
            title = Localization.get("settings_title", appLanguage),
            subtitle = Localization.get("settings_subtitle", appLanguage)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .then(
                    if (!tokens.reducedTransparency) {
                        Modifier.scrollEdgeEffect(
                            top = 12.dp,
                            bottom = 96.dp,
                            style = ScrollEdgeEffectStyle.Soft
                        )
                    } else Modifier
                )
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Section 0: Appearance & Liquid Glass
            SettingsSectionHeader(title = Localization.get("theme_section", appLanguage))
            GlassCard(
                useOpticalGlass = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Appearance",
                            tint = tokens.accentPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = Localization.get("theme_mode_title", appLanguage),
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = Localization.get("theme_mode_desc", appLanguage),
                                color = tokens.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    GlassSegmentedControl(
                        options = listOf(
                            "system" to Localization.get("theme_system", appLanguage),
                            "light" to Localization.get("theme_light", appLanguage),
                            "dark" to Localization.get("theme_dark", appLanguage)
                        ),
                        selectedOption = themeMode,
                        onOptionSelected = { mode ->
                            themeMode = mode
                            settingsManager.themeMode = mode
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_mode_segmented")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.divider)
                    Spacer(modifier = Modifier.height(14.dp))

                    SettingsSwitchRow(
                        title = Localization.get("reduced_transparency_title", appLanguage),
                        subtitle = Localization.get("reduced_transparency_desc", appLanguage),
                        checked = reducedTransparency,
                        onCheckedChange = { checked ->
                            reducedTransparency = checked
                            settingsManager.reducedTransparency = checked
                        },
                        icon = Icons.Default.Contrast,
                        switchModifier = Modifier.testTag("reduced_transparency_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 1: Language Switcher
            SettingsSectionHeader(title = Localization.get("language_section", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = Localization.get("language_select", appLanguage),
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (appLanguage == "ar") "العربية نشطة حالياً" else "English is currently active",
                                    color = tokens.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        GlassSegmentedControl(
                            options = listOf("en" to "EN", "ar" to "AR"),
                            selectedOption = appLanguage,
                            onOptionSelected = { lang ->
                                settingsManager.language = lang
                                onLanguageChanged(lang)
                            },
                            modifier = Modifier.width(124.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 2: Interactive Water UI Audio Synthesizer
            SettingsSectionHeader(title = Localization.get("synth_audio_settings", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = Localization.get("enable_sfx", appLanguage),
                        subtitle = Localization.get("sfx_desc", appLanguage),
                        checked = isSoundEnabled,
                        onCheckedChange = { checked ->
                            isSoundEnabled = checked
                            settingsManager.isSoundEnabled = checked
                            WaterMorphSoundSynth.isSoundEnabled = checked
                        },
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        switchModifier = Modifier.testTag("sfx_enable_switch")
                    )

                    if (isSoundEnabled) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = Localization.get("sfx_volume", appLanguage),
                                color = tokens.textPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${(soundVolume * 100).toInt()}%",
                                color = tokens.accentPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Slider(
                            value = soundVolume,
                            onValueChange = { level ->
                                soundVolume = level
                                settingsManager.soundVolume = level
                                WaterMorphSoundSynth.uiSoundVolume = level
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = tokens.accentPrimary,
                                activeTrackColor = tokens.accentPrimary,
                                inactiveTrackColor = tokens.divider
                            ),
                            modifier = Modifier.testTag("sfx_volume_slider")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 3: Formats Visibility Filter
            SettingsSectionHeader(title = Localization.get("format_filters_title", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Localization.get("video_formats", appLanguage),
                        color = tokens.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ResponsiveFormatGrid(
                        extensions = videoExtensions,
                        settingsManager = settingsManager,
                        activeColor = tokens.accentPrimary,
                        onRefreshFormats = onRefreshFormats
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = Localization.get("audio_formats", appLanguage),
                        color = tokens.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ResponsiveFormatGrid(
                        extensions = audioExtensions,
                        settingsManager = settingsManager,
                        activeColor = NeonMagenta,
                        onRefreshFormats = onRefreshFormats
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 4: Gestures Config
            SettingsSectionHeader(title = Localization.get("gestures_section", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = Localization.get("enable_gestures", appLanguage),
                        subtitle = Localization.get("gestures_desc", appLanguage),
                        checked = playerState.isGesturesEnabled,
                        onCheckedChange = { playerViewModel.toggleGesturesEnabled(it) },
                        icon = Icons.Default.Gesture,
                        switchModifier = Modifier.testTag("gestures_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 5: Media Display & Visual Identity
            SettingsSectionHeader(title = Localization.get("media_display_section", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = Localization.get("simplified_mode_title", appLanguage),
                        subtitle = Localization.get("simplified_mode_desc", appLanguage),
                        checked = simplifiedMode,
                        onCheckedChange = { checked ->
                            simplifiedMode = checked
                            settingsManager.simplifiedMode = checked
                        }
                    )

                    if (!simplifiedMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = tokens.divider)
                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsSwitchRow(
                            title = Localization.get("video_preview_title", appLanguage),
                            subtitle = Localization.get("video_preview_desc", appLanguage),
                            checked = videoPreviewEnabled,
                            onCheckedChange = { checked ->
                                videoPreviewEnabled = checked
                                settingsManager.videoPreviewEnabled = checked
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsSwitchRow(
                            title = Localization.get("use_video_thumbnail_title", appLanguage),
                            subtitle = Localization.get("use_video_thumbnail_desc", appLanguage),
                            checked = useVideoThumbnail,
                            onCheckedChange = { checked ->
                                useVideoThumbnail = checked
                                settingsManager.useVideoThumbnail = checked
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsSwitchRow(
                            title = Localization.get("use_audio_artwork_title", appLanguage),
                            subtitle = Localization.get("use_audio_artwork_desc", appLanguage),
                            checked = useAudioArtwork,
                            onCheckedChange = { checked ->
                                useAudioArtwork = checked
                                settingsManager.useAudioArtwork = checked
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsSwitchRow(
                            title = Localization.get("use_default_logo_title", appLanguage),
                            subtitle = Localization.get("use_default_logo_desc", appLanguage),
                            checked = useDefaultLogoFallback,
                            onCheckedChange = { checked ->
                                useDefaultLogoFallback = checked
                                settingsManager.useDefaultLogoFallback = checked
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = tokens.divider)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = Localization.get("frame_quality_title", appLanguage),
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSegmentedControl(
                            options = listOf("Low" to "Low", "Medium" to "Medium", "High" to "High"),
                            selectedOption = frameExtractionQuality,
                            onOptionSelected = { quality ->
                                frameExtractionQuality = quality
                                settingsManager.frameExtractionQuality = quality
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SettingsSwitchRow(
                            title = Localization.get("cache_previews_title", appLanguage),
                            subtitle = if (appLanguage == "ar") {
                                "حفظ الإطارات مؤقتاً في الذاكرة لضمان تمرير فائق الانسيابية"
                            } else {
                                "Keep thumbnails parsed in memory for fluid scroll speed"
                            },
                            checked = cacheMediaPreviews,
                            onCheckedChange = { checked ->
                                cacheMediaPreviews = checked
                                settingsManager.cacheMediaPreviews = checked
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 6: Application Backgrounds
            SettingsSectionHeader(title = Localization.get("app_backgrounds_title", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Localization.get("background_type_title", appLanguage),
                        color = tokens.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val bgStyles = listOf(
                        "Liquid Motion",
                        "Aurora Glow",
                        "Neon Waves",
                        "Cyber Gradient",
                        "Floating Particles",
                        "Space Ambient",
                        "Minimal Motion"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bgStyles.chunked(2).forEach { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chunk.forEach { style ->
                                    GlassChip(
                                        text = style,
                                        isSelected = backgroundType == style,
                                        onClick = {
                                            backgroundType = style
                                            settingsManager.backgroundType = style
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (chunk.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.divider)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (appLanguage == "ar") "خلفية مخصصة من الاستوديو" else "Custom Wallpaper from Device",
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (customBackgroundUri.isNotEmpty()) {
                                    if (appLanguage == "ar") "خلفية مخصصة نشطة حالياً" else "Custom wallpaper currently active"
                                } else {
                                    Localization.get("select_custom_bg", appLanguage)
                                },
                                color = if (customBackgroundUri.isNotEmpty()) tokens.accentPrimary else tokens.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (customBackgroundUri.isNotEmpty() || backgroundType == "Custom Wallpaper") {
                                GlassIconButton(
                                    onClick = {
                                        customBackgroundUri = ""
                                        settingsManager.customBackgroundUri = ""
                                        backgroundType = "Liquid Motion"
                                        settingsManager.backgroundType = "Liquid Motion"
                                    },
                                    icon = Icons.Default.Delete,
                                    contentDescription = "Clear custom background",
                                    iconTint = NeonMagenta
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            GlassButton(
                                onClick = { customWallpaperLauncher.launch("image/*") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (appLanguage == "ar") "تصفح" else "Pick",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.divider)
                    Spacer(modifier = Modifier.height(14.dp))

                    SettingsSliderItem(
                        label = Localization.get("blur_amount_title", appLanguage),
                        valueText = "${bgBlur.toInt()} dp",
                        value = bgBlur,
                        onValueChange = {
                            bgBlur = it
                            settingsManager.bgBlur = it
                        },
                        valueRange = 0f..100f
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SettingsSliderItem(
                        label = Localization.get("opacity_title", appLanguage),
                        valueText = "${(bgOpacity * 100).toInt()}%",
                        value = bgOpacity,
                        onValueChange = {
                            bgOpacity = it
                            settingsManager.bgOpacity = it
                        },
                        valueRange = 0f..1f
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SettingsSliderItem(
                        label = Localization.get("motion_strength_title", appLanguage),
                        valueText = when (bgMotionStrength) {
                            0f -> if (appLanguage == "ar") "مجمد" else "Static"
                            1.0f -> if (appLanguage == "ar") "طبيعي" else "Normal"
                            else -> String.format("%.1fx", bgMotionStrength)
                        },
                        value = bgMotionStrength,
                        onValueChange = {
                            bgMotionStrength = it
                            settingsManager.bgMotionStrength = it
                        },
                        valueRange = 0f..2f
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SettingsSliderItem(
                        label = Localization.get("dim_background_title", appLanguage),
                        valueText = "${(bgDim * 100).toInt()}%",
                        value = bgDim,
                        onValueChange = {
                            bgDim = it
                            settingsManager.bgDim = it
                        },
                        valueRange = 0f..0.8f
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingsSwitchRow(
                        title = Localization.get("auto_theme_matching_title", appLanguage),
                        subtitle = if (appLanguage == "ar") {
                            "تكييف الألوان لإراحة العين والتحسين التلقائي"
                        } else {
                            "Color harmonies adjust for optimal eye safety"
                        },
                        checked = bgAutoTheme,
                        onCheckedChange = { checked ->
                            bgAutoTheme = checked
                            settingsManager.bgAutoTheme = checked
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 7: Subtitle Customizer
            SettingsSectionHeader(title = Localization.get("subtitles_section", appLanguage))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "Font size",
                                tint = tokens.accentPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = Localization.get("subtitle_font_size", appLanguage),
                                color = tokens.textPrimary,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "${playerState.subtitleFontSize.toInt()} sp",
                            color = tokens.accentPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Slider(
                        value = playerState.subtitleFontSize,
                        onValueChange = {
                            playerViewModel.updateSubtitleStyle(it, playerState.subtitleColor, playerState.subtitleBgColor)
                        },
                        valueRange = 12f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = tokens.accentPrimary,
                            activeTrackColor = tokens.accentPrimary,
                            inactiveTrackColor = tokens.divider
                        ),
                        modifier = Modifier.testTag("subtitle_size_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = Localization.get("subtitle_color", appLanguage),
                        color = tokens.textSecondary,
                        fontSize = 12.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        val colorsList = listOf(Color.White, Color.Yellow, Color.Green, Color.Cyan, NeonMagenta)
                        colorsList.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        playerViewModel.updateSubtitleStyle(
                                            playerState.subtitleFontSize,
                                            color,
                                            playerState.subtitleBgColor
                                        )
                                    }
                                    .border(
                                        2.5.dp,
                                        if (playerState.subtitleColor == color) tokens.accentPrimary else tokens.contentBorder,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (playerState.subtitleColor == color) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected color",
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section 8: System / Info Redirects
            SettingsSectionHeader(title = Localization.get("support_section", appLanguage))
            GlassCard(
                onClick = onNavigateToAbout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.accentPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "About",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = Localization.get("about_app", appLanguage),
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = Localization.get("about_desc", appLanguage),
                                color = tokens.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open",
                        tint = tokens.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(136.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val tokens = LocalVitroTokens.current
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        color = tokens.accentPrimary,
        fontSize = 13.sp,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    switchModifier: Modifier = Modifier
) {
    val tokens = LocalVitroTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column {
                Text(
                    text = title,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = tokens.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
        GlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescription = title,
            modifier = switchModifier
        )
    }
}

@Composable
private fun SettingsSliderItem(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    val tokens = LocalVitroTokens.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = tokens.textPrimary,
                fontSize = 13.sp
            )
            Text(
                text = valueText,
                color = tokens.accentPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = tokens.accentPrimary,
                activeTrackColor = tokens.accentPrimary,
                inactiveTrackColor = tokens.divider
            )
        )
    }
}

@Composable
fun ResponsiveFormatGrid(
    extensions: List<String>,
    settingsManager: SettingsManager,
    activeColor: Color,
    onRefreshFormats: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val width = maxWidth
        val colCount = when {
            width < 320.dp -> 2
            width < 450.dp -> 3
            width < 600.dp -> 4
            else -> 5
        }
        val spacing = if (width < 320.dp) 6.dp else 8.dp
        val chunks = extensions.chunked(colCount)

        Column(
            verticalArrangement = Arrangement.spacedBy(spacing),
            modifier = Modifier.fillMaxWidth()
        ) {
            chunks.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    rowItems.forEach { ext ->
                        var isEnabled by remember(ext) { mutableStateOf(settingsManager.isFormatEnabled(ext)) }
                        GlassChip(
                            text = ext,
                            isSelected = isEnabled,
                            accentColor = activeColor,
                            leadingIcon = if (isEnabled) Icons.Default.Check else Icons.Default.Add,
                            onClick = {
                                val newVal = !isEnabled
                                isEnabled = newVal
                                settingsManager.setFormatEnabled(ext, newVal)
                                onRefreshFormats()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (rowItems.size < colCount) {
                        repeat(colCount - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
