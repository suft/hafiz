package suft.android.hafiz.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar
import suft.android.hafiz.MainActivity
import suft.android.hafiz.R
import suft.android.hafiz.data.Progress
import suft.android.hafiz.data.localEpochDay
import suft.android.hafiz.data.millisUntilNextLocalDay
import suft.android.hafiz.domain.Weekday
import suft.android.hafiz.ui.i18n.Strings
import suft.android.hafiz.ui.i18n.stringsFor

object ReminderNotifier {
    private const val DAILY_CHANNEL = "reminders"
    private const val STREAK_CHANNEL = "streak"

    /** Posts the [kind] reminder when it is [reminderDue] and the app may show notifications. */
    fun deliver(context: Context, kind: ReminderKind, progress: Progress, nowMillis: Long = System.currentTimeMillis()) {
        val today = localEpochDay(nowMillis)
        val weekday = Weekday.ofCalendarDay(
            Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.DAY_OF_WEEK),
        )
        if (!reminderDue(kind, progress, today, weekday)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val strings = stringsFor(progress.language)
        createChannels(context, strings)

        val (channel, title, text) = when (kind) {
            ReminderKind.Daily -> Triple(DAILY_CHANNEL, strings.reminderTitle, strings.reminderBody)
            ReminderKind.Streak -> Triple(
                STREAK_CHANNEL,
                strings.streakReminderTitle,
                strings.streakAtRisk(progress.streakAnswersLeft(today)),
            )
        }
        // Like the launcher icon: brings a running app forward unchanged, otherwise starts at Home.
        val open = Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ornament_rub_el_hizb)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE))
            .setAutoCancel(true)
            .setTimeoutAfter(millisUntilNextLocalDay(nowMillis))
            .build()
        NotificationManagerCompat.from(context).notify(kind.notificationId, notification)
    }

    /** On every delivery, so a language change renames the channels. */
    private fun createChannels(context: Context, strings: Strings) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(DAILY_CHANNEL, strings.reminderLabel, NotificationManager.IMPORTANCE_DEFAULT),
        )
        manager.createNotificationChannel(
            NotificationChannel(STREAK_CHANNEL, strings.streakReminderLabel, NotificationManager.IMPORTANCE_DEFAULT),
        )
    }
}
