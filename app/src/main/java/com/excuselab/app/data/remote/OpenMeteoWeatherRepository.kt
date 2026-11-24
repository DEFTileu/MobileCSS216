package com.excuselab.app.data.remote

import com.excuselab.app.domain.repository.WeatherRepository

class OpenMeteoWeatherRepository(
    private val api: OpenMeteoApi,
) : WeatherRepository {
    override suspend fun currentTemperature(latitude: Double, longitude: Double): Double? =
        api.forecast(latitude, longitude).current?.temperatureCelsius
}
