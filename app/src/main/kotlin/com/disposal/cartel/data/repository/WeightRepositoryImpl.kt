package com.disposal.cartel.data.repository

import com.disposal.cartel.data.remote.mqtt.MqttClient
import com.disposal.cartel.data.remote.mqtt.MqttConfig
import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.domain.model.WeightReading
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeightRepositoryImpl @Inject constructor(
    private val mqttClient: MqttClient
) : WeightRepository {

    private val defaultConfig = MqttConfig()

    override fun connect() {
        mqttClient.connect(defaultConfig)
        mqttClient.subscribe(defaultConfig.weightTopic)
    }

    override fun disconnect() {
        mqttClient.disconnect()
    }

    override fun getWeightStream(): Flow<WeightReading> {
        return mqttClient.getWeightUpdates()
    }

    override fun getConnectionStatus(): Flow<MqttConnectionStatus> {
        return mqttClient.getConnectionStatus()
    }

    override suspend fun zeroTruck(truckId: String) {
        val command = "{\"command\": \"zero\", \"truckId\": \"$truckId\"}"
        mqttClient.publish(defaultConfig.commandTopic, command)
    }
}
