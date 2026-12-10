package com.vexor.player

import java.net.URI

/**
 * URL rules for playback sessions.
 *
 * Deliberately free of `android.net.Uri` so the rules can be unit tested on the
 * JVM without Robolectric or a device.
 */
internal object PlaybackUrl {
    private val LOCAL_HOSTS = setOf("localhost", "127.0.0.1", "10.0.2.2")

    /**
     * Requires an HTTPS playback URL, or HTTP for local development hosts.
     * Embedded credentials are rejected because the manifest URL already carries
     * a bearer token and must not be combined with another auth mechanism.
     */
    fun requirePlayable(uri: URI): URI {
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        val secured = scheme == "https" || (scheme == "http" && host != null && host in LOCAL_HOSTS)
        require(secured) {
            "VEXOR playback requires HTTPS (HTTP is allowed only for localhost development)"
        }
        require(uri.host != null && uri.userInfo == null) {
            "VEXOR playback URL must not contain embedded credentials and must include a host"
        }
        return uri
    }

    /** Compares the media identity of two playback URLs, ignoring rotated tokens. */
    fun identifiesSameMedia(first: URI, second: URI): Boolean =
        first.scheme.equals(second.scheme, ignoreCase = true) &&
            first.host.equals(second.host, ignoreCase = true) &&
            first.port == second.port &&
            first.path == second.path

    /** Renders a playback URL with its query string removed, safe to log. */
    fun redacted(uri: URI): String = buildString {
        uri.scheme?.let { append(it).append("://") }
        uri.rawAuthority?.let { append(it) }
        append(uri.rawPath.orEmpty())
        if (!uri.rawQuery.isNullOrEmpty()) append("?<redacted>")
        uri.rawFragment?.let { append('#').append(it) }
    }
}
