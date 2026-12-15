package com.disposal.cartel.presentation.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Divider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.domain.model.SensorData
import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.model.WeightStatus
import com.disposal.cartel.presentation.components.cartelButton
import com.disposal.cartel.presentation.components.metricCard
import com.disposal.cartel.presentation.components.statusCard
import com.disposal.cartel.presentation.theme.DQTeal
import com.disposal.cartel.presentation.theme.disposalQueenTheme
import com.disposal.cartel.presentation.viewmodel.DashboardViewModel

import java.util.Locale
import kotlin.math.abs

private const val PRICE_PER_KG = 2.50 // Exemplo: R$ 2,50 por kg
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
    val sensorData by viewModel.sensorData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()

    dashboardScreenContent(
        weightState = weightState,
        sensorData = sensorData,
        isLoading = isLoading,
        error = error,
        connectionStatus = connectionStatus,
        onZero = { viewModel.zeroTruck("TRUCK-001") },
        onToggleConnection = { viewModel.toggleConnection() },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun dashboardScreenContent(
    weightState: WeightReading?,
    sensorData: SensorData?,
    isLoading: Boolean,
    error: String?,
    connectionStatus: MqttConnectionStatus,
    onZero: () -> Unit,
    onToggleConnection: () -> Unit,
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
            sensorData = sensorData,
            isLoading = isLoading,
            error = error,
            connectionStatus = connectionStatus,
            onZero = onZero,
            onToggleConnection = onToggleConnection,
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
    sensorData: SensorData?,
    isLoading: Boolean,
    error: String?,
    connectionStatus: MqttConnectionStatus,
    onZero: () -> Unit,
    onToggleConnection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentWeight = weightState?.netWeight ?: sensorData?.weight
    var showPriceDialog by remember { mutableStateOf(false) }
    var showTaraMenu by remember { mutableStateOf(false) }
    var manualTara by remember { mutableStateOf(5.0) }
    val canZero = connectionStatus == MqttConnectionStatus.CONNECTED && currentWeight != null

    LaunchedEffect(canZero) {
        if (!canZero) showPriceDialog = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(SPACING_16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SPACING_16.dp),
    ) {
        statusSection(connectionStatus, sensorData, weightState, onToggleConnection)

        weightSection(weightState, sensorData, manualTara) { showTaraMenu = true }

        liquidWeightCard(weightState, sensorData, manualTara)

        Divider(
            modifier = Modifier.padding(vertical = SPACING_8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        telemetrySection(sensorData)

        Spacer(modifier = Modifier.height(SPACING_8.dp))

        actionSection(currentWeight, isLoading, canZero, onZero) { showPriceDialog = true }

        if (showPriceDialog && currentWeight != null) {
            priceCalculationDialog(currentWeight, onZero) { showPriceDialog = false }
        }

        taraSelectionMenu(showTaraMenu, onDismiss = { showTaraMenu = false }) { weight ->
            manualTara = weight.toDouble()
            showTaraMenu = false
        }

        error?.let { errorMessageCard(it) }
    }
}

@Composable
private fun statusSection(
    connectionStatus: MqttConnectionStatus,
    sensorData: SensorData?,
    weightState: WeightReading?,
    onToggleConnection: () -> Unit
) {
    val derivedStatus = when {
        connectionStatus != MqttConnectionStatus.CONNECTED -> WeightStatus.OFFLINE
        sensorData != null -> if (sensorData.isVibrating) WeightStatus.UNSTABLE else WeightStatus.STABLE
        weightState != null -> weightState.status
        else -> WeightStatus.OFFLINE
    }

    statusCard(
        status = derivedStatus,
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures { onToggleConnection() }
        }
    )
}

@Composable
private fun weightSection(
    weightState: WeightReading?,
    sensorData: SensorData?,
    manualTara: Double,
    onTaraClick: () -> Unit
) {
    Text(
        text = "MÉTRICAS DE PESAGEM",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.outline,
        fontWeight = FontWeight.Bold
    )

    Row(horizontalArrangement = Arrangement.spacedBy(SPACING_12.dp)) {
        metricCard(
            title = "Peso Bruto",
            value = (weightState?.grossWeight ?: sensorData?.weight)?.let {
                String.format(Locale.getDefault(), "%.2f", it)
            } ?: "--",
            unit = "kg",
            icon = Icons.Default.Scale,
            containerColor = DQTeal,
            contentColor = Color.White,
            modifier = Modifier.weight(1f),
        )

        metricCard(
            title = "Tara",
            value = String.format(Locale.getDefault(), "%.2f", manualTara),
            unit = "kg",
            icon = Icons.Default.Timer,
            modifier = Modifier
                .weight(1f)
                .pointerInput(Unit) {
                    detectTapGestures { onTaraClick() }
                }
        )
    }
}

@Composable
private fun liquidWeightCard(weightState: WeightReading?, sensorData: SensorData?, manualTara: Double) {
    metricCard(
        title = "PESO LÍQUIDO ATUAL",
        value = (weightState?.netWeight ?: sensorData?.weight)?.let {
            String.format(Locale.getDefault(), "%.2f", it - manualTara)
        } ?: "--",
        unit = "kg",
        icon = Icons.Default.Info,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}

@Composable
private fun telemetrySection(sensorData: SensorData?) {
    Text(
        text = "TELEMETRIA OPERACIONAL",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.outline,
        fontWeight = FontWeight.Bold
    )
    sensorMetrics(sensorData)
}

@Composable
private fun actionSection(
    currentWeight: Double?,
    isLoading: Boolean,
    canZero: Boolean,
    onZero: () -> Unit,
    onShowDialog: () -> Unit
) {
    cartelButton(
        text = "Zerar Balança",
        onClick = { if ((currentWeight ?: 0.0) > 0) onShowDialog() else onZero() },
        isLoading = isLoading,
        enabled = canZero,
        containerColor = DQTeal,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun priceCalculationDialog(currentWeight: Double, onZero: () -> Unit, onDismiss: () -> Unit) {
    val totalCharge = currentWeight * PRICE_PER_KG
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resumo da Cobrança") },
        text = {
            Text(
                "Peso atual: ${String.format(Locale.getDefault(), "%.2f", currentWeight)} kg\n" +
                        "Valor a ser cobrado: R$ ${String.format(Locale.getDefault(), "%.2f", totalCharge)}"
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onZero()
                onDismiss()
            }) {
                Text("CONFIRMAR E ZERAR", color = DQTeal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR")
            }
        }
    )
}

@Composable
private fun taraSelectionMenu(expanded: Boolean, onDismiss: () -> Unit, onSelect: (Int) -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        listOf(5, 10, 15).forEach { weight ->
            DropdownMenuItem(
                text = { Text("$weight kg") },
                onClick = { onSelect(weight) }
            )
        }
    }
}

@Composable
private fun weightMetrics(weightState: WeightReading?, sensorData: SensorData?) {
    // Função removida pois foi integrada diretamente no dashboardContent
}

@Composable
private fun sensorMetrics(sensorData: SensorData?) {
    Column(verticalArrangement = Arrangement.spacedBy(SPACING_12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(SPACING_12.dp)) {
            metricCard(
                title = "Temperatura",
                value = sensorData?.temperature?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "--",
                unit = "°C",
                icon = Icons.Default.Thermostat,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            metricCard(
                title = "Corrente",
                value = sensorData?.current?.let { String.format(Locale.getDefault(), "%.2f", it) } ?: "--",
                unit = "A",
                icon = Icons.Default.ElectricBolt,
                containerColor = if (abs(sensorData?.current ?: 0.0) > 25.0)
                    MaterialTheme.colorScheme.errorContainer
                else
                    MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (abs(sensorData?.current ?: 0.0) > 25.0)
                    MaterialTheme.colorScheme.onErrorContainer
                else
                    MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
            )
        }
        if (sensorData?.temperature == null) {
            Text(
                sensorData?.temperatureError ?: "Temperatura indisponível",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (sensorData?.current == null) {
            Text(
                sensorData?.currentError ?: "Corrente indisponível",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SPACING_12.dp)) {
            metricCard(
                title = "Vibração",
                value = when (sensorData?.isVibrating) {
                    true -> "ALTA"
                    false -> "BAIXA"
                    null -> "--"
                },
                unit = "",
                icon = Icons.Default.Vibration,
                containerColor = if (sensorData?.isVibrating == true)
                    MaterialTheme.colorScheme.errorContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (sensorData?.isVibrating == true)
                    MaterialTheme.colorScheme.onErrorContainer
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            // Espaçador para manter o alinhamento se houver número ímpar de cards
            Spacer(modifier = Modifier.weight(1f))
        }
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

private val sampleSensorData = SensorData(
    weight = 21000.0,
    temperature = 25.5,
    current = 12.4,
    isVibrating = false
)

@Preview(showBackground = true)
@Composable
private fun dashboardScreenPreview() {
    disposalQueenTheme {
        dashboardScreenContent(
            weightState = sampleWeightReading,
            sensorData = sampleSensorData,
            isLoading = false,
            error = null,
            connectionStatus = MqttConnectionStatus.CONNECTED,
            onZero = {},
            onToggleConnection = {}
        )
    }
}
