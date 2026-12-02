# AndroidBase

An opinionated starter template for new Android apps. Clone it (or use it as a GitHub
"template repository"), open it in Android Studio, and start building — the Gradle setup,
architecture, and one working feature are already in place.

## Stack

| Area | Choice |
|---|---|
| Build | Gradle 9 (Kotlin DSL) + version catalog (`gradle/libs.versions.toml`), AGP 9 with built-in Kotlin |
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM (ViewModel + `StateFlow`) |
| minSdk / target / compile | 24 / 36 / 37.2 |
| Persistence | Room (offline-first cache) |
| Networking | Retrofit + OkHttp + kotlinx.serialization |
| DI | Hilt |
| Async | Coroutines + Flow |
| Testing | JUnit4 + MockK + Turbine (unit) · Compose UI test (instrumented) |
| Linting | ktlint + Android lint |
| CI | GitHub Actions (`.github/workflows/ci.yml`): wrapper validation, lint, unit tests, debug build |

## Prerequisites

- **Android Studio** (latest stable), or the command-line SDK + JDK 17 or newer
  (AGP 9.5 requires 17; CI uses 21).
- **compileSdk 37.2** (needed by current AndroidX releases) with **targetSdk 36**. compileSdk
  only decides which APIs you can call; targetSdk sets runtime behavior, so raise it on
  purpose and test when you do.
- AGP 9 compiles Kotlin itself ("built-in Kotlin"), so there is no `kotlin-android` plugin.
  The Compose and serialization compiler plugins pin the Kotlin version. Kotlin stays on 2.4.x
  until Hilt can read Kotlin 2.5 metadata.

## Quick start

Open in Android Studio and press Run, or from the command line:

```sh
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # run JVM unit tests
./gradlew connectedAndroidTest # run Compose UI tests (needs a device/emulator)
./gradlew ktlintCheck          # lint      (./gradlew ktlintFormat to auto-fix)
```

The sample **Posts** feature fetches from
[JSONPlaceholder](https://jsonplaceholder.typicode.com), caches into Room, and renders
loading / error / loaded states with list → detail navigation.

## Project structure

```
gradle/libs.versions.toml     # single source of truth for dependency versions
gradle/wrapper/               # Gradle wrapper, pinned by distributionSha256Sum
.github/workflows/ci.yml      # wrapper validation + lint + tests + build on every PR
.github/dependabot.yml        # weekly updates for Gradle deps and the pinned actions
app/build.gradle.kts          # module config (SDK levels, plugins, dependencies)
app/src/main/java/studio/jellyontoast/androidbase/
  AndroidBaseApplication.kt   # @HiltAndroidApp
  MainActivity.kt             # @AndroidEntryPoint, sets Compose content
  navigation/AppNavHost.kt    # NavHost + routes
  ui/theme/                   # Compose Material 3 theme
  core/
    database/AppDatabase.kt   # Room database
    di/NetworkModule.kt       # Hilt: Retrofit/OkHttp/Json/Api
    di/DatabaseModule.kt      # Hilt: Room database + DAOs
  feature/posts/              # the one end-to-end example feature
    model/Post.kt             # domain model
    data/PostDto.kt           # network model (kotlinx.serialization) + mapping
    data/PostEntity.kt        # Room entity + mapping
    data/PostApi.kt           # Retrofit interface
    data/PostDao.kt           # Room DAO
    data/PostRepository.kt    # single source of truth (offline-first)
    ui/PostListViewModel.kt   # @HiltViewModel exposing StateFlow<PostListUiState>
    ui/PostListScreen.kt      # stateful screen + stateless PostListContent (+ @Preview)
    ui/PostDetailViewModel.kt
    ui/PostDetailScreen.kt
app/src/test/...              # JVM unit tests (MockK + Turbine)
app/src/androidTest/...       # Compose UI test
```

## Architecture at a glance

- **UI** (`*Screen`) is stateless where it matters: `PostListContent` takes a `uiState` and
  callbacks, so it's previewable and testable without Hilt.
- **ViewModel** exposes a single `StateFlow<UiState>` and injects its repository via Hilt
  constructor injection.
- **Repository** is the single source of truth: the UI observes Room (`observePosts()`), and
  `refreshPosts()` pulls from the network and upserts into the cache (offline-first).
- **Models are separated by layer**: `PostDto` (network) → `PostEntity` (storage) → `Post`
  (domain), each with a mapping function, so the API shape and DB schema can evolve
  independently.

## Adding a feature

1. Create `feature/<name>/` with `model/`, `data/`, and `ui/` packages.
2. Add a Retrofit interface and/or Room DAO+Entity; provide them from a Hilt module (or add
   `@Inject constructor` to a repository, as `PostRepository` does).
3. Register new `@Entity` types in `AppDatabase` and bump the version.
4. Add an `@HiltViewModel` exposing a `StateFlow`, a stateless `Content` composable, and a
   route in `AppNavHost`.
5. Write a unit test with a `mockk` repository (see `PostListViewModelTest`).

## Security defaults

- **Gradle wrapper**: `gradle-wrapper.properties` pins the distribution with
  `distributionSha256Sum`, and CI runs `gradle/actions/wrapper-validation`. To upgrade, run
  `./gradlew wrapper --gradle-version <v> --gradle-distribution-sha256-sum <sha>`, taking the
  `-bin.zip` checksum from https://gradle.org/release-checksums/.
- **Backups**: the backup rules (`res/xml/data_extraction_rules.xml`, `res/xml/backup_rules.xml`)
  keep the Room database, SharedPreferences and DataStore out of Google Drive backups and
  device-to-device transfers, so session tokens never leave the device. Store tokens in
  DataStore (or `noBackupFilesDir`), not in a new folder the rules don't cover.
- **HTTP logging**: debug builds log request lines and headers only, with `Authorization`,
  `Cookie` and `Set-Cookie` redacted. Release builds don't add the logger at all. Don't raise
  the level to `BODY`; bodies carry sign-in codes and tokens.
- **Secrets**: `.gitignore` excludes keystores, `keystore.properties`, `*.p12`/`*.p8`/`*.pem`,
  service-account JSON, `.env*` and Sentry CLI config. Signing keys and upload credentials go in
  GitHub Actions secrets. `google-services.json` is *not* ignored: it identifies the Firebase
  project and isn't secret. Restrict its API key to your package name and signing SHA-1s in
  the Google Cloud console.
- **CI**: the workflow runs with a read-only `GITHUB_TOKEN` and pins every third-party action to
  a full commit SHA. Keep both when you add jobs.

## Renaming for a new project

1. In `app/build.gradle.kts`, change `namespace` and `applicationId`.
2. In `settings.gradle.kts`, change `rootProject.name`.
3. Rename the package directory `studio/jellyontoast/androidbase/` and update `package`
   declarations (Android Studio: right-click package → Refactor → Rename).
4. Update `AndroidBaseApplication`, the theme name, and `@string/app_name`.
