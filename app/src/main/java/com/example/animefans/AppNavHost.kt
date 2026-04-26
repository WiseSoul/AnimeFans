package com.example.animefans

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.animefans.navigation.actions.NavigationAction
import com.example.animefans.navigation.route.HomeScreenRoute
import com.example.animefans.presentation.details.detailsNavigationGraph
import com.example.animefans.presentation.home.homeNavigationGraph

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    onNavigationEvent: (NavigationAction) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = HomeScreenRoute.route
    ) {
        homeNavigationGraph(onNavigationEvent = onNavigationEvent)
        detailsNavigationGraph(onNavigationEvent = onNavigationEvent)
    }
}
