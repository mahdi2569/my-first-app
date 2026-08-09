package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FocusViewModel
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.BottomNavBar
import com.example.ui.components.NavigationTab
import com.example.ui.components.TopHeaderBar
import com.example.ui.screens.*
import com.example.ui.theme.FocusFlowTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FocusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FocusFlowTheme {
                val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
                val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                val tasks by viewModel.tasks.collectAsStateWithLifecycle()
                val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
                val achievements by viewModel.achievements.collectAsStateWithLifecycle()

                val activeTaskTitle by viewModel.activeTaskTitle.collectAsStateWithLifecycle()
                val activeTaskDurationMinutes by viewModel.activeTaskDurationMinutes.collectAsStateWithLifecycle()
                val remainingSeconds by viewModel.remainingSeconds.collectAsStateWithLifecycle()
                val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
                val isBreakMode by viewModel.isBreakMode.collectAsStateWithLifecycle()

                Box(modifier = Modifier.fillMaxSize()) {
                    // Animated Atmospheric Canvas Background
                    AtmosphericBackground()

                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            TopHeaderBar(
                                userLevel = userProfile.level,
                                avatarUrl = userProfile.avatarUrl,
                                onAvatarClick = { viewModel.selectTab(NavigationTab.PROFILE) }
                            )
                        },
                        bottomBar = {
                            BottomNavBar(
                                selectedTab = selectedTab,
                                onTabSelected = { viewModel.selectTab(it) }
                            )
                        }
                    ) { innerPadding ->
                        Crossfade(
                            targetState = selectedTab,
                            label = "tab_fade",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) { tab ->
                            when (tab) {
                                NavigationTab.DASHBOARD -> DashboardScreen(
                                    userProfile = userProfile,
                                    tasks = tasks,
                                    onStartFocus = { taskTitle -> viewModel.startFocusOnTask(taskTitle) },
                                    onCompleteTask = { task -> viewModel.updateTaskStatus(task, "Done") }
                                )

                                NavigationTab.TASKS -> TasksScreen(
                                    tasks = tasks,
                                    onUpdateTaskStatus = { task, newStatus -> viewModel.updateTaskStatus(task, newStatus) },
                                    onAddTask = { title, category, priority, dueDate ->
                                        viewModel.addNewTask(title, category, priority, dueDate)
                                    },
                                    onStartFocus = { taskTitle -> viewModel.startFocusOnTask(taskTitle) }
                                )

                                NavigationTab.FOCUS -> FocusTimerScreen(
                                    taskTitle = activeTaskTitle,
                                    durationMinutes = activeTaskDurationMinutes,
                                    remainingSeconds = remainingSeconds,
                                    isRunning = isTimerRunning,
                                    isBreakMode = isBreakMode,
                                    onToggleTimer = { viewModel.toggleTimer() },
                                    onStopTimer = { viewModel.stopTimer() },
                                    onToggleBreakMode = { viewModel.toggleBreakMode() }
                                )

                                NavigationTab.CALENDAR -> CalendarScreen(
                                    events = calendarEvents,
                                    onAddEvent = { title, subtitle, time, date ->
                                        viewModel.addCalendarEvent(title, subtitle, time, date)
                                    }
                                )

                                NavigationTab.PROFILE -> ProfileScreen(
                                    userProfile = userProfile,
                                    achievements = achievements
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
