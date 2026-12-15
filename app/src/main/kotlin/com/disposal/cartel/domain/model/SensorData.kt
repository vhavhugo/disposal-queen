package com.disposal.cartel.domain.model

data class SensorData(
    val weight: Double?,
    val temperature: Double?,
    val current: Double?,
    val isVibrating: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val temperatureError: String? = null,
    val currentError: String? = null,
)
