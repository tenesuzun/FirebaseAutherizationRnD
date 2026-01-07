package com.tenesuzun.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.firebase.auth.FirebaseAuth
import com.tenesuzun.myapplication.data.login.AuthRepository
import com.tenesuzun.myapplication.ui.screen.login.LoginResultScreen
import com.tenesuzun.myapplication.ui.screen.login.LoginScreen
import com.tenesuzun.myapplication.ui.screen.login.LoginViewModel

object Routes {
    const val LOGIN = "login"
    const val RESULT = "login_result"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
) {
    // Tek VM instance -> iki ekranda ortak
    val viewModel = remember {
        LoginViewModel(AuthRepository(FirebaseAuth.getInstance()))
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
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
