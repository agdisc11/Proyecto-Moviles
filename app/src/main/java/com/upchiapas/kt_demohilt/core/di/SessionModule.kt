package com.upchiapas.kt_demohilt.core.di

import com.upchiapas.kt_demohilt.core.session.DataStoreSessionManager
import com.upchiapas.kt_demohilt.core.session.SessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {

    @Binds
    abstract fun bindSessionManager(
        impl: DataStoreSessionManager,
    ): SessionManager
}
