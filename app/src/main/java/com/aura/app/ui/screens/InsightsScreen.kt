package com.aura.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aura.app.engine.DailyActivitySignal
import com.aura.app.engine.HabitAlertSignal
import com.aura.app.ui.model.presentInsightText
import com.aura.app.viewmodel.DashboardState

@Composable
fun InsightsScreen(
    state: DashboardState,
    onRefresh: () -> Unit,
    onGenerateInsights: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            ActivityOverviewCard(signals = state.activitySignals)
        }

        item {
            FlowStateCard(state = state)
        }

        item {
            HabitLoopAlertsSection(alerts = state.habitAlerts)
        }

        item {
            CircadianPulseCard(
                state = state,
                onGenerateInsights = onGenerateInsights,
                onRefresh = onRefresh
            )
        }

        item {
            ReflectionCard(text = state.reflectionText)
        }

        item {
            BotanicalPanel()
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ActivityOverviewCard(signals: List<DailyActivitySignal>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.82f),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            Text(
                text = "ACTIVITY OVERVIEW",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Deep Usage",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (signals.isEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Use the app across multiple days to build a real activity-overview chart.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(Modifier.height(18.dp))
                StackedUsageChart(signals = signals)
            }
        }
    }
}

@Composable
private fun StackedUsageChart(signals: List<DailyActivitySignal>) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            signals.forEach { signal ->
                ActivityColumn(signal = signal)
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            signals.forEach { signal ->
                Text(
                    text = signal.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendChip(label = "Productivity", color = Color(0xFFCDEFE3))
            LegendChip(label = "Neutral", color = Color(0xFFE5D8FF))
            LegendChip(label = "Distracting", color = Color(0xFFF4D3C8))
        }
    }
}

@Composable
private fun ActivityColumn(signal: DailyActivitySignal) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height(132.dp)
                .width(28.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF3EEE8)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Segment(heightFraction = signal.distracting / 100f, color = Color(0xFFF4D3C8))
                Spacer(Modifier.height(4.dp))
                Segment(heightFraction = signal.neutral / 100f, color = Color(0xFFE5D8FF))
                Spacer(Modifier.height(4.dp))
                Segment(heightFraction = signal.productive / 100f, color = Color(0xFFCDEFE3))
            }
        }
    }
}

@Composable
private fun Segment(heightFraction: Float, color: Color) {
    if (heightFraction <= 0f) {
        return
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((108.dp * heightFraction.coerceIn(0f, 0.72f)))
            .clip(RoundedCornerShape(12.dp))
            .background(color)
    )
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FlowStateCard(state: DashboardState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Flow State",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF141212)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3E8A5B))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = state.flowStateStatus,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF3E6650)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFE8E1ED)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = state.flowStateDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFF1EEEB)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFF7B5749),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "AI: ${state.flowStateCoachTip}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6C4B3F)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitLoopAlertsSection(alerts: List<HabitAlertSignal>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Habit Loop Alerts",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF221B18)
        )

        if (alerts.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.9f),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "No repeated loop pattern has been detected in recent device usage yet.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        alerts.forEach { alert ->
            HabitAlertRow(alert = alert)
        }
    }
}

@Composable
private fun HabitAlertRow(alert: HabitAlertSignal) {
    val accent = when (alert.kind) {
        "social" -> Color(0xFFFF4FA8)
        "scroll" -> Color(0xFF6AA2FF)
        "night" -> Color(0xFF8B7AC7)
        "switch" -> Color(0xFF7C93A8)
        else -> Color(0xFF76B69D)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alert.title.firstOrNull()?.uppercase() ?: "A",
                    color = accent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F1A19)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = alert.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
private fun CircadianPulseCard(
    state: DashboardState,
    onGenerateInsights: () -> Unit,
    onRefresh: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val detailInsight = presentInsightText(
        text = state.sleepSummaryText,
        fallbackHeadline = "Circadian details appear after the app collects enough late-night behavior data."
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(38.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF1ECFA),
                            Color(0xFFF2F2F8),
                            Color(0xFFEFF4F1)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 22.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.size(78.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = Color(0xFF6C5A88),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "Circadian Pulse",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF5C4E7F)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = state.circadianSummary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF60586D),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        expanded = !expanded
                        if (expanded && !state.isGeneratingInsights) {
                            onGenerateInsights()
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5B4C7C),
                        contentColor = Color.White
                    )
                ) {
                    Text(if (expanded) "Hide Details" else "Show Details")
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onGenerateInsights,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.7f),
                        contentColor = Color(0xFF4F4760)
                    )
                ) {
                    Text(if (state.isGeneratingInsights) "Refreshing..." else "Refresh AI")
                }

                if (state.aiStatusMessage.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = state.aiStatusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6E647A),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))

                InsightMetricCard(title = "OVERNIGHT WINDOW", value = state.observedSleepWindowText)
                Spacer(Modifier.height(10.dp))
                InsightMetricCard(title = "LAST SCREEN", value = state.lastScreenTimeText)
                Spacer(Modifier.height(10.dp))
                InsightMetricCard(title = "LATE-NIGHT USE", value = state.lateNightUsageText)

                if (expanded) {
                    Spacer(Modifier.height(16.dp))
                    InsightMetricCard(title = "TONIGHT'S SIGNAL", value = detailInsight.headline)
                    if (detailInsight.detail.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        InsightMetricCard(title = "BEST NEXT MOVE", value = detailInsight.detail)
                    }
                    Spacer(Modifier.height(10.dp))
                    InsightMetricCard(title = "FIRST PICKUP", value = state.firstPickupText)
                }
            }
        }
    }
}

@Composable
private fun InsightMetricCard(title: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.68f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF201A1B)
            )
        }
    }
}

@Composable
private fun ReflectionCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1C6B7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        color = Color(0xFF5F4035),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Aura Reflection",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "\"$text\"",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF62544C),
                fontStyle = FontStyle.Italic,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
            )
        }
    }
}

@Composable
private fun BotanicalPanel() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF11120F),
        shadowElevation = 10.dp
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f + 10f)
            val layers = listOf(
                Triple(116f, 46f, Color(0xFF2A7A36)),
                Triple(92f, 38f, Color(0xFF3D9541)),
                Triple(70f, 30f, Color(0xFF5EC058))
            )

            layers.forEachIndexed { layerIndex, (leafLength, leafWidth, leafColor) ->
                val count = 8 + layerIndex * 2
                repeat(count) { index ->
                    val angle = (360f / count) * index + layerIndex * 9f
                    rotate(degrees = angle, pivot = center) {
                        drawOval(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    leafColor.copy(alpha = 0.92f),
                                    Color(0xFF173F20)
                                ),
                                start = Offset(center.x, center.y - leafLength),
                                end = Offset(center.x, center.y + 20f)
                            ),
                            topLeft = Offset(center.x - (leafWidth / 2f), center.y - leafLength),
                            size = Size(leafWidth, leafLength)
                        )

                        drawOval(
                            color = Color(0x66B9F7A3),
                            topLeft = Offset(center.x - 3f, center.y - leafLength + 8f),
                            size = Size(6f, leafLength - 18f)
                        )
                    }
                }
            }

            drawCircle(
                color = Color(0xFF152915),
                radius = 18f,
                center = center
            )
            drawCircle(
                color = Color(0xFF7FD76E),
                radius = 5f,
                center = center
            )
        }
    }
}
