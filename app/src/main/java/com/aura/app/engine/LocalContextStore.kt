package com.aura.app.engine

import android.content.Context
import com.aura.app.data.db.AppDatabase
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.UserEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.max
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Interruption

class LocalContextStore private constructor(context: Context) {
    private val dao = AppDatabase.getInstance(context).dao()

    private var lastPackage: String? = null
    private var sessionStart: Long = 0L
    private var scrollCount: Int = 0
    private var interactionCount: Int = 0
    private var notificationCount: Int = 0

    private var wasTyping: Boolean = false
    private val packageHistory = mutableListOf<Pair<String, Long>>()
    private val appLaunchHistory = mutableListOf<Pair<String, Long>>()


    companion object {
        @Volatile private var INSTANCE: LocalContextStore? = null
        fun getInstance(context: Context): LocalContextStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LocalContextStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun getCurrentSessionDuration(): Long {
        if (sessionStart <= 0L) return 0L
        return System.currentTimeMillis() - sessionStart
    }

    suspend fun recordAccessibilityEvent(
        packageName: String?,
        eventType: Int,
        timestamp: Long,
        text: String?
    ): Int {
        return withContext(Dispatchers.IO) {
            dao.insertEvent(
                UserEvent(
                    timestamp = timestamp,
                    eventType = "ACCESSIBILITY_$eventType",
                    appPackage = packageName,
                    metadataJson = JSONObject().put("text", text.orEmpty()).toString()
                )
            )

            if (sessionStart == 0L) sessionStart = timestamp

            if (packageName != null && packageName != lastPackage) {
                flushSession(timestamp)
                lastPackage = packageName
                sessionStart = timestamp
                appLaunchHistory.add(packageName to timestamp)
            }

            if (eventType == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SCROLLED) scrollCount++
            
            if (eventType == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
                interactionCount++
                wasTyping = true
            } else if (
                eventType == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED ||
                eventType == android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            ) {
                interactionCount++
            }
            
            var bounceCount = 0
            if (packageName != null && packageName == lastPackage) {
                val tenMinsAgo = timestamp - 10 * 60_000L
                appLaunchHistory.removeAll { it.second < tenMinsAgo }
                bounceCount = appLaunchHistory.count { it.first == packageName }
            }
            return@withContext bounceCount
        }
    }

    suspend fun recordNotification(
        packageName: String,
        timestamp: Long,
        title: String?,
        text: String?
    ) {
        withContext(Dispatchers.IO) {
            notificationCount++
            
            // Check for micro-interruption (if typing and notification comes)
            if (wasTyping && lastPackage != packageName) {
                dao.insertInterruption(
                    Interruption(
                        timestamp = timestamp,
                        interruptingPackage = packageName,
                        interruptedAppPackage = lastPackage ?: "unknown",
                        wasTyping = true
                    )
                )
            }
            
            dao.insertEvent(
                UserEvent(
                    timestamp = timestamp,
                    eventType = "NOTIFICATION",
                    appPackage = packageName,
                    metadataJson = JSONObject()
                        .put("title", title.orEmpty())
                        .put("text", text.orEmpty())
                        .toString()
                )
            )
        }
    }

    private suspend fun flushSession(endTime: Long) {
        val pkg = lastPackage ?: return
        if (sessionStart <= 0L) return

        val duration = max(0L, endTime - sessionStart)
        if (duration < 10_000L) {
            scrollCount = 0
            interactionCount = 0
            notificationCount = 0
            return
        }

        dao.insertSession(
            AppSession(
                appPackage = pkg,
                startTime = sessionStart,
                endTime = endTime,
                totalScrolls = scrollCount,
                interactionCount = interactionCount,
                notificationCount = notificationCount,
                isLateNight = isLateNight(endTime)
            )
        )

        // Track package history for Habit Loops
        packageHistory.add(pkg to sessionStart)
        if (packageHistory.size > 5) packageHistory.removeAt(0)
        
        checkHabitLoop(endTime)

        scrollCount = 0
        interactionCount = 0
        notificationCount = 0
        wasTyping = false
    }

    private suspend fun checkHabitLoop(currentTime: Long) {
        if (packageHistory.size >= 3) {
            val p1 = packageHistory[packageHistory.size - 3]
            val p2 = packageHistory[packageHistory.size - 2]
            val p3 = packageHistory[packageHistory.size - 1]
            
            // A -> B -> A pattern within 2 minutes
            if (p1.first == p3.first && p1.first != p2.first) {
                val loopDuration = currentTime - p1.second
                if (loopDuration < 120_000L) { // 2 mins
                    dao.insertHabitLoop(
                        HabitLoop(
                            sequencePackages = "${p1.first} -> ${p2.first} -> ${p3.first}",
                            timestamp = currentTime,
                            loopDurationMs = loopDuration,
                            triggerType = if (notificationCount > 0) "NOTIFICATION" else "MANUAL"
                        )
                    )
                }
            }
        }
    }

    private fun isLateNight(timestamp: Long): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour >= 23 || hour <= 5
    }
}
