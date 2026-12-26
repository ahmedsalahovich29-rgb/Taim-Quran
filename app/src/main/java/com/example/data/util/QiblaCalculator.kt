package com.example.data.util

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Returns Qibla bearing in degrees clockwise from True North [0, 360).
     */
    fun calculateBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val brng = Math.toDegrees(atan2(y, x))
        return (brng + 360.0) % 360.0
    }

    /**
     * Returns great-circle distance to the Kaaba in kilometers.
     */
    fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
        return haversineKm(latitude, longitude, KAABA_LAT, KAABA_LON)
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return EARTH_RADIUS_KM * c
    }

    fun cardinalDirectionAr(bearing: Double): String = when {
        bearing >= 337.5 || bearing < 22.5 -> "شمال"
        bearing < 67.5 -> "شمال شرق"
        bearing < 112.5 -> "شرق"
        bearing < 157.5 -> "جنوب شرق"
        bearing < 202.5 -> "جنوب"
        bearing < 247.5 -> "جنوب غرب"
        bearing < 292.5 -> "غرب"
        else -> "شمال غرب"
    }
}
