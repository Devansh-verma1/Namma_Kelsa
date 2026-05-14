
package com.devansh.nammakelsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.devansh.nammakelsa.ui.screens.LoginScreen
import com.devansh.nammakelsa.ui.screens.RegisterScreen
import com.devansh.nammakelsa.ui.screens.HomeScreen
import com.devansh.nammakelsa.ui.theme.NammaKelsaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaKelsaTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { navController.navigate("home") },
                            onGoToRegister = { navController.navigate("register") }
                        )
                    }
                    composable("register") {
                        RegisterScreen(
                            onRegisterSuccess = { navController.navigate("home") },
                            onGoToLogin = { navController.popBackStack() }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}