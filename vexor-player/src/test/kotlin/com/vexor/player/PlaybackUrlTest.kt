package com.vexor.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class PlaybackUrlTest {
    private fun uri(value: String): URI = URI(value)

    @Test
    fun acceptsHttpsManifest() {
        PlaybackUrl.requirePlayable(uri("https://playback.vexor.test/v1/playback/a1/master.m3u8?token=abc"))
    }

    @Test
    fun allowsLocalDevelopmentHostsOverHttp() {
        for (host in listOf("localhost", "127.0.0.1", "10.0.2.2")) {
            PlaybackUrl.requirePlayable(uri("http://$host:8080/v1/playback/a1/master.m3u8?token=abc"))
        }
    }

    @Test
    fun rejectsPublicHostsOverHttp() {
        for (value in listOf(
            "http://playback.vexor.test/v1/playback/a1/master.m3u8",
            "http://192.168.1.20:8080/v1/playback/a1/master.m3u8",
        )) {
            assertThrows(IllegalArgumentException::class.java) { PlaybackUrl.requirePlayable(uri(value)) }
        }
    }

    @Test
    fun rejectsNonHttpSchemes() {
        for (value in listOf("ftp://playback.vexor.test/master.m3u8", "file:///tmp/master.m3u8")) {
            assertThrows(IllegalArgumentException::class.java) { PlaybackUrl.requirePlayable(uri(value)) }
        }
    }

    @Test
    fun rejectsEmbeddedCredentials() {
        val value = "https://viewer:secret@playback.vexor.test/v1/playback/a1/master.m3u8"
        assertThrows(IllegalArgumentException::class.java) { PlaybackUrl.requirePlayable(uri(value)) }
    }

    @Test
    fun rejectsUrlsWithoutHost() {
        assertThrows(IllegalArgumentException::class.java) {
            PlaybackUrl.requirePlayable(uri("https:///v1/playback/a1/master.m3u8"))
        }
    }

    @Test
    fun ignoresRotatedTokenWhenComparingMedia() {
        val first = uri("https://playback.vexor.test/v1/playback/a1/master.m3u8?token=first")
        val second = uri("https://playback.vexor.test/v1/playback/a1/master.m3u8?token=second")
        assertTrue(PlaybackUrl.identifiesSameMedia(first, second))
    }

    @Test
    fun separatesDifferentMedia() {
        val playing = uri("https://playback.vexor.test/v1/playback/a1/master.m3u8?token=abc")
        for (value in listOf(
            "https://playback.vexor.test/v1/playback/a2/master.m3u8?token=abc",
            "https://other.vexor.test/v1/playback/a1/master.m3u8?token=abc",
            "https://playback.vexor.test:8443/v1/playback/a1/master.m3u8?token=abc",
        )) {
            assertFalse(value, PlaybackUrl.identifiesSameMedia(playing, uri(value)))
        }
    }

    @Test
    fun redactsTokenForLogging() {
        val rendered = PlaybackUrl.redacted(
            uri("https://playback.vexor.test/v1/playback/a1/master.m3u8?token=super-secret"),
        )
        assertFalse(rendered.contains("super-secret"))
        assertTrue(rendered.endsWith("?<redacted>"))
        assertTrue(rendered.contains("/v1/playback/a1/master.m3u8"))
    }

    @Test
    fun redactionKeepsFragmentAndHidesQuery() {
        val rendered = PlaybackUrl.redacted(uri("https://playback.vexor.test/master.m3u8?token=abc#t=10"))
        assertFalse(rendered.contains("abc"))
        assertTrue(rendered.endsWith("#t=10"))
    }

    @Test
    fun leavesTokenFreeUrlsUntouched() {
        val value = "https://playback.vexor.test/v1/playback/a1/master.m3u8"
        assertTrue(PlaybackUrl.redacted(uri(value)) == value)
    }
}
