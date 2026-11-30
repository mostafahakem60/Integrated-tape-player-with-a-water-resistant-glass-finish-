package com.example

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.SettingsManager
import com.example.data.local.VideoDatabase
import com.example.data.model.LocalVideo
import com.example.data.repository.VideoRepository
import com.example.ui.components.*
import com.example.ui.localization.Localization
import com.example.ui.screens.*
import com.example.ui.theme.LocalChromeBackdrop
import com.example.ui.theme.LocalVitroBackdrop
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VideoPlayerViewModel
import com.example.ui.viewmodel.VideoScannerViewModel
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsManager = SettingsManager(applicationContext)

        WaterMorphSoundSynth.isSoundEnabled = settingsManager.isSoundEnabled
        WaterMorphSoundSynth.uiSoundVolume = settingsManager.soundVolume

        val database = VideoDatabase.getDatabase(applicationContext)
        val repository = VideoRepository(applicationContext, database.videoDao())

        val factory = ViewModelFactory(repository, settingsManager)
        val scannerViewModel = ViewModelProvider(this, factory)[VideoScannerViewModel::class.java]
        val playerViewModel = ViewModelProvider(this, factory)[VideoPlayerViewModel::class.java]

        setContent {
            var themeMode by remember { mutableStateOf(settingsManager.themeMode) }
            var reducedTransparency by remember { mutableStateOf(settingsManager.reducedTransparency) }

            DisposableEffect(applicationContext) {
                val prefs = applicationContext.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    when (key) {
                        "theme_mode" -> themeMode = settingsManager.themeMode
                        "reduced_transparency" -> reducedTransparency = settingsManager.reducedTransparency
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
            }

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }

            val bgBackdrop = rememberGlassBackdrop()
            val chromeBackdrop = rememberGlassBackdrop()

            MyApplicationTheme(
                darkTheme = isDarkTheme,
                reducedTransparency = reducedTransparency
            ) {
                CompositionLocalProvider(
                    LocalVitroBackdrop provides bgBackdrop,
                    LocalChromeBackdrop provides chromeBackdrop
                ) {
                    var appLanguage by remember { mutableStateOf(settingsManager.language) }
                    var showSplash by remember { mutableStateOf(true) }
                    var currentVideoToPlay by remember { mutableStateOf<LocalVideo?>(null) }
                    var activeBottomTab by remember { mutableStateOf("home") }
                    var filteredFolderName by remember { mutableStateOf("") }

                    val isRtl = appLanguage == "ar"
                    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

                    CompositionLocalProvider(
                        LocalLayoutDirection provides layoutDirection
                    ) {
                        if (showSplash) {
                            SplashScreen(
                                onNavigateToHome = { showSplash = false },
                                appLanguage = appLanguage
                            )
                        } else if (currentVideoToPlay != null) {
                            PlayerScreen(
                                video = currentVideoToPlay!!,
                                viewModel = playerViewModel,
                                onBackClick = { currentVideoToPlay = null }
                            )
                        } else {
                            BackHandler(enabled = filteredFolderName.isNotEmpty()) {
                                filteredFolderName = ""
                            }
                            BackHandler(enabled = filteredFolderName.isEmpty() && activeBottomTab != "home" && activeBottomTab != "about") {
                                activeBottomTab = "home"
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val useNavigationRail = maxWidth >= 840.dp

                                // Tier 2 Backdrop captures background + scrolling content for floating chrome refraction
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (!reducedTransparency) {
                                                Modifier.glassBackdrop(chromeBackdrop)
                                            } else Modifier
                                        )
                                ) {
                                    LiquidGlassBackground {
                                        Scaffold(
                                            modifier = Modifier.fillMaxSize(),
                                            containerColor = Color.Transparent
                                        ) { paddingValues ->
                                            val startInset = if (useNavigationRail) 116.dp else paddingValues.calculateStartPadding(layoutDirection)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(
                                                        top = paddingValues.calculateTopPadding(),
                                                        start = startInset,
                                                        end = paddingValues.calculateEndPadding(layoutDirection)
                                                    )
                                            ) {
                                                when (activeBottomTab) {
                                                    "home" -> {
                                                        if (filteredFolderName.isNotEmpty()) {
                                                            Column(modifier = Modifier.fillMaxSize()) {
                                                                GlassTopBar(
                                                                    title = "${Localization.get("folder_prefix", appLanguage)}: ${File(filteredFolderName).name.ifEmpty { "Downloads" }}",
                                                                    navigationIcon = {
                                                                        GlassIconButton(
                                                                            onClick = { filteredFolderName = "" },
                                                                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                                                                            contentDescription = Localization.get("clear_filter", appLanguage)
                                                                        )
                                                                    },
                                                                    modifier = Modifier.padding(horizontal = 16.dp)
                                                                )
                                                                HomeScreen(
                                                                    viewModel = scannerViewModel,
                                                                    onNavigateToPlayer = { currentVideoToPlay = it },
                                                                    modifier = Modifier.weight(1f),
                                                                    folderPathFilter = filteredFolderName,
                                                                    appLanguage = appLanguage
                                                                )
                                                            }
                                                        } else {
                                                            HomeScreen(
                                                                viewModel = scannerViewModel,
                                                                onNavigateToPlayer = { currentVideoToPlay = it },
                                                                appLanguage = appLanguage
                                                            )
                                                        }
                                                    }
                                                    "explore" -> {
                                                        ExploreScreen(
                                                            viewModel = scannerViewModel,
                                                            onNavigateToPlayer = { currentVideoToPlay = it },
                                                            appLanguage = appLanguage
                                                        )
                                                    }
                                                    "folders" -> {
                                                        FoldersScreen(
                                                            viewModel = scannerViewModel,
                                                            onFolderClick = { name ->
                                                                filteredFolderName = name
                                                                activeBottomTab = "home"
                                                            },
                                                            appLanguage = appLanguage
                                                        )
                                                    }
                                                    "favorites" -> {
                                                        FavoritesScreen(
                                                            viewModel = scannerViewModel,
                                                            onNavigateToPlayer = { currentVideoToPlay = it },
                                                            appLanguage = appLanguage
                                                        )
                                                    }
                                                    "settings" -> {
                                                        SettingsScreen(
                                                            playerViewModel = playerViewModel,
                                                            onNavigateToAbout = { activeBottomTab = "about" },
                                                            appLanguage = appLanguage,
                                                            onLanguageChanged = { newLang ->
                                                                appLanguage = newLang
                                                            },
                                                            onRefreshFormats = { scannerViewModel.applyCurrentFilters() }
                                                        )
                                                    }
                                                    "about" -> {
                                                        AboutScreen(
                                                            onBackClick = { activeBottomTab = "settings" },
                                                            appLanguage = appLanguage
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Floating Navigation Chrome (Sibling above chromeBackdrop for genuine optical refraction)
                                if (useNavigationRail) {
                                    WaterMorphNavigationRail(
                                        activeTab = activeBottomTab,
                                        onTabSelected = { tabName ->
                                            activeBottomTab = tabName
                                            if (tabName != "home") {
                                                filteredFolderName = ""
                                            }
                                        },
                                        appLanguage = appLanguage,
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    )
                                } else {
                                    WaterMorphNavigationBar(
                                        activeTab = activeBottomTab,
                                        onTabSelected = { tabName ->
                                            activeBottomTab = tabName
                                            if (tabName != "home") {
                                                filteredFolderName = ""
                                            }
                                        },
                                        appLanguage = appLanguage,
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ViewModelFactory(
    private val repository: VideoRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VideoScannerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VideoScannerViewModel(repository, settingsManager) as T
        }
        if (modelClass.isAssignableFrom(VideoPlayerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VideoPlayerViewModel(repository, settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
