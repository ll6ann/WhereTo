
package com.example.whereto.uii

import android.content.Context

object NearbyPlacesSearch {

    suspend fun search(
        context: Context,
        mood: String,
        city: String = ""
    ): Result<List<PlaceResult>> {

        val categories = when (mood.trim()) {

            "Романтика" -> listOf(
                "catering.restaurant",
                "catering.cafe",
                "leisure.park",
                "entertainment.cinema",
                "accommodation.hotel"
            )

            "С друзьями" -> listOf(
                "catering.restaurant",
                "catering.cafe",
                "catering.bar",
                "catering.pub",
                "entertainment.bowling_alley",
                "entertainment.amusement_arcade",
                "entertainment.escape_game",
                "leisure.playground"
            )

            "Приключения" -> listOf(
                "entertainment.activity_park",
                "entertainment.activity_park.climbing",
                "entertainment.activity_park.trampoline",
                "entertainment.escape_game",
                "entertainment.flying_fox",
                "entertainment.water_park",
                "sport.horse_riding",
                "ski",
                "beach",
                "tourism.attraction"
            )

            "Спокойствие" -> listOf(
                "catering.cafe",
                "leisure.park",
                "leisure.spa",
                "leisure.spa.sauna",
                "beach",
                "accommodation.hotel"
            )

            "Культура" -> listOf(
                "entertainment.museum",
                "entertainment.culture.gallery",
                "entertainment.culture.theatre",
                "tourism.attraction",
                "tourism.sights",
                "building.historic",
                "education.library"
            )

            else -> listOf(
                "catering.restaurant",
                "catering.cafe",
                "entertainment",
                "leisure.park",
                "tourism.attraction",
                "accommodation.hotel"
            )
        }

        val coordinates = if (city.isNotBlank()) {

            GeoapifyRepository.findCity(city).getOrElse {
                return Result.failure(it)
            }

        } else {

            val location = DeviceLocationRepository
                .getCurrentLocation(context)
                .getOrElse {
                    return Result.failure(it)
                }

            CityCoordinates(
                latitude = location.latitude,
                longitude = location.longitude
            )
        }

        return GeoapifyRepository.searchPlaces(
            categories = categories,
            latitude = coordinates.latitude,
            longitude = coordinates.longitude,
            radius = 5000,
            limit = 20
        )
    }
}
