# Tiop

Tiop tells you what to eat today, given what is left, what you already ate this week and how much time you have. It
runs on the phone only: everything stays on it.

The context for Claude Code is in [`CLAUDE.md`](CLAUDE.md), which also links the product documents.

## Requirements

- A recent Android Studio (compatible with AGP 9.4), JDK 17
- An Android 10+ phone
- The Kit checked out next to this repository (`../Kit`): it holds the version catalog, the convention plugins, the
  glass surfaces and the detekt rules. See its README.

## Getting started

Open the folder in Android Studio and let it sync, or from a terminal:

```bash
./gradlew assembleDebug        # debug APK: app/build/outputs/apk/debug/
./gradlew installDebug         # installs on the connected phone
```

Checks run by CI on every pull request:

```bash
./gradlew ktlintCheck detekt testDebugUnitTest assembleDebug
```

Fix formatting with `./gradlew ktlintFormat`.

## Signing

- **debug**: Android Studio's local debug key, `applicationId` suffixed with `.debug`, so both variants can be
  installed side by side.
- **release**: copy `keystore.properties.example` to `keystore.properties` and fill it in. This file and the `.jks`
  files are ignored by git. Without it, the release build is unsigned.

Create the key once:

```bash
mkdir -p keystore
keytool -genkeypair -v -keystore keystore/tiop-release.jks -alias tiop -keyalg RSA -keysize 4096 -validity 10000
```

## Structure

```
app/                    application, navigation between features, bottom bar
feature/onboarding      « Bienvenue »
feature/today           « Aujourd'hui »
feature/recipes         « Recettes »
feature/places          « Carte »
feature/history         « Historique »
feature/settings        « Réglages »
core/design             theme, the Classic and Glass styles, components
core/data               DataStore preferences, Room database
core/engine             shared model and rules (pure Kotlin)
core/ai                 AI providers
config/                 detekt rules
.github/workflows/      CI workflow
```
