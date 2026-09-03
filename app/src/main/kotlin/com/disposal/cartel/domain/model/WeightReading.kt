package com.disposal.cartel.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WeightReading(
    @PrimaryKey val id: String,
    val truckId: String,
    val lastLoad: Double,
    val netWeight: Double,
    val grossWeight: Double,
    val tare: Double,
    val timestamp: Long,
    val status: WeightStatus,
    val isZeroed: Boolean = false
)

enum class WeightStatus {
    STABLE,
    UNSTABLE,
    ERROR,
    OFFLINE
}
