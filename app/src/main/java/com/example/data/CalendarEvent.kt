package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val time: String, // e.g. "10:00 AM"
    val dateString: String, // e.g. "Oct 15"
    val iconType: String = "groups", // "groups", "code", "fitness_center", "calendar"
    val colorType: String = "primary" // "primary", "secondary", "tertiary"
)
