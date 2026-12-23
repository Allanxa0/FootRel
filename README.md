# FOOTREL

Android football app (news, matches, results, stats, teams, players) built with Kotlin, Jetpack Compose and Material 3 (MVVM). Frontend only for now.

## Implemented

- Branded loading screen (system splash plus animated Compose splash).
- Welcome screen, login and registration with field validation and loading/error states.
- Login screen shows Google and Facebook buttons. They are visual only: no authentication is connected yet.
- Guest access from the login screen ("Iniciar sin iniciar sesión").
- Home screen (first version): league selector (Premier League, LaLiga, Serie A, Bundesliga, Ligue 1), featured matches and match list. It runs on **sample data** (made-up fixtures and scores), not real results.
- Dark green theme based on the logo.

Authentication is a placeholder (`UnavailableAuthRepository`); there is no backend.

## Build and run

```
gradle :app:assembleDebug
```

There is no Gradle wrapper yet. CI (`.github/workflows/android.yml`) builds the debug APK and runs it on an emulator.

## Structure

See `PROJECT_MAP.md` for a one-line description of every file. Changes are listed in `CHANGELOG.md`.

## Latest additions (frontend only)

- Match detail with events timeline, lineups on a single pitch (bench, coaches, unavailable players), grouped stats and a league standings tab (sample data).
- Following feed and match stars.
- Match tabs follow the match state; finished matches have a summary; matches can be shared.
- All-matches screen with search and filters.
- Playable minigames (penalty shootout, trivia, guess the player) with in-memory scores.
- Friends screen with one example friend, invites, requests by ID and ranking (nothing is sent).
- Settings: language (Spanish, English), appearance, reduced motion, notification and privacy choices (saved on the device), help and about. Notifications are not delivered yet and account actions need a server.
- User menu, two-step follow flow (clubs, then national teams; not persisted), usernames.
- Debug builds: user `admin` signs in without a password.

- Match chat and winner predictions (upcoming matches), kept in memory with invented data.
- News section with placeholder stories, and a user profile with favorite club and national team.

## Signing

Set the `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD` repository secrets (key alias `footrel`) so new builds update installed ones.
