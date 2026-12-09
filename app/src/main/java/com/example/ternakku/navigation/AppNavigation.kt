
package com.example.ternakku.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.auth.LoginScreen
import com.example.ternakku.dashboard.DashboardScreen
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.hewan.HewanListScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val HEWAN = "hewan"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current

    val tokenManager = remember {
        TokenManager(context.applicationContext)
    }

    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    var startDestination by remember {
        mutableStateOf(Routes.SPLASH)
    }

    LaunchedEffect(Unit) {
        val token = tokenManager.token.first()

        startDestination = if (token.isNullOrBlank()) {
            Routes.LOGIN
        } else {
            Routes.DASHBOARD
        }
    }

    if (startDestination == Routes.SPLASH) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onLogout = {
                        coroutineScope.launch {
                            tokenManager.clearToken()

                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.DASHBOARD) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                    onOpenHewan = {
                        navController.navigate(Routes.HEWAN)
                    }
                )
            }

            composable(Routes.HEWAN) {
                HewanListScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
