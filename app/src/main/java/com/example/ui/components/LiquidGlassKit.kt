package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalAppGlassTokens
import io.github.ntvien.liquidglass.GlassDefaults
import io.github.ntvien.liquidglass.GlassStyle
import io.github.ntvien.liquidglass.LiquidGlassScene
import io.github.ntvien.liquidglass.LiquidGlassTheme
import io.github.ntvien.liquidglass.component.LiquidMenuButton
import io.github.ntvien.liquidglass.component.LiquidMenuEntry
import io.github.ntvien.liquidglass.component.LiquidSegmentedControl
import io.github.ntvien.liquidglass.component.LiquidSurface

@Composable
fun GlassScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        containerColor = Color.Transparent,
        contentColor = LiquidGlassTheme.colors.content,
        contentWindowInsets = contentWindowInsets,
        content = content
    )
}

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassScene(
        modifier = modifier.fillMaxSize(),
        background = { LiquidGlassBackgroundContent() },
        overlay = overlay,
        content = content
    )
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.card(),
    shape: Shape = RoundedCornerShape(20.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidSurface(
        modifier = modifier,
        style = style,
        shape = shape,
        contentPadding = contentPadding,
        onClick = onClick,
        onClickLabel = onClickLabel,
        content = content
    )
}

/**
 * Adaptive Liquid Glass card.
 * - [useOpticalGlass] = true: uses [GlassDefaults.card] for prominent hero cards & feature panels.
 * - [useOpticalGlass] = false: uses [GlassDefaults.frost] for smooth 60fps scrolling in grids/lists
 *   and crisp Android 11 frosted rendering.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(20.dp),
    useOpticalGlass: Boolean = false,
    tintColor: Color? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    val baseStyle = if (useOpticalGlass && !tokens.reduceEffects) {
        GlassDefaults.card()
    } else {
        GlassDefaults.frost()
    }

    val resolvedStyle = if (tintColor != null) {
        baseStyle.copy(
            surface = tintColor,
            fallbackSurface = tintColor.copy(alpha = 0.92f)
        )
    } else {
        baseStyle
    }

    LiquidSurface(
        modifier = modifier,
        style = resolvedStyle,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
        onClickLabel = onClickLabel,
        content = content
    )
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isAccent: Boolean = true,
    tintColor: Color? = null,
    shape: CornerBasedShape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    val haptic = LocalHapticFeedback.current
    val glassColors = LiquidGlassTheme.colors

    val baseStyle = if (isAccent && enabled) GlassDefaults.accent() else GlassDefaults.control()
    val resolvedStyle = when {
        !enabled -> baseStyle.copy(
            surface = tokens.textTertiary.copy(alpha = 0.22f),
            fallbackSurface = tokens.secondarySurface,
            contentColor = tokens.textTertiary
        )
        tintColor != null -> baseStyle.copy(
            surface = tintColor.copy(alpha = 0.85f),
            fallbackSurface = tintColor,
            contentColor = glassColors.onAccent
        )
        else -> baseStyle
    }

    LiquidSurface(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        style = resolvedStyle,
        shape = shape,
        contentPadding = contentPadding,
        onClick = if (enabled) {
            {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        } else null
    ) {
        val textColor = if (enabled && isAccent) glassColors.onAccent else resolvedStyle.contentColor
        CompositionLocalProvider(LocalContentColor provides textColor) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isActive: Boolean = false,
    tintColor: Color? = null,
    iconTint: Color? = null,
    containerColor: Color? = null,
    size: Dp = 48.dp,
    iconSize: Dp = 22.dp
) {
    val tokens = LocalAppGlassTokens.current
    val glassColors = LiquidGlassTheme.colors
    val activeAccent = tintColor ?: glassColors.accent

    val baseStyle = GlassDefaults.control()
    val resolvedStyle = when {
        isActive -> baseStyle.copy(
            surface = activeAccent.copy(alpha = if (tokens.isDark) 0.28f else 0.20f),
            fallbackSurface = activeAccent.copy(alpha = if (tokens.isDark) 0.30f else 0.22f),
            contentColor = activeAccent
        )
        containerColor != null -> baseStyle.copy(
            surface = containerColor,
            fallbackSurface = containerColor.copy(alpha = 0.92f),
            contentColor = iconTint ?: Color.White
        )
        else -> baseStyle
    }

    LiquidSurface(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .size(size),
        style = resolvedStyle,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        onClick = if (enabled) onClick else null,
        onClickLabel = contentDescription
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint ?: if (isActive) activeAccent else glassColors.content,
            modifier = Modifier
                .align(Alignment.Center)
                .size(iconSize)
        )
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalAppGlassTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (navigationIcon != null) {
                navigationIcon()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

@Composable
fun GlassToolbar(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(24.dp),
    content: @Composable RowScope.() -> Unit
) {
    LiquidSurface(
        modifier = modifier,
        style = GlassDefaults.chrome(),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun GlassBottomBar(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(28.dp),
    content: @Composable BoxScope.() -> Unit
) {
    LiquidSurface(
        modifier = modifier,
        style = GlassDefaults.chrome(),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        content = content
    )
}

@Composable
fun GlassNavigationItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppGlassTokens.current
    val glassColors = LiquidGlassTheme.colors
    val tintColor by animateColorAsState(
        targetValue = if (selected) glassColors.tabSelectedContent else tokens.textSecondary,
        label = "navItemTint"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(glassColors.tabSelectedFill)
                        .border(1.dp, glassColors.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                } else Modifier
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = tintColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    val shape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 460.dp),
            style = GlassDefaults.frost().copy(
                surface = if (tokens.isDark) Color(0xF21B1D22) else Color(0xFAFFFFFF),
                fallbackSurface = if (tokens.isDark) Color(0xFF1B1D22) else Color(0xFFFFFFFF)
            ),
            shape = shape,
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(modifier = modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                content()
                if (confirmButton != null || dismissButton != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dismissButton?.invoke()
                        if (dismissButton != null && confirmButton != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        confirmButton?.invoke()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = tokens.primarySurface,
        contentColor = tokens.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(tokens.textTertiary.copy(alpha = 0.45f))
            )
        },
        modifier = modifier,
        content = content
    )
}

@Composable
fun GlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(20.dp),
        containerColor = if (tokens.isDark) Color(0xF51E2128) else Color(0xFAFFFFFF),
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(0.9.dp, tokens.subtleOutline),
        modifier = modifier.widthIn(min = 210.dp, max = 300.dp),
        content = content
    )
}

@Composable
fun GlassMenuItem(
    text: String,
    isSelected: Boolean = false,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    val tokens = LocalAppGlassTokens.current
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) tokens.accentPrimary else tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            when {
                isSelected -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = tokens.accentPrimary,
                    modifier = Modifier.size(18.dp)
                )
                leadingIcon != null -> Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = tokens.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        onClick = onClick
    )
}

@Composable
fun GlassMenuButton(
    items: List<LiquidMenuEntry>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassDefaults.control(),
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidMenuButton(
        items = items,
        contentDescription = contentDescription,
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        style = style,
        shape = shape,
        content = content
    )
}

@Composable
fun GlassTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppGlassTokens.current
    val glassColors = LiquidGlassTheme.colors
    val style = if (isSelected) {
        GlassDefaults.control().copy(
            surface = glassColors.selectedFill,
            fallbackSurface = glassColors.selectedFill,
            contentColor = glassColors.selectedContent
        )
    } else {
        GlassDefaults.frost()
    }

    LiquidSurface(
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        style = style,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Text(
            text = text,
            color = if (isSelected) glassColors.selectedContent else tokens.textSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun <T> GlassSegmentedControl(
    options: List<Pair<T, String>>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAppGlassTokens.current
    val glassColors = LiquidGlassTheme.colors
    val selectedIndex = options.indexOfFirst { it.first == selectedOption }.coerceAtLeast(0)

    LiquidSegmentedControl(
        options = options.map { it.second },
        selectedIndex = selectedIndex,
        onSelect = { idx ->
            options.getOrNull(idx)?.let { onOptionSelected(it.first) }
        },
        modifier = modifier,
        indicatorColor = if (tokens.isDark) glassColors.accentSoft else glassColors.selectedFill,
        selectedTextColor = if (tokens.isDark) Color.White else glassColors.selectedContent,
        textColor = tokens.textSecondary,
        textStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp)
    )
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true
) {
    val tokens = LocalAppGlassTokens.current
    val shape = RoundedCornerShape(18.dp)

    LiquidSurface(
        modifier = modifier,
        style = GlassDefaults.frost(),
        shape = shape,
        contentPadding = PaddingValues(0.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = tokens.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            placeholder = {
                Text(
                    text = placeholder,
                    color = tokens.textTertiary,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary,
                focusedBorderColor = tokens.accentPrimary,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = tokens.accentPrimary
            ),
            shape = shape
        )
    }
}

@Composable
fun GlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClear: () -> Unit = { onValueChange("") }
) {
    val tokens = LocalAppGlassTokens.current
    GlassTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = placeholder,
                tint = tokens.accentPrimary
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = tokens.textSecondary
                    )
                }
            }
        }
    )
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null
) {
    val tokens = LocalAppGlassTokens.current
    val haptic = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.textTertiary.copy(alpha = 0.2f)
            checked -> tokens.accentPrimary
            tokens.isDark -> Color(0x33FFFFFF)
            else -> Color(0x2817191D)
        },
        label = "glassSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = if (tokens.reducedMotion) spring(stiffness = Spring.StiffnessHigh) else spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassSwitchThumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 30.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(
                    width = 0.8.dp,
                    color = if (checked) tokens.accentPrimary.copy(alpha = 0.7f) else tokens.subtleOutline,
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .align(Alignment.CenterStart)
                    .size(24.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true
) {
    val tokens = LocalAppGlassTokens.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        colors = SliderDefaults.colors(
            thumbColor = tokens.accentPrimary,
            activeTrackColor = tokens.accentPrimary,
            inactiveTrackColor = tokens.divider
        ),
        modifier = modifier
    )
}

@Composable
fun GlassProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color? = null,
    trackColor: Color? = null
) {
    val tokens = LocalAppGlassTokens.current
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp)),
        color = color ?: tokens.accentPrimary,
        trackColor = trackColor ?: tokens.divider
    )
}

@Composable
fun GlassChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    leadingIcon: ImageVector? = null
) {
    val tokens = LocalAppGlassTokens.current
    val resolvedAccent = accentColor ?: tokens.accentPrimary
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            resolvedAccent.copy(alpha = if (tokens.isDark) 0.24f else 0.14f)
        } else {
            if (tokens.isDark) Color(0x8022252B) else Color(0xCCFFFFFF)
        },
        label = "glassChipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) resolvedAccent else tokens.subtleOutline,
        label = "glassChipBorder"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !tokens.reducedMotion) 0.96f else 1f,
        label = "chipScale"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = resolvedAccent),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isSelected) resolvedAccent else tokens.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = if (isSelected) {
                    if (tokens.isDark) Color.White else resolvedAccent
                } else {
                    tokens.textSecondary
                },
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassFloatingActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val glassColors = LiquidGlassTheme.colors
    GlassIconButton(
        onClick = onClick,
        icon = icon,
        contentDescription = contentDescription,
        modifier = modifier,
        isActive = true,
        tintColor = glassColors.accent,
        iconTint = glassColors.accent,
        size = 56.dp,
        iconSize = 26.dp
    )
}
