package com.upchiapas.kt_demohilt.features.businesspartner.data.datasources.remote.api

import com.upchiapas.kt_demohilt.features.businesspartner.data.datasources.remote.models.PartnerMetricsDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.OfferDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.OfferRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Endpoints del rol Business Partner. */
interface PartnerApi {

    @GET("offers/mine")
    suspend fun getMyOffers(): List<OfferDto>

    @POST("offers")
    suspend fun createOffer(@Body body: OfferRequestDto): OfferDto

    @GET("partner/metrics")
    suspend fun getMetrics(): PartnerMetricsDto
}
