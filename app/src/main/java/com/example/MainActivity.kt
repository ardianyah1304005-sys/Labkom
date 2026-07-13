package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ComputerViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val computerViewModel: ComputerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavigation(
                    authViewModel = authViewModel,
                    computerViewModel = computerViewModel
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    computerViewModel: ComputerViewModel
) {
    val navController = rememberNavController()
    val token by authViewModel.tokenState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 0. Session Splash/Check screen
        composable("splash") {
            // Determine starting screen based on token
            LaunchedEffect(token) {
                if (token != null) {
                    navController.navigate("list") {
                        popUpTo("splash") { inclusive = true }
                    }
                } else {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // 1. Login Screen
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate("register")
                },
                onLoginSuccess = { token ->
                    navController.navigate("list") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // 2. Register Screen
        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }

        // 3. Computer List Screen
        composable("list") {
            val currentToken = token
            if (currentToken != null) {
                ComputerListScreen(
                    authViewModel = authViewModel,
                    computerViewModel = computerViewModel,
                    authToken = currentToken,
                    onNavigateToAddComputer = {
                        navController.navigate("add")
                    },
                    onNavigateToDetail = { id ->
                        navController.navigate("detail/$id")
                    },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("list") { inclusive = true }
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo("list") { inclusive = true }
                    }
                }
            }
        }

        // 4. Computer Detail Screen
        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val currentToken = token
            if (currentToken != null) {
                ComputerDetailScreen(
                    computerViewModel = computerViewModel,
                    authToken = currentToken,
                    computerId = id,
                    onNavigateToEdit = { editId ->
                        navController.navigate("edit/$editId")
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }

        // 5. Add Computer Screen
        composable("add") {
            val currentToken = token
            if (currentToken != null) {
                ComputerAddEditScreen(
                    computerViewModel = computerViewModel,
                    authToken = currentToken,
                    computerId = null,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }

        // 6. Edit Computer Screen
        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val currentToken = token
            if (currentToken != null) {
                ComputerAddEditScreen(
                    computerViewModel = computerViewModel,
                    authToken = currentToken,
                    computerId = id,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    androidx.compose.material3.Text(text = "Hello $name!", modifier = modifier)
}
