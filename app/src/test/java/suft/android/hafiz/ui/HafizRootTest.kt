package suft.android.hafiz.ui

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.testing.testContainer
import suft.android.hafiz.ui.i18n.EnglishStrings

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class HafizRootTest {

    @get:Rule val rule = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun exists(text: String) = rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun quranLoadFailureOffersRetry() {
        val container = testContainer(tmp, setOf("quran_simple.xml"))
        runBlocking { container.progress.setLanguage(AppLanguage.English) }
        rule.setContent { HafizRoot(container) }

        rule.waitUntil(10_000) { exists(EnglishStrings.loadFailed) }
        rule.onNodeWithText(EnglishStrings.retry).performClick()

        // The second attempt reads the real asset: Home appears.
        rule.waitUntil(15_000) { exists(EnglishStrings.statistics) }
    }
}
