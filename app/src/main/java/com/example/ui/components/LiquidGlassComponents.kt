package com.example.ui.components

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.local.SettingsManager
import com.example.ui.theme.*
import io.github.ntvien.liquidglass.GlassQuality
import io.github.ntvien.liquidglass.LiquidGlassScene
import io.github.ntvien.liquidglass.component.LiquidGradientBackground

@Composable
fun LiquidGlassBackgroundContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val tokens = LocalAppGlassTokens.current
    val isDark = tokens.isDark

    var refreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(context) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "bg_type" || key == "bg_blur" || key == "bg_opacity" ||
                key == "bg_motion" || key == "bg_dim" || key == "bg_auto_theme" ||
                key == "custom_bg_uri" || key == "simplified_mode" ||
                key == "theme_mode" || key == "reduced_transparency"
            ) {
                refreshKey++
            }
        }
        val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val bgType = remember(refreshKey) { settingsManager.backgroundType }
    val bgBlur = remember(refreshKey) { settingsManager.bgBlur }
    val bgOpacity = remember(refreshKey) { settingsManager.bgOpacity }
    val bgDim = remember(refreshKey) { settingsManager.bgDim }
    val bgAutoTheme = remember(refreshKey) { settingsManager.bgAutoTheme }
    val customBgUri = remember(refreshKey) { settingsManager.customBackgroundUri }

    val baseBgColor = if (isDark) DarkBgCanvas else LightBgCanvas
    val themeHues = remember(bgType, bgAutoTheme, isDark) {
        when (bgType) {
            "Aurora Glow" -> {
                if (!isDark) {
                    listOf(Color(0xFFBAE6FD), Color(0xFFA7F3D0), Color(0xFFDDD6FE))
                } else {
                    listOf(Color(0xFF064E3B), Color(0xFF0C4A6E), Color(0xFF312E81))
                }
            }
            "Neon Waves" -> {
                if (!isDark) {
                    listOf(Color(0xFFFBCFE8), Color(0xFFBAE6FD), Color(0xFFFDE68A))
                } else {
                    listOf(Color(0xFF500724), Color(0xFF083344), Color(0xFF422006))
                }
            }
            "Cyber Gradient" -> {
                if (!isDark) {
                    listOf(Color(0xFFDDD6FE), Color(0xFFFBCFE8), Color(0xFFBFDBFE))
                } else {
                    listOf(Color(0xFF3B0764), Color(0xFF500724), Color(0xFF1E1B4B))
                }
            }
            "Floating Particles" -> {
                if (!isDark) {
                    listOf(Color(0xFFDBEAFE), Color(0xFFE0E7FF), Color(0xFFF1F5F9))
                } else {
                    listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF334155))
                }
            }
            "Space Ambient" -> {
                if (!isDark) {
                    listOf(Color(0xFFE0E7FF), Color(0xFFBAE6FD), Color(0xFFF3E8FF))
                } else {
                    listOf(Color(0xFF172554), Color(0xFF0F172A), Color(0xFF2E1065))
                }
            }
            "Minimal Motion" -> {
                if (!isDark) {
                    listOf(Color(0xFFE2E8F0), Color(0xFFDBEAFE), Color(0xFFF1F5F9))
                } else {
                    listOf(Color(0xFF181B22), Color(0xFF141820), Color(0xFF1F2430))
                }
            }
            else -> { // "Liquid Motion"
                if (!isDark) {
                    listOf(LightBlobPrimary, LightBlobSecondary, LightBlobTertiary)
                } else {
                    listOf(DarkBlobPrimary, DarkBlobSecondary, DarkBlobTertiary)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBgColor)
    ) {
        if (bgType == "Custom Wallpaper" && customBgUri.isNotEmpty()) {
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(customBgUri)
                    .crossfade(true)
                    .build()
            )
            Image(
                painter = painter,
                contentDescription = "Custom Wallpaper Backdrop",
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            tokens.glassQuality != GlassQuality.Off &&
                            !tokens.reduceEffects &&
                            bgBlur > 0f
                        ) {
                            Modifier.blur((bgBlur * 0.4f).coerceAtMost(24f).dp)
                        } else Modifier
                    ),
                contentScale = ContentScale.Crop,
                alpha = bgOpacity
            )
        } else {
            // Official ntvien/liquid-glass calm gradient background (lightweight on Android 11)
            LiquidGradientBackground(
                modifier = Modifier.fillMaxSize(),
                dark = isDark,
                baseColor = baseBgColor,
                blobColors = themeHues
            )
        }

        if (bgDim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDark) Color.Black.copy(alpha = bgDim * 0.7f)
                        else Color(0xFFF5F6F8).copy(alpha = bgDim * 0.35f)
                    )
            )
        }
    }
}

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassScene(
        modifier = modifier.fillMaxSize(),
        background = { LiquidGlassBackgroundContent() },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    useOpticalGlass: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val cornerShape = (shape as? CornerBasedShape) ?: RoundedCornerShape(20.dp)
    GlassCard(
        modifier = modifier,
        shape = cornerShape,
        useOpticalGlass = useOpticalGlass,
        content = content
    )
}

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable RowScope.() -> Unit
) {
    val cornerShape = (shape as? CornerBasedShape) ?: RoundedCornerShape(16.dp)
    GlassButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = cornerShape,
        content = content
    )
}

@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true
) {
    GlassTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine
    )
}

@Composable
fun CustomGlassTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassTab(
        text = text,
        isSelected = isSelected,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun GooglePremiumLoader(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    color: Color? = null,
    numPoints: Int = 4,
    breathingDuration: Int = 1800,
    rotationDuration: Int = 3000
) {
    val tokens = LocalAppGlassTokens.current
    val resolvedColor = color ?: tokens.accentPrimary
    val infiniteTransition = rememberInfiniteTransition(label = "GooglePremiumLoader")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rotationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathingDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathingDuration, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val isLowEnd = remember { settingsManager.isLowEndDevice }

    val steps = if (isLowEnd) 60 else 120

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                this.rotationZ = if (tokens.reducedMotion) 0f else rotation
                this.scaleX = if (tokens.reducedMotion) 1f else scale
                this.scaleY = if (tokens.reducedMotion) 1f else scale
                this.alpha = alpha
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val maxRadius = this.size.minDimension / 2f

            val modulation = maxRadius * 0.35f
            val baseRadius = maxRadius * 0.65f

            val path = Path().apply {
                for (i in 0..steps) {
                    val theta = (i * 2 * Math.PI / steps).toFloat()
                    val r = baseRadius + modulation * kotlin.math.cos(numPoints * theta)

                    val x = center.x + r * kotlin.math.cos(theta)
                    val y = center.y + r * kotlin.math.sin(theta)

                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }

            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(
                        resolvedColor.copy(alpha = 0.25f),
                        resolvedColor.copy(alpha = 0.05f)
                    ),
                    center = center,
                    radius = maxRadius
                )
            )

            drawPath(
                path = path,
                color = resolvedColor,
                style = Stroke(
                    width = if (isLowEnd) 2.5f.dp.toPx() else 3.5f.dp.toPx(),
                    pathEffect = PathEffect.cornerPathEffect(8.dp.toPx())
                )
            )

            drawCircle(
                color = resolvedColor.copy(alpha = 0.8f),
                radius = 3.dp.toPx(),
                center = center
            )
        }
    }
}
