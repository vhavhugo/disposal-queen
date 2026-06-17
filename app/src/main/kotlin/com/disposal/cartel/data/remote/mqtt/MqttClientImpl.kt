package com.disposal.cartel.data.remote.mqtt

import android.content.Context
import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.model.WeightStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient as PahoMqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MqttClientImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : MqttClient {

    private var client: PahoMqttClient? = null
    private val _weightUpdates = MutableSharedFlow<WeightReading>(extraBufferCapacity = 64)
    private val _connectionStatus = MutableStateFlow(MqttConnectionStatus.DISCONNECTED)

    override fun connect(config: MqttConfig) {
        if (_connectionStatus.value == MqttConnectionStatus.CONNECTED || 
            _connectionStatus.value == MqttConnectionStatus.CONNECTING) return

        _connectionStatus.value = MqttConnectionStatus.CONNECTING
        
        try {
            val persistence = MemoryPersistence()
            client = PahoMqttClient(config.brokerUri, config.clientId, persistence)
            
            val options = MqttConnectOptions().apply {
                isCleanSession = config.isCleanSession
                connectionTimeout = config.connectionTimeout
                keepAliveInterval = config.keepAliveInterval
                isAutomaticReconnect = true
            }

            client?.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    _connectionStatus.value = MqttConnectionStatus.CONNECTED
                    Timber.d("MQTT Connected to $serverURI (reconnect: $reconnect)")
                }

                override fun connectionLost(cause: Throwable?) {
                    _connectionStatus.value = MqttConnectionStatus.DISCONNECTED
                    Timber.e(cause, "MQTT Connection lost")
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = message?.payload?.let { String(it) } ?: return
                    try {
                        val weight = parseWeightJson(payload)
                        _weightUpdates.tryEmit(weight)
                    } catch (e: Exception) {
                        Timber.e(e, "Error parsing weight JSON from topic: $topic")
                    }
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            client?.connect(options)
        } catch (e: Exception) {
            _connectionStatus.value = MqttConnectionStatus.ERROR
            Timber.e(e, "Error connecting to MQTT broker")
        }
    }

    override fun disconnect() {
        try {
            client?.disconnect()
            _connectionStatus.value = MqttConnectionStatus.DISCONNECTED
        } catch (e: Exception) {
            Timber.e(e, "Error disconnecting MQTT")
        }
    }

    override fun subscribe(topic: String) {
        try {
            client?.subscribe(topic, 1) // QoS 1
            Timber.d("Subscribed to topic: $topic")
        } catch (e: Exception) {
            Timber.e(e, "Error subscribing to topic: $topic")
        }
    }

    override fun getWeightUpdates(): Flow<WeightReading> = _weightUpdates.asSharedFlow()

    override fun getConnectionStatus(): Flow<MqttConnectionStatus> = _connectionStatus.asStateFlow()

    override fun publish(topic: String, message: String) {
        try {
            if (client?.isConnected == true) {
                val mqttMessage = MqttMessage(message.toByteArray()).apply {
                    qos = 1 // QoS 1 as requested
                }
                client?.publish(topic, mqttMessage)
            } else {
                Timber.w("MQTT not connected, cannot publish to $topic")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error publishing message to topic: $topic")
        }
    }

    private fun parseWeightJson(json: String): WeightReading {
        val obj = JSONObject(json)
        return WeightReading(
            id = obj.optString("id", "N/A"),
            truckId = obj.optString("truckId", "N/A"),
            lastLoad = obj.optDouble("lastLoad", 0.0),
            netWeight = obj.optDouble("netWeight", 0.0),
            grossWeight = obj.optDouble("grossWeight", 0.0),
            tare = obj.optDouble("tare", 0.0),
            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
            status = try {
                WeightStatus.valueOf(obj.optString("status", "STABLE"))
            } catch (e: Exception) {
                WeightStatus.STABLE
            },
            isZeroed = obj.optBoolean("isZeroed", false)
        )
    }
}
