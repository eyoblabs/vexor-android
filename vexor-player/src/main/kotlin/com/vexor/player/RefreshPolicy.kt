package com.vexor.player

/**
 * Timing rules for keeping a short-lived playback token alive.
 *
 * VEXOR playback tokens expire after five minutes. The four-minute default
 * leaves a full minute of headroom, and caller-supplied intervals are clamped
 * to [MIN_INTERVAL_MS]..[MAX_INTERVAL_MS] so a mistaken value cannot outlive
 * the token or hammer the application server with renewals.
 */
internal object RefreshPolicy {
    const val DEFAULT_INTERVAL_MS: Long = 4 * 60 * 1000L
    const val MIN_INTERVAL_MS: Long = 30 * 1000L
    const val MAX_INTERVAL_MS: Long = 4 * 60 * 1000L

    /** Delay applied after a failed refresh, before the token lifetime elapses. */
    const val RETRY_INTERVAL_MS: Long = 30 * 1000L

    fun intervalMs(requested: Long): Long = requested.coerceIn(MIN_INTERVAL_MS, MAX_INTERVAL_MS)
}
