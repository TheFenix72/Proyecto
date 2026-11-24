package com.example.rutasdeviaje.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rutasdeviaje.ui.screens.FormScreen
import com.example.rutasdeviaje.ui.screens.HistoryScreen
import com.example.rutasdeviaje.ui.screens.PostalScreen
import com.example.rutasdeviaje.viewmodel.TravelDiaryViewModel

@Composable
fun AppNavigation(viewModel: TravelDiaryViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "form") {
        composable("form") {
            FormScreen(
                viewModel = viewModel,
                onGeneratePostal = {
                    if (viewModel.generatePostal() != null) {
                        navController.navigate("postal")
                    }
                },
                onOpenHistory = { navController.navigate("history") }
            )
        }
        composable("postal") {
            PostalScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                onOpenPostal = { navController.navigate("postal") },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
