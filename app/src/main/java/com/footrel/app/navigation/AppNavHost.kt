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
import com.footrel.app.data.ChatRepository
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.NewsRepository
import com.footrel.app.data.PredictionRepository
import com.footrel.app.ui.news.NewsScreen
import com.footrel.app.ui.news.NewsViewModel
import com.footrel.app.ui.profile.ProfileScreen
import com.footrel.app.ui.profile.ProfileUi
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
    const val NEWS = "news"
    const val PROFILE = "profile"
}

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    matchRepository: MatchRepository,
    chatRepository: ChatRepository,
    predictionRepository: PredictionRepository,
    newsRepository: NewsRepository,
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
                // Opened from home or profile: go back there. Opened after sign-in: replace with home.
                onDone = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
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
            val club by follow.favoriteClub.collectAsStateWithLifecycle()
            val nation by follow.favoriteNation.collectAsStateWithLifecycle()
            MatchDetailScreen(
                viewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { DetailViewModel(matchRepository, chatRepository, predictionRepository, id) }
                    },
                ),
                starred = id in starred,
                username = user,
                // The chat shows the favorite club, or the national team when no club is chosen.
                favoriteTeam = FollowSamples.clubs.find { it.code == club }
                    ?: FollowSamples.nations.find { it.code == nation },
                onStar = { follow.toggleStar(id) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.NEWS) {
            NewsScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { NewsViewModel(newsRepository) } }),
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.PROFILE) {
            val name = user ?: return@composable
            val followed by follow.followed.collectAsStateWithLifecycle()
            val starred by follow.starred.collectAsStateWithLifecycle()
            val club by follow.favoriteClub.collectAsStateWithLifecycle()
            val nation by follow.favoriteNation.collectAsStateWithLifecycle()
            val predictions by predictionRepository.made.collectAsStateWithLifecycle()
            ProfileScreen(
                profile = ProfileUi(
                    username = name,
                    favoriteClub = FollowSamples.clubs.find { it.code == club },
                    favoriteNation = FollowSamples.nations.find { it.code == nation },
                    following = (FollowSamples.clubs + FollowSamples.nations).filter { it.code in followed },
                    favoriteMatches = starred.size,
                    predictions = predictions,
                ),
                onBack = { navController.popBackStack() },
                onClub = follow::setFavoriteClub,
                onNation = follow::setFavoriteNation,
                onEditFollowing = { navController.navigate(Route.FOLLOW) { launchSingleTop = true } },
                onFriends = { navController.navigate(Route.FRIENDS) { launchSingleTop = true } },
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
                onNews = { navController.navigate(Route.NEWS) { launchSingleTop = true } },
                onProfile = { navController.navigate(Route.PROFILE) { launchSingleTop = true } },
                onExit = {
                    user = null
                    follow.clear()
                    predictionRepository.clear()
                    navController.navigate(Route.WELCOME) { popUpTo(Route.HOME) { inclusive = true } }
                },
            )
        }
    }
}
