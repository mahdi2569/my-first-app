package com.example.data

import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: TaskDao) {
    val tasks: Flow<List<TaskItem>> = dao.getAllTasks()
    val calendarEvents: Flow<List<CalendarEvent>> = dao.getAllCalendarEvents()
    val achievements: Flow<List<Achievement>> = dao.getAllAchievements()
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()

    suspend fun insertTask(task: TaskItem): Long = dao.insertTask(task)
    suspend fun updateTask(task: TaskItem) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskItem) = dao.deleteTask(task)

    suspend fun insertCalendarEvent(event: CalendarEvent) = dao.insertCalendarEvent(event)
    suspend fun updateUserProfile(profile: UserProfile) = dao.updateUserProfile(profile)

    suspend fun prepopulateIfEmpty() {
        // Prepopulate tasks if needed
        val defaultTasks = listOf(
            TaskItem(title = "Finalize VisionOS Shader Specs", category = "Work", status = "To Do", priority = "High Priority", dueDate = "Today", commentCount = 3),
            TaskItem(title = "Refactor Glassmorphism Utilities", category = "Work", status = "To Do", priority = "Medium", dueDate = "Tomorrow"),
            TaskItem(title = "Implement Breathing Shadow Logic", category = "Work", status = "In Progress", priority = "High Priority", dueDate = "In 2 hrs"),
            TaskItem(title = "Setup Spatial Grid System", category = "Work", status = "Done", priority = "Low", dueDate = "Completed Yesterday"),
            TaskItem(title = "Send Q3 performance report", category = "Work", status = "To Do", priority = "High Priority", dueDate = "Today, 5:00 PM"),
            TaskItem(title = "Weekly sync meeting", category = "Work", status = "Done", priority = "Medium", dueDate = "10:00 AM"),
            TaskItem(title = "Finalize investor presentation", category = "Work", status = "To Do", priority = "Medium", completedSubtasks = 2, totalSubtasks = 3),
            TaskItem(title = "Study Python Concepts", category = "Study", status = "To Do", priority = "High Priority", dueDate = "45 min"),
            TaskItem(title = "Design Sync Meeting", category = "Work", status = "To Do", priority = "Medium", dueDate = "2:00 PM"),
            TaskItem(title = "Gym session (Leg day)", category = "Personal", status = "To Do", priority = "Low", dueDate = "Evening")
        )
        for (task in defaultTasks) {
            dao.insertTask(task)
        }

        // Prepopulate calendar events
        val defaultEvents = listOf(
            CalendarEvent(title = "Design Review Sync", subtitle = "FocusFlow UI/UX Team", time = "10:00 AM", dateString = "Oct 15", iconType = "groups", colorType = "primary"),
            CalendarEvent(title = "Python Study", subtitle = "Machine Learning Basics", time = "2:00 PM", dateString = "Oct 15", iconType = "code", colorType = "primary"),
            CalendarEvent(title = "Gym", subtitle = "Upper Body Routine", time = "8:00 PM", dateString = "Oct 15", iconType = "fitness_center", colorType = "secondary")
        )
        for (event in defaultEvents) {
            dao.insertCalendarEvent(event)
        }

        // Prepopulate achievements
        val defaultAchievements = listOf(
            Achievement(id = "centurion", title = "Centurion", description = "Complete 100 focus sessions.", iconName = "military_tech", isUnlocked = false, currentProgress = 80, maxProgress = 100),
            Achievement(id = "early_bird", title = "Early Bird", description = "Start 10 tasks before 7 AM.", iconName = "wb_twilight", isUnlocked = false, currentProgress = 4, maxProgress = 10),
            Achievement(id = "consistency_king", title = "Consistency King", description = "Maintain a daily focus streak for 30 consecutive days without fail.", iconName = "workspace_premium", isUnlocked = true, currentProgress = 30, maxProgress = 30)
        )
        for (ach in defaultAchievements) {
            dao.insertAchievement(ach)
        }

        // Prepopulate profile
        dao.updateUserProfile(UserProfile())
    }
}
