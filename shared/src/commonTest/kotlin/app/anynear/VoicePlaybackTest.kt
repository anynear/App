package app.anynear

import app.anynear.ui.VoicePlayback
import app.anynear.ui.VoicePlayer
import app.anynear.ui.seekTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VoicePlaybackTest {
    private class FakePlayer : VoicePlayer {
        var playing = false
        var position = 0L
        var source: ByteArray? = null
        var plays = 0

        override fun play(bytes: ByteArray, fromMillis: Long): Boolean {
            if (bytes.isEmpty()) return false
            source = bytes
            position = fromMillis
            playing = true
            plays++
            return true
        }

        override fun pause() {
            playing = false
        }

        override fun positionMillis(): Long = position
        override fun isPlaying(): Boolean = playing
        override fun release() = Unit
    }

    private val a = byteArrayOf(1)
    private val b = byteArrayOf(2)

    @Test
    fun `seeking while playing goes on from there`() {
        val player = FakePlayer()
        val playback = VoicePlayback(player)
        assertTrue(playback.toggle("a", a))
        assertTrue(playback.seek("a", a, 4_000))
        assertTrue(playback.playing)
        assertEquals(4_000, player.position)
        assertEquals(4_000, playback.positionMillis)
    }

    @Test
    fun `seeking while paused waits there for play`() {
        val player = FakePlayer()
        val playback = VoicePlayback(player)
        playback.toggle("a", a)
        playback.toggle("a", a)
        assertTrue(playback.seek("a", a, 0))
        assertFalse(playback.playing)
        assertFalse(player.playing)
        playback.toggle("a", a)
        assertEquals(0, player.position)
    }

    @Test
    fun `seeking in another recording stops the one playing`() {
        val player = FakePlayer()
        val playback = VoicePlayback(player)
        playback.toggle("a", a)
        assertTrue(playback.seek("b", b, 2_000))
        assertFalse(player.playing)
        assertEquals("b", playback.current)
        playback.toggle("b", b)
        assertTrue(player.source === b)
        assertEquals(2_000, player.position)
    }

    @Test
    fun `a recording that cannot be played is not kept`() {
        val playback = VoicePlayback(FakePlayer())
        playback.toggle("a", a)
        assertFalse(playback.seek("a", byteArrayOf(), 1_000))
        assertEquals(null, playback.current)
    }

    @Test
    fun `the bar leads into the recording and never quite to its end`() {
        assertEquals(0, seekTarget(-0.2f, 10_000))
        assertEquals(5_000, seekTarget(0.5f, 10_000))
        assertEquals(9_700, seekTarget(1.5f, 10_000))
        assertEquals(0, seekTarget(1f, 200))
    }
}
