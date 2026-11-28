package com.upchiapas.kt_demohilt.core.hardware.location

import android.app.Application
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.any
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LocationDataSourceImplTest {

    @Test
    fun `getCurrentLocation resumes with the current location`() = runBlocking {
        val client = mock(FusedLocationProviderClient::class.java)
        val callbackDeferred = CompletableDeferred<LocationCallback>()
        doAnswer { invocation ->
            callbackDeferred.complete(invocation.getArgument<LocationCallback>(1))
            null
        }.`when`(client).requestLocationUpdates(
            any(LocationRequest::class.java),
            any(LocationCallback::class.java),
            any(Looper::class.java),
        )

        val dataSource = LocationDataSourceImpl(client)
        val resultDeferred = async { dataSource.getCurrentLocation() }

        val callback = withTimeout(5_000) { callbackDeferred.await() }

        val location = Location("gps").apply {
            latitude = 16.7516
            longitude = -93.1029
            accuracy = 5f
            speed = 1.5f
            time = 1_000L
        }
        callback.onLocationResult(LocationResult.create(listOf(location)))

        val result = withTimeout(5_000) { resultDeferred.await() }
        val point = result.getOrThrow()
        assertEquals(16.7516, point.latitude, 0.0001)
        assertEquals(-93.1029, point.longitude, 0.0001)
    }
}
