package com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories

import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import kotlinx.coroutines.flow.Flow

interface PartnerRepository {

    /** Publica la oferta y, si hay foto (Uri local), la sube a la API. */
    suspend fun createOffer(offer: Offer, photoUri: String? = null): Result<Offer>

    fun observeOffers(): Flow<List<Offer>>

    fun observeMetrics(): Flow<PartnerMetrics>

    /** Descarga ofertas propias y métricas de la API (Room queda como caché). */
    suspend fun refresh(): Result<Unit>
}
