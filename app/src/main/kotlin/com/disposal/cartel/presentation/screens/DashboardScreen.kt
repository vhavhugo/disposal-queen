package com.disposal.cartel.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.model.WeightStatus
import com.disposal.cartel.presentation.components.cartelButton
import com.disposal.cartel.presentation.components.metricCard
import com.disposal.cartel.presentation.components.statusCard
import com.disposal.cartel.presentation.theme.DQTeal
import com.disposal.cartel.presentation.theme.disposalQueenTheme
import com.disposal.cartel.presentation.viewmodel.DashboardViewModel

private const val SPACING_8 = 8
private const val SPACING_12 = 12
private const val SPACING_16 = 16
private const val COLOR_CONNECTED = 0xFF4CAF50
private const val COLOR_CONNECTING = 0xFFFFC107
private const val COLOR_DISCONNECTED = 0xFFF44336
private const val COLOR_ERROR = 0xFFD32F2F

@Composable
fun dashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val weightState by viewModel.weightState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()

    dashboardScreenContent(
        weightState = weightState,
        isLoading = isLoading,
        error = error,
        connectionStatus = connectionStatus,
        onZero = { viewModel.zeroTruck("TRUCK-001") },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun dashboardScreenContent(
    weightState: WeightReading?,
    isLoading: Boolean,
    error: String?,
    connectionStatus: MqttConnectionStatus,
    onZero: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            dashboardTopBar(connectionStatus)
        },
        modifier = modifier
    ) { paddingValues ->
        dashboardContent(
            weightState = weightState,
            isLoading = isLoading,
            error = error,
            onZero = onZero,
            modifier = Modifier.padding(paddingValues),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun dashboardTopBar(connectionStatus: MqttConnectionStatus) {
    CenterAlignedTopAppBar(
        title = { Text("DISPOSAL QUEEN", style = MaterialTheme.typography.titleLarge) },
        actions = {
            connectionBadge(status = connectionStatus)
        },
        colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White,
            ),
    )
}

@Composable
private fun dashboardContent(
    weightState: WeightReading?,
    isLoading: Boolean,
    error: String?,
    onZero: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(SPACING_16.dp)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SPACING_16.dp),
    ) {
        statusCard(status = weightState?.status ?: WeightStatus.OFFLINE)

        weightMetrics(weightState)

        metricCard(
            title = "PESO LÍQUIDO ATUAL",
            value = "${weightState?.netWeight ?: 0.0}",
            unit = "kg",
            icon = Icons.Default.Info,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )

        Spacer(modifier = Modifier.height(SPACING_8.dp))

        cartelButton(
            text = "Zerar Balança",
            onClick = onZero,
            isLoading = isLoading,
            enabled = true,
            containerColor = DQTeal,
        )

        error?.let {
            errorMessageCard(it)
        }
    }
}

@Composable
private fun weightMetrics(weightState: WeightReading?) {
    Row(horizontalArrangement = Arrangement.spacedBy(SPACING_12.dp)) {
        metricCard(
            title = "Peso Bruto",
            value = "${weightState?.grossWeight ?: 0.0}",
            unit = "kg",
            icon = Icons.Default.Scale,
            containerColor = DQTeal,
            contentColor = Color.White,
            modifier = Modifier.weight(1f),
        )
        metricCard(
            title = "Tara",
            value = "${weightState?.tare ?: 0.0}",
            unit = "kg",
            icon = Icons.Default.Timer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun errorMessageCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(SPACING_16.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun connectionBadge(status: MqttConnectionStatus) {
    val color =
        when (status) {
            MqttConnectionStatus.CONNECTED -> Color(COLOR_CONNECTED)
            MqttConnectionStatus.CONNECTING -> Color(COLOR_CONNECTING)
            MqttConnectionStatus.DISCONNECTED -> Color(COLOR_DISCONNECTED)
            MqttConnectionStatus.ERROR -> Color(COLOR_ERROR)
        }

    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.extraSmall,
        modifier = Modifier.padding(end = SPACING_16.dp),
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            color = if (status == MqttConnectionStatus.CONNECTED) Color.White else color,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

private val sampleWeightReading = WeightReading(
    id = "1",
    truckId = "TRUCK-001",
    lastLoad = 12500.0,
    netWeight = 8500.0,
    grossWeight = 21000.0,
    tare = 12500.0,
    timestamp = System.currentTimeMillis(),
    status = WeightStatus.STABLE
)

@Preview(showBackground = true)
@Composable
private fun dashboardScreenPreview() {
    disposalQueenTheme {
        dashboardScreenContent(
            weightState = sampleWeightReading,
            isLoading = false,
            error = null,
            connectionStatus = MqttConnectionStatus.CONNECTED,
            onZero = {}
        )
    }
}
