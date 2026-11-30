package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTopBar
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.viewmodel.SelectedTab
import com.example.ui.viewmodel.VideoScannerViewModel
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.scrollEdgeEffect
import java.io.File

@Composable
fun FoldersScreen(
    viewModel: VideoScannerViewModel,
    onFolderClick: (String) -> Unit,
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
            title = Localization.get("folders_title", appLanguage),
            subtitle = Localization.get("folders_subtitle", appLanguage)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.foldersMap.isEmpty()) {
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
                                .background(tokens.accentPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Empty Folders",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = Localization.get("no_folders", appLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.foldersMap.keys.toList(), key = { it }) { folderPath ->
                    val count = uiState.foldersMap[folderPath]?.size ?: 0
                    val folderDisplayName = File(folderPath).name.ifEmpty { "Downloads" }
                    FolderGlassCard(
                        name = folderDisplayName,
                        videoCount = count,
                        filesLabel = Localization.get("files_count", appLanguage),
                        onClick = {
                            viewModel.selectTab(SelectedTab.ALL)
                            onFolderClick(folderPath)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FolderGlassCard(
    name: String,
    videoCount: Int,
    filesLabel: String,
    onClick: () -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassCard(
        useOpticalGlass = false,
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .testTag("folder_card_$name")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tokens.accentPrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Folder",
                        tint = tokens.accentPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(tokens.pillContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$videoCount",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentPrimary
                    )
                }
            }

            Column {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$videoCount $filesLabel",
                    fontSize = 11.sp,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
