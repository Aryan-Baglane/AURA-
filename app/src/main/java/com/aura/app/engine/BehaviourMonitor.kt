package com.aura.app.engine


import android.content.Context
import kotlinx.coroutines.*
import com.aura.app.data.db.AppDatabase

class BehaviorMonitor(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).dao()
    private val engine = BehaviorEngine()

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    fun startMonitoring(
        onTrigger: suspend (String, BehaviorMetrics) -> Unit
    ) {
        scope.launch {
            while (true) {
                val sessions = dao.getRecentSessions(50)
                val loops = dao.getRecentHabitLoops(20)
                val interruptions = dao.getRecentInterruptions(20)
                val metrics = engine.analyze(sessions, loops, interruptions)

                if (metrics.doomscrollMinutes >= 20) {
                    onTrigger("doomscrolling", metrics)
                }

                if (metrics.appSwitches >= 15) {
                    onTrigger("overload", metrics)
                }

                delay(5000)
            }
        }
    }
}