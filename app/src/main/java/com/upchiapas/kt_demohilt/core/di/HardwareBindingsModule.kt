package com.upchiapas.kt_demohilt.core.di

import com.upchiapas.kt_demohilt.core.hardware.actuator.HapticActuator
import com.upchiapas.kt_demohilt.core.hardware.actuator.HapticActuatorImpl
import com.upchiapas.kt_demohilt.core.hardware.actuator.SoundActuator
import com.upchiapas.kt_demohilt.core.hardware.actuator.SoundActuatorImpl
import com.upchiapas.kt_demohilt.core.hardware.camera.CameraDataSource
import com.upchiapas.kt_demohilt.core.hardware.camera.CameraDataSourceImpl
import com.upchiapas.kt_demohilt.core.hardware.location.LocationDataSource
import com.upchiapas.kt_demohilt.core.hardware.location.LocationDataSourceImpl
import com.upchiapas.kt_demohilt.core.hardware.sensor.SensorDataSource
import com.upchiapas.kt_demohilt.core.hardware.sensor.SensorDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareBindingsModule {

    @Binds
    abstract fun bindLocationDataSource(
        impl: LocationDataSourceImpl,
    ): LocationDataSource

    @Binds
    abstract fun bindSensorDataSource(
        impl: SensorDataSourceImpl,
    ): SensorDataSource

    @Binds
    abstract fun bindCameraDataSource(
        impl: CameraDataSourceImpl,
    ): CameraDataSource

    @Binds
    abstract fun bindHapticActuator(
        impl: HapticActuatorImpl,
    ): HapticActuator

    @Binds
    abstract fun bindSoundActuator(
        impl: SoundActuatorImpl,
    ): SoundActuator
}
