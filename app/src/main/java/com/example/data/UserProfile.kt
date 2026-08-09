package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Mahdi",
    val title: String = "Focus Architect",
    val level: Int = 12,
    val rank: String = "Architect",
    val currentXp: Int = 1240,
    val nextLevelXp: Int = 2000,
    val streakDays: Int = 35,
    val tasksDone: Int = 580,
    val focusHours: Int = 4,
    val productivityScore: Int = 87,
    val avatarUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuBUlfL3HG_CaDXYnb52hTt_sTbJ87NqfIAbOpuyQjeYn9MrDooJYvh1PEiBMJw9uYDTtW0ILqhaABqGAUYS2qbAvhkd3BNpcxHJUMbdruGWLPdwo-dzJ5YsPezatMjFbGvG7x-P8AwVqu1nuCdEpNng4JItf4zBDQ7zaB21LhfVy58RMeCdWCBTO26CDeE7SSbQ-FhAGC5vTtL600vDwc5qWA5attb2DWRPuHlku_OtsjZ4HCsU76yMMQ"
)
