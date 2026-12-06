package com.kopimap.app

import com.kopimap.app.util.LocationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationUtilsTest {

    @Test
    fun calculateDistanceKm_sameCoordinates_returnsZero() {
        val dist = LocationUtils.calculateDistanceKm(-6.2088, 106.8456, -6.2088, 106.8456)
        assertEquals(0.0, dist, 0.0001)
    }

    @Test
    fun calculateDistanceKm_jakartaPoints_returnsExpectedRange() {
        // Monas (-6.1754, 106.8272) ke Kemang (-6.2607, 106.8135) sekitar 9.6 km
        val dist = LocationUtils.calculateDistanceKm(-6.1754, 106.8272, -6.2607, 106.8135)
        assertTrue("Expected distance between 9 and 10.5 km, got $dist", dist in 9.0..10.5)
    }

    @Test
    fun formatDistance_metersAndKilometers() {
        assertEquals("450 m", LocationUtils.formatDistance(0.45))
        assertTrue(LocationUtils.formatDistance(2.34).contains("km"))
    }
}
