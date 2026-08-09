package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskItem
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun TasksScreen(
    tasks: List<TaskItem>,
    onUpdateTaskStatus: (TaskItem, String) -> Unit,
    onAddTask: (String, String, String, String) -> Unit,
    onStartFocus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedViewMode by remember { mutableStateOf("Kanban") } // "Kanban" or "List"
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredTasks = remember(tasks, searchQuery) {
        if (searchQuery.isBlank()) tasks
        else tasks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Title & Search Row
            Text(
                text = "Tasks & Board",
                color = PrimaryCyan,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar & Filter
            GlassCard(
                shape = CircleShape,
                backgroundColor = Color(0x330B0E14),
                borderColor = Color(0x26FFFFFF)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = OnSurfaceVariantDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search tasks, projects, or tags...", color = OnSurfaceVariantDark.copy(0.5f), fontSize = 14.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = OnSurfaceDark,
                            unfocusedTextColor = OnSurfaceDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("task_search_input")
                    )

                    // View Mode Switcher Toggle
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SurfaceContainerHighest)
                            .padding(2.dp)
                    ) {
                        IconButton(
                            onClick = { selectedViewMode = "Kanban" },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (selectedViewMode == "Kanban") PrimaryCyan else Color.Transparent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewColumn,
                                contentDescription = "Kanban View",
                                tint = if (selectedViewMode == "Kanban") OnPrimaryDark else OnSurfaceVariantDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { selectedViewMode = "List" },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (selectedViewMode == "List") PrimaryCyan else Color.Transparent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "List View",
                                tint = if (selectedViewMode == "List") OnPrimaryDark else OnSurfaceVariantDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Content Area based on View Mode
            if (selectedViewMode == "Kanban") {
                KanbanBoardView(
                    tasks = filteredTasks,
                    onUpdateTaskStatus = onUpdateTaskStatus,
                    onStartFocus = onStartFocus
                )
            } else {
                GroupedListView(
                    tasks = filteredTasks,
                    onUpdateTaskStatus = onUpdateTaskStatus,
                    onStartFocus = onStartFocus
                )
            }
        }

        // Floating Action Button (FAB)
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = PrimaryCyan,
            contentColor = OnPrimaryDark,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 90.dp, end = 20.dp)
                .testTag("add_task_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
        }

        // Add Task Dialog
        if (showAddDialog) {
            AddTaskDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { title, category, priority, dueDate ->
                    onAddTask(title, category, priority, dueDate)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun KanbanBoardView(
    tasks: List<TaskItem>,
    onUpdateTaskStatus: (TaskItem, String) -> Unit,
    onStartFocus: (String) -> Unit
) {
    val statuses = listOf("To Do", "In Progress", "Done")

    LazyRow(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        items(statuses) { status ->
            val columnTasks = tasks.filter { it.status == status }

            GlassCard(
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(20.dp),
                backgroundColor = Color(0x33191C22),
                borderColor = Color(0x26FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    // Column Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (status == "In Progress") {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryCyan)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = status,
                                color = OnSurfaceDark,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SurfaceContainerHighest)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${columnTasks.size}",
                                    color = OnSurfaceVariantDark,
                                    fontSize = 12.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Task Cards List
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(columnTasks, key = { it.id }) { task ->
                            KanbanTaskCard(
                                task = task,
                                onUpdateStatus = { newStatus -> onUpdateTaskStatus(task, newStatus) },
                                onStartFocus = { onStartFocus(task.title) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KanbanTaskCard(
    task: TaskItem,
    onUpdateStatus: (String) -> Unit,
    onStartFocus: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    GlassCard(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = if (task.status == "Done") Color(0x221D2026) else Color(0x4032353C),
        borderColor = when (task.priority) {
            "High Priority" -> Color(0x40FFB4AB)
            "Medium" -> Color(0x40FFB77F)
            else -> Color(0x266FFE00)
        },
        onClick = { expandedMenu = true },
        testTag = "kanban_card_${task.id}"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority Tag
                val priorityColor = when (task.priority) {
                    "High Priority" -> ErrorRed
                    "Medium" -> TertiaryFixedDim
                    else -> SecondaryLime
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(priorityColor.copy(alpha = 0.2f))
                        .border(0.5.dp, priorityColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = task.priority,
                        color = priorityColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }

                if (task.status == "Done") {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Done",
                        tint = SecondaryLime,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = task.title,
                color = if (task.status == "Done") OnSurfaceVariantDark else OnSurfaceDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (task.status == "Done") TextDecoration.LineThrough else TextDecoration.None
            )

            if (task.totalSubtasks > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { task.completedSubtasks.toFloat() / task.totalSubtasks },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = PrimaryCyan,
                    trackColor = SurfaceContainerHighest
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = OnSurfaceVariantDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = task.dueDate,
                        color = OnSurfaceVariantDark,
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.status != "Done") {
                        IconButton(
                            onClick = onStartFocus,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = "Focus",
                                tint = PrimaryCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Move Status Menu
            DropdownMenu(
                expanded = expandedMenu,
                onDismissRequest = { expandedMenu = false },
                modifier = Modifier.background(SurfaceContainerHighest)
            ) {
                DropdownMenuItem(
                    text = { Text("Move to To Do") },
                    onClick = { onUpdateStatus("To Do"); expandedMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Move to In Progress") },
                    onClick = { onUpdateStatus("In Progress"); expandedMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Move to Done") },
                    onClick = { onUpdateStatus("Done"); expandedMenu = false }
                )
            }
        }
    }
}

@Composable
fun GroupedListView(
    tasks: List<TaskItem>,
    onUpdateTaskStatus: (TaskItem, String) -> Unit,
    onStartFocus: (String) -> Unit
) {
    val categories = remember(tasks) { tasks.map { it.category }.distinct() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        items(categories) { category ->
            val categoryTasks = tasks.filter { it.category == category }

            GlassCard(
                shape = RoundedCornerShape(20.dp),
                backgroundColor = Color(0x331D2026),
                borderColor = Color(0x26FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category,
                            color = PrimaryCyan,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SurfaceContainerHighest)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${categoryTasks.size} TASKS",
                                color = OnSurfaceVariantDark,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    categoryTasks.forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x220B0E14))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = task.status == "Done",
                                    onCheckedChange = { isChecked ->
                                        val newStatus = if (isChecked) "Done" else "To Do"
                                        onUpdateTaskStatus(task, newStatus)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PrimaryCyan,
                                        uncheckedColor = OnSurfaceVariantDark
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = task.title,
                                        color = if (task.status == "Done") OnSurfaceVariantDark else OnSurfaceDark,
                                        fontSize = 14.sp,
                                        textDecoration = if (task.status == "Done") TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${task.priority} • ${task.dueDate}",
                                        color = OnSurfaceVariantDark,
                                        fontSize = 11.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                            }

                            if (task.status != "Done") {
                                IconButton(onClick = { onStartFocus(task.title) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = "Start Focus",
                                        tint = PrimaryCyan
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

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Work") }
    var priority by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf("Today") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D2026),
        title = { Text("Add New Task", color = PrimaryCyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title", color = OnSurfaceVariantDark) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = OutlineVariantDark,
                        focusedTextColor = OnSurfaceDark,
                        unfocusedTextColor = OnSurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_task_title_input")
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Work, Personal, Study)", color = OnSurfaceVariantDark) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = OutlineVariantDark,
                        focusedTextColor = OnSurfaceDark,
                        unfocusedTextColor = OnSurfaceDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("High Priority", "Medium", "Low").forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryCyan,
                                selectedLabelColor = OnPrimaryDark
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, category, priority, dueDate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan, contentColor = OnPrimaryDark),
                modifier = Modifier.testTag("add_task_confirm_btn")
            ) {
                Text("Add Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OnSurfaceVariantDark)
            }
        }
    )
}
