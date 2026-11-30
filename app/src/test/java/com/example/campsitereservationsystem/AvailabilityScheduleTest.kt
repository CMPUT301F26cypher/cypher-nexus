/*
 * AvailabilityScheduleTest.kt
 * Here we test the availability of one campsite:
 * which nights the owner opened, which are booked,
 * and the rules for booking a stay and changing dates.
 */

package com.example.campsitereservationsystem

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AvailabilityScheduleTest {

    private lateinit var schedule: AvailabilitySchedule

    // Today for these tests, so the results do not depend on the real date
    private val today = "2027-01-05"

    // Create a sample schedule for testing:
    // the owner opened Jan 9, 10, 12 and 13, and Jan 11 is already booked
    @Before
    fun setUp() {
        schedule = AvailabilitySchedule(
            availableDates = setOf("2027-01-09", "2027-01-10", "2027-01-12", "2027-01-13"),
            bookedDates = setOf("2027-01-11")
        )
    }

    // Checks that a night is free only if the owner opened it and nobody booked it
    @Test
    fun testIsFree() {
        assertTrue(schedule.isFree("2027-01-09"))
        assertFalse(schedule.isFree("2027-01-11"))   // booked
        assertFalse(schedule.isFree("2027-01-20"))   // never opened
    }

    // Checks a stay where every night is free.
    // Jan 11 is booked, but it is the check-out day, so it is not a night of the stay.
    @Test
    fun testCanStay() {
        assertTrue(schedule.canStay("2027-01-09", "2027-01-11"))
        assertTrue(schedule.canStay("2027-01-12", "2027-01-14"))
    }

    // Checks that a stay is not allowed if one of its nights is booked or not opened
    @Test
    fun testCannotStay() {
        assertFalse(schedule.canStay("2027-01-10", "2027-01-12"))   // Jan 11 is booked
        assertFalse(schedule.canStay("2027-01-13", "2027-01-15"))   // Jan 14 was never opened
        assertFalse(schedule.canStay("2027-01-09", "2027-01-09"))   // zero nights
    }

    // Checks that the owner can change future dates, but not booked or past dates
    @Test
    fun testCanChange() {
        assertTrue(schedule.canChange("2027-01-20", today))
        assertFalse(schedule.canChange("2027-01-11", today))   // booked
        assertFalse(schedule.canChange("2027-01-01", today))   // in the past
    }

    // Checks that tapping a closed date opens it, and tapping an open date closes it
    @Test
    fun testToggle() {
        val opened = schedule.toggle("2027-01-20", today)
        assertTrue("2027-01-20" in opened.availableDates)

        val closed = schedule.toggle("2027-01-09", today)
        assertFalse("2027-01-09" in closed.availableDates)
    }

    // Checks that tapping a booked or past date does not change anything
    @Test
    fun testToggleDoesNothing() {
        assertEquals(schedule, schedule.toggle("2027-01-11", today))
        assertEquals(schedule, schedule.toggle("2027-01-01", today))
    }

    // Checks which date the calendar opens on:
    // the first saved date from today, or today if there are none left
    @Test
    fun testFirstDateToShow() {
        assertEquals("2027-01-09", schedule.firstDateToShow(today))
        assertEquals("2027-02-01", schedule.firstDateToShow("2027-02-01"))
    }

    // Checks the error message when the owner confirms without choosing any dates
    @Test
    fun testProblem() {
        assertEquals("", schedule.problem())
        assertEquals(
            "Please choose at least one date that winners can book.",
            AvailabilitySchedule().problem()
        )
    }
}


