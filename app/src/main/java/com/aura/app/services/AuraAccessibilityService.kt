package com.aura.app.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.aura.app.engine.LocalContextStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AuraAccessibilityService : AccessibilityService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val store by lazy { LocalContextStore.getInstance(this) }
    private val overlayManager by lazy { com.aura.app.ui.OverlayManager(this) }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        
        scope.launch {
            val count = store.recordAccessibilityEvent(
                packageName = pkg,
                eventType = event.eventType,
                timestamp = System.currentTimeMillis(),
                text = event.text.joinToString(" ")
            )
            
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                if (count >= 5) {
                    val appName = getAppName(pkg)
                    overlayManager.showIntentInterruption(appName, count)
                } else {
                    val durationMs = store.getCurrentSessionDuration()
                    val minutes = (durationMs / 60000).toInt()
                    if (minutes >= 20 && minutes % 5 == 0) { // Notify every 5 mins after 20
                        val appName = getAppName(pkg)
                        overlayManager.showContextWarning(appName, minutes, "You've been using $appName for $minutes mins. Try switching to something productive.")
                    }
                }
            }
        }
    }
    
    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName.split(".").last().replaceFirstChar { it.uppercase() }
        }
    }

    override fun onInterrupt() = Unit
}
