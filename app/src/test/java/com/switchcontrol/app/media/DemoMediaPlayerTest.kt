package com.switchcontrol.app.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoMediaPlayerTest {

    private val tracks = listOf(
        DemoTrack("A", "x", 2_000),
        DemoTrack("B", "x", 3_000)
    )

    @Test
    fun `play toggles`() {
        val player = DemoMediaPlayer(tracks)

        assertFalse(player.state.value.playing)
        player.togglePlay()
        assertTrue(player.state.value.playing)
    }

    @Test
    fun `next and previous wrap and reset the position`() {
        val player = DemoMediaPlayer(tracks)
        player.tick(500)

        player.next()
        assertEquals(1, player.state.value.trackIndex)
        assertEquals(0, player.state.value.positionMs)

        player.next()
        assertEquals(0, player.state.value.trackIndex)

        player.previous()
        assertEquals(1, player.state.value.trackIndex)
    }

    @Test
    fun `tick advances only while playing and auto-advances`() {
        val player = DemoMediaPlayer(tracks)
        player.tick(1_000)
        assertEquals(0, player.state.value.positionMs)

        player.togglePlay()
        player.tick(1_500)
        assertEquals(1_500, player.state.value.positionMs)

        player.tick(1_000)
        assertEquals(1, player.state.value.trackIndex)
        assertEquals(0, player.state.value.positionMs)
    }

    @Test
    fun `select ignores out of range indexes`() {
        val player = DemoMediaPlayer(tracks)

        player.select(5)
        assertEquals(0, player.state.value.trackIndex)

        player.select(1)
        assertEquals(1, player.state.value.trackIndex)
    }

    @Test
    fun `progress is clamped to the track duration`() {
        val player = DemoMediaPlayer(tracks)

        player.seekTo(9_999)

        assertEquals(1f, player.state.value.progress)
    }
}
