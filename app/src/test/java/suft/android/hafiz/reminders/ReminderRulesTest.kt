package suft.android.hafiz.reminders

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.Weekday

class ReminderRulesTest {

    private val zone = TimeZone.getTimeZone("UTC")
    private val all = Weekday.entries.toSet()

    private fun at(day: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance(zone).run {
            clear()
            set(2026, Calendar.NOVEMBER, day, hour, minute, 0)
            timeInMillis
        }

    /** A Monday. */
    private val now = at(23, 19)

    @Test
    fun laterTodayWhenTheTimeHasNotPassed() {
        assertEquals(at(23, 20), nextReminderAt(now, zone, 20 * 60, all))
    }

    @Test
    fun tomorrowWhenTheTimeHasPassed() {
        assertEquals(at(24, 18), nextReminderAt(now, zone, 18 * 60, all))
    }

    @Test
    fun exactlyNowIsNotStrictlyAfter() {
        assertEquals(at(24, 20), nextReminderAt(at(23, 20), zone, 20 * 60, all))
    }

    @Test
    fun skipsToTheNextChosenWeekday() {
        assertEquals(at(25, 20), nextReminderAt(now, zone, 20 * 60, setOf(Weekday.Wednesday)))
        // Monday's slot is still ahead but Monday is not chosen; the same weekday a week on is not needed either.
        assertEquals(at(30, 20), nextReminderAt(at(24, 21), zone, 20 * 60, setOf(Weekday.Monday)))
    }

    @Test
    fun noDaysNoReminder() {
        assertNull(nextReminderAt(now, zone, 20 * 60, emptySet()))
    }

    private val today = 20_000L

    @Test
    fun dailyReminderIsSkippedOnceTheStreakAnswersAreDone() {
        val on = Progress(reminderEnabled = true)
        fun withAnswers(n: Int) = on.copy(lastActiveDay = today, answersOnLastActiveDay = n)
        assertTrue(reminderDue(ReminderKind.Daily, withAnswers(9), today, Weekday.Monday))
        assertTrue(reminderDue(ReminderKind.Daily, on, today, Weekday.Monday))
        assertFalse(reminderDue(ReminderKind.Daily, withAnswers(10), today, Weekday.Monday))
        // Answers of an earlier day do not count.
        assertTrue(reminderDue(ReminderKind.Daily, on.copy(lastActiveDay = today - 1, answersOnLastActiveDay = 30), today, Weekday.Monday))
    }

    @Test
    fun dailyReminderNeedsItsDayAndItsSwitch() {
        val p = Progress(reminderEnabled = true, reminderDays = setOf(Weekday.Monday))
        assertFalse(reminderDue(ReminderKind.Daily, p, today, Weekday.Tuesday))
        assertFalse(reminderDue(ReminderKind.Daily, p.copy(reminderEnabled = false), today, Weekday.Monday))
    }

    @Test
    fun streakReminderOnlyWhileTheStreakIsAtRisk() {
        val p = Progress(streakReminderEnabled = true, dayStreak = 3, lastStreakDay = today - 1)
        assertTrue(reminderDue(ReminderKind.Streak, p, today, Weekday.Thursday))
        assertFalse(reminderDue(ReminderKind.Streak, p.copy(lastStreakDay = today), today, Weekday.Thursday))
        assertFalse(reminderDue(ReminderKind.Streak, p.copy(dayStreak = 0, lastStreakDay = Progress.NO_DAY), today, Weekday.Thursday))
        assertFalse(reminderDue(ReminderKind.Streak, p.copy(streakReminderEnabled = false), today, Weekday.Thursday))
    }
}
