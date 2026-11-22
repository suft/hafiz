package suft.android.hafiz.ui.stats

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.testing.awaitProgress
import suft.android.hafiz.testing.testContainer
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class StatsScreenTest {

    @get:Rule val rule = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val s = EnglishStrings

    @Test
    fun clearingStatisticsAsksFirst() {
        val container = testContainer(tmp)
        runBlocking { container.progress.recordAnswer(GameStyle.GuessSurah, 0, true) }
        val progress = runBlocking { container.progress.progress.first() }
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                StatsScreen(container, progress, TestData.quran, {}, {}, {})
            }
        }

        rule.onNodeWithContentDescription(s.clearStatistics).performClick()
        rule.onNodeWithText(s.cancel).performClick()
        assertEquals(1, awaitProgress(container) { true }.overall.total)

        rule.onNodeWithContentDescription(s.clearStatistics).performClick()
        rule.onNodeWithText(s.clear).performClick()
        awaitProgress(container) { it.overall.total == 0 }
    }

    @Test
    fun nothingToClearHidesTheButton() {
        val container = testContainer(tmp)
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                StatsScreen(container, Progress(), TestData.quran, {}, {}, {})
            }
        }
        rule.onAllNodesWithContentDescription(s.clearStatistics).assertCountEquals(0)
    }
}
