package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val category: String = "Work", // "Work", "Personal", "Study"
    val status: String = "To Do", // "To Do", "In Progress", "Done"
    val priority: String = "Medium", // "High Priority", "Medium", "Low"
    val durationMinutes: Int = 25,
    val completedSubtasks: Int = 0,
    val totalSubtasks: Int = 0,
    val dueDate: String = "Today",
    val commentCount: Int = 0,
    val isOverdue: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
