package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.OfferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfferDao {

    @Query("SELECT * FROM offers")
    fun observeAll(): Flow<List<OfferEntity>>

    @Insert
    suspend fun insert(offer: OfferEntity): Long

    @Insert
    suspend fun insertAll(offers: List<OfferEntity>)
}
