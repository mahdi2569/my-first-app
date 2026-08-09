package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun AtmosphericBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aurora")
    
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phase1"
    )

    val phase2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phase2"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Deep Base Background
        drawRect(color = Color(0xFF10131A))

        // Blob 1: Cyan Glow (Top Left)
        val offset1X = width * (0.15f + 0.10f * phase1)
        val offset1Y = height * (0.25f + 0.15f * phase2)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x3300F0FF),
                    Color(0x1A00DBE9),
                    Color.Transparent
                ),
                center = Offset(offset1X, offset1Y),
                radius = width * 0.7f
            ),
            center = Offset(offset1X, offset1Y),
            radius = width * 0.7f
        )

        // Blob 2: Lime/Green Accent (Bottom Right)
        val offset2X = width * (0.85f - 0.15f * phase2)
        val offset2Y = height * (0.75f - 0.10f * phase1)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x226FFE00),
                    Color(0x0D7FFF34),
                    Color.Transparent
                ),
                center = Offset(offset2X, offset2Y),
                radius = width * 0.8f
            ),
            center = Offset(offset2X, offset2Y),
            radius = width * 0.8f
        )

        // Blob 3: Purple/Orange Deep Accent (Center Top)
        val offset3X = width * (0.5f + 0.1f * phase2)
        val offset3Y = height * (0.1f + 0.05f * phase1)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x1AFFD0AE),
                    Color.Transparent
                ),
                center = Offset(offset3X, offset3Y),
                radius = width * 0.5f
            ),
            center = Offset(offset3X, offset3Y),
            radius = width * 0.5f
        )
    }
}
