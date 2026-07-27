package com.disposal.cartel.di

import com.disposal.cartel.data.remote.mqtt.MqttClient
import com.disposal.cartel.data.remote.mqtt.MqttClientImpl
import com.disposal.cartel.data.repository.SensorRepository
import com.disposal.cartel.data.repository.SensorRepositoryImpl
import com.disposal.cartel.data.repository.WeightRepository
import com.disposal.cartel.data.repository.WeightRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWeightRepository(
        weightRepositoryImpl: WeightRepositoryImpl
    ): WeightRepository

    @Binds
    @Singleton
    abstract fun bindSensorRepository(
        sensorRepositoryImpl: SensorRepositoryImpl
    ): SensorRepository

    @Binds
    @Singleton
    abstract fun bindMqttClient(
        mqttClientImpl: MqttClientImpl
    ): MqttClient
}
