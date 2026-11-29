# Forkluck

A decision-first recipe app. Every search returns exactly **two** recipe variants — one lighter,
one faster — and nothing else. There is no catalogue, no browsing, no favourites in this build.

Kotlin Multiplatform + Compose Multiplatform (Android + iOS), MVVM with immutable `UiState`,
Koin, Ktor, kotlinx.serialization, Supabase REST, and RevenueCat.

## Modules

| Module | Contents |
| --- | --- |
| `:composeApp` | shared Compose UI, navigation, screens, view models |
| `:core:designsystem` | tokens, three mode themes, shared components, bundled fonts |
| `:core:model` | pure Kotlin domain models (no platform/framework imports) |
| `:core:data` | repository interfaces, in-memory fakes, persistent preference store, Ktor/Supabase implementation, DI |
| `:core:subscriptions` | `PurchaseService` boundary, entitlement state, RevenueCat wrapper |
| `:androidApp` | Android entry point, build config, debug-only design screen |
| `iosApp` | SwiftUI host and Xcode project |

`DESIGN.md` is the source of truth for every visual decision. `:core:designsystem` is the only place
that may contain colours, radii, spacing or type sizes.

## Requirements

- JDK 21 **with `javac`** (a JRE-only install fails the Android compile)
- Android SDK with platform 37; set `sdk.dir` in `local.properties` or `ANDROID_HOME`
- Xcode 15+ and a Mac for the iOS target
- Gradle 9.6 via the wrapper (no local Gradle needed)

## Android

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug          # with a device/emulator attached
```

The debug build also installs a second launcher entry, **Forkluck DS**, which renders every design
system component in all three modes. It lives in `androidApp/src/debug` and is not compiled into
release builds.

## iOS

```bash
open iosApp/iosApp.xcodeproj
```

- Set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` for device builds (simulator works with an
  empty team).
- The build phase runs `:composeApp:embedAndSignAppleFrameworkForXcode` automatically.
- Shared code compiles for iOS on any host, but the framework link and Xcode build require macOS.

## Keys and local secrets

Nothing secret is committed. Android reads `local.properties` (or environment variables); iOS reads
a gitignored `Local.xcconfig`.

| Purpose | Android (`local.properties`) | Environment | iOS (`iosApp/Configuration/Local.xcconfig`) |
| --- | --- | --- | --- |
| Supabase URL | `supabase.url` | `SUPABASE_URL` | `SUPABASE_URL` |
| Supabase anon key | `supabase.anonKey` | `SUPABASE_ANON_KEY` | `SUPABASE_ANON_KEY` |
| Use the remote recipe backend | `forkluck.remoteRecipes=true` | `FORKLUCK_REMOTE_RECIPES=true` | `FORKLUCK_REMOTE_RECIPES=YES` |
| RevenueCat public SDK key | `revenuecat.apiKey` | `REVENUECAT_API_KEY` | `REVENUECAT_API_KEY` |

For iOS, copy `iosApp/Configuration/Local.xcconfig.example` to `Local.xcconfig`. xcconfig treats
`//` as a comment, so write URLs as `https:/$()/your-project.supabase.co`.

A blank RevenueCat key keeps the app on the explicit store-unavailable service; a blank Supabase
key keeps the offline in-memory catalogue.

## Tests

```bash
./gradlew testAndroidHostTest                 # shared view-model tests (Turbine) in every module
./gradlew :androidApp:testDebugUnitTest       # Robolectric: two-card parity + design screenshots
./gradlew :androidApp:assembleDebug
```

Screenshots are written to `androidApp/build/outputs/roborazzi`. CI (`.github/workflows/ci.yml`)
runs the Android build, the shared tests and the unit tests on every pull request.

## Known limits in this build

- iOS purchases are not wired: `:core:subscriptions` has an explicit iOS actual that reports the
  store as unavailable until the RevenueCat iOS SDK (CocoaPods) is added on macOS.
- Onboarding answers and the completed flag persist (JSON over `SharedPreferences` /
  `NSUserDefaults`), so the questionnaire is first-run only. Profile re-edits the same answers. The
  free daily re-query counter is still in memory and resets when the process dies.
- Voice input is on-device speech recognition (`SpeechRecognizer` on Android, `SFSpeechRecognizer`
  on iOS). iOS needs a real device and the two usage descriptions in `Info.plist`; the simulator may
  report speech as unavailable.
- No account deletion flow (marked TODO in Profile), no favourites, no grocery list, no history.
- Recipe detail navigation carries the variant id; Results stays on the back stack so the pair
  survives returning from Detail or Cook.

## Credits

- Welcome illustration: **unDraw** by Katerina Limpitsouni (https://undraw.co), free for commercial
  use. `animation.svg` is the original source; the app ships a recolored copy at
  `design/welcome_hero.recolored.svg`, generated into a Compose `ImageVector`
  (`WelcomeHeroArtwork.kt`) because Compose Multiplatform's Android actual cannot decode SVG.
- Fraunces and Inter are bundled under the SIL Open Font License; licences live in
  `core/designsystem/licenses/`.
