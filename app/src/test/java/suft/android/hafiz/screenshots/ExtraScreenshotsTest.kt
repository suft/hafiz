package suft.android.hafiz.screenshots

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import suft.android.hafiz.HafizApp
import suft.android.hafiz.MainActivity
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.GameMode
import suft.android.hafiz.domain.GameStyle
import suft.android.hafiz.ui.i18n.stringsFor
import suft.android.hafiz.ui.quiz.QuizTestTags

/**
 * Renders the extra screenshots in `fastlane/screenshots-extra/<locale>/` (not uploaded to Play) in every language,
 * with Roborazzi on the JVM. Skipped in normal test runs: `mise run screenshots-extra` records them. There is no
 * pixel comparison anywhere. The Play listing shots are taken on an emulator by `StoreScreenshotsTest`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// A 1080x1920 viewport at 420 dpi.
@Config(qualifiers = "w411dp-h731dp-port-420dpi")
class ExtraScreenshotsTest(private val language: AppLanguage) {

    // Seeding has to happen before the activity starts, so this is not createAndroidComposeRule.
    @get:Rule val rule = createEmptyComposeRule()

    private val strings = stringsFor(language)

    @Before
    fun seed() {
        assumeTrue(System.getProperty("roborazzi.test.record") == "true")
        val app = ApplicationProvider.getApplicationContext<HafizApp>()
        runBlocking {
            app.container.progress.setLanguage(language)
            app.container.progress.setAutoPlay(false)
        }
    }

    private fun launch(block: () -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { block() }
    }

    private fun waitFor(matcher: SemanticsMatcher) =
        rule.waitUntil(15_000) { rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun exists(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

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

    private fun capture(name: String) {
        captureScreenRoboImage("../fastlane/screenshots-extra/${FOLDER.getValue(language)}/$name.png")
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        capture(name)
    }

    @Test
    fun load() {
        // The load screen plays for someone with no answers yet; step the clock by hand to stop on it.
        rule.mainClock.autoAdvance = false
        launch {
            val tagline = hasText(strings.tagline)
            var found = false
            for (i in 0 until 40) {
                rule.mainClock.advanceTimeByFrame()
                ShadowLooper.idleMainLooper()
                if (exists(tagline)) {
                    found = true
                    break
                }
                Thread.sleep(10)
            }
            if (!found) fail("The load screen never showed its tagline")
            // The spinner settles; still under the load screen's minimum time of 1.5 s.
            rule.mainClock.advanceTimeBy(400)
            capture("load")
        }
    }

    @Test
    fun credits() = launch {
        waitForHome()
        tap(strings.credits)
        waitFor(hasText(strings.creditsDeveloper))
        shot("credits")
    }

    @Test
    fun settings() = launch {
        waitForHome()
        tap(strings.settings)
        waitFor(hasText(strings.increaseFontSize) or hasContentDescription(strings.increaseFontSize))
        val tag = "settings.section"
        val scroller = rule.onNode(hasScrollAction() and hasAnyDescendant(hasTestTag(tag)))
        val viewport = scroller.fetchSemanticsNode().boundsInRoot
        val gap = with(rule.density) { 8.dp.toPx() }
        val count = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().size
        // boundsInRoot is clipped to the scroller, which would make a card taller than the screen look fully visible.
        fun top(i: Int) = rule.onAllNodesWithTag(tag)[i].fetchSemanticsNode().positionInRoot.y
        fun bottom(i: Int) = top(i) + rule.onAllNodesWithTag(tag)[i].fetchSemanticsNode().size.height
        var visible = emptySet<Int>()
        var emitted = 0
        for (i in 0 until count) {
            // A card that was fully on screen in the previous shot would only repeat.
            if (i in visible) continue
            val cardTop = top(i)
            scroller.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, cardTop - viewport.top - gap) }
            rule.waitForIdle()
            emitted++
            capture("settings-$emitted")
            visible = (0 until count).filter {
                top(it) >= viewport.top && bottom(it) <= viewport.bottom
            }.toSet()
        }
    }

    @Test
    fun guide() = launch {
        waitForHome()
        tap(strings.howToPlay)
        waitFor(hasText(strings.guideStylesHeading))
        shot("guide")
    }

    @Test
    fun levels() = launch {
        openStyle(GameMode.Regular, GameStyle.GuessSurah)
        waitFor(hasTestTag("level.0"))
        shot("levels")
    }

    @Test
    fun revelation() = launch {
        waitForHome()
        tap(strings.play)
        val title = hasText(strings.revelationTitle)
        waitFor(title)
        rule.onAllNodes(title).onFirst().performScrollTo().performClick()
        waitFor(hasText(strings.revelationQuestion))
        shot("revelation")
    }

    @Test
    fun survivalResult() {
        runBlocking {
            ApplicationProvider.getApplicationContext<HafizApp>().container.progress.setAutoAdvance(false)
        }
        launch {
            openStyle(GameMode.Survival, GameStyle.GuessSurah)
            tapTag("level.0")
            val result = hasText(strings.resultTitle)
            val next = hasText(strings.next)
            var done = false
            for (i in 0 until 60) {
                if (exists(result)) {
                    done = true
                    break
                }
                if (exists(next)) {
                    rule.onAllNodes(next).onFirst().performClick()
                } else {
                    tapTag(QuizTestTags.option(0))
                }
                rule.waitForIdle()
            }
            if (!done) fail("No result screen after 60 answers")
            shot("survival-result")
        }
    }

    private companion object {
        val FOLDER = mapOf(
            AppLanguage.Arabic to "ar",
            AppLanguage.English to "en-US",
            AppLanguage.German to "de-DE",
            AppLanguage.Spanish to "es-ES",
            AppLanguage.French to "fr-FR",
            AppLanguage.Italian to "it-IT",
            AppLanguage.Portuguese to "pt-BR",
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun languages(): List<Array<AppLanguage>> = AppLanguage.entries.map { arrayOf(it) }
    }
}
