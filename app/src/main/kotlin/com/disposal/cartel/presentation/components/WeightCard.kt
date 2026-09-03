package com.disposal.cartel.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val CARD_HEIGHT = 100
private const val ELEVATION_8 = 8
private const val PADDING_16 = 16
private const val TITLE_FONT_SIZE = 14
private const val VALUE_FONT_SIZE = 32

@Composable
fun weightCard(
    title: String,
    value: String,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(CARD_HEIGHT.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = ELEVATION_8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PADDING_16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = Color.White, fontSize = TITLE_FONT_SIZE.sp)
            Text(value, color = Color.White, fontSize = VALUE_FONT_SIZE.sp, fontWeight = FontWeight.Bold)
        }
    }
}
