# Security policy

## Supported versions

| Version | Supported |
| --- | --- |
| `0.1.x` | Yes |
| `< 0.1` | No |

`0.1.x` is a pre-1.0 release. Security fixes are shipped as a new patch version on the latest `0.1.x` line.

## Reporting a vulnerability

Do not open a public issue for a vulnerability. Use GitHub's private reporting flow:

1. Open <https://github.com/eyoblabs/vexor-android/security/advisories/new>.
2. Describe the impact, the affected version, and the smallest reproduction you can share.
3. Include the device/OS or emulator version, but never include a real playback URL, bearer token, or VEXOR API key.

We acknowledge reports within three business days and aim to publish a fix or mitigation within 30 days. We will credit reporters in the advisory unless you ask to stay anonymous.

## Scope

This library is a playback client. The following are in scope:

- Leaking a manifest URL, playback token, or refresh payload through APIs, logs, exceptions, or `toString()` output.
- Accepting an insecure manifest URL (non-HTTPS outside the documented emulator hosts) or a URL with embedded credentials.
- Continuing playback after authorization refresh has failed, or accepting a refreshed URL for different media.
- Crashes or thread-safety issues in the refresh and player-replacement path.

Out of scope:

- Weaknesses in HLS AES-128 itself, screen recording, or content capture on a compromised device.
- Vulnerabilities in AndroidX Media3, ExoPlayer, the Android platform, or the viewer's own application code.
- Missing controls that require Widevine DRM.

## Handling secrets

Playback URLs contain short-lived bearer tokens. Do not attach them to issues, pull requests, CI logs, or crash reports. Redact query strings when sharing diagnostics.
