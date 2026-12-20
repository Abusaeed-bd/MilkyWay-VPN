# Android App

This directory contains the MilkyWay VPN Android application.

## Stack

- Kotlin
- Jetpack Compose + Material 3
- Android Gradle Plugin 8.13.2
- Kotlin 2.2.20
- Compose BOM 2025.12.00
- JDK 17 / Gradle 8.13

## Current milestone

M1 foundation: initial Home, Servers, and Settings screens with a dark-cosmic theme and animated orbit motif.

The app content now applies Android status-bar insets so screen headers do not overlap system status icons.

The Compose BOM is pinned to 2025.12.00 to stay compatible with AGP 8.13.2 and compileSdk 36; dependencies requiring AGP 9 / API 37 are intentionally not used yet.

The UI is intentionally honest about its current state. The VPN profile is not configured, so Connect opens a setup notice and does not simulate a tunnel. WireGuard integration, Android VPN consent, foreground service, and real metrics are not implemented yet.

See [developer setup](../docs/SETUP.md), [requirements](../docs/SRS.md), and [brand guidelines](../docs/BRAND_GUIDELINES.md).
