package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.LocalAppGlassTokens
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit,
    appLanguage: String = "ar"
) {
    val tokens = LocalAppGlassTokens.current
    val scaleAnim = remember { Animatable(if (tokens.reducedMotion) 1f else 0.65f) }
    val alphaAnim = remember { Animatable(if (tokens.reducedMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!tokens.reducedMotion) {
            delay(150)
            scaleAnim.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        if (!tokens.reducedMotion) {
            alphaAnim.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(1000, easing = EaseInOutCubic)
            )
            delay(1100)
        } else {
            delay(650)
        }
        onNavigateToHome()
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                useOpticalGlass = true,
                shape = RoundedCornerShape(36.dp),
                modifier = Modifier
                    .size(148.dp)
                    .scale(scaleAnim.value)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    tokens.accentPrimary,
                                    tokens.accentSecondary,
                                    NeonMagenta,
                                    tokens.accentPrimary
                                )
                            ),
                            radius = size.width * 0.42f,
                            alpha = alphaAnim.value * 0.65f,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.liquid_player_icon_1796009619185),
                            contentDescription = "Liquid Player Emblem",
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Playback Logo",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "LIQUID PLAYER",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = tokens.textPrimary,
                letterSpacing = 3.5.sp,
                modifier = Modifier.scale(scaleAnim.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (appLanguage == "ar") "تجربة زجاجية سائلة فائقة النقاء" else "Apple-Inspired Liquid Glass Cinema",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary,
                letterSpacing = 0.6.sp
            )
        }
    }
}
