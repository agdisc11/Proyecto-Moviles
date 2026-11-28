package com.upchiapas.kt_demohilt.features.businesspartner.data.repositories

import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.OfferDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper.toDomain
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper.toEntity
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class PartnerRepositoryImpl @Inject constructor(
    private val offerDao: OfferDao,
) : PartnerRepository {

    override suspend fun createOffer(offer: Offer): Result<Offer> = try {
        val id = offerDao.insert(offer.toEntity())
        Result.success(offer.copy(id = id))
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun observeOffers(): Flow<List<Offer>> =
        offerDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeMetrics(): Flow<PartnerMetrics> =
        offerDao.observeAll().map { list ->
            // TODO: vistas reales desde el backend; por ahora 0.
            PartnerMetrics(totalOffers = list.size, totalViews = 0L)
        }
}
