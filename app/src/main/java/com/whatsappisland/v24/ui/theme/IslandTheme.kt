package com.whatsappisland.v24.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class IslandColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentBlue: Color,
    val warning: Color,
    val danger: Color
)

object IslandThemes {
    val Dark = IslandColors(
        isDark = true,
        bg = Color(0xFF0B0D12),
        surface = Color(0xCC151922),
        surfaceElevated = Color(0xE61D2330),
        border = Color(0x28FFFFFF),
        textPrimary = Color(0xFFF3F5F9),
        textSecondary = Color(0xFF98A2B3),
        accent = Color(0xFF10B981),
        accentBlue = Color(0xFF3B82F6),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFEF4444)
    )

    val Light = IslandColors(
        isDark = false,
        bg = Color(0xFFF2F4F8),
        surface = Color(0xD9FFFFFF),
        surfaceElevated = Color(0xF5FFFFFF),
        border = Color(0x18000000),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF64748B),
        accent = Color(0xFF059669),
        accentBlue = Color(0xFF2563EB),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626)
    )
}

@Composable
fun GlassCard(
    colors: IslandColors,
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "glass_scale"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                else Modifier
            )
            .padding(16.dp),
        content = content
    )
}
