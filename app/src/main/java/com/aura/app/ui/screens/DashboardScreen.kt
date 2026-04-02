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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PsychologyAlt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.app.engine.AppUsageBreakdown
import com.aura.app.viewmodel.DashboardState

@Composable
fun DashboardScreen(
    state: DashboardState,
    onRefresh: () -> Unit,
    onGenerateInsights: () -> Unit = {},
    onAcknowledgeCognitiveLoad: () -> Unit = {},
    onOpenInsights: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            FocusHeroSection(
                state = state,
                onStartFocusSession = onRefresh,
                onOpenInsights = onOpenInsights
            )
        }

        if (!state.usageAccessGranted) {
            item {
                UsageAccessNotice()
            }
        }

        item {
            FocusScoreDial(score = state.focusScore)
        }

        item {
            FocusMetricsCard(state = state)
        }

        item {
            CognitiveLoadCard(
                state = state,
                onAcknowledge = onAcknowledgeCognitiveLoad
            )
        }

        item {
            NeuralLoopsCard(state = state)
        }

        item {
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun FocusHeroSection(
    state: DashboardState,
    onStartFocusSession: () -> Unit,
    onOpenInsights: () -> Unit
) {
    Column {
        Text(
            text = buildAnnotatedString {
                append("Your mind is ")
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.primary))
                append(
                    when {
                        state.focusScore >= 75 -> "settling"
                        state.focusScore >= 60 -> "aligning"
                        else -> "re-centering"
                    }
                )
                pop()
                append(" beautifully.")
            },
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF221A18)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = when {
                !state.usageAccessGranted ->
                    "Android usage access is required before Aura can mirror your real digital wellbeing data."
                state.focusScore >= 75 ->
                    if (state.activePeakWindowText.startsWith("Not enough")) {
                        "Focus is looking steadier today. Aura still needs more usage history to mark your strongest window."
                    } else {
                        "Recent device activity points to a stronger focus window around ${state.activePeakWindowText.lowercase()}."
                    }
                state.focusScore >= 60 ->
                    if (state.activePeakWindowText.startsWith("Not enough")) {
                        "Your attention is warming up. Use a few more focused sessions to reveal the strongest time block."
                    } else {
                        "Your attention is warming up. Protect the next ${state.activePeakWindowText.lowercase()} block to turn it into a deeper stretch."
                    }
                else ->
                    "Your rhythm is a little scattered right now. A quieter single-app block should help focus settle again."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onStartFocusSession,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8B5A49),
                    contentColor = Color.White
                )
            ) {
                Text("Start Focus\nSession")
            }

            Button(
                onClick = onOpenInsights,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE5E4E2),
                    contentColor = Color(0xFF1F1A19)
                )
            ) {
                Text("View\nInsights")
            }
        }
    }
}

@Composable
private fun UsageAccessNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFFFF4EC),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Usage access needed",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Aura can only read real Android wellbeing signals through Usage Access. Open the gear icon, then grant Usage Access in Setup.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FocusScoreDial(score: Int) {
    val clampedScore = score.coerceIn(0, 100)
    val ringColor = when {
        clampedScore >= 75 -> Color(0xFFF3BDB2)
        clampedScore >= 60 -> Color(0xFFE8C7A7)
        else -> Color(0xFFE8D9D1)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(214.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.9f),
            shadowElevation = 14.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(164.dp)) {
                    drawArc(
                        color = Color(0xFFEFE8E3),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = 140f,
                        sweepAngle = 260f * (clampedScore / 100f),
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$clampedScore",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF211B1A)
                    )
                    Text(
                        text = "FOCUS SCORE",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF46403E)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(top = 190.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = 0.96f),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF2B9AF))
                )
                Text(
                    text = when {
                        clampedScore >= 75 -> "PEAK STATE"
                        clampedScore >= 60 -> "BUILDING FLOW"
                        else -> "RESET WINDOW"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5F5752)
                )
            }
        }
    }
}

@Composable
private fun FocusMetricsCard(state: DashboardState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Focus Metrics",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF181514)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Real-time engagement analysis",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = Color(0xFFFFEFE9)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF9B6D58),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FocusMetricValue(
                    modifier = Modifier.weight(1f),
                    value = state.appSwitches.toString(),
                    label = "APP SWITCHES",
                    color = Color(0xFFCDEFE3),
                    fillFraction = (state.appSwitches / 20f).coerceIn(0f, 1f)
                )
                FocusMetricValue(
                    modifier = Modifier.weight(1f),
                    value = "${state.focusSessionDepthMinutes}m",
                    label = "SESS. DEPTH",
                    color = Color(0xFFF4C8BE),
                    fillFraction = (state.focusSessionDepthMinutes / 60f).coerceIn(0f, 1f)
                )
            }
        }
    }
}

@Composable
private fun FocusMetricValue(
    modifier: Modifier,
    value: String,
    label: String,
    color: Color,
    fillFraction: Float
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF191615)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE9E3DF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction)
                    .height(5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun CognitiveLoadCard(
    state: DashboardState,
    onAcknowledge: () -> Unit
) {
    val background = Brush.linearGradient(
        colors = listOf(
            Color(0xFFD9ECE7),
            Color(0xFFD2E6E2)
        )
    )
    val tone = when {
        state.socialFrictionScore >= 75 ->
            "Sensory input is high. Consider a 5-minute eye-rest or switch the device to grayscale mode to reduce neural fatigue."
        state.socialFrictionScore >= 45 ->
            "Sensory input is slightly elevated. A shorter single-app stretch should help your cognitive load settle."
        else ->
            "Your cognitive load looks manageable. Keep interruptions low and stay inside one meaningful task."
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .background(background)
                .padding(20.dp)
        ) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = Color(0xFF2F5D55)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PsychologyAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Cognitive Load",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF1B4A43)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = tone,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF54716A)
            )
            if (state.cognitiveLoadAcknowledged) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Saved as acknowledged for today.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3D655F)
                )
            }
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onAcknowledge,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.cognitiveLoadAcknowledged,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2F5D55),
                    contentColor = Color.White
                )
            ) {
                Text(if (state.cognitiveLoadAcknowledged) "Acknowledged" else "Acknowledge")
            }
        }
    }
}

@Composable
private fun NeuralLoopsCard(state: DashboardState) {
    val loopItems = buildLoopItems(state.appBreakdown)
    val badgeText = if (state.recentHabitLoops.isNotEmpty()) "HABIT\nDETECTED" else "STABLE\nRHYTHM"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.87f),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Neural\nLoops",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF181515),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFDCCEFF)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF51445F)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (loopItems.isEmpty()) {
                Text(
                    text = "Use a few different apps through the day to reveal repeated attention loops.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
            } else {
                loopItems.forEach { item ->
                    LoopNode(item = item)
                    Spacer(Modifier.height(14.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            LoopFindingTile(
                title = "New pattern found",
                description = when {
                    state.focusSessionDepthMinutes >= 25 ->
                        "Longer single-app stretches are now showing up before your best focus periods."
                    state.appBreakdown.isNotEmpty() ->
                        "${state.appBreakdown.first().appName} is currently the strongest attention anchor in your day."
                    else ->
                        "More real usage data is needed before Aura can identify a focus anchor."
                },
                accent = Color(0xFF8B5A49)
            )

            Spacer(Modifier.height(12.dp))

            LoopFindingTile(
                title = "Loop reinforcement",
                description = when {
                    state.recentHabitLoops.isNotEmpty() ->
                        "Your recent back-and-forth switching suggests one repeated loop is still reinforcing itself."
                    state.socialFrictionScore >= 50 ->
                        "Interruptions are accelerating context changes, which makes loops easier to restart."
                    else ->
                        "No repeated loop reinforcement has been confirmed in recent usage."
                },
                accent = Color(0xFF6E925E)
            )
        }
    }
}

@Composable
private fun LoopNode(item: LoopItem) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = item.background,
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.tint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF1F1B1A)
        )
    }
}

private data class LoopItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val background: Color,
    val tint: Color
)

private fun buildLoopItems(apps: List<AppUsageBreakdown>): List<LoopItem> {
    val icons = listOf(Icons.Rounded.Coffee, Icons.Rounded.Bolt, Icons.Rounded.Explore)
    val backgrounds = listOf(Color(0xFFE7E7E7), Color(0xFFF5C1B1), Color(0xFFE7E7E7))
    val tints = listOf(Color(0xFF4D4D4D), Color(0xFF834E3E), Color(0xFF4D4D4D))

    return apps.take(3).mapIndexed { index, app ->
        LoopItem(
            label = app.appName,
            icon = icons[index % icons.size],
            background = backgrounds[index % backgrounds.size],
            tint = tints[index % tints.size]
        )
    }
}

@Composable
private fun LoopFindingTile(
    title: String,
    description: String,
    accent: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFBF7F3)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))
                        )
                    )
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F1A19)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
