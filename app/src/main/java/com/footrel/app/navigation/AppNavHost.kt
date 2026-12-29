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
import androidx.compose.runtime.LaunchedEffect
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
import com.footrel.app.data.League
import com.footrel.app.data.MvpRepository
import com.footrel.app.data.UserRepository
import com.footrel.app.ui.account.DeleteAccountViewModel
import com.footrel.app.ui.league.LeagueScreen
import com.footrel.app.ui.league.LeagueViewModel
import com.footrel.app.ui.profile.ProfileViewModel
import com.footrel.app.ui.team.TeamScreen
import com.footrel.app.ui.team.TeamViewModel
import com.footrel.app.data.ChatRepository
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.NewsRepository
import com.footrel.app.data.PredictionRepository
import com.footrel.app.ui.news.NewsScreen
import com.footrel.app.ui.news.NewsViewModel
import com.footrel.app.ui.profile.ProfileScreen
import com.footrel.app.data.MatchRepository
import com.footrel.app.ui.auth.LoginScreen
import com.footrel.app.ui.auth.LoginViewModel
import com.footrel.app.ui.auth.RegisterScreen
import com.footrel.app.ui.auth.RegisterViewModel
import com.footrel.app.ui.home.HomeScreen
import com.footrel.app.ui.home.HomeViewModel
import com.footrel.app.ui.splash.SplashScreen
import com.footrel.app.ui.welcome.WelcomeScreen
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import com.footrel.app.data.FriendRepository
import com.footrel.app.data.Game
import com.footrel.app.data.GameScoreRepository
import com.footrel.app.data.SettingsRepository
import com.footrel.app.ui.friends.FriendsViewModel
import com.footrel.app.ui.games.PenaltyScreen
import com.footrel.app.ui.games.PenaltyViewModel
import com.footrel.app.ui.games.PlayerScreen
import com.footrel.app.ui.games.PlayerViewModel
import com.footrel.app.ui.games.TriviaScreen
import com.footrel.app.ui.games.TriviaViewModel
import com.footrel.app.ui.matches.MatchesScreen
import com.footrel.app.ui.matches.MatchesViewModel
import com.footrel.app.ui.settings.AboutScreen
import com.footrel.app.ui.settings.HelpScreen
import com.footrel.app.ui.settings.NotificationsScreen
import com.footrel.app.ui.settings.PrivacyScreen
import com.footrel.app.ui.settings.SettingsPage
import com.footrel.app.ui.settings.SettingsScreen
import com.footrel.app.ui.theme.LocalReduceMotion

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
    const val SETTINGS = "settings"
    const val SETTINGS_PAGE = "settings/{page}"
    const val MATCHES = "matches/{search}"
    const val MATCH = "match/{id}"
    const val GAME = "game/{game}"
    const val TEAM = "team/{code}"
    const val LEAGUE = "league/{league}"
}

@Composable
fun AppNavHost(
    authRepository: AuthRepository,
    userRepository: UserRepository,
    matchRepository: MatchRepository,
    chatRepository: ChatRepository,
    predictionRepository: PredictionRepository,
    mvpRepository: MvpRepository,
    newsRepository: NewsRepository,
    friendRepository: FriendRepository,
    scoreRepository: GameScoreRepository,
    settingsRepository: SettingsRepository,
    navController: NavHostController = rememberNavController(),
) {
    val session by userRepository.session.collectAsStateWithLifecycle()
    val account by userRepository.data.collectAsStateWithLifecycle()
    val user = session.username
    // Created outside the graph so every screen shares it.
    val follow: FollowViewModel = viewModel(factory = viewModelFactory { initializer { FollowViewModel(userRepository) } })

    /** Drops the whole back stack. */
    fun restartAt(route: String) = navController.navigate(route) {
        popUpTo(navController.graph.id) { inclusive = true }
    }

    fun open(route: String) = navController.navigate(route) { launchSingleTop = true }

    fun openTeam(code: String) = open("team/$code")

    fun openMatch(id: String) = open("match/$id")

    fun openLeague(league: League) = open("league/${league.name}")

    fun onSignedIn(name: String) {
        userRepository.signIn(name)
        // Signing in from inside the app returns to where the user was.
        if (navController.previousBackStackEntry?.destination?.route == Route.WELCOME) {
            restartAt(if (userRepository.data.value.followed.isEmpty()) Route.FOLLOW else Route.HOME)
        } else {
            navController.popBackStack()
        }
    }

    // Login and register replace each other, so back returns to the screen that opened them.
    fun switchTo(route: String) {
        val current = navController.currentDestination?.id ?: return
        navController.navigate(route) { popUpTo(current) { inclusive = true } }
    }

    fun goHomeAsGuest() {
        userRepository.continueAsGuest()
        restartAt(Route.HOME)
    }

    fun signOut() {
        userRepository.signOut()
        friendRepository.reset()
        restartAt(Route.WELCOME)
    }

    val reduceMotion = LocalReduceMotion.current

    // Short fade plus a small slide; back navigation mirrors the direction.
    NavHost(
        navController = navController,
        startDestination = Route.SPLASH,
        enterTransition = {
            if (reduceMotion) EnterTransition.None
            else fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 10 }
        },
        exitTransition = { if (reduceMotion) ExitTransition.None else fadeOut(tween(120)) },
        popEnterTransition = {
            if (reduceMotion) EnterTransition.None
            else fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 10 }
        },
        popExitTransition = {
            if (reduceMotion) ExitTransition.None
            else fadeOut(tween(120)) + slideOutHorizontally(tween(220)) { it / 10 }
        },
    ) {
        composable(Route.SPLASH) {
            SplashScreen(
                // Returning users and guests skip the welcome screen.
                onFinished = {
                    val saved = userRepository.session.value
                    restartAt(if (saved.username != null || saved.guest) Route.HOME else Route.WELCOME)
                },
            )
        }
        composable(Route.WELCOME) {
            WelcomeScreen(
                onLogin = { navController.navigate(Route.LOGIN) },
                onRegister = { navController.navigate(Route.REGISTER) },
                onGuest = ::goHomeAsGuest,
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
        composable(Route.GAMES) {
            val scores by scoreRepository.scores.collectAsStateWithLifecycle()
            GamesScreen(
                scores = scores,
                onPlay = { open("game/${it.name}") },
                onFriends = { open(Route.FRIENDS) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.GAME) { entry ->
            val back: () -> Unit = { navController.popBackStack() }
            when (Game.valueOf(requireNotNull(entry.arguments?.getString("game")))) {
                Game.Penalties -> PenaltyScreen(
                    viewModel(factory = viewModelFactory { initializer { PenaltyViewModel(scoreRepository) } }),
                    back,
                )
                Game.Trivia -> TriviaScreen(
                    viewModel(factory = viewModelFactory { initializer { TriviaViewModel(scoreRepository) } }),
                    back,
                )
                Game.Player -> PlayerScreen(
                    viewModel(factory = viewModelFactory { initializer { PlayerViewModel(scoreRepository) } }),
                    back,
                )
            }
        }
        composable(Route.FRIENDS) {
            val scores by scoreRepository.scores.collectAsStateWithLifecycle()
            FriendsScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { FriendsViewModel(friendRepository) } }),
                username = user,
                points = scores.points,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.SETTINGS) {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            SettingsScreen(
                user = user,
                avatarColor = account.profile.color,
                settings = settings,
                onChange = settingsRepository::update,
                onBack = { navController.popBackStack() },
                onProfile = { open(Route.PROFILE) },
                onFollowing = { open(Route.FOLLOW) },
                onPage = { open("settings/${it.name}") },
                onSignOut = ::signOut,
            )
        }
        composable(Route.SETTINGS_PAGE) { entry ->
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            val back: () -> Unit = { navController.popBackStack() }
            when (SettingsPage.valueOf(requireNotNull(entry.arguments?.getString("page")))) {
                SettingsPage.Notifications -> NotificationsScreen(settings, settingsRepository::update, back)
                SettingsPage.Privacy -> {
                    val deletion: DeleteAccountViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { DeleteAccountViewModel(authRepository, userRepository) }
                        },
                    )
                    val state by deletion.state.collectAsStateWithLifecycle()
                    LaunchedEffect(state.deleted) {
                        if (state.deleted) {
                            friendRepository.reset()
                            restartAt(Route.WELCOME)
                        }
                    }
                    PrivacyScreen(
                        signedIn = user != null,
                        settings = settings,
                        onChange = settingsRepository::update,
                        blocked = account.blocked,
                        onUnblock = { id -> userRepository.update { it.copy(blocked = it.blocked - id) } },
                        deletion = state,
                        onDelete = deletion::delete,
                        onDismissDelete = deletion::dismiss,
                        onBack = back,
                    )
                }
                SettingsPage.Help -> HelpScreen(back)
                SettingsPage.About -> AboutScreen(back)
            }
        }
        composable(Route.MATCHES) { entry ->
            MatchesScreen(
                viewModel = viewModel(
                    factory = viewModelFactory { initializer { MatchesViewModel(matchRepository, follow.starred) } },
                ),
                search = entry.arguments?.getString("search").toBoolean(),
                onMatch = ::openMatch,
                onStar = follow::toggleStar,
                onBack = { navController.popBackStack() },
                onTeam = ::openTeam,
                onTables = { openLeague(League.entries.first()) },
            )
        }
        composable(Route.MATCH) { entry ->
            val id = requireNotNull(entry.arguments?.getString("id"))
            val starred by follow.starred.collectAsStateWithLifecycle()
            val club by follow.favoriteClub.collectAsStateWithLifecycle()
            val nation by follow.favoriteNation.collectAsStateWithLifecycle()
            MatchDetailScreen(
                viewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            DetailViewModel(
                                matchRepository, chatRepository, predictionRepository,
                                mvpRepository, userRepository, id,
                            )
                        }
                    },
                ),
                starred = id in starred,
                username = user,
                // The chat shows the favorite club, or the national team when no club is chosen.
                favoriteTeam = FollowSamples.clubs.find { it.code == club }
                    ?: FollowSamples.nations.find { it.code == nation },
                onStar = { follow.toggleStar(id) },
                onBack = { navController.popBackStack() },
                onTeam = ::openTeam,
                onLeague = ::openLeague,
                onSignIn = { open(Route.LOGIN) },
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
            ProfileScreen(
                viewModel = viewModel(
                    factory = viewModelFactory { initializer { ProfileViewModel(matchRepository, userRepository) } },
                ),
                username = name,
                onBack = { navController.popBackStack() },
                onMatch = ::openMatch,
                onTeam = ::openTeam,
                onClub = follow::setFavoriteClub,
                onNation = follow::setFavoriteNation,
                onEditFollowing = { open(Route.FOLLOW) },
                onFriends = { open(Route.FRIENDS) },
            )
        }
        composable(Route.TEAM) { entry ->
            val code = requireNotNull(entry.arguments?.getString("code"))
            val followed by follow.followed.collectAsStateWithLifecycle()
            val starred by follow.starred.collectAsStateWithLifecycle()
            TeamScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { TeamViewModel(matchRepository, code) } }),
                followed = followed,
                starred = starred,
                onFollow = follow::toggle,
                onStar = follow::toggleStar,
                onMatch = ::openMatch,
                onTeam = ::openTeam,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.LEAGUE) { entry ->
            val league = League.valueOf(requireNotNull(entry.arguments?.getString("league")))
            val starred by follow.starred.collectAsStateWithLifecycle()
            LeagueScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { LeagueViewModel(matchRepository, league) } }),
                starred = starred,
                onStar = follow::toggleStar,
                onMatch = ::openMatch,
                onTeam = ::openTeam,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(matchRepository, follow.followed, follow.starred) } }),
                user = user,
                displayName = account.profile.displayName,
                avatarColor = account.profile.color,
                onTable = ::openLeague,
                onMatch = ::openMatch,
                onStar = follow::toggleStar,
                onGames = { navController.navigate(Route.GAMES) { launchSingleTop = true } },
                onFriends = { navController.navigate(Route.FRIENDS) { launchSingleTop = true } },
                onFavorites = { navController.navigate(Route.FOLLOW) },
                onNews = { navController.navigate(Route.NEWS) { launchSingleTop = true } },
                onProfile = { navController.navigate(Route.PROFILE) { launchSingleTop = true } },
                onExit = ::signOut,
                onSearch = { open("matches/true") },
                onViewAll = { open("matches/false") },
                onSettings = { open(Route.SETTINGS) },
                onNotifications = { open("settings/${SettingsPage.Notifications.name}") },
                onHelp = { open("settings/${SettingsPage.Help.name}") },
            )
        }
    }
}
