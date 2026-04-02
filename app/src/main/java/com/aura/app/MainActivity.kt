package com.aura.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aura.app.services.AuraForegroundService
import com.aura.app.ui.AuraApp
import com.aura.app.ui.theme.AuraTheme
import com.aura.app.viewmodel.DashboardViewModel
import com.aura.app.viewmodel.DashboardViewModelFactory

class MainActivity : ComponentActivity() {
    private val vm: DashboardViewModel by viewModels {
        DashboardViewModelFactory(application as AuraApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val serviceIntent = Intent(this, AuraForegroundService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        setContent {
            AuraTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                AuraApp(
                    modifier = Modifier,
                    state = state,
                    onRefresh = vm::refresh,
                    onGenerateInsights = vm::generateDeepInsights,
                    onRecordMoodCheckIn = vm::recordMoodCheckIn,
                    onAcknowledgeCognitiveLoad = vm::acknowledgeCognitiveLoad,
                    onToggleRoutineStep = vm::toggleRoutineStep,
                    onOpenUsageAccess = { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                    onOpenNotificationAccess = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    onOpenAccessibility = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refresh()
    }
}
