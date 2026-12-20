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
import com.footrel.app.data.MatchRepository
import com.footrel.app.ui.auth.LoginScreen
import com.footrel.app.ui.auth.LoginViewModel
import com.footrel.app.ui.auth.RegisterScreen
import com.footrel.app.ui.auth.RegisterViewModel
import com.footrel.app.ui.home.HomeScreen
import com.footrel.app.ui.home.HomeViewModel
import com.footrel.app.ui.splash.SplashScreen
import com.footrel.app.ui.welcome.WelcomeScreen

private object Route {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    matchRepository: MatchRepository,
    navController: NavHostController = rememberNavController(),
) {
    // Login and register replace each other, so back always returns to the welcome screen.
    fun switchTo(route: String) = navController.navigate(route) {
        popUpTo(Route.WELCOME)
    }

    // Signed-in and guest users land on the same home; the auth screens leave the back stack.
    fun goHome() = navController.navigate(Route.HOME) {
        popUpTo(Route.WELCOME) { inclusive = true }
    }

    NavHost(navController = navController, startDestination = Route.SPLASH) {
        composable(Route.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Route.WELCOME) { popUpTo(Route.SPLASH) { inclusive = true } }
                },
            )
        }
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
                onGuest = ::goHome,
                onAuthenticated = ::goHome,
            )
        }
        composable(Route.REGISTER) {
            RegisterScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { RegisterViewModel(authRepository) } }),
                onBack = navController::popBackStack,
                onLogin = { switchTo(Route.LOGIN) },
                onAuthenticated = ::goHome,
            )
        }
        composable(Route.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(matchRepository) } }),
            )
        }
    }
}
