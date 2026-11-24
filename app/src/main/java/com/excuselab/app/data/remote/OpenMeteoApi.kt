package com.excuselab.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m",
    ): ForecastResponse
}

@Serializable
data class ForecastResponse(val current: CurrentWeather? = null)

@Serializable
data class CurrentWeather(
    @SerialName("temperature_2m") val temperatureCelsius: Double? = null,
)
