package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.entities.OfferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfferDao {

    @Query("SELECT * FROM offers ORDER BY id DESC")
    fun observeAll(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE ownerId = :ownerId ORDER BY id DESC")
    fun observeByOwner(ownerId: String): Flow<List<OfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(offer: OfferEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(offers: List<OfferEntity>)

    @Query("DELETE FROM offers")
    suspend fun deleteAll()

    @Query("DELETE FROM offers WHERE ownerId = :ownerId")
    suspend fun deleteByOwner(ownerId: String)

    /** Caché: reemplaza las ofertas guardadas por las que devolvió la API. */
    @Transaction
    suspend fun replaceAll(offers: List<OfferEntity>) {
        deleteAll()
        upsertAll(offers)
    }

    @Transaction
    suspend fun replaceByOwner(ownerId: String, offers: List<OfferEntity>) {
        deleteByOwner(ownerId)
        upsertAll(offers)
    }
}
