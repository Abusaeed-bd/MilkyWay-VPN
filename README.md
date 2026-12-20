# MilkyWay VPN 🌌

**A personal, Android-first VPN client powered by WireGuard.**

MilkyWay VPN is an open-source project to build a lightweight Android application that connects to a privately operated WireGuard VPN server. The first milestone is a reliable personal-use MVP—not a commercial VPN network.

> **Status:** Android UI and initial WireGuard integration are in progress. The app can import a client profile and request tunnel start/stop; end-to-end connectivity remains unverified until a real server is provisioned and tested.

## Project goals

- Connect and disconnect from one self-managed WireGuard server.
- Use Android's supported `VpnService` lifecycle.
- Keep the app small, privacy-conscious, and maintainable.
- Avoid accounts, analytics, ads, and a custom backend in the MVP.
- Automate Android builds and tests with GitHub Actions.

## MVP scope

- Android application written in Kotlin.
- Jetpack Compose interface.
- WireGuard tunnel integration using a compatible, maintained implementation.
- One manually provisioned VPN server.
- Connection state, duration, and basic transfer statistics.
- Explicit permission handling, safe error states, and leak testing.

Out of scope initially: subscriptions, payments, user accounts, public server lists, multi-region infrastructure, iOS, and Windows.

## Repository layout

```text
android/       Kotlin + Jetpack Compose Android application
server/        Self-hosted WireGuard server guidance and scripts
docs/          Requirements, architecture, setup, security, roadmap
.github/       Issue/PR templates and CI workflows
```

## Getting started

The Android project shell is initialized. Open `android/` in Android Studio; see:

- [Developer setup](docs/SETUP.md)
- [Software requirements](docs/SRS.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Roadmap](docs/ROADMAP.md)
- [Security policy](docs/SECURITY.md)
- [Server notes](server/README.md)

## Current Android UI foundation

The first app shell includes the Home, Servers, and Settings screens in the approved dark-cosmic visual direction. The official WireGuard Android tunnel library is included as the userspace backend. The app can import and validate a user-provided WireGuard profile, request Android VPN permission, and ask the official backend to connect or disconnect. It only shows a connected state after the backend confirms the tunnel is up. A profile import alone does not prove server reachability or a successful handshake. The server screen shows one unconfigured private WireGuard server rather than fictional global locations.

The selected Galaxy + Shield logo artwork is now included as the canonical app drawable and launcher icon source. It is also shown in the Settings / About area and used by the Android 12+ splash screen. The Connect action remains unavailable until a profile is imported; once configured, the app only reports connected after the backend confirms the tunnel is up.

## Development principles

1. Prefer official, maintained WireGuard components; do not implement cryptography.
2. Never commit private keys, real client configs, credentials, or production secrets.
3. Do not claim a kill switch or leak protection until it has been implemented and tested.
4. Test IPv4, IPv6, DNS, network changes, Android lifecycle, and failure cases.
5. Audit third-party dependency licenses before adding them.

## License

MilkyWay VPN project code is intended to be distributed under **GNU GPL v3.0 only**. See [LICENSE](LICENSE). Third-party components retain their own licenses; see their notices and the dependency license inventory before distribution.

## Disclaimer

This project is experimental and is not yet a production-ready VPN service. A VPN encrypts traffic between the device and its VPN server; it does not guarantee anonymity or prevent tracking by websites, apps, or accounts.
