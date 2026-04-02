package com.aura.app.engine

import com.aura.app.data.model.AppSession
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Interruption
import com.aura.app.data.model.Insight

data class BehaviorMetrics(
    val totalUsageMinutes: Int,
    val appSwitches: Int,
    val notifications: Int,
    val doomscrollMinutes: Int,
    val lateNightMinutes: Int,
    val passiveScrollRatio: Double,
    val reopenCount: Int,
    val habitLoopCount: Int,
    val microInterruptionCount: Int,
    val focusScore: Int,
    val addictionScore: Int,
    val issues: List<String>
)

class BehaviorEngine {

    fun analyze(
        sessions: List<AppSession>, 
        habitLoops: List<HabitLoop>, 
        interruptions: List<Interruption>
    ): BehaviorMetrics {
        val orderedSessions = sessions.sortedBy { it.startTime }
        val totalUsageMinutes = orderedSessions.sumOf { ((it.endTime - it.startTime) / 60000).toInt() }
        val notifications = orderedSessions.sumOf { it.notificationCount }
        val appSwitches = orderedSessions.zipWithNext().count { (previous, next) ->
            previous.appPackage != next.appPackage
        }
        val doomscrollMinutes = orderedSessions.count { it.totalScrolls >= 60 && it.interactionCount <= 20 } * 10
        val lateNightMinutes = orderedSessions.count { it.isLateNight } * 15
        val reopenCount = orderedSessions.groupBy { it.appPackage }.values.count { it.size >= 3 }
        val passiveScrollRatio = if (totalUsageMinutes == 0) 0.0 else (doomscrollMinutes.toDouble() / totalUsageMinutes.toDouble()).coerceIn(0.0, 1.0)
        val habitLoopCount = habitLoops.size
        val microInterruptionCount = interruptions.size

        val focus = calculateFocusScore(appSwitches, notifications, doomscrollMinutes, totalUsageMinutes, microInterruptionCount)
        val addiction = calculateAddictionScore(doomscrollMinutes, reopenCount, lateNightMinutes, notifications, habitLoopCount)

        val issues = buildList {
            if (doomscrollMinutes >= 20) add("Doomscrolling pattern")
            if (appSwitches >= 15) add("Rapid app switching")
            if (notifications >= 25) add("Notification overload")
            if (lateNightMinutes >= 30) add("Late-night overuse")
            if (reopenCount >= 3) add("Compulsive reopen loop")
            if (habitLoopCount >= 2) add("Multi-app habit loops detected")
            if (microInterruptionCount >= 5) add("Frequent micro-interruptions during tasks")
            if (passiveScrollRatio >= 0.5) add("High passive consumption")
        }

        return BehaviorMetrics(
            totalUsageMinutes = totalUsageMinutes,
            appSwitches = appSwitches,
            notifications = notifications,
            doomscrollMinutes = doomscrollMinutes,
            lateNightMinutes = lateNightMinutes,
            passiveScrollRatio = passiveScrollRatio,
            reopenCount = reopenCount,
            habitLoopCount = habitLoopCount,
            microInterruptionCount = microInterruptionCount,
            focusScore = focus,
            addictionScore = addiction,
            issues = issues
        )
    }



    fun buildInsights(metrics: BehaviorMetrics): List<Insight> {
        val now = System.currentTimeMillis()
        val list = mutableListOf<Insight>()

        list += Insight(
            timestamp = now,
            type = "SCORE",
            score = metrics.focusScore,
            title = "Focus Score",
            description = "Your focus score is ${metrics.focusScore}/100.",
            severity = severity(metrics.focusScore, inverse = false)
        )
        list += Insight(
            timestamp = now,
            type = "SCORE",
            score = metrics.addictionScore,
            title = "Distraction Risk",
            description = "Your distraction risk score is ${metrics.addictionScore}/100.",
            severity = severity(metrics.addictionScore, inverse = true)
        )

        metrics.issues.forEach { issue ->
            val description = when (issue) {
                "Doomscrolling pattern" -> "Try a 10-minute scrolling timer and switch to a purposeful task."
                "Rapid app switching" -> "Single-task mode can reduce context switching and mental fatigue."
                "Notification overload" -> "Silence low-priority notifications for one focus window."
                "Late-night overuse" -> "Set a bedtime focus period and keep the phone away from bed."
                "Compulsive reopen loop" -> "Add a cooldown or app limit to break the repeat-open loop."
                "High passive consumption" -> "Move from passive consumption to active interaction or a break."
                "Multi-app habit loops detected" -> "You tend to bounce between specific apps. Take a breath rather than defaulting to the loop."
                "Frequent micro-interruptions during tasks" -> "You're often interrupted while actively typing or engaging. Try 'Do Not Disturb' while working."
                else -> "A behavior pattern was detected."
            }
            list += Insight(
                timestamp = now,
                type = "ISSUE",
                score = 75,
                title = issue,
                description = description,
                severity = "MEDIUM"
            )
        }
        return list
    }

    private fun calculateFocusScore(
        appSwitches: Int,
        notifications: Int,
        doomscrollMinutes: Int,
        totalUsageMinutes: Int,
        microInterruptionCount: Int
    ): Int {
        var score = 100
        score -= appSwitches * 2
        score -= notifications
        score -= doomscrollMinutes / 2
        score -= microInterruptionCount * 4
        if (totalUsageMinutes > 240) score -= 10
        return score.coerceIn(0, 100)
    }

    private fun calculateAddictionScore(
        doomscrollMinutes: Int,
        reopenCount: Int,
        lateNightMinutes: Int,
        notifications: Int,
        habitLoopCount: Int
    ): Int {
        var score = 0
        score += doomscrollMinutes * 2
        score += reopenCount * 12
        score += lateNightMinutes * 2
        score += notifications / 2
        score += habitLoopCount * 15
        return score.coerceIn(0, 100)
    }

    private fun severity(score: Int, inverse: Boolean): String {
        return if (inverse) {
            when {
                score >= 75 -> "HIGH"
                score >= 50 -> "MEDIUM"
                else -> "LOW"
            }
        } else {
            when {
                score >= 80 -> "HIGH"
                score >= 60 -> "MEDIUM"
                else -> "LOW"
            }
        }
    }
}
