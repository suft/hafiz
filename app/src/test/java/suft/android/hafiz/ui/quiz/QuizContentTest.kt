package suft.android.hafiz.ui.quiz

import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.then
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.espresso.Espresso
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import suft.android.hafiz.audio.PlaybackStatus
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.domain.Levels
import suft.android.hafiz.domain.PageSide
import suft.android.hafiz.domain.QuestionGenerator
import suft.android.hafiz.ui.i18n.ArabicStrings
import suft.android.hafiz.ui.theme.HafizTheme
import suft.android.hafiz.testing.TestData

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class)
class QuizContentTest {

    @get:Rule val rule = createComposeRule()

    private val quran = TestData.quran

    /** Ayat al-Kursi (2:255) on the whole-Quran level of [style]. */
    private fun state(
        style: GameStyle,
        selected: Int? = null,
        finished: Boolean = false,
        language: AppLanguage = AppLanguage.Arabic,
    ): QuizUiState {
        val level = Levels.forStyle(style, quran).first { it.surahRange == 0..113 && !it.openings }
        val ayah = quran.surahs[1].firstAyah + 254
        val question = QuestionGenerator(quran, level, language, Random(1), layout = TestData.mushafLayout())
            .questionFor(ayah..ayah)
        return QuizUiState(
            level = level,
            number = 1,
            question = question,
            selected = selected,
            finished = finished,
            mode = GameMode.Regular,
        )
    }

    private var backs = 0

    private fun show(state: QuizUiState, size: DpSize? = null, fontScale: Float? = null, language: AppLanguage = AppLanguage.Arabic) {
        rule.setContent {
            HafizTheme(language, darkTheme = false) {
                var override = DeviceConfigurationOverride.Companion.ForcedSize(size ?: DpSize(360.dp, 800.dp))
                if (fontScale != null) override = override.then(DeviceConfigurationOverride.Companion.FontScale(fontScale))
                DeviceConfigurationOverride(override) { Content(state) }
            }
        }
    }

    private var playback = PlaybackStatus.Idle
    private var nextLevel: (() -> Unit)? = null

    @Composable
    private fun Content(state: QuizUiState) {
        QuizContent(
            state = state,
            playback = playback,
            snackbar = remember { SnackbarHostState() },
            onBack = { backs++ },
            onMainMenu = {},
            onSelect = {},
            onNext = {},
            onHoldFeedback = {},
            onTogglePlayback = {},
            onReciter = {},
            onAutoPlay = {},
            onRestart = {},
            onShareResult = {},
            onRetryAssets = {},
            onNextLevel = nextLevel,
        )
    }

    private fun assertEverythingReachable(state: QuizUiState) {
        rule.onNodeWithTag(QuizTestTags.PROMPT).assertIsDisplayed().assertHeightIsAtLeast(120.dp)
        state.question!!.reference?.let { rule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        state.question.options.indices.forEach { rule.onNodeWithTag(QuizTestTags.option(it)).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun nextAyahFits360x640() {
        val s = state(GameStyle.NextAyah)
        show(s, DpSize(360.dp, 640.dp))
        assertEverythingReachable(s)
    }

    @Test
    fun nextAyahFits360x640InEnglish() {
        val s = state(GameStyle.NextAyah, language = AppLanguage.English)
        show(s, DpSize(360.dp, 640.dp), language = AppLanguage.English)
        assertEverythingReachable(s)
    }

    @Test
    fun nextAyahFitsAtFontScale2() {
        val s = state(GameStyle.NextAyah)
        show(s, DpSize(411.dp, 914.dp), fontScale = 2f)
        assertEverythingReachable(s)
    }

    @Test
    fun guessSurahFits320x568() {
        val s = state(GameStyle.GuessSurah)
        show(s, DpSize(320.dp, 568.dp))
        assertEverythingReachable(s)
    }

    @Test
    fun guessSurahFits320x568InEnglish() {
        val s = state(GameStyle.GuessSurah, language = AppLanguage.English)
        show(s, DpSize(320.dp, 568.dp), language = AppLanguage.English)
        assertEverythingReachable(s)
    }

    @Test
    fun positionFits320x568() {
        val s = state(GameStyle.AyahPosition)
        show(s, DpSize(320.dp, 568.dp))
        assertEverythingReachable(s)
    }

    @Test
    fun positionPutsTheRightPageOnTheRight() {
        show(state(GameStyle.AyahPosition), DpSize(360.dp, 800.dp))
        fun bounds(side: PageSide) = rule.onNodeWithTag(QuizTestTags.option(side.ordinal)).getUnclippedBoundsInRoot()
        assertTrue("right page right of left page", bounds(PageSide.Right).left >= bounds(PageSide.Left).right)
        assertTrue("same row", bounds(PageSide.Right).top == bounds(PageSide.Left).top)
    }

    @Test
    fun positionPutsTheRightPageOnTheRightInEnglish() {
        show(state(GameStyle.AyahPosition, language = AppLanguage.English), DpSize(360.dp, 800.dp), language = AppLanguage.English)
        fun bounds(side: PageSide) = rule.onNodeWithTag(QuizTestTags.option(side.ordinal)).getUnclippedBoundsInRoot()
        assertTrue("right page right of left page", bounds(PageSide.Right).left >= bounds(PageSide.Left).right)
        assertTrue("same row", bounds(PageSide.Right).top == bounds(PageSide.Left).top)
    }

    @Test
    fun landscapeUsesTwoPanes() {
        val s = state(GameStyle.NextAyah)
        show(s, DpSize(640.dp, 360.dp))
        assertEverythingReachable(s)
        val promptBottom = rule.onNodeWithTag(QuizTestTags.PROMPT).getUnclippedBoundsInRoot().bottom
        val optionTop = rule.onNodeWithTag(QuizTestTags.option(0)).getUnclippedBoundsInRoot().top
        assertTrue("options pane sits beside the prompt ($optionTop < $promptBottom)", optionTop < promptBottom)
    }

    @Test
    fun nextAyahOptionsStayPut() = assertOptionsStayPut(GameStyle.NextAyah)

    @Test
    fun guessSurahOptionsStayPut() = assertOptionsStayPut(GameStyle.GuessSurah)

    private fun optionFontSize(s: QuizUiState): TextUnit {
        show(s)
        val results = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(s.question!!.options[0], useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.first().layoutInput.style.fontSize
    }

    @Test
    fun nextAyahOptionsUseTheChosenSize() {
        assertEquals(28.sp, optionFontSize(state(GameStyle.NextAyah).copy(quranFontSize = 28)))
    }

    @Test
    fun guessSurahOptionsIgnoreTheSize() {
        assertNotEquals(28.sp, optionFontSize(state(GameStyle.GuessSurah).copy(quranFontSize = 28)))
    }

    @Test
    fun promptUsesTheChosenSize() {
        val s = state(GameStyle.GuessSurah).copy(quranFontSize = 30)
        show(s)
        val results = mutableListOf<TextLayoutResult>()
        rule.onNode(hasText(s.question!!.promptAyahs.first(), substring = true), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        assertEquals(30.sp, results.first().layoutInput.style.fontSize)
    }

    /** The options pane sits at the same place for a long prompt (2:255) and a short one (108:1). */
    private fun assertOptionsStayPut(style: GameStyle) {
        run {
            val level = Levels.forStyle(style, quran).first { it.surahRange == 0..113 && !it.openings }
            fun stateFor(ayah: Int) = QuizUiState(
                level = level,
                number = 1,
                question = QuestionGenerator(quran, level, AppLanguage.Arabic, Random(1), layout = TestData.mushafLayout())
                    .questionFor(ayah..ayah),
                mode = GameMode.Regular,
            )
            var current by mutableStateOf(stateFor(quran.surahs[1].firstAyah + 254)) // 2:255, long
            rule.setContent {
                HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                    DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 800.dp))) {
                        Content(current)
                    }
                }
            }
            fun tops() = List(4) { rule.onNodeWithTag(QuizTestTags.option(it)).getUnclippedBoundsInRoot().top.value }
            val long = tops()
            current = stateFor(quran.surahs[107].firstAyah) // 108:1, short
            rule.waitForIdle()
            assertEquals("$style: options moved", long[0], tops()[0])
        }
    }

    @Test
    fun autoPlaySwitchHasAName() {
        show(state(GameStyle.GuessSurah))
        rule.onNode(isToggleable() and hasContentDescription(ArabicStrings.autoPlayDescription)).assertExists()
    }

    @Test
    fun backClosesResultDialog() {
        show(state(GameStyle.GuessSurah, selected = 0, finished = true))
        rule.waitForIdle()
        Espresso.pressBackUnconditionally()
        rule.waitForIdle()
        assertEquals(1, backs)
    }

    @Test
    fun answerIsAnnounced() {
        val s = state(GameStyle.GuessSurah)
        show(s.copy(selected = s.question!!.correctOption))
        rule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
                hasContentDescription(ArabicStrings.correctAnswer, substring = true),
        ).onFirst().assertExists()
    }

    @Test
    fun optionsScrollResetsOnNextQuestion() {
        var current by mutableStateOf(state(GameStyle.NextAyah))
        rule.setContent {
            HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                val override = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp))
                    .then(DeviceConfigurationOverride.FontScale(2f))
                DeviceConfigurationOverride(override) { Content(current) }
            }
        }
        rule.onNodeWithTag(QuizTestTags.option(3)).performScrollTo()
        rule.onNodeWithTag(QuizTestTags.option(0)).assertIsNotDisplayed() // precondition: the pane really scrolled

        current = state(GameStyle.NextAyah).copy(number = 2)
        rule.waitForIdle()

        rule.onNodeWithTag(QuizTestTags.option(0)).assertIsDisplayed()
    }

    @Test
    fun headerStaysPutWhenAnsweredAtFontScale2() {
        val open = state(GameStyle.GuessSurah).copy(mode = GameMode.Survival)
        var current by mutableStateOf(open)
        rule.setContent {
            HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                val override = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 800.dp))
                    .then(DeviceConfigurationOverride.FontScale(2f))
                DeviceConfigurationOverride(override) { Content(current) }
            }
        }
        fun promptTop() = rule.onNodeWithTag(QuizTestTags.PROMPT).getUnclippedBoundsInRoot().top.value
        val before = promptTop()
        rule.onNodeWithText(ArabicStrings.next).assertDoesNotExist()

        current = open.copy(selected = open.question!!.correctOption)
        rule.waitForIdle()

        assertEquals("the prompt moved when Next appeared", before, promptTop())
        rule.onNodeWithText(ArabicStrings.next).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun resultDialogButtonsReachableInLandscape() {
        show(state(GameStyle.NextAyah, selected = 0, finished = true).copy(score = 1), DpSize(640.dp, 360.dp))
        listOf(ArabicStrings.retry, ArabicStrings.shareResult, ArabicStrings.levelsList, ArabicStrings.mainMenu).forEach {
            rule.onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun mutashabihatResultOffersStyles() {
        show(state(GameStyle.GuessSurah, selected = 0, finished = true).copy(mode = GameMode.Mutashabihat))
        rule.onNodeWithText(ArabicStrings.chooseStyle).assertExists()
    }

    @Test
    fun practiceRoundShowsNoRecord() {
        show(
            state(GameStyle.GuessSurah, selected = 0, finished = true)
                .copy(level = Levels.surahPractice(102, quran), score = 2, previousBest = 1),
        )
        rule.onNodeWithText(ArabicStrings.mainMenu).assertExists() // the result dialog is up
        rule.onNodeWithText(ArabicStrings.newRecord(1)).assertDoesNotExist()
    }

    @Test
    fun correctOptionScrollsIntoView() {
        val base = state(GameStyle.NextAyah)
        val q = base.question!!
        // The correct option last, below the fold of the options pane.
        val rotated = q.copy(
            options = q.options.filterIndexed { i, _ -> i != q.correctOption } + q.options[q.correctOption],
            correctOption = 3,
        )
        var current by mutableStateOf(base.copy(question = rotated))
        rule.setContent {
            HafizTheme(AppLanguage.Arabic, darkTheme = false) {
                val override = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp))
                    .then(DeviceConfigurationOverride.FontScale(2f))
                DeviceConfigurationOverride(override) { Content(current) }
            }
        }
        rule.onNodeWithTag(QuizTestTags.option(3)).assertIsNotDisplayed() // precondition

        current = current.copy(selected = 0)
        rule.waitForIdle()

        rule.onNodeWithTag(QuizTestTags.option(3)).assertIsDisplayed()
    }

    @Test
    fun wrongAnswerAnnouncesTheCorrectOne() {
        val s = state(GameStyle.GuessSurah)
        val q = s.question!!
        show(s.copy(selected = (q.correctOption + 1) % q.options.size))
        rule.onAllNodes(
            hasContentDescription(ArabicStrings.correctAnswerIs(q.options[q.correctOption]), substring = true),
        ).onFirst().assertExists()
    }

    @Test
    fun bufferingShowsPause() {
        playback = PlaybackStatus.Buffering
        show(state(GameStyle.GuessSurah))
        rule.onAllNodesWithContentDescription(ArabicStrings.pause).onFirst().assertExists()
    }

    @Test
    fun zeroScoreHidesShare() {
        show(state(GameStyle.GuessSurah, selected = 0, finished = true).copy(score = 0))
        rule.onNodeWithText(ArabicStrings.mainMenu).assertExists() // the result dialog is up
        rule.onNodeWithText(ArabicStrings.shareResult).assertDoesNotExist()
    }

    @Test
    fun masteredRoundOffersNextLevel() {
        nextLevel = {}
        val s = state(GameStyle.GuessSurah, selected = 0, finished = true)
        show(s.copy(score = s.level.masteryScore))
        rule.onNodeWithText(ArabicStrings.nextLevel).assertExists()
    }

    @Test
    fun quranSizeIsCapped() {
        val s = state(GameStyle.GuessSurah).copy(quranFontSize = 32)
        show(s, fontScale = 2f)
        val results = mutableListOf<TextLayoutResult>()
        rule.onNode(hasText(s.question!!.promptAyahs.first(), substring = true), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        assertEquals(24.sp, results.first().layoutInput.style.fontSize)
    }
}
