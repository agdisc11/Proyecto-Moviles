package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.OfferDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RouteDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.RoutePointDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.SavedPlaceDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.OfferEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RouteEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RoutePointEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.SavedPlaceEntity

@Database(
    entities = [
        SavedPlaceEntity::class,
        RouteEntity::class,
        RoutePointEntity::class,
        OfferEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routeDao(): RouteDao
    abstract fun routePointDao(): RoutePointDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun offerDao(): OfferDao
}
