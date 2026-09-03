package com.disposal.cartel.domain.model

data class SmartNodeData(
    val nodeId: String,
    val batteryLevel: Int, // 0-100
    val signalStrength: Int, // dBm
    val isOnline: Boolean,
    val lastUpdate: Long,
    val sensors: List<SensorStatus>
)

data class SensorStatus(
    val sensorId: String,
    val value: Double,
    val isHealthy: Boolean
)
