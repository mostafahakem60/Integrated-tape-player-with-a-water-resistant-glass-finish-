package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LocalVideo
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTopBar
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.theme.NeonMagenta
import com.example.ui.viewmodel.VideoScannerViewModel
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.scrollEdgeEffect

@Composable
fun FavoritesScreen(
    viewModel: VideoScannerViewModel,
    onNavigateToPlayer: (LocalVideo) -> Unit,
    appLanguage: String,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val tokens = LocalVitroTokens.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        GlassTopBar(
            title = Localization.get("favorites_title", appLanguage),
            subtitle = Localization.get("favorites_subtitle", appLanguage)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.favoriteVideos.isEmpty()) {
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
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(NeonMagenta.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Empty Favorites",
                                tint = NeonMagenta,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = Localization.get("no_favorites", appLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Localization.get("add_favorite_hint", appLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .then(
                        if (!tokens.reducedTransparency) {
                            Modifier.scrollEdgeEffect(
                                top = 16.dp,
                                bottom = 96.dp,
                                style = ScrollEdgeEffectStyle.Soft
                            )
                        } else Modifier
                    ),
                contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.favoriteVideos, key = { it.path }) { video ->
                    ListVideoCard(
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
