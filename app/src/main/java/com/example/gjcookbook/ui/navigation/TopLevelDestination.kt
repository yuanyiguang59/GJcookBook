package com.example.gjcookbook.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gjcookbook.R

enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        labelRes = R.string.nav_home,
        icon = Icons.Filled.Home,
    ),
    Profile(
        route = "profile",
        labelRes = R.string.nav_profile,
        icon = Icons.Filled.Person,
    ),
}
