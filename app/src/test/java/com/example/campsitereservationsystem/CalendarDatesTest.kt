/*
 * CalendarDatesTest.kt
 * Here we test the date helpers used by the real-date calendar
 * (owner Availability, entrant Booking and the Reservations screens).
 * Every date is a "yyyy-MM-dd" string, for example "2027-01-09".
 */

package com.example.campsitereservationsystem

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalendarDatesTest {

    // Checks that a stay gives one night for each day, and the check-out day is not a night
    @Test
    fun testNightsBetween() {
        val nights = CalendarDates.nightsBetween("2027-01-09", "2027-01-12")

        assertEquals(listOf("2027-01-09", "2027-01-10", "2027-01-11"), nights)
    }

    // Checks that a stay going into the next month still gives the right nights
    @Test
    fun testNightsBetweenTwoMonths() {
        val nights = CalendarDates.nightsBetween("2027-01-30", "2027-02-02")

        assertEquals(listOf("2027-01-30", "2027-01-31", "2027-02-01"), nights)
    }

    // Checks that there are no nights when check-out is not after check-in
    @Test
    fun testNoNightsForWrongDates() {
        assertTrue(CalendarDates.nightsBetween("2027-01-12", "2027-01-09").isEmpty())
        assertTrue(CalendarDates.nightsBetween("2027-01-09", "2027-01-09").isEmpty())
    }

    // Checks that a date that is not real gives no nights instead of crashing
    @Test
    fun testNoNightsForBadText() {
        assertTrue(CalendarDates.nightsBetween("hello", "2027-01-12").isEmpty())
        assertTrue(CalendarDates.nightsBetween("2027-02-30", "2027-03-02").isEmpty())
    }

    // Checks the month grid: 42 squares, and January 2027 starts on a Friday
    // so the 1st is in the 5th square (4 empty squares for Mon-Thu first)
    @Test
    fun testMonthSquares() {
        val squares = CalendarDates.monthSquares(YearMonth.of(2027, 1))

        assertEquals(42, squares.size)
        assertNull(squares[0])
        assertNull(squares[3])
        assertEquals("2027-01-01", squares[4])
        assertEquals("2027-01-31", squares[34])
        assertNull(squares[35])
    }

    // Checks a month that starts on a Monday: the 1st is the very first square
    @Test
    fun testMonthSquaresStartingMonday() {
        val squares = CalendarDates.monthSquares(YearMonth.of(2027, 2))

        assertEquals("2027-02-01", squares[0])
        assertEquals("2027-02-28", squares[27])
        assertNull(squares[28])
    }

    // Checks that dates are shown as MM/dd/yyyy like in the storyboard
    @Test
    fun testShortText() {
        assertEquals("01/09/2027", CalendarDates.shortText("2027-01-09"))

        // Text that is not a date is shown as it is
        assertEquals("hello", CalendarDates.shortText("hello"))
    }

    // Checks reading a date, and that impossible dates give null
    @Test
    fun testToDate() {
        assertEquals(LocalDate.of(2027, 1, 9), CalendarDates.toDate("2027-01-09"))
        assertNull(CalendarDates.toDate("2027-02-30"))
        assertNull(CalendarDates.toDate(""))
    }

    // Checks the small helpers for the day number and the month of a date
    @Test
    fun testDayNumberAndMonth() {
        assertEquals(9, CalendarDates.dayNumber("2027-01-09"))
        assertEquals(YearMonth.of(2027, 1), CalendarDates.monthOf("2027-01-09"))
    }
}


