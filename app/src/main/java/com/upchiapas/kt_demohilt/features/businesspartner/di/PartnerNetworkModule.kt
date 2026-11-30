package com.upchiapas.kt_demohilt.features.businesspartner.di

import com.upchiapas.kt_demohilt.core.di.AndaraRetrofit
import com.upchiapas.kt_demohilt.features.businesspartner.data.datasources.remote.api.PartnerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PartnerNetworkModule {

    @Provides
    @Singleton
    fun providePartnerApi(@AndaraRetrofit retrofit: Retrofit): PartnerApi =
        retrofit.create(PartnerApi::class.java)
}
