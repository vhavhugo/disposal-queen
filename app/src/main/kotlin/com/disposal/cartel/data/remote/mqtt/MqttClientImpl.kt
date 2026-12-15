package com.disposal.cartel.data.remote.mqtt

import com.disposal.cartel.domain.model.SensorData
import com.disposal.cartel.domain.model.WeightReading
import com.disposal.cartel.domain.model.WeightStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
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

private const val MQTT_QOS_1 = 1
private const val BUFFER_CAPACITY_64 = 64

@Singleton
class MqttClientImpl @Inject constructor() : MqttClient {

    private var client: PahoMqttClient? = null
    private val _weightUpdates = MutableSharedFlow<WeightReading>(extraBufferCapacity = BUFFER_CAPACITY_64)
    private val _sensorUpdates = MutableSharedFlow<SensorData>(extraBufferCapacity = BUFFER_CAPACITY_64)
    private val _connectionStatus = MutableStateFlow(MqttConnectionStatus.DISCONNECTED)

    @Suppress("TooGenericExceptionCaught")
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
                    Timber.i("✅ MQTT Connected to $serverURI (reconnect: $reconnect)")
                    // Subscribe on connect
                    subscribe(config.weightTopic)
                    subscribe(config.sensorTopic)
                }

                override fun connectionLost(cause: Throwable?) {
                    _connectionStatus.value = MqttConnectionStatus.DISCONNECTED
                    Timber.e(cause, "❌ MQTT Connection lost")
                }

                @Suppress("TooGenericExceptionCaught")
                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = message?.payload?.let { String(it) } ?: return
                    Timber.d("📩 Message arrived on $topic: $payload")
                    try {
                        when (topic) {
                            config.weightTopic -> {
                                val weight = parseWeightJson(payload)
                                _weightUpdates.tryEmit(weight)
                            }
                            config.sensorTopic -> {
                                val sensorData = parseSensorJson(payload)
                                _sensorUpdates.tryEmit(sensorData)
                            }
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Error parsing JSON from topic: $topic")
                    }
                }

                @Suppress("EmptyFunctionBlock")
                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            client?.connect(options)
        } catch (e: Exception) {
            _connectionStatus.value = MqttConnectionStatus.ERROR
            Timber.e(e, "Error connecting to MQTT broker")
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override fun disconnect() {
        try {
            client?.disconnect()
            _connectionStatus.value = MqttConnectionStatus.DISCONNECTED
        } catch (e: Exception) {
            Timber.e(e, "Error disconnecting MQTT")
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override fun subscribe(topic: String) {
        if (client?.isConnected != true) {
            Timber.w("MQTT not connected, will subscribe to $topic when connection is established")
            return
        }
        try {
            client?.subscribe(topic, MQTT_QOS_1)
            Timber.d("Subscribed to topic: $topic")
        } catch (e: Exception) {
            Timber.e(e, "Error subscribing to topic: $topic")
        }
    }

    override fun getWeightUpdates(): Flow<WeightReading> = _weightUpdates.asSharedFlow()

    override fun getSensorUpdates(): Flow<SensorData> = _sensorUpdates.asSharedFlow()

    override fun getConnectionStatus(): Flow<MqttConnectionStatus> = _connectionStatus.asStateFlow()

    @Suppress("TooGenericExceptionCaught")
    override fun publish(topic: String, message: String) {
        try {
            if (client?.isConnected == true) {
                val mqttMessage = MqttMessage(message.toByteArray()).apply {
                    qos = MQTT_QOS_1
                }
                client?.publish(topic, mqttMessage)
                Timber.i("📤 Message published to $topic: $message")
            } else {
                Timber.w("MQTT not connected, cannot publish to $topic")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error publishing message to topic: $topic")
        }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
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

    @Suppress("TooGenericExceptionCaught")
    private fun parseSensorJson(json: String): SensorData {
        val obj = JSONObject(json)
        val temperature = obj.finiteDoubleOrNull("temperature")
        val current = obj.finiteDoubleOrNull("current")
        return SensorData(
            weight = obj.finiteDoubleOrNull("weight"),
            temperature = temperature,
            current = current,
            isVibrating = obj.optBoolean("isVibrating", false),
            timestamp = System.currentTimeMillis(),
            temperatureError = obj.errorOrNull("temperatureError", temperature, "Leitura de temperatura indisponível"),
            currentError = obj.errorOrNull("currentError", current, "Leitura de corrente indisponível"),
        )
    }

    private fun JSONObject.finiteDoubleOrNull(name: String): Double? =
        if (isNull(name)) null else optDouble(name).takeIf { it.isFinite() }

    private fun JSONObject.errorOrNull(name: String, value: Double?, fallback: String): String? = when {
        !isNull(name) -> optString(name)
        value == null -> fallback
        else -> null
    }
}
