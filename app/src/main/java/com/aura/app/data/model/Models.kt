package com.aura.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_events")
data class UserEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val eventType: String,
    val appPackage: String? = null,
    val metadataJson: String? = null
)

@Entity(tableName = "app_sessions")
data class AppSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appPackage: String,
    val startTime: Long,
    val endTime: Long,
    val totalScrolls: Int,
    val interactionCount: Int,
    val notificationCount: Int,
    val isLateNight: Boolean
)

@Entity(tableName = "habit_loops")
data class HabitLoop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sequencePackages: String,
    val timestamp: Long,
    val loopDurationMs: Long,
    val triggerType: String? = null
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val currentAppPackage: String?,
    val expectedDurationMs: Long,
    val interrupted: Boolean,
    val interruptionCount: Int
)

@Entity(tableName = "interruptions")
data class Interruption(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val interruptingPackage: String,
    val interruptedAppPackage: String,
    val wasTyping: Boolean,
    val timeToReturnMs: Long? = null
)


@Entity(tableName = "insights")
data class Insight(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val type: String,
    val score: Int,
    val title: String,
    val description: String,
    val severity: String
)
