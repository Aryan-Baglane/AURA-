package com.aura.app.engine

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process

data class AppUsageBreakdown(
    val appName: String,
    val packageName: String,
    val timeInForegroundMs: Long,
    val percentage: Float = 0f
)

data class DeviceUsageSession(
    val appName: String,
    val packageName: String,
    val startTime: Long,
    val endTime: Long,
    val durationMs: Long
)

data class DeviceUsageSnapshot(
    val hasUsageAccess: Boolean,
    val sessions: List<DeviceUsageSession>,
    val appBreakdown: List<AppUsageBreakdown>,
    val totalUsageMinutes: Int,
    val appSwitches: Int,
    val sessionDepthMinutes: Int
)

class UsageRepository(private val context: Context) {
    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val packageManager = context.packageManager

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getTodayUsageStats(): List<UsageStats> {
        val end = System.currentTimeMillis()
        val start = startOfDay(end)
        return getUsageStats(start, end)
    }

    fun getAppUsageBreakdown(): List<AppUsageBreakdown> {
        val end = System.currentTimeMillis()
        val start = startOfDay(end)
        return getUsageSnapshot(start, end).appBreakdown
    }

    fun getUsageSnapshot(startTime: Long, endTime: Long): DeviceUsageSnapshot {
        if (!hasUsageAccess()) {
            return DeviceUsageSnapshot(
                hasUsageAccess = false,
                sessions = emptyList(),
                appBreakdown = emptyList(),
                totalUsageMinutes = 0,
                appSwitches = 0,
                sessionDepthMinutes = 0
            )
        }

        val appBreakdown = buildAppUsageBreakdown(startTime, endTime)
        val sessions = buildSessionsFromEvents(startTime, endTime)
        val totalUsageMinutes = (appBreakdown.sumOf { it.timeInForegroundMs } / 60_000L).toInt()
        val appSwitches = (sessions.size - 1).coerceAtLeast(0)
        val sessionDepthMinutes = ((sessions.maxOfOrNull { it.durationMs } ?: 0L) / 60_000L).toInt()

        return DeviceUsageSnapshot(
            hasUsageAccess = true,
            sessions = sessions,
            appBreakdown = appBreakdown,
            totalUsageMinutes = totalUsageMinutes,
            appSwitches = appSwitches,
            sessionDepthMinutes = sessionDepthMinutes
        )
    }

    private fun getUsageStats(startTime: Long, endTime: Long): List<UsageStats> {
        return usageStatsManager.queryAndAggregateUsageStats(startTime, endTime)
            .orEmpty()
            .values
            .filter { stat ->
                stat.totalTimeInForeground > 0L && isTrackablePackage(stat.packageName)
            }
            .sortedByDescending { it.totalTimeInForeground }
    }

    private fun buildAppUsageBreakdown(startTime: Long, endTime: Long): List<AppUsageBreakdown> {
        val stats = getUsageStats(startTime, endTime)
        val totalTime = stats.sumOf { it.totalTimeInForeground }.coerceAtLeast(1L)

        return stats.map { stat ->
            AppUsageBreakdown(
                appName = getAppName(stat.packageName),
                packageName = stat.packageName,
                timeInForegroundMs = stat.totalTimeInForeground,
                percentage = stat.totalTimeInForeground.toFloat() / totalTime.toFloat()
            )
        }
    }

    private fun buildSessionsFromEvents(startTime: Long, endTime: Long): List<DeviceUsageSession> {
        val events = usageStatsManager.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        val sessions = mutableListOf<DeviceUsageSession>()

        var currentPackage: String? = null
        var currentStart = startTime

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            val packageName = event.packageName ?: continue
            if (!isTrackablePackage(packageName)) {
                continue
            }

            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND,
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (currentPackage != null && currentPackage != packageName && event.timeStamp > currentStart) {
                        sessions += createSession(currentPackage, currentStart, event.timeStamp)
                    }

                    if (currentPackage != packageName) {
                        currentPackage = packageName
                        currentStart = event.timeStamp
                    }
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND,
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    if (currentPackage == packageName && event.timeStamp > currentStart) {
                        sessions += createSession(packageName, currentStart, event.timeStamp)
                        currentPackage = null
                    }
                }
            }
        }

        if (currentPackage != null && endTime > currentStart) {
            sessions += createSession(currentPackage, currentStart, endTime)
        }

        return sessions
            .filter { it.durationMs >= 15_000L }
            .sortedBy { it.startTime }
    }

    private fun createSession(
        packageName: String,
        startTime: Long,
        endTime: Long
    ): DeviceUsageSession {
        return DeviceUsageSession(
            appName = getAppName(packageName),
            packageName = packageName,
            startTime = startTime,
            endTime = endTime,
            durationMs = (endTime - startTime).coerceAtLeast(0L)
        )
    }

    private fun isTrackablePackage(packageName: String): Boolean {
        if (packageName == context.packageName) {
            return false
        }

        if (
            packageName == "android" ||
            packageName == "com.android.systemui" ||
            packageName == "com.google.android.permissioncontroller"
        ) {
            return false
        }

        return try {
            packageManager.getLaunchIntentForPackage(packageName) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    private fun startOfDay(timeMillis: Long): Long {
        return java.util.Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
