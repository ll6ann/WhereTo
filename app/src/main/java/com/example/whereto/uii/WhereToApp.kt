
package com.example.whereto.uii

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

@Composable
fun WhereToApp(onLogout: () -> Unit) {
    var page by remember { mutableStateOf("home") }
    var selectedMood by remember { mutableStateOf("Романтика") }
    var city by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("До 3000 ₽") }
    var duration by remember { mutableStateOf("Весь день") }
    var selectedPlan by remember { mutableStateOf<PlanItem?>(null) }
    var favorites by remember { mutableStateOf<Set<String>>(emptySet()) }
    var favoritePlaces by remember { mutableStateOf(listOf<PlaceResult>()) }
    var selectedFavoritePlace by remember { mutableStateOf<PlaceResult?>(null) }
    var useLocation by remember { mutableStateOf(false) }

    val plans = remember(selectedMood) {
        listOf(
            PlanItem(
                "Прогулка и уютное кафе",
                "Спокойный отдых",
                "Неспешная прогулка, красивые места и чашка любимого напитка.",
                "2–3 часа", "До 1500 ₽", "Рядом с вами",
                Icons.Outlined.LocalCafe
            ),
            PlanItem(
                "Маленькое приключение",
                "Новые впечатления",
                "Исследуйте интересные места и откройте что-нибудь новое.",
                "3–4 часа", "До 2500 ₽", "В вашем городе",
                Icons.Outlined.Explore
            ),
            PlanItem(
                "Вечер впечатлений",
                "Отдых и развлечения",
                "Подходящий вариант для приятного вечера и новых эмоций.",
                "2–3 часа", "До 3000 ₽", "В вашем городе",
                Icons.Outlined.Nightlife
            )
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (page) {
            "home" -> HomePage(
                onMood = {
                    selectedMood = it
                    page = "preferences"
                },
                onSearch = { page = "preferences" },
                onHome = { page = "home" },
                onMap = { page = "map" },
                onFavorites = { page = "favorites" },
                onProfile = { page = "profile" }
            )

            "map" -> MapPage(
                onHome = { page = "home" },
                onMap = { page = "map" },
                onFavorites = { page = "favorites" },
                onProfile = { page = "profile" }
            )

            "preferences" -> PreferencesPage(
                city = city,
                onCityChange = { city = it },
                budget = budget,
                onBudgetChange = { budget = it },
                duration = duration,
                onDurationChange = { duration = it },
                mood = selectedMood,
                useLocation = useLocation,
                onUseLocationChange = { useLocation = it },
                onBack = { page = "home" },
                onSearch = { page = "searching" }
            )

            "searching" -> NearbyPlacesPage(
                mood = selectedMood,
                city = city,
                useLocation = useLocation,
                onBack = { page = "preferences" },
                onAddFavorite = { place ->
                    if (favoritePlaces.none {
                            it.name == place.name && it.address == place.address
                        }
                    ) {
                        favoritePlaces = favoritePlaces + place
                    }
                }
            )

            "plans" -> PlansPage(
                plans = plans,
                favorites = favorites,
                onFavorite = { title ->
                    favorites = if (title in favorites) {
                        favorites - title
                    } else {
                        favorites + title
                    }
                },
                onSelect = {
                    selectedPlan = it
                    page = "details"
                },
                onBack = { page = "preferences" }
            )

            "details" -> selectedPlan?.let { plan ->
                DetailsPage(
                    plan = plan,
                    isFavorite = plan.title in favorites,
                    onFavorite = {
                        favorites = if (plan.title in favorites) {
                            favorites - plan.title
                        } else {
                            favorites + plan.title
                        }
                    },
                    onBack = { page = "plans" }
                )
            }

            "favorites" -> {
                if (selectedFavoritePlace != null) {
                    FavoritePlaceDetailsPage(
                        place = selectedFavoritePlace!!,
                        onBack = { selectedFavoritePlace = null },
                        onRemove = {
                            val place = selectedFavoritePlace
                            if (place != null) {
                                favoritePlaces = favoritePlaces.filterNot {
                                    it.name == place.name &&
                                            it.address == place.address
                                }
                            }
                            selectedFavoritePlace = null
                        }
                    )
                } else {
                    FavoritesPage(
                        plans = plans.filter { it.title in favorites },
                        favoritePlaces = favoritePlaces,
                        onSelect = {
                            selectedPlan = it
                            page = "details"
                        },
                        onSelectPlace = {
                            selectedFavoritePlace = it
                        },
                        onRemovePlace = { place ->
                            favoritePlaces = favoritePlaces.filterNot {
                                it.name == place.name &&
                                        it.address == place.address
                            }
                        },
                        onBack = { page = "home" },
                        onHome = { page = "home" },
                        onMap = { page = "map" },
                        onFavorites = { page = "favorites" },
                        onProfile = { page = "profile" }
                    )
                }
            }

            "profile" -> ProfilePage(
                onBack = { page = "home" },
                onLogout = onLogout,
                onHome = { page = "home" },
                onMap = { page = "map" },
                onFavorites = { page = "favorites" },
                onProfile = { page = "profile" }
            )
        }
    }
}
