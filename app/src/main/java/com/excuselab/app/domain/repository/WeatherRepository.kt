package com.excuselab.app.domain.repository

interface WeatherRepository {
    /** Current air temperature in °C at the given point. Throws on network or server errors. */
    suspend fun currentTemperature(latitude: Double, longitude: Double): Double
}
