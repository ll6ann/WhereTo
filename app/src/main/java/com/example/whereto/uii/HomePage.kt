package com.example.whereto.uii

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.example.whereto.BuildConfig
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.net.URLEncoder

private data class MoodItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val moods = listOf(
    MoodItem("Романтика", "Вечер вдвоём", Icons.Outlined.FavoriteBorder),
    MoodItem("С друзьями", "Вместе веселее", Icons.Outlined.Groups),
    MoodItem("Приключения", "Что-то необычное", Icons.Outlined.Explore),
    MoodItem("Спокойствие", "Отдохнуть", Icons.Outlined.Spa),
    MoodItem("Культура", "Узнать новое", Icons.Outlined.Museum),
    MoodItem("Сюрприз", "Удиви меня", Icons.Outlined.AutoAwesome)
)

@Composable
fun HomePage(
    onMood: (String) -> Unit,
    onSearch: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier.fillMaxSize().background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 16.dp
            )
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(43.dp)
                            .background(
                                colors.primaryContainer,
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            null,
                            tint = colors.primary
                        )
                    }

                    Spacer(Modifier.width(11.dp))

                    Column {
                        Text(
                            "WhereTo",
                            color = colors.onBackground,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "ВРЕМЯ ДЛЯ ВПЕЧАТЛЕНИЙ",
                            color = colors.onSurfaceVariant,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                Text(
                    "Выбери настроение — мы поможем придумать, как провести время.",
                    color = colors.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 26.sp
                )

                Spacer(Modifier.height(22.dp))
            }

            items(moods) { mood ->
                MoodCard(mood) {
                    onMood(mood.title)
                }
                Spacer(Modifier.height(10.dp))
            }

            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onSearch,
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Настроить план",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null)
                }
            }
        }

        BottomNavigation("Главная", onHome, onMap, onFavorites, onProfile)
    }
}

@Composable
private fun MoodCard(mood: MoodItem, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Row(
        Modifier.fillMaxWidth()
            .height(82.dp)
            .background(colors.surface, RoundedCornerShape(17.dp))
            .clickable { onClick() }
            .padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(46.dp)
                .background(
                    colors.primaryContainer,
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                mood.icon,
                null,
                tint = colors.primary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                mood.title,
                color = colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                mood.subtitle,
                color = colors.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        Icon(
            Icons.AutoMirrored.Outlined.ArrowForward,
            null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun BottomNavigation(
    selected: String,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        Modifier.fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavigationEntry(Icons.Outlined.Home, "Главная", selected == "Главная", onHome)
        NavigationEntry(Icons.Outlined.Map, "Карта", selected == "Карта", onMap)
        NavigationEntry(Icons.Outlined.FavoriteBorder, "Избранное", selected == "Избранное", onFavorites)
        NavigationEntry(Icons.Outlined.PersonOutline, "Профиль", selected == "Профиль", onProfile)
    }
}

@Composable
private fun NavigationEntry(
    icon: ImageVector,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.primary else colors.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(icon, contentDescription = title, tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(
            title,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private data class MapPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val address: String
)

private suspend fun loadMoscowPlaces(): List<MapPlace> =
    withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEOAPIFY_API_KEY

        if (apiKey.isBlank()) {
            return@withContext emptyList()
        }

        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")

        val url =
            "https://api.geoapify.com/v2/places" +
                    "?categories=tourism.sights,entertainment.museum,leisure.park,catering.restaurant,catering.cafe" +
                    "&filter=circle:37.6173,55.7558,5000" +
                    "&bias=proximity:37.6173,55.7558" +
                    "&limit=100" +
                    "&lang=ru" +
                    "&apiKey=$encodedKey"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        val client = OkHttpClient()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return@withContext emptyList()
            }

            val body = response.body?.string()
                ?: return@withContext emptyList()

            val json = JSONObject(body)
            val features = json.optJSONArray("features")
                ?: return@withContext emptyList()

            val places = mutableListOf<MapPlace>()

            for (i in 0 until features.length()) {
                val feature = features.optJSONObject(i) ?: continue
                val properties = feature.optJSONObject("properties")
                    ?: continue
                val geometry = feature.optJSONObject("geometry")
                    ?: continue
                val coordinates = geometry.optJSONArray("coordinates")
                    ?: continue

                if (coordinates.length() < 2) continue

                val longitude = coordinates.optDouble(0, Double.NaN)
                val latitude = coordinates.optDouble(1, Double.NaN)

                if (!latitude.isFinite() || !longitude.isFinite()) continue

                val name = properties.optString("name", "")
                    .takeIf { it.isNotBlank() }
                    ?: properties.optString("address_line1", "Интересное место")

                val address = properties.optString("formatted", "")

                places.add(
                    MapPlace(
                        name = name,
                        latitude = latitude,
                        longitude = longitude,
                        address = address
                    )
                )
            }

            places
        }
    }

@Composable
fun MapPage(
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    var places by remember { mutableStateOf<List<MapPlace>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val mapView = remember {
        Configuration.getInstance().userAgentValue =
            "WhereTo/1.0 (Android; com.example.whereto)"

        val cartoSource = XYTileSource(
            "CARTO Voyager",
            0,
            20,
            256,
            ".png?key=${BuildConfig.CARTO_API_KEY}",
            arrayOf("https://basemaps.cartocdn.com/rastertiles/voyager/"),
            "© OpenStreetMap contributors, © CARTO"
        )

        MapView(context).apply {
            setTileSource(cartoSource)
            setMultiTouchControls(true)
            setTilesScaledToDpi(true)
            controller.setZoom(13.0)
            controller.setCenter(GeoPoint(55.7558, 37.6173))
            onResume()
        }
    }

    LaunchedEffect(Unit) {
        try {
            loading = true
            places = loadMoscowPlaces()

            if (places.isEmpty()) {
                errorMessage =
                    "Места не найдены. Проверь ключ Geoapify и подключение к интернету."
            }
        } catch (e: Exception) {
            errorMessage = "Не удалось загрузить места. Проверь интернет."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(mapView, places) {
        mapView.overlays.removeAll { it is Marker }

        places.forEach { place ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(place.latitude, place.longitude)
                title = place.name
                snippet = place.address
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    DisposableEffect(mapView) {
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Column(
        Modifier.fillMaxSize().background(colors.background)
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(
                        colors.surface.copy(alpha = 0.94f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    "Москва",
                    color = colors.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    when {
                        loading -> "Загружаем интересные места..."
                        errorMessage != null -> errorMessage!!
                        else -> "Найдено мест: ${places.size}"
                    },
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }

            Text(
                text = "© OpenStreetMap contributors, © CARTO",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                color = Color.DarkGray,
                fontSize = 10.sp
            )
        }

        BottomNavigation("Карта", onHome, onMap, onFavorites, onProfile)
    }
}
