package com.upchiapas.kt_demohilt.features.explorer.domain.entities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoPointTest {

    @Test
    fun `same point has zero distance`() {
        val point = GeoPoint(16.7516, -93.1029)
        assertEquals(0f, point.distanceMetersTo(point))
    }

    @Test
    fun `distance is symmetric`() {
        val a = GeoPoint(16.7516, -93.1029)
        val b = GeoPoint(16.7520, -93.1020)
        assertEquals(a.distanceMetersTo(b), b.distanceMetersTo(a), 0.01f)
    }

    @Test
    fun `one degree of latitude is about 111 km`() {
        val a = GeoPoint(16.0, -93.0)
        val b = GeoPoint(17.0, -93.0)
        val distance = a.distanceMetersTo(b)
        assertTrue("distancia = $distance", distance in 110_000f..112_000f)
    }
}
