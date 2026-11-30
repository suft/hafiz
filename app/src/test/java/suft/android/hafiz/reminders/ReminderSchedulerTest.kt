package suft.android.hafiz.reminders

import android.app.AlarmManager
import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import suft.android.hafiz.domain.Weekday

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ReminderSchedulerTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val scheduler = ReminderScheduler(context)
    private val alarms get() = shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).scheduledAlarms
    private val all = Weekday.entries.toSet()
    private val now = System.currentTimeMillis()

    private fun settings(daily: Boolean, streak: Boolean) =
        ReminderSettings(daily, 20 * 60, all, streak, 21 * 60)

    @Test
    fun dailyReminderIsArmedForItsNextOccurrence() {
        scheduler.apply(settings(daily = true, streak = false), now)

        assertEquals(1, alarms.size)
        val at = alarms.single().triggerAtTime
        val cal = Calendar.getInstance().apply { timeInMillis = at }
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertTrue(at > now && at <= now + 8 * 24 * 3_600_000L)
    }

    @Test
    fun turningTheReminderOffCancelsItsAlarm() {
        scheduler.apply(settings(daily = true, streak = false), now)
        scheduler.apply(settings(daily = false, streak = false), now)

        assertEquals(0, alarms.size)
    }

    @Test
    fun bothKindsKeepTheirOwnAlarm() {
        scheduler.apply(settings(daily = true, streak = true), now)
        assertEquals(2, alarms.size)

        scheduler.apply(settings(daily = false, streak = true), now)
        assertEquals(1, alarms.size)
        assertEquals(21, Calendar.getInstance().apply { timeInMillis = alarms.single().triggerAtTime }.get(Calendar.HOUR_OF_DAY))
    }
}
