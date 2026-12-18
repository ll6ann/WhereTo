
package com.example.whereto.uii

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val PlacesNavy = Color(0xFF101426)
private val PlacesPanel = Color(0xFF1B2238)
private val PlacesPurple = Color(0xFF9B78FF)
private val PlacesWhite = Color(0xFFF6F4FF)
private val PlacesMuted = Color(0xFF9BA4BC)

@Composable
fun NearbyPlacesPage(
    mood: String,
    city: String,
    useLocation: Boolean,
    onBack: () -> Unit,
    onAddFavorite: (PlaceResult) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var places by remember {
        mutableStateOf<List<PlaceResult>>(emptyList())
    }

    var selectedPlace by remember {
        mutableStateOf<PlaceResult?>(null)
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var searchStarted by remember {
        mutableStateOf(false)
    }

    fun startSearch() {
        if (loading) return

        scope.launch {
            loading = true
            error = null

            val result = NearbyPlacesSearch.search(
                context = context,
                mood = mood,
                city = if (useLocation) "" else city.trim()
            )

            result.fold(
                onSuccess = { foundPlaces ->
                    if (foundPlaces.isNotEmpty()) {
                        places = foundPlaces
                        error = null
                    } else {
                        error = "Новые места не найдены. Попробуй повторить поиск."
                    }
                },
                onFailure = { exception ->
                    error = exception.message
                        ?: "Не удалось выполнить поиск"
                }
            )

            loading = false
        }
    }

    LaunchedEffect(mood, city, useLocation) {
        if (!searchStarted) {
            searchStarted = true
            startSearch()
        }
    }

    val place = selectedPlace

    if (place != null) {
        PlaceDetailsPage(
            place = place,
            onBack = { selectedPlace = null },
            onAddFavorite = { onAddFavorite(place) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlacesNavy)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад",
                    tint = PlacesWhite
                )
            }

            Column {
                Text(
                    "Найденные места",
                    color = PlacesWhite,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (useLocation) "Рядом с тобой" else "Город: $city",
                    color = PlacesMuted,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        if (loading && places.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = PlacesPurple)
                Spacer(Modifier.height(15.dp))
                Text(
                    "Ищем интересные места…",
                    color = PlacesWhite
                )
            }
        } else {
            if (error != null) {
                Text(
                    error ?: "",
                    color = PlacesMuted
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { startSearch() },
                    enabled = !loading
                ) {
                    Text("Повторить поиск")
                }
            }

            if (loading && places.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = PlacesPurple
                )
                Spacer(Modifier.height(8.dp))
            }

            if (places.isNotEmpty()) {
                Text(
                    "Найдено мест: ${places.size}",
                    color = PlacesMuted
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = places,
                        key = { "${it.name}_${it.address}" }
                    ) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPlace = item
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = PlacesPanel
                            ),
                            shape = RoundedCornerShape(17.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = PlacesPurple,
                                    modifier = Modifier.size(30.dp)
                                )

                                Spacer(Modifier.width(13.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        item.name,
                                        color = PlacesWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        item.address,
                                        color = PlacesMuted,
                                        fontSize = 12.sp
                                    )
                                }

                                Text(
                                    "›",
                                    color = PlacesPurple,
                                    fontSize = 28.sp
                                )
                            }
                        }
                    }
                }
            } else if (error == null && !loading) {
                Text(
                    "Поблизости ничего не найдено.",
                    color = PlacesMuted
                )
            }
        }
    }
}

@Composable
private fun PlaceDetailsPage(
    place: PlaceResult,
    onBack: () -> Unit,
    onAddFavorite: () -> Unit
) {
    val context = LocalContext.current

    var addedToFavorites by remember(place.name, place.address) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlacesNavy)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад",
                    tint = PlacesWhite
                )
            }

            Text(
                "Информация о месте",
                color = PlacesWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = PlacesPanel
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = PlacesPurple,
                    modifier = Modifier.size(55.dp)
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    place.name,
                    color = PlacesWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    "Адрес",
                    color = PlacesPurple,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    place.address,
                    color = PlacesWhite,
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(30.dp))

                Button(
                    onClick = {
                        val mapUri = Uri.parse(
                            "geo:0,0?q=${Uri.encode(place.address)}"
                        )

                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            mapUri
                        )

                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        Icons.Outlined.Map,
                        contentDescription = null,
                        tint = PlacesNavy
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        "Посмотреть на карте",
                        color = PlacesNavy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (!addedToFavorites) {
                            onAddFavorite()
                            addedToFavorites = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    enabled = !addedToFavorites,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlacesPurple,
                        disabledContainerColor = PlacesPanel
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = Color.White
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        if (addedToFavorites) "Добавлено в избранное"
                        else "Добавить в избранное",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
