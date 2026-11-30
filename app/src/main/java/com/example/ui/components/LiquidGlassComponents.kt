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
import androidx.compose.ui.draw.drawBehind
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
import io.github.itshedimisawi.vitro.glassBackdrop

@Composable
fun AnimatedBackgroundCanvas(
    themeHues: List<Color>,
    bgOpacity: Float,
    speedFactor: Float,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "LiquidGlassBackground")

    val bubbleAxisX1 by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "x1"
    )
    val bubbleAxisY1 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "y1"
    )

    val bubbleAxisX2 by infiniteTransition.animateFloat(
        initialValue = 150f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "x2"
    )
    val bubbleAxisY2 by infiniteTransition.animateFloat(
        initialValue = 150f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "y2"
    )

    val primaryAlpha = if (isDark) 0.36f else 0.28f
    val secondaryAlpha = if (isDark) 0.34f else 0.24f
    val ornamentAlpha = if (isDark) 0.14f else 0.18f

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val radius1 = size.width * 0.68f
                val radius2 = size.width * 0.58f
                val radius3 = size.width * 0.42f

                // Nebula 1
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues[0].copy(alpha = primaryAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius1,
                    center = this.center.copy(
                        x = this.center.x + bubbleAxisX1 * 3.5f * speedFactor,
                        y = this.center.y + bubbleAxisY1 * 3.5f * speedFactor
                    )
                )

                // Nebula 2
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues.getOrElse(1) { themeHues[0] }.copy(alpha = secondaryAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius2,
                    center = this.center.copy(
                        x = this.center.x + bubbleAxisX2 * 3.2f * speedFactor,
                        y = this.center.y + bubbleAxisY2 * 3.2f * speedFactor
                    )
                )

                // Nebula 3 Ornaments
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues.getOrElse(2) { themeHues[0] }.copy(alpha = ornamentAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius3,
                    center = this.center.copy(
                        x = size.width * 0.8f,
                        y = size.height * 0.2f
                    )
                )
            }
    )
}

@Composable
fun StaticBackgroundCanvas(
    themeHues: List<Color>,
    bgOpacity: Float,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryAlpha = if (isDark) 0.34f else 0.26f
    val secondaryAlpha = if (isDark) 0.30f else 0.22f
    val ornamentAlpha = if (isDark) 0.12f else 0.16f

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val radius1 = size.width * 0.68f
                val radius2 = size.width * 0.58f
                val radius3 = size.width * 0.42f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues[0].copy(alpha = primaryAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius1,
                    center = this.center.copy(
                        x = this.center.x * 0.8f,
                        y = this.center.y * 1.1f
                    )
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues.getOrElse(1) { themeHues[0] }.copy(alpha = secondaryAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius2,
                    center = this.center.copy(
                        x = this.center.x * 1.2f,
                        y = this.center.y * 0.9f
                    )
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeHues.getOrElse(2) { themeHues[0] }.copy(alpha = ornamentAlpha * bgOpacity),
                            Color.Transparent
                        )
                    ),
                    radius = radius3,
                    center = this.center.copy(
                        x = size.width * 0.8f,
                        y = size.height * 0.2f
                    )
                )
            }
    )
}

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val tokens = LocalVitroTokens.current
    val backdrop = LocalVitroBackdrop.current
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
    val bgMotionStrength = remember(refreshKey) { settingsManager.bgMotionStrength }
    val bgDim = remember(refreshKey) { settingsManager.bgDim }
    val bgAutoTheme = remember(refreshKey) { settingsManager.bgAutoTheme }
    val customBgUri = remember(refreshKey) { settingsManager.customBackgroundUri }
    val simplifiedMode = remember(refreshKey) { settingsManager.simplifiedMode }
    val isLowEnd = remember { settingsManager.isLowEndDevice }

    val baseBgColor = if (isDark) GlassDeepBlue else SlateLightBg
    val themeHues = remember(bgType, bgAutoTheme, isDark) {
        when (bgType) {
            "Aurora Glow" -> {
                if (!isDark) {
                    listOf(Color(0xFF06B6D4), Color(0xFF34D399), Color(0xFF38BDF8))
                } else {
                    listOf(Color(0xFF00F5D4), Color(0xFF00BBF9), Color(0xFF9B5DE5))
                }
            }
            "Neon Waves" -> {
                if (!isDark) {
                    listOf(Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFFFBBF24))
                } else {
                    listOf(Color(0xFFFF007F), Color(0xFF00F0FF), Color(0xFFFFCC00))
                }
            }
            "Cyber Gradient" -> {
                if (!isDark) {
                    listOf(Color(0xFFA78BFA), Color(0xFFF472B6), Color(0xFF60A5FA))
                } else {
                    listOf(Color(0xFF9D4EDD), Color(0xFFFF0055), Color(0xFF1E1B4B))
                }
            }
            "Floating Particles" -> {
                if (!isDark) {
                    listOf(Color(0xFF93C5FD), Color(0xFFC4B5FD), Color(0xFFFFFFFF))
                } else {
                    listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0x66FFFFFF))
                }
            }
            "Space Ambient" -> {
                if (!isDark) {
                    listOf(Color(0xFF818CF8), Color(0xFF38BDF8), Color(0xFFC084FC))
                } else {
                    listOf(Color(0xFF1D4ED8), Color(0xFF0E1A40), Color(0xFF5B21B6))
                }
            }
            "Minimal Motion" -> {
                if (!isDark) {
                    listOf(Color(0xFFCBD5E1), Color(0xFFBAE6FD), Color(0xFFE2E8F0))
                } else {
                    listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF334155))
                }
            }
            else -> { // "Liquid Motion"
                if (!isDark) {
                    listOf(Color(0xFF22D3EE), Color(0xFF818CF8), Color(0xFFF472B6))
                } else {
                    listOf(CyanGlassDark, PurpleGlassDark, NeonMagenta)
                }
            }
        }
    }

    val isStaticMode = simplifiedMode || isLowEnd || tokens.reducedMotion || bgMotionStrength <= 0.05f

    Box(modifier = modifier.fillMaxSize()) {
        // Backdrop layer registered as Vitro refraction source for sibling foreground elements
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (backdrop != null && !tokens.reducedTransparency) {
                        Modifier.glassBackdrop(backdrop)
                    } else {
                        Modifier
                    }
                )
                .background(
                    Brush.verticalGradient(
                        if (isDark) {
                            listOf(GlassDeepBlue, DeepSapphire, GlassDeepBlue)
                        } else {
                            listOf(SlateLightBg, SkyMistLight, SlateLightBg)
                        }
                    )
                )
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
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = bgOpacity
                )
            } else if (isStaticMode) {
                StaticBackgroundCanvas(
                    themeHues = themeHues,
                    bgOpacity = bgOpacity,
                    isDark = isDark,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AnimatedBackgroundCanvas(
                    themeHues = themeHues,
                    bgOpacity = bgOpacity,
                    speedFactor = bgMotionStrength,
                    isDark = isDark,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Soft atmospheric veil
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && bgBlur > 0f) {
                            Modifier.blur(bgBlur.dp)
                        } else Modifier
                    )
                    .background(
                        if (isDark) Color(0x14060B18) else Color(0x1AF8FAFC)
                    )
            )

            if (bgDim > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isDark) Color.Black.copy(alpha = bgDim)
                            else Color(0xFF0F172A).copy(alpha = bgDim * 0.45f)
                        )
                )
            }
        }

        // Foreground UI sibling layer
        Box(
            modifier = Modifier.fillMaxSize(),
            content = content
        )
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderWidth: Dp = 0.85.dp,
    useOpticalGlass: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val cornerShape = (shape as? CornerBasedShape) ?: RoundedCornerShape(20.dp)
    GlassCard(
        modifier = modifier,
        shape = cornerShape,
        useOpticalGlass = useOpticalGlass,
        borderWidth = borderWidth,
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
    val tokens = LocalVitroTokens.current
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
