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
import androidx.compose.foundation.interaction.InteractionSource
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.example.ui.theme.LocalChromeBackdrop
import com.example.ui.theme.LocalVitroBackdrop
import com.example.ui.theme.LocalVitroTokens
import com.example.ui.theme.VitroThemeTokens
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.GlassEffectState
import io.github.itshedimisawi.vitro.glassEffect
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.rememberGlassEffectState

/**
 * Resolves a Vitro [Glass] material according to theme tokens and accessibility
 * preferences (Reduced Transparency falls back cleanly to [Glass.Identity]).
 */
fun adaptiveGlass(
    base: Glass = Glass.Regular,
    tokens: VitroThemeTokens,
    tintColor: Color? = null,
    interactive: Boolean = false,
    dimmed: Float = 0f
): Glass {
    if (tokens.reducedTransparency) {
        return Glass.Identity
    }
    var resolved = base
    if (tintColor != null) {
        resolved = resolved.tint(tintColor)
    }
    if (dimmed > 0f) {
        resolved = resolved.dimmed(dimmed)
    }
    if (interactive) {
        resolved = resolved.interactive(true)
    }
    return resolved
}

@Composable
fun Modifier.vitroGlass(
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current,
    glass: Glass = Glass.Regular,
    shape: CornerBasedShape = RoundedCornerShape(20.dp),
    state: GlassEffectState? = null,
    interactionSource: InteractionSource? = null,
    fallbackColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 0.8.dp
): Modifier {
    val tokens = LocalVitroTokens.current
    val resolvedFallback = fallbackColor ?: tokens.contentSurface
    val resolvedBorder = borderColor ?: tokens.contentBorder

    return if (backdrop != null && !tokens.reducedTransparency) {
        this
            .glassEffect(
                backdrop = backdrop,
                glass = glass,
                shape = shape,
                state = state,
                interactionSource = interactionSource
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (tokens.isDark) Color(0x42FFFFFF) else Color(0x99FFFFFF),
                        resolvedBorder
                    )
                ),
                shape = shape
            )
    } else {
        this
            .clip(shape)
            .background(resolvedFallback, shape)
            .border(borderWidth, resolvedBorder, shape)
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current,
    shape: CornerBasedShape = RoundedCornerShape(20.dp),
    glass: Glass? = null,
    tintColor: Color? = null,
    interactive: Boolean = false,
    dimmed: Float = 0f,
    fallbackColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalVitroTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val effectState = if (interactive) rememberGlassEffectState() else null
    val resolvedGlass = adaptiveGlass(
        base = glass ?: Glass.Regular,
        tokens = tokens,
        tintColor = tintColor,
        interactive = interactive && !tokens.reducedMotion,
        dimmed = dimmed
    )

    Box(
        modifier = modifier.vitroGlass(
            backdrop = backdrop,
            glass = resolvedGlass,
            shape = shape,
            state = effectState,
            interactionSource = if (interactive) interactionSource else null,
            fallbackColor = fallbackColor
        ),
        content = content
    )
}

/**
 * Reusable container for Liquid Glass cards and content panels.
 * Set [useOpticalGlass] to true for prominent hero cards, filter panels, and overlays.
 * Keep false on dense scrolling grids/lists to preserve visual clarity and 60fps performance.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(20.dp),
    useOpticalGlass: Boolean = false,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current,
    tintColor: Color? = null,
    borderWidth: Dp = 0.85.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalVitroTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !tokens.reducedMotion) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "glassCardScale"
    )
    val effectState = if (useOpticalGlass && onClick != null) rememberGlassEffectState() else null

    val glass = adaptiveGlass(
        base = Glass.Regular,
        tokens = tokens,
        tintColor = tintColor,
        interactive = useOpticalGlass && onClick != null && !tokens.reducedMotion
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = tokens.accentPrimary),
            onClick = onClick
        )
    } else {
        Modifier
    }

    val surfaceModifier = if (useOpticalGlass && backdrop != null && !tokens.reducedTransparency) {
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .vitroGlass(
                backdrop = backdrop,
                glass = glass,
                shape = shape,
                state = effectState,
                interactionSource = if (onClick != null) interactionSource else null,
                borderWidth = borderWidth
            )
            .then(clickModifier)
    } else {
        val fillBrush = if (tokens.reducedTransparency) {
            Brush.verticalGradient(listOf(tokens.contentSurface, tokens.contentSurface))
        } else if (tokens.isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xD6111B30),
                    Color(0xBF0B1222)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xEBFFFFFF),
                    Color(0xD9F1F5F9)
                )
            )
        }
        val borderBrush = Brush.linearGradient(
            if (tokens.isDark) {
                listOf(Color(0x38FFFFFF), Color(0x14FFFFFF), Color(0x0AFFFFFF))
            } else {
                listOf(Color(0xCCFFFFFF), Color(0x260F172A), Color(0x140F172A))
            }
        )
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (tokens.isDark) 4.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (tokens.isDark) 0.35f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (tokens.isDark) 0.40f else 0.10f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(borderWidth, borderBrush, shape)
            .then(clickModifier)
    }

    Box(modifier = surfaceModifier, content = content)
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current,
    tintColor: Color? = null,
    shape: CornerBasedShape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val tokens = LocalVitroTokens.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectState = rememberGlassEffectState()
    val resolvedTint = tintColor ?: tokens.accentPrimary

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !tokens.reducedMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "glassButtonScale"
    )

    val resolvedGlass = adaptiveGlass(
        base = Glass.Regular,
        tokens = tokens,
        tintColor = if (enabled) resolvedTint.copy(alpha = 0.32f) else null,
        interactive = enabled && !tokens.reducedMotion
    )

    val containerModifier = if (backdrop != null && !tokens.reducedTransparency && enabled) {
        Modifier.vitroGlass(
            backdrop = backdrop,
            glass = resolvedGlass,
            shape = shape,
            state = effectState,
            interactionSource = interactionSource,
            borderColor = resolvedTint.copy(alpha = 0.55f),
            borderWidth = 1.dp
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(resolvedTint, tokens.accentSecondary))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            tokens.textTertiary.copy(alpha = 0.25f),
                            tokens.textTertiary.copy(alpha = 0.25f)
                        )
                    )
                }
            )
            .border(
                width = 0.8.dp,
                color = if (enabled) Color.White.copy(alpha = 0.35f) else tokens.contentBorder,
                shape = shape
            )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(containerModifier)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (backdrop != null && !tokens.reducedTransparency) {
                tokens.textPrimary
            } else {
                Color.White
            }
        ) {
            Row(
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
    backdrop: GlassBackdrop? = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current,
    tintColor: Color? = null,
    iconTint: Color? = null,
    size: Dp = 48.dp,
    iconSize: Dp = 22.dp
) {
    val tokens = LocalVitroTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val effectState = rememberGlassEffectState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !tokens.reducedMotion) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "glassIconBtnScale"
    )

    val activeTint = tintColor ?: tokens.accentPrimary
    val resolvedGlass = adaptiveGlass(
        base = Glass.Regular,
        tokens = tokens,
        tintColor = if (isActive) activeTint.copy(alpha = 0.28f) else null,
        interactive = enabled && !tokens.reducedMotion
    )

    val fallbackBg = when {
        isActive -> activeTint.copy(alpha = if (tokens.isDark) 0.30f else 0.18f)
        else -> tokens.pillContainer
    }

    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .vitroGlass(
                backdrop = backdrop,
                glass = resolvedGlass,
                shape = CircleShape,
                state = effectState,
                interactionSource = interactionSource,
                fallbackColor = fallbackBg,
                borderColor = if (isActive) activeTint.copy(alpha = 0.65f) else tokens.contentBorder
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = activeTint),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint ?: if (isActive) activeTint else tokens.textPrimary,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalVitroTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glassEffectContainer(spacing = 8.dp)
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
    backdrop: GlassBackdrop? = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current,
    shape: CornerBasedShape = RoundedCornerShape(24.dp),
    content: @Composable RowScope.() -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassSurface(
        modifier = modifier.glassEffectContainer(spacing = 8.dp),
        backdrop = backdrop,
        shape = shape,
        glass = Glass.Regular,
        dimmed = if (tokens.isDark) 0.15f else 0f
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun GlassBottomBar(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current,
    shape: CornerBasedShape = RoundedCornerShape(28.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalVitroTokens.current
    GlassSurface(
        modifier = modifier,
        backdrop = backdrop,
        shape = shape,
        glass = Glass.Regular,
        dimmed = if (tokens.isDark) 0.25f else 0.04f,
        fallbackColor = if (tokens.isDark) Color(0xE60B1120) else Color(0xEEFFFFFF),
        content = content
    )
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
    val tokens = LocalVitroTokens.current
    val backdrop = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 460.dp)
                .vitroGlass(
                    backdrop = backdrop,
                    glass = adaptiveGlass(
                        base = Glass.Regular,
                        tokens = tokens,
                        dimmed = if (tokens.isDark) 0.45f else 0.06f
                    ),
                    shape = RoundedCornerShape(28.dp),
                    fallbackColor = if (tokens.isDark) Color(0xF0111A2E) else Color(0xFAFFFFFF),
                    borderWidth = 1.dp
                )
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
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
    val tokens = LocalVitroTokens.current
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = if (tokens.isDark) Color(0xEB0F172A) else Color(0xF5FFFFFF),
        contentColor = tokens.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(tokens.textTertiary.copy(alpha = 0.4f))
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
    val tokens = LocalVitroTokens.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(20.dp),
        containerColor = if (tokens.isDark) Color(0xF0111A2E) else Color(0xFAFFFFFF),
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(0.8.dp, tokens.contentBorder),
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
    val tokens = LocalVitroTokens.current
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
fun GlassTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current
) {
    val tokens = LocalVitroTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val effectState = rememberGlassEffectState()

    val resolvedGlass = adaptiveGlass(
        base = if (isSelected) Glass.Regular else Glass.Clear,
        tokens = tokens,
        tintColor = if (isSelected) tokens.accentPrimary.copy(alpha = 0.24f) else null,
        interactive = !tokens.reducedMotion
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (tokens.isDark) Color.White else tokens.accentPrimary
        } else {
            tokens.textSecondary
        },
        label = "glassTabTextColor"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .vitroGlass(
                backdrop = backdrop,
                glass = resolvedGlass,
                shape = RoundedCornerShape(16.dp),
                state = effectState,
                interactionSource = interactionSource,
                fallbackColor = if (isSelected) {
                    tokens.accentPrimary.copy(alpha = if (tokens.isDark) 0.24f else 0.14f)
                } else {
                    tokens.pillContainer.copy(alpha = 0.4f)
                },
                borderColor = if (isSelected) tokens.accentPrimary.copy(alpha = 0.6f) else tokens.contentBorder
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = tokens.accentPrimary),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun <T> GlassSegmentedControl(
    options: List<Pair<T, String>>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current
) {
    val tokens = LocalVitroTokens.current
    Row(
        modifier = modifier
            .glassEffectContainer(spacing = 6.dp)
            .vitroGlass(
                backdrop = backdrop,
                glass = adaptiveGlass(Glass.Clear, tokens = tokens),
                shape = RoundedCornerShape(18.dp),
                fallbackColor = tokens.pillContainer
            )
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (option, label) ->
            val isSelected = option == selectedOption
            val interactionSource = remember { MutableInteractionSource() }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) {
                    if (tokens.isDark) tokens.accentPrimary.copy(alpha = 0.28f) else tokens.contentSurfaceElevated
                } else {
                    Color.Transparent
                },
                label = "segmentBg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                0.8.dp,
                                tokens.accentPrimary.copy(alpha = if (tokens.isDark) 0.6f else 0.45f),
                                RoundedCornerShape(14.dp)
                            )
                        } else Modifier
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = tokens.accentPrimary),
                        onClick = { onOptionSelected(option) }
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) {
                        if (tokens.isDark) Color.White else tokens.accentPrimary
                    } else {
                        tokens.textSecondary
                    },
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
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
    singleLine: Boolean = true,
    backdrop: GlassBackdrop? = LocalVitroBackdrop.current
) {
    val tokens = LocalVitroTokens.current
    val shape = RoundedCornerShape(18.dp)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .vitroGlass(
                backdrop = backdrop,
                glass = adaptiveGlass(Glass.Regular, tokens = tokens),
                shape = shape,
                fallbackColor = tokens.contentSurface
            ),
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

@Composable
fun GlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClear: () -> Unit = { onValueChange("") }
) {
    val tokens = LocalVitroTokens.current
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
    val tokens = LocalVitroTokens.current
    val haptic = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.textTertiary.copy(alpha = 0.2f)
            checked -> tokens.accentPrimary
            tokens.isDark -> Color(0x33FFFFFF)
            else -> Color(0x2E0F172A)
        },
        label = "glassSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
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
                    color = if (checked) tokens.accentPrimary.copy(alpha = 0.7f) else tokens.contentBorder,
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .align(Alignment.CenterStart)
                    .size(24.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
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
    val tokens = LocalVitroTokens.current
    val resolvedAccent = accentColor ?: tokens.accentPrimary
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            resolvedAccent.copy(alpha = if (tokens.isDark) 0.28f else 0.16f)
        } else {
            tokens.pillContainer.copy(alpha = if (tokens.isDark) 0.55f else 0.75f)
        },
        label = "glassChipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) resolvedAccent else tokens.contentBorder,
        label = "glassChipBorder"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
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
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = LocalChromeBackdrop.current ?: LocalVitroBackdrop.current
) {
    val tokens = LocalVitroTokens.current
    GlassIconButton(
        onClick = onClick,
        icon = icon,
        contentDescription = contentDescription,
        modifier = modifier.shadow(10.dp, CircleShape),
        isActive = true,
        backdrop = backdrop,
        tintColor = tokens.accentPrimary,
        iconTint = if (tokens.isDark) Color.White else tokens.accentPrimary,
        size = 56.dp,
        iconSize = 26.dp
    )
}
