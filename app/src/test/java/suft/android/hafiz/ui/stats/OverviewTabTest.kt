package suft.android.hafiz.ui.stats

import android.app.Application
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class OverviewTabTest {

    @get:Rule val rule = createComposeRule()

    private val s = EnglishStrings

    private fun show(progress: Progress) {
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) { OverviewTab(progress, TestData.quran, 0.dp) }
        }
    }

    /** Scrolls [text] into view (the list is lazy) and checks it is there. */
    private fun see(text: String) {
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text))
        rule.onNodeWithText(text).assertExists()
    }

    @Test
    fun endlessCardsSummariseGames() {
        show(
            Progress(
                runsPlayed = mapOf(GameMode.Mutashabihat.key to 2),
                runPoints = mapOf(GameMode.Mutashabihat.key to 7),
                runBestScores = mapOf(
                    GameMode.Mutashabihat.key to mapOf("a" to 5),
                    GameMode.Survival.key to mapOf("b" to 3),
                ),
                runBestStreak = mapOf(GameMode.Mutashabihat.key to 4),
            ),
        )
        // Survival: a best score from a game left midway, but no finished game.
        see(s.bestScore(3))
        see(s.bestScore(5))
        see(s.gamesPlayed(2))
        see(s.averageScore(4))
        see(s.longestStreak(4))
        rule.onAllNodesWithText(s.gamesPlayed(2)).assertCountEquals(1)
        rule.onAllNodesWithText(s.noGamesYet).assertCountEquals(0)
    }

    @Test
    fun styleCardsGateAccuracyByAnswers() {
        show(
            Progress(
                totalCorrect = 12, totalWrong = 3,
                styleCorrect = mapOf(GameStyle.GuessSurah.key to 9, GameStyle.NextAyah.key to 3),
                styleWrong = mapOf(GameStyle.GuessSurah.key to 3),
            ),
        )
        see(s.statisticsSummary(75, 12))
        see(s.answersSoFar(3))
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(s.noAnswersYet))
        rule.onAllNodesWithText(s.noAnswersYet).onFirst().assertExists()
        // The last card is in view now: the note would sit right below it.
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(s.gameModeTitle(GameMode.Mutashabihat)))
        rule.onAllNodesWithText(s.styleAccuracySinceUpdate).assertCountEquals(0)
    }

    @Test
    fun answersFromBeforeTheStyleCountersAreExplained() {
        show(Progress(totalCorrect = 5))
        see(s.styleAccuracySinceUpdate)
    }
}
