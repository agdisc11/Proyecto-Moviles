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
}
