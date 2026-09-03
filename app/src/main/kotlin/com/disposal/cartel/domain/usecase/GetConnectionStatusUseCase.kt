package com.disposal.cartel.domain.usecase

import com.disposal.cartel.data.remote.mqtt.MqttConnectionStatus
import com.disposal.cartel.data.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConnectionStatusUseCase @Inject constructor(
    private val repository: WeightRepository
) {
    operator fun invoke(): Flow<MqttConnectionStatus> {
        return repository.getConnectionStatus()
    }
}
