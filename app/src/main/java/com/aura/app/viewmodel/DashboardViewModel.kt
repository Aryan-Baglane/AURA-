package com.aura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aura.app.AuraApplication
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Insight
import com.aura.app.data.model.Interruption
import com.aura.app.data.model.UserEvent
import com.aura.app.engine.AppUsageBreakdown
import com.aura.app.engine.AuraDaySlice
import com.aura.app.engine.AuraIntelligenceEngine
import com.aura.app.engine.AuraLocalDeck
import com.aura.app.engine.BackgroundInsightCoordinator
import com.aura.app.engine.BehaviorEngine
import com.aura.app.engine.BehaviorMetrics
import com.aura.app.engine.DailyActivitySignal
import com.aura.app.engine.HabitAlertSignal
import com.aura.app.engine.UsageRepository
import com.aura.app.ui.model.MoodCorrelationPoint
import com.aura.app.ui.model.RoutineStepUi
import com.aura.app.ui.model.SleepConsistencyBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class DashboardState(
    val usageAccessGranted: Boolean = false,
    val focusScore: Int = 0,
    val addictionScore: Int = 0,
    val totalUsageMinutes: Int = 0,
    val appSwitches: Int = 0,
    val focusSessionDepthMinutes: Int = 0,
    val habitLoopCount: Int = 0,
    val microInterruptionCount: Int = 0,
    val issues: List<String> = emptyList(),
    val appBreakdown: List<AppUsageBreakdown> = emptyList(),
    val insights: List<Insight> = emptyList(),
    val greeting: String = "Good morning, Aura",
    val focusTrend: List<Int> = emptyList(),
    val weekLabel: String = "",
    val activePeakWindowText: String = "",
    val sleepQuality: Int = 0,
    val socialFrictionScore: Int = 0,
    val recentHabitLoops: List<HabitLoop> = emptyList(),
    val issueRecommendations: List<Insight> = emptyList(),
    val intelligenceReportText: String = "",
    val isGeneratingInsights: Boolean = false,
    val activitySignals: List<DailyActivitySignal> = emptyList(),
    val flowStateStatus: String = "CALIBRATING",
    val flowStateDescription: String = "Using recent behavior to establish your natural rhythm.",
    val flowStateCoachTip: String = "Protect one intentional focus window to help the model learn.",
    val habitAlerts: List<HabitAlertSignal> = emptyList(),
    val circadianSummary: String = "Night-time patterns will appear after a little more device use.",
    val sleepDebtText: String = "Unavailable",
    val observedSleepWindowText: String = "Not enough overnight data yet",
    val lastScreenTimeText: String = "Unavailable",
    val firstPickupText: String = "Unavailable",
    val lateNightUsageText: String = "0h 00m",
    val nightSessionCount: Int = 0,
    val hasSleepWindowData: Boolean = false,
    val cognitiveLoadAcknowledged: Boolean = false,
    val sleepSummaryTitle: String = "Late-Night Digital Friction",
    val sleepSummaryText: String = "Use the phone across a few nights to unlock actual sleep-behavior insights.",
    val sleepConsistency: List<SleepConsistencyBar> = emptyList(),
    val windDownRoutine: List<RoutineStepUi> = emptyList(),
    val socialFrictionLabel: String = "Unavailable",
    val focusReadiness: Int = 0,
    val currentMoodLabel: String = "",
    val moodSummaryTitle: String = "Emotional Triggers",
    val moodSummaryText: String = "Add a real mood check-in to start correlating feelings with screen-time patterns.",
    val moodCorrelationPoints: List<MoodCorrelationPoint> = emptyList(),
    val hasMoodCheckins: Boolean = false,
    val mindfulnessPrompt: String = "Log how you feel to build actual mood-vs-screen-time patterns.",
    val reflectionText: String = "Overall analysis appears after enough real device activity is synced.",
    val aiStatusMessage: String = ""
)

class DashboardViewModel(private val app: AuraApplication) : ViewModel() {
    private val repository = app.repository
    private val behaviorEngine = BehaviorEngine()
    private val intelligenceEngine = AuraIntelligenceEngine()
    private val usageRepository = UsageRepository(app)

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val greeting = buildGreeting(now)
            val dayStarts = buildDayStarts(now)
            val rangeStart = dayStarts.firstOrNull() ?: now

            val loggedSessionsAll = repository.getSessionsSince(rangeStart).sortedBy { it.startTime }
            val loopsAll = repository.getHabitLoopsSince(rangeStart)
            val interruptionsAll = repository.getInterruptionsSince(rangeStart)
            val moodCheckins = repository.getMoodCheckinsSince(rangeStart)
                .mapNotNull(::parseMoodCheckin)
            val cognitiveLoadAcknowledged = repository.getEventsByTypeSince("COGNITIVE_LOAD_ACK", dayStarts.last()).isNotEmpty()
            val routineStates = buildRoutineStates(
                repository.getRecentEventsByType("ROUTINE_TOGGLE", limit = 24)
            )
            val dailyUsageSnapshots = dayStarts.map { dayStart ->
                usageRepository.getUsageSnapshot(dayStart, dayStart + DAY_MS)
            }

            val dailySlices = dayStarts.mapIndexed { index, dayStart ->
                val nextDay = dayStart + DAY_MS
                val usageSnapshot = dailyUsageSnapshots[index]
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
            val todayMetrics = dailySlices.lastOrNull()?.metrics ?: emptyMetrics()
            val actualTotalUsageMinutes = todayUsageSnapshot?.totalUsageMinutes ?: todayMetrics.totalUsageMinutes
            val actualAppSwitches = todayUsageSnapshot?.appSwitches ?: todayMetrics.appSwitches
            val focusTrend = dailySlices.map { it.metrics.focusScore }
            val activePeakWindowText = buildPeakWindowText(todayUsageSnapshot?.sessions.orEmpty())
            val socialFrictionScore = (
                todayMetrics.microInterruptionCount * 15 +
                    todayMetrics.notifications * 2 +
                    actualAppSwitches * 2
                ).coerceIn(0, 100)

            val recentHabitLoops = repository.getRecentHabitLoops(6)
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
            val issueRecommendations = behaviorEngine.buildInsights(todayMetrics)
                .filter { it.type == "ISSUE" }
                .take(3)
            val weekLabel = buildWeekLabel(dayStarts.first(), dayStarts.last())
            val boostPercent = computeFocusBoostPercent(focusTrend)
            val sleepConsistency = buildSleepConsistency(dayStarts, dailyUsageSnapshots)
            val latestSleepWindow = sleepConsistency.lastOrNull { it.bedtimeHour != null && it.wakeHour != null }
            val sleepQuality = when {
                todayUsageSnapshot?.hasUsageAccess != true -> 0
                latestSleepWindow != null || todayMetrics.lateNightMinutes > 0 -> (100 - (todayMetrics.lateNightMinutes / 3)).coerceIn(0, 100)
                else -> 0
            }
            val localDeck = intelligenceEngine.buildDeck(
                daySlices = dailySlices,
                todayMetrics = todayMetrics,
                recentSessions = recentSessions,
                recentHabitLoops = recentHabitLoops,
                activePeakWindowText = activePeakWindowText,
                sleepQuality = sleepQuality,
                socialFrictionScore = socialFrictionScore
            )
            val observedSleepWindowText = latestSleepWindow?.let {
                formatDurationText((((it.wakeHour ?: 0f) - (it.bedtimeHour ?: 0f)) * 60f).roundToInt())
            } ?: "No overnight window yet"
            val lastScreenTimeText = latestSleepWindow?.bedtimeHour?.let(::formatClock) ?: "Unavailable"
            val firstPickupText = latestSleepWindow?.wakeHour?.let(::formatClock) ?: "Unavailable"
            val lateNightUsageText = formatDurationText(todayMetrics.lateNightMinutes)
            val nightSessionCount = todayUsageSnapshot?.sessions.orEmpty().count {
                isLateNight(it.startTime) || isLateNight(it.endTime)
            }
            val hasSleepWindowData = latestSleepWindow != null
            val focusReadiness = localDeck.focusReadiness
            val windDownRoutine = buildWindDownRoutine(
                latestSleepWindow = latestSleepWindow,
                lateNightMinutes = todayMetrics.lateNightMinutes,
                routineStates = routineStates
            )
            val currentMoodLabel = moodCheckins.lastOrNull()?.label.orEmpty()
            val moodCorrelationPoints = buildMoodCorrelationPoints(moodCheckins)
            val mindfulnessPrompt = buildMindfulnessPrompt(currentMoodLabel, localDeck, moodCheckins.isNotEmpty())

            val appBreakdown = todayUsageSnapshot?.appBreakdown.orEmpty()
            val recentInsights = repository.getRecentInsights(50)
            val latestOverviewInsight = recentInsights.firstOrNull { it.type == "AI_OVERVIEW" }?.description.orEmpty()
            val latestSleepInsight = recentInsights.firstOrNull { it.type == "SLEEP_AI" }?.description.orEmpty()
            val latestMoodInsight = recentInsights.firstOrNull { it.type == "MOOD_AI" }?.description.orEmpty()
            val reflectionText = latestOverviewInsight.ifBlank {
                if (todayUsageSnapshot?.hasUsageAccess == true) {
                    "Gemini overview will appear after enough real device activity is synced."
                } else {
                    "Grant Usage Access to unlock overall analysis from real device data."
                }
            }
            val sleepSummaryText = latestSleepInsight.ifBlank {
                if (hasSleepWindowData) {
                    "On-device sleep analysis is preparing from your actual overnight phone behavior."
                } else {
                    "Use the phone across a few nights to unlock actual sleep-behavior insights."
                }
            }
            val moodSummaryText = latestMoodInsight.ifBlank {
                if (moodCheckins.isNotEmpty()) {
                    "On-device mood analysis is preparing from your real mood check-ins."
                } else {
                    "Add a real mood check-in to start correlating feelings with screen-time patterns."
                }
            }
            val aiStatusMessage = when {
                todayUsageSnapshot?.hasUsageAccess == false ->
                    "Grant Usage Access in Settings to fetch Android wellbeing data."
                latestOverviewInsight.isNotBlank() && latestSleepInsight.isNotBlank() && latestMoodInsight.isNotBlank() ->
                    "Background insights synced."
                latestOverviewInsight.isNotBlank() ->
                    "Overall Gemini analysis available."
                latestSleepInsight.isNotBlank() || latestMoodInsight.isNotBlank() ->
                    "On-device insights available."
                else ->
                    "Waiting for enough real data to generate background analysis."
            }

            _state.value = DashboardState(
                usageAccessGranted = todayUsageSnapshot?.hasUsageAccess == true,
                focusScore = todayMetrics.focusScore,
                addictionScore = todayMetrics.addictionScore,
                totalUsageMinutes = actualTotalUsageMinutes,
                appSwitches = actualAppSwitches,
                focusSessionDepthMinutes = todayUsageSnapshot?.sessionDepthMinutes ?: 0,
                habitLoopCount = todayMetrics.habitLoopCount,
                microInterruptionCount = todayMetrics.microInterruptionCount,
                issues = todayMetrics.issues,
                appBreakdown = appBreakdown,
                insights = recentInsights,
                greeting = greeting,
                focusTrend = focusTrend,
                weekLabel = weekLabel,
                activePeakWindowText = activePeakWindowText,
                sleepQuality = sleepQuality,
                socialFrictionScore = socialFrictionScore,
                recentHabitLoops = recentHabitLoops,
                issueRecommendations = issueRecommendations,
                intelligenceReportText = "Week of $weekLabel. Focus trend ${boostPercent.lowercase(Locale.US)} compared with the start of the week.",
                activitySignals = localDeck.activitySignals,
                flowStateStatus = localDeck.flowStateStatus,
                flowStateDescription = localDeck.flowStateDescription,
                flowStateCoachTip = localDeck.flowStateCoachTip,
                habitAlerts = localDeck.habitAlerts,
                circadianSummary = localDeck.circadianSummary,
                sleepDebtText = localDeck.sleepDebtText,
                observedSleepWindowText = observedSleepWindowText,
                lastScreenTimeText = lastScreenTimeText,
                firstPickupText = firstPickupText,
                lateNightUsageText = lateNightUsageText,
                nightSessionCount = nightSessionCount,
                hasSleepWindowData = hasSleepWindowData,
                cognitiveLoadAcknowledged = cognitiveLoadAcknowledged,
                sleepSummaryTitle = "Late-Night Digital Friction",
                sleepSummaryText = sleepSummaryText,
                sleepConsistency = sleepConsistency,
                windDownRoutine = windDownRoutine,
                socialFrictionLabel = localDeck.socialFrictionLabel,
                focusReadiness = focusReadiness,
                currentMoodLabel = currentMoodLabel,
                moodSummaryTitle = "Emotional Triggers",
                moodSummaryText = moodSummaryText,
                moodCorrelationPoints = moodCorrelationPoints,
                hasMoodCheckins = moodCheckins.isNotEmpty(),
                mindfulnessPrompt = mindfulnessPrompt,
                reflectionText = reflectionText,
                aiStatusMessage = aiStatusMessage
            )

            viewModelScope.launch(Dispatchers.IO) {
                BackgroundInsightCoordinator.refreshIfNeeded(app)
            }
        }
    }

    fun generateDeepInsights() {
        if (_state.value.isGeneratingInsights) {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _state.value = _state.value.copy(
                isGeneratingInsights = true,
                aiStatusMessage = "Refreshing background insights..."
            )
            BackgroundInsightCoordinator.forceRefresh(app)
            refresh()
            _state.value = _state.value.copy(
                isGeneratingInsights = false,
                aiStatusMessage = "Background insights refreshed."
            )
        }
    }

    private fun buildGreeting(now: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = now }
        return when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning, Aura"
            in 12..16 -> "Good afternoon, Aura"
            in 17..21 -> "Good evening, Aura"
            else -> "Welcome back, Aura"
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

    private fun buildPeakWindowText(sessions: List<com.aura.app.engine.DeviceUsageSession>): String {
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

    private fun buildWeekLabel(firstDayStart: Long, lastDayStart: Long): String {
        val formatter = SimpleDateFormat("MMM d", Locale.US)
        return "${formatter.format(Date(firstDayStart))} - ${formatter.format(Date(lastDayStart))}"
    }

    private fun computeFocusBoostPercent(focusTrend: List<Int>): String {
        if (focusTrend.size < 2) {
            return "+0%"
        }

        val first = focusTrend.first().coerceAtLeast(1)
        val last = focusTrend.last()
        val percent = (((last - first).toDouble() / first.toDouble()) * 100.0).roundToInt()
        return if (percent >= 0) "+$percent%" else "$percent%"
    }

    private fun formatHour(hour24: Int): String {
        return when {
            hour24 == 0 -> "12 AM"
            hour24 < 12 -> "$hour24 AM"
            hour24 == 12 -> "12 PM"
            else -> "${hour24 - 12} PM"
        }
    }

    private fun isLateNight(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour >= 23 || hour <= 5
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

    private fun buildSleepConsistency(
        dayStarts: List<Long>,
        dailyUsageSnapshots: List<com.aura.app.engine.DeviceUsageSnapshot>
    ): List<SleepConsistencyBar> {
        return dayStarts.mapIndexed { index, dayStart ->
            val label = SimpleDateFormat("EEE", Locale.US).format(Date(dayStart)).take(3).uppercase(Locale.US)
            val sessions = dailyUsageSnapshots.getOrNull(index)?.sessions.orEmpty()
            val bedtimeHour = estimateBedtimeHour(sessions, dayStart)
            val wakeHour = estimateWakeHour(sessions, dayStart)
            SleepConsistencyBar(
                label = label,
                bedtimeHour = bedtimeHour,
                wakeHour = wakeHour,
                highlighted = index == dayStarts.lastIndex
            )
        }
    }

    private fun estimateBedtimeHour(
        sessions: List<com.aura.app.engine.DeviceUsageSession>,
        dayStart: Long
    ): Float? {
        val lateSession = sessions
            .filter {
                val hour = hourOfDay(it.endTime)
                hour >= 20 || hour <= 3
            }
            .maxByOrNull { it.endTime }

        return lateSession?.let { normalizeSleepHour(hourWithMinutes(it.endTime)) }
    }

    private fun estimateWakeHour(
        sessions: List<com.aura.app.engine.DeviceUsageSession>,
        dayStart: Long
    ): Float? {
        val wakeSession = sessions
            .filter {
                val hour = hourOfDay(it.startTime)
                hour in 5..11
            }
            .minByOrNull { it.startTime }

        return wakeSession?.let { normalizeSleepHour(hourWithMinutes(it.startTime)) }
    }

    private fun normalizeSleepHour(hour: Float): Float {
        return if (hour < 12f) hour + 24f else hour
    }

    private fun hourWithMinutes(timestamp: Long): Float {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minutes = calendar.get(Calendar.MINUTE)
        return hour + (minutes / 60f)
    }

    private fun hourOfDay(timestamp: Long): Int {
        return Calendar.getInstance().apply { timeInMillis = timestamp }.get(Calendar.HOUR_OF_DAY)
    }

    private fun formatDurationText(totalMinutes: Int): String {
        val clamped = totalMinutes.coerceAtLeast(0)
        val hours = clamped / 60
        val minutes = clamped % 60
        return "${hours}h ${minutes.toString().padStart(2, '0')}m"
    }

    private fun buildWindDownRoutine(
        latestSleepWindow: SleepConsistencyBar?,
        lateNightMinutes: Int,
        routineStates: Map<String, Boolean>
    ): List<RoutineStepUi> {
        val bedtime = latestSleepWindow?.bedtimeHour
        return listOf(
            RoutineStepUi(
                title = "Blue Light Filter",
                description = "Reduce bright-screen stimulation and protect melatonin buildup before bed.",
                timeLabel = bedtime?.let { formatClock(it - 0.5f) } ?: "Set a routine",
                metaLabel = if (lateNightMinutes >= 25) "High late-night use" else "Optional",
                kind = "filter",
                enabled = routineStates["filter"] ?: false
            ),
            RoutineStepUi(
                title = "5-Minute Meditation",
                description = "Use a short breathing reset once the last screen session of the night is over.",
                timeLabel = bedtime?.let { formatClock(it - 0.2f) } ?: "After final screen use",
                metaLabel = "Breathing reset",
                kind = "meditation",
                enabled = routineStates["meditation"] ?: false
            ),
            RoutineStepUi(
                title = "Room Temperature",
                description = "A slightly cooler room helps your brain treat bedtime like a real shutdown cue.",
                timeLabel = bedtime?.let(::formatClock) ?: "Before bed",
                metaLabel = "Manual check",
                kind = "temperature",
                enabled = routineStates["temperature"] ?: false
            )
        )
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

    private fun buildMoodCorrelationPoints(moodCheckins: List<MoodCheckIn>): List<MoodCorrelationPoint> {
        return moodCheckins.takeLast(8).mapNotNull { checkin ->
            val snapshot = usageRepository.getUsageSnapshot(
                checkin.timestamp - (2L * 60L * 60L * 1000L),
                checkin.timestamp
            )
            if (!snapshot.hasUsageAccess && snapshot.totalUsageMinutes == 0) {
                return@mapNotNull null
            }
            MoodCorrelationPoint(
                x = (snapshot.totalUsageMinutes / 240f).coerceIn(0.06f, 0.95f),
                y = moodToChartPosition(checkin.label),
                tone = checkin.label.lowercase(Locale.US)
            )
        }
    }

    private fun buildMindfulnessPrompt(
        currentMoodLabel: String,
        localDeck: AuraLocalDeck,
        hasMoodCheckins: Boolean
    ): String {
        if (!hasMoodCheckins) {
            return "Add a mood check-in after a real screen session to build actual mood patterns."
        }
        return when (currentMoodLabel) {
            "Focused" -> "Note what protected your attention today so you can reuse it tomorrow."
            "Tired" -> "Describe the moment your energy dipped and what your body probably needed instead."
            "Anxious" -> "Write down the trigger, the feeling it created, and one gentler next action."
            "Calm" -> "Capture what kept your day emotionally steady so Aura can tie it to real usage patterns."
            else -> localDeck.flowStateCoachTip
        }
    }

    fun recordMoodCheckIn(label: String) {
        val normalized = label.trim()
        if (normalized.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            repository.logEvent(
                UserEvent(
                    timestamp = System.currentTimeMillis(),
                    eventType = "MOOD_CHECKIN",
                    metadataJson = JSONObject().put("mood", normalized).toString()
                )
            )
            BackgroundInsightCoordinator.forceRefresh(app)
            refresh()
        }
    }

    fun acknowledgeCognitiveLoad() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.logEvent(
                UserEvent(
                    timestamp = System.currentTimeMillis(),
                    eventType = "COGNITIVE_LOAD_ACK",
                    metadataJson = JSONObject().put("focusScore", _state.value.focusScore).toString()
                )
            )
            refresh()
        }
    }

    fun toggleRoutineStep(kind: String) {
        if (kind.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            val currentEnabled = _state.value.windDownRoutine.firstOrNull { it.kind == kind }?.enabled ?: false
            repository.logEvent(
                UserEvent(
                    timestamp = System.currentTimeMillis(),
                    eventType = "ROUTINE_TOGGLE",
                    metadataJson = JSONObject()
                        .put("kind", kind)
                        .put("enabled", !currentEnabled)
                        .toString()
                )
            )
            refresh()
        }
    }

    private fun parseMoodCheckin(event: UserEvent): MoodCheckIn? {
        val label = runCatching {
            JSONObject(event.metadataJson.orEmpty()).optString("mood")
        }.getOrNull()?.trim().orEmpty()
        if (label.isBlank()) return null
        return MoodCheckIn(label = label, timestamp = event.timestamp)
    }

    private fun moodToChartPosition(label: String): Float {
        return when (label.lowercase(Locale.US)) {
            "focused" -> 0.82f
            "calm" -> 0.62f
            "tired" -> 0.42f
            "anxious" -> 0.28f
            else -> 0.5f
        }
    }

    private fun buildRoutineStates(events: List<UserEvent>): Map<String, Boolean> {
        return events
            .sortedByDescending { it.timestamp }
            .mapNotNull { event ->
                val json = runCatching { JSONObject(event.metadataJson.orEmpty()) }.getOrNull() ?: return@mapNotNull null
                val kind = json.optString("kind").trim()
                if (kind.isBlank()) return@mapNotNull null
                kind to json.optBoolean("enabled", false)
            }
            .distinctBy { it.first }
            .toMap()
    }

    private data class MoodCheckIn(
        val label: String,
        val timestamp: Long
    )

    private fun mergeUsageSessions(
        actualSessions: List<com.aura.app.engine.DeviceUsageSession>,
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

    companion object {
        private const val DAY_MS = 24L * 60L * 60L * 1000L
    }
}

class DashboardViewModelFactory(private val app: AuraApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DashboardViewModel(app) as T
    }
}
