package com.example.animefans.navigation.actions

import androidx.navigation.NavHostController
import com.example.animefans.navigation.route.AnimeDetailsRoute
import com.example.animefans.navigation.route.HomeScreenRoute

/** Simple navigation contract used by the app router and screens. */
interface NavigationAction {
    fun navigate(navController: NavHostController)
}

data object NavigateBackNavigationAction : NavigationAction {
    override fun navigate(navController: NavHostController) {
        navController.popBackStack()
    }
}

data object NavigateToHomeNavigationAction : NavigationAction {
    override fun navigate(navController: NavHostController) {
        navController.navigate(HomeScreenRoute.route) {
            launchSingleTop = true
            popUpTo(HomeScreenRoute.route) {
                inclusive = false
            }
        }
    }
}

data class NavigateToAnimeDetailsNavigationAction(
    val animeId: Int
) : NavigationAction {
    override fun navigate(navController: NavHostController) {
        navController.navigate(AnimeDetailsRoute(animeId).route)
    }
}
