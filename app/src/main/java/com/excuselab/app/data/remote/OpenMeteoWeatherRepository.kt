package com.excuselab.app.data.remote

import com.excuselab.app.domain.repository.WeatherRepository
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Reads the weather from open-meteo.com, which needs no API key. */
class OpenMeteoWeatherRepository : WeatherRepository {

    override suspend fun currentTemperature(latitude: Double, longitude: Double): Double =
        withContext(Dispatchers.IO) {
            val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m")
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                check(connection.responseCode == HttpURLConnection.HTTP_OK) { "Weather request failed: ${connection.responseCode}" }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body).getJSONObject("current").getDouble("temperature_2m")
            } finally {
                connection.disconnect()
            }
        }
}
