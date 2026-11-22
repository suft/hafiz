package suft.android.hafiz.ui.levels

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.centerRight
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.CustomLevelKind
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Level
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.ui.theme.HafizTheme
import suft.android.hafiz.ui.i18n.ArabicStrings

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class LevelsScreenTest {

    @get:Rule val rule = createComposeRule()

    private val played = mutableListOf<Level>()
    private val swapped = mutableListOf<Pair<String, String>>()
    private val edited = mutableListOf<String>()
    private val playedCustom = mutableListOf<Level>()
    private val deleted = mutableListOf<String>()

    private fun show(style: GameStyle, progress: Progress, mode: GameMode = GameMode.Regular) {
        rule.setContent {
            HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                LevelsScreen(
                    progress = progress,
                    quran = TestData.quran,
                    mode = mode,
                    style = style,
                    onBack = {},
                    onPlay = { played += it },
                    onHelp = {},
                    onPlayCustom = { playedCustom += it },
                    onNewCustom = {},
                    onEditCustom = { edited += it.key },
                    onDeleteCustom = { deleted += it.key },
                    onSwapCustom = { a, b -> swapped += a.key to b.key },
                )
            }
        }
    }

    private fun tap(tag: String) {
        rule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    // Level 1 of Guess the Surah (surahs 100-114) is mastered.
    private val firstMastered = Progress(bestScores = mapOf("surah:100-114" to 20))

    @Test
    fun masteredLevelsCollapseBehindToggle() {
        show(GameStyle.GuessSurah, firstMastered)
        rule.onNodeWithTag("level.0").assertDoesNotExist()
        rule.onNodeWithTag("level.1").assertExists()
        tap("levels.mastered.Short")
        rule.onNodeWithTag("level.0").assertExists()
    }

    @Test
    fun upNextPlaysFirstUnmasteredLevel() {
        show(GameStyle.GuessSurah, firstMastered)
        tap("levels.next")
        assertEquals(listOf(1), played.map { it.index })
    }

    @Test
    fun editModeSwapsCustomNeighbours() {
        val progress = Progress(
            customLevels = listOf(
                CustomLevel(CustomLevelKind.Surahs, listOf(1, 2)),
                CustomLevel(CustomLevelKind.Surahs, listOf(36)),
            ),
        )
        show(GameStyle.NextAyah, progress)
        tap("custom.edit")
        rule.onNodeWithTag("custom.s=1,2.up").performScrollTo().assertIsNotEnabled()
        tap("custom.s=1,2.down")
        assertEquals(listOf("s=1,2" to "s=36"), swapped)
        // The row's centre can sit on one of its action buttons: tap its start side (the right one in Arabic), over the tile.
        rule.onNodeWithTag("custom.s=1,2").performScrollTo().performTouchInput { click(centerRight - Offset(40f, 0f)) }
        assertEquals(listOf("s=1,2"), edited)
        assertTrue(playedCustom.isEmpty())
    }

    @Test
    fun deletingACustomLevelAsksFirst() {
        val level = CustomLevel(CustomLevelKind.Surahs, listOf(36))
        show(GameStyle.NextAyah, Progress(customLevels = listOf(level)))
        tap("custom.edit")
        tap("custom.s=36.delete")
        val name = Levels.custom(GameStyle.NextAyah, level, TestData.quran).name(AppLanguage.Arabic)
        rule.onNodeWithText(ArabicStrings.deleteCustomLevelQuestion(name)).assertExists()
        rule.onNodeWithText(ArabicStrings.cancel).performClick()
        assertTrue(deleted.isEmpty())

        tap("custom.s=36.delete")
        rule.onNodeWithText(ArabicStrings.delete).performClick()
        assertEquals(listOf("s=36"), deleted)
    }

    @Test
    fun endlessModeShowsTheBestScore() {
        val first = Levels.forStyle(GameStyle.GuessSurah, TestData.quran)[0]
        val progress = Progress(runBestScores = mapOf(GameMode.Survival.key to mapOf(first.id to 7)))
        show(GameStyle.GuessSurah, progress, mode = GameMode.Survival)
        rule.onAllNodesWithText(ArabicStrings.bestScore(7)).onFirst().assertExists()
    }
}
