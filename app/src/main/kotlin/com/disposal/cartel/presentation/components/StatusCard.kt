package com.disposal.cartel.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.disposal.cartel.domain.model.WeightStatus

@Composable
fun StatusCard(
    status: WeightStatus,
    modifier: Modifier = Modifier
) {
    val statusColor = when (status) {
        WeightStatus.STABLE -> Color(0xFF4CAF50)
        WeightStatus.UNSTABLE -> Color(0xFFFFC107)
        WeightStatus.ERROR -> Color(0xFFF44336)
        WeightStatus.OFFLINE -> Color(0xFF9E9E9E)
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
        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}
