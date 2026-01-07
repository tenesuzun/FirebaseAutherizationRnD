package com.tenesuzun.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.firebase.auth.FirebaseAuth
import com.tenesuzun.myapplication.data.login.AuthRepository
import com.tenesuzun.myapplication.ui.screen.home.HomeScreen
import com.tenesuzun.myapplication.ui.screen.login.LoginResultScreen
import com.tenesuzun.myapplication.ui.screen.login.LoginScreen
import com.tenesuzun.myapplication.ui.screen.login.LoginViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
) {
    // Tek VM instance -> iki ekranda ortak
    val viewModel = remember { LoginViewModel(AuthRepository(FirebaseAuth.getInstance())) }
    val firebaseAuth = remember { FirebaseAuth.getInstance() }

    // App açılışında user varsa HOME, yoksa LOGIN
    val startDestination = remember {
        if (firebaseAuth.currentUser != null) Routes.HOME else Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.RESULT) {
                        // geri tuşuna basınca login'e dönmesin istersen:
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onLogoutNavigateLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.RESULT) {
            LoginResultScreen(
                viewModel = viewModel,
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.RESULT) { inclusive = true }
                    }
                }
            )
        }
    }
}
