# LibreWellbeing

> This project is feature complete. There will be no further updates unless someone requests one.

A digital wellbeing app for Android that keeps all usage data on the device. Kotlin, Jetpack Compose and Material 3 Expressive.

![Timeline, statistics, patterns, insights, app details and settings](.github/screenshots.webp)

- Timeline of every day: each use and each break, exact to the second, with a 24 hour ribbon
- Statistics by week or day: usage, app opens and unlocks, with an app ranking and patterns
- Pause recording, pause during calls, exclude apps, delete history
- Optional daily recap
- CSV and JSON export

There is no internet permission. Time that was not recorded is shown as a gap, never as zero.

## Modules

| Module | Contents |
| --- | --- |
| `:domain` | Tracking engine, reports and interfaces in pure Kotlin |
| `:data` | Android usage events, Room, DataStore and export |
| `:app` | Compose UI and background collection |

## Build

Requires JDK 17 and Android SDK Platform 37.2. The SDK location belongs in `local.properties`.

```bash
./gradlew :app:assembleDebug
./gradlew :app:lintDebug :data:lintDebug
```

Compiler and lint warnings fail the build. Minimum Android version is 13 (API 33).

## Release

Set `versionName` and raise `versionCode` in `app/build.gradle.kts`, then push a matching tag such as `v1.0`. GitHub Actions builds, signs and publishes the APK.

The workflow needs two repository secrets: `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD`.

## License

Apache 2.0, see [LICENSE](LICENSE). The bundled Google Sans Flex font is under the [SIL Open Font License](licenses/GoogleSansFlex-OFL.txt). Icons are Material Symbols, Apache 2.0.
