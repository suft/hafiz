package suft.android.hafiz.ui.stats

import android.app.Application
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.data.RoundRecord
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.RevelationQuiz
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ActivityTabTest {

    @get:Rule val rule = createComposeRule()

    private val s = EnglishStrings
    private val quran = TestData.quran
    private val g = Levels.forStyle(GameStyle.GuessSurah, quran)[0]
    private val p = Levels.forStyle(GameStyle.AyahPosition, quran)[0]

    /** A viewport tall enough for every row to be composed at once. */
    private fun show(progress: Progress) {
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(400.dp, 4000.dp))) {
                    ActivityTab(progress, quran, today = 100L, bottomPadding = 0.dp)
                }
            }
        }
    }

    @Test
    fun emptyHistorySaysSo() {
        show(Progress())
        rule.onNodeWithText(s.noRoundsYet).assertExists()
    }

    @Test
    fun roundsOfEveryKindAreListed() {
        show(
            Progress()
                .withQuickGame(RevelationQuiz.MODE_KEY, 4, 5, 100)
                .withFinishedRun(RoundRecord(g.id, 6, 7, 98, GameMode.Survival.key))
                .withCompletedRound(RoundRecord("x", 1, 1, 100, "bogus")),
        )
        rule.onNodeWithText(s.revelationTitle).assertExists()
        rule.onNodeWithText(s.daysAgo(0)).assertExists()
        rule.onNodeWithText(s.fraction(4, 5)).assertExists()
        rule.onNodeWithText("${s.gameModeTitle(GameMode.Survival)} · ${s.styleTitle(GameStyle.GuessSurah)} · ${s.daysAgo(2)}")
            .assertExists()
        // The record of an unknown mode is dropped without a trace.
        rule.onAllNodesWithText(s.fraction(1, 1)).assertCountEquals(0)
    }

    @Test
    fun chartFollowsTheChosenStyle() {
        show(
            Progress()
                .withCompletedRound(RoundRecord(g.id, 10, 20, 96))
                .withCompletedRound(RoundRecord(g.id, 15, 20, 97))
                .withCompletedRound(RoundRecord(p.id, 5, 10, 98))
                .withCompletedRound(RoundRecord(p.id, 8, 10, 99)),
        )
        // The newest round is of the position style, so its chart opens first (two options: a guesser scores 50 %).
        rule.onNodeWithContentDescription("${s.scoreTrendDescription(50, 80)}, ${s.guessingLevel} ${s.percent(50)}")
            .assertExists()

        rule.onNodeWithText(s.styleTitle(GameStyle.GuessSurah)).performClick()
        rule.onNodeWithContentDescription("${s.scoreTrendDescription(50, 75)}, ${s.guessingLevel} ${s.percent(25)}")
            .assertExists()
    }
}
