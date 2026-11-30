package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SettingsManager
import com.example.data.model.LocalVideo
import com.example.ui.components.*
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalChromeBackdrop
import com.example.ui.theme.LocalVitroBackdrop
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.theme.NeonMagenta
import com.example.ui.viewmodel.SelectedTab
import com.example.ui.viewmodel.SortOption
import com.example.ui.viewmodel.VideoScannerViewModel
import com.example.ui.viewmodel.ViewMode
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.scrollEdgeEffect

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: VideoScannerViewModel,
    onNavigateToPlayer: (LocalVideo) -> Unit,
    modifier: Modifier = Modifier,
    folderPathFilter: String = "",
    appLanguage: String = "ar"
) {
    val uiState by viewModel.uiState.collectAsState()
    val tokens = LocalVitroTokens.current

    val permissionString = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val mediaPermissionState = rememberPermissionState(permission = permissionString)

    LaunchedEffect(mediaPermissionState.status.isGranted) {
        viewModel.setPermissionGranted(mediaPermissionState.status.isGranted)
    }

    LaunchedEffect(Unit) {
        if (mediaPermissionState.status.isGranted) {
            viewModel.refreshVideos()
        }
    }

    var isSearchActive by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showViewModeMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = isSearchActive) {
        viewModel.updateSearchQuery("")
        isSearchActive = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Floating Liquid Glass Header / Search Switcher
        AnimatedContent(
            targetState = isSearchActive,
            transitionSpec = {
                fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "TopAppBarAnimation"
        ) { active ->
            if (active) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassEffectContainer(spacing = 8.dp)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        onClick = {
                            viewModel.updateSearchQuery("")
                            isSearchActive = false
                        },
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Close Search"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassSearchField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = Localization.get("search_placeholder", appLanguage),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_text_field"),
                        onClear = { viewModel.updateSearchQuery("") }
                    )
                }
            } else {
                GlassTopBar(
                    title = "LIQUID PLAYER",
                    subtitle = Localization.get("library_subtitle", appLanguage),
                    actions = {
                        GlassIconButton(
                            onClick = { isSearchActive = true },
                            icon = Icons.Default.Search,
                            contentDescription = "Search"
                        )

                        Box {
                            GlassIconButton(
                                onClick = { showSortMenu = true },
                                icon = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort Options"
                            )
                            GlassMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    GlassMenuItem(
                                        text = getSortOptionLabel(option, appLanguage),
                                        isSelected = uiState.sortOption == option,
                                        onClick = {
                                            viewModel.updateSortOption(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            GlassIconButton(
                                onClick = { showViewModeMenu = true },
                                icon = when (uiState.viewMode) {
                                    ViewMode.LARGE_GRID -> Icons.Default.GridView
                                    ViewMode.COMPACT_GRID -> Icons.Default.GridOn
                                    ViewMode.DETAILED_LIST -> Icons.AutoMirrored.Filled.FormatListBulleted
                                    ViewMode.CARD_VIEW -> Icons.Default.FeaturedPlayList
                                    ViewMode.THUMBNAIL_FOCUS -> Icons.Default.CropOriginal
                                    ViewMode.MASONRY_GRID -> Icons.Default.Dashboard
                                    ViewMode.HORIZONTAL_CAROUSEL -> Icons.Default.ViewCarousel
                                    ViewMode.ADAPTIVE_RESPONSIVE_GRID -> Icons.Default.ViewQuilt
                                },
                                contentDescription = "View Mode"
                            )
                            GlassMenu(
                                expanded = showViewModeMenu,
                                onDismissRequest = { showViewModeMenu = false }
                            ) {
                                ViewMode.entries.forEach { mode ->
                                    GlassMenuItem(
                                        text = getViewModeLabel(mode, appLanguage),
                                        isSelected = uiState.viewMode == mode,
                                        onClick = {
                                            viewModel.updateViewMode(mode)
                                            showViewModeMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }

        // Sub-tabs Segmented Glass Control: ALL, RECENT, FAVORITES
        GlassSegmentedControl(
            options = listOf(
                SelectedTab.ALL to Localization.get("tab_all", appLanguage),
                SelectedTab.RECENT to Localization.get("tab_recent", appLanguage),
                SelectedTab.FAVORITES to Localization.get("tab_favorites", appLanguage)
            ),
            selectedOption = if (uiState.selectedTab == SelectedTab.FOLDERS) SelectedTab.ALL else uiState.selectedTab,
            onOptionSelected = { viewModel.selectTab(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        when {
            !uiState.permissionGranted -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        useOpticalGlass = true,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 440.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(tokens.accentPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock",
                                    tint = tokens.accentPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = Localization.get("permission_required", appLanguage),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = Localization.get("permission_desc", appLanguage),
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            GlassButton(
                                onClick = { mediaPermissionState.launchPermissionRequest() },
                                modifier = Modifier.testTag("grant_permission_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = Localization.get("grant_permission", appLanguage),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    GooglePremiumLoader(
                        color = tokens.accentPrimary,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            else -> {
                val displayListRaw = when (uiState.selectedTab) {
                    SelectedTab.ALL -> uiState.searchedVideos
                    SelectedTab.RECENT -> uiState.recentVideos
                    SelectedTab.FAVORITES -> uiState.favoriteVideos
                    SelectedTab.FOLDERS -> uiState.videos
                }
                val displayList = if (folderPathFilter.isNotEmpty()) {
                    displayListRaw.filter { it.folderPath.equals(folderPathFilter, ignoreCase = true) }
                } else {
                    displayListRaw
                }

                if (displayList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassCard(
                            useOpticalGlass = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 420.dp)
                                .padding(horizontal = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(tokens.accentPrimary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VideoLibrary,
                                        contentDescription = "Empty",
                                        tint = tokens.accentPrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = Localization.get("no_videos_found", appLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = Localization.get("no_videos_desc", appLanguage),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    val scrollEdgeMod = if (!tokens.reducedTransparency) {
                        Modifier.scrollEdgeEffect(
                            top = 12.dp,
                            bottom = 96.dp,
                            style = ScrollEdgeEffectStyle.Soft
                        )
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        when (uiState.viewMode) {
                            ViewMode.LARGE_GRID -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 156.dp),
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        GridVideoCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.COMPACT_GRID -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 108.dp),
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        CompactGridMediaCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.DETAILED_LIST -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        DetailedListMediaCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.CARD_VIEW -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        CardViewMediaCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.THUMBNAIL_FOCUS -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 156.dp),
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        ThumbnailFocusMediaCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.MASONRY_GRID -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 156.dp),
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    itemsIndexed(displayList, key = { _, video -> video.path }) { index, video ->
                                        val heightDp = when (index % 3) {
                                            0 -> 228
                                            1 -> 182
                                            else -> 204
                                        }
                                        MasonryMediaCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            heightDp = heightDp,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
                                        )
                                    }
                                }
                            }
                            ViewMode.HORIZONTAL_CAROUSEL -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.Center)
                                ) {
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 120.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(displayList, key = { it.path }) { video ->
                                            HorizontalCarouselMediaCard(
                                                video = video,
                                                settingsManager = viewModel.settingsManager,
                                                onPlayClick = { onNavigateToPlayer(video) },
                                                onFavClick = { viewModel.toggleFavorite(video) }
                                            )
                                        }
                                    }
                                }
                            }
                            ViewMode.ADAPTIVE_RESPONSIVE_GRID -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 135.dp),
                                    modifier = Modifier.fillMaxSize().then(scrollEdgeMod),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(displayList, key = { it.path }) { video ->
                                        GridVideoCard(
                                            video = video,
                                            settingsManager = viewModel.settingsManager,
                                            onPlayClick = { onNavigateToPlayer(video) },
                                            onFavClick = { viewModel.toggleFavorite(video) }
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
}

@Composable
private fun MediaBadgePill(
    text: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalVitroTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tokens.badgeScrim)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GridVideoCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(194.dp)
            .testTag("video_card_grid_${video.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )

                MediaBadgePill(
                    text = video.fileExtension,
                    textColor = tokens.accentPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )

                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(tokens.badgeScrim)
                        .clickable { onFavClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (video.isFavorite) NeonMagenta else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.sizeString,
                        fontSize = 10.sp,
                        color = tokens.textSecondary
                    )
                    Text(
                        text = video.folder,
                        fontSize = 10.sp,
                        color = tokens.accentPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 72.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ListVideoCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
            .testTag("video_card_list_${video.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(86.dp)) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = false
                )
                MediaBadgePill(
                    text = video.fileExtension,
                    textColor = tokens.accentPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                )
                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.sizeString,
                        fontSize = 11.sp,
                        color = tokens.textSecondary
                    )
                    Text(
                        text = video.folder,
                        fontSize = 11.sp,
                        color = tokens.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onFavClick,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav Toggle",
                    tint = if (video.isFavorite) NeonMagenta else tokens.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

fun getSortOptionLabel(option: SortOption, lang: String): String {
    return if (lang == "ar") {
        when (option) {
            SortOption.RECENTLY_ADDED -> "أضيف مؤخراً"
            SortOption.RECENTLY_MODIFIED -> "عدّل مؤخراً"
            SortOption.RECENTLY_PLAYED -> "شوهد مؤخراً"
            SortOption.NAME_A_Z -> "الاسم (أ ← ي)"
            SortOption.NAME_Z_A -> "الاسم (ي ← أ)"
            SortOption.LARGEST_FIRST -> "الملف الأكبر أولاً"
            SortOption.SMALLEST_FIRST -> "الملف الأصغر أولاً"
            SortOption.LONGEST_DURATION -> "المدة الأطول"
            SortOption.SHORTEST_DURATION -> "المدة الأقصر"
            SortOption.HIGHEST_RESOLUTION -> "الدقة الأعلى"
            SortOption.LOWEST_RESOLUTION -> "الدقة الأقل"
            SortOption.MOST_PLAYED -> "الأكثر تشغيلاً"
            SortOption.FAVORITES_FIRST -> "المفضلة أولاً"
            SortOption.FOLDER_A_Z -> "اسم المجلد (أ ← ي)"
            SortOption.FILE_TYPE -> "نوع الملف"
            SortOption.CUSTOM_ORDER -> "الترتيب المخصص"
        }
    } else {
        when (option) {
            SortOption.RECENTLY_ADDED -> "Recently Added"
            SortOption.RECENTLY_MODIFIED -> "Recently Modified"
            SortOption.RECENTLY_PLAYED -> "Recently Played"
            SortOption.NAME_A_Z -> "Name (A → Z)"
            SortOption.NAME_Z_A -> "Name (Z → A)"
            SortOption.LARGEST_FIRST -> "Largest File First"
            SortOption.SMALLEST_FIRST -> "Smallest File First"
            SortOption.LONGEST_DURATION -> "Longest Duration"
            SortOption.SHORTEST_DURATION -> "Shortest Duration"
            SortOption.HIGHEST_RESOLUTION -> "Highest Resolution"
            SortOption.LOWEST_RESOLUTION -> "Lowest Resolution"
            SortOption.MOST_PLAYED -> "Most Played"
            SortOption.FAVORITES_FIRST -> "Favorites First"
            SortOption.FOLDER_A_Z -> "Folder Name (A → Z)"
            SortOption.FILE_TYPE -> "File Type"
            SortOption.CUSTOM_ORDER -> "Custom Order"
        }
    }
}

fun getViewModeLabel(mode: ViewMode, lang: String): String {
    return if (lang == "ar") {
        when (mode) {
            ViewMode.LARGE_GRID -> "شبكة كبيرة"
            ViewMode.COMPACT_GRID -> "شبكة مدمجة"
            ViewMode.DETAILED_LIST -> "قائمة مفصلة"
            ViewMode.CARD_VIEW -> "عرض البطاقات"
            ViewMode.THUMBNAIL_FOCUS -> "تركيز الصور"
            ViewMode.MASONRY_GRID -> "شبكة مائلة (ماسوني)"
            ViewMode.HORIZONTAL_CAROUSEL -> "شريط أفقي متتابع"
            ViewMode.ADAPTIVE_RESPONSIVE_GRID -> "شبكة مستجيبة مرنة"
        }
    } else {
        when (mode) {
            ViewMode.LARGE_GRID -> "Large Grid"
            ViewMode.COMPACT_GRID -> "Compact Grid"
            ViewMode.DETAILED_LIST -> "Detailed List"
            ViewMode.CARD_VIEW -> "Card View"
            ViewMode.THUMBNAIL_FOCUS -> "Thumbnail Focus"
            ViewMode.MASONRY_GRID -> "Masonry Grid"
            ViewMode.HORIZONTAL_CAROUSEL -> "Horizontal Carousel"
            ViewMode.ADAPTIVE_RESPONSIVE_GRID -> "Adaptive Responsive Grid"
        }
    }
}

@Composable
fun CompactGridMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )
                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.fileExtension,
                    fontSize = 8.sp,
                    color = tokens.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DetailedListMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .testTag("media_card_detailed_${video.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = false
                )
                MediaBadgePill(
                    text = video.fileExtension,
                    textColor = tokens.accentPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                )
                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = video.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${video.folder} • ${video.resolutionWidth}x${video.resolutionHeight}",
                        fontSize = 11.sp,
                        color = tokens.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (video.lastProgress > 0 && video.duration > 0) {
                    val progressRatio = (video.lastProgress.toFloat() / video.duration).coerceIn(0f, 1f)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = NeonMagenta,
                        trackColor = tokens.divider
                    )
                }

                Text(
                    text = "${video.sizeString} • ${video.playCount}x",
                    fontSize = 10.sp,
                    color = tokens.textSecondary
                )
            }

            IconButton(
                onClick = onFavClick,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (video.isFavorite) NeonMagenta else tokens.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun CardViewMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(244.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(tokens.badgeScrim),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tokens.badgeScrim)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.fileExtension,
                        color = tokens.accentPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = video.durationString,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onFavClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .background(tokens.badgeScrim, CircleShape)
                ) {
                    Icon(
                        imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (video.isFavorite) NeonMagenta else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${video.folder} • ${video.resolutionWidth}x${video.resolutionHeight} • ${video.sizeString}",
                        fontSize = 11.sp,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${video.playCount}x",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentPrimary
                    )
                }

                if (video.lastProgress > 0 && video.duration > 0) {
                    val progressRatio = (video.lastProgress.toFloat() / video.duration).coerceIn(0f, 1f)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = NeonMagenta,
                        trackColor = tokens.divider
                    )
                }
            }
        }
    }
}

@Composable
fun ThumbnailFocusMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(162.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SmartMediaIdentityView(
                video = video,
                settingsManager = settingsManager,
                modifier = Modifier.fillMaxSize(),
                isGridView = true
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
                    .padding(10.dp)
            ) {
                Column {
                    Text(
                        text = video.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = video.durationString,
                            color = tokens.accentPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${video.resolutionWidth}p",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MasonryMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    heightDp: Int,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )
                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${video.sizeString} • ${video.fileExtension}",
                    fontSize = 9.sp,
                    color = tokens.accentPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun HorizontalCarouselMediaCard(
    video: LocalVideo,
    settingsManager: SettingsManager,
    onPlayClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .width(184.dp)
            .height(264.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                SmartMediaIdentityView(
                    video = video,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )
                MediaBadgePill(
                    text = video.fileExtension,
                    textColor = tokens.accentPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
                MediaBadgePill(
                    text = video.durationString,
                    textColor = tokens.badgeText,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                )

                IconButton(
                    onClick = onFavClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(30.dp)
                        .background(tokens.badgeScrim, CircleShape)
                ) {
                    Icon(
                        imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (video.isFavorite) NeonMagenta else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = video.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = tokens.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${video.folder} • ${video.resolutionWidth}x${video.resolutionHeight}",
                        fontSize = 10.sp,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (video.lastProgress > 0 && video.duration > 0) {
                    val progressRatio = (video.lastProgress.toFloat() / video.duration).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp)),
                        color = NeonMagenta,
                        trackColor = tokens.divider
                    )
                }

                Text(
                    text = video.sizeString,
                    fontSize = 9.sp,
                    color = tokens.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
