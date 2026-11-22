package suft.android.hafiz.testing

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.io.IOException
import java.util.Collections
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.fail
import org.junit.rules.TemporaryFolder
import org.robolectric.shadows.ShadowLooper
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress

/** Runs the main looper until [condition] holds, so coroutines posted to Dispatchers.Main make progress. */
fun idleMainUntil(timeoutMs: Long = 10_000, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (true) {
        ShadowLooper.idleMainLooper()
        if (condition()) return
        if (System.currentTimeMillis() > deadline) fail("Condition not met within $timeoutMs ms")
        Thread.sleep(10)
    }
}

/** Polls the stored progress until [condition] holds; fails with the last value on timeout. */
fun awaitProgress(container: AppContainer, timeoutMs: Long = 5_000, condition: (Progress) -> Boolean): Progress {
    val deadline = System.currentTimeMillis() + timeoutMs
    var last: Progress
    while (true) {
        last = runBlocking { container.progress.progress.first() }
        if (condition(last)) return last
        if (System.currentTimeMillis() > deadline) fail("Progress condition not met within $timeoutMs ms; last = $last")
        Thread.sleep(25)
    }
}

/** Refuses connections at once: no test streams real recitations. */
const val NO_AUDIO_URL = "http://127.0.0.1:1/"

/** A container backed by a progress file that does not exist yet; each asset in [failingAssets] fails to open once. */
fun testContainer(tmp: TemporaryFolder, failingAssets: Set<String> = emptySet()): AppContainer {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val failuresLeft = Collections.synchronizedSet(failingAssets.toMutableSet())
    return AppContainer(
        context,
        File(tmp.root, "progress.json"),
        recitationBaseUrl = NO_AUDIO_URL,
        openAsset = { name ->
            if (failuresLeft.remove(name)) throw IOException("test: $name is unreadable") else context.assets.open(name)
        },
    )
}

/** Like [idleMainUntil], but moves the looper clock on by [stepMs] each turn, so delayed work (ExoPlayer, timers) runs. */
fun idleMainAdvancingUntil(timeoutMs: Long = 15_000, stepMs: Long = 100, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (true) {
        ShadowLooper.idleMainLooper(stepMs, TimeUnit.MILLISECONDS)
        if (condition()) return
        if (System.currentTimeMillis() > deadline) fail("Condition not met within $timeoutMs ms")
        Thread.sleep(10)
    }
}
