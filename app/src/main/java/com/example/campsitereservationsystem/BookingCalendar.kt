// The entrant's booking calendar (Frames 56-57), now with real dates.
// It uses the shared MonthCalendar
package com.example.campsitereservationsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Shows a campsite's dates so the entrant can tap a check-in and then a check-out.
 * Frame 56 note: full grey = booked by someone else, green border = available,
 * full green = the days you selected (Frame 57: check-in and check-out).
 *
 * @param schedule The campsite's availability.
 * @param checkIn The chosen check-in ("yyyy-MM-dd"), or null.
 * @param checkOut The chosen check-out ("yyyy-MM-dd"), or null.
 * @param onDatePicked Called with the "yyyy-MM-dd" day that was tapped.
 */
@Composable
fun BookingCalendar(
    schedule: AvailabilitySchedule,
    checkIn: String?,
    checkOut: String?,
    onDatePicked: (String) -> Unit
) {
    val today = CalendarDates.today()

    // Opening on the first month that has open dates.
    var month by remember {
        mutableStateOf(CalendarDates.monthOf(schedule.firstDateToShow(today)))
    }

    // How each day looks.
    fun styleOf(date: String): DayStyle {
        // Frame 57: the chosen check-in and check-out days turn full green.
        if (date == checkIn || date == checkOut) {
            return DayStyle.FILLED
        }
        if (date < today) {
            return DayStyle.FADED
        }
        if (date in schedule.bookedDates) {
            return DayStyle.GREYED
        }
        if (date in schedule.availableDates) {
            return DayStyle.OUTLINED
        }
        return DayStyle.NORMAL
    }

    MonthCalendar(
        month = month,
        onMonthChange = { newMonth -> month = newMonth },
        styleOf = { date -> styleOf(date) },
        onDayClick = { date -> onDatePicked(date) }
    )
}
