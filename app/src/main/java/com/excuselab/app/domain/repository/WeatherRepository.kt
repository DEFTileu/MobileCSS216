package com.excuselab.app.domain.repository

interface WeatherRepository {
    suspend fun currentTemperature(latitude: Double, longitude: Double): Double?
}
