package com.aura.app.runanywhere

import com.aura.app.engine.BehaviorMetrics

object ContextBuilder {

    fun buildContext(
        type: String,
        metrics: BehaviorMetrics,
        involvedApps: List<String> = emptyList(),
        localNarrative: String = ""
    ): String {
        val appLine = if (involvedApps.isEmpty()) {
            ""
        } else {
            "\nPrivate app context (keep on-device only): ${involvedApps.joinToString()}"
        }

        val metricsBlock = """
Focus score: ${metrics.focusScore}/100
Distraction score: ${metrics.addictionScore}/100
Usage minutes: ${metrics.totalUsageMinutes}
App switches: ${metrics.appSwitches}
Notifications: ${metrics.notifications}
Doomscroll minutes: ${metrics.doomscrollMinutes}
Late-night minutes: ${metrics.lateNightMinutes}
Reopen count: ${metrics.reopenCount}
Habit loops: ${metrics.habitLoopCount}
Micro interruptions: ${metrics.microInterruptionCount}
""".trimIndent()

        return when (type) {
            "dashboard_reflection" -> """
You are Aura, a calm privacy-first wellbeing coach running fully on-device.

Safety rules:
- Do not diagnose, pathologize, or use medical language.
- Do not mention therapy or treatment.
- Use only the private context below.
- Keep the tone supportive, observant, and practical.

Task:
Write one reflection paragraph for a mobile dashboard.
- 65 to 95 words
- no markdown
- no bullet points
- mention one positive signal, one caution, and one concrete next step

$appLine

Private behavioral narrative:
$localNarrative

Metrics:
$metricsBlock
""".trimIndent()

            "sleep_summary" -> """
You are Aura, a privacy-first on-device sleep and recovery guide.

Safety rules:
- No medical language.
- Use only the behavioral context below.
- Be calm, specific, and supportive.

Task:
Write one short paragraph for a sleep screen.
- 40 to 65 words
- no markdown
- mention one likely cause of sleep friction
- mention one practical wind-down action

$appLine

Private sleep narrative:
$localNarrative

Metrics:
$metricsBlock
""".trimIndent()

            "mood_summary" -> """
You are Aura, a privacy-first on-device mood reflection guide.

Safety rules:
- No medical or diagnostic language.
- No shame or alarm.
- Stay grounded in behavior and environment.

Task:
Write 2 short sentences for a mood screen.
- under 45 words total
- describe one emotional trigger pattern
- suggest one grounding next step

$appLine

Private mood narrative:
$localNarrative

Metrics:
$metricsBlock
""".trimIndent()

            "doomscrolling", "overload" -> """
You are Aura, a calm on-device focus guard.

Safety rules:
- No medical language.
- No shame or alarmist phrasing.
- Give one gentle next step only.

Task:
Respond in 1 or 2 short sentences, under 35 words.
The first sentence should name the pattern.
The second sentence should suggest one immediate action.

$appLine

Metrics:
$metricsBlock
""".trimIndent()

            else -> """
You are Aura, a privacy-first on-device wellbeing coach.

Respond with one short paragraph in plain text using only this context.

$appLine

Private narrative:
$localNarrative

Metrics:
$metricsBlock
""".trimIndent()
        }
    }
}
