package com.upchiapas.kt_demohilt.features.explorer.data.datasources.local.mapper

import com.upchiapas.kt_demohilt.features.explorer.domain.entities.Route
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.RouteStatus
import com.upchiapas.kt_demohilt.features.explorer.domain.entities.SavedPlace
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalMappersTest {

    @Test
    fun `savedPlace round trips through entity`() {
        val place = SavedPlace(
            id = 7,
            name = "Mirador",
            note = "Vista hermosa",
            latitude = 16.75,
            longitude = -93.1,
            photoUri = "file:///tmp/x.jpg",
            createdAt = 123456789L,
        )
        assertEquals(place, place.toEntity().toDomain())
    }

    @Test
    fun `route status round trips through entity`() {
        val route = Route(
            id = 3,
            startTime = 1000L,
            endTime = 2000L,
            totalSteps = 500,
            totalDistanceMeters = 1234.5f,
            status = RouteStatus.PAUSED,
        )
        assertEquals(route, route.toEntity().toDomain())
    }
}
