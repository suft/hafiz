package suft.android.hafiz

import android.app.Application
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.testing.testContainer

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AppContainerTest {

    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun failedAssetIsRetried() {
        val container = testContainer(tmp, setOf("mutashabihat.txt"))
        runBlocking { assertNull(withTimeout(10_000) { container.awaitMutashabihat() }) }
        assertEquals(setOf(Asset.Mutashabihat), container.failedAssets.value)

        container.retryAssets()
        runBlocking { assertNotNull(withTimeout(10_000) { container.awaitMutashabihat() }) }
        assertTrue(container.failedAssets.value.isEmpty())
    }

    @Test
    fun failedQuranHoldsBackTheExtrasUntilRetried() {
        val container = testContainer(tmp, setOf("quran_simple.xml"))
        runBlocking {
            assertNull(withTimeout(10_000) { container.awaitMutashabihat() })
            assertNull(withTimeout(10_000) { container.awaitMushafLayouts() })
        }
        assertEquals(setOf(Asset.Quran), container.failedAssets.value)

        container.retryAssets()
        runBlocking {
            withTimeout(10_000) { container.quran.first { it != null } }
            assertNotNull(withTimeout(10_000) { container.awaitMutashabihat() })
        }
    }
}
