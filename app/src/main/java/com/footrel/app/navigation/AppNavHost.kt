package com.footrel.app.navigation

import com.footrel.app.ui.detail.DetailViewModel
import com.footrel.app.ui.detail.MatchDetailScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.ui.friends.FriendsScreen
import com.footrel.app.ui.games.GamesScreen
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.footrel.app.ui.follow.FollowScreen
import com.footrel.app.ui.follow.FollowViewModel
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
    const val FOLLOW = "follow"
    const val GAMES = "games"
    const val FRIENDS = "friends"
}

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    matchRepository: MatchRepository,
    navController: NavHostController = rememberNavController(),
) {
    var user by rememberSaveable { mutableStateOf<String?>(null) }
    // Created outside the graph so selections survive navigation.
    val follow: FollowViewModel = viewModel(factory = viewModelFactory { initializer { FollowViewModel() } })

    fun onSignedIn(name: String) {
        user = name
        navController.navigate(Route.FOLLOW) { popUpTo(Route.WELCOME) { inclusive = true } }
    }

    // Login and register replace each other, so back always returns to the welcome screen.
    fun switchTo(route: String) = navController.navigate(route) {
        popUpTo(Route.WELCOME)
    }

    // Signed-in and guest users land on the same home; the auth screens leave the back stack.
    fun goHome() = navController.navigate(Route.HOME) {
        popUpTo(Route.WELCOME) { inclusive = true }
    }

    // Short fade plus a small slide; back navigation mirrors the direction.
    NavHost(
        navController = navController,
        startDestination = Route.SPLASH,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 10 } },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 10 } },
        popExitTransition = { fadeOut(tween(120)) + slideOutHorizontally(tween(220)) { it / 10 } },
    ) {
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
                onGuest = ::goHome,
            )
        }
        composable(Route.LOGIN) {
            LoginScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { LoginViewModel(authRepository) } }),
                onBack = navController::popBackStack,
                onRegister = { switchTo(Route.REGISTER) },
                onAuthenticated = ::onSignedIn,
            )
        }
        composable(Route.REGISTER) {
            RegisterScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { RegisterViewModel(authRepository) } }),
                onBack = navController::popBackStack,
                onLogin = { switchTo(Route.LOGIN) },
                onAuthenticated = ::onSignedIn,
            )
        }
        composable(Route.FOLLOW) {
            FollowScreen(
                viewModel = follow,
                // Opened from home: go back to it. Opened after sign-in: replace with home.
                onDone = {
                    if (!navController.popBackStack(Route.HOME, inclusive = false)) {
                        navController.navigate(Route.HOME) { popUpTo(Route.FOLLOW) { inclusive = true } }
                    }
                },
            )
        }
        composable(Route.GAMES) { GamesScreen(onBack = { navController.popBackStack() }) }
        composable(Route.FRIENDS) {
            FriendsScreen(signedIn = user != null, onBack = { navController.popBackStack() })
        }
        composable("match/{id}") { entry ->
            val id = requireNotNull(entry.arguments?.getString("id"))
            val starred by follow.starred.collectAsStateWithLifecycle()
            MatchDetailScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { DetailViewModel(matchRepository, id) } }),
                starred = id in starred,
                signedIn = user != null,
                onStar = { follow.toggleStar(id) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(matchRepository, follow.followed, follow.starred) } }),
                user = user,
                onMatch = { navController.navigate("match/$it") { launchSingleTop = true } },
                onStar = follow::toggleStar,
                onGames = { navController.navigate(Route.GAMES) { launchSingleTop = true } },
                onFriends = { navController.navigate(Route.FRIENDS) { launchSingleTop = true } },
                onFavorites = { navController.navigate(Route.FOLLOW) },
                onExit = {
                    user = null
                    follow.clear()
                    navController.navigate(Route.WELCOME) { popUpTo(Route.HOME) { inclusive = true } }
                },
            )
        }
    }
}
