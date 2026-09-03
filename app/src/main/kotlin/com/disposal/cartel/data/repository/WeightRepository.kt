package com.disposal.cartel.data.repository

import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.domain.model.WeightReading
import kotlinx.coroutines.flow.Flow

interface WeightRepository {
    fun getWeightStream(): Flow<WeightReading>
    fun getConnectionStatus(): Flow<MqttConnectionStatus>
    suspend fun zeroTruck(truckId: String)
    fun connect()
    fun disconnect()
}
