package com.aura.app.engine

import com.aura.app.AuraApplication
import com.aura.app.BuildConfig
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Insight
import com.aura.app.data.model.Interruption
import com.aura.app.data.model.UserEvent
import com.aura.app.runanywhere.AiAdvisor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object BackgroundInsightCoordinator {
    private const val LOCAL_REFRESH_MS = 45L * 60L * 1000L
    private const val OVERVIEW_REFRESH_MS = 3L * 60L * 60L * 1000L
    private const val LOOP_DELAY_MS = 20L * 60L * 1000L
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private val refreshMutex = Mutex()

    @Volatile
    private var periodicJob: Job? = null

    fun start(app: AuraApplication, scope: CoroutineScope) {
        if (periodicJob?.isActive == true) {
            return
        }

        periodicJob = scope.launch(Dispatchers.IO) {
            refreshIfNeeded(app, force = false)
            while (isActive) {
                delay(LOOP_DELAY_MS)
                refreshIfNeeded(app, force = false)
            }
        }
    }

    suspend fun forceRefresh(app: AuraApplication) {
        refreshIfNeeded(app, force = true)
    }

    suspend fun refreshIfNeeded(
        app: AuraApplication,
        force: Boolean = false
    ) {
        refreshMutex.withLock {
            val now = System.currentTimeMillis()
            val repository = app.repository
            val recentInsights = repository.getRecentInsights(80)

            val shouldRefreshSleep = force || isStale(recentInsights, "SLEEP_AI", now, LOCAL_REFRESH_MS)
            val shouldRefreshMood = force || isStale(recentInsights, "MOOD_AI", now, LOCAL_REFRESH_MS)
            val shouldRefreshOverview = force || isStale(recentInsights, "AI_OVERVIEW", now, OVERVIEW_REFRESH_MS)

            if (!shouldRefreshSleep && !shouldRefreshMood && !shouldRefreshOverview) {
                return
            }

            val snapshot = buildSnapshot(app)
            if (!snapshot.usageAccessGranted && snapshot.recentSessions.isEmpty()) {
                return
            }
            val canAnalyzeSleep = snapshot.hasObservedSleepWindow || snapshot.todayMetrics.lateNightMinutes > 0
            val canAnalyzeMood = snapshot.moodCheckins.isNotEmpty()

            var latestSleepSummary = recentInsights.firstOrNull { it.type == "SLEEP_AI" }?.description.orEmpty()
            var latestMoodSummary = recentInsights.firstOrNull { it.type == "MOOD_AI" }?.description.orEmpty()

            if (shouldRefreshSleep && canAnalyzeSleep) {
                val sleepText = runCatching {
                    AiAdvisor.getAdvice(
                        type = "sleep_summary",
                        metrics = snapshot.todayMetrics,
                        involvedApps = snapshot.nightApps,
                        localNarrative = buildSleepNarrative(snapshot)
                    )
                }.getOrNull()

                if (sleepText.isNullOrBlank()) {
                    latestSleepSummary = ""
                } else {
                    latestSleepSummary = sleepText

                    logInsightIfChanged(
                        repository = repository,
                        recentInsights = recentInsights,
                        type = "SLEEP_AI",
                        title = "Late-Night Digital Friction",
                        description = sleepText,
                        score = snapshot.sleepQuality
                    )
                }
            }

            if (shouldRefreshMood && canAnalyzeMood) {
                val moodText = runCatching {
                    AiAdvisor.getAdvice(
                        type = "mood_summary",
                        metrics = snapshot.todayMetrics,
                        involvedApps = snapshot.moodCheckins.map { it.label },
                        localNarrative = buildMoodNarrative(snapshot)
                    )
                }.getOrNull()

                if (moodText.isNullOrBlank()) {
                    latestMoodSummary = ""
                } else {
                    latestMoodSummary = moodText
                    logInsightIfChanged(
                        repository = repository,
                        recentInsights = recentInsights,
                        type = "MOOD_AI",
                        title = "Emotional Triggers",
                        description = moodText,
                        score = snapshot.socialFrictionScore
                    )
                }
            }

            if (shouldRefreshOverview && snapshot.geminiClient.isConfigured()) {
                val overviewText = snapshot.geminiClient.generateText(
                    prompt = snapshot.geminiClient.buildOverviewPrompt(
                        weekLabel = snapshot.weekLabel,
                        focusTrend = snapshot.daySlices.map { it.metrics.focusScore },
                        activePeakWindowText = snapshot.activePeakWindowText,
                        socialFrictionScore = snapshot.socialFrictionScore,
                        sleepSummary = latestSleepSummary,
                        moodSummary = latestMoodSummary,
                        onDeviceNarrative = snapshot.localDeck.onDeviceNarrative,
                        recentPatterns = snapshot.safePatterns
                    ),
                    maxOutputTokens = 260,
                    temperature = 0.55,
                    topP = 0.9
                ).text

                if (!overviewText.isNullOrBlank()) {
                    logInsightIfChanged(
                        repository = repository,
                        recentInsights = recentInsights,
                        type = "AI_OVERVIEW",
                        title = "Weekly Compass",
                        description = overviewText,
                        score = snapshot.todayMetrics.focusScore
                    )
                }
            }
        }
    }

    private suspend fun buildSnapshot(app: AuraApplication): AnalysisSnapshot {
        val repository = app.repository
        val usageRepository = UsageRepository(app)
        val behaviorEngine = BehaviorEngine()
        val intelligenceEngine = AuraIntelligenceEngine()
        val geminiClient = GeminiClient(BuildConfig.GEMINI_API_KEY)
        val now = System.currentTimeMillis()
        val dayStarts = buildDayStarts(now)
        val rangeStart = dayStarts.firstOrNull() ?: now

        val loggedSessionsAll = repository.getSessionsSince(rangeStart).sortedBy { it.startTime }
        val loopsAll = repository.getHabitLoopsSince(rangeStart)
        val interruptionsAll = repository.getInterruptionsSince(rangeStart)
        val moodCheckins = repository.getMoodCheckinsSince(rangeStart).mapNotNull(::parseMoodCheckin)
        val dailyUsageSnapshots = dayStarts.map { start ->
            usageRepository.getUsageSnapshot(start, start + DAY_MS)
        }

        val daySlices = dayStarts.mapIndexed { index, dayStart ->
            val usageSnapshot = dailyUsageSnapshots[index]
            val nextDay = dayStart + DAY_MS
            val loggedSessionsDay = loggedSessionsAll.filter { overlaps(it.startTime, it.endTime, dayStart, nextDay) }
            val sessionsDay = mergeUsageSessions(usageSnapshot.sessions, loggedSessionsDay)
            val loopsDay = loopsAll.filter { it.timestamp in dayStart until nextDay }
            val interruptionsDay = interruptionsAll.filter { it.timestamp in dayStart until nextDay }
            val metrics = if (sessionsDay.isEmpty() && loopsDay.isEmpty() && interruptionsDay.isEmpty()) {
                emptyMetrics(loopsDay, interruptionsDay)
            } else {
                behaviorEngine.analyze(sessionsDay, loopsDay, interruptionsDay)
            }
            AuraDaySlice(
                label = SimpleDateFormat("EEE", Locale.US).format(Date(dayStart)),
                metrics = metrics
            )
        }

        val todayUsageSnapshot = dailyUsageSnapshots.lastOrNull()
        val todayMetrics = daySlices.lastOrNull()?.metrics ?: emptyMetrics()
        val activePeakWindowText = buildPeakWindowText(todayUsageSnapshot?.sessions.orEmpty())
        val actualAppSwitches = todayUsageSnapshot?.appSwitches ?: todayMetrics.appSwitches
        val socialFrictionScore = (
            todayMetrics.microInterruptionCount * 15 +
                todayMetrics.notifications * 2 +
                actualAppSwitches * 2
            ).coerceIn(0, 100)

        val recentSessions = usageRepository.getUsageSnapshot(now - (3 * DAY_MS), now).sessions
            .map {
                AppSession(
                    appPackage = it.packageName,
                    startTime = it.startTime,
                    endTime = it.endTime,
                    totalScrolls = 0,
                    interactionCount = (it.durationMs / 60_000L).toInt().coerceAtLeast(1),
                    notificationCount = 0,
                    isLateNight = isLateNight(it.endTime)
                )
            }
        val recentHabitLoops = repository.getRecentHabitLoops(6)
        val sleepWindows = buildObservedSleepWindows(dayStarts, dailyUsageSnapshots)
        val latestSleepWindow = sleepWindows.lastOrNull { it.bedtimeHour != null && it.wakeHour != null }
        val sleepQuality = when {
            todayUsageSnapshot?.hasUsageAccess != true -> 0
            latestSleepWindow != null || todayMetrics.lateNightMinutes > 0 -> (100 - (todayMetrics.lateNightMinutes / 3)).coerceIn(0, 100)
            else -> 0
        }
        val localDeck = intelligenceEngine.buildDeck(
            daySlices = daySlices,
            todayMetrics = todayMetrics,
            recentSessions = recentSessions,
            recentHabitLoops = recentHabitLoops,
            activePeakWindowText = activePeakWindowText,
            sleepQuality = sleepQuality,
            socialFrictionScore = socialFrictionScore
        )
        val topPatterns = recentSessions
            .map { intelligenceEngine.humanizeAppName(it.appPackage) }
            .distinct()
            .take(5)
        val safePatterns = topPatterns.map(::redactPatternName).distinct()

        return AnalysisSnapshot(
            usageAccessGranted = todayUsageSnapshot?.hasUsageAccess == true,
            todayMetrics = todayMetrics,
            daySlices = daySlices,
            recentSessions = recentSessions,
            recentHabitLoops = recentHabitLoops,
            recentInterruptions = repository.getRecentInterruptions(8),
            moodCheckins = moodCheckins,
            localDeck = localDeck,
            activePeakWindowText = activePeakWindowText,
            sleepQuality = sleepQuality,
            socialFrictionScore = socialFrictionScore,
            observedSleepWindowText = latestSleepWindow?.let {
                formatDurationText((((it.wakeHour ?: 0f) - (it.bedtimeHour ?: 0f)) * 60f).roundToInt())
            }.orEmpty(),
            lastScreenTimeText = latestSleepWindow?.bedtimeHour?.let(::formatClock).orEmpty(),
            firstPickupText = latestSleepWindow?.wakeHour?.let(::formatClock).orEmpty(),
            hasObservedSleepWindow = latestSleepWindow != null,
            nightApps = recentSessions
                .filter { it.isLateNight }
                .map { intelligenceEngine.humanizeAppName(it.appPackage) }
                .distinct()
                .take(4),
            topPatterns = topPatterns,
            safePatterns = safePatterns,
            weekLabel = buildWeekLabel(dayStarts.first(), dayStarts.last()),
            geminiClient = geminiClient
        )
    }

    private suspend fun logInsightIfChanged(
        repository: com.aura.app.data.repo.AuraRepository,
        recentInsights: List<Insight>,
        type: String,
        title: String,
        description: String,
        score: Int
    ) {
        val latest = recentInsights.firstOrNull { it.type == type }
        if (latest?.description == description) {
            return
        }

        repository.logInsight(
            Insight(
                timestamp = System.currentTimeMillis(),
                type = type,
                score = score,
                title = title,
                description = description,
                severity = "INFO"
            )
        )
    }

    private fun isStale(
        insights: List<Insight>,
        type: String,
        now: Long,
        refreshWindowMs: Long
    ): Boolean {
        val latest = insights.firstOrNull { it.type == type } ?: return true
        return now - latest.timestamp >= refreshWindowMs
    }

    private fun buildSleepNarrative(snapshot: AnalysisSnapshot): String {
        return buildString {
            append("Observed overnight phone-use window: ")
            append(snapshot.observedSleepWindowText.ifBlank { "not available yet" })
            append(". Last screen time: ")
            append(snapshot.lastScreenTimeText.ifBlank { "unavailable" })
            append(". First pickup: ")
            append(snapshot.firstPickupText.ifBlank { "unavailable" })
            append(". Late-night screen use: ")
            append(formatDurationText(snapshot.todayMetrics.lateNightMinutes))
            append(". Late-night apps: ")
            append(snapshot.nightApps.joinToString())
            append(".")
        }
    }

    private fun buildMoodNarrative(snapshot: AnalysisSnapshot): String {
        return buildString {
            append("Recent mood check-ins: ")
            append(snapshot.moodCheckins.joinToString { it.label })
            append(". Social friction score: ")
            append(snapshot.socialFrictionScore)
            if (snapshot.recentHabitLoops.isNotEmpty()) {
                append(" Habit loops: ")
                append(
                    snapshot.recentHabitLoops.joinToString(separator = " | ") { loop ->
                        loop.sequencePackages.split("->")
                            .map { part -> part.trim() }
                            .filter { it.isNotBlank() }
                            .joinToString(" to ")
                    }
                )
                append(".")
            }
            if (snapshot.recentInterruptions.isNotEmpty()) {
                append(" Recent interruptions: ")
                append(snapshot.recentInterruptions.size)
                append(".")
            }
        }
    }

    private fun buildDayStarts(now: Long): List<Long> {
        return buildList {
            for (daysAgo in 6 downTo 0) {
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = now
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.DAY_OF_YEAR, -daysAgo)
                }
                add(calendar.timeInMillis)
            }
        }
    }

    private fun buildWeekLabel(firstDayStart: Long, lastDayStart: Long): String {
        val formatter = SimpleDateFormat("MMM d", Locale.US)
        return "${formatter.format(Date(firstDayStart))} - ${formatter.format(Date(lastDayStart))}"
    }

    private fun buildPeakWindowText(sessions: List<DeviceUsageSession>): String {
        if (sessions.isEmpty()) {
            return "Not enough focus history yet"
        }

        val hourBuckets = IntArray(24)
        sessions.forEach { session ->
            val hour = Calendar.getInstance().apply { timeInMillis = session.startTime }.get(Calendar.HOUR_OF_DAY)
            val durationMinutes = (session.durationMs / 60_000L).toInt().coerceAtLeast(0)
            hourBuckets[hour] += durationMinutes
        }

        val bestHour = hourBuckets.indices.maxByOrNull { hourBuckets[it] } ?: 9
        return "${formatHour(bestHour)}-${formatHour((bestHour + 2) % 24)}"
    }

    private fun formatHour(hour24: Int): String {
        return when {
            hour24 == 0 -> "12 AM"
            hour24 < 12 -> "$hour24 AM"
            hour24 == 12 -> "12 PM"
            else -> "${hour24 - 12} PM"
        }
    }

    private fun emptyMetrics(
        loops: List<HabitLoop> = emptyList(),
        interruptions: List<Interruption> = emptyList()
    ): BehaviorMetrics {
        return BehaviorMetrics(
            totalUsageMinutes = 0,
            appSwitches = 0,
            notifications = 0,
            doomscrollMinutes = 0,
            lateNightMinutes = 0,
            passiveScrollRatio = 0.0,
            reopenCount = 0,
            habitLoopCount = loops.size,
            microInterruptionCount = interruptions.size,
            focusScore = 0,
            addictionScore = 0,
            issues = emptyList()
        )
    }

    private fun buildObservedSleepWindows(
        dayStarts: List<Long>,
        dailyUsageSnapshots: List<DeviceUsageSnapshot>
    ): List<com.aura.app.ui.model.SleepConsistencyBar> {
        return dayStarts.mapIndexed { index, dayStart ->
            val sessions = dailyUsageSnapshots.getOrNull(index)?.sessions.orEmpty()
            com.aura.app.ui.model.SleepConsistencyBar(
                label = SimpleDateFormat("EEE", Locale.US).format(Date(dayStart)).take(3).uppercase(Locale.US),
                bedtimeHour = sessions
                    .filter {
                        val hour = Calendar.getInstance().apply { timeInMillis = it.endTime }.get(Calendar.HOUR_OF_DAY)
                        hour >= 20 || hour <= 3
                    }
                    .maxByOrNull { it.endTime }
                    ?.let { normalizeSleepHour(hourWithMinutes(it.endTime)) },
                wakeHour = sessions
                    .filter {
                        val hour = Calendar.getInstance().apply { timeInMillis = it.startTime }.get(Calendar.HOUR_OF_DAY)
                        hour in 5..11
                    }
                    .minByOrNull { it.startTime }
                    ?.let { normalizeSleepHour(hourWithMinutes(it.startTime)) },
                highlighted = index == dayStarts.lastIndex
            )
        }
    }

    private fun normalizeSleepHour(hour: Float): Float {
        return if (hour < 12f) hour + 24f else hour
    }

    private fun hourWithMinutes(timestamp: Long): Float {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        return calendar.get(Calendar.HOUR_OF_DAY) + (calendar.get(Calendar.MINUTE) / 60f)
    }

    private fun formatDurationText(totalMinutes: Int): String {
        val clamped = totalMinutes.coerceAtLeast(0)
        val hours = clamped / 60
        val minutes = clamped % 60
        return "${hours}h ${minutes.toString().padStart(2, '0')}m"
    }

    private fun formatClock(hour: Float): String {
        var normalized = hour
        while (normalized < 0f) normalized += 24f
        while (normalized >= 24f) normalized -= 24f
        val totalMinutes = (normalized * 60f).roundToInt()
        val hours24 = (totalMinutes / 60) % 24
        val minutes = totalMinutes % 60
        val suffix = if (hours24 >= 12) "PM" else "AM"
        val displayHour = when {
            hours24 == 0 -> 12
            hours24 > 12 -> hours24 - 12
            else -> hours24
        }
        return "$displayHour:${minutes.toString().padStart(2, '0')} $suffix"
    }

    private fun parseMoodCheckin(event: UserEvent): MoodCheckIn? {
        val label = runCatching {
            JSONObject(event.metadataJson.orEmpty()).optString("mood")
        }.getOrNull()?.trim().orEmpty()
        if (label.isBlank()) return null
        return MoodCheckIn(label = label, timestamp = event.timestamp)
    }

    private fun redactPatternName(appName: String): String {
        val lower = appName.lowercase(Locale.US)
        return when {
            lower.contains("instagram") ||
                lower.contains("tiktok") ||
                lower.contains("youtube") ||
                lower.contains("facebook") ||
                lower.contains("reddit") ||
                lower == "x" -> "social app"

            lower.contains("chrome") || lower.contains("browser") -> "browser"
            lower.contains("whatsapp") || lower.contains("telegram") -> "messaging app"
            lower.contains("spotify") -> "media app"
            else -> "general app"
        }
    }

    private fun mergeUsageSessions(
        actualSessions: List<DeviceUsageSession>,
        loggedSessions: List<AppSession>
    ): List<AppSession> {
        if (actualSessions.isEmpty()) {
            return loggedSessions
        }

        return actualSessions.map { actual ->
            val overlappingLogged = loggedSessions.filter { logged ->
                logged.appPackage == actual.packageName &&
                    overlaps(actual.startTime, actual.endTime, logged.startTime, logged.endTime)
            }

            AppSession(
                appPackage = actual.packageName,
                startTime = actual.startTime,
                endTime = actual.endTime,
                totalScrolls = overlappingLogged.sumOf { it.totalScrolls },
                interactionCount = maxOf(
                    (actual.durationMs / 60_000L).toInt().coerceAtLeast(1),
                    overlappingLogged.sumOf { it.interactionCount }
                ),
                notificationCount = overlappingLogged.sumOf { it.notificationCount },
                isLateNight = isLateNight(actual.endTime)
            )
        }
    }

    private fun overlaps(startA: Long, endA: Long, startB: Long, endB: Long): Boolean {
        return startA < endB && startB < endA
    }

    private fun isLateNight(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour >= 23 || hour <= 5
    }

    private data class AnalysisSnapshot(
        val usageAccessGranted: Boolean,
        val todayMetrics: BehaviorMetrics,
        val daySlices: List<AuraDaySlice>,
        val recentSessions: List<AppSession>,
        val recentHabitLoops: List<HabitLoop>,
        val recentInterruptions: List<Interruption>,
        val moodCheckins: List<MoodCheckIn>,
        val localDeck: AuraLocalDeck,
        val activePeakWindowText: String,
        val sleepQuality: Int,
        val socialFrictionScore: Int,
        val observedSleepWindowText: String,
        val lastScreenTimeText: String,
        val firstPickupText: String,
        val hasObservedSleepWindow: Boolean,
        val nightApps: List<String>,
        val topPatterns: List<String>,
        val safePatterns: List<String>,
        val weekLabel: String,
        val geminiClient: GeminiClient
    )

    private data class MoodCheckIn(
        val label: String,
        val timestamp: Long
    )
}
