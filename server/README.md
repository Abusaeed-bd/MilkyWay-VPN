# WireGuard Server — Planning Notes

This directory documents the self-hosted server used by the personal MilkyWay VPN MVP.

## Not provisioned yet

No VPS has been selected or configured. The values below are examples only.

## Planned baseline

- Ubuntu Server LTS.
- WireGuard package from the supported distribution repository.
- One server interface (example: `wg0`).
- One Android peer.
- UDP 51820 (configurable).
- IPv4 forwarding and NAT.
- Firewall allowing only required traffic.

## Example private tunnel addressing

| Role | Example address |
|---|---|
| Server | `10.66.66.1/24` |
| Android peer | `10.66.66.2/32` |
| Tunnel subnet | `10.66.66.0/24` |

These addresses are documentation examples, not live endpoints or credentials.

## Before deployment

1. Choose a provider and region based on measured latency, bandwidth allowance, price, and acceptable provider terms.
2. Secure SSH with keys and restrict administrative source IPs where possible.
3. Generate keys on trusted systems; never paste private keys into GitHub.
4. Configure forwarding, NAT, and firewall for the actual network interface.
5. Decide whether IPv6 is supported end-to-end. Do not route IPv6 through a server that cannot forward it.
6. Test egress IP, DNS routing, IPv6 behavior, and failure handling from a client.
7. Keep the server patched and rotate keys if exposure is suspected.

Do not run unreviewed setup scripts on a production host. Server scripts will be added only after they can be made safe, idempotent, and configurable.
