package com.vexor.player

import android.net.Uri
import java.net.URI
import java.net.URISyntaxException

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

    private fun Uri.toJavaUri(): URI = try {
        toURI()
    } catch (error: URISyntaxException) {
        throw IllegalArgumentException("VEXOR playback URL is not a valid URI", error)
    }
}
