# Project Map

Package root: `app/src/main/java/com/footrel/app`

| Path | Responsibility |
|---|---|
| `MainActivity.kt` | Single activity. Applies language and theme preferences, holds the sample repositories and hosts the navigation graph. |
| `data/Football.kt` | Football models: `League` (five major leagues), `Team`, `Match`, `MatchStatus`, `Score`. |
| `data/MatchRepository.kt` | Match data contract (throws `IOException` when data cannot load). |
| `data/SampleMatchRepository.kt` | Temporary in-memory matches (real teams, made-up fixtures and scores) until a real data source exists. |
| `data/AuthRepository.kt` | Authentication contract, error types, and the temporary `UnavailableAuthRepository` and debug-only `TestAuthRepository`. |
| `data/MatchDetail.kt` | Match detail models: events, lineups (formation, bench, coach, unavailable players), grouped stats, league standings, and the half-time score helper. |
| `ui/detail/MatchDetailScreen.kt` | Match detail screen: scoreboard with scorers, tab selector and tab content. |
| `ui/detail/DetailTabs.kt` | Events timeline and grouped stats tabs. |
| `ui/detail/Lineups.kt` | Lineups tab: both teams on one pitch, player avatars, coaches, bench and unavailable players. |
| `ui/detail/Standings.kt` | Standings tab: league table with the match teams highlighted and a zone legend. |
| `ui/detail/MatchIcons.kt` | `EventIcon`: vector icons for goals, cards and substitutions. |
| `ui/detail/DetailViewModel.kt` | Match detail, chat and poll state. |
| `ui/detail/Summary.kt` | Summary tab of finished matches. |
| `data/Settings.kt` | Preference models and `SettingsRepository` (SharedPreferences). |
| `data/Friends.kt` | Friend models, `FriendRepository` contract and sample with one example friend. |
| `data/Games.kt` | Minigame scores and `GameScoreRepository` (saved through `UserRepository`). |
| `data/GameSamples.kt` | Trivia questions and player riddles. |
| `data/LocalizedText.kt` | Sample content in both languages. |
| `data/UserData.kt`, `UserRepository.kt` | Session and per-account data models; local persistence. |
| `data/Mvp.kt`, `ui/detail/Mvp.kt` | MVP voting contract, sample and tab. |
| `data/Search.kt` | Accent-insensitive team search. |
| `ui/detail/PlayerSheet.kt` | Player detail sheet. |
| `ui/team/`, `ui/league/` | Team and competition screens with their ViewModels. |
| `ui/account/` | Account deletion state. |
| `ui/auth/Messages.kt` | Maps field and auth errors to user messages. |
| `ui/components/AutoRefresh.kt`, `Chips.kt`, `GuestPrompt.kt`, `TeamRow.kt` | Periodic reload, filter chips, sign-in prompt and team row. |
| `ui/settings/` | `SettingsScreen.kt` hub; `SettingsPages.kt` notifications, privacy, help and about. |
| `ui/matches/` | All matches with search and filters, and its ViewModel. |
| `ui/components/Rows.kt` | Navigation row, switch row and information dialog. |
| `ui/components/Share.kt` | System share sheet helper. |
| `ui/components/Language.kt`, `Locales.kt` | Per-app language context and the locale used for dates. |
| `data/Chat.kt` | Chat message model, `ChatRepository` contract and in-memory sample. |
| `data/Prediction.kt` | Poll models, `PredictionRepository` contract and in-memory sample. |
| `data/News.kt` | News models, `NewsRepository` contract and placeholder stories. |
| `data/User.kt` | Sample user ID and `ChatAuthor`. |
| `ui/detail/Chat.kt` | Chat message row and input box. |
| `ui/detail/Predictions.kt` | Winner poll and recent results of both teams. |
| `ui/detail/MatchInfo.kt` | Info tab: one card per match fact. |
| `ui/news/` | News screen and ViewModel (category filter, sample stories). |
| `ui/profile/ProfileScreen.kt` | User profile: ID, counters, favorite club and nation, followed teams. |
| `ui/components/Animations.kt` | `appear` entrance modifier and `LiveDot`. |
| `ui/components/StarButton.kt` | Favorite match toggle and the matching share button. |
| `ui/components/UserAvatar.kt` | Initial-based user picture placeholder. |
| `ui/games/` | Minigames hub, penalty shootout, trivia and guess-the-player screens with their ViewModels; `Quiz.kt` shared answer and end-of-game UI. |
| `ui/friends/` | Friends screen and ViewModel: list, invite, requests and ranking. |
| `ui/components/SectionScreen.kt` | Layout shared by secondary sections. |
| `data/FollowSamples.kt` | Temporary catalog of clubs and national teams to follow. |
| `ui/follow/` | Follow screen (step 1 clubs, step 2 national teams) and ViewModel (saved favorites). |
| `ui/home/UserMenu.kt` | Account menu bottom sheet. |
| `navigation/AppNavHost.kt` | Route definitions and navigation graph (splash, welcome, login, register, follow, home); holds the signed-in username; creates the ViewModels. |
| `ui/theme/` | `Color.kt` brand palette, gradient and glass colors; `Theme.kt` Material 3 dark/light schemes (dark by default), typography and the pure black and reduced motion locals. |
| `ui/components/` | Reusable UI: `Buttons.kt` (primary, secondary, glass icon button), `Fields.kt` (text and password fields), `Motion.kt` (press feedback), `Surfaces.kt` (screen backdrop, glass card), `BrandLogo.kt` (logo with glow), `Social.kt` (social sign-in button, labeled divider); `Buttons.kt` also holds `SubtleLink`. |
| `ui/home/HomeScreen.kt` | Home screen: header, league chips, featured pager, match list, loading/empty/error states, floating nav bar. |
| `ui/home/HomeViewModel.kt` | Home state (selected league + content) and loading of matches. |
| `ui/home/LeagueChips.kt` | Scrollable league selector chips. |
| `ui/home/MatchCards.kt` | Team badge placeholder, featured match card and match list card. |
| `ui/home/HomeNavBar.kt` | Floating bottom navigation bar and `HomeTab`. |
| `ui/splash/SplashScreen.kt` | Animated branded loading screen; first destination of the graph. |
| `ui/welcome/WelcomeScreen.kt` | Welcome screen with logo, headline and login/register actions in a glass card. |
| `ui/auth/AuthLayout.kt` | Shared backdrop, glass back button, heading, snackbar slot, failure message and screen-switch link for auth screens. |
| `ui/auth/Validation.kt` | Input validation rules, password strength and username suggestions. |
| `ui/auth/Login*.kt`, `Register*.kt` | Screen and ViewModel (state + actions) for login and registration. Both show the Google/Facebook buttons (UI only). |

Resources: `res/values-en/strings.xml` (English text), `res/drawable/ic_goal.xml`, `ic_globe.xml`, `ic_palette.xml`, `res/values/strings.xml` (UI text, Spanish; `app_name` is the installed label, `brand_wordmark` the on-screen title), `res/values/themes.xml` and `res/values-v31/themes.xml` (app theme and system splash), `res/values/colors.xml` (splash background), `res/drawable-nodpi/logo.png` (brand logo, also used as launcher icon), `res/drawable/splash_icon.xml` (logo inset for the system splash), `res/drawable/ic_google.xml` and `ic_facebook.xml` (provider logos), `ic_news.xml`, `ic_star_filled.xml`, `ic_ball.xml`, `ic_card.xml`, `ic_swap.xml`, `ic_person.xml` and `ic_medical.xml` (match event and player icons).

CI: `.github/workflows/android.yml` builds the debug APK, publishes it, and smoke-runs the app on an emulator (screenshot + logcat as artifacts).
