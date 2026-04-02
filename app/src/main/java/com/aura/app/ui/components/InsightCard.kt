package com.aura.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.app.data.model.Insight

@Composable
fun InsightCard(insight: Insight) {
    val isAI = insight.type == "AI_PREDICTION"
    val containerColor = if (isAI) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val iconColor = if (isAI) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(insight.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = iconColor)
                if (isAI) {
                    Text("✨ Gemini", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = iconColor)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(insight.description, style = MaterialTheme.typography.bodyMedium, color = iconColor)
        }
    }
}
