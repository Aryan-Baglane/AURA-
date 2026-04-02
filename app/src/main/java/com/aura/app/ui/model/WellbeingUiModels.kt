package com.aura.app.ui.model

data class SleepConsistencyBar(
    val label: String,
    val bedtimeHour: Float?,
    val wakeHour: Float?,
    val highlighted: Boolean = false
)

data class RoutineStepUi(
    val title: String,
    val description: String,
    val timeLabel: String,
    val metaLabel: String,
    val kind: String,
    val enabled: Boolean = false
)

data class MoodCorrelationPoint(
    val x: Float,
    val y: Float,
    val tone: String
)
