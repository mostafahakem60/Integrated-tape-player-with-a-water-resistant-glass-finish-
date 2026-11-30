package com.example

import android.Manifest
import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsManager
import com.example.data.local.VideoDatabase
import com.example.data.repository.VideoRepository
import com.example.ui.components.GlassScaffold
import com.example.ui.components.LiquidGlassBackgroundContent
import com.example.ui.components.WaterMorphNavigationBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VideoPlayerViewModel
import com.example.ui.viewmodel.VideoScannerViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.ntvien.liquidglass.GlassQuality
import io.github.ntvien.liquidglass.LiquidGlassScene
import io.github.ntvien.liquidglass.LiquidGlassTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
        reducedTransparency: Boolean = false,
        seedDb: Boolean = true
    ): Triple<SettingsManager, VideoScannerViewModel, VideoPlayerViewModel> {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )

        val settingsManager = SettingsManager(app).apply {
            this.language = language
            this.themeMode = themeMode
            this.reducedTransparency = reducedTransparency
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
        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline &&
            (scannerVm.uiState.value.isLoading || (seedDb && scannerVm.uiState.value.videos.isEmpty()))
        ) {
            Thread.sleep(50)
        }

        val playerVm = VideoPlayerViewModel(repo, settingsManager)
        return Triple(settingsManager, scannerVm, playerVm)
    }

    @Composable
    private fun ScreenShotShell(
        darkTheme: Boolean,
        appLanguage: String,
        activeTab: String,
        reducedTransparency: Boolean = false,
        onQualityObserved: ((GlassQuality) -> Unit)? = null,
        content: @Composable () -> Unit
    ) {
        val layoutDirection = if (appLanguage == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

        MyApplicationTheme(
            darkTheme = darkTheme,
            reducedTransparency = reducedTransparency
        ) {
            val currentQuality = LiquidGlassTheme.quality
            SideEffect { onQualityObserved?.invoke(currentQuality) }

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection
            ) {
                LiquidGlassScene(
                    modifier = Modifier.fillMaxSize(),
                    background = { LiquidGlassBackgroundContent() },
                    overlay = {
                        WaterMorphNavigationBar(
                            activeTab = activeTab,
                            onTabSelected = {},
                            appLanguage = appLanguage,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                ) {
                    GlassScaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = paddingValues.calculateTopPadding(),
                                    start = paddingValues.calculateStartPadding(layoutDirection),
                                    end = paddingValues.calculateEndPadding(layoutDirection)
                                )
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }

    @Test
    fun capture_01_splash_dark() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true, reducedTransparency = false) {
                SplashScreen(onNavigateToHome = {}, appLanguage = "en")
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
        composeTestRule.onNodeWithTag("liquid_tab_bar").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("liquid_tab_bar").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("explore_screen_root").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("theme_mode_segmented").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("about_back_button").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/08_about_dark.png")
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [30])
    fun verify_android11_light_theme_fallback_quality() {
        val (_, scannerVm, _) = prepareTestDeps(language = "en", themeMode = "light")
        var observedQuality: GlassQuality? = null
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(
                darkTheme = false,
                appLanguage = "en",
                activeTab = "home",
                onQualityObserved = { observedQuality = it }
            ) {
                HomeScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "en"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        assertEquals(GlassQuality.Off, observedQuality)
        composeTestRule.onNodeWithTag("liquid_tab_bar").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/09_home_light_api30.png")
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [30])
    fun verify_android11_dark_theme_fallback_quality() {
        val (_, scannerVm, _) = prepareTestDeps(language = "ar", themeMode = "dark")
        var observedQuality: GlassQuality? = null
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(
                darkTheme = true,
                appLanguage = "ar",
                activeTab = "explore",
                onQualityObserved = { observedQuality = it }
            ) {
                ExploreScreen(
                    viewModel = scannerVm,
                    onNavigateToPlayer = {},
                    appLanguage = "ar"
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        assertEquals(GlassQuality.Off, observedQuality)
        composeTestRule.onNodeWithTag("explore_screen_root").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/10_explore_dark_ar_api30.png")
    }

    @Test
    fun verify_light_settings_screen_with_reduced_effects() {
        val (_, _, playerVm) = prepareTestDeps(language = "en", themeMode = "light", reducedTransparency = true)
        var observedQuality: GlassQuality? = null
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ScreenShotShell(
                darkTheme = false,
                appLanguage = "en",
                activeTab = "settings",
                reducedTransparency = true,
                onQualityObserved = { observedQuality = it }
            ) {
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
        assertEquals(GlassQuality.Off, observedQuality)
        composeTestRule.onNodeWithTag("reduced_transparency_switch").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "../docs/screenshots/11_settings_light_reduced.png")
    }
}
