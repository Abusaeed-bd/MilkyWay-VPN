# Android Diagnostics and Log Export

MilkyWay VPN keeps a small diagnostic log in the app's private internal storage.

## Export from the app

1. Open MilkyWay VPN.
2. Open **Settings**.
3. Tap **Export diagnostic log**.
4. Choose where to save `milkyway-vpn-diagnostics.txt`.
5. Share the exported text file with the developer when reporting a bug.

The app uses Android's system document picker. It does not request broad storage permission and does not upload logs automatically.

## What is recorded

- App launch and diagnostic logger initialization.
- Android API level and device manufacturer/model.
- Basic UI navigation and Connect button taps.
- Uncaught application exceptions with stack traces.
- Export success/failure events.

Logs rotate at approximately 512 KiB and retain one previous log file.

## Privacy

Logs are stored in app-private storage and leave the device only when the user explicitly exports them. The app should never log WireGuard private keys, tunnel configuration text, credentials, or full IP addresses. Review diagnostic files before sharing because crash stack traces can include exception messages.

## Current limitations

This is the initial diagnostic foundation. Future VPN service and WireGuard integration must add structured events for permission results, tunnel state transitions, handshake outcomes, and sanitized error codes without recording secrets.
