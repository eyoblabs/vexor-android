# VEXOR Player for Android

[![CI](https://github.com/eyoblabs/vexor-android/actions/workflows/ci.yml/badge.svg)](https://github.com/eyoblabs/vexor-android/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/eyoblabs/vexor-android?sort=semver)](https://github.com/eyoblabs/vexor-android/releases)
[![JitPack](https://jitpack.io/v/eyoblabs/vexor-android.svg)](https://jitpack.io/#eyoblabs/vexor-android)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)

Native adaptive HLS playback built on AndroidX Media3. The library accepts the `manifest_url` returned by your application server and refreshes playback access before VEXOR's five-minute token expires.

- **Server-authorized.** The library never holds a VEXOR API key; your backend calls `POST /v1/tokens`.
- **Proactive refresh.** Renews the manifest four minutes into a five-minute token, clamped to 30-240 seconds.
- **Seamless swap.** Preserves the playhead and play intent, and refuses a renewed URL that identifies different media.
- **Token-safe.** `VexorPlaybackSession.toString()` redacts the query string; media-mismatch errors carry no URLs.
- **Observable failures.** Refresh errors are rethrown and retained in `lastRefreshError` instead of being dropped.

## Status

`0.1.x` is a public pre-release. The build and the JVM unit suite run on CI for every change, but playback has not yet been validated on physical devices. Pin an exact version if you need stability; `1.0.0` follows device validation of playback, token expiry, backgrounding, audio focus/interruption, and accessibility.

## Requirements

- Android API 23 or later
- Android Gradle Plugin 9.4.0 or later, Java 17 bytecode
- Your application server authorizes viewers and requests playback sessions from VEXOR. Never put a VEXOR API key in an Android app.

## Add the library

### JitPack (no credentials)

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.eyoblabs:vexor-android:0.1.1")
}
```

### GitHub Packages

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/eyoblabs/vexor-android")
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN") // read:packages
        }
    }
}

dependencies {
    implementation("io.github.eyoblabs:vexor-player:0.1.1")
}
```

GitHub Packages requires credentials even for public artifacts. JitPack needs none. Each [release](https://github.com/eyoblabs/vexor-android/releases) also attaches the AAR, sources jar, and POM for manual inspection or local-module use.

Releases are semver git tags; see [CHANGELOG.md](CHANGELOG.md).

## Create a playback session on your server

Your server calls `POST /v1/tokens` with its VEXOR API key and the authorized `asset_id`, `viewer_id`, and stable `session_id`. Return only `manifest_url` to the app. Parse it into a `VexorPlaybackSession`; do not call `/v1/tokens` from the app with a VEXOR API key.

## Play and refresh

```kotlin
val player = ExoPlayer.Builder(context).build()
val controller = VexorPlaybackController(
    player = player,
    initialSession = VexorPlaybackSession(Uri.parse(response.manifestUrl)),
    refreshSession = {
        val renewed = appBackend.refreshPlaybackSession(lessonId)
        VexorPlaybackSession(Uri.parse(renewed.manifestUrl))
    },
    onRefreshError = { error -> reportPlaybackAuthError(error) },
)

playerView.player = player
player.play()
```

Create the controller on the main thread. Keep it alive while playback is active. When the owning screen is permanently dismissed, call `controller.close()` and `player.release()`; the controller does not own the ExoPlayer. The default refresh interval is four minutes and is clamped to 30-240 seconds. It verifies that a renewed URL identifies the same media resource, then preserves the playhead and play intent when replacing the manifest; a brief rebuffer may occur. Android may suspend app timers while backgrounded; call `controller.refreshNow()` before resuming after a long background period. The app's callback must authorize the same viewer and asset and should surface access-denied errors instead of retrying indefinitely.

## Failure handling

Pass `onRefreshError` to react to background refresh failures. They are also retained in `controller.lastRefreshError`, which is cleared by the next successful refresh, so a caller that leaves the callback at its default can still detect that authorization stopped being renewed.

`refreshNow()` rethrows what the refresh closure threw. It raises `VexorPlaybackException.SessionChangedMedia` when the renewed session points at a different asset than the one playing; that exception deliberately carries no URLs. Coroutine cancellation is rethrown without being recorded as a refresh error.

## Development

```bash
./gradlew :vexor-player:test          # JVM unit tests for URL rules and refresh clamping
./gradlew :vexor-player:assembleRelease
./gradlew :vexor-player:publishToMavenLocal
```

Unit tests cover the `PlaybackUrl` rules and `RefreshPolicy` clamping. They do not exercise ExoPlayer or real playback; that requires a device or emulator run against live VEXOR tokens. See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## Security and protection limits

VEXOR currently uses HLS AES-128. Media3 handles the playlist and key requests; the library does not return decryption keys to application code and does not make authenticated API calls itself. AES-128 HLS is not Widevine/FairPlay DRM and cannot prevent screen recording.

`VexorPlaybackSession.toString()` redacts the query string because the manifest URL carries a bearer token. Avoid logging `manifestUri`, the raw server response, or refresh errors without redaction. Do not paste playback URLs or tokens into issues; see [SECURITY.md](SECURITY.md).

## License

MIT - see [LICENSE](LICENSE).
