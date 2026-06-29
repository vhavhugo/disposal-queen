package com.disposal.cartel.presentation.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.disposal.cartel.R
import com.disposal.cartel.presentation.theme.DQBlack
import com.disposal.cartel.presentation.theme.DQTeal
import kotlinx.coroutines.delay

private const val ANIM_DURATION = 1000
private const val SPLASH_DELAY = 2500L
private const val ICON_SIZE = 120
private const val SPACING_16 = 16
private const val LOGO_BAR_HEIGHT = 80
private const val LETTER_SPACING_2 = 2

@Composable
fun splashScreen(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = ANIM_DURATION),
        label = "fade_in"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(SPLASH_DELAY)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DQBlack),
        contentAlignment = Alignment.Center
    ) {
        splashLogo(alphaAnim)
    }
}

@Composable
private fun splashLogo(alpha: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_anim")
    val alphaValue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(ANIM_DURATION, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.alpha(alpha + (alphaValue * 0f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_dq_logo),
                contentDescription = "DQ Logo",
                modifier = Modifier.size(ICON_SIZE.dp)
            )
            Spacer(modifier = Modifier.width(SPACING_16.dp))
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(LOGO_BAR_HEIGHT.dp)
                    .background(DQTeal)
            )
        }
        
        Spacer(modifier = Modifier.height(SPACING_16.dp))
        
        splashBrandName()
    }
}

@Composable
private fun splashBrandName() {
    Row {
        Text(
            text = "DISPOSAL",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = LETTER_SPACING_2.sp,
                color = Color.White
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "QUEEN",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = LETTER_SPACING_2.sp,
                color = DQTeal
            )
        )
    }
}
