package suft.android.hafiz.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.espresso.Espresso
import suft.android.hafiz.ui.quiz.QuizTestTags
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import android.app.LocaleManager
import android.os.LocaleList
import androidx.activity.ComponentActivity
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import suft.android.hafiz.HafizApp
import suft.android.hafiz.MainActivity
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.MushafEdition
import suft.android.hafiz.domain.ThemeMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.ui.i18n.ArabicStrings
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.i18n.GermanStrings
import suft.android.hafiz.ui.i18n.PortugueseStrings

@RunWith(RobolectricTestRunner::class)
class NavigationTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    // The app defaults to English; these tests drive the Arabic UI, so they store Arabic first.
    @Before
    fun useArabic() {
        runBlocking { (rule.activity.application as HafizApp).container.progress.setLanguage(AppLanguage.Arabic) }
    }

    private val localeManager get() = rule.activity.getSystemService(LocaleManager::class.java)

    @After
    fun clearAppLocales() {
        localeManager.applicationLocales = LocaleList.getEmptyLocaleList()
    }

    private fun waitForText(text: String) =
        rule.waitUntil(15_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    // The Statistics card exists only on Home among Home/Modes/Guide/Styles/Levels.
    private fun waitForHome() = waitForText(ArabicStrings.statistics)

    private fun openStyles(mode: GameMode) {
        waitForHome()
        rule.onNodeWithText(ArabicStrings.play).performClick()
        waitForText(ArabicStrings.gameModes)
        rule.onNodeWithText(ArabicStrings.gameModeTitle(mode)).performClick()
        waitForText(ArabicStrings.chooseStyle)
    }

    private fun doubleBack() {
        rule.mainClock.autoAdvance = false
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
    }

    @Test
    fun doubleBackOnStylesStopsAtModes() {
        openStyles(GameMode.Regular)
        doubleBack()
        rule.onNodeWithText(ArabicStrings.gameModes).assertIsDisplayed()
    }

    @Test
    fun doubleBackOnLevelsStopsAtStyles() {
        openStyles(GameMode.Regular)
        rule.onNodeWithText(ArabicStrings.styleTitle(GameStyle.GuessSurah)).performClick()
        waitForText("العاديات حتى الناس")
        doubleBack()
        rule.onNodeWithText(ArabicStrings.chooseStyle).assertIsDisplayed()
    }

    @Test
    fun mutashabihatOpensTheWholeQuranQuiz() {
        // No audio streaming under Robolectric.
        runBlocking { (rule.activity.application as HafizApp).container.progress.setAutoPlay(false) }
        openStyles(GameMode.Mutashabihat)
        rule.onAllNodesWithText(ArabicStrings.styleTitle(GameStyle.AyahPosition)).assertCountEquals(0)
        rule.onNodeWithText(ArabicStrings.styleTitle(GameStyle.GuessSurah)).performClick()
        waitForText(ArabicStrings.whichSurah)
        rule.onNodeWithText("المصحف كاملاً").assertIsDisplayed()
        rule.onAllNodesWithText("العاديات حتى الناس").assertCountEquals(0)
    }

    @Test
    fun backMidRoundAsksFirst() {
        // No audio streaming under Robolectric.
        runBlocking { (rule.activity.application as HafizApp).container.progress.setAutoPlay(false) }
        openStyles(GameMode.Mutashabihat)
        rule.onNodeWithText(ArabicStrings.styleTitle(GameStyle.GuessSurah)).performClick()
        waitForText(ArabicStrings.whichSurah)
        rule.onNodeWithTag(QuizTestTags.option(0)).performScrollTo().performClick()

        Espresso.pressBack()
        rule.waitForIdle()

        waitForText(ArabicStrings.leaveRoundTitle)
        rule.onNodeWithText(ArabicStrings.whichSurah).assertExists() // the quiz is still on screen
    }

    @Test
    fun doubleTapOnPlayOpensModesOnce() {
        waitForHome()
        rule.mainClock.autoAdvance = false
        val card = rule.onNodeWithText(ArabicStrings.play)
        card.performClick()
        card.performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(ArabicStrings.statistics).assertExists()
    }

    @Test
    fun howToPlayOpensGuideAndBackReturnsHome() {
        waitForHome()
        // A new install also shows the welcome card, whose button opens the same guide.
        rule.onAllNodesWithText(ArabicStrings.howToPlay).onFirst().performClick()
        waitForText(ArabicStrings.guideStylesHeading)
        rule.onNodeWithText(ArabicStrings.guideSettings).performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(ArabicStrings.statistics).assertExists()
    }

    @Test
    fun makkiMadaniGameAppearsInActivity() {
        waitForHome()
        rule.onNodeWithText(ArabicStrings.play).performClick()
        waitForText(ArabicStrings.gameModes)
        rule.onNodeWithText(ArabicStrings.revelationTitle).performScrollTo().performClick()
        waitForText(ArabicStrings.revelationQuestion)
        repeat(5) {
            rule.onNodeWithText(ArabicStrings.makki).performClick()
            rule.onNodeWithText(ArabicStrings.next).performClick()
        }
        waitForText(ArabicStrings.resultTitle)
        rule.onNodeWithText(ArabicStrings.mainMenu).performClick()
        waitForHome()
        rule.onNodeWithText(ArabicStrings.statistics).performScrollTo().performClick()
        waitForText(ArabicStrings.tabActivity)
        rule.onNodeWithText(ArabicStrings.tabActivity).performClick()
        // The tiny test viewport composes only the first rows of the lazy list; scroll the round to it.
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(ArabicStrings.revelationTitle))
        rule.onNodeWithText(ArabicStrings.revelationTitle).assertIsDisplayed()
    }

    @Test
    fun surahOrderGameAppearsInActivity() {
        waitForHome()
        rule.onNodeWithText(ArabicStrings.play).performClick()
        waitForText(ArabicStrings.gameModes)
        rule.onNodeWithText(ArabicStrings.surahOrderTitle).performScrollTo().performClick()
        waitForText(ArabicStrings.surahOrderQuestion)
        val pick = SemanticsMatcher("order pick") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("order.pick.") == true
        }
        repeat(5) {
            // The fourth surah fills its slot by itself, so three taps judge the round.
            rule.waitUntil(5_000) { rule.onAllNodes(pick).fetchSemanticsNodes().isNotEmpty() }
            repeat(3) { rule.onAllNodes(pick)[0].performScrollTo().performClick() }
            rule.onNodeWithText(ArabicStrings.next).performClick()
        }
        waitForText(ArabicStrings.resultTitle)
        rule.onNodeWithText(ArabicStrings.mainMenu).performClick()
        waitForHome()
        rule.onNodeWithText(ArabicStrings.statistics).performScrollTo().performClick()
        waitForText(ArabicStrings.tabActivity)
        rule.onNodeWithText(ArabicStrings.tabActivity).performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(ArabicStrings.surahOrderTitle))
        rule.onNodeWithText(ArabicStrings.surahOrderTitle).assertIsDisplayed()
    }

    @Test
    fun settingsPageChangesLanguageAndEditionAndGoesBack() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.settings).performClick()
        val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        rule.onNodeWithText(ArabicStrings.languageLabel).performClick()
        rule.onAllNodes(radio).assertCountEquals(AppLanguage.entries.size)
        rule.onNodeWithText("English").performClick()
        rule.onNodeWithText(ArabicStrings.save).performClick()
        // The page re-renders in English and stays open.
        waitForText(EnglishStrings.settingsAppSection)
        assertEquals("en", localeManager.applicationLocales.toLanguageTags())
        rule.onNodeWithText(EnglishStrings.languageLabel).performClick()
        rule.onNodeWithText("Deutsch").performClick()
        rule.onNodeWithText(EnglishStrings.save).performClick()
        waitForText(GermanStrings.settingsAppSection)
        assertEquals("de", localeManager.applicationLocales.toLanguageTags())
        rule.onNodeWithText(GermanStrings.mushafEditionLabel).performScrollTo().performClick()
        rule.onNodeWithText(GermanStrings.mushafEditionName(MushafEdition.V2)).performClick()
        rule.onNodeWithText(GermanStrings.save).performClick()
        val container = (rule.activity.application as HafizApp).container
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().mushafEdition } == MushafEdition.V2 }
        rule.onNodeWithContentDescription(GermanStrings.back).performClick()
        waitForText(GermanStrings.statistics)
    }

    @Test
    fun settingsSetThemeReciterAndAutoPlay() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.settings).performClick()
        val container = (rule.activity.application as HafizApp).container
        rule.onNodeWithText(ArabicStrings.themeLabel).performClick()
        // Marking an option and cancelling changes nothing.
        rule.onNodeWithText(ArabicStrings.themeName(ThemeMode.Light)).performClick()
        rule.onNodeWithText(ArabicStrings.cancel).performClick()
        rule.waitForIdle()
        assertEquals(ThemeMode.System, runBlocking { container.progress.progress.first().themeMode })
        rule.onNodeWithText(ArabicStrings.themeLabel).performClick()
        rule.onNodeWithText(ArabicStrings.themeName(ThemeMode.Dark)).performClick()
        rule.onNodeWithText(ArabicStrings.save).performClick()
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().themeMode } == ThemeMode.Dark }
        rule.onNodeWithText(ArabicStrings.reciterLabel).performScrollTo().performClick()
        rule.onNodeWithText("مشاري العفاسي").performClick()
        rule.onNodeWithText(ArabicStrings.save).performClick()
        rule.onNodeWithText(ArabicStrings.autoPlayDescription).performScrollTo().performClick()
        rule.waitUntil(5_000) { !runBlocking { container.progress.progress.first().autoPlay } }
        rule.onNodeWithText(ArabicStrings.themeName(ThemeMode.Dark)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsStepperChangesQuranFontSize() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.settings).performClick()
        val container = (rule.activity.application as HafizApp).container
        // Each tap derives from the stored size, so wait for the write before the next one.
        for (expected in 23..24) {
            rule.onNodeWithContentDescription(ArabicStrings.increaseFontSize).performScrollTo().performClick()
            rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().quranFontSize } == expected }
        }
        rule.onNodeWithContentDescription(ArabicStrings.decreaseFontSize).performScrollTo().performClick()
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().quranFontSize } == 23 }
    }

    @Test
    fun settingsSlidersSetFeedbackDelays() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.settings).performClick()
        val container = (rule.activity.application as HafizApp).container
        rule.onNodeWithTag("settings.correctDelay").performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(3f) }
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().correctDelayTenths } == 30 }
        rule.onNodeWithTag("settings.wrongDelay").performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(4.5f) }
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().wrongDelayTenths } == 45 }
        rule.onNodeWithText(ArabicStrings.autoAdvanceLabel).performScrollTo().performClick()
        rule.waitUntil(5_000) { !runBlocking { container.progress.progress.first().autoAdvance } }
        rule.onNodeWithTag("settings.correctDelay").assertIsNotEnabled()
    }

    @Test
    fun systemAppLanguageOverridesStoredLanguage() {
        waitForHome()
        rule.runOnUiThread { localeManager.applicationLocales = LocaleList.forLanguageTags("en") }
        rule.activityRule.scenario.recreate()
        waitForText(EnglishStrings.statistics)
    }

    @Test
    fun regionalSystemLocaleSelectsItsLanguage() {
        waitForHome()
        rule.runOnUiThread { localeManager.applicationLocales = LocaleList.forLanguageTags("pt-BR") }
        rule.activityRule.scenario.recreate()
        waitForText(PortugueseStrings.statistics)
    }

    @Test
    fun creditsPageShowsTanzilAndGoesBack() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.credits).performClick()
        rule.onNodeWithText(ArabicStrings.developerName).assertIsDisplayed()
        rule.onNodeWithText(ArabicStrings.creditsTanzil).performScrollTo().assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText(ArabicStrings.creditsTanzilLicence).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(ArabicStrings.creditsMushafEditions).performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithText("Phosphor Icons").onFirst().performScrollTo().assertIsDisplayed().assertHasClickAction()
        rule.onAllNodesWithText("Hugeicons").onFirst().performScrollTo().assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("AlrazyLabs").performScrollTo().assertIsDisplayed().assertHasNoClickAction()
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        waitForHome()
    }

    @Test
    fun creditsOpensLicenceText() {
        waitForHome()
        rule.onNodeWithContentDescription(ArabicStrings.credits).performClick()
        rule.onNodeWithText("Inter").performScrollTo().performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasText("SIL Open Font License, Version 1.1", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithContentDescription(ArabicStrings.back).performClick()
        waitForText(ArabicStrings.developerName)
    }

    @Test
    fun customLevelIsCreatedListedAndPlayed() {
        // No audio streaming under Robolectric.
        runBlocking { (rule.activity.application as HafizApp).container.progress.setAutoPlay(false) }
        openStyles(GameMode.Regular)
        rule.onNodeWithText(ArabicStrings.styleTitle(GameStyle.NextAyah)).performClick()
        waitForText("العاديات حتى الناس")
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("custom.new"))
        rule.onNodeWithTag("custom.new").performClick()

        waitForText(ArabicStrings.newCustomLevel)
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("pick.s36"))
        rule.onNodeWithTag("pick.s36").performClick()
        rule.onNodeWithTag("custom.save").performClick()

        // The list keeps its scroll position, so the first levels are not composed; wait for the save instead.
        val container = (rule.activity.application as HafizApp).container
        rule.waitUntil(5_000) { runBlocking { container.progress.progress.first().customLevels.isNotEmpty() } }
        rule.waitUntil(15_000) { rule.onAllNodesWithTag("custom.new").fetchSemanticsNodes().isNotEmpty() }
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("custom.s=36"))
        rule.onNodeWithTag("custom.s=36").assert(hasText("سورة يس")).performClick()

        rule.waitUntil(15_000) {
            rule.onAllNodesWithTag(QuizTestTags.PROMPT).fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithText("سورة يس").fetchSemanticsNodes().size == 1
        }
        rule.onNodeWithText("سورة يس").assertIsDisplayed()
    }
}
