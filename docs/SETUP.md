# Developer Setup

## Current status

The Android project shell is initialized in `android/`. It uses Kotlin, Jetpack Compose, and a single application module. The UI foundation is not yet connected to a real WireGuard tunnel.

## Required tools

- Android Studio stable channel.
- JDK 17.
- Android SDK Platform 36 and matching build tools.
- Gradle 8.13 (the CI workflow installs this version directly).
- Git.
- Optional: Ubuntu LTS VPS for later WireGuard server testing.

The project currently pins Android Gradle Plugin 8.13.2, Kotlin 2.2.20, Compose BOM 2026.11.01, and Java 17. These are fixed versions, not dynamic version ranges.

## Clone and open

```bash
git clone https://github.com/Abusaeed-bd/MilkyWay-VPN.git
cd MilkyWay-VPN
```

Open the `android/` directory in Android Studio and allow Gradle sync to complete.

## Build from a terminal

The repository currently uses a directly installed Gradle 8.13 in CI and does not yet commit Gradle Wrapper scripts. If Gradle 8.13 is installed locally:

```bash
cd android
gradle test
gradle assembleDebug
```

To generate a Gradle Wrapper locally after installing Gradle 8.13:

```bash
gradle wrapper --gradle-version 8.13
```

Review and commit the generated `gradlew`, `gradlew.bat`, and `gradle/wrapper/` files before switching CI to wrapper-based builds.

## App status

- Home, Servers, and Settings Compose screens are present.
- The Connect button does not fake a connected state.
- No server endpoint, client profile, or private key is included.
- WireGuard integration, VPN permission flow, foreground service, and real traffic statistics are future implementation work.

## Secrets

Keep local secrets and real WireGuard configs outside the repository. Never commit private keys, credentials, APK signing material, or real client profiles.

## Server testing (pending M2)

Use [server/README.md](../server/README.md). Do not deploy scripts to a production VPS until they have been reviewed and tested on a disposable instance.

## Pull request workflow

- Work directly on `main` for this initial solo workflow, using small, descriptive commits.
- Keep commits focused and buildable.
- Run available tests before pushing.
- Describe test results and any security implications in PRs.
