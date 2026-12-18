
package com.example.whereto.uii

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FavoritePlaceDetailsPage(
    place: PlaceResult,
    onBack: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад")
            }
            Text(
                "Информация о месте",
                color = colors.onBackground,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Icon(
                    Icons.Outlined.LocationOn,
                    null,
                    tint = colors.primary,
                    modifier = Modifier.size(50.dp)
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    place.name,
                    color = colors.onSurface,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(18.dp))

                Text("Адрес", color = colors.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(7.dp))
                Text(place.address, color = colors.onSurface, fontSize = 15.sp)

                Spacer(Modifier.height(25.dp))

                Button(
                    onClick = {
                        // Открытие карты добавим отдельно.
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Посмотреть на карте")
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Favorite, null, tint = colors.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Убрать из избранного")
                }
            }
        }
    }
}

@Composable
fun FavoritesPage(
    plans: List<PlanItem>,
    favoritePlaces: List<PlaceResult>,
    onSelect: (PlanItem) -> Unit,
    onSelectPlace: (PlaceResult) -> Unit,
    onRemovePlace: (PlaceResult) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    FavoritesProfileScreen(
        title = "Избранное",
        subtitle = "Сохранённые варианты и места",
        selected = "Избранное",
        onHome = onHome,
        onMap = onMap,
        onFavorites = onFavorites,
        onProfile = onProfile
    ) {
        if (plans.isEmpty() && favoritePlaces.isEmpty()) {
            Text("Пока здесь ничего нет.", color = colors.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favoritePlaces) { place ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPlace(place) },
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.LocationOn,
                                null,
                                tint = colors.primary,
                                modifier = Modifier.size(28.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    place.name,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    place.address,
                                    color = colors.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }

                            IconButton(onClick = { onRemovePlace(place) }) {
                                Icon(
                                    Icons.Outlined.Favorite,
                                    "Убрать",
                                    tint = colors.primary
                                )
                            }
                        }
                    }
                }

                items(plans) { plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(plan) },
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Column(Modifier.padding(17.dp)) {
                            Text(
                                plan.title,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                plan.description,
                                color = colors.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Подробнее →",
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePage(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    FavoritesProfileScreen(
        title = "Профиль",
        subtitle = "Твой аккаунт WhereTo",
        selected = "Профиль",
        onHome = onHome,
        onMap = onMap,
        onFavorites = onFavorites,
        onProfile = onProfile
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.surface, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.AccountCircle,
                null,
                tint = colors.primary,
                modifier = Modifier.size(45.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    "Мой аккаунт",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Ты вошёл в WhereTo",
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.Logout,
                null,
                tint = colors.primary
            )
            Spacer(Modifier.width(8.dp))
            Text("Выйти из аккаунта", color = colors.primary)
        }
    }
}

@Composable
private fun FavoritesProfileScreen(
    title: String,
    subtitle: String,
    selected: String,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(25.dp))

            Text(
                title,
                color = colors.onBackground,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(7.dp))

            Text(
                subtitle,
                color = colors.onSurfaceVariant,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(22.dp))

            content()
        }

        BottomNavigation(
            selected = selected,
            onHome = onHome,
            onMap = onMap,
            onFavorites = onFavorites,
            onProfile = onProfile
        )
    }
}
