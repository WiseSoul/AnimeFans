package com.example.animefans.root

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.animefans.AppNavHost
import com.example.animefans.ui.theme.AnimeFansTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppRouter(
    appRouterViewModel: AppRouterViewModel = koinViewModel()
) {
    val navController = rememberNavController()

    AnimeFansTheme {
        AppNavHost(
            navController = navController,
            onNavigationEvent = { navigationAction ->
                appRouterViewModel.navigate(
                    navigationAction = navigationAction,
                    navController = navController
                )
            }
        )
    }
}
