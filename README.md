# MilkyWay VPN 🌌

**A personal, Android-first VPN client powered by WireGuard.**

MilkyWay VPN is an open-source project to build a lightweight Android application that connects to a privately operated WireGuard VPN server. The first milestone is a reliable personal-use MVP—not a commercial VPN network.

> **Status:** Project foundation / pre-MVP. No working Android client or production VPN server is included yet.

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
android/       Android application (planned)
server/        Self-hosted WireGuard server guidance and scripts
docs/          Requirements, architecture, setup, security, roadmap
.github/       Issue/PR templates and CI workflows
```

## Getting started

The Android project is not initialized yet. See:

- [Developer setup](docs/SETUP.md)
- [Software requirements](docs/SRS.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Roadmap](docs/ROADMAP.md)
- [Security policy](docs/SECURITY.md)
- [Server notes](server/README.md)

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
