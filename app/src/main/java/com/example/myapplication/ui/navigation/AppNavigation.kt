package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.MainScreen
import com.example.myapplication.ui.screens.AddEditScreen
import com.example.myapplication.ui.screens.ReportScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("main") {
            MainScreen(
                onAddTransaction = { navController.navigate("add_edit") },
                onEditTransaction = { id -> navController.navigate("add_edit?id=$id") },
                onViewReport = { navController.navigate("report") }
            )
        }
        composable("add_edit?id={id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
            AddEditScreen(
                transactionId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("report") {
            ReportScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
