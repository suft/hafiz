package suft.android.hafiz.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.TimeZone
import suft.android.hafiz.domain.Weekday

/** Keeps one alarm per [ReminderKind] armed for its next occurrence, or cancelled while the kind is off. */
class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun apply(settings: ReminderSettings, nowMillis: Long = System.currentTimeMillis()) {
        for (kind in ReminderKind.entries) {
            val enabled = if (kind == ReminderKind.Daily) settings.enabled else settings.streakEnabled
            val minute = if (kind == ReminderKind.Daily) settings.minute else settings.streakMinute
            val days = if (kind == ReminderKind.Daily) settings.days else Weekday.entries.toSet()
            val at = if (enabled) nextReminderAt(nowMillis, TimeZone.getDefault(), minute, days) else null
            if (at != null) {
                // Inexact on purpose: exact alarms need SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM, which Play restricts,
                // and a reminder a few minutes late does no harm.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent(kind))
            } else {
                alarmManager.cancel(pendingIntent(kind))
            }
        }
    }

    private fun pendingIntent(kind: ReminderKind): PendingIntent = PendingIntent.getBroadcast(
        context,
        kind.notificationId,
        Intent(context, ReminderReceiver::class.java).setAction(kind.action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
