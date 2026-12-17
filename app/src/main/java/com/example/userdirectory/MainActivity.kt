package com.example.userdirectory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.userdirectory.ui.detail.DetailRoute
import com.example.userdirectory.ui.users.UsersRoute
import com.example.userdirectory.ui.users.UsersViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { App() }
        }
    }
}

@Composable
private fun App() {
    val navController = rememberNavController()
    // Dibuat di luar NavHost: scope-nya Activity, dipakai bersama oleh list dan detail.
    val viewModel: UsersViewModel = viewModel(factory = AppContainer.viewModelFactory)

    NavHost(navController, startDestination = "users") {
        composable("users") {
            UsersRoute(viewModel, onUserClick = { id ->
                navController.navigate("users/$id") { launchSingleTop = true }
            })
        }
        composable(
            route = "users/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { entry ->
            DetailRoute(
                viewModel = viewModel,
                userId = entry.arguments?.getInt("id") ?: -1,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
