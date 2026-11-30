// The dates of one campsite: which nights the owner opened, and which are already booked.

package com.example.campsitereservationsystem

/**
 * The availability of one campsite, using real dates.
 * Every date is a "yyyy-MM-dd" string, for example "2027-01-09".
 * Saved in Firestore at availabilitySchedules/{campsiteId}.
 *
 * Owner side (Frames 22-23, 26, 28): the owner opens and closes dates.
 * Entrant side (Frames 56-57): the entrant picks free nights to book.
 *
 * @property availableDates Nights the owner opened for booking.
 * @property bookedDates Nights that already have a reservation. Nobody can change these by tapping.
 */
data class AvailabilitySchedule(
    val availableDates: Set<String> = emptySet(),
    val bookedDates: Set<String> = emptySet()
) {

    /** A night is free when the owner opened it and nobody has booked it. */
    fun isFree(date: String): Boolean {
        return date in availableDates && date !in bookedDates
    }

    /**
     * Every night must be free. The check-out day itself does not need to be free.
     */
    fun canStay(checkIn: String, checkOut: String): Boolean {
        val nights = CalendarDates.nightsBetween(checkIn, checkOut)
        if (nights.isEmpty()) {
            return false
        }
        return nights.all { night -> isFree(night) }
    }

    /**
     * Owner side: may the owner open or close this date?
     * Not if it is booked (Frame 26: pressing it does nothing), and not if it is in the past.
     */
    fun canChange(date: String, today: String): Boolean {
        if (date in bookedDates) {
            return false
        }
        return date >= today
    }

    /**
     * Owner side: opens a closed date, or closes an open date (Frame 23: dates work as a toggle).
     * Booked and past dates stay as they are.
     */
    fun toggle(date: String, today: String): AvailabilitySchedule {
        if (!canChange(date, today)) {
            return this
        }
        if (date in availableDates) {
            return copy(availableDates = availableDates - date)
        }
        return copy(availableDates = availableDates + date)
    }

    /**
     * Picks the date whose month the calendar should open on:
     * the first saved date from today onward, or today if there is none.
     * (Frame 22: a new lottery starts at the current month. Frame 26: an update starts at the saved dates.)
     */
    fun firstDateToShow(today: String): String {
        val upcomingDates = (availableDates + bookedDates).filter { date -> date >= today }
        return upcomingDates.minOrNull() ?: today
    }

    /**
     * Owner side: checks the calendar before Confirm.
     * @return An empty string if it is fine, or a message for the error popup.
     */
    fun problem(): String {
        if (availableDates.isEmpty() && bookedDates.isEmpty()) {
            return "Please choose at least one date that winners can book."
        }
        return ""
    }

    // ------------------------------------------------------------------
    // TEMPORARY BRIDGE for the campsite search date filter (Juan's code).
    // Your filter still uses May 2027 day numbers (1-31), so these two give
    // you the same numbers worked out from the real dates.
    // Delete both once the filter uses real dates.
    // ------------------------------------------------------------------

    /** TEMPORARY: free nights in May 2027 as day numbers, for the old date filter. */
    /*val availableDays: Set<Int>
        get() = may2027DayNumbers(availableDates - bookedDates)

    /** TEMPORARY: booked nights in May 2027 as day numbers, for the old date filter. */
    val bookedDays: Set<Int>
        get() = may2027DayNumbers(bookedDates)

    private fun may2027DayNumbers(dates: Set<String>): Set<Int> {
        return dates
            .filter { date -> date.startsWith("2027-05-") }
            .map { date -> CalendarDates.dayNumber(date) }
            .toSet()
    }*/
}
