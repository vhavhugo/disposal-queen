package com.disposal.cartel.data.remote.mqtt

data class MqttConfig(
    val brokerUri: String = "tcp://192.168.15.53:1883",
    val clientId: String = "cartel_client_${System.currentTimeMillis()}",
    val weightTopic: String = "cartel/weight/updates",
    val sensorTopic: String = "cartel/smartnode/data",
    val commandTopic: String = "cartel/weight/commands",
    val keepAliveInterval: Int = 60,
    val isCleanSession: Boolean = true,
    val connectionTimeout: Int = 30
)
