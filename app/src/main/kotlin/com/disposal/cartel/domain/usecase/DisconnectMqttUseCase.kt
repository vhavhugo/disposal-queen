package com.disposal.cartel.domain.usecase

import com.disposal.cartel.data.repository.WeightRepository
import javax.inject.Inject

class DisconnectMqttUseCase @Inject constructor(
    private val repository: WeightRepository
) {
    operator fun invoke() {
        repository.disconnect()
    }
}
