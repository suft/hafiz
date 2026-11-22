package suft.android.hafiz.audio

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.testing.NO_AUDIO_URL
import suft.android.hafiz.testing.testContainer

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class RecitationPlayerTest {

    @get:Rule val tmp = TemporaryFolder()

    private val scope = MainScope()
    private lateinit var player: RecitationPlayer
    private val urls = listOf(Reciters.default.url(1, 1, NO_AUDIO_URL))

    @Before
    fun setUp() {
        val container = testContainer(tmp)
        player = RecitationPlayer(ApplicationProvider.getApplicationContext(), container.audioCache, scope)
    }

    @After
    fun tearDown() {
        player.release()
        scope.cancel()
    }

    @Test
    fun statusFollowsTheControls() {
        // The looper is never idled: the status is what the calls themselves leave behind.
        player.play(urls)
        assertEquals(PlaybackStatus.Buffering, player.status.value)
        player.pause()
        assertEquals(PlaybackStatus.Paused, player.status.value)
        player.toggle(urls)
        assertEquals(PlaybackStatus.Buffering, player.status.value)
        player.toggle(urls)
        assertEquals(PlaybackStatus.Paused, player.status.value)
        player.halt()
        assertEquals(PlaybackStatus.Idle, player.status.value)
        player.play(urls)
        assertEquals(PlaybackStatus.Buffering, player.status.value)
        player.standby()
        assertEquals(PlaybackStatus.Idle, player.status.value)
        player.play(emptyList())
        assertEquals(PlaybackStatus.Idle, player.status.value)
    }
}
