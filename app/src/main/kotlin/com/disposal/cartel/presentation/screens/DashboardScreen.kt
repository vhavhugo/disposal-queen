package com.disposal.cartel.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.presentation.components.*
import com.disposal.cartel.presentation.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val weightState by viewModel.weightState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CARTel 2.0", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    ConnectionBadge(status = connectionStatus)
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Monitor de Status da Balança
            StatusCard(status = weightState?.status ?: com.disposal.cartel.domain.model.WeightStatus.OFFLINE)

            // Cards de Pesagem Principais
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "Peso Bruto",
                    value = "${weightState?.grossWeight ?: 0.0}",
                    unit = "kg",
                    icon = Icons.Default.Scale,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Tara",
                    value = "${weightState?.tare ?: 0.0}",
                    unit = "kg",
                    icon = Icons.Default.Timer,
                    modifier = Modifier.weight(1f)
                )
            }

            MetricCard(
                title = "PESO LÍQUIDO ATUAL",
                value = "${weightState?.netWeight ?: 0.0}",
                unit = "kg",
                icon = Icons.Default.Info,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Botão de Ação Principal
            CartelButton(
                text = "Zerar Balança",
                onClick = { viewModel.zeroTruck("TRUCK-001") },
                isLoading = isLoading,
                enabled = connectionStatus == MqttConnectionStatus.CONNECTED,
                containerColor = MaterialTheme.colorScheme.tertiary
            )

            // Mensagens de Erro
            error?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectionBadge(status: MqttConnectionStatus) {
    val color = when (status) {
        MqttConnectionStatus.CONNECTED -> Color(0xFF4CAF50)
        MqttConnectionStatus.CONNECTING -> Color(0xFFFFC107)
        MqttConnectionStatus.DISCONNECTED -> Color(0xFFF44336)
        MqttConnectionStatus.ERROR -> Color(0xFFD32F2F)
    }
    
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.extraSmall,
        modifier = Modifier.padding(end = 16.dp)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            color = if (status == MqttConnectionStatus.CONNECTED) Color.White else color,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
