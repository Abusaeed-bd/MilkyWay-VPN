# MilkyWay VPN — Architecture

**Version:** 0.1-draft

## 1. Architecture decision

The MVP is local-first and backend-free. The Android client connects directly to one manually provisioned WireGuard server. GitHub hosts source, documentation, and CI only; GitHub is not a VPN server.

## 2. Logical topology

```text
Android device
  └── MilkyWay VPN app
       ├── Compose UI
       ├── ViewModel / state holder
       ├── VPN use cases and repository
       ├── Android VpnService lifecycle integration
       └── WireGuard tunnel library
                 │ encrypted WireGuard/UDP
                 ▼
          Ubuntu VPS (WireGuard)
                 ├── wg interface
                 ├── IP forwarding
                 ├── firewall rules
                 └── NAT/egress routing
                         │
                         ▼
                      Internet
```

## 3. Android modules (planned)

- **ui:** Compose screens, navigation, theme, accessibility.
- **domain:** connection state, connect/disconnect use cases, interfaces.
- **data:** local preferences and server profile repository.
- **vpn:** tunnel adapter, service integration, state observation.
- **security:** secret handling and redaction utilities.

Start as a single Android app module with clear package boundaries. Split Gradle modules only when complexity justifies it.

## 4. Recommended stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM / unidirectional state flow |
| Async | Kotlin Coroutines and Flow |
| Preferences | DataStore |
| VPN API | Android VpnService |
| Tunnel | Compatible official WireGuard Android tunnel component |
| Build | Gradle Kotlin DSL |
| CI | GitHub Actions |

Dependency versions must be verified against current upstream releases and Android compatibility before being pinned. Review the tunnel component's license before integration; do not assume it is compatible with this project's GPL-3.0-only choice.

## 5. VPN server

- Ubuntu LTS VPS.
- WireGuard interface (example name: `wg0`).
- One client peer initially.
- UDP listener on a configured port.
- IP forwarding and NAT configured for the selected IPv4/IPv6 design.
- Firewall permits only SSH administration from trusted sources and the WireGuard UDP port.
- No public admin API in MVP.

Example private address plan (not production credentials):
- Server: `10.66.66.1/24`
- Android peer: `10.66.66.2/32`
- UDP port: `51820`

## 6. Traffic and leak policy

Full-tunnel IPv4 uses `AllowedIPs = 0.0.0.0/0`. Do not add `::/0` until the server has working IPv6 forwarding and egress. Otherwise define and test an explicit IPv6-blocking strategy. DNS must be routed consistently with the selected tunnel policy.

A VPN tunnel encrypts device-to-server traffic. It does not make the user anonymous and does not hide activity from the VPN server's hosting provider or destination services.

## 7. Secrets and configuration

- Generate distinct server and client key pairs.
- Keep private keys out of the repository and source code.
- Provision the client profile through a trusted local process.
- Do not place real configs in Issues, PRs, screenshots, CI logs, or public artifacts.
- Store only non-secret preferences in DataStore.
- Select and document an appropriate Keystore-backed secret storage approach before shipping.

## 8. Future extension points

A backend, remote profile provisioning, multiple servers, and additional platforms are explicitly deferred. Add them only after the single-server client is stable and the threat model is reviewed.
