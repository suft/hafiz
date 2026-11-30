package suft.android.hafiz.reminders

import java.util.Calendar
import java.util.TimeZone
import suft.android.hafiz.data.Progress
import suft.android.hafiz.domain.Weekday

enum class ReminderKind(val notificationId: Int, val action: String) {
    Daily(1, "suft.android.hafiz.action.REMIND_DAILY"),
    Streak(2, "suft.android.hafiz.action.REMIND_STREAK"),
}

/** What the scheduler needs; equal values mean no rescheduling. */
data class ReminderSettings(
    val enabled: Boolean,
    val minute: Int,
    val days: Set<Weekday>,
    val streakEnabled: Boolean,
    val streakMinute: Int,
) {
    companion object {
        fun of(p: Progress) = ReminderSettings(
            p.reminderEnabled,
            p.reminderMinute,
            p.reminderDays,
            p.streakReminderEnabled,
            p.streakReminderMinute,
        )
    }
}

/** The first moment strictly after [nowMillis] at [minuteOfDay] local time on one of [days]; null when [days] is empty. */
fun nextReminderAt(nowMillis: Long, zone: TimeZone, minuteOfDay: Int, days: Set<Weekday>): Long? {
    if (days.isEmpty()) return null
    val minute = minuteOfDay.coerceIn(0, Progress.MINUTES_PER_DAY - 1)
    val cal = Calendar.getInstance(zone).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, minute / 60)
        set(Calendar.MINUTE, minute % 60)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (cal.timeInMillis <= nowMillis) cal.add(Calendar.DAY_OF_MONTH, 1)
    repeat(7) {
        if (Weekday.ofCalendarDay(cal.get(Calendar.DAY_OF_WEEK)) !in days) cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return cal.timeInMillis
}

/** Whether a [kind] reminder firing on local epoch day [today], a [weekday], should be shown. */
fun reminderDue(kind: ReminderKind, progress: Progress, today: Long, weekday: Weekday): Boolean = when (kind) {
    ReminderKind.Daily -> progress.reminderEnabled && weekday in progress.reminderDays &&
        progress.answersToday(today) < Progress.STREAK_MIN_ANSWERS
    ReminderKind.Streak -> progress.streakReminderEnabled && progress.streakAtRisk(today)
}
