package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun FocusTimerScreen(
    taskTitle: String,
    durationMinutes: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    isBreakMode: Boolean,
    onToggleTimer: () -> Unit,
    onStopTimer: () -> Unit,
    onToggleBreakMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = if (isBreakMode) 5 * 60 else durationMinutes * 60
    val progress = remember(remainingSeconds, totalSeconds) {
        if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Pulsing outer ring animation
    val infiniteTransition = rememberInfiniteTransition(label = "ringPulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 60.dp)
        ) {
            // Task Banner Glass Card
            GlassCard(
                shape = CircleShape,
                backgroundColor = Color(0x401D2026),
                borderColor = Color(0x3300F0FF),
                glowColor = Color(0x2200F0FF)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = if (isBreakMode) SecondaryLime else PrimaryCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isBreakMode) "Coffee Break" else taskTitle,
                        color = OnSurfaceDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "(${if (isBreakMode) 5 else durationMinutes} min)",
                        color = OnSurfaceVariantDark,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Glowing Timer Ring Display
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .scale(if (isRunning) ringScale else 1f),
                contentAlignment = Alignment.Center
            ) {
                // Outer Pulse Glow Track
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(
                            2.dp,
                            if (isBreakMode) Color(0x336FFE00) else Color(0x3300F0FF),
                            CircleShape
                        )
                )

                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = if (isBreakMode) SecondaryLime else PrimaryCyan,
                    strokeWidth = 8.dp,
                    trackColor = SurfaceContainerHighest
                )

                // Timer Glass Inner Circle
                GlassCard(
                    modifier = Modifier.size(220.dp),
                    shape = CircleShape,
                    backgroundColor = Color(0x55191C22),
                    borderColor = if (isBreakMode) Color(0x406FFE00) else Color(0x4000F0FF)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = timeFormatted,
                            color = if (isBreakMode) SecondaryLime else PrimaryCyan,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isBreakMode) "REST MODE" else "FOCUS MODE",
                            color = OnSurfaceVariantDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(56.dp))

            // Timer Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stop Button
                IconButton(
                    onClick = onStopTimer,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0x331D2026))
                        .border(1.dp, Color(0x26FFFFFF), CircleShape)
                        .testTag("focus_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Stop,
                        contentDescription = "Stop",
                        tint = ErrorRed,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Play / Pause Button (Primary Action)
                IconButton(
                    onClick = onToggleTimer,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            if (isBreakMode) Color(0x336FFE00) else Color(0x3300F0FF)
                        )
                        .border(
                            2.dp,
                            if (isBreakMode) SecondaryLime else PrimaryCyan,
                            CircleShape
                        )
                        .testTag("focus_play_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Play",
                        tint = if (isBreakMode) SecondaryLime else PrimaryCyan,
                        modifier = Modifier.size(44.dp)
                    )
                }

                // Break Coffee Button
                IconButton(
                    onClick = onToggleBreakMode,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            if (isBreakMode) Color(0x336FFE00) else Color(0x331D2026)
                        )
                        .border(1.dp, Color(0x26FFFFFF), CircleShape)
                        .testTag("focus_break_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Coffee,
                        contentDescription = "Break",
                        tint = if (isBreakMode) SecondaryLime else OnSurfaceVariantDark,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
