package com.aura.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aura.app.ui.model.MoodCorrelationPoint
import com.aura.app.ui.model.presentInsightText
import com.aura.app.viewmodel.DashboardState

@Composable
fun MoodScreen(
    state: DashboardState,
    onOpenInsights: () -> Unit = {},
    onRefreshInsights: () -> Unit = {},
    onMoodSelected: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            MoodHeroCard(
                currentMoodLabel = state.currentMoodLabel,
                onMoodSelected = onMoodSelected
            )
        }

        item {
            MoodCorrelationCard(
                points = state.moodCorrelationPoints,
                hasMoodCheckins = state.hasMoodCheckins
            )
        }

        item {
            EmotionalTriggersCard(
                summary = state.moodSummaryText,
                currentMoodLabel = state.currentMoodLabel,
                onOpenInsights = onOpenInsights
            )
        }

        item {
            MindfulnessJournalCard(
                prompt = state.mindfulnessPrompt,
                hasMoodCheckins = state.hasMoodCheckins,
                onRefreshInsights = onRefreshInsights,
                onOpenInsights = onOpenInsights
            )
        }

        item {
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MoodHeroCard(
    currentMoodLabel: String,
    onMoodSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF5D9CE),
                            Color(0xFFF7E7E0)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                text = "GOOD MORNING",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF6D4D46)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "How are you feeling,\nAura?",
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFF1C1A1A),
                fontWeight = FontWeight.Bold,
                lineHeight = MaterialTheme.typography.displaySmall.lineHeight
            )
            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    MoodChip(
                        modifier = Modifier.weight(1f),
                        emoji = "😌",
                        label = "Calm",
                        selected = currentMoodLabel == "Calm",
                        background = Color(0xFFCDEFE4),
                        contentColor = Color(0xFF2E5F55),
                        onClick = { onMoodSelected("Calm") }
                    )
                    MoodChip(
                        modifier = Modifier.weight(1f),
                        emoji = "🎯",
                        label = "Focused",
                        selected = currentMoodLabel == "Focused",
                        background = Color(0xFFE5D8FF),
                        contentColor = Color(0xFF584E75),
                        onClick = { onMoodSelected("Focused") }
                    )
                    MoodChip(
                        modifier = Modifier.weight(1f),
                        emoji = "🥱",
                        label = "Tired",
                        selected = currentMoodLabel == "Tired",
                        background = Color(0xFFEAE6E0),
                        contentColor = Color(0xFF6F6660),
                        onClick = { onMoodSelected("Tired") }
                    )
                }

                Row {
                    MoodChip(
                        modifier = Modifier.width(94.dp),
                        emoji = "😟",
                        label = "Anxious",
                        selected = currentMoodLabel == "Anxious",
                        background = Color(0xFFF9C5CC),
                        contentColor = Color(0xFFA93245),
                        onClick = { onMoodSelected("Anxious") }
                    )
                }
            }

            if (currentMoodLabel.isBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Tap a mood to save a real check-in from this moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D5953)
                )
            } else {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Latest check-in: $currentMoodLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D5953),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MoodChip(
    modifier: Modifier,
    emoji: String,
    label: String,
    selected: Boolean,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(58.dp),
            shape = CircleShape,
            color = if (selected) background else background.copy(alpha = 0.7f),
            shadowElevation = if (selected) 6.dp else 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = emoji, style = MaterialTheme.typography.headlineSmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) contentColor else Color(0xFF5F5857),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun MoodCorrelationCard(
    points: List<MoodCorrelationPoint>,
    hasMoodCheckins: Boolean
) {
    val trendLine = buildTrendLine(points)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Mood vs. Screen Time",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF1A1718)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Weekly correlation analysis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                val chartLeft = size.width * 0.08f
                val chartRight = size.width * 0.92f
                val chartTop = size.height * 0.08f
                val chartBottom = size.height * 0.86f
                val chartWidth = chartRight - chartLeft
                val chartHeight = chartBottom - chartTop

                drawLine(
                    color = Color(0xFFE8E2E0),
                    start = Offset(chartLeft, chartTop + chartHeight / 2f),
                    end = Offset(chartRight, chartTop + chartHeight / 2f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color(0xFFE8E2E0),
                    start = Offset(chartLeft + chartWidth / 2f, chartTop),
                    end = Offset(chartLeft + chartWidth / 2f, chartBottom),
                    strokeWidth = 2f
                )
                if (trendLine != null) {
                    drawLine(
                        color = Color(0xFF161414),
                        start = Offset(
                            chartLeft,
                            chartBottom - chartHeight * trendLine.startY
                        ),
                        end = Offset(
                            chartRight,
                            chartBottom - chartHeight * trendLine.endY
                        ),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.cornerPathEffect(14f)
                    )
                }

                points.forEach { point ->
                    drawCircle(
                        color = pointColor(point.tone),
                        radius = 13f,
                        center = Offset(
                            x = chartLeft + chartWidth * point.x,
                            y = chartBottom - chartHeight * point.y
                        )
                    )
                }
            }

            if (!hasMoodCheckins) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Add mood check-ins to plot real points against your recent screen time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LOW USAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1E1A1A)
                )
                Text(
                    text = "HIGH USAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1E1A1A)
                )
            }
        }
    }
}

private fun pointColor(tone: String): Color {
    return when (tone) {
        "focused" -> Color(0xFFC6EFE2)
        "tired" -> Color(0xFFF3B09D)
        "anxious" -> Color(0xFF7F5848)
        else -> Color(0xFF335F54)
    }
}

private data class TrendLine(
    val startY: Float,
    val endY: Float
)

private fun buildTrendLine(points: List<MoodCorrelationPoint>): TrendLine? {
    if (points.size < 2) return null

    val count = points.size.toDouble()
    val meanX = points.sumOf { it.x.toDouble() } / count
    val meanY = points.sumOf { it.y.toDouble() } / count
    val variance = points.sumOf { (it.x - meanX).let { delta -> delta * delta } }
    if (variance == 0.0) return null

    val covariance = points.sumOf { (it.x - meanX) * (it.y - meanY) }
    val slope = covariance / variance
    val intercept = meanY - (slope * meanX)

    return TrendLine(
        startY = (intercept).toFloat().coerceIn(0.05f, 0.95f),
        endY = (intercept + slope).toFloat().coerceIn(0.05f, 0.95f)
    )
}

@Composable
private fun EmotionalTriggersCard(
    summary: String,
    currentMoodLabel: String,
    onOpenInsights: () -> Unit
) {
    val insight = presentInsightText(
        text = summary,
        fallbackHeadline = "Record a mood check-in to unlock a more precise emotional trigger pattern."
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFF6C5E84),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = Color(0xFFD9CCF5)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFF5C5178)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Emotional Triggers",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = insight.headline,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFECE2FA),
                lineHeight = MaterialTheme.typography.titleLarge.lineHeight
            )
            if (insight.detail.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = insight.detail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFE6DCF7)
                )
            }
            if (currentMoodLabel.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Latest mood: $currentMoodLabel",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onOpenInsights,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDCCEFF),
                    contentColor = Color(0xFF413852)
                )
            ) {
                Text("View Patterns")
            }
        }
    }
}

@Composable
private fun MindfulnessJournalCard(
    prompt: String,
    hasMoodCheckins: Boolean,
    onRefreshInsights: () -> Unit,
    onOpenInsights: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE4F4EF),
                            Color(0xFFF0F6F2)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mindfulness Prompt",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF1A1718)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF5A6A65)
                    )
                }

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE3F0ED)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = Color(0xFFB6C9C2)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onRefreshInsights,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF314A43)
                    )
                ) {
                    Text("Refresh\nAI", textAlign = TextAlign.Center)
                }

                Button(
                    onClick = onOpenInsights,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3D645A),
                        contentColor = Color.White
                    )
                ) {
                    Text("View\nInsights", textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(18.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1C2A2D),
                                    Color(0xFF6A4E41)
                                )
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = Color(0x33FFFFFF),
                            topLeft = Offset(size.width * 0.14f, size.height * 0.18f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.52f, size.height * 0.48f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
                        )
                        drawRoundRect(
                            color = Color(0xAAECF3F4),
                            topLeft = Offset(size.width * 0.22f, size.height * 0.24f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.46f, size.height * 0.38f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                        )
                        repeat(5) { index ->
                            drawLine(
                                color = Color(0xFF9DB3B7),
                                start = Offset(size.width * 0.28f, size.height * (0.31f + index * 0.055f)),
                                end = Offset(size.width * 0.58f, size.height * (0.31f + index * 0.055f)),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            if (!hasMoodCheckins) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "The pattern card above stays empty until you record real moods here in the app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5A6A65)
                )
            }
        }
    }
}
