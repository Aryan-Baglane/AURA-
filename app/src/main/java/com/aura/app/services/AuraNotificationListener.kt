package com.aura.app.services

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.aura.app.engine.LocalContextStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AuraNotificationListener : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val store by lazy { LocalContextStore.getInstance(this) }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        scope.launch {
            store.recordNotification(
                packageName = sbn.packageName,
                timestamp = System.currentTimeMillis(),
                title = sbn.notification.extras.getCharSequence("android.title")?.toString(),
                text = sbn.notification.extras.getCharSequence("android.text")?.toString()
            )
        }
    }
}
