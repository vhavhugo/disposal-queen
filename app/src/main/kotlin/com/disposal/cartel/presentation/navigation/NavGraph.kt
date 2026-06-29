package com.disposal.cartel.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.disposal.cartel.presentation.screens.dashboardScreen
import com.disposal.cartel.presentation.screens.loginScreen
import com.disposal.cartel.presentation.screens.splashScreen

@Composable
fun navGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
//        composable("splash") {
//            splashScreen(
//                onTimeout = {
//                    navController.navigate("login") {
//                        popUpTo("splash") { inclusive = true }
//                    }
//                }
//            )
//        }
        composable("login") {
            loginScreen(
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
            )
        }
        composable("dashboard") {
            dashboardScreen()
        }
    }
}
