package com.disposal.cartel.data.remote.mqtt

import com.disposal.cartel.domain.model.SensorData
import com.disposal.cartel.domain.model.WeightReading
import kotlinx.coroutines.flow.Flow

interface MqttClient {
    fun connect(config: MqttConfig)
    fun disconnect()
    fun subscribe(topic: String)
    fun getWeightUpdates(): Flow<WeightReading>
    fun getSensorUpdates(): Flow<SensorData>
    fun getConnectionStatus(): Flow<MqttConnectionStatus>
    fun publish(topic: String, message: String)
}

enum class MqttConnectionStatus {
    CONNECTED,
    DISCONNECTED,
    CONNECTING,
    ERROR
}
