package com.disposal.cartel.domain.usecase

import com.disposal.cartel.data.repository.SensorRepository
import com.disposal.cartel.domain.model.SensorData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSensorDataUseCase @Inject constructor(
    private val repository: SensorRepository
) {
    operator fun invoke(): Flow<SensorData> {
        return repository.getSensorStream()
    }
}
