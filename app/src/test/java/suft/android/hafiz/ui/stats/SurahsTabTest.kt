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
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    private val practised = mutableListOf<Int>()
    private val reviewed = mutableListOf<List<Int>>()
    private val resetSurahs = mutableListOf<Int>()

    @Composable
    private fun Tab(
        progress: Progress = Progress(surahCorrect = mapOf(0 to 1), surahWrong = mapOf(0 to 9)),
        selected: Int? = null,
    ) = SurahsTab(
        progress = progress,
        quran = TestData.quran,
        selected = selected,
        onSelect = {},
        onPractice = { practised += it },
        onReview = { reviewed += it },
        onResetSurah = { resetSurahs += it },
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

    private val clean = List(10) { true }
    private val three = mapOf(0 to clean, 1 to clean, 2 to clean)

    private fun assertEmptyReviewSays(progress: Progress, text: String) {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab(progress) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text))
        rule.onNode(hasText(text)).assertExists()
    }

    @Test
    fun emptyReviewListNamesWhatIsTrueAfterOlderMistakes() = assertEmptyReviewSays(
        Progress(
            totalCorrect = 60, totalWrong = 1,
            surahCorrect = mapOf(0 to 20, 1 to 20, 2 to 20), surahWrong = mapOf(0 to 1), surahRecent = three,
        ),
        ArabicStrings.nothingToReview(90),
    )

    @Test
    fun emptyReviewListNamesWhatIsTrueAtNinetyPercent() = assertEmptyReviewSays(
        Progress(
            totalCorrect = 29, totalWrong = 1,
            surahCorrect = mapOf(0 to 9, 1 to 10, 2 to 10), surahWrong = mapOf(0 to 1),
            surahRecent = three + (0 to List(9) { true } + false),
        ),
        ArabicStrings.nothingToReview(90),
    )

    @Test
    fun emptyReviewListNamesWhatIsTrueWithNoMistakes() = assertEmptyReviewSays(
        Progress(totalCorrect = 30, surahCorrect = mapOf(0 to 10, 1 to 10, 2 to 10), surahRecent = three),
        ArabicStrings.noMistakes,
    )

    private val weak = Progress(
        totalCorrect = 1, totalWrong = 9, surahCorrect = mapOf(0 to 1), surahWrong = mapOf(0 to 9),
    )

    @Test
    fun reviewStartsWithTheWeakSurahs() {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab(weak) } }
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(ArabicStrings.reviewWeakSurahs))
        rule.onNodeWithText(ArabicStrings.reviewWeakSurahs).performClick()
        assertEquals(listOf(listOf(0)), reviewed)
    }

    @Test
    fun selectedSurahIsResetOnlyAfterConfirming() {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab(weak, selected = 0) } }
        rule.onNodeWithText(ArabicStrings.resetSurah).performScrollTo().performClick()
        rule.onNodeWithText(ArabicStrings.cancel).performClick()
        assertTrue(resetSurahs.isEmpty())

        rule.onNodeWithText(ArabicStrings.resetSurah).performScrollTo().performClick()
        val name = TestData.quran.surahs[0].displayName(AppLanguage.Arabic)
        rule.onNodeWithText(ArabicStrings.resetSurahQuestion(name)).assertExists()
        rule.onNodeWithText(ArabicStrings.reset).performClick()
        assertEquals(listOf(0), resetSurahs)
    }

    @Test
    fun unpractisedSelectionOffersPracticeOnly() {
        rule.setContent { HafizTheme(AppLanguage.Arabic, darkTheme = false) { Tab(Progress(), selected = 5) } }
        rule.onNodeWithText(ArabicStrings.notPractisedYet).performScrollTo().assertExists()
        rule.onAllNodesWithText(ArabicStrings.resetSurah).assertCountEquals(0)
        rule.onNodeWithText(ArabicStrings.practice).performClick()
        assertEquals(listOf(5), practised)
    }
}
