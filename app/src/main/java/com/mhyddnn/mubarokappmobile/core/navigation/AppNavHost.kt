package com.mhyddnn.mubarokappmobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mhyddnn.mubarokappmobile.core.designsystem.AppNavTransitions
import com.mhyddnn.mubarokappmobile.core.designsystem.EmptyView
import com.mhyddnn.mubarokappmobile.feature.auth.ui.LoginScreen
import com.mhyddnn.mubarokappmobile.feature.dashboard.ui.DashboardScreen
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.invoiceOutletGraph
import com.mhyddnn.mubarokappmobile.feature.profile.ui.ProfileScreen
import com.mhyddnn.mubarokappmobile.feature.salescanvas.salesCanvasGraph
import com.mhyddnn.mubarokappmobile.feature.visit.visitGraph
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun AppNavHost(
    startDestination: Any,
    isDarkTheme: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { AppNavTransitions.enter },
        exitTransition = { AppNavTransitions.exit },
        popEnterTransition = { AppNavTransitions.popEnter },
        popExitTransition = { AppNavTransitions.popExit },
    ) {
        composable<Routes.Login> {
            LoginScreen(onLoggedIn = {
                navController.navigate(Routes.Home) {
                    popUpTo<Routes.Login> { inclusive = true }
                }
            })
        }
        composable<Routes.Home> {
            DashboardScreen(
                onMenuClick = { route -> navController.navigate(route) },
                onOpenProfile = { navController.navigate(Routes.Profile) },
                onRelogin = { navController.navigate(Routes.Login) },
                onBottomNavClick = { route -> navController.navigate(route) },
                currentRoute = Routes.Home
            )
        }
        composable<Routes.Profile> {
            ProfileScreen(
                onBottomNavClick = { route -> navController.navigate(route) },
                currentRoute = Routes.Profile,
                isDarkTheme = isDarkTheme
            )
        }
        composable<Routes.UnderDevelopment> {
            EmptyView(
                message = "Menu dalam pengembangan",
                modifier = Modifier.fillMaxSize()
            )
        }
        salesCanvasGraph(navController)
        visitGraph(navController)
        invoiceOutletGraph(navController)
    }
}