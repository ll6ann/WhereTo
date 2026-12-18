package com.example.whereto.uii

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whereto.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
private val PlacesBackground = Background
private val PlacesPanel = SurfaceDark
private val PlacesSoft = SurfaceLight
private val PlacesAccent = Accent
private val PlacesText = TextPrimary
private val PlacesMuted = TextSecondary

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

    fun startSearch() {
        if (loading) return

        scope.launch {
            loading = true
            error = null

            try {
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
                            error = "Места не найдены. Попробуй изменить параметры или повторить поиск."
                        }
                    },
                    onFailure = { exception ->
                        error = exception.message
                            ?: "Не удалось выполнить поиск. Проверь подключение к интернету."
                    }
                )
            } catch (exception: Exception) {
                error = exception.message
                    ?: "Произошла ошибка при поиске. Попробуй ещё раз."
            } finally {
                loading = false
            }
        }
    }

    // Поиск запускается при открытии экрана и при изменении параметров.
    LaunchedEffect(mood, city, useLocation) {
        startSearch()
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
            .background(PlacesBackground)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад",
                    tint = PlacesText
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Найденные места",
                    color = PlacesText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (useLocation) "Рядом с тобой" else "Город: $city",
                    color = PlacesMuted,
                    fontSize = 13.sp
                )
            }

            IconButton(
                onClick = { startSearch() },
                enabled = !loading
            ) {
                Icon(
                    Icons.Outlined.Refresh,
                    contentDescription = "Повторить поиск",
                    tint = PlacesAccent
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (loading && places.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = PlacesAccent
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    if (useLocation) {
                        "Определяем местоположение и ищем места…"
                    } else {
                        "Ищем интересные места…"
                    },
                    color = PlacesText,
                    fontSize = 15.sp
                )
            }
        } else {
            if (error != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            PlacesSoft,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        error ?: "",
                        color = PlacesText,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { startSearch() },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PlacesAccent
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "Повторить поиск",
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            if (places.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Найдено мест: ${places.size}",
                        color = PlacesMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = { startSearch() },
                        enabled = !loading
                    ) {
                        Text(
                            "Обновить",
                            color = PlacesAccent
                        )
                    }
                }

                if (loading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = PlacesAccent,
                        trackColor = PlacesSoft
                    )

                    Spacer(Modifier.height(10.dp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = places,
                        key = { "${it.name}_${it.address}" }
                    ) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .clickable {
                                    selectedPlace = item
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = PlacesPanel
                            ),
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(
                                            PlacesSoft,
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = PlacesAccent,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }

                                Spacer(Modifier.width(13.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = item.name,
                                        color = PlacesText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = item.address,
                                        color = PlacesMuted,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    "›",
                                    color = PlacesAccent,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else if (error == null && !loading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Поблизости ничего не найдено.",
                        color = PlacesMuted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { startSearch() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PlacesAccent
                        )
                    ) {
                        Text("Повторить поиск")
                    }
                }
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
            .background(PlacesBackground)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад",
                    tint = PlacesText
                )
            }

            Text(
                "Информация о месте",
                color = PlacesText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = PlacesPanel
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = PlacesAccent,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    place.name,
                    color = PlacesText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    "Адрес",
                    color = PlacesAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    place.address,
                    color = PlacesText,
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(28.dp))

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
                        containerColor = PlacesSoft
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(
                        Icons.Outlined.Map,
                        contentDescription = null,
                        tint = PlacesText
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        "Посмотреть на карте",
                        color = PlacesText,
                        fontSize = 15.sp,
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
                        containerColor = PlacesAccent,
                        disabledContainerColor = PlacesSoft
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
                        if (addedToFavorites) {
                            "Добавлено в избранное"
                        } else {
                            "Добавить в избранное"
                        },
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
