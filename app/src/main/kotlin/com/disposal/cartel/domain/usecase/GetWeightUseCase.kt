package com.disposal.cartel.domain.usecase

import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.data.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeightUseCase @Inject constructor(
    private val repository: WeightRepository
) {
    operator fun invoke(): Flow<WeightReading> {
        return repository.getWeightStream()
    }
}
