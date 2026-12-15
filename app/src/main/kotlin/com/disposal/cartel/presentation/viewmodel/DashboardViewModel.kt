package com.disposal.cartel.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.domain.model.SensorData
import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.usecase.ConnectMqttUseCase
import com.disposal.cartel.domain.usecase.DisconnectMqttUseCase
import com.disposal.cartel.domain.usecase.GetConnectionStatusUseCase
import com.disposal.cartel.domain.usecase.GetSensorDataUseCase
import com.disposal.cartel.domain.usecase.GetWeightUseCase
import com.disposal.cartel.domain.usecase.ZeroTruckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getWeightUseCase: GetWeightUseCase,
    private val getSensorDataUseCase: GetSensorDataUseCase,
    private val zeroTruckUseCase: ZeroTruckUseCase,
    private val connectMqttUseCase: ConnectMqttUseCase,
    private val disconnectMqttUseCase: DisconnectMqttUseCase,
    private val getConnectionStatusUseCase: GetConnectionStatusUseCase
) : ViewModel() {

    private val _weightState = MutableStateFlow<WeightReading?>(null)
    val weightState: StateFlow<WeightReading?> = _weightState.asStateFlow()

    private val _sensorData = MutableStateFlow<SensorData?>(null)
    val sensorData: StateFlow<SensorData?> = _sensorData.asStateFlow()

    private val _connectionStatus = MutableStateFlow(MqttConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<MqttConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        connect()
        observeWeightUpdates()
        observeSensorUpdates()
        observeConnectionStatus()
    }

    private fun connect() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            connectMqttUseCase()
        }
    }

    fun toggleConnection() {
        viewModelScope.launch {
            if (_connectionStatus.value == MqttConnectionStatus.CONNECTED) {
                disconnectMqttUseCase()
                // Reset states when disconnecting
                _weightState.value = null
                _sensorData.value = null
            } else {
                connectMqttUseCase()
            }
        }
    }

    private fun observeWeightUpdates() {
        viewModelScope.launch {
            getWeightUseCase()
                .catch { exception ->
                    _error.value = exception.message
                }
                .collect { weight ->
                    _weightState.value = weight
                }
        }
    }

    private fun observeSensorUpdates() {
        viewModelScope.launch {
            getSensorDataUseCase()
                .catch { exception ->
                    _error.value = "Erro nos sensores: ${exception.message}"
                }
                .collect { data ->
                    _sensorData.value = data
                }
        }
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                val data = _sensorData.value
                if (data != null && System.currentTimeMillis() - data.timestamp >= 5_000) {
                    _sensorData.compareAndSet(data, null)
                }
            }
        }
    }

    private fun observeConnectionStatus() {
        viewModelScope.launch {
            getConnectionStatusUseCase().collect { status ->
                _connectionStatus.value = status
                if (status != MqttConnectionStatus.CONNECTED) {
                    _sensorData.value = null
                }
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    fun zeroTruck(truckId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                zeroTruckUseCase(truckId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Erro ao zerar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
