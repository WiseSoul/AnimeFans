package com.example.animefans.presentation.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.animefans.navigation.actions.NavigationAction
import com.example.animefans.navigation.route.HomeScreenRoute

fun NavGraphBuilder.homeNavigationGraph(
    onNavigationEvent: (NavigationAction) -> Unit
) {
    composable(route = HomeScreenRoute.route) {
        HomeScreen(onNavigationEvent = onNavigationEvent)
    }
}
