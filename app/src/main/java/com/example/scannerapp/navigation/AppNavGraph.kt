package com.example.scannerapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.scannerapp.screens.login.LoginScreen
import com.example.scannerapp.screens.main.MainScreen
import com.example.scannerapp.screens.scan.ScanScreen
import com.example.scannerapp.screens.history.LoanHistoryScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen { email ->
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }

        composable("main") {
            MainScreen(
                onNavigateToScan = { navController.navigate("scan") },
                onNavigateToHistory = { navController.navigate("history") }
            )
        }

        composable("scan") {
            ScanScreen(
                onBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate("main") {
                        popUpTo("scan") { inclusive = true }
                    }
                }
            )
        }

        composable("history") {
            LoanHistoryScreen(onBack = { navController.popBackStack() })
        }
    }
}