# WireGuard Android Integration

## Selected backend

MilkyWay VPN uses the official embeddable WireGuard Android tunnel library:

- Maven coordinate: com.wireguard.android:tunnel:1.0.20260102
- Source: https://github.com/WireGuard/wireguard-android
- Artifact metadata: https://central.sonatype.com/artifact/com.wireguard.android/tunnel/1.0.20260102
- License: Apache License 2.0 (the tunnel module); retain its license notice with third-party notices. This is compatible with the repository's GPL-3.0-only project license.

The library provides the GoBackend userspace implementation and uses Android VpnService. It avoids requiring root or a custom cryptographic implementation.

## Repository integration

- The dependency is declared in android/app/build.gradle.kts.
- Java library desugaring is enabled as required by upstream embedding instructions.
- GoBackend VpnService is registered in the Android manifest with BIND_VPN_SERVICE and is not exported.

## Next implementation steps

1. Add profile import using Android Storage Access Framework.
2. Parse imported profiles with com.wireguard.config.Config.parse; never log or expose config text or private keys.
3. Keep profile material only in app-private storage, with backup disabled; evaluate Android Keystore-backed encryption before production release.
4. Request Android VPN consent with VpnService.prepare before starting a tunnel.
5. Run backend state changes off the main thread and show connected only after GoBackend.setState(..., UP, ...) succeeds.
6. Add disconnect, lifecycle recovery, safe error mapping, and backend statistics tests.
7. Configure a private server and generate a separate client profile before end-to-end connectivity tests.

## Security boundaries

- Never commit real .conf files, private keys, preshared keys, server credentials, or production endpoints.
- Never put profile contents in logs, crash reports, analytics, clipboard, or UI text.
- A successful UI build is not proof of a working VPN. Verify tunnel state, handshake, DNS, IPv4/IPv6 routing, and leak behavior on real devices before claiming protection.
- Do not claim anonymity, kill-switch behavior, or leak protection until separately implemented and tested.
