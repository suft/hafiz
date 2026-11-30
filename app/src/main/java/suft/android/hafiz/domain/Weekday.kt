package suft.android.hafiz.domain

import java.util.Calendar

/** Days a reminder can repeat on; [calendarDay] is the java.util.Calendar constant. */
enum class Weekday(val calendarDay: Int) {
    Monday(Calendar.MONDAY),
    Tuesday(Calendar.TUESDAY),
    Wednesday(Calendar.WEDNESDAY),
    Thursday(Calendar.THURSDAY),
    Friday(Calendar.FRIDAY),
    Saturday(Calendar.SATURDAY),
    Sunday(Calendar.SUNDAY),
    ;

    companion object {
        fun ofCalendarDay(day: Int): Weekday = entries.first { it.calendarDay == day }

        /** All seven, starting on the device locale's first day of the week (Monday, Saturday or Sunday). */
        fun inLocaleOrder(firstDay: Int = Calendar.getInstance().firstDayOfWeek): List<Weekday> {
            val start = entries.indexOf(ofCalendarDay(firstDay))
            return entries.drop(start) + entries.take(start)
        }
    }
}
