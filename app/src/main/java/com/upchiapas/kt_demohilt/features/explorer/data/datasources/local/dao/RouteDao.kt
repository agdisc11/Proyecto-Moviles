package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.RouteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {

    @Query("SELECT * FROM routes ORDER BY startTime DESC")
    fun observeAll(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE status IN ('ACTIVE','PAUSED') ORDER BY startTime DESC LIMIT 1")
    fun observeActive(): Flow<RouteEntity?>

    @Query("SELECT * FROM routes WHERE id = :id")
    suspend fun getById(id: Long): RouteEntity?

    @Insert
    suspend fun insert(route: RouteEntity): Long

    @Update
    suspend fun update(route: RouteEntity)

    /** Recorridos terminados que aún no se suben a la API. */
    @Query("SELECT * FROM routes WHERE status = 'COMPLETED' AND remoteId IS NULL")
    suspend fun getUnsynced(): List<RouteEntity>

    @Query("UPDATE routes SET remoteId = :remoteId WHERE id = :id")
    suspend fun setRemoteId(id: Long, remoteId: Long)

    @Query("SELECT remoteId FROM routes WHERE remoteId IS NOT NULL")
    suspend fun getRemoteIds(): List<Long>

    @Query("DELETE FROM routes")
    suspend fun deleteAll()
}
