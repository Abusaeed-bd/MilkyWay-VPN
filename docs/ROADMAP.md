# MilkyWay VPN — Development Roadmap

The roadmap is milestone-based. A milestone is complete only when its acceptance checks pass; dates are intentionally not promised.

## M0 — Repository foundation
- [x] Public repository created.
- [x] GPL-3.0-only selected.
- [x] Main-only branch strategy selected.
- [ ] Review and merge foundation files.
- [ ] Add project owner/copyright details where appropriate.

## M1 — Android project shell
- [x] Create Android project shell (Kotlin, Compose, Gradle Kotlin DSL).
- [x] Set package/application ID (`bd.abusaeed.milkywayvpn`).
- [x] Add starter cosmic theme, vector launcher mark, and bottom navigation.
- [x] Add Home, Servers, and Settings screens (UI foundation only).
- [ ] Add Gradle wrapper and verify a debug build on Android Studio / CI.

**Exit criteria:** app builds and launches on a physical Android device; no VPN connection is claimed yet.

## M2 — Server proof of connectivity
- [ ] Select VPS provider/region after latency and bandwidth comparison.
- [ ] Provision Ubuntu LTS and secure SSH.
- [ ] Install and configure WireGuard.
- [ ] Configure one client peer, forwarding, firewall, and NAT.
- [ ] Verify with an official WireGuard client before app integration.

**Exit criteria:** test device connects and egress/DNS/IPv6 behavior is documented.

## M3 — Android tunnel integration
- [ ] Verify upstream library maintenance, Android compatibility, and license compatibility.
- [ ] Implement VPN permission flow.
- [ ] Implement tunnel start/stop and state flow.
- [ ] Implement service notification and lifecycle cleanup.
- [ ] Add safe configuration provisioning.

**Exit criteria:** app can reliably connect and disconnect on a physical device.

## M4 — Dashboard and reliability
- [ ] Show connection state, server label, duration, and available byte counters.
- [ ] Handle network switching and server failure.
- [ ] Add user-facing error messages.
- [ ] Test DNS, IPv4, IPv6, and Android lockdown behavior.

**Exit criteria:** MVP acceptance checklist passes on supported test devices.

## M5 — CI and release
- [ ] Run Android build and unit tests in GitHub Actions.
- [ ] Add release signing instructions (never commit signing keys).
- [ ] Build and verify a signed release APK.
- [ ] Publish source and release notes.

## Deferred
- Multi-server selection, accounts, backend, payments, subscription, iOS, Windows, public VPN service.


## Implementation update — 2026-12-20

- The Android Compose foundation and approved Galaxy + Shield branding are committed.
- The official WireGuard Android tunnel AAR (com.wireguard.android:tunnel:1.0.20260102) has been added as the planned userspace backend, with Java library desugaring enabled.
- The library VPN service is registered in the app manifest.
- This is integration groundwork only: no client profile or production server is provisioned, and the app must not report a successful connection until the backend confirms an active tunnel.
