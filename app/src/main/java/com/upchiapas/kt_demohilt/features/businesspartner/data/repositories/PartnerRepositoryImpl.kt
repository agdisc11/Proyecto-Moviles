package com.upchiapas.kt_demohilt.features.businesspartner.data.repositories

import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import com.upchiapas.kt_demohilt.core.media.ImageCompressor
import com.upchiapas.kt_demohilt.core.session.SessionManager
import com.upchiapas.kt_demohilt.features.businesspartner.data.datasources.remote.api.PartnerApi
import com.upchiapas.kt_demohilt.features.businesspartner.domain.entities.PartnerMetrics
import com.upchiapas.kt_demohilt.features.businesspartner.domain.repositories.PartnerRepository
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.dao.OfferDao
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper.toDomain
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.mapper.toEntity
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.OfferRequestDto
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Offer
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@Singleton
class PartnerRepositoryImpl @Inject constructor(
    private val offerDao: OfferDao,
    private val partnerApi: PartnerApi,
    private val sessionManager: SessionManager,
    private val imageCompressor: ImageCompressor,
) : PartnerRepository {

    private val metrics = MutableStateFlow(PartnerMetrics(totalOffers = 0, totalViews = 0L))

    override suspend fun createOffer(offer: Offer, photoUri: String?): Result<Offer> = runCatching {
        var created = partnerApi.createOffer(
            OfferRequestDto(offer.businessName, offer.title, offer.description, offer.latitude, offer.longitude, offer.radiusMeters),
        )
        if (photoUri != null) {
            val jpeg = imageCompressor.toJpeg(photoUri)
            val part = MultipartBody.Part.createFormData(
                "photo", "local.jpg", jpeg.toRequestBody("image/jpeg".toMediaType()),
            )
            created = partnerApi.uploadPhoto(created.id, part)
        }
        offerDao.upsert(created.toEntity())
        refresh()
        created.toEntity().toDomain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeOffers(): Flow<List<Offer>> =
        sessionManager.session.map { it?.userId.orEmpty() }
            .flatMapLatest { owner -> offerDao.observeByOwner(owner) }
            .map { list -> list.map { it.toDomain() } }

    override fun observeMetrics(): Flow<PartnerMetrics> = metrics.asStateFlow()

    /** Caché en Room de las ofertas del negocio + métricas reales de la API. */
    override suspend fun refresh(): Result<Unit> = runCatching {
        val owner = sessionManager.session.first()?.userId ?: return@runCatching
        offerDao.replaceByOwner(owner, partnerApi.getMyOffers().map { it.toEntity() })
        val m = partnerApi.getMetrics()
        metrics.value = PartnerMetrics(totalOffers = m.totalOffers, totalViews = m.totalViews)
    }
}
