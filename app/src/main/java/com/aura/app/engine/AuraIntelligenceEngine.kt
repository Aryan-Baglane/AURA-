package com.aura.app.engine

import com.aura.app.data.model.AppSession
import com.aura.app.data.model.HabitLoop
import kotlin.math.abs
import kotlin.math.roundToInt

data class AuraDaySlice(
    val label: String,
    val metrics: BehaviorMetrics
)

data class DailyActivitySignal(
    val label: String,
    val productive: Float,
    val neutral: Float,
    val distracting: Float
)

data class HabitAlertSignal(
    val title: String,
    val subtitle: String,
    val kind: String
)

data class AuraLocalDeck(
    val activitySignals: List<DailyActivitySignal>,
    val flowStateStatus: String,
    val flowStateDescription: String,
    val flowStateCoachTip: String,
    val habitAlerts: List<HabitAlertSignal>,
    val circadianSummary: String,
    val sleepDebtText: String,
    val socialFrictionLabel: String,
    val focusReadiness: Int,
    val reflectionText: String,
    val onDeviceNarrative: String
)

class AuraIntelligenceEngine {

    fun buildDeck(
        daySlices: List<AuraDaySlice>,
        todayMetrics: BehaviorMetrics,
        recentSessions: List<AppSession>,
        recentHabitLoops: List<HabitLoop>,
        activePeakWindowText: String,
        sleepQuality: Int,
        socialFrictionScore: Int
    ): AuraLocalDeck {
        val activitySignals = daySlices.takeLast(5).mapNotNull(::buildActivitySignal)
        val previousAverageFocus = daySlices.dropLast(1).map { it.metrics.focusScore }.averageOr(todayMetrics.focusScore.toDouble())
        val focusDeltaPercent = if (previousAverageFocus <= 0.0) {
            0
        } else {
            (((todayMetrics.focusScore - previousAverageFocus) / previousAverageFocus) * 100.0).roundToInt()
        }

        val flowStateStatus = when {
            todayMetrics.focusScore >= 76 && socialFrictionScore < 42 -> "ACTIVE PEAK"
            todayMetrics.focusScore >= 62 -> "STEADY FLOW"
            todayMetrics.addictionScore >= 60 || socialFrictionScore >= 60 -> "FRICTION DETECTED"
            else -> "RECALIBRATING"
        }

        val flowStateDescription = buildFlowDescription(
            focusDeltaPercent = focusDeltaPercent,
            peakWindow = activePeakWindowText,
            metrics = todayMetrics
        )

        val flowStateCoachTip = buildCoachTip(flowStateStatus, todayMetrics)
        val habitAlerts = buildHabitAlerts(recentSessions, recentHabitLoops, todayMetrics)
        val circadianSummary = buildCircadianSummary(todayMetrics)
        val sleepDebtText = buildSleepDebtText(todayMetrics, sleepQuality)
        val socialFrictionLabel = scoreLabel(
            score = socialFrictionScore,
            lowCutoff = 35,
            mediumCutoff = 68
        )
        val focusReadiness = ((todayMetrics.focusScore * 0.58) + (sleepQuality * 0.42)).roundToInt().coerceIn(0, 100)
        val reflectionText = buildReflection(
            focusReadiness = focusReadiness,
            peakWindow = activePeakWindowText,
            flowStateStatus = flowStateStatus,
            metrics = todayMetrics
        )
        val onDeviceNarrative = buildString {
            append("Flow state: ")
            append(flowStateStatus)
            append(". ")
            append(flowStateDescription)
            append(" App switches: ")
            append(todayMetrics.appSwitches)
            append(". Notifications: ")
            append(todayMetrics.notifications)
            append(". Late-night use: ")
            append(formatDurationText(todayMetrics.lateNightMinutes))
            append(".")
            append(" ")
            append(" Coach note: ")
            append(flowStateCoachTip)
            append(" Circadian pulse: ")
            append(circadianSummary)
            append(" ")
            if (habitAlerts.isNotEmpty()) {
                append("Alerts: ")
                append(habitAlerts.joinToString(separator = " | ") { "${it.title} (${it.subtitle})" })
                append(".")
            }
        }

        return AuraLocalDeck(
            activitySignals = activitySignals,
            flowStateStatus = flowStateStatus,
            flowStateDescription = flowStateDescription,
            flowStateCoachTip = flowStateCoachTip,
            habitAlerts = habitAlerts,
            circadianSummary = circadianSummary,
            sleepDebtText = sleepDebtText,
            socialFrictionLabel = socialFrictionLabel,
            focusReadiness = focusReadiness,
            reflectionText = reflectionText,
            onDeviceNarrative = onDeviceNarrative
        )
    }

    fun buildRealtimeNudge(type: String, metrics: BehaviorMetrics): String {
        return when (type) {
            "doomscrolling" -> {
                if (metrics.doomscrollMinutes >= 30) {
                    "A passive scrolling loop is building. Put the feed down for 10 minutes and switch to one deliberate next task."
                } else {
                    "Scrolling is starting to drift. Take a brief pause, breathe once, and reopen only the app you actually need."
                }
            }

            "overload" -> {
                if (metrics.appSwitches >= 20) {
                    "Context switching is draining momentum. Silence low-priority noise and stay inside one app for the next 12 minutes."
                } else {
                    "Your attention is fragmenting. Close the extra tabs and protect a short single-task block."
                }
            }

            else -> "Your rhythm is wobbling a little. Reset with one intentional action before opening something new."
        }
    }

    fun humanizeAppName(packageName: String): String {
        val lower = packageName.lowercase()
        return when {
            "instagram" in lower -> "Instagram"
            "tiktok" in lower -> "TikTok"
            "youtube" in lower -> "YouTube"
            "whatsapp" in lower -> "WhatsApp"
            "telegram" in lower -> "Telegram"
            "facebook" in lower -> "Facebook"
            "reddit" in lower -> "Reddit"
            "twitter" in lower || "x.com" in lower -> "X"
            "chrome" in lower -> "Chrome"
            "spotify" in lower -> "Spotify"
            else -> packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    private fun buildActivitySignal(slice: AuraDaySlice): DailyActivitySignal? {
        if (slice.metrics.totalUsageMinutes <= 0 && slice.metrics.appSwitches <= 0 && slice.metrics.notifications <= 0) {
            return null
        }

        val productiveRaw = slice.metrics.focusScore.toFloat().coerceIn(0f, 100f)
        val distractingRaw = slice.metrics.addictionScore.toFloat().coerceIn(0f, 100f)
        val neutralRaw = (100f - productiveRaw - distractingRaw).coerceAtLeast(0f)
        val total = productiveRaw + neutralRaw + distractingRaw
        if (total <= 0f) {
            return null
        }

        return DailyActivitySignal(
            label = slice.label,
            productive = (productiveRaw / total) * 100f,
            neutral = (neutralRaw / total) * 100f,
            distracting = (distractingRaw / total) * 100f
        )
    }

    private fun buildFlowDescription(
        focusDeltaPercent: Int,
        peakWindow: String,
        metrics: BehaviorMetrics
    ): String {
        if (metrics.totalUsageMinutes <= 0 || peakWindow.startsWith("Not enough")) {
            return "Use the phone a little longer to reveal a true focus window from recent activity."
        }

        val deltaValue = abs(focusDeltaPercent)
        val deltaText = when {
            focusDeltaPercent > 0 -> "$deltaValue% higher"
            focusDeltaPercent < 0 -> "$deltaValue% lower"
            else -> "steady"
        }

        val environmentLine = when {
            metrics.notifications <= 8 && metrics.appSwitches <= 8 -> "The quieter environment helped you stay in the zone."
            metrics.microInterruptionCount >= 5 -> "Micro-interruptions are clipping the end of your deeper focus windows."
            metrics.appSwitches >= 14 -> "Frequent context changes are reducing how long the flow lasts."
            else -> "A little structure around that window should make the rhythm easier to repeat."
        }

        return if (focusDeltaPercent == 0) {
            "Your focus held fairly steady around the $peakWindow window. $environmentLine"
        } else {
            "Your focus was $deltaText around the $peakWindow window. $environmentLine"
        }
    }

    private fun buildCoachTip(flowStateStatus: String, metrics: BehaviorMetrics): String {
        return when {
            flowStateStatus == "ACTIVE PEAK" ->
                "Keep this momentum for tomorrow's creative block."
            metrics.doomscrollMinutes >= 20 ->
                "Place your highest-friction app behind one extra tap before tonight."
            metrics.notifications >= 15 ->
                "Batch notifications for one short check window instead of grazing all day."
            metrics.lateNightMinutes >= 25 ->
                "Protect the first 20 minutes after waking by avoiding feeds."
            else ->
                "Anchor one deliberate start ritual before opening the first distracting app."
        }
    }

    private fun buildHabitAlerts(
        recentSessions: List<AppSession>,
        recentHabitLoops: List<HabitLoop>,
        todayMetrics: BehaviorMetrics
    ): List<HabitAlertSignal> {
        val alerts = mutableListOf<HabitAlertSignal>()
        val recentSocialApps = recentSessions
            .groupBy { humanizeAppName(it.appPackage) }
            .entries
            .sortedByDescending { entry ->
                entry.value.size * 10 + entry.value.sumOf { ((it.endTime - it.startTime) / 60_000L).toInt() }
            }

        recentSocialApps.firstOrNull()?.let { topApp ->
            val title = when (topApp.key) {
                "Instagram" -> "You might be in an Instagram loop!"
                "TikTok" -> "TikTok scrolling streak"
                "YouTube" -> "YouTube drift detected"
                else -> "${topApp.key} loop building"
            }
            val subtitle = when {
                topApp.value.size >= 4 -> "Multiple quick returns showed up in your recent focus window."
                else -> "Recent check-ins suggest this app is pulling attention back in."
            }
            alerts += HabitAlertSignal(
                title = title,
                subtitle = subtitle,
                kind = if (topApp.key == "TikTok" || topApp.key == "YouTube") "scroll" else "social"
            )
        }

        recentHabitLoops.firstOrNull()?.let { loop ->
            val sequence = loop.sequencePackages
                .split("->")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map(::humanizeAppName)
                .distinct()

            val label = if (sequence.isNotEmpty()) {
                sequence.joinToString(" to ")
            } else {
                "rapid context switching"
            }
            alerts += HabitAlertSignal(
                title = "Habit loop: $label",
                subtitle = if (loop.triggerType.equals("NOTIFICATION", ignoreCase = true)) {
                    "Notifications appear to be restarting this loop."
                } else {
                    "Detected repeated back-and-forth switching in a short window."
                },
                kind = "switch"
            )
        }

        if (todayMetrics.lateNightMinutes >= 20) {
            alerts += HabitAlertSignal(
                title = "Late-night recovery drag",
                subtitle = "Screen time after 11 PM is making tomorrow's focus harder to hold.",
                kind = "night"
            )
        }

        return alerts.take(2)
    }

    private fun buildCircadianSummary(metrics: BehaviorMetrics): String {
        return when {
            metrics.totalUsageMinutes <= 0 ->
                "Use the phone for a few evenings to reveal a real circadian pattern."
            metrics.lateNightMinutes > 0 ->
                "Phone activity continued for ${formatDurationText(metrics.lateNightMinutes)} after 11 PM on the latest day with data."
            else ->
                "No late-night phone sessions were detected in the latest day with data."
        }
    }

    private fun buildSleepDebtText(metrics: BehaviorMetrics, sleepQuality: Int): String {
        if (metrics.totalUsageMinutes <= 0) {
            return "0h 00m"
        }
        return formatDurationText(metrics.lateNightMinutes)
    }

    private fun buildReflection(
        focusReadiness: Int,
        peakWindow: String,
        flowStateStatus: String,
        metrics: BehaviorMetrics
    ): String {
        return when {
            metrics.totalUsageMinutes <= 0 -> {
                "Aura needs a little more real device activity before it can reflect a stable pattern back to you."
            }

            focusReadiness >= 76 -> {
                "I noticed your sharper work is clustering around $peakWindow. That alignment with your natural attention rhythm is helping the day feel lighter. Keep placing demanding tasks there and let noisier hours carry the lighter admin."
            }

            flowStateStatus == "FRICTION DETECTED" -> {
                "Your attention is still finding its footing, but the pattern is readable now. When you protect the first part of $peakWindow from switching and notifications, focus settles faster and the rest of the day feels less jagged."
            }

            metrics.lateNightMinutes >= 25 -> {
                "There is a strong rhythm here: late-night activity is costing you some steadiness the next day. If you shorten that final screen window, your sharper morning focus should arrive with less resistance."
            }

            else -> {
                "Your behavioral pattern is starting to stabilize. Keep pairing important work with the calmer part of your day and use quick check-ins only after you finish the task that matters most."
            }
        }
    }

    private fun formatDurationText(totalMinutes: Int): String {
        val clamped = totalMinutes.coerceAtLeast(0)
        val hours = clamped / 60
        val minutes = clamped % 60
        return "${hours}h ${minutes.toString().padStart(2, '0')}m"
    }

    private fun scoreLabel(score: Int, lowCutoff: Int, mediumCutoff: Int): String {
        return when {
            score < lowCutoff -> "Low"
            score < mediumCutoff -> "Moderate"
            else -> "High"
        }
    }

    private fun List<Int>.averageOr(defaultValue: Double): Double {
        return if (isEmpty()) defaultValue else average()
    }
}
