package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.SavedPlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPlaceDao {

    @Query("SELECT * FROM saved_places ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedPlaceEntity>>

    @Insert
    suspend fun insert(place: SavedPlaceEntity): Long

    @Query("SELECT * FROM saved_places WHERE remoteId IS NULL")
    suspend fun getUnsynced(): List<SavedPlaceEntity>

    @Query("UPDATE saved_places SET remoteId = :remoteId WHERE id = :id")
    suspend fun setRemoteId(id: Long, remoteId: Long)

    @Query("SELECT remoteId FROM saved_places WHERE remoteId IS NOT NULL")
    suspend fun getRemoteIds(): List<Long>

    @Query("DELETE FROM saved_places")
    suspend fun deleteAll()
}
