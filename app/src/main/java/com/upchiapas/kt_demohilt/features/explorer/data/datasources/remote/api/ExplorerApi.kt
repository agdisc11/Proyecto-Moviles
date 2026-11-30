package com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.api

import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.OfferDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.PlaceDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.PlaceRequestDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.RouteDto
import com.upchiapas.kt_demohilt.features.explorer.data.datasources.remote.models.RouteRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Endpoints del rol Explorer (el token viaja con AuthInterceptor). */
interface ExplorerApi {

    @GET("offers")
    suspend fun getOffers(): List<OfferDto>

    @POST("offers/{id}/views")
    suspend fun registerView(@Path("id") id: Long)

    @GET("routes")
    suspend fun getRoutes(): List<RouteDto>

    @GET("routes/{id}")
    suspend fun getRoute(@Path("id") id: Long): RouteDto

    @POST("routes")
    suspend fun createRoute(@Body body: RouteRequestDto): RouteDto

    @GET("places")
    suspend fun getPlaces(): List<PlaceDto>

    @POST("places")
    suspend fun createPlace(@Body body: PlaceRequestDto): PlaceDto
}
