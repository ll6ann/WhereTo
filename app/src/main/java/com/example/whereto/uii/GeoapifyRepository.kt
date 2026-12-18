
package com.example.whereto.uii

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PlaceResult(
    val name: String,
    val address: String,
    val distance: Int
)

data class CityCoordinates(
    val latitude: Double,
    val longitude: Double
)

object GeoapifyRepository {

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }

    private fun request(urlString: String): String {
        val connection =
            URL(urlString).openConnection() as HttpURLConnection

        try {
            connection.connectTimeout = 10000
            connection.readTimeout = 20000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")

            val code = connection.responseCode

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (code !in 200..299) {
                throw Exception(
                    "Geoapify HTTP $code: ${response.take(300)}"
                )
            }

            return response

        } finally {
            connection.disconnect()
        }
    }

    suspend fun findCity(
        city: String
    ): Result<CityCoordinates> = withContext(Dispatchers.IO) {

        runCatching {
            require(city.isNotBlank()) {
                "Введи название города"
            }

            val url =
                "https://api.geoapify.com/v1/geocode/search" +
                        "?text=${encode(city.trim())}" +
                        "&format=json" +
                        "&limit=1" +
                        "&lang=ru" +
                        "&apiKey=${GeoapifyConfig.API_KEY}"

            val json = JSONObject(request(url))

            val results = json.optJSONArray("results")
                ?: throw Exception("Не удалось получить координаты города")

            if (results.length() == 0) {
                throw Exception("Город не найден. Проверь название.")
            }

            val result = results.getJSONObject(0)

            CityCoordinates(
                latitude = result.getDouble("lat"),
                longitude = result.getDouble("lon")
            )
        }
    }

    suspend fun searchPlaces(
        categories: List<String>,
        latitude: Double,
        longitude: Double,
        radius: Int = 15000,
        limit: Int = 40
    ): Result<List<PlaceResult>> = withContext(Dispatchers.IO) {

        runCatching {
            require(categories.isNotEmpty()) {
                "Не выбраны категории поиска"
            }

            require(latitude in -90.0..90.0) {
                "Некорректная широта"
            }

            require(longitude in -180.0..180.0) {
                "Некорректная долгота"
            }

            require(GeoapifyConfig.API_KEY.isNotBlank()) {
                "Не найден API-ключ Geoapify"
            }

            val safeRadius = radius.coerceIn(500, 50000)
            val safeLimit = limit.coerceIn(1, 100)

            val categoryString = encode(
                categories.distinct().joinToString(",")
            )

            val url =
                "https://api.geoapify.com/v2/places" +
                        "?categories=$categoryString" +
                        "&filter=circle:$longitude,$latitude,$safeRadius" +
                        "&limit=$safeLimit" +
                        "&lang=ru" +
                        "&apiKey=${GeoapifyConfig.API_KEY}"

            val json = JSONObject(request(url))

            val features = json.optJSONArray("features")
                ?: throw Exception("Geoapify не вернул список мест")

            val places = mutableListOf<PlaceResult>()
            val usedPlaces = mutableSetOf<String>()

            for (i in 0 until features.length()) {

                val properties = features
                    .optJSONObject(i)
                    ?.optJSONObject("properties")
                    ?: continue

                val name = properties.optString("name")
                    .trim()
                    .ifBlank {
                        properties.optJSONObject("datasource")
                            ?.optJSONObject("raw")
                            ?.optString("name")
                            .orEmpty()
                            .trim()
                    }

                val address = properties
                    .optString("formatted")
                    .trim()

                if (name.isBlank() || address.isBlank()) {
                    continue
                }

                val key = "${name.lowercase()}_${address.lowercase()}"

                if (usedPlaces.add(key)) {
                    places.add(
                        PlaceResult(
                            name = name,
                            address = address,
                            distance = properties.optInt("distance", 0)
                        )
                    )
                }
            }

            places.sortedBy { it.distance }.take(safeLimit)
        }
    }
}
