package com.disposal.cartel.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disposal.cartel.domain.model.WeightStatus

@Composable
fun StatusIndicator(status: WeightStatus) {
    val color = when (status) {
        WeightStatus.STABLE -> Color(0xFF4CAF50)
        WeightStatus.UNSTABLE -> Color(0xFFFFC107)
        WeightStatus.ERROR -> Color(0xFFF44336)
        WeightStatus.OFFLINE -> Color(0xFF9E9E9E)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
        ) {
            drawCircle(color)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(status.name, fontSize = 14.sp)
    }
}
