
package com.example.ternakku.navigation

import androidx.compose.foundation.layout.Box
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val tokenManager = remember {
        TokenManager(context.applicationContext)
    }

    var startDestination by remember {
        mutableStateOf(Routes.SPLASH)
    }

    var isCheckingSession by remember {
        mutableStateOf(true)
    }

    // Memeriksa token ketika aplikasi dibuka
    LaunchedEffect(Unit) {
        try {
            val savedToken = tokenManager.token.first()

            startDestination = if (!savedToken.isNullOrBlank()) {
                Routes.DASHBOARD
            } else {
                Routes.LOGIN
            }
        } catch (e: Exception) {
            startDestination = Routes.LOGIN
        } finally {
            isCheckingSession = false
        }
    }

    if (isCheckingSession) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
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
                            try {
                                tokenManager.clearToken()

                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(Routes.DASHBOARD) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            } catch (e: Exception) {
                                // Jika penghapusan token gagal,
                                // pengguna tetap berada di Dashboard.
                            }
                        }
                    }
                )
            }
        }
    }
}
