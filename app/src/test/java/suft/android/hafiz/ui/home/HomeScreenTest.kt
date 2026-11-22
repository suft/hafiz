package suft.android.hafiz.ui.home

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.AppContainer
import suft.android.hafiz.data.Progress
import suft.android.hafiz.data.localEpochDay
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.testing.testContainer
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class HomeScreenTest {

    @get:Rule val rule = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val s = EnglishStrings
    private lateinit var container: AppContainer
    private val today = localEpochDay()
    private var continued = 0

    @Before
    fun setUp() {
        container = testContainer(tmp)
    }

    private fun show(progress: Progress, continueTo: Pair<GameMode, Level>? = null) {
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                HomeScreen(container, progress, {}, {}, {}, {}, {}, continueTo, onContinue = { continued++ })
            }
        }
    }

    @Test
    fun continueRowNamesModeAndLevel() {
        val g = Levels.forStyle(GameStyle.GuessSurah, TestData.quran)[0]
        show(Progress(), GameMode.Survival to g)

        rule.onNodeWithText(
            "${s.gameModeTitle(GameMode.Survival)} · ${s.styleTitle(GameStyle.GuessSurah)} · ${g.name(AppLanguage.English)}",
        ).assertExists()
        rule.onNodeWithText(s.continueLabel).performClick()
        assertEquals(1, continued)
    }

    @Test
    fun heroWarnsWhenTheStreakIsAtRisk() {
        show(
            Progress(
                totalCorrect = 4, totalWrong = 1,
                dayStreak = 3, lastStreakDay = today - 1, lastActiveDay = today, answersOnLastActiveDay = 9,
            ),
        )
        rule.onNodeWithText(s.streakAtRisk(1)).assertExists()
        // Five answers are too few for an accuracy.
        rule.onNodeWithText("—").assertExists()
        rule.onNodeWithText(s.answersSoFar(5)).assertExists()
    }

    @Test
    fun heroShowsAccuracyFromTwentyAnswers() {
        show(Progress(totalCorrect = 18, totalWrong = 2))
        rule.onNodeWithText(s.percent(90)).assertExists()
        rule.onNodeWithText(s.statisticsSummary(90, 20)).assertExists()
    }
}
