package com.upchiapas.kt_demohilt.features.explorer.di

import com.upchiapas.kt_demohilt.core.di.AndaraRetrofit
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.api.ExplorerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ExplorerNetworkModule {

    @Provides
    @Singleton
    fun provideExplorerApi(@AndaraRetrofit retrofit: Retrofit): ExplorerApi =
        retrofit.create(ExplorerApi::class.java)
}
