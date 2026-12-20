# Project Map

Package root: `app/src/main/java/com/footrel/app`

| Path | Responsibility |
|---|---|
| `MainActivity.kt` | Single activity. Applies theme and hosts the navigation graph. |
| `data/Football.kt` | Football models: `League` (five major leagues), `Team`, `Match`, `MatchStatus`, `Score`. |
| `data/MatchRepository.kt` | Match data contract (throws `IOException` when data cannot load). |
| `data/SampleMatchRepository.kt` | Temporary in-memory matches (real teams, made-up fixtures and scores) until a real data source exists. |
| `data/AuthRepository.kt` | Authentication contract, error types, and the temporary `UnavailableAuthRepository`. |
| `navigation/AppNavHost.kt` | Route definitions and navigation graph (splash, welcome, login, register, home); creates the ViewModels. |
| `ui/theme/` | `Color.kt` brand palette, gradient and glass colors; `Theme.kt` Material 3 dark/light schemes (dark by default) and typography. |
| `ui/components/` | Reusable UI: `Buttons.kt` (primary, secondary, glass icon button), `Fields.kt` (text and password fields), `Surfaces.kt` (screen backdrop, glass card), `BrandLogo.kt` (logo with glow), `Social.kt` (social sign-in button, labeled divider); `Buttons.kt` also holds `SubtleLink`. |
| `ui/home/HomeScreen.kt` | Home screen: header, league chips, featured pager, match list, loading/empty/error states, floating nav bar. |
| `ui/home/HomeViewModel.kt` | Home state (selected league + content) and loading of matches. |
| `ui/home/LeagueChips.kt` | Scrollable league selector chips. |
| `ui/home/MatchCards.kt` | Team badge placeholder, featured match card and match list card. |
| `ui/home/HomeNavBar.kt` | Floating bottom navigation bar and `HomeTab`. |
| `ui/splash/SplashScreen.kt` | Animated branded loading screen; first destination of the graph. |
| `ui/welcome/WelcomeScreen.kt` | Welcome screen with logo, headline and login/register actions in a glass card. |
| `ui/auth/AuthLayout.kt` | Shared backdrop, glass back button, heading, snackbar slot, failure message and screen-switch link for auth screens. |
| `ui/auth/Validation.kt` | Input validation rules and mapping of errors to user messages. |
| `ui/auth/Login*.kt`, `Register*.kt` | Screen and ViewModel (state + actions) for login and registration. Login also shows the Google/Facebook buttons (UI only, no authentication) and the guest link. |

Resources: `res/values/strings.xml` (UI text, Spanish; `app_name` is the installed label, `brand_wordmark` the on-screen title), `res/values/themes.xml` and `res/values-v31/themes.xml` (app theme and system splash), `res/values/colors.xml` (splash background), `res/drawable-nodpi/logo.png` (brand logo, also used as launcher icon), `res/drawable/splash_icon.xml` (logo inset for the system splash), `res/drawable/ic_google.xml` and `ic_facebook.xml` (provider logos).

CI: `.github/workflows/android.yml` builds the debug APK, publishes it, and smoke-runs the app on an emulator (screenshot + logcat as artifacts).
