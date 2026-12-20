# Developer Setup

## Current status

The repository foundation exists, but the Android Gradle project has not yet been generated. Follow this guide after the Android project is added.

## Required tools

- Android Studio stable channel.
- A supported JDK bundled/recommended by the selected Android Gradle Plugin.
- Android SDK platform and build tools required by the project.
- Git.
- Optional: Ubuntu LTS VPS for server testing.

Record exact Android Gradle Plugin, Gradle, Kotlin, compileSdk, targetSdk, and minSdk versions in the project once selected. Do not copy unverified version numbers from old tutorials.

## Clone

```bash
git clone https://github.com/Abusaeed-bd/MilkyWay-VPN.git
cd MilkyWay-VPN
```

## Android project (pending M1)

1. Open the `android/` project in Android Studio once it exists.
2. Allow Gradle sync to complete.
3. Build and run the app on an emulator or physical device.
4. Keep local secrets and real WireGuard configs outside the repository.

## Server testing (pending M2)

Use [server/README.md](../server/README.md). Do not deploy scripts to a production VPS until they have been reviewed and tested on a disposable instance.

## Pull request workflow

- Work directly on `main` for this initial solo workflow, using small, descriptive commits.
- Keep commits focused and buildable.
- Run available tests before pushing.
- Never commit keys, credentials, APK signing material, or real client profiles.
- Describe test results and any security implications in PRs.

## Build

A reproducible Android build command will be documented here when the Gradle wrapper and app module are committed.
