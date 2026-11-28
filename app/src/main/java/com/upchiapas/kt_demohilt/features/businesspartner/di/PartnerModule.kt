package com.upchiapas.kt_demohilt.features.businesspartner.di

import com.upchiapas.kt_demohilt.features.businesspartner.data.repositories.PartnerRepositoryImpl
import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PartnerRepositoryModule {

    @Binds
    abstract fun bindPartnerRepository(
        impl: PartnerRepositoryImpl,
    ): PartnerRepository
}
