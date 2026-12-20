# Security Policy

## Project status

MilkyWay VPN is an early-stage personal project. It is not yet production-ready and must not be relied on for high-risk security needs.

## Reporting a vulnerability

Please do not publish exploitable details, credentials, private keys, or live server addresses in public Issues.

If GitHub private vulnerability reporting is enabled for this repository, use it. Otherwise contact the maintainer privately through a verified channel listed on the maintainer's GitHub profile. Include affected version/commit, impact, and safe reproduction steps. Do not include real user traffic or secrets.

## Security requirements

- Use maintained WireGuard components; never implement cryptography.
- Keep server/client private keys out of Git, Issues, PRs, CI logs, and release artifacts.
- Use SSH keys and restrict administrative access.
- Expose only required ports.
- Keep OS packages and dependencies updated.
- Redact sensitive values from diagnostics.
- Test IPv4, IPv6, DNS, network transitions, tunnel failure, and Android VPN lockdown behavior.
- Do not advertise a kill switch or leak protection until verified.

## Secret exposure

If a real key or credential is committed, treat it as compromised: revoke/rotate it immediately. Deleting the file in a later commit does not remove it from Git history.

## Scope

The initial threat model covers accidental disclosure of configuration secrets, unsafe tunnel lifecycle behavior, and unintended traffic bypass. It does not claim protection against a compromised Android device, compromised VPS/provider, malicious root access, or destination-side tracking.
