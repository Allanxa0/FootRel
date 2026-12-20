# FOOTREL

Android football app (news, matches, results, stats, teams, players). Kotlin, Jetpack Compose, Material 3, MVVM. Frontend only for now; work in small stages and build only what is asked.

## Commands

- Debug APK: `gradle :app:assembleDebug` (no Gradle wrapper yet)
- CI: `.github/workflows/android.yml` (build, APK release, emulator smoke run)

## Stack

- Kotlin, Compose, Material 3, Coroutines/Flow.
- Planned, add only when a task needs them: Room, Retrofit or Ktor, Coil.
- Dependency versions live in `gradle/libs.versions.toml`. Do not add or upgrade dependencies without approval.

## Architecture

- Flow: Composable -> ViewModel (StateFlow) -> Repository -> data source.
- UI state is immutable and models loading, success, error and empty.
- No business logic in Composables. API calls stay in the data layer; map DTOs before they reach the UI.
- Do not add layers, modules or libraries without approval.

## Code

- Short, natural names. Small, focused functions. Reuse `ui/components` before creating new ones.
- No deprecated APIs.
- Comments in English, only for non-obvious decisions. KDoc for public contracts.
- Catch exceptions only when there is a real recovery. Never hide failures behind default values.

## Design

- Green is the brand color; use the theme in `ui/theme` for color, type and spacing.
- Do not change existing designs without authorization.
- Content descriptions on meaningful icons and images, 48dp minimum touch targets, sufficient contrast, never color alone to convey meaning.
- Layouts must adapt to different screen sizes.

## Security

- No secrets or keys in source or workflows; use `local.properties` or GitHub Secrets.
- HTTPS only. Never log passwords or tokens. Validate user input.

## Working rules

- Read `PROJECT_MAP.md` first, then only the files relevant to the task.
- Modify only what the task needs. Do not invent classes, functions or APIs.
- Talk to me in Spanish. Code, comments, commits and docs are in English.
- Never commit or push without explicit authorization.

## Docs: update in the same task

- `CHANGELOG.md`: dated entries grouped as Added, Changed, Fixed, Removed. Never delete old entries. Only implemented work.
- `PROJECT_MAP.md`: one line per file describing its responsibility. Update it when a file's role changes.
- `README.md`: keep in sync with the project: description, implemented features, how to build and run, structure overview, current status. Never list planned features as done.

## Commits

Conventional Commits, English, lowercase: `type(scope): description`.
Types: feat, fix, refactor, perf, docs, style, test, build, ci, chore.
No vague messages like "updates".

After every task that changes files, give me one ready-to-use commit message covering all the changes of that task, in a single code block:
- A Conventional Commits title that summarizes the whole task.
- Then a blank line and a bullet list, one line per logical change, each also in `type(scope): description` format.
- Do not split it into numbered separate commits. I will apply everything as one commit.
- Do not run `git commit` or `git push` myself; only provide the message.

## CI

- Edit the workflow only when a change affects it (Gradle, JDK, SDK, paths, build variants).
- Never claim a workflow passed unless the run was verified.
