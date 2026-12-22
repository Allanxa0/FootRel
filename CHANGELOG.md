# Changelog

## 2026-12-22

### Added
- News and profile are reachable: the news item replaces the standings item in the navigation bar and "Ver perfil" opens the profile.
- Match chat, predictions tab (upcoming matches only, with sample recent results) and the redesigned info tab are connected to the match detail.
- Favorite club and national team, kept in memory.

### Changed
- The match header shows the competition and a pulsing live dot; match cards use the new live dot and favorite star.
- Line-ups are labeled as probable before kickoff.

### Removed
- Local match comments, replaced by the chat.

### Fixed
- Build failure caused by missing strings, colors, state and models used by the new screens.

## 2026-12-21

### Added
- Standings tab in the match detail: league table of the match competition with the two teams highlighted, a zone legend, and extra columns on wide screens. National team matches show an unavailable message. Sample data only.
- Lineups: both teams on a single pitch with formation headers, player avatar placeholders, event badges, coaches, bench and unavailable players (injured or suspended).
- Vector icons for goals, cards, substitutions, players and injuries (`ic_ball`, `ic_card`, `ic_swap`, `ic_person`, `ic_medical`) and the `EventIcon` component.
- Card and table zone colors in the theme.

### Changed
- Follow flow: Continue on the clubs step now opens the national teams step; only that step finishes. Back from it returns to clubs.
- Events tab is a single continuous timeline with assists, substitution details, and half-time and kickoff markers instead of one card per event.
- Scorers moved below the crests and score, grouped by player with all their minutes.
- Stats tab groups statistics (general, attack, defense, distribution, discipline) in cards, with the leading side highlighted by a pill.
- The match detail tabs gained "Clasificación"; emoji marks were replaced by vector icons.
- Pitch turf is darker so white player names stay legible.

### Removed
- Goal animation (`GoalCrest`); the scoreboard shows a plain crest. The test goal buttons on live matches remain.
- Per-team lineup selector, now that both lineups share one pitch.

## 2026-12-20

### Added
- CI signing with a fixed key from GitHub Secrets; version code follows the run number.
- Match detail with events, lineups, stats, comments, info and goal animation (sample data).
- Following feed, match stars, minigames and friends sections.
- Screen transitions, press feedback and list animations.
- User menu, follow screen for clubs and national teams, usernames, social buttons on registration, debug-only `admin` login.

### Changed
- Guest access moved to the welcome screen; login accepts username or email.

## 2026-12-20 (home screen)

### Added
- Home screen (first version): greeting header, league selector, featured-match carousel with page dots, match list for the selected league and a floating bottom navigation bar.
- League selector with the five major leagues (Premier League, LaLiga, Serie A, Bundesliga, Ligue 1). Selecting one reloads the home content with loading, empty and error (retry) states.
- Match domain models (`League`, `Team`, `Match`, `MatchStatus`), the `MatchRepository` contract and a temporary `SampleMatchRepository` with made-up fixtures and scores.
- "Iniciar sin iniciar sesión" link on the login screen: small, underlined and muted so it stays secondary to signing in. It opens the home screen as a guest.
- `SubtleLink` component for low-emphasis actions.

### Changed
- The installed app name (launcher label) is now "FootRel" instead of all caps. The "FOOTREL" wordmark on the splash and welcome screens is unchanged and now uses its own string (`brand_wordmark`).
- Navigation: a successful login or registration now also opens the home screen, and the auth screens are removed from the back stack. `AppNavHost` receives a `MatchRepository` and no longer takes `onAuthenticated`.
- Search, "view all" and the Favorites, Standings and Settings tabs show an "available soon" message until those features exist.

## 2026-12-20

### Changed
- Redesigned the welcome, login and registration screens following the new reference: dark green gradient backdrop with glow, glass cards, pill buttons with the brand gradient, glass text fields and round glass back button.
- The app theme is now dark by default (the brand look is dark-first) and uses heavier title weights; system bar icons stay light.
- Redesigned the system splash (Android 12+): dark background with the logo inset so it is no longer cropped in a white circle; earlier versions use the same dark window background.

### Added
- Branded animated loading screen (`SplashScreen`) shown after the system splash, before the welcome screen.
- "Continue with Google" and "Continue with Facebook" buttons on the login screen. Frontend only: they show an "available soon" message and do not authenticate.
- Reusable components: `ScreenBackground`, `GlassCard`, `BrandLogo`, `GlassIconButton`, `SocialButton`, `LabeledDivider`.

### Added (CI)
- GitHub Actions workflow (`.github/workflows/android.yml`): builds the debug APK on every push, uploads it as an artifact, publishes it to a rolling `dev-latest` pre-release on `main`/`master`, and runs the app on an emulator capturing a screenshot and logcat.

## 2026-12-19

### Added
- Initial Android project setup: Kotlin, Jetpack Compose, Material 3, Navigation Compose, centralized versions in `libs.versions.toml`.
- FOOTREL theme (dark and light) based on the logo's green palette.
- Welcome screen with logo and entry points to login and registration.
- Login and registration screens with field validation, loading and error states.
- Authentication contract (`AuthRepository`) with a temporary implementation that reports the service as unavailable.
- Navigation graph: welcome, login and register.
