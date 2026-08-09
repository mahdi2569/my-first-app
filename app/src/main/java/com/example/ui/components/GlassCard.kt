package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = Color(0x331D2026),
    borderColor: Color = Color(0x33FFFFFF),
    borderWidth: Dp = 1.dp,
    glowColor: Color = Color.Unspecified,
    elevationDp: Dp = 0.dp,
    testTag: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    var cardModifier = modifier

    if (glowColor != Color.Unspecified) {
        cardModifier = cardModifier.shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor
        )
    } else if (elevationDp > 0.dp) {
        cardModifier = cardModifier.shadow(
            elevation = elevationDp,
            shape = shape
        )
    }

    cardModifier = cardModifier
        .clip(shape)
        .background(backgroundColor, shape)
        .border(borderWidth, borderColor, shape)

    if (testTag != null) {
        cardModifier = cardModifier.testTag(testTag)
    }

    if (onClick != null) {
        cardModifier = cardModifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = androidx.compose.material3.ripple(color = Color(0xFF00F0FF)),
            onClick = onClick
        )
    }

    Box(
        modifier = cardModifier,
        content = content
    )
}
