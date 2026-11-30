package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.localization.Localization
import io.github.ntvien.liquidglass.GlassDefaults
import io.github.ntvien.liquidglass.component.LiquidSurface
import io.github.ntvien.liquidglass.component.LiquidTab
import io.github.ntvien.liquidglass.component.LiquidTabBar
import io.github.ntvien.liquidglass.component.LiquidTabLabels
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class WaterMorphTabItem(
    val route: String,
    val text: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

@Composable
fun rememberWaterMorphTabs(appLanguage: String): List<WaterMorphTabItem> {
    return remember(appLanguage) {
        listOf(
            WaterMorphTabItem("home", Localization.get("tab_library", appLanguage), Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
            WaterMorphTabItem("explore", Localization.get("tab_explore", appLanguage), Icons.Filled.Explore, Icons.Outlined.Explore),
            WaterMorphTabItem("folders", Localization.get("tab_folders", appLanguage), Icons.Filled.Folder, Icons.Outlined.Folder),
            WaterMorphTabItem("favorites", Localization.get("tab_favorites", appLanguage), Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
            WaterMorphTabItem("settings", Localization.get("tab_settings", appLanguage), Icons.Filled.Settings, Icons.Outlined.Settings)
        )
    }
}

@Composable
fun WaterMorphNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    appLanguage: String,
    modifier: Modifier = Modifier
) {
    val tabItems = rememberWaterMorphTabs(appLanguage)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val effectiveTab = if (activeTab == "about") "settings" else activeTab
    var previousTab by remember { mutableStateOf(effectiveTab) }

    LaunchedEffect(effectiveTab) {
        if (previousTab != effectiveTab) {
            previousTab = effectiveTab
            launch { WaterMorphSoundSynth.playLift(context) }
            launch {
                delay(70)
                WaterMorphSoundSynth.playTravel(context)
            }
            launch {
                delay(160)
                WaterMorphSoundSynth.playLanding(context)
            }
        }
    }

    val liquidTabs = remember(tabItems, effectiveTab) {
        tabItems.map { item ->
            LiquidTab(
                key = item.route,
                label = item.text,
                icon = if (effectiveTab == item.route) item.activeIcon else item.inactiveIcon
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidTabBar(
            tabs = liquidTabs,
            selectedKey = effectiveTab,
            onSelect = { key ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTabSelected(key)
            },
            modifier = Modifier
                .widthIn(max = 560.dp)
                .testTag("liquid_tab_bar"),
            labels = LiquidTabLabels.Stacked,
            hideWhenImeVisible = true,
            labelStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            ),
            selectedLabelStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun WaterMorphNavigationRail(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    appLanguage: String,
    modifier: Modifier = Modifier
) {
    val tabs = rememberWaterMorphTabs(appLanguage)
    val haptic = LocalHapticFeedback.current
    val effectiveTab = if (activeTab == "about") "settings" else activeTab

    LiquidSurface(
        modifier = modifier
            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .width(96.dp)
            .fillMaxHeight(),
        style = GlassDefaults.chrome(),
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            tabs.forEach { tab ->
                val isSelected = effectiveTab == tab.route
                GlassNavigationItem(
                    label = tab.text,
                    icon = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                    selected = isSelected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTabSelected(tab.route)
                    },
                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                )
            }
        }
    }
}
