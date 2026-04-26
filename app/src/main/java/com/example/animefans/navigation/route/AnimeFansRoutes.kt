package com.example.animefans.navigation.route

/** Root destination for the home screen. */
data object HomeScreenRoute {
    const val route = "home"
}

/** Route contract for the anime details screen. */
data class AnimeDetailsRoute(
    val animeId: Int
) {
    val route: String = "details/$animeId"

    companion object {
        const val argumentName = "animeId"
        const val routePattern = "details/{$argumentName}"
    }
}
