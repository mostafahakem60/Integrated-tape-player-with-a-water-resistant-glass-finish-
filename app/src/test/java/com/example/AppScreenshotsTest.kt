package com.example

import android.Manifest
import android.app.Application
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsManager
import com.example.data.local.VideoDatabase
import com.example.data.repository.VideoRepository
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.WaterMorphNavigationBar
import com.example.ui.screens.*
import com.example.ui.theme.LocalChromeBackdrop
import com.example.ui.theme.LocalVitroBackdrop
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VideoPlayerViewModel
import com.example.ui.viewmodel.VideoScannerViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AppScreenshotsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun prepareTestDeps(
        language: String = "en",
        themeMode: String = "dark",
        seedDb: Boolean = true
    ): Triple<SettingsManager, VideoScannerViewModel, VideoPlayerViewModel> {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.READ_MEDIA_VIDEO)

        val settingsManager = SettingsManager(app).apply {
            this.language = language
            this.themeMode = themeMode
            this.reducedTransparency = false
            this.isSoundEnabled = false
            this.videoPreviewEnabled = false
            this.useVideoThumbnail = false
            this.useDefaultLogoFallback = true
            this.simplifiedMode = false
        }

        val db = Room.inMemoryDatabaseBuilder(app, VideoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = VideoRepository(app, db.videoDao())

        if (seedDb) {
            runBlocking {
                val demos = repo.getDemoStreamingVideos()
                repo.toggleFavorite(demos[0])
                repo.toggleFavorite(demos[1])
                repo.toggleFavorite(demos[2])
                repo.saveProgress(demos[0].path, 245_000L, demos[0].duration)
                repo.saveProgress(demos[1].path, 31_000L, demos[1].duration)
                repo.saveProgress(demos[2].path, 412_000L, demos[2].duration)
            }
        }

        val scannerVm = VideoScannerViewModel(repo, settingsManager)
        scannerVm.setPermissionGranted(true)
        // Allow background coroutine in refreshVideos() to settle
        Thread.sleep(350)

        val playerVm = VideoPlayerViewModel(repo, settingsManager)
        return Triple(settingsManager, scannerVm, playerVm)
    }

    @Composable
    private fun ScreenShotShell(
        darkTheme: Boolean,
        appLanguage: String,
        activeTab: String,
        content: @Composable () -> Unit
    ) {
        val bgBackdrop = rememberGlassBackdrop()
        val chromeBackdrop = rememberGlassBackdrop()
        val layoutDirection = if (appLanguage == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

        MyApplicationTheme(
            darkTheme = darkTheme,
            reducedTransparency = false
        ) {
            CompositionLocalProvider(
                LocalVitroBackdrop provides bgBackdrop,
                LocalChromeBackdrop provides chromeBackdrop,
                LocalLayoutDirection provides layoutDirection
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassBackdrop(chromeBackdrop)
                    ) {
                        LiquidGlassBackground {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = Color.Transparent
                            ) { paddingValues ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(paddingValues)
                                ) {
                                    content()
                                }
                            }
                        }
                    }

                    WaterMorphNavigationBar(
                        activeTab = activeTab,
                        onTabSelected = {},
                        appLanguage = appLanguage,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }

    @Test
    fun capture_01_splash_dark() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            val bgBackdrop = rememberGlassBackdrop()
            val chromeBackdrop = rememberGlassBackdrop()
            MyApplicationTheme(darkTheme = true, reducedTransparency = false) {
                CompositionLocalProvider(
                    LocalVitroBackdrop provides bgBackdrop,
                    LocalChromeBackdrop provides chromeBackdrop
                ) {
                    SplashScreen(onNavigateToHome = {}, appLanguage = "en")
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(900)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/01_splash_dark.png")
    }

    @Test
    fun capture_02_home_dark() {
        val (_, scannerVm, _) = prepareTestDeps(language = "en", themeMode = "dark")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "home") {
                HomeScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/02_home_dark.png")
    }

    @Test
    fun capture_03_home_light_rtl() {
        val (_, scannerVm, _) = prepareTestDeps(language = "ar", themeMode = "light")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = false, appLanguage = "ar", activeTab = "home") {
                HomeScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "ar"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/03_home_light_ar.png")
    }

    @Test
    fun capture_04_explore_dark() {
        val (_, scannerVm, _) = prepareTestDeps(language = "en", themeMode = "dark")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "explore") {
                ExploreScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/04_explore_dark.png")
    }

    @Test
    fun capture_05_folders_dark() {
        val (_, scannerVm, _) = prepareTestDeps(language = "en", themeMode = "dark")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "folders") {
                FoldersScreen(
                    viewModel = scannerVm,
                    onFolderClick = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/05_folders_dark.png")
    }

    @Test
    fun capture_06_favorites_dark() {
        val (_, scannerVm, _) = prepareTestDeps(language = "en", themeMode = "dark")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "favorites") {
                FavoritesScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/06_favorites_dark.png")
    }

    @Test
    fun capture_07_settings_dark() {
        val (_, _, playerVm) = prepareTestDeps(language = "en", themeMode = "dark")
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "settings") {
                SettingsScreen(
                    playerViewModel = playerVm,
                    onNavigateToAbout = {},
                    appLanguage = "en",
                    onLanguageChanged = {}
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/07_settings_dark.png")
    }

    @Test
    fun capture_08_about_dark() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(darkTheme = true, appLanguage = "en", activeTab = "settings") {
                AboutScreen(
                    onBackClick = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/08_about_dark.png")
    }
}
