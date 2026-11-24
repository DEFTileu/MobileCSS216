package com.excuselab.app.testing

import com.excuselab.app.domain.repository.WeatherRepository
import java.io.IOException

class FakeWeatherRepository(
    private val celsius: Double = 5.0,
    private val fail: Boolean = false,
) : WeatherRepository {
    override suspend fun currentTemperature(latitude: Double, longitude: Double): Double =
        if (fail) throw IOException("offline") else celsius
}
