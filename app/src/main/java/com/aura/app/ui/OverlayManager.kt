package com.aura.app.ui

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.delay

class OverlayManager(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var composeView: ComposeView? = null
    private val lifecycleOwner = CustomLifecycleOwner()

    private var currentMessage by mutableStateOf("")
    private var currentProgress by mutableStateOf(0f)
    private var currentAppName by mutableStateOf("")
    private var isIntentInterruption by mutableStateOf(false)
    private var isExpanded by mutableStateOf(false)

    fun showContextWarning(appName: String, elapsedMinutes: Int, message: String) {
        currentAppName = appName
        currentMessage = message
        currentProgress = (elapsedMinutes / 30f).coerceIn(0f, 1f) // assuming 30 min is max
        isIntentInterruption = false
        isExpanded = true
        showInternal()
    }

    fun showIntentInterruption(appName: String, count: Int) {
        currentAppName = appName
        currentMessage = "You opened $appName $count times in 10 mins. Still continue?"
        currentProgress = 1f
        isIntentInterruption = true
        isExpanded = true
        showInternal()
    }
    
    fun showBubble() {
        if (composeView != null && !isExpanded) return
        isExpanded = false
        showInternal()
    }

    private fun showInternal() {
        if (composeView != null) return

        composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            
            setContent {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    OverlayContent()
                }
            }
        }

        lifecycleOwner.start()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 100
        }

        wm.addView(composeView, params)
    }

    @Composable
    private fun OverlayContent() {
        Box(modifier = Modifier.padding(16.dp)) {
            AnimatedContent(
                targetState = isExpanded,
                transitionSpec = {
                    fadeIn() + scaleIn() togetherWith fadeOut() + scaleOut()
                },
                label = "OverlayTransition"
            ) { expanded ->
                if (expanded) {
                    ExpandedCard()
                } else {
                    BubbleIcon()
                }
            }
        }
    }

    @Composable
    private fun BubbleIcon() {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF673AB7))
                .clickable { isExpanded = true }
        ) {
            Text("🤖", fontSize = 28.sp)
        }
    }

    @Composable
    private fun ExpandedCard() {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier.width(320.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🤖 AURA", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Spacer(modifier = Modifier.weight(1f))
                    if (!isIntentInterruption) {
                        Text(currentAppName, color = Color.Gray, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                
                Text(currentMessage, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                
                if (!isIntentInterruption) {
                    Spacer(Modifier.height(16.dp))
                    Text("Scrolling", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { currentProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF673AB7),
                        trackColor = Color.DarkGray
                    )
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { remove() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ignore", color = Color.White)
                    }
                    Button(
                        onClick = {
                            remove()
                            // To actually lock screen, we'd need DeviceAdmin. Just launch Dashboard as "Take Break" for now
                            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            intent?.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isIntentInterruption) "Focus Mode" else "Take Break", color = Color.White)
                    }
                }
            }
        }
    }

    fun remove() {
        composeView?.let { 
            wm.removeView(it)
            lifecycleOwner.stop()
        }
        composeView = null
        isExpanded = false
    }

    // Required Lifecycle boilerplate for Compose in WindowManager
    private class CustomLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateRegistryController = SavedStateRegistryController.create(this)
        private val store = ViewModelStore()

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
        override val viewModelStore: ViewModelStore get() = store

        fun start() {
            savedStateRegistryController.performRestore(Bundle())
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun stop() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            store.clear()
        }
    }
}