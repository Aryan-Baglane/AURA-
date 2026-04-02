package com.aura.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.app.ui.screens.DashboardScreen
import com.aura.app.ui.screens.InsightsScreen
import com.aura.app.ui.screens.MoodScreen
import com.aura.app.ui.screens.SettingsScreen
import com.aura.app.ui.screens.SleepScreen
import com.aura.app.viewmodel.DashboardState

private enum class Tab(
    val label: String,
    val icon: ImageVector
) {
    Focus("FOCUS", Icons.Rounded.CenterFocusStrong),
    Sleep("SLEEP", Icons.Rounded.DarkMode),
    Mood("MOOD", Icons.Rounded.Mood),
    Insights("INSIGHTS", Icons.Rounded.AutoGraph)
}

@Composable
fun AuraApp(
    modifier: Modifier = Modifier,
    state: DashboardState,
    onRefresh: () -> Unit,
    onGenerateInsights: () -> Unit,
    onRecordMoodCheckIn: (String) -> Unit,
    onAcknowledgeCognitiveLoad: () -> Unit,
    onToggleRoutineStep: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenAccessibility: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(Tab.Focus) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            if (!showSettings) {
                AuraBottomBar(
                    currentTab = tab,
                    onSelect = { tab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF8F0E9),
                            Color(0xFFF6F0E9),
                            Color(0xFFF3EEE8)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0x33FFFFFF),
                                Color.Transparent
                            ),
                            radius = 900f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                AuraHeader(
                    greeting = state.greeting,
                    showSettings = showSettings,
                    onToggleSettings = { showSettings = !showSettings }
                )
                Spacer(Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxSize()) {
                    if (showSettings) {
                        SettingsScreen(
                            onOpenUsageAccess = onOpenUsageAccess,
                            onOpenNotificationAccess = onOpenNotificationAccess,
                            onOpenAccessibility = onOpenAccessibility
                        )
                    } else {
                        when (tab) {
                            Tab.Focus -> DashboardScreen(
                                state = state,
                                onRefresh = onRefresh,
                                onGenerateInsights = onGenerateInsights,
                                onAcknowledgeCognitiveLoad = onAcknowledgeCognitiveLoad,
                                onOpenInsights = { tab = Tab.Insights }
                            )

                            Tab.Sleep -> SleepScreen(
                                state = state,
                                onToggleRoutineStep = onToggleRoutineStep
                            )
                            Tab.Mood -> MoodScreen(
                                state = state,
                                onOpenInsights = { tab = Tab.Insights },
                                onRefreshInsights = onGenerateInsights,
                                onMoodSelected = onRecordMoodCheckIn
                            )
                            Tab.Insights -> InsightsScreen(
                                state = state,
                                onRefresh = onRefresh,
                                onGenerateInsights = onGenerateInsights
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuraHeader(
    greeting: String,
    showSettings: Boolean,
    onToggleSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = Color(0xFF243744),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = Color(0xFFFFF5EE),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = greeting,
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF8B3F2D)
        )

        Spacer(Modifier.weight(1f))

        IconButton(onClick = onToggleSettings) {
            Icon(
                imageVector = if (showSettings) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Settings,
                contentDescription = if (showSettings) "Back" else "Settings",
                tint = if (showSettings) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFE36D2D)
            )
        }
    }
}

@Composable
private fun AuraBottomBar(
    currentTab: Tab,
    onSelect: (Tab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Tab.entries.forEach { tab ->
                AuraBottomBarItem(
                    tab = tab,
                    selected = tab == currentTab,
                    onClick = { onSelect(tab) }
                )
            }
        }
    }
}

@Composable
private fun AuraBottomBarItem(
    tab: Tab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) Color(0xFFFDE9D7) else Color.Transparent,
        label = "tabContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color(0xFFCA6E33) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.76f),
        label = "tabContent"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}
