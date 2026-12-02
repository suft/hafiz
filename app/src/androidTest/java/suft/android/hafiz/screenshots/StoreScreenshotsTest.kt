package suft.android.hafiz.screenshots

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import suft.android.hafiz.MainActivity
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.ui.i18n.stringsFor
import suft.android.hafiz.ui.quiz.QuizTestTags

/**
 * Takes the eight Play listing screenshots on a device: `tools/screenshots.py` seeds the progress fixture and the app
 * locale, runs this class with `-e language <tag>` and pulls `files/screenshots/<n>.png`. Each shot is framed with a
 * tagline by [StoreFrame].
 */
@RunWith(AndroidJUnit4::class)
class StoreScreenshotsTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val language = AppLanguage.forTag(InstrumentationRegistry.getArguments().getString("language")!!)!!
    private val strings = stringsFor(language)

    private fun waitFor(matcher: SemanticsMatcher) =
        rule.waitUntil(15_000) { rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(label: String) = tap(hasText(label) or hasContentDescription(label))

    private fun tapTag(tag: String) = tap(hasTestTag(tag))

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        rule.onAllNodes(matcher).onFirst().performClick()
    }

    private fun waitForHome() = waitFor(hasText(strings.statistics))

    private fun openStyle(mode: GameMode, style: GameStyle) {
        waitForHome()
        tap(strings.play)
        tap(strings.gameModeTitle(mode))
        tap(strings.styleTitle(style))
    }

    private fun playRegular(style: GameStyle, option: Int) {
        openStyle(GameMode.Regular, style)
        tapTag("level.0")
        waitFor(hasTestTag(QuizTestTags.option(option)))
    }

    private fun openGameModes() {
        waitForHome()
        tap(strings.play)
        waitFor(hasText(strings.surahOrderTitle))
    }

    private fun shot(n: Int) {
        rule.waitForIdle()
        // The display catches up with the last frame a moment after Compose is idle.
        SystemClock.sleep(300)
        val capture: Bitmap = instrumentation.uiAutomation.takeScreenshot()
        val framed = StoreFrame.render(
            instrumentation.targetContext,
            capture,
            TAGLINES.getValue(language)[n - 1],
            language,
        )
        val file = File(instrumentation.targetContext.filesDir, "screenshots/$n.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { framed.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun home() {
        waitForHome()
        shot(1)
    }

    @Test
    fun guessSurah() {
        playRegular(GameStyle.GuessSurah, 3)
        shot(2)
    }

    @Test
    fun ayahPosition() {
        playRegular(GameStyle.AyahPosition, 1)
        shot(3)
    }

    @Test
    fun statistics() {
        waitForHome()
        tap(strings.statistics)
        tap(strings.tabSurahs)
        shot(4)
    }

    @Test
    fun nextAyah() {
        playRegular(GameStyle.NextAyah, 0)
        shot(5)
    }

    @Test
    fun mutashabihat() {
        // The mode is whole-Quran only, so there is no levels page.
        openStyle(GameMode.Mutashabihat, GameStyle.GuessSurah)
        waitFor(hasTestTag(QuizTestTags.option(1)))
        shot(6)
    }

    @Test
    fun quickGames() {
        openGameModes()
        rule.onAllNodes(hasText(strings.surahOrderTitle)).onFirst().performScrollTo()
        shot(7)
    }

    @Test
    fun surahOrder() {
        openGameModes()
        rule.onAllNodes(hasText(strings.surahOrderTitle)).onFirst().performScrollTo().performClick()
        waitFor(hasText(strings.surahOrderQuestion))
        val pick = SemanticsMatcher("order pick") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("order.pick.") == true
        }
        repeat(2) {
            tap(pick)
            rule.waitForIdle()
        }
        shot(8)
    }
}
