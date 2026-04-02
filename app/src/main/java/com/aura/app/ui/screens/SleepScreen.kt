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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.app.ui.model.presentInsightText
import com.aura.app.ui.model.RoutineStepUi
import com.aura.app.ui.model.SleepConsistencyBar
import com.aura.app.viewmodel.DashboardState

@Composable
fun SleepScreen(
    state: DashboardState,
    onToggleRoutineStep: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SleepScoreCard(state = state)
        }

        item {
            SleepMetricGrid(state = state)
        }

        item {
            SleepConsistencyCard(consistency = state.sleepConsistency)
        }

        item {
            SleepInsightCard(state = state)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Wind-down Protocol",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF181514)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Observed timing",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF7C4338)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.windDownRoutine.forEach { step ->
                    RoutineStepCard(
                        step = step,
                        onToggle = { onToggleRoutineStep(step.kind) }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SleepScoreCard(state: DashboardState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(238.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    drawArc(
                        color = Color(0xFFE9E2E6),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF6E5A89),
                                Color(0xFF8D6F94),
                                Color(0xFFDEA59B),
                                Color(0xFF6E5A89)
                            )
                        ),
                        startAngle = 130f,
                        sweepAngle = 280f * (state.sleepQuality.coerceIn(0, 100) / 100f),
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SLEEP SCORE",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF897A80)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = state.sleepQuality.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color(0xFF232120),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFF3D3737),
                            modifier = Modifier.padding(start = 2.dp, bottom = 7.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFDDF3EE)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF4F6C66)
                            )
                            Text(
                                text = when {
                                    !state.hasSleepWindowData && state.lateNightUsageText == "0h 00m" -> "NEEDS MORE NIGHTS"
                                    state.lateNightUsageText != "0h 00m" -> "LATE USE DETECTED"
                                    else -> "NO LATE USE"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF3A4E4A)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepMetricGrid(state: DashboardState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SleepMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.NightlightRound,
                value = state.observedSleepWindowText,
                label = "Observed Window",
                tint = Color(0xFF6E5A89)
            )
            SleepMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Bedtime,
                value = state.lastScreenTimeText,
                label = "Last Screen",
                tint = Color(0xFF8B4C3A)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SleepMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Favorite,
                value = state.firstPickupText,
                label = "First Pickup",
                tint = Color(0xFF3C6F68)
            )
            SleepMetricTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Bolt,
                value = state.lateNightUsageText,
                label = "Late-night Use",
                tint = Color(0xFFDA5570)
            )
        }
    }
}

@Composable
private fun SleepMetricTile(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF1F1A1A),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SleepConsistencyCard(consistency: List<SleepConsistencyBar>) {
    val hasObservedData = consistency.any { it.bedtimeHour != null && it.wakeHour != null }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sleep Consistency",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF181516)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Last 7 days behavior",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendDot(color = Color(0xFF6E5A89), label = "BEDTIME")
                    LegendDot(color = Color(0xFFF0B2A5), label = "WAKE UP")
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                consistency.forEach { bar ->
                    ConsistencyBar(bar = bar)
                }
            }

            if (!hasObservedData) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Use the phone across a few nights to reveal real bedtime and wake-up timing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color = color, shape = CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF7E7378)
        )
    }
}

@Composable
private fun ConsistencyBar(bar: SleepConsistencyBar) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(width = 26.dp, height = 112.dp)) {
            val backgroundColor = if (bar.highlighted) Color(0xFFF2E8E4) else Color(0xFFECE8E7)
            drawRoundRect(
                color = backgroundColor,
                topLeft = Offset(0f, 0f),
                size = size,
                cornerRadius = CornerRadius(30f, 30f)
            )

            if (bar.bedtimeHour != null && bar.wakeHour != null) {
                val startFraction = ((bar.bedtimeHour - 21f) / 13f).coerceIn(0.08f, 0.86f)
                val endFraction = ((bar.wakeHour - 21f) / 13f).coerceIn(startFraction + 0.1f, 0.96f)
                val segmentTop = size.height * startFraction
                val segmentHeight = (size.height * endFraction) - segmentTop

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF0B2A5),
                            Color(0xFF7B6488)
                        ),
                        startY = segmentTop,
                        endY = segmentTop + segmentHeight
                    ),
                    topLeft = Offset(0f, segmentTop),
                    size = Size(size.width, segmentHeight),
                    cornerRadius = CornerRadius(30f, 30f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = bar.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (bar.highlighted) Color(0xFF1F1A1A) else Color(0xFF8A8082)
        )
    }
}

@Composable
private fun SleepInsightCard(state: DashboardState) {
    val insight = presentInsightText(
        text = state.sleepSummaryText,
        fallbackHeadline = "Sleep guidance will appear after enough night-time device data is available."
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFF625579),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = Color(0xFFD8CBF4)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.NightlightRound,
                        contentDescription = null,
                        tint = Color(0xFF5D5176),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = state.sleepSummaryTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = insight.headline,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            if (insight.detail.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = insight.detail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFE7DFF2)
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SleepInsightPill(
                    title = "Late-night use",
                    value = state.lateNightUsageText,
                    modifier = Modifier.weight(1f)
                )
                SleepInsightPill(
                    title = "Night sessions",
                    value = state.nightSessionCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SleepInsightPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD9CEE8)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun RoutineStepCard(
    step: RoutineStepUi,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = when (step.kind) {
                    "filter" -> Color(0xFFFFF0EB)
                    "meditation" -> Color(0xFFF5ECFF)
                    else -> Color(0xFFF3F0ED)
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (step.kind) {
                            "filter" -> Icons.Rounded.Bolt
                            "meditation" -> Icons.Rounded.SelfImprovement
                            else -> Icons.Rounded.Thermostat
                        },
                        contentDescription = null,
                        tint = when (step.kind) {
                            "filter" -> Color(0xFF8B4C3A)
                            "meditation" -> Color(0xFF5A4C78)
                            else -> Color(0xFF72625D)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF181514)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = step.timeLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF3A3637)
                )
                Spacer(Modifier.height(8.dp))
                Switch(
                    checked = step.enabled,
                    onCheckedChange = { onToggle() }
                )
                Text(
                    text = if (step.enabled) "Enabled" else step.metaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF7A6A66)
                )
            }
        }
    }
}
