package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.components.NavigationTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FocusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FocusRepository

    init {
        val dao = AppDatabase.getDatabase(application).taskDao()
        repository = FocusRepository(dao)

        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val tasks: StateFlow<List<TaskItem>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEvent>> = repository.calendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<Achievement>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation State
    val selectedTab = MutableStateFlow(NavigationTab.DASHBOARD)

    // Focus Timer State
    val activeTaskTitle = MutableStateFlow("Finish AI Project")
    val activeTaskDurationMinutes = MutableStateFlow(25)
    val remainingSeconds = MutableStateFlow(25 * 60)
    val isTimerRunning = MutableStateFlow(false)
    val isBreakMode = MutableStateFlow(false)

    private var timerJob: Job? = null

    fun selectTab(tab: NavigationTab) {
        selectedTab.value = tab
    }

    fun startFocusOnTask(taskTitle: String, durationMinutes: Int = 25) {
        activeTaskTitle.value = taskTitle
        activeTaskDurationMinutes.value = durationMinutes
        remainingSeconds.value = durationMinutes * 60
        isBreakMode.value = false
        selectedTab.value = NavigationTab.FOCUS
        startTimer()
    }

    fun toggleTimer() {
        if (isTimerRunning.value) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun startTimer() {
        if (isTimerRunning.value) return
        isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (remainingSeconds.value > 0 && isTimerRunning.value) {
                delay(1000L)
                remainingSeconds.value -= 1
            }
            if (remainingSeconds.value <= 0) {
                isTimerRunning.value = false
                onTimerCompleted()
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun stopTimer() {
        pauseTimer()
        remainingSeconds.value = activeTaskDurationMinutes.value * 60
    }

    fun toggleBreakMode() {
        pauseTimer()
        if (isBreakMode.value) {
            isBreakMode.value = false
            remainingSeconds.value = activeTaskDurationMinutes.value * 60
        } else {
            isBreakMode.value = true
            remainingSeconds.value = 5 * 60
        }
    }

    private fun onTimerCompleted() {
        viewModelScope.launch {
            val current = userProfile.value
            val addedXp = 100
            val newXp = current.currentXp + addedXp
            var newLevel = current.level
            var nextLevelXp = current.nextLevelXp
            if (newXp >= nextLevelXp) {
                newLevel += 1
                nextLevelXp += 1000
            }
            repository.updateUserProfile(
                current.copy(
                    currentXp = newXp,
                    level = newLevel,
                    nextLevelXp = nextLevelXp,
                    tasksDone = current.tasksDone + 1
                )
            )
        }
    }

    fun updateTaskStatus(task: TaskItem, newStatus: String) {
        viewModelScope.launch {
            repository.updateTask(task.copy(status = newStatus))
            if (newStatus == "Done") {
                val current = userProfile.value
                repository.updateUserProfile(
                    current.copy(
                        tasksDone = current.tasksDone + 1,
                        currentXp = current.currentXp + 50
                    )
                )
            }
        }
    }

    fun addNewTask(title: String, category: String, priority: String, dueDate: String) {
        viewModelScope.launch {
            repository.insertTask(
                TaskItem(
                    title = title,
                    category = category,
                    status = "To Do",
                    priority = priority,
                    dueDate = dueDate
                )
            )
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun addCalendarEvent(title: String, subtitle: String, time: String, dateString: String) {
        viewModelScope.launch {
            repository.insertCalendarEvent(
                CalendarEvent(
                    title = title,
                    subtitle = subtitle,
                    time = time,
                    dateString = dateString
                )
            )
        }
    }
}
