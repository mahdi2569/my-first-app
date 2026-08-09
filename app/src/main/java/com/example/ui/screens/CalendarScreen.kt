package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarEvent
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun CalendarScreen(
    events: List<CalendarEvent>,
    onAddEvent: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDay by remember { mutableIntStateOf(15) }
    var currentMonth by remember { mutableStateOf("October") }
    var showAddEventDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Month Title & Nav
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = currentMonth,
                        color = PrimaryCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${events.size} Events Scheduled",
                        color = OnSurfaceVariantDark,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { currentMonth = "July" },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x221D2026))
                    ) {
                        Icon(imageVector = Icons.Outlined.ChevronLeft, contentDescription = "Prev", tint = OnSurfaceDark)
                    }
                    IconButton(
                        onClick = { currentMonth = "October" },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x221D2026))
                    ) {
                        Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = "Next", tint = OnSurfaceDark)
                    }
                }
            }
        }

        // Calendar Grid Card
        item {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                backgroundColor = Color(0x33191C22),
                borderColor = Color(0x26FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Day Labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                            Text(
                                text = day,
                                color = OnSurfaceVariantDark.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calendar Days (35 slots)
                    val days = (1..31).toList()
                    val daysGrid = listOf(29, 30) + days + listOf(1, 2)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        daysGrid.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                week.forEach { dayNum ->
                                    val isCurrentMonth = dayNum in 1..31
                                    val isSelected = isCurrentMonth && dayNum == selectedDay
                                    val hasEvent = dayNum in listOf(3, 8, 12, 15, 17, 23, 26)

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Color(0x3300F0FF)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isSelected) 1.dp else 0.dp,
                                                color = if (isSelected) PrimaryCyan else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable(enabled = isCurrentMonth) {
                                                selectedDay = dayNum
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                color = when {
                                                    isSelected -> PrimaryCyan
                                                    isCurrentMonth -> OnSurfaceDark
                                                    else -> OnSurfaceVariantDark.copy(alpha = 0.3f)
                                                },
                                                fontSize = 14.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (hasEvent && isCurrentMonth) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (dayNum % 2 == 0) SecondaryLime else PrimaryCyan)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Agenda Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agenda for Oct $selectedDay",
                    color = PrimaryCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = { showAddEventDialog = true },
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x4000F0FF)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCyan),
                    modifier = Modifier.testTag("add_event_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NEW", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // Agenda Event Cards
        items(events) { event ->
            GlassCard(
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color(0x331D2026),
                borderColor = if (event.colorType == "secondary") Color(0x406FFE00) else Color(0x4000F0FF)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = event.time,
                                color = PrimaryCyan,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(Color(0x33FFFFFF))
                        )

                        Column {
                            Text(
                                text = event.title,
                                color = OnSurfaceDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = event.subtitle,
                                color = OnSurfaceVariantDark,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = when (event.iconType) {
                            "groups" -> Icons.Outlined.Groups
                            "code" -> Icons.Outlined.Code
                            "fitness_center" -> Icons.Outlined.FitnessCenter
                            else -> Icons.Outlined.CalendarToday
                        },
                        contentDescription = null,
                        tint = if (event.colorType == "secondary") SecondaryLime else PrimaryCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Stats Highlights: Heatmap & Weekly Flow
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Performance & Heatmap",
                color = OnSurfaceDark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Productivity Score Card
                GlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    glowColor = Color(0x2200F0FF)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PRODUCTIVITY SCORE",
                            color = PrimaryCyan.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(text = "87", color = PrimaryCyan, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                            Text(text = "%", color = PrimaryCyan.copy(alpha = 0.7f), fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "+12% from last week", color = SecondaryLime, fontSize = 12.sp)
                    }
                }

                // Weekly Flow Chart Card
                GlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Weekly Flow",
                            color = OnSurfaceDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val daysProgress = listOf(0.4f, 0.65f, 0.90f, 0.50f, 0.30f, 0.15f, 0.20f)
                        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            daysProgress.forEachIndexed { idx, p ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(8.dp)
                                            .fillMaxHeight(p)
                                            .clip(CircleShape)
                                            .background(if (idx == 2) PrimaryCyan else Color(0x4000F0FF))
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dayLabels[idx],
                                        color = OnSurfaceVariantDark,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddCalendarEventDialog(
            onDismiss = { showAddEventDialog = false },
            onConfirm = { title, subtitle, time, date ->
                onAddEvent(title, subtitle, time, date)
                showAddEventDialog = false
            }
        )
    }
}

@Composable
fun AddCalendarEventDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("10:00 AM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D2026),
        title = { Text("Add Calendar Event", color = PrimaryCyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title", color = OnSurfaceVariantDark) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = OutlineVariantDark,
                        focusedTextColor = OnSurfaceDark,
                        unfocusedTextColor = OnSurfaceDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Location", color = OnSurfaceVariantDark) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = OutlineVariantDark,
                        focusedTextColor = OnSurfaceDark,
                        unfocusedTextColor = OnSurfaceDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, subtitle, time, "Oct 15")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan, contentColor = OnPrimaryDark)
            ) {
                Text("Add Event")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OnSurfaceVariantDark)
            }
        }
    )
}
