package com.disposal.cartel.domain.usecase

import com.disposal.cartel.data.repository.WeightRepository
import javax.inject.Inject

class ZeroTruckUseCase @Inject constructor(
    private val repository: WeightRepository
) {
    suspend operator fun invoke(truckId: String) {
        repository.zeroTruck(truckId)
    }
}
