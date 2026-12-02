package suft.android.hafiz.ui.order

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.testing.testContainer
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "w360dp-h740dp-xhdpi")
class SurahOrderScreenTest {

    @get:Rule val rule = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val pick = SemanticsMatcher("order pick") {
        it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("order.pick.") == true
    }

    /** How far the round's column could still scroll: 0 when everything fits the screen. */
    private fun scrollRange(): Float = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        .fetchSemanticsNodes().maxOf { it.config[SemanticsProperties.VerticalScrollAxisRange].maxValue() }

    @Test
    fun aRoundFitsAPhoneScreenWithoutScrolling() {
        val container = testContainer(tmp)
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                SurahOrderScreen(container = container, quran = TestData.quran, onBack = {}, onMainMenu = {})
            }
        }
        rule.waitUntil(10_000) {
            rule.onAllNodesWithText(EnglishStrings.surahOrderQuestion).fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(0f, scrollRange(), 0f)

        repeat(2) { rule.onAllNodes(pick)[0].performClick() }
        rule.waitForIdle()
        assertEquals(0f, scrollRange(), 0f)

        // Three placed: nothing is judged yet, the last surah is still offered.
        rule.onAllNodes(pick)[0].performClick()
        rule.waitForIdle()
        assertEquals(1, rule.onAllNodes(pick).fetchSemanticsNodes().size)
        assertEquals(0f, scrollRange(), 0f)

        // The offered order is never the right one: the fourth tap judges the round as wrong and shows the answer line.
        rule.onAllNodes(pick)[0].performClick()
        rule.waitForIdle()
        assertEquals(0f, scrollRange(), 0f)
    }
}
