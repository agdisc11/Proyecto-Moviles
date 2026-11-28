package com.upchiapas.kt_demohilt.features.explorer.di

import com.upchiapas.kt_demohilt.features.explorer.data.repositories.ExplorerRepositoryImpl
import com.upchiapas.kt_demohilt.features.explorer.domain.repositories.ExplorerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ExplorerRepositoryModule {

    @Binds
    abstract fun bindExplorerRepository(
        impl: ExplorerRepositoryImpl,
    ): ExplorerRepository
}
