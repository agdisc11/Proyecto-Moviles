package com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories

import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import kotlinx.coroutines.flow.Flow

interface PartnerRepository {

    suspend fun createOffer(offer: Offer): Result<Offer>

    fun observeOffers(): Flow<List<Offer>>

    fun observeMetrics(): Flow<PartnerMetrics>

    /** Descarga ofertas propias y métricas de la API (Room queda como caché). */
    suspend fun refresh(): Result<Unit>
}
