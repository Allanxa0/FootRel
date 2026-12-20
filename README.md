# FOOTREL

Android football app (news, matches, results, stats, teams, players) built with Kotlin, Jetpack Compose and Material 3 (MVVM). Frontend only for now.

## Implemented

- Branded loading screen (system splash plus animated Compose splash).
- Welcome screen, login and registration with field validation and loading/error states.
- Login screen shows Google and Facebook buttons. They are visual only: no authentication is connected yet.
- Guest access from the login screen ("Iniciar sin iniciar sesión").
- Home screen (first version): league selector (Premier League, LaLiga, Serie A, Bundesliga, Ligue 1), featured matches and match list. It runs on **sample data** (made-up fixtures and scores), not real results.
- Dark green theme based on the logo.

Authentication is a placeholder (`UnavailableAuthRepository`); there is no backend. Search, "view all" and the Favorites, Standings and Settings tabs are not implemented yet.

## Build and run

```
gradle :app:assembleDebug
```

There is no Gradle wrapper yet. CI (`.github/workflows/android.yml`) builds the debug APK and runs it on an emulator.

## Structure

See `PROJECT_MAP.md` for a one-line description of every file. Changes are listed in `CHANGELOG.md`.
