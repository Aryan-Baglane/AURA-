package com.aura.app.services

import android.annotation.SuppressLint
import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.aura.app.MainActivity
import com.aura.app.engine.AuraIntelligenceEngine
import com.aura.app.engine.BackgroundInsightCoordinator
import com.aura.app.engine.BehaviorMonitor
import com.aura.app.runanywhere.AiAdvisor
import com.aura.app.ui.OverlayManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.*

class AuraForegroundService : Service() {

    companion object {
        private const val CHANNEL_ID = "aura_channel"
        private const val NOTIFICATION_ID = 2026
    }

    private lateinit var monitor: BehaviorMonitor
    private lateinit var overlay: OverlayManager
    private val intelligenceEngine = AuraIntelligenceEngine()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @SuppressLint("ForegroundServiceType")
    override fun onCreate() {
        super.onCreate()

        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        // 🔥 Initialize systems
        monitor = BehaviorMonitor(this)
        overlay = OverlayManager(this)
        BackgroundInsightCoordinator.start(application as com.aura.app.AuraApplication, serviceScope)

        // 🚀 Start real-time monitoring
        monitor.startMonitoring { type, metrics ->
            serviceScope.launch {
                val advice = runCatching {
                    AiAdvisor.getAdvice(type = type, metrics = metrics)
                }.getOrElse {
                    intelligenceEngine.buildRealtimeNudge(type, metrics)
                }

                val message = when (type) {
                    "doomscrolling" -> "Scrolling pattern detected\n$advice"
                    "overload" -> "Too many app switches\n$advice"
                    else -> advice
                }

                val progressSeed = when (type) {
                    "doomscrolling" -> metrics.doomscrollMinutes
                    "overload" -> metrics.appSwitches
                    else -> metrics.totalUsageMinutes
                }

                overlay.showContextWarning("Aura Focus", progressSeed, message)
            }
        }
    }



    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    // 🔧 Notification channel
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AURA",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // 🔧 Foreground notification
    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("AURA Running")
            .setContentText("Monitoring behavior in real-time")
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}
