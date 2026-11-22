package suft.android.hafiz.ui.levels

import android.app.Application
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.CustomLevel
import suft.android.hafiz.domain.CustomLevelKind
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.testing.TestData
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class CustomLevelScreenTest {

    @get:Rule val rule = createComposeRule()

    private val s = EnglishStrings
    private val saved = mutableListOf<CustomLevel>()

    private fun show(progress: Progress, editKey: String) {
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                CustomLevelScreen(progress, TestData.quran, editKey, onBack = {}, onSave = { saved += it })
            }
        }
    }

    /** Ticks the row of [tag], scrolling it into view first (the list is lazy). */
    private fun pick(tag: String) {
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag(tag))
        rule.onNodeWithTag(tag).performClick()
    }

    @Test
    fun singleSurahIsFlaggedThenSaved() {
        show(Progress(), editKey = "")
        pick("pick.s1")
        rule.onNodeWithText(s.customLevelOneSurah(s.styleTitle(GameStyle.GuessSurah))).assertExists()

        pick("pick.s2")
        rule.onAllNodesWithText(s.customLevelOneSurah(s.styleTitle(GameStyle.GuessSurah))).assertCountEquals(0)

        rule.onNodeWithTag("custom.name").performTextInput("  Mine  ")
        rule.onNodeWithTag("custom.save").performClick()
        val level = saved.single()
        assertEquals("s=1,2", level.key)
        assertEquals("Mine", level.name)
    }

    @Test
    fun duplicateSelectionCannotBeSaved() {
        show(Progress(customLevels = listOf(CustomLevel(CustomLevelKind.Surahs, listOf(36)))), editKey = "")
        pick("pick.s36")
        rule.onNodeWithText(s.customLevelExists).assertExists()
        rule.onNodeWithTag("custom.save").assertIsNotEnabled()
    }

    @Test
    fun editingKeepsItsOwnSelection() {
        val mine = CustomLevel(CustomLevelKind.Surahs, listOf(1, 2), "Mine")
        show(Progress(customLevels = listOf(mine)), editKey = "s=1,2")
        rule.onNodeWithText(s.editCustomLevel).assertExists()
        rule.onAllNodesWithText(s.customLevelExists).assertCountEquals(0)

        rule.onNodeWithTag("custom.save").performClick()
        assertEquals("s=1,2", saved.single().key)
    }

    @Test
    fun juzTabSavesJuz() {
        show(Progress(), editKey = "")
        rule.onNodeWithText(s.juzTab).performClick()
        pick("pick.j30")
        rule.onNodeWithTag("custom.save").performClick()
        assertEquals("j=30", saved.single().key)
    }
}
