// Date helpers for the real-date calendar. Every date is a "yyyy-MM-dd" string

package com.example.campsitereservationsystem

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Small helpers for "yyyy-MM-dd" date strings.
 * Used by the owner Availability screen, the entrant Booking screen and the Reservations screens.
 *
 * Firestore can store strings directly, and strings in this format
 * sort like real dates, so "2027-01-09" < "2027-01-10" is true.
 */
object CalendarDates {

    private val shownFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy")

    /** @return Today's date, for example "2026-11-27". */
    fun today(): String {
        return LocalDate.now().toString()
    }

    /**
     * The nights of a stay. The check-out day is not a night.
     * Example: "2027-01-09" to "2027-01-12" gives ["2027-01-09", "2027-01-10", "2027-01-11"].
     *
     * @return The nights, or an empty list if the dates are not real or check-out is not after check-in.
     */
    fun nightsBetween(checkIn: String, checkOut: String): List<String> {
        val start = toDate(checkIn) ?: return emptyList()
        val end = toDate(checkOut) ?: return emptyList()

        val nights = mutableListOf<String>()
        var night = start
        while (night.isBefore(end)) {
            nights.add(night.toString())
            night = night.plusDays(1)
        }
        return nights
    }

    /**
     * Builds the 42 squares (6 weeks x 7 days) of a month, starting on Monday like the storyboard.
     * Squares before the 1st and after the last day of the month are null (empty squares).
     */
    fun monthSquares(month: YearMonth): List<String?> {
        val squares = mutableListOf<String?>()

        // Monday is 1 and Sunday is 7, so a month that starts on Friday needs 4 empty squares first.
        val emptySquaresBefore = month.atDay(1).dayOfWeek.value - 1
        repeat(emptySquaresBefore) {
            squares.add(null)
        }

        for (day in 1..month.lengthOfMonth()) {
            squares.add(month.atDay(day).toString())
        }

        // Filling the rest of the 6 weeks with empty squares.
        while (squares.size < 42) {
            squares.add(null)
        }
        return squares
    }

    /** @return The day of the month, for example 9 for "2027-01-09". */
    fun dayNumber(date: String): Int {
        return LocalDate.parse(date).dayOfMonth
    }

    /** @return The month a date belongs to, for example January 2027 for "2027-01-09". */
    fun monthOf(date: String): YearMonth {
        return YearMonth.from(LocalDate.parse(date))
    }

    /** @return A heading such as "January 2027". */
    fun monthTitle(month: YearMonth): String {
        val monthName = month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return "$monthName ${month.year}"
    }

    /** @return The date the way the storyboard shows it, for example "01/09/2027". */
    fun shortText(date: String): String {
        val realDate = toDate(date) ?: return date
        return realDate.format(shownFormat)
    }

    /** Reads a "yyyy-MM-dd" date. Returns null if the text is not a real date. */
    fun toDate(text: String): LocalDate? {
        return try {
            LocalDate.parse(text)
        } catch (e: Exception) {
            null
        }
    }
}
