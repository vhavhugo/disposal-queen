package com.disposal.cartel.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.disposal.cartel.domain.model.WeightStatus

private const val COLOR_STABLE = 0xFF4CAF50
private const val COLOR_UNSTABLE = 0xFFFFC107
private const val COLOR_ERROR = 0xFFF44336
private const val COLOR_OFFLINE = 0xFF9E9E9E
private const val INDICATOR_SIZE = 10
private const val SPACING_12 = 12

@Composable
fun statusCard(
    status: WeightStatus,
    modifier: Modifier = Modifier
) {
    val statusColor = when (status) {
        WeightStatus.STABLE -> Color(COLOR_STABLE)
        WeightStatus.UNSTABLE -> Color(COLOR_UNSTABLE)
        WeightStatus.ERROR -> Color(COLOR_ERROR)
        WeightStatus.OFFLINE -> Color(COLOR_OFFLINE)
    }

    val statusLabel = when (status) {
        WeightStatus.STABLE -> "Balança Estável"
        WeightStatus.UNSTABLE -> "Pesagem em Curso..."
        WeightStatus.ERROR -> "Erro de Hardware"
        WeightStatus.OFFLINE -> "Smart Node Offline"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = statusColor.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(SPACING_12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(INDICATOR_SIZE.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(SPACING_12.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
