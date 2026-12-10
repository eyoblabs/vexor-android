package com.vexor.player

import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Configures Media3 for VEXOR HLS and refreshes expiring playback URLs.
 * The caller owns and must release [player].
 */
class VexorPlaybackController(
    val player: ExoPlayer,
    initialSession: VexorPlaybackSession,
    private val refreshSession: suspend () -> VexorPlaybackSession,
    refreshIntervalMs: Long = RefreshPolicy.DEFAULT_INTERVAL_MS,
    private val onRefreshError: (Throwable) -> Unit = {},
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val refreshMutex = Mutex()
    private val intervalMs = RefreshPolicy.intervalMs(refreshIntervalMs)
    private var refreshJob: Job? = null

    /**
     * The last failure raised by the background refresh loop, or `null` once a
     * refresh succeeds. Background failures are otherwise invisible, so a caller
     * that leaves [onRefreshError] at its default can still observe this value.
     */
    @Volatile
    var lastRefreshError: Throwable? = null
        private set

    init {
        require(Looper.myLooper() == Looper.getMainLooper()) {
            "Create VexorPlaybackController on the main thread"
        }
        player.setMediaItem(MediaItem.fromUri(initialSession.manifestUri))
        player.prepare()
        startRefreshLoop()
    }

    /**
     * Renew the authorized manifest while preserving the current playhead and play intent.
     *
     * A thrown error is also recorded in [lastRefreshError]. Cancellation is
     * rethrown without being recorded.
     */
    suspend fun refreshNow() {
        refreshMutex.withLock {
            try {
                val positionMs = player.currentPosition.coerceAtLeast(0)
                val shouldPlay = player.playWhenReady
                val renewed = refreshSession()
                val currentUri = player.currentMediaItem?.localConfiguration?.uri
                if (currentUri != null && !renewed.identifiesSameMediaAs(currentUri)) {
                    throw VexorPlaybackException.SessionChangedMedia()
                }
                player.setMediaItem(MediaItem.fromUri(renewed.manifestUri), positionMs)
                player.prepare()
                player.playWhenReady = shouldPlay
                lastRefreshError = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                lastRefreshError = error
                throw error
            }
        }
    }

    private fun startRefreshLoop() {
        refreshJob?.cancel()
        refreshJob = scope.launch {
            var nextDelayMs = intervalMs
            while (true) {
                delay(nextDelayMs)
                try {
                    refreshNow()
                    nextDelayMs = intervalMs
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Throwable) {
                    runCatching { onRefreshError(error) }
                    // Retry before the default five-minute playback token expires.
                    nextDelayMs = RefreshPolicy.RETRY_INTERVAL_MS
                }
            }
        }
    }

    /** Stop background refresh. The caller still owns and releases the ExoPlayer. */
    override fun close() {
        refreshJob?.cancel()
        refreshJob = null
        scope.coroutineContext[Job]?.cancel()
    }
}

/** Failures raised by [VexorPlaybackController]. */
sealed class VexorPlaybackException(message: String) : Exception(message) {
    /**
     * The renewed session pointed at different media than the one playing.
     * The URLs are intentionally excluded so this cannot leak a bearer token
     * into logs or crash reporting.
     */
    class SessionChangedMedia :
        VexorPlaybackException("The refreshed VEXOR session identified a different media resource")
}
