package com.disposal.cartel.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.disposal.cartel.R
import com.disposal.cartel.presentation.theme.disposalQueenTheme
import kotlinx.coroutines.delay

private const val SPLASH_DELAY = 3000L
private const val ACTION_BAR_HEIGHT = 56
private const val SPACING_16 = 16
private const val COLOR_TEAL_HEX = 0xFF4AAA90

@Composable
fun splashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DELAY)
        onTimeout()
    }

    Scaffold(
        topBar = {
            splashTopBar()
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            splashCentralLogo()
        }
    }
}

@Composable
private fun splashTopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ACTION_BAR_HEIGHT.dp)
            .background(Color(COLOR_TEAL_HEX)),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "DISPOSAL QUEEN",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = SPACING_16.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun splashCentralLogo() {
    Image(
        painter = painterResource(id = R.drawable.ic_dq_logo),
        contentDescription = "Disposal Queen Logo",
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun splashScreenPreview() {
    disposalQueenTheme {
        splashScreen(onTimeout = {})
    }
}
