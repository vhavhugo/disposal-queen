package com.disposal.cartel.data.repository

import com.disposal.cartel.data.remote.mqtt.MqttClient
import com.disposal.cartel.domain.model.SensorData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val mqttClient: MqttClient
) : SensorRepository {

    override fun getSensorStream(): Flow<SensorData> {
        return mqttClient.getSensorUpdates()
    }
}
