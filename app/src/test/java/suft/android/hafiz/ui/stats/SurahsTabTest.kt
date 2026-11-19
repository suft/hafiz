package suft.android.hafiz.ui.stats

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.ui.i18n.ArabicStrings
import suft.android.hafiz.ui.theme.HafizTheme

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SurahsTabTest {

    @get:Rule val rule = createComposeRule()

    @Composable
    private fun Tab(progress: Progress = Progress(surahCorrect = mapOf(0 to 1), surahWrong = mapOf(0 to 9))) = SurahsTab(
        progress = progress,
        quran = TestData.quran,
        selected = null,
        onSelect = {},
        onPractice = {},
        onReview = {},
        onResetSurah = {},
        bottomPadding = 0.dp,
    )

    @Test
    fun fewAnswersTier() {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab(Progress(surahCorrect = mapOf(0 to 1))) } }
        rule.onAllNodesWithContentDescription(ArabicStrings.tierFew, substring = true).onFirst().assertExists()
    }

    @Test
    fun mapCellsExposeTheirTier() {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab() } }
        rule.onAllNodesWithContentDescription(ArabicStrings.tierWeak, substring = true).onFirst().assertExists()
    }

    @Test
    fun mapCellsAreAtLeast48dp() {
        rule.setContent {
            HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 800.dp))) { Tab() }
            }
        }
        rule.onAllNodesWithContentDescription(ArabicStrings.tierWeak, substring = true).onFirst().assertWidthIsAtLeast(48.dp)
    }
}
