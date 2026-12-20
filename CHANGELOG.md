# Changelog

## 2026-12-20

### Added
- GitHub Actions workflow (`.github/workflows/android.yml`): builds the debug APK on every push, uploads it as an artifact, publishes it to a rolling `dev-latest` pre-release on `main`/`master`, and runs the app on an emulator capturing a screenshot and logcat.

## 2026-12-19

### Added
- Initial Android project setup: Kotlin, Jetpack Compose, Material 3, Navigation Compose, centralized versions in `libs.versions.toml`.
- FOOTREL theme (dark and light) based on the logo's green palette.
- Welcome screen with logo and entry points to login and registration.
- Login and registration screens with field validation, loading and error states.
- Authentication contract (`AuthRepository`) with a temporary implementation that reports the service as unavailable.
- Navigation graph: welcome, login and register.
