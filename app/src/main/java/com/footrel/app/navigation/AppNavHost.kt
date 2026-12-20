package com.footrel.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.footrel.app.data.AuthRepository
import com.footrel.app.ui.auth.LoginScreen
import com.footrel.app.ui.auth.LoginViewModel
import com.footrel.app.ui.auth.RegisterScreen
import com.footrel.app.ui.auth.RegisterViewModel
import com.footrel.app.ui.welcome.WelcomeScreen

private object Route {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
}

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    onAuthenticated: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    // Login and register replace each other, so back always returns to the welcome screen.
    fun switchTo(route: String) = navController.navigate(route) {
        popUpTo(Route.WELCOME)
    }

    NavHost(navController = navController, startDestination = Route.WELCOME) {
        composable(Route.WELCOME) {
            WelcomeScreen(
                onLogin = { navController.navigate(Route.LOGIN) },
                onRegister = { navController.navigate(Route.REGISTER) },
            )
        }
        composable(Route.LOGIN) {
            LoginScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { LoginViewModel(authRepository) } }),
                onBack = navController::popBackStack,
                onRegister = { switchTo(Route.REGISTER) },
                onAuthenticated = onAuthenticated,
            )
        }
        composable(Route.REGISTER) {
            RegisterScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { RegisterViewModel(authRepository) } }),
                onBack = navController::popBackStack,
                onLogin = { switchTo(Route.LOGIN) },
                onAuthenticated = onAuthenticated,
            )
        }
    }
}
