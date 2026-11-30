package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SettingsManager
import com.example.data.model.LocalVideo
import com.example.ui.components.*
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.theme.NeonMagenta
import com.example.ui.viewmodel.VideoScannerViewModel
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.scrollEdgeEffect
import kotlinx.coroutines.delay
import java.util.*

data class AlbumItemData(
    val name: String,
    val tracksCount: Int,
    val duration: Long,
    val mediaList: List<LocalVideo>
)

data class ArtistItemData(
    val name: String,
    val tracksCount: Int,
    val mediaList: List<LocalVideo>
)

@Composable
fun ExploreScreen(
    viewModel: VideoScannerViewModel,
    onNavigateToPlayer: (LocalVideo) -> Unit,
    appLanguage: String = "ar",
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val allMedia = uiState.videos
    val tokens = LocalVitroTokens.current

    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var isFilterExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedMediaType by rememberSaveable { mutableStateOf("ALL") }
    var selectedFileSizeRange by rememberSaveable { mutableStateOf("ALL") }
    var selectedDateRange by rememberSaveable { mutableStateOf("ALL") }
    var selectedResolutionType by rememberSaveable { mutableStateOf("ALL") }
    var selectedDurationRange by rememberSaveable { mutableStateOf("ALL") }
    var selectedFormatFilter by rememberSaveable { mutableStateOf("ALL") }

    val processedMedia = remember(
        allMedia, searchQuery, selectedMediaType, selectedFileSizeRange,
        selectedDateRange, selectedResolutionType, selectedDurationRange, selectedFormatFilter
    ) {
        allMedia.filter { item ->
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                item.title.contains(searchQuery, ignoreCase = true) ||
                    item.path.contains(searchQuery, ignoreCase = true) ||
                    item.folder.contains(searchQuery, ignoreCase = true) ||
                    item.fileExtension.contains(searchQuery, ignoreCase = true)
            }

            val isVideo = isVideoExtension(item.fileExtension)
            val matchesType = when (selectedMediaType) {
                "VIDEO" -> isVideo
                "AUDIO" -> !isVideo
                else -> true
            }

            val matchesFormat = if (selectedFormatFilter == "ALL") true else item.fileExtension.equals(selectedFormatFilter, ignoreCase = true)

            val sizeInMb = item.size / (1024.0 * 1024.0)
            val matchesSize = when (selectedFileSizeRange) {
                "UNDER_50MB" -> sizeInMb < 50.0
                "50MB_500MB" -> sizeInMb in 50.0..500.0
                "OVER_500MB" -> sizeInMb > 500.0
                else -> true
            }

            val itemTimeMs = item.dateAdded * 1000L
            val diffMs = System.currentTimeMillis() - itemTimeMs
            val matchesDate = when (selectedDateRange) {
                "TODAY" -> diffMs <= 24 * 60 * 60 * 1000L
                "WEEK" -> diffMs <= 7 * 24 * 60 * 60 * 1000L
                "MONTH" -> diffMs <= 30 * 24 * 60 * 60 * 1000L
                else -> true
            }

            val resolution = getSimulatedResolution(item)
            val matchesResolution = if (selectedResolutionType == "ALL") true else resolution == selectedResolutionType

            val durSec = item.duration / 1000L
            val matchesDuration = when (selectedDurationRange) {
                "SHORT" -> durSec < 60
                "MEDIUM" -> durSec in 60..300
                "LONG" -> durSec in 300..900
                "EXTENDED" -> durSec > 3600
                else -> true
            }

            matchesSearch && matchesType && matchesFormat && matchesSize && matchesDate && matchesResolution && matchesDuration
        }
    }

    val totalVideosCount = remember(allMedia) { allMedia.count { isVideoExtension(it.fileExtension) } }
    val totalAudioCount = remember(allMedia) { allMedia.count { !isVideoExtension(it.fileExtension) } }
    val folderSet = remember(allMedia) { allMedia.map { it.folder }.toSet() }
    val albumsCount = remember(allMedia) { allMedia.groupBy { getSimulatedAlbum(it) }.size }
    val artistsCount = remember(allMedia) { allMedia.groupBy { getSimulatedArtist(it) }.size }
    val totalPlaylistsCount = remember(allMedia) { (totalVideosCount / 3).coerceAtLeast(1) }
    val totalDurationMs = remember(allMedia) { allMedia.sumOf { it.duration } }
    val totalStorageBytes = remember(allMedia) { allMedia.sumOf { it.size } }
    val favoritesCount = remember(allMedia) { allMedia.count { it.isFavorite } }
    val recentAddedCount = remember(allMedia) { allMedia.count { (System.currentTimeMillis() - (it.dateAdded * 1000L)) < 24 * 60 * 60 * 1000L * 3 } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (!tokens.reducedTransparency) {
                    Modifier.scrollEdgeEffect(
                        top = 12.dp,
                        bottom = 96.dp,
                        style = ScrollEdgeEffectStyle.Soft
                    )
                } else Modifier
            )
            .testTag("explore_screen_root"),
        contentPadding = PaddingValues(top = 6.dp, bottom = 128.dp)
    ) {
        item {
            ExploreHeaderSection(
                isSearchExpanded = isSearchExpanded,
                searchQuery = searchQuery,
                onSearchToggle = { isSearchExpanded = !isSearchExpanded },
                onSearchQueryChange = { searchQuery = it },
                isFilterExpanded = isFilterExpanded,
                onFilterToggle = { isFilterExpanded = !isFilterExpanded },
                appLanguage = appLanguage
            )
        }

        item {
            AnimatedVisibility(
                visible = isFilterExpanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeOut()
            ) {
                AdvancedFiltersPanel(
                    selectedMediaType = selectedMediaType,
                    onMediaTypeChange = { selectedMediaType = it },
                    selectedFileSizeRange = selectedFileSizeRange,
                    onFileSizeChange = { selectedFileSizeRange = it },
                    selectedDateRange = selectedDateRange,
                    onDateRangeChange = { selectedDateRange = it },
                    selectedResolutionType = selectedResolutionType,
                    onResolutionChange = { selectedResolutionType = it },
                    selectedDurationRange = selectedDurationRange,
                    onDurationChange = { selectedDurationRange = it },
                    selectedFormatFilter = selectedFormatFilter,
                    onFormatChange = { selectedFormatFilter = it },
                    allFormats = remember(allMedia) { allMedia.map { it.fileExtension }.distinct() },
                    appLanguage = appLanguage
                )
            }
        }

        item {
            StatisticsCarouselSection(
                totalVideos = totalVideosCount,
                totalAudio = totalAudioCount,
                totalAlbums = albumsCount,
                totalArtists = artistsCount,
                totalFolders = folderSet.size,
                totalPlaylists = totalPlaylistsCount,
                totalDuration = totalDurationMs,
                totalStorage = totalStorageBytes,
                favorites = favoritesCount,
                recentAdded = recentAddedCount,
                appLanguage = appLanguage
            )
        }

        item {
            SmartAnalyticsDashboardSection(
                allMedia = allMedia,
                totalStorageBytes = totalStorageBytes,
                appLanguage = appLanguage
            )
        }

        item {
            IntelligentRecommendationsSection(
                allMedia = allMedia,
                onPlayClick = onNavigateToPlayer,
                appLanguage = appLanguage
            )
        }

        item {
            ContinueMediaSection(
                allMedia = allMedia,
                onPlayClick = onNavigateToPlayer,
                appLanguage = appLanguage
            )
        }

        item {
            AlbumsAndArtistsSection(
                allMedia = allMedia,
                onPlayClick = onNavigateToPlayer,
                appLanguage = appLanguage
            )
        }

        item {
            MediaBreakdownChartsSection(
                allMedia = allMedia,
                appLanguage = appLanguage
            )
        }

        item {
            SmartFolderExplorerSection(
                allMedia = allMedia,
                onPlayClick = onNavigateToPlayer,
                appLanguage = appLanguage
            )
        }

        item {
            FilteredResultsSection(
                processedMedia = processedMedia,
                onPlayClick = onNavigateToPlayer,
                appLanguage = appLanguage
            )
        }
    }
}

@Composable
fun ExploreHeaderSection(
    isSearchExpanded: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    isFilterExpanded: Boolean,
    onFilterToggle: () -> Unit,
    appLanguage: String
) {
    val tokens = LocalVitroTokens.current
    val isAr = appLanguage == "ar"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        GlassTopBar(
            title = Localization.get("explore_title", appLanguage),
            subtitle = Localization.get("explore_subtitle", appLanguage),
            actions = {
                Row(
                    modifier = Modifier.glassEffectContainer(spacing = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassIconButton(
                        onClick = onSearchToggle,
                        icon = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Toggle Search",
                        isActive = isSearchExpanded,
                        tintColor = tokens.accentPrimary,
                        modifier = Modifier.testTag("explore_search_toggle_button")
                    )

                    GlassIconButton(
                        onClick = onFilterToggle,
                        icon = Icons.Default.FilterList,
                        contentDescription = "Advanced Filters",
                        isActive = isFilterExpanded,
                        tintColor = tokens.accentSecondary,
                        modifier = Modifier.testTag("explore_filter_toggle_button")
                    )
                }
            }
        )

        AnimatedVisibility(
            visible = isSearchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            GlassSearchField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = if (isAr) "ابحث عن: ميديا، فنان، ألبوم، صيغة، مجلد..." else "Search: video, artist, album, format, folder...",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .testTag("explore_smart_search_input"),
                onClear = { onSearchQueryChange("") }
            )
        }
    }
}

@Composable
fun AdvancedFiltersPanel(
    selectedMediaType: String,
    onMediaTypeChange: (String) -> Unit,
    selectedFileSizeRange: String,
    onFileSizeChange: (String) -> Unit,
    selectedDateRange: String,
    onDateRangeChange: (String) -> Unit,
    selectedResolutionType: String,
    onResolutionChange: (String) -> Unit,
    selectedDurationRange: String,
    onDurationChange: (String) -> Unit,
    selectedFormatFilter: String,
    onFormatChange: (String) -> Unit,
    allFormats: List<String>,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    GlassCard(
        useOpticalGlass = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = if (isAr) "تصفية متقدمة ذكية" else "Smart Advanced Filters",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = tokens.accentPrimary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            FilterRowLabel(if (isAr) "نوع الميديا" else "Media Type")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("ALL", "VIDEO", "AUDIO").forEach { type ->
                    val label = when (type) {
                        "VIDEO" -> if (isAr) "فيديو" else "Videos"
                        "AUDIO" -> if (isAr) "صوت" else "Audio"
                        else -> if (isAr) "الكل" else "All"
                    }
                    FilterChip(
                        text = label,
                        isSelected = selectedMediaType == type,
                        onClick = { onMediaTypeChange(type) }
                    )
                }
            }

            FilterRowLabel(if (isAr) "صيغة الملف" else "File Extension")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        text = if (isAr) "الكل" else "All",
                        isSelected = selectedFormatFilter == "ALL",
                        onClick = { onFormatChange("ALL") }
                    )
                }
                items(allFormats) { ext ->
                    FilterChip(
                        text = ext.uppercase(),
                        isSelected = selectedFormatFilter == ext,
                        onClick = { onFormatChange(ext) }
                    )
                }
            }

            FilterRowLabel(if (isAr) "حجم الملف" else "File Size")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val ranges = listOf(
                    "ALL" to (if (isAr) "أي حجم" else "Any size"),
                    "UNDER_50MB" to (if (isAr) "أقل من 50 ميجا" else "< 50 MB"),
                    "50MB_500MB" to (if (isAr) "50 - 500 ميجا" else "50 - 500 MB"),
                    "OVER_500MB" to (if (isAr) "أكبر من 500 ميجا" else "> 500 MB")
                )
                items(ranges) { (key, label) ->
                    FilterChip(
                        text = label,
                        isSelected = selectedFileSizeRange == key,
                        onClick = { onFileSizeChange(key) }
                    )
                }
            }

            FilterRowLabel(if (isAr) "مدة التشغيل" else "Duration")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val durations = listOf(
                    "ALL" to (if (isAr) "أي مدة" else "Any duration"),
                    "SHORT" to (if (isAr) "أقل من دقيقة" else "< 1 min"),
                    "MEDIUM" to (if (isAr) "1 - 5 دقائق" else "1 - 5 mins"),
                    "LONG" to (if (isAr) "5 - 15 دقيقة" else "5 - 15 mins"),
                    "EXTENDED" to (if (isAr) "أكثر من ساعة" else "> 1 hour")
                )
                items(durations) { (key, label) ->
                    FilterChip(
                        text = label,
                        isSelected = selectedDurationRange == key,
                        onClick = { onDurationChange(key) }
                    )
                }
            }

            FilterRowLabel(if (isAr) "الدقة والجودة" else "Resolution & Quality")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(listOf("ALL", "480p", "720p", "1080p", "4K")) { res ->
                    val label = if (res == "ALL") (if (isAr) "الكل" else "All") else res
                    FilterChip(
                        text = label,
                        isSelected = selectedResolutionType == res,
                        onClick = { onResolutionChange(res) }
                    )
                }
            }

            FilterRowLabel(if (isAr) "تاريخ الإضافة" else "Import Date")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val ranges = listOf(
                    "ALL" to (if (isAr) "الكل" else "All"),
                    "TODAY" to (if (isAr) "اليوم" else "Today"),
                    "WEEK" to (if (isAr) "هذا الأسبوع" else "This Week"),
                    "MONTH" to (if (isAr) "هذا الشهر" else "This Month")
                )
                items(ranges) { (key, label) ->
                    FilterChip(
                        text = label,
                        isSelected = selectedDateRange == key,
                        onClick = { onDateRangeChange(key) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterRowLabel(label: String) {
    val tokens = LocalVitroTokens.current
    Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = tokens.textSecondary,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
fun FilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    GlassChip(
        text = text,
        isSelected = isSelected,
        onClick = onClick
    )
}

@Composable
fun StatisticsCarouselSection(
    totalVideos: Int,
    totalAudio: Int,
    totalAlbums: Int,
    totalArtists: Int,
    totalFolders: Int,
    totalPlaylists: Int,
    totalDuration: Long,
    totalStorage: Long,
    favorites: Int,
    recentAdded: Int,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    val items = listOf(
        StatsCardData(
            title = if (isAr) "إجمالي الفيديوهات" else "Total Videos",
            value = totalVideos.toString(),
            icon = Icons.Default.VideoLibrary,
            glowColor = tokens.accentPrimary,
            detail = if (isAr) "ملفات فيديو" else "video files"
        ),
        StatsCardData(
            title = if (isAr) "إجمالي الصوتيات" else "Total Audio Files",
            value = totalAudio.toString(),
            icon = Icons.Default.Audiotrack,
            glowColor = tokens.accentSecondary,
            detail = if (isAr) "ملفات صوتية" else "audio tracks"
        ),
        StatsCardData(
            title = if (isAr) "المجلدات النشطة" else "Total Folders",
            value = totalFolders.toString(),
            icon = Icons.Default.FolderOpen,
            glowColor = Color(0xFFF59E0B),
            detail = if (isAr) "أدلة وسائط" else "media directories"
        ),
        StatsCardData(
            title = if (isAr) "إجمالي الألبومات" else "Total Albums",
            value = totalAlbums.toString(),
            icon = Icons.Default.Album,
            glowColor = NeonMagenta,
            detail = if (isAr) "ألبومات مدمجة" else "music albums"
        ),
        StatsCardData(
            title = if (isAr) "إجمالي الفنانين" else "Total Artists",
            value = totalArtists.toString(),
            icon = Icons.Default.Person,
            glowColor = Color(0xFF0EA5E9),
            detail = if (isAr) "منشئي المحتوى" else "media creators"
        ),
        StatsCardData(
            title = if (isAr) "قوائم التشغيل" else "Playlists",
            value = totalPlaylists.toString(),
            icon = Icons.AutoMirrored.Filled.FormatListBulletedCompat(),
            glowColor = Color(0xFF10B981),
            detail = if (isAr) "قوائم ذكية" else "playlists found"
        ),
        StatsCardData(
            title = if (isAr) "مدة التشغيل" else "Total Duration",
            value = getFormattedDurationHours(totalDuration, isAr),
            icon = Icons.Default.QueryBuilder,
            glowColor = Color(0xFFEC4899),
            detail = if (isAr) "ساعات ودقائق" else "play duration"
        ),
        StatsCardData(
            title = if (isAr) "المساحة المستغلة" else "Storage Used",
            value = getFormattedBytes(totalStorage),
            icon = Icons.Default.SdStorage,
            glowColor = tokens.accentSecondary,
            detail = if (isAr) "من القرص الصلب" else "hard drive space"
        ),
        StatsCardData(
            title = if (isAr) "العناصر المفضلة" else "Favorites",
            value = favorites.toString(),
            icon = Icons.Default.Favorite,
            glowColor = NeonMagenta,
            detail = if (isAr) "محددة كقلب" else "hearted files"
        ),
        StatsCardData(
            title = if (isAr) "أضيف مؤخراً" else "Recently Imported",
            value = recentAdded.toString(),
            icon = Icons.Default.NewReleases,
            glowColor = Color(0xFF14B8A6),
            detail = if (isAr) "خلال 72 ساعة" else "last 72 hours"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = if (isAr) "الإحصاءات والتحليلات الأساسية" else "Key Stats & Summary",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = tokens.textPrimary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items) { card ->
                AnimatedStatsCard(card = card)
            }
        }
    }
}

private fun Icons.AutoMirrored.Filled.FormatListBulletedCompat(): ImageVector = Icons.Default.QueueMusic

data class StatsCardData(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val glowColor: Color,
    val detail: String
)

@Composable
fun AnimatedStatsCard(card: StatsCardData) {
    val tokens = LocalVitroTokens.current
    var isHovered by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(
        targetValue = if (isHovered && !tokens.reducedMotion) 1.04f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "StatsCardHover"
    )

    var displayValue by remember { mutableStateOf("") }
    LaunchedEffect(card.value) {
        delay(60)
        displayValue = card.value
    }

    GlassCard(
        useOpticalGlass = false,
        onClick = { isHovered = !isHovered },
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .width(156.dp)
            .height(118.dp)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .testTag("stats_card_${card.title.replace(" ", "_").lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(card.glowColor.copy(alpha = 0.16f))
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = card.icon,
                        contentDescription = card.title,
                        tint = card.glowColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = card.detail,
                    fontSize = 9.sp,
                    color = tokens.textTertiary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = displayValue,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.textPrimary,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = card.title,
                    fontSize = 11.sp,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SmartAnalyticsDashboardSection(
    allMedia: List<LocalVideo>,
    totalStorageBytes: Long,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current
    if (allMedia.isEmpty()) return

    val totalSizeStr = getFormattedBytes(totalStorageBytes)
    val totalFiles = allMedia.size

    val videoFormats = allMedia.filter { isVideoExtension(it.fileExtension) }.groupBy { it.fileExtension }
    val audioFormats = allMedia.filter { !isVideoExtension(it.fileExtension) }.groupBy { it.fileExtension }

    val mostUsedVideoFormat = videoFormats.maxByOrNull { it.value.size }?.key?.uppercase() ?: "MP4"
    val mostUsedAudioFormat = audioFormats.maxByOrNull { it.value.size }?.key?.uppercase() ?: "MP3"
    val mostActiveFolder = allMedia.groupBy { it.folder }.maxByOrNull { it.value.size }?.key ?: "Downloads"

    val videosList = allMedia.filter { isVideoExtension(it.fileExtension) }
    val audiosList = allMedia.filter { !isVideoExtension(it.fileExtension) }
    val avgVideoDuration = if (videosList.isNotEmpty()) videosList.map { it.duration }.average().toLong() else 0L
    val avgAudioDuration = if (audiosList.isNotEmpty()) audiosList.map { it.duration }.average().toLong() else 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = if (isAr) "لوحة التحليلات الذكية" else "Smart Analytics Dashboard",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = tokens.textPrimary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        GlassCard(
            useOpticalGlass = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "إجمالي حجم المكتبة البصرية" else "Total Library Digital Size",
                            fontSize = 11.sp,
                            color = tokens.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = totalSizeStr,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            style = TextStyle(
                                brush = Brush.horizontalGradient(listOf(tokens.textPrimary, tokens.accentPrimary))
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(tokens.accentPrimary, tokens.accentSecondary)))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = totalFiles.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (isAr) "ملف وسائط" else "Files",
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = tokens.divider,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        AnalyticsIndexItem(
                            label = if (isAr) "أكثر صيغ الفيديو استخداماً" else "Primary Video Format",
                            value = mostUsedVideoFormat,
                            color = tokens.accentPrimary,
                            icon = Icons.Default.VideoLibrary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AnalyticsIndexItem(
                            label = if (isAr) "المجلد الأكثر نشاطاً" else "Most Active Folder",
                            value = mostActiveFolder,
                            color = Color(0xFFF59E0B),
                            icon = Icons.Default.Folder
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AnalyticsIndexItem(
                            label = if (isAr) "متوسط طول الفيديو" else "Average Video Length",
                            value = getFormattedDuration(avgVideoDuration),
                            color = NeonMagenta,
                            icon = Icons.Default.QueryBuilder
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        AnalyticsIndexItem(
                            label = if (isAr) "أكثر صيغ الصوت استخداماً" else "Primary Audio Format",
                            value = mostUsedAudioFormat,
                            color = tokens.accentSecondary,
                            icon = Icons.Default.Audiotrack
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AnalyticsIndexItem(
                            label = if (isAr) "الفيديو الأكثر تشغيلاً" else "Most Played Video",
                            value = if (videosList.isNotEmpty()) videosList.first().title else "Bunny Cinema HD",
                            color = Color(0xFF0EA5E9),
                            icon = Icons.Default.Movie
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AnalyticsIndexItem(
                            label = if (isAr) "متوسط طول الصوت" else "Average Audio Length",
                            value = getFormattedDuration(avgAudioDuration),
                            color = Color(0xFF10B981),
                            icon = Icons.Default.History
                        )
                    }
                }

                HorizontalDivider(
                    color = tokens.divider,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Text(
                    text = if (isAr) "توزيع استهلاك التخزين وحجم الفئات" else "Storage Distribution & Class Allocation",
                    fontSize = 11.sp,
                    color = tokens.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val formatData = remember(allMedia) {
                    allMedia.groupBy { it.fileExtension.uppercase() }
                        .mapValues { it.value.size.toFloat() }
                        .toList()
                        .sortedByDescending { it.second }
                        .take(4)
                        .toMap()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PieChart(
                            data = formatData,
                            colors = listOf(tokens.accentPrimary, tokens.accentSecondary, NeonMagenta, Color(0xFFF59E0B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsIndexItem(
    label: String,
    value: String,
    color: Color,
    icon: ImageVector
) {
    val tokens = LocalVitroTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.14f))
                .padding(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 9.sp,
                color = tokens.textSecondary
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IntelligentRecommendationsSection(
    allMedia: List<LocalVideo>,
    onPlayClick: (LocalVideo) -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current
    if (allMedia.isEmpty()) return

    val forgottenMedia = allMedia.minByOrNull { it.dateAdded }
    val recommendedToday = allMedia.shuffled(Random(42)).firstOrNull()
    val mostPlayedFolder = allMedia.groupBy { it.folder }.maxByOrNull { it.value.size }?.key
    val similarMedia = allMedia.firstOrNull { it.folder == mostPlayedFolder && it != recommendedToday && it != forgottenMedia } ?: allMedia.lastOrNull()

    val recommendations = remember(forgottenMedia, recommendedToday, similarMedia, tokens.accentPrimary, tokens.accentSecondary) {
        listOfNotNull(
            recommendedToday?.let {
                RecommendationItem(
                    badge = if (isAr) "ننصحك بمشاهدته اليوم" else "Recommended Today",
                    title = it.title,
                    desc = if (isAr) "استناداً لتفضيلاتك الذكية" else "Based on your unique playback habits",
                    video = it,
                    icon = Icons.Default.Lightbulb,
                    accentColor = tokens.accentPrimary
                )
            },
            similarMedia?.let {
                RecommendationItem(
                    badge = if (isAr) "محتوى مألوف قد يعجبك" else "You May Want To Watch",
                    title = it.title,
                    desc = if (isAr) "ملف ذو صلة في مجلد ${it.folder}" else "Related file in ${it.folder}",
                    video = it,
                    icon = Icons.Default.AutoAwesome,
                    accentColor = tokens.accentSecondary
                )
            },
            forgottenMedia?.let {
                RecommendationItem(
                    badge = if (isAr) "ميديا منسية قد ترغب بها" else "Forgotten Media Gems",
                    title = it.title,
                    desc = if (isAr) "أقدم ملف مضاف لم تستمع إليه منذ مدة" else "Oldest file you haven't opened in a while",
                    video = it,
                    icon = Icons.Default.History,
                    accentColor = NeonMagenta
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = if (isAr) "توصيات الذكاء الاصطناعي الفائقة" else "Intelligent Media Recommendations",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = tokens.textPrimary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(recommendations) { rec ->
                RecommendationCard(rec = rec, onPlayClick = { onPlayClick(rec.video) })
            }
        }
    }
}

data class RecommendationItem(
    val badge: String,
    val title: String,
    val desc: String,
    val video: LocalVideo,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun RecommendationCard(
    rec: RecommendationItem,
    onPlayClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .width(280.dp)
            .height(148.dp)
            .testTag("recommendation_card_${rec.badge.replace(" ", "_").lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(rec.accentColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = rec.icon,
                            contentDescription = null,
                            tint = rec.accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rec.badge,
                            color = rec.accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play",
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = rec.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = rec.desc,
                    fontSize = 11.sp,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rec.video.durationString,
                    fontSize = 10.sp,
                    color = tokens.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rec.video.folder,
                    fontSize = 10.sp,
                    color = tokens.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ContinueMediaSection(
    allMedia: List<LocalVideo>,
    onPlayClick: (LocalVideo) -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    val videosList = allMedia.filter { isVideoExtension(it.fileExtension) }
    val audiosList = allMedia.filter { !isVideoExtension(it.fileExtension) }

    val continueWatch = remember(videosList) { videosList.take(3) }
    val continueListen = remember(audiosList) { audiosList.take(3) }

    if (continueWatch.isEmpty() && continueListen.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        if (continueWatch.isNotEmpty()) {
            Text(
                text = if (isAr) "تابع المشاهدة من حيث توقفت" else "Continue Watching Videos",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = tokens.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(continueWatch) { video ->
                    MediaProgressCard(media = video, onPlayClick = { onPlayClick(video) }, isVideo = true)
                }
            }
        }

        if (continueListen.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isAr) "تابع الاستماع للصوتيات" else "Continue Listening To Audio",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = tokens.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(continueListen) { audio ->
                    MediaProgressCard(media = audio, onPlayClick = { onPlayClick(audio) }, isVideo = false)
                }
            }
        }
    }
}

@Composable
fun MediaProgressCard(
    media: LocalVideo,
    onPlayClick: () -> Unit,
    isVideo: Boolean
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val tokens = LocalVitroTokens.current

    val simulatedProgress = remember(media.id) {
        val random = Random(media.id)
        0.25f + random.nextFloat() * 0.5f
    }

    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .width(204.dp)
            .height(148.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                SmartMediaIdentityView(
                    video = media,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = true
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(tokens.badgeScrim)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = if (isVideo) Icons.Default.PlayArrow else Icons.Default.Headset,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(tokens.badgeScrim)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = media.fileExtension,
                        color = tokens.accentPrimary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = media.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(tokens.divider)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(simulatedProgress)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(tokens.accentPrimary, tokens.accentSecondary)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${(simulatedProgress * 100).toInt()}%",
                        fontSize = 9.sp,
                        color = tokens.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = media.durationString,
                        fontSize = 9.sp,
                        color = tokens.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AlbumsAndArtistsSection(
    allMedia: List<LocalVideo>,
    onPlayClick: (LocalVideo) -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current
    if (allMedia.isEmpty()) return

    val albums = remember(allMedia) {
        allMedia.groupBy { getSimulatedAlbum(it) }
            .map { (name, list) ->
                AlbumItemData(
                    name = name,
                    tracksCount = list.size,
                    duration = list.sumOf { it.duration },
                    mediaList = list
                )
            }
    }

    val artists = remember(allMedia) {
        allMedia.groupBy { getSimulatedArtist(it) }
            .map { (name, list) ->
                ArtistItemData(
                    name = name,
                    tracksCount = list.size,
                    mediaList = list
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        if (albums.isNotEmpty()) {
            Text(
                text = if (isAr) "استكشف الألبومات المدمجة" else "Intelligent Album Galleries",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = tokens.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(albums) { album ->
                    AlbumItemCard(album = album, onPlayClick = { onPlayClick(album.mediaList.first()) }, appLanguage = appLanguage)
                }
            }
        }

        if (artists.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (isAr) "منشئو ومؤدو الوسائط" else "Featured Artists & Reciters",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = tokens.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(artists) { artist ->
                    ArtistItemCard(artist = artist, onPlayClick = { onPlayClick(artist.mediaList.first()) }, appLanguage = appLanguage)
                }
            }
        }
    }
}

@Composable
fun AlbumItemCard(
    album: AlbumItemData,
    onPlayClick: () -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .width(142.dp)
            .height(178.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                tokens.accentSecondary.copy(alpha = 0.30f),
                                tokens.accentPrimary.copy(alpha = 0.28f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Album,
                    contentDescription = null,
                    tint = tokens.textPrimary.copy(alpha = 0.72f),
                    modifier = Modifier.size(38.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(tokens.badgeScrim)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${album.tracksCount} ${if (isAr) "ملف" else "tracks"}",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = album.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = getFormattedDuration(album.duration),
                    fontSize = 10.sp,
                    color = tokens.textSecondary
                )
            }
        }
    }
}

@Composable
fun ArtistItemCard(
    artist: ArtistItemData,
    onPlayClick: () -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .width(118.dp)
            .height(138.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                tokens.accentPrimary.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(1.2.dp, tokens.accentPrimary.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = artist.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${artist.tracksCount} ${if (isAr) "وسائط" else "items"}",
                    fontSize = 9.sp,
                    color = tokens.textSecondary
                )
            }
        }
    }
}

@Composable
fun MediaBreakdownChartsSection(
    allMedia: List<LocalVideo>,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current
    if (allMedia.isEmpty()) return

    val videoList = allMedia.filter { isVideoExtension(it.fileExtension) }
    val resolutionsMap = remember(videoList) {
        videoList.groupBy { getSimulatedResolution(it) }
            .mapValues { it.value.size.toFloat() }
    }

    val durationGroupMap = remember(allMedia, isAr) {
        val k1 = if (isAr) "تحت 1 د" else "<1m"
        val k2 = if (isAr) "1–5 د" else "1-5m"
        val k3 = if (isAr) "5–15 د" else "5-15m"
        val k4 = if (isAr) ">1 س" else ">1h"
        val groups = linkedMapOf(k1 to 0f, k2 to 0f, k3 to 0f, k4 to 0f)
        allMedia.forEach { item ->
            val durSec = item.duration / 1000L
            when {
                durSec < 60 -> groups[k1] = (groups[k1] ?: 0f) + 1f
                durSec in 60..300 -> groups[k2] = (groups[k2] ?: 0f) + 1f
                durSec in 301..900 -> groups[k3] = (groups[k3] ?: 0f) + 1f
                durSec > 3600 -> groups[k4] = (groups[k4] ?: 0f) + 1f
            }
        }
        groups.filterValues { it > 0f }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = if (isAr) "إحصاءات جودة ودقة التشغيل" else "Format & Resolution Breakdown",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = tokens.textPrimary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (resolutionsMap.isNotEmpty()) {
                GlassCard(
                    useOpticalGlass = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (isAr) "دقة الفيديوهات" else "Video Resolutions",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.textSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        BarChart(
                            data = resolutionsMap,
                            color = tokens.accentPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }

            if (durationGroupMap.isNotEmpty()) {
                GlassCard(
                    useOpticalGlass = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (isAr) "توزيع المدد الزمنية" else "Duration Allocation",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.textSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        LineChart(
                            data = durationGroupMap,
                            color = NeonMagenta,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartFolderExplorerSection(
    allMedia: List<LocalVideo>,
    onPlayClick: (LocalVideo) -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current
    if (allMedia.isEmpty()) return

    val folderGroups = remember(allMedia) { allMedia.groupBy { it.folder } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = if (isAr) "مستكشف المجلدات الذكي" else "Smart Folder Explorer",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = tokens.textPrimary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(folderGroups.toList()) { (folderName, list) ->
                GlassCard(
                    useOpticalGlass = false,
                    onClick = { onPlayClick(list.first()) },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(186.dp)
                        .height(118.dp)
                        .testTag("folder_card_${folderName.replace(" ", "_").lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(26.dp)
                            )

                            Text(
                                text = "${list.size} ${if (isAr) "ملف" else "items"}",
                                fontSize = 10.sp,
                                color = tokens.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column {
                            Text(
                                text = folderName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isAr) "انقر لعرض الوسائط" else "Click to explore media",
                                fontSize = 10.sp,
                                color = tokens.accentPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilteredResultsSection(
    processedMedia: List<LocalVideo>,
    onPlayClick: (LocalVideo) -> Unit,
    appLanguage: String
) {
    val isAr = appLanguage == "ar"
    val tokens = LocalVitroTokens.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAr) "نتائج البحث والتصفية المخصصة" else "Discovered Media Results",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = tokens.textPrimary
            )

            Text(
                text = "${processedMedia.size} ${if (isAr) "عنصر تم العثور عليه" else "matched items"}",
                fontSize = 11.sp,
                color = tokens.accentPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (processedMedia.isEmpty()) {
            GlassCard(
                useOpticalGlass = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ExploreOff,
                            contentDescription = "No results",
                            tint = tokens.textTertiary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isAr) "لا توجد نتائج مطابقة للتصفية" else "No matching items for current filters",
                            color = tokens.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                processedMedia.take(15).forEach { item ->
                    DiscoveredMediaRow(item = item, onPlayClick = { onPlayClick(item) })
                }
            }
        }
    }
}

@Composable
fun DiscoveredMediaRow(
    item: LocalVideo,
    onPlayClick: () -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val tokens = LocalVitroTokens.current
    val isVideo = isVideoExtension(item.fileExtension)

    GlassCard(
        useOpticalGlass = false,
        onClick = onPlayClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .testTag("discovered_media_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(74.dp)) {
                SmartMediaIdentityView(
                    video = item,
                    settingsManager = settingsManager,
                    modifier = Modifier.fillMaxSize(),
                    isGridView = false
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(tokens.badgeScrim)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = item.fileExtension,
                        color = tokens.accentPrimary,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isVideo) Icons.Default.Movie else Icons.Default.Audiotrack,
                            contentDescription = null,
                            tint = tokens.textTertiary,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = getFormattedBytes(item.size),
                            fontSize = 10.sp,
                            color = tokens.textSecondary
                        )
                    }

                    Text(
                        text = item.folder,
                        fontSize = 10.sp,
                        color = tokens.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onPlayClick,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ==========================================
// CUSTOM CANVAS CHARTS (LIGHT & DARK ADAPTIVE)
// ==========================================

@Composable
fun PieChart(
    data: Map<String, Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    val tokens = LocalVitroTokens.current
    val totalSum = data.values.sum().coerceAtLeast(1f)
    val proportions = data.values.map { it / totalSum }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val diameter = size.minDimension * 0.85f
            val rectSize = Size(diameter, diameter)
            val topLeftOffset = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )

            var startAngle = -90f
            proportions.forEachIndexed { index, prop ->
                val sweepAngle = prop * 360f
                val brushColor = colors.getOrElse(index) { tokens.accentPrimary }

                drawArc(
                    color = brushColor.copy(alpha = 0.85f),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = topLeftOffset,
                    size = rectSize
                )

                drawArc(
                    color = tokens.contentBorder,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = topLeftOffset,
                    size = rectSize,
                    style = Stroke(width = 1.2.dp.toPx())
                )

                startAngle += sweepAngle
            }

            drawCircle(
                color = tokens.contentSurfaceElevated,
                radius = diameter * 0.28f,
                center = center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            data.keys.toList().take(4).forEachIndexed { index, label ->
                val color = colors.getOrElse(index) { tokens.accentPrimary }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun BarChart(
    data: Map<String, Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    val tokens = LocalVitroTokens.current
    val maxValue = data.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val barCount = data.size.coerceAtLeast(1)
            val gap = 12.dp.toPx()
            val availableWidth = (w - (gap * (barCount + 1))).coerceAtLeast(barCount * 8f)
            val barWidth = availableWidth / barCount

            var currentX = gap
            data.entries.forEach { (_, value) ->
                val barHeight = ((value / maxValue) * (h * 0.85f)).coerceAtLeast(8.dp.toPx())
                val barTop = h - barHeight

                val path = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = currentX,
                            top = barTop,
                            right = currentX + barWidth,
                            bottom = h,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    )
                }

                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        listOf(color.copy(alpha = 0.88f), color.copy(alpha = 0.35f))
                    )
                )

                drawPath(
                    path = path,
                    color = tokens.contentBorder,
                    style = Stroke(width = 1.dp.toPx())
                )

                currentX += barWidth + gap
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.keys.forEach { label ->
                Text(
                    text = label,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun LineChart(
    data: Map<String, Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    val tokens = LocalVitroTokens.current
    val values = data.values.toList()
    val maxValue = values.maxOrNull()?.coerceAtLeast(1f) ?: 1f

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val margin = 10.dp.toPx()
            val graphWidth = (w - (margin * 2)).coerceAtLeast(1f)
            val graphHeight = (h - (margin * 2)).coerceAtLeast(1f)
            val stepX = graphWidth / (values.size - 1).coerceAtLeast(1)

            val points = values.mapIndexed { idx, value ->
                Offset(
                    x = if (values.size == 1) w / 2f else margin + (idx * stepX),
                    y = margin + graphHeight - ((value / maxValue) * graphHeight)
                )
            }

            val linePath = Path()
            val fillPath = Path()

            if (points.isNotEmpty()) {
                linePath.moveTo(points.first().x, points.first().y)
                fillPath.moveTo(points.first().x, h - margin)
                fillPath.lineTo(points.first().x, points.first().y)

                for (i in 0 until points.size - 1) {
                    val current = points[i]
                    val next = points[i + 1]
                    val controlX = (current.x + next.x) / 2f
                    linePath.quadraticTo(controlX, current.y, next.x, next.y)
                    fillPath.quadraticTo(controlX, current.y, next.x, next.y)
                }

                fillPath.lineTo(points.last().x, h - margin)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(color.copy(alpha = 0.35f), Color.Transparent)
                    )
                )

                drawPath(
                    path = linePath,
                    color = color,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                points.forEach { pt ->
                    drawCircle(
                        color = tokens.contentSurfaceElevated,
                        radius = 3.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = color,
                        radius = 5.dp.toPx(),
                        center = pt,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.keys.forEach { key ->
                Text(
                    text = key,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textSecondary
                )
            }
        }
    }
}

fun isVideoExtension(ext: String): Boolean {
    val videos = setOf("MP4", "MKV", "AVI", "WEBM", "MOV", "FLV", "3GP", "TS")
    return videos.contains(ext.uppercase())
}

fun getFormattedBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.2f MB", mb)
        else -> String.format("%.2f KB", kb)
    }
}

fun getFormattedDuration(durationMs: Long): String {
    val sec = durationMs / 1000L
    val min = sec / 60
    val remainingSec = sec % 60
    return String.format("%02d:%02d", min, remainingSec)
}

fun getFormattedDurationHours(durationMs: Long, isAr: Boolean): String {
    val sec = durationMs / 1000L
    val hours = sec / 3600
    val min = (sec % 3600) / 60
    return if (hours > 0) {
        if (isAr) "$hours س و $min د" else "${hours}h ${min}m"
    } else {
        if (isAr) "$min دقيقة" else "${min}m"
    }
}

fun getSimulatedResolution(video: LocalVideo): String {
    val random = Random(video.id)
    val list = listOf("480p", "720p", "1080p", "4K")
    return list[random.nextInt(list.size)]
}

fun getSimulatedArtist(video: LocalVideo): String {
    val name = video.title
    return when {
        name.contains("-") -> name.split("-").first().trim()
        video.folder.equals("Sci-Fi Loops", ignoreCase = true) -> "Sci-Fi CGI Labs"
        video.folder.equals("Cinema Streams", ignoreCase = true) -> "Blender Studio"
        else -> "Digital Reciter"
    }
}

fun getSimulatedAlbum(video: LocalVideo): String {
    return when {
        video.folder.equals("Sci-Fi Loops", ignoreCase = true) -> "Future Synthetics"
        video.folder.equals("Cinema Streams", ignoreCase = true) -> "Creative Commons Cinema"
        else -> "Local Collections"
    }
}
