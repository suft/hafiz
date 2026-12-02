package suft.android.hafiz.ui.settings

import android.Manifest
import android.app.Application
import android.text.format.DateFormat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import suft.android.hafiz.AppContainer
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.domain.Weekday
import suft.android.hafiz.testing.awaitProgress
import suft.android.hafiz.testing.testContainer
import suft.android.hafiz.ui.i18n.EnglishStrings
import suft.android.hafiz.ui.theme.HafizTheme

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SettingsScreenTest {

    @get:Rule val rule = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        container = testContainer(tmp)
        rule.setContent {
            HafizTheme(AppLanguage.English, darkTheme = false) {
                val p by container.progressState.collectAsState()
                p?.let { SettingsScreen(container, it, "x", {}) }
            }
        }
    }

    private fun tap(tag: String) {
        rule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    @Test
    fun dailyReminderTurnsOnWithItsTimeAndDays() {
        tap("settings.reminder")
        awaitProgress(container) { it.reminderEnabled }

        val is24Hour = DateFormat.is24HourFormat(ApplicationProvider.getApplicationContext<Application>())
        rule.onNodeWithTag("settings.reminderTime").performScrollTo()
            .assertTextContains(EnglishStrings.timeOfDay(20 * 60, is24Hour), substring = true)

        tap("settings.reminderDay.Monday")
        val p = awaitProgress(container) { Weekday.Monday !in it.reminderDays }
        assertTrue(Weekday.Tuesday in p.reminderDays)
    }

    @Test
    fun streakReminderHasItsOwnSwitchAndTime() {
        tap("settings.streakReminder")
        awaitProgress(container) { it.streakReminderEnabled }

        rule.onNodeWithTag("settings.streakReminderTime").performScrollTo().assertExists()
    }

    @Test
    fun holdOnTouchIsOffUntilSwitchedOn() {
        assertFalse(awaitProgress(container) { true }.holdOnTouch)

        tap("settings.holdOnTouch")
        awaitProgress(container) { it.holdOnTouch }
    }
}
