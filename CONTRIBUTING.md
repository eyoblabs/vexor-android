# Contributing

Thanks for helping improve the VEXOR Android player.

## Before you start

- Open an issue for behavior changes or new public API so the design can be agreed first.
- Report vulnerabilities privately per [SECURITY.md](SECURITY.md), never in an issue.
- Never commit a playback URL, bearer token, API key, signing key, or `.env` file.

## Development

```bash
./gradlew :vexor-player:test
./gradlew :vexor-player:assembleRelease
```

CI runs the same tasks and asserts that at least 10 tests executed and that the AAR contains the library classes, so a green job cannot hide an empty suite or an empty artifact.

## Pull requests

- Keep changes focused; unrelated refactors belong in a separate pull request.
- Add or update unit tests for URL rules, refresh policy, media identity, and error reporting.
- Update [CHANGELOG.md](CHANGELOG.md) under `Unreleased` for user-visible changes.
- Public API must stay source-compatible within `0.1.x`. Additive changes are preferred; explain any breaking change in the pull request.
- Do not weaken the HTTPS/localhost rule, token redaction, or the media-identity check.

## Releases

1. Set `version` in `vexor-player/build.gradle.kts`, update `CHANGELOG.md`, and merge to `main`.
2. Tag `main` with the same bare semver tag, for example `0.1.2`.
3. Pushing the tag runs `Publish`, which verifies the tag matches the declared version, builds and tests, publishes `io.github.eyoblabs:vexor-player` to GitHub Packages, confirms the POM and AAR are downloadable, and attaches the artifacts to the GitHub release. JitPack builds the same tag on demand.
4. Check the JitPack build at <https://jitpack.io/#eyoblabs/vexor-android> after the release.

`0.1.x` remains a pre-release until device validation is complete. Do not advertise `1.0.0` before playback, token expiry, backgrounding, audio focus/interruption, and accessibility have been validated on a physical device.
