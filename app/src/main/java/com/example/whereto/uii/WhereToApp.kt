
package com.example.whereto.uii

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

private val Navy = Color(0xFF101426)
private val Panel = Color(0xFF1B2238)
private val PanelLight = Color(0xFF252E49)
private val Purple = Color(0xFF9B78FF)
private val White = Color(0xFFF6F4FF)
private val Muted = Color(0xFF9BA4BC)

private data class MoodItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

private data class PlanItem(
    val title: String,
    val category: String,
    val description: String,
    val duration: String,
    val price: String,
    val distance: String,
    val icon: ImageVector
)

private val moods = listOf(
    MoodItem("Романтика", "Вечер вдвоём", Icons.Outlined.FavoriteBorder, Color(0xFFFF7B9C)),
    MoodItem("С друзьями", "Вместе веселее", Icons.Outlined.Groups, Color(0xFFFFB45C)),
    MoodItem("Приключения", "Что-то необычное", Icons.Outlined.Explore, Color(0xFF55C9B0)),
    MoodItem("Спокойствие", "Отдохнуть", Icons.Outlined.Spa, Color(0xFF83A9FF)),
    MoodItem("Культура", "Узнать новое", Icons.Outlined.Museum, Color(0xFFC19AFF)),
    MoodItem("Сюрприз", "Удиви меня", Icons.Outlined.AutoAwesome, Color(0xFFFFD36E))
)

@Composable
fun WhereToApp(onLogout: () -> Unit) {
    var page by remember { mutableStateOf("home") }
    var selectedMood by remember { mutableStateOf(moods.first().title) }
    var city by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("До 3000 ₽") }
    var duration by remember { mutableStateOf("Весь день") }
    var selectedPlan by remember { mutableStateOf<PlanItem?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var favoritePlaces by remember { mutableStateOf(listOf<PlaceResult>()) }
    var selectedFavoritePlace by remember { mutableStateOf<PlaceResult?>(null) }
    var useLocation by remember { mutableStateOf(false) }

    val plans = remember(selectedMood) {
        listOf(
            PlanItem(
                "Прогулка и уютное кафе",
                "Спокойный отдых",
                "Неспешная прогулка, красивые места и чашка любимого напитка.",
                "2–3 часа",
                "До 1500 ₽",
                "Рядом с вами",
                Icons.Outlined.LocalCafe
            ),
            PlanItem(
                "Маленькое приключение",
                "Новые впечатления",
                "Исследуйте интересные места и откройте что-нибудь новое.",
                "3–4 часа",
                "До 2500 ₽",
                "В вашем городе",
                Icons.Outlined.Explore
            ),
            PlanItem(
                "Вечер впечатлений",
                "Отдых и развлечения",
                "Подходящий вариант для приятного вечера и новых эмоций.",
                "2–3 часа",
                "До 3000 ₽",
                "В вашем городе",
                Icons.Outlined.Nightlife
            )
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Navy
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
                    favorites = if (title in favorites) favorites - title
                    else favorites + title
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
                        favorites = if (plan.title in favorites) favorites - plan.title
                        else favorites + plan.title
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
                            favoritePlaces = favoritePlaces.filterNot {
                                it.name == selectedFavoritePlace!!.name &&
                                        it.address == selectedFavoritePlace!!.address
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
                                it.name == place.name && it.address == place.address
                            }
                        },
                        onBack = { page = "home" }
                    )
                }
            }

            "profile" -> ProfilePage(
                onBack = { page = "home" },
                onLogout = onLogout
            )
        }
    }
}

@Composable
private fun FavoritePlaceDetailsPage(
    place: PlaceResult,
    onBack: () -> Unit,
    onRemove: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = White)
            }
            Text("Информация о месте", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Outlined.LocationOn, null, tint = Purple, modifier = Modifier.size(50.dp))
                Spacer(Modifier.height(18.dp))
                Text(place.name, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                Text("Адрес", color = Purple, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(7.dp))
                Text(place.address, color = White, fontSize = 15.sp)
                Spacer(Modifier.height(25.dp))

                Button(
                    onClick = {
                        val uri = android.net.Uri.parse(
                            "geo:0,0?q=${android.net.Uri.encode(place.address)}"
                        )
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                        onBack()
                        // Карта открывается из экрана избранного по кнопке ниже.
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Icon(Icons.Outlined.Map, null, tint = Navy)
                    Spacer(Modifier.width(8.dp))
                    Text("Посмотреть на карте", color = Navy)
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Purple)
                ) {
                    Icon(Icons.Outlined.Favorite, null, tint = Purple)
                    Spacer(Modifier.width(8.dp))
                    Text("Убрать из избранного", color = White)
                }
            }
        }
    }
}

@Composable
private fun HomePage(
    onMood: (String) -> Unit,
    onSearch: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            Modifier.size(43.dp).background(Color(0xFF302750), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.LocationOn, null, tint = Purple, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text("WhereTo", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text("ВРЕМЯ ДЛЯ ВПЕЧАТЛЕНИЙ", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                    IconButton(onClick = onProfile, modifier = Modifier.size(43.dp).background(Panel, CircleShape)) {
                        Icon(Icons.Outlined.PersonOutline, "Профиль", tint = White)
                    }
                }
                Spacer(Modifier.height(30.dp))
                Text("Выбери настроение — мы поможем придумать, как провести время.", color = White, fontSize = 18.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp)
                Spacer(Modifier.height(22.dp))
            }
            items(moods) { mood ->
                MoodCard(mood) { onMood(mood.title) }
                Spacer(Modifier.height(10.dp))
            }
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onSearch,
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                ) {
                    Text("Настроить план", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
    Row(
        Modifier.fillMaxWidth().height(82.dp).background(Panel, RoundedCornerShape(17.dp))
            .clickable { onClick() }.padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(46.dp).background(mood.accent.copy(alpha = 0.16f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(mood.icon, null, tint = mood.accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(mood.title, color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(mood.subtitle, color = Muted, fontSize = 12.sp)
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Muted, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun BottomNavigation(
    selected: String,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().background(Panel).navigationBarsPadding().padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavigationEntry(Icons.Outlined.Home, "Главная", selected == "Главная", onHome)
        NavigationEntry(Icons.Outlined.Map, "Карта", selected == "Карта", onMap)
        NavigationEntry(Icons.Outlined.FavoriteBorder, "Избранное", selected == "Избранное", onFavorites)
        NavigationEntry(Icons.Outlined.PersonOutline, "Профиль", selected == "Профиль", onProfile)
    }
}

@Composable
private fun NavigationEntry(icon: ImageVector, title: String, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) Purple else Muted
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, contentDescription = title, tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(title, color = tint, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun MapPage(
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy)) {
        Column(Modifier.weight(1f).fillMaxWidth().padding(20.dp)) {
            Text("Карта", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Интересные места рядом с тобой", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.fillMaxWidth().height(250.dp).background(Panel, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Map, null, tint = Purple, modifier = Modifier.size(55.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Карта появится здесь", color = White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Этот экран пока в разработке", color = Muted, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.weight(1f))
        }
        BottomNavigation("Карта", onHome, onMap, onFavorites, onProfile)
    }
}

@Composable
private fun PreferencesPage(
    city: String,
    onCityChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    duration: String,
    onDurationChange: (String) -> Unit,
    mood: String,
    useLocation: Boolean,
    onUseLocationChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSearch: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    fun hasLocationPermission(): Boolean {
        val fine = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        onUseLocationChange(
            permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        )
    }

    Column(Modifier.fillMaxSize().background(Navy)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = White)
                }
                Spacer(Modifier.width(8.dp))
                Text("Настроим план", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text("Несколько деталей — и можно искать.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            Text("Твоё настроение", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FavoriteBorder, null, tint = Purple)
                Spacer(Modifier.width(12.dp))
                Text(mood, color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(22.dp))
            Text("Город", color = White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = city, onValueChange = onCityChange, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Например, Москва") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors(), enabled = !useLocation)
            Spacer(Modifier.height(18.dp))
            Text("Бюджет", color = White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            ChoiceRow(listOf("До 1000 ₽", "До 3000 ₽", "Без ограничений"), budget, onBudgetChange)
            Spacer(Modifier.height(18.dp))
            Text("Сколько времени?", color = White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            ChoiceRow(listOf("Пара часов", "Весь день", "Вечер"), duration, onDurationChange)
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.MyLocation, null, tint = Purple, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Использовать моё местоположение", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Подберём места рядом с тобой", color = Muted, fontSize = 11.sp)
                }
                Switch(
                    checked = useLocation,
                    onCheckedChange = { checked ->
                        if (!checked) onUseLocationChange(false)
                        else if (hasLocationPermission()) onUseLocationChange(true)
                        else locationPermissionLauncher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Purple, uncheckedThumbColor = Muted, uncheckedTrackColor = PanelLight, uncheckedBorderColor = Muted)
                )
            }
            Spacer(Modifier.height(20.dp))
        }
        Button(onClick = onSearch, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(55.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Найти варианты", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.Search, null)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = White,
    unfocusedTextColor = White,
    focusedBorderColor = Purple,
    unfocusedBorderColor = PanelLight,
    focusedLabelColor = Purple,
    unfocusedLabelColor = Muted,
    cursorColor = Purple
)

@Composable
private fun ChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            Row(
                Modifier.fillMaxWidth().background(if (selected == option) Color(0xFF302750) else Panel, RoundedCornerShape(12.dp))
                    .clickable { onSelect(option) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option, color = White, modifier = Modifier.weight(1f))
                if (selected == option) Icon(Icons.Outlined.CheckCircle, null, tint = Purple)
            }
        }
    }
}

@Composable
private fun ScreenColumn(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(20.dp))
        if (onBack != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onBack() }.padding(bottom = 20.dp)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = White)
                Spacer(Modifier.width(10.dp))
                Text("Назад", color = Muted)
            }
        }
        Text(title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(subtitle, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        content()
    }
}

@Composable
private fun PlansPage(
    plans: List<PlanItem>,
    favorites: Set<String>,
    onFavorite: (String) -> Unit,
    onSelect: (PlanItem) -> Unit,
    onBack: () -> Unit
) {
    ScreenColumn("Твои варианты", "Выбери план, который нравится.", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            items(plans) { plan ->
                PlanCard(plan, plan.title in favorites, { onFavorite(plan.title) }, { onSelect(plan) })
            }
        }
    }
}

@Composable
private fun PlanCard(plan: PlanItem, isFavorite: Boolean, onFavorite: () -> Unit, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).clickable { onClick() }.padding(17.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(45.dp).background(PanelLight, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(plan.icon, null, tint = Purple)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(plan.title, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(plan.category, color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = onFavorite) {
                Icon(if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, "Избранное", tint = Purple)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(plan.description, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            InfoText(Icons.Outlined.Schedule, plan.duration)
            InfoText(Icons.Outlined.Payments, plan.price)
        }
        Spacer(Modifier.height(12.dp))
        Text("Подробнее →", color = Purple, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InfoText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun DetailsPage(plan: PlanItem, isFavorite: Boolean, onFavorite: () -> Unit, onBack: () -> Unit) {
    ScreenColumn("Подробности", "Твой выбранный план", onBack) {
        Box(Modifier.fillMaxWidth().height(150.dp).background(PanelLight, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Icon(plan.icon, null, tint = Purple, modifier = Modifier.size(65.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(plan.title, color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(plan.category, color = Purple)
        Spacer(Modifier.height(18.dp))
        Text(plan.description, color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(22.dp))
        InfoText(Icons.Outlined.Schedule, plan.duration)
        Spacer(Modifier.height(12.dp))
        InfoText(Icons.Outlined.Payments, plan.price)
        Spacer(Modifier.height(12.dp))
        InfoText(Icons.Outlined.LocationOn, plan.distance)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth().height(54.dp), border = BorderStroke(1.dp, Purple), shape = RoundedCornerShape(14.dp)) {
            Icon(if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, null, tint = Purple)
            Spacer(Modifier.width(8.dp))
            Text(if (isFavorite) "Убрать из избранного" else "В избранное", color = White)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun FavoritesPage(
    plans: List<PlanItem>,
    favoritePlaces: List<PlaceResult>,
    onSelect: (PlanItem) -> Unit,
    onSelectPlace: (PlaceResult) -> Unit,
    onRemovePlace: (PlaceResult) -> Unit,
    onBack: () -> Unit
) {
    ScreenColumn("Избранное", "Сохранённые варианты и места", onBack) {
        if (plans.isEmpty() && favoritePlaces.isEmpty()) {
            Text("Пока здесь ничего нет.", color = Muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favoritePlaces) { place ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectPlace(place) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.LocationOn, null, tint = Purple, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(place.name, color = White, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(place.address, color = Muted, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onRemovePlace(place) }) {
                                Icon(Icons.Outlined.Favorite, "Убрать", tint = Purple)
                            }
                        }
                    }
                }

                items(plans) { plan ->
                    PlanCard(plan, true, {}, { onSelect(plan) })
                }
            }
        }
    }
}

@Composable
private fun ProfilePage(onBack: () -> Unit, onLogout: () -> Unit) {
    ScreenColumn("Профиль", "Твой аккаунт WhereTo", onBack) {
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AccountCircle, null, tint = Purple, modifier = Modifier.size(45.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Мой аккаунт", color = White, fontWeight = FontWeight.Bold)
                Text("Ты вошёл в WhereTo", color = Muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Purple)) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = Purple)
            Spacer(Modifier.width(8.dp))
            Text("Выйти из аккаунта", color = White)
        }
    }
}
