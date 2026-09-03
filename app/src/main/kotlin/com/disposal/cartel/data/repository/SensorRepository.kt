package com.disposal.cartel.data.repository

import com.disposal.cartel.domain.model.SensorData
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun getSensorStream(): Flow<SensorData>
}
