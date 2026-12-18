package com.example.whereto.uii

import androidx.compose.ui.graphics.vector.ImageVector

data class PlanItem(
    val title: String,
    val category: String,
    val description: String,
    val duration: String,
    val price: String,
    val distance: String,
    val icon: ImageVector
)