# MilkyWay VPN — Software Requirements Specification

**Version:** 0.1-draft  
**Status:** Initial requirements; subject to revision  
**Target:** Personal-use Android MVP

## 1. Purpose

Define the initial requirements for an Android VPN client that connects to one privately administered WireGuard server.

## 2. Scope

### Included in MVP
- Android app using Kotlin.
- One pre-provisioned WireGuard server profile.
- Android VPN permission flow.
- Connect, disconnect, and observable connection states.
- Persistent foreground notification while a tunnel is active, as required by supported Android versions.
- Connection duration and basic transfer statistics where available.
- DNS configuration through the tunnel.
- Safe handling of configuration and private keys.
- Clear errors and recovery behavior.

### Excluded from MVP
- Account registration, cloud backend, subscription, payments, advertising, analytics.
- Public server catalogue or multi-region selection.
- iOS, desktop, and commercial multi-user service.

## 3. User and operating environment

- Primary user: project owner.
- Device: Android phone.
- Initial minimum Android version: to be finalized after validating the selected WireGuard integration and current Android requirements.
- Network: Wi-Fi and cellular data.
- Server: one Ubuntu LTS VPS running WireGuard.

## 4. Functional requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-01 | Show a clear home screen and current tunnel state. | Must |
| FR-02 | Request Android VPN consent before first connection. | Must |
| FR-03 | Start a tunnel from a valid local server profile. | Must |
| FR-04 | Stop the active tunnel and release resources. | Must |
| FR-05 | Represent disconnected, connecting, connected, disconnecting, and error states. | Must |
| FR-06 | Show the configured server label and endpoint without exposing secrets. | Must |
| FR-07 | Show session duration while connected. | Should |
| FR-08 | Show sent/received byte counters if exposed reliably by the integration. | Should |
| FR-09 | Apply the configured DNS resolver through the VPN configuration. | Must |
| FR-10 | Handle permission revocation and service shutdown safely. | Must |
| FR-11 | Handle temporary network changes and server unavailability without crashing. | Must |
| FR-12 | Keep user settings locally; no account or cloud sync in MVP. | Must |
| FR-13 | Offer a documented route to Android system Always-on VPN / lockdown settings. | Should |

## 5. Non-functional requirements

### Security
- Use a maintained WireGuard implementation; no custom cryptography.
- Do not log private keys, full tunnel configurations, or sensitive traffic metadata.
- Protect secrets using an appropriate Android Keystore-backed design where feasible.
- Restrict server management access and expose only required network ports.
- Pin and review dependencies; maintain a third-party license inventory.

### Privacy
- No ads, trackers, browsing-history collection, or unnecessary telemetry.
- Explain that the VPN provider/VPS host can observe metadata and that VPN use does not provide anonymity.

### Reliability
- Keep UI responsive during tunnel operations.
- Perform blocking work off the main thread.
- Clean up tunnel and service resources on stop, revoke, and failure.
- Validate behavior across Wi-Fi/cellular transitions and process recreation.

### Usability
- One primary connect/disconnect action.
- Plain-language connection errors.
- Do not display a connected state until the tunnel reports that it is up.

## 6. Security and network acceptance criteria

- Connected public IPv4 egress matches the VPS egress address.
- DNS requests use the configured resolver and do not bypass the tunnel in tested scenarios.
- IPv6 is either correctly routed through the tunnel or deliberately blocked; no unintended IPv6 bypass.
- Tunnel failure and lockdown behavior are tested and documented.
- Private keys are absent from Git history, build logs, crash reports, and screenshots.

## 7. Assumptions and open decisions

- VPS provider, region, budget, and bandwidth limits are not selected yet.
- Exact minSdk/targetSdk and WireGuard dependency version must be selected after compatibility and license review.
- IPv6 server support is not assumed.
- Auto-connect is deferred until the basic service lifecycle is stable.
