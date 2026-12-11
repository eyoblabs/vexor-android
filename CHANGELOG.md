# Changelog

## Unreleased

## 0.1.1

- Added credential-free JitPack distribution: `com.github.eyoblabs:vexor-android:0.1.1`.
- Each GitHub release now attaches the AAR, sources jar, POM, and Gradle module metadata.
- Documented both installation paths, private vulnerability reporting, and the contribution/release process.
- No playback behavior changes.

## 0.1.0

- Initial release of the VEXOR Android playback library.
- Media3 ExoPlayer HLS playback with proactive token refresh ahead of the five-minute expiry.
- Server-backed suspend refresh callback; the library never holds a VEXOR API key.
- Refresh preserves the playhead and play intent across manifest replacement, and refuses a renewed URL that identifies different media.
- Refresh interval clamped to 30–240 seconds, with a 30-second retry after a failed refresh.
- Refresh failures are rethrown to direct callers and retained in `lastRefreshError` instead of being dropped when no error callback is supplied.
- `VexorPlaybackSession.toString()` now redacts the manifest query string, so logging a session can no longer leak its bearer token.
- Manifest URLs must be HTTPS, with HTTP permitted only for `localhost`, `127.0.0.1`, and the `10.0.2.2` emulator host; embedded URL credentials are rejected.
- Added JVM unit tests for URL rules and refresh clamping.
