package com.practice.practicecomposeapp.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Posts : Screen("posts_screen")
}
