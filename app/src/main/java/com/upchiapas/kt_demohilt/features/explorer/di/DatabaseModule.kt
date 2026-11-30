package com.upchiapas.kt_demohilt.features.explorer.di

import android.content.Context
import androidx.room.Room
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.AppDatabase
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.OfferDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RouteDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RoutePointDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.SavedPlaceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "andara.db")
            // MVP: al cambiar el esquema se recrea la base local (los datos viven en la API).
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideRouteDao(db: AppDatabase): RouteDao = db.routeDao()

    @Provides
    fun provideRoutePointDao(db: AppDatabase): RoutePointDao = db.routePointDao()

    @Provides
    fun provideSavedPlaceDao(db: AppDatabase): SavedPlaceDao = db.savedPlaceDao()

    @Provides
    fun provideOfferDao(db: AppDatabase): OfferDao = db.offerDao()
}
