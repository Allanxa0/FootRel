# Project Map

Package root: `app/src/main/java/com/footrel/app`

| Path | Responsibility |
|---|---|
| `MainActivity.kt` | Single activity. Applies theme and hosts the navigation graph. |
| `data/AuthRepository.kt` | Authentication contract, error types, and the temporary `UnavailableAuthRepository`. |
| `navigation/AppNavHost.kt` | Route definitions and navigation graph; creates the auth ViewModels. |
| `ui/theme/` | `Color.kt` brand palette, `Theme.kt` Material 3 dark/light schemes. |
| `ui/components/` | Reusable UI: `Buttons.kt` (primary/secondary), `Fields.kt` (text and password fields). |
| `ui/welcome/WelcomeScreen.kt` | Welcome screen with logo and login/register actions. |
| `ui/auth/AuthLayout.kt` | Shared frame, failure message and screen-switch link for auth screens. |
| `ui/auth/Validation.kt` | Input validation rules and mapping of errors to user messages. |
| `ui/auth/Login*.kt`, `Register*.kt` | Screen and ViewModel (state + actions) for login and registration. |

Resources: `res/values/strings.xml` (UI text, Spanish), `res/drawable-nodpi/logo.png` (brand logo, also used as launcher icon).

CI: `.github/workflows/android.yml` builds the debug APK, publishes it, and smoke-runs the app on an emulator (screenshot + logcat as artifacts).
