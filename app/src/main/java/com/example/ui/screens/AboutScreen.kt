package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTopBar
import com.example.ui.localization.Localization
import com.example.ui.theme.LocalVitroTokens
import io.github.itshedimisawi.vitro.ScrollEdgeEffectStyle
import io.github.itshedimisawi.vitro.scrollEdgeEffect

@Composable
fun AboutScreen(
    onBackClick: () -> Unit,
    appLanguage: String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val tokens = LocalVitroTokens.current

    BackHandler {
        onBackClick()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        GlassTopBar(
            title = Localization.get("about_app", appLanguage),
            navigationIcon = {
                GlassIconButton(
                    onClick = onBackClick,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = Localization.get("about_back", appLanguage),
                    modifier = Modifier.testTag("about_back_button")
                )
            }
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
            Spacer(modifier = Modifier.height(12.dp))

            // Hero Card: App Branding & Description
            GlassCard(
                useOpticalGlass = true,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.liquid_player_icon_1796009619185),
                            contentDescription = "Liquid Player App Icon",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = Localization.get("app_title", appLanguage),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.accentPrimary.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = Localization.get("app_version", appLanguage),
                            fontSize = 12.sp,
                            color = tokens.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = Localization.get("app_desc", appLanguage),
                        textAlign = TextAlign.Center,
                        color = tokens.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Features Checklist Card
            Text(
                text = Localization.get("pro_features", appLanguage),
                fontWeight = FontWeight.Bold,
                color = tokens.accentPrimary,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val features = listOf(
                        Localization.get("feature_1", appLanguage),
                        Localization.get("feature_2", appLanguage),
                        Localization.get("feature_3", appLanguage),
                        Localization.get("feature_4", appLanguage),
                        Localization.get("feature_5", appLanguage),
                        Localization.get("feature_6", appLanguage),
                        Localization.get("feature_7", appLanguage),
                        Localization.get("feature_8", appLanguage)
                    )

                    features.forEach { feature ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Feature Checked",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = feature,
                                color = tokens.textPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Developer Info Card
            Text(
                text = Localization.get("dev_info", appLanguage),
                fontWeight = FontWeight.Bold,
                color = tokens.accentPrimary,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DeveloperDetailRow(label = Localization.get("main_dev", appLanguage), value = "ABN Hakem")
                    DeveloperDetailRow(label = Localization.get("prog_lang", appLanguage), value = "Kotlin")
                    DeveloperDetailRow(label = Localization.get("ui_framework", appLanguage), value = "Jetpack Compose + Vitro")
                    DeveloperDetailRow(label = Localization.get("media_engine", appLanguage), value = "ExoPlayer / Media3")
                    DeveloperDetailRow(label = Localization.get("local_db", appLanguage), value = "SQLite / Room DB")

                    HorizontalDivider(
                        color = tokens.divider,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Text(
                        text = Localization.get("copyright", appLanguage),
                        color = tokens.textTertiary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(136.dp))
        }
    }
}

@Composable
fun DeveloperDetailRow(label: String, value: String) {
    val tokens = LocalVitroTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = tokens.textSecondary, fontSize = 13.sp)
        Text(text = value, color = tokens.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
