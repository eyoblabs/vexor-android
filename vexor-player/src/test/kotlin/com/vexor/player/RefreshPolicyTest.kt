package com.vexor.player

import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshPolicyTest {
    @Test
    fun defaultsToFourMinutesAheadOfTheFiveMinuteToken() {
        assertEquals(240_000L, RefreshPolicy.intervalMs(RefreshPolicy.DEFAULT_INTERVAL_MS))
    }

    @Test
    fun clampsShortIntervalsToThirtySeconds() {
        assertEquals(30_000L, RefreshPolicy.intervalMs(5_000L))
        assertEquals(30_000L, RefreshPolicy.intervalMs(0L))
        assertEquals(30_000L, RefreshPolicy.intervalMs(-120_000L))
    }

    @Test
    fun clampsLongIntervalsToFourMinutes() {
        assertEquals(240_000L, RefreshPolicy.intervalMs(900_000L))
        assertEquals(240_000L, RefreshPolicy.intervalMs(Long.MAX_VALUE))
    }

    @Test
    fun retriesBeforeTheTokenExpires() {
        assertEquals(30_000L, RefreshPolicy.RETRY_INTERVAL_MS)
    }
}
