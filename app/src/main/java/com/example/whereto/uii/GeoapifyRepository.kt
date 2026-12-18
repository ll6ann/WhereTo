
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

    suspend fun findCity(city: String): Result<CityCoordinates> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(city.isNotBlank()) {
                    "Введи название города"
                }

                val encodedCity = URLEncoder.encode(city.trim(), "UTF-8")

                val url = URL(
                    "https://api.geoapify.com/v1/geocode/search" +
                            "?text=$encodedCity" +
                            "&format=json" +
                            "&limit=1" +
                            "&apiKey=${GeoapifyConfig.API_KEY}"
                )

                val connection = url.openConnection() as HttpURLConnection

                try {
                    connection.connectTimeout = 30000
                    connection.readTimeout = 30000
                    connection.requestMethod = "GET"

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
                        throw Exception("Geoapify HTTP $code: ${response.take(300)}")
                    }

                    val json = JSONObject(response)

                    val result = when {
                        json.has("results") ->
                            json.getJSONArray("results").optJSONObject(0)

                        json.has("features") ->
                            json.getJSONArray("features")
                                .optJSONObject(0)
                                ?.optJSONObject("properties")

                        else -> null
                    } ?: throw Exception(
                        "Город не найден или неверный ответ: ${response.take(300)}"
                    )

                    CityCoordinates(
                        latitude = result.getDouble("lat"),
                        longitude = result.getDouble("lon")
                    )
                } finally {
                    connection.disconnect()
                }
            }
        }

    suspend fun searchPlaces(
        categories: List<String>,
        latitude: Double,
        longitude: Double,
        radius: Int = 5000,
        limit: Int = 20
    ): Result<List<PlaceResult>> = withContext(Dispatchers.IO) {

        runCatching {
            val encodedCategories = URLEncoder.encode(
                categories.joinToString(","),
                "UTF-8"
            )

            val url = URL(
                "https://api.geoapify.com/v2/places" +
                        "?categories=$encodedCategories" +
                        "&filter=circle:$longitude,$latitude,$radius" +
                        "&limit=$limit" +
                        "&apiKey=${GeoapifyConfig.API_KEY}"
            )

            val connection = url.openConnection() as HttpURLConnection

            try {
                connection.connectTimeout = 30000
                connection.readTimeout = 30000
                connection.requestMethod = "GET"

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
                    throw Exception("Geoapify HTTP $code: ${response.take(300)}")
                }

                val features = JSONObject(response).getJSONArray("features")
                val places = mutableListOf<PlaceResult>()

                for (i in 0 until features.length()) {
                    val properties = features
                        .getJSONObject(i)
                        .getJSONObject("properties")

                    places.add(
                        PlaceResult(
                            name = properties.optString(
                                "name",
                                "Место без названия"
                            ),
                            address = properties.optString(
                                "formatted",
                                "Адрес не указан"
                            ),
                            distance = properties.optInt("distance", 0)
                        )
                    )
                }

                places
            } finally {
                connection.disconnect()
            }
        }
    }
}
