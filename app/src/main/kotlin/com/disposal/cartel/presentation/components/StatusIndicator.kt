package com.disposal.cartel.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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

private const val COLOR_STABLE = 0xFF4CAF50
private const val COLOR_UNSTABLE = 0xFFFFC107
private const val COLOR_ERROR = 0xFFF44336
private const val COLOR_OFFLINE = 0xFF9E9E9E
private const val INDICATOR_SIZE = 12
private const val SPACING_8 = 8
private const val FONT_SIZE_14 = 14

@Composable
fun statusIndicator(status: WeightStatus) {
    val color = when (status) {
        WeightStatus.STABLE -> Color(COLOR_STABLE)
        WeightStatus.UNSTABLE -> Color(COLOR_UNSTABLE)
        WeightStatus.ERROR -> Color(COLOR_ERROR)
        WeightStatus.OFFLINE -> Color(COLOR_OFFLINE)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SPACING_8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier
                .size(INDICATOR_SIZE.dp)
                .clip(CircleShape)
        ) {
            drawCircle(color)
        }
        Spacer(modifier = Modifier.width(SPACING_8.dp))
        Text(status.name, fontSize = FONT_SIZE_14.sp)
    }
}
