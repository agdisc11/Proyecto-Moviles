package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RoutePointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutePointDao {

    @Query("SELECT * FROM route_points WHERE routeId = :routeId ORDER BY timestampMillis ASC")
    fun observeByRoute(routeId: Long): Flow<List<RoutePointEntity>>

    @Query("SELECT * FROM route_points WHERE routeId = :routeId ORDER BY timestampMillis ASC")
    suspend fun getByRoute(routeId: Long): List<RoutePointEntity>

    @Insert
    suspend fun insert(point: RoutePointEntity)

    @Insert
    suspend fun insertAll(points: List<RoutePointEntity>)
}
