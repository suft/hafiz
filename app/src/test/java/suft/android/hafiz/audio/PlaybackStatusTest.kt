package suft.android.hafiz.audio

import androidx.media3.common.Player
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStatusTest {

    @Test
    fun statusFollowsThePlayer() {
        assertEquals(PlaybackStatus.Playing, playbackStatus(true, true, Player.STATE_READY))
        assertEquals(PlaybackStatus.Buffering, playbackStatus(false, true, Player.STATE_BUFFERING))
        assertEquals(PlaybackStatus.Paused, playbackStatus(false, false, Player.STATE_BUFFERING))
        assertEquals(PlaybackStatus.Paused, playbackStatus(false, false, Player.STATE_READY))
        assertEquals(PlaybackStatus.Idle, playbackStatus(false, true, Player.STATE_ENDED))
        assertEquals(PlaybackStatus.Idle, playbackStatus(false, false, Player.STATE_IDLE))
    }

    @Test
    fun offlineIsFoundInTheCauseChain() {
        assertTrue(IOException(UnknownHostException()).isOffline())
        assertTrue(IOException(IOException(ConnectException())).isOffline())
        assertFalse(IOException("x").isOffline())
    }
}
