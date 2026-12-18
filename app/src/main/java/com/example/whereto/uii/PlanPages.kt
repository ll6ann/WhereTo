
package com.example.whereto.uii

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whereto.ui.theme.*

private val PrefBackground = Background
private val PrefCard = SurfaceLight
private val PrefPurple = Accent
private val PrefWhite = TextPrimary
private val PrefMuted = TextSecondary

@Composable
fun PreferencesPage(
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrefBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = PrefWhite
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                "Настройки поиска",
                color = PrefWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "Где ищем?",
            color = PrefWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = city,
            onValueChange = onCityChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Город") },
            placeholder = { Text("Например, Москва") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PrefWhite,
                unfocusedTextColor = PrefWhite,
                focusedBorderColor = PrefPurple,
                unfocusedBorderColor = Color(0xFFF3C8D9),
                focusedLabelColor = PrefPurple,
                unfocusedLabelColor = PrefMuted,
                cursorColor = PrefPurple
            )
        )

        Text(
            "Бюджет",
            color = PrefWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        ChoiceRow(
            options = listOf(
                "До 1000 ₽",
                "До 3000 ₽",
                "До 5000 ₽",
                "Любой"
            ),
            selected = budget,
            onSelect = onBudgetChange
        )

        Text(
            "Продолжительность",
            color = PrefWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        ChoiceRow(
            options = listOf(
                "Пара часов",
                "Полдня",
                "Весь день"
            ),
            selected = duration,
            onSelect = onDurationChange
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    PrefCard,
                    RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Твоё настроение",
                color = PrefMuted,
                fontSize = 13.sp
            )

            Text(
                mood,
                color = PrefWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    PrefCard,
                    RoundedCornerShape(16.dp)
                )
                .clickable {
                    onUseLocationChange(!useLocation)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Моё местоположение",
                    color = PrefWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    "Искать места рядом со мной",
                    color = PrefMuted,
                    fontSize = 12.sp
                )
            }

            Switch(
                checked = useLocation,
                onCheckedChange = onUseLocationChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrefPurple,
                    uncheckedThumbColor = PrefMuted,
                    uncheckedTrackColor = Color(0xFFF3C8D9)
                )
            )
        }

        Button(
            onClick = onSearch,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrefPurple,
                contentColor = Color.White
            )
        ) {
            Text(
                "Найти места",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ChoiceRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        options.forEach { option ->
            val isSelected = selected == option

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        color = if (isSelected) {
                            Color(0xFFF8D5E2)
                        } else {
                            PrefCard
                        },
                        shape = RoundedCornerShape(15.dp)
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            PrefPurple
                        } else {
                            Color(0xFFF3C8D9)
                        },
                        shape = RoundedCornerShape(15.dp)
                    )
                    .clickable {
                        onSelect(option)
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = PrefPurple,
                        unselectedColor = PrefMuted
                    )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = option,
                    color = PrefWhite,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}

@Composable
private fun ScreenColumn(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun PlansPage(
    plans: List<PlanItem>,
    favorites: Set<String>,
    onFavorite: (String) -> Unit,
    onSelect: (PlanItem) -> Unit,
    onBack: () -> Unit
) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад"
                )
            }

            Text(
                "Планы",
                style = MaterialTheme.typography.titleLarge
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(plans) { plan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(plan) }
                ) {
                    Column(
                        Modifier.padding(16.dp)
                    ) {
                        Text(
                            plan.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(plan.description)
                        Text("${plan.duration} • ${plan.price}")

                        Row {
                            TextButton(
                                onClick = {
                                    onFavorite(plan.title)
                                }
                            ) {
                                Text(
                                    if (plan.title in favorites)
                                        "Убрать из избранного"
                                    else
                                        "В избранное"
                                )
                            }

                            TextButton(
                                onClick = {
                                    onSelect(plan)
                                }
                            ) {
                                Text("Подробнее")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailsPage(
    plan: PlanItem,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onBack: () -> Unit
) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад"
                )
            }

            Text(
                "Подробности",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            plan.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(plan.category)
        Text(plan.description)
        Text("Продолжительность: ${plan.duration}")
        Text("Стоимость: ${plan.price}")
        Text("Расстояние: ${plan.distance}")

        Button(onClick = onFavorite) {
            Text(
                if (isFavorite)
                    "Убрать из избранного"
                else
                    "В избранное"
            )
        }
    }
}
