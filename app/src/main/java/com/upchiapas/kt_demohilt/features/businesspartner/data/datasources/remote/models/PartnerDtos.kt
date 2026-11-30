package com.upchiapas.kt_demohilt.features.businesspartner.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class PartnerMetricsDto(
    val totalOffers: Int = 0,
    val activeOffers: Int = 0,
    val totalViews: Long = 0,
)
