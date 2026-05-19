package com.karunaduvanya.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Alerts : Screen("alerts", "Alerts", Icons.Filled.Warning)
    object Wiki : Screen("wiki", "Wiki", Icons.Filled.List)
}
