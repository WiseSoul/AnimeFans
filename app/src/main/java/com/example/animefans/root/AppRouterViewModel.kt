package com.example.animefans.root

import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.example.animefans.navigation.actions.NavigationAction
import org.koin.android.annotation.KoinViewModel

/** Central place where navigation actions are executed against the nav controller. */
@KoinViewModel
class AppRouterViewModel : ViewModel() {

    fun navigate(
        navigationAction: NavigationAction,
        navController: NavHostController
    ) {
        navigationAction.navigate(navController)
    }
}
