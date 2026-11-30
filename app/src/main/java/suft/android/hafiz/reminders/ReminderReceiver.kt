package suft.android.hafiz.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import suft.android.hafiz.appContainer

/** Fired by the reminder alarms: shows the notification if it is due, then arms the next occurrence. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = ReminderKind.entries.firstOrNull { it.action == intent.action } ?: return
        val container = context.appContainer
        val pending = goAsync()
        container.appScope.launch {
            try {
                val p = container.progress.progress.first()
                ReminderNotifier.deliver(context, kind, p)
                container.reminderScheduler.apply(ReminderSettings.of(p))
            } finally {
                pending.finish()
            }
        }
    }
}

/**
 * Alarms are lost on reboot, on an app update and on force-stop, and the wall-clock time shifts on a time or zone
 * change: arm them again.
 */
class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val container = context.appContainer
        val pending = goAsync()
        container.appScope.launch {
            try {
                container.reminderScheduler.apply(ReminderSettings.of(container.progress.progress.first()))
            } finally {
                pending.finish()
            }
        }
    }
}
