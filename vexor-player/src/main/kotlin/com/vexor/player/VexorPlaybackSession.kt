package com.vexor.player

import android.net.Uri
import java.net.URI

/**
 * An authorized playback URL returned by the developer's application server.
 *
 * The URL carries a short-lived bearer token in its query string, so [toString]
 * redacts it. Log the session directly rather than `manifestUri`, which still
 * contains the token.
 */
data class VexorPlaybackSession(val manifestUri: Uri) {
    init {
        PlaybackUrl.requirePlayable(manifestUri.toJavaUri())
    }

    internal fun identifiesSameMediaAs(other: Uri): Boolean =
        PlaybackUrl.identifiesSameMedia(manifestUri.toJavaUri(), other.toJavaUri())

    override fun toString(): String =
        "VexorPlaybackSession(manifestUri=${PlaybackUrl.redacted(manifestUri.toJavaUri())})"

    /**
     * `android.net.Uri` has no `toURI()`, so the string form is parsed by
     * [URI.create], which validates the syntax the URL rules rely on.
     */
    private fun Uri.toJavaUri(): URI = try {
        URI.create(toString())
    } catch (error: IllegalArgumentException) {
        throw IllegalArgumentException("VEXOR playback URL is not a valid URI", error)
    }
}
