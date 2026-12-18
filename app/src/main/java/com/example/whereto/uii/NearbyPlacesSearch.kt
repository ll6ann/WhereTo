
package com.example.whereto.uii

import android.content.Context

object NearbyPlacesSearch {

    suspend fun search(
        context: Context,
        mood: String,
        city: String = ""
    ): Result<List<PlaceResult>> {

        val categories = when (mood) {
            "Романтика" -> listOf(
                "catering.restaurant",
                "catering.cafe",
                "leisure.park",
                "entertainment.cinema"
            )

            "С друзьями" -> listOf(
                "catering",
                "entertainment",
                "leisure"
            )

            "Приключения" -> listOf(
                "entertainment",
                "tourism",
                "leisure"
            )

            "Спокойствие" -> listOf(
                "catering.cafe",
                "leisure.park",
                "natural"
            )

            "Культура" -> listOf(
                "entertainment.museum",
                "tourism.attraction",
                "heritage"
            )

            else -> listOf(
                "catering",
                "entertainment",
                "leisure",
                "tourism"
            )
        }

        val coordinates = if (city.isNotBlank()) {
            val cityResult = GeoapifyRepository.findCity(city)

            if (cityResult.isFailure) {
                return Result.failure(
                    cityResult.exceptionOrNull()
                        ?: Exception("Не удалось найти город")
                )
            }

            cityResult.getOrThrow()
        } else {
            val locationResult =
                DeviceLocationRepository.getCurrentLocation(context)

            if (locationResult.isFailure) {
                return Result.failure(
                    locationResult.exceptionOrNull()
                        ?: Exception("Не удалось определить местоположение")
                )
            }

            val location = locationResult.getOrThrow()

            CityCoordinates(
                latitude = location.latitude,
                longitude = location.longitude
            )
        }

        return GeoapifyRepository.searchPlaces(
            categories = categories,
            latitude = coordinates.latitude,
            longitude = coordinates.longitude,
            radius = 15000,
            limit = 20
        )
    }
}
