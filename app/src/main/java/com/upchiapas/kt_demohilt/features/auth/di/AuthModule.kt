package com.upchiapas.kt_demohilt.features.auth.di

import com.upchiapas.kt_demohilt.core.di.AndaraRetrofit
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.kt_demohilt.features.auth.data.datasources.remote.api.DeviceApi
import com.upchiapas.kt_demohilt.features.auth.data.repositories.AuthRepositoryImpl
import com.upchiapas.kt_demohilt.features.auth.domain.repositories.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthNetworkModule {

    @Provides
    @Singleton
    fun provideAuthApi(@AndaraRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideDeviceApi(@AndaraRetrofit retrofit: Retrofit): DeviceApi =
        retrofit.create(DeviceApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRepositoryModule {

    @Binds
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl,
    ): AuthRepository
}
