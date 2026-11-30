package suft.android.hafiz.reminders

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import suft.android.hafiz.data.Progress
import suft.android.hafiz.data.localEpochDay
import suft.android.hafiz.domain.AppLanguage
import suft.android.hafiz.ui.i18n.ArabicStrings
import suft.android.hafiz.ui.i18n.EnglishStrings

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ReminderNotifierTest {

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val posted
        get() = shadowOf(app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).allNotifications

    @Before
    fun grant() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @Test
    fun dailyReminderUsesTheAppLanguage() {
        ReminderNotifier.deliver(app, ReminderKind.Daily, Progress(language = AppLanguage.Arabic, reminderEnabled = true))

        assertEquals(1, posted.size)
        assertEquals(ArabicStrings.reminderTitle, posted.single().extras.getCharSequence(Notification.EXTRA_TITLE).toString())
    }

    @Test
    fun streakReminderSaysHowManyAnswersAreLeft() {
        val today = localEpochDay()
        ReminderNotifier.deliver(
            app,
            ReminderKind.Streak,
            Progress(
                language = AppLanguage.English,
                streakReminderEnabled = true,
                dayStreak = 3,
                lastStreakDay = today - 1,
                lastActiveDay = today,
                answersOnLastActiveDay = 9,
            ),
        )

        assertEquals(1, posted.size)
        assertEquals(EnglishStrings.streakAtRisk(1), posted.single().extras.getCharSequence(Notification.EXTRA_TEXT).toString())
    }

    @Test
    fun nothingIsPostedOnceTodaysAnswersAreDone() {
        val today = localEpochDay()
        ReminderNotifier.deliver(
            app,
            ReminderKind.Daily,
            Progress(reminderEnabled = true, lastActiveDay = today, answersOnLastActiveDay = 10),
        )

        assertEquals(0, posted.size)
    }
}
