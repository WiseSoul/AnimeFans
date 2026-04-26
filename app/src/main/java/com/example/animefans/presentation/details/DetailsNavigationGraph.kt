package com.example.animefans.presentation.details

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.animefans.navigation.actions.NavigationAction
import com.example.animefans.navigation.route.AnimeDetailsRoute

fun NavGraphBuilder.detailsNavigationGraph(
    onNavigationEvent: (NavigationAction) -> Unit
) {
    composable(
        route = AnimeDetailsRoute.routePattern,
        arguments = listOf(
            navArgument(AnimeDetailsRoute.argumentName) {
                type = NavType.IntType
            }
        )
    ) { backStackEntry ->
        DetailsScreen(
            animeId = backStackEntry.arguments?.getInt(AnimeDetailsRoute.argumentName) ?: 0,
            onNavigationEvent = onNavigationEvent
        )
    }
}
