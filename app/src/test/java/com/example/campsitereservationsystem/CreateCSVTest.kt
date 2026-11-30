package com.example.campsitereservationsystem
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayOutputStream

class CreateCSVTest {
    private lateinit var info: ReservationInfo
    private lateinit var output: ByteArrayOutputStream

    // Create sample reservation for testing
    @Before
    fun setUp() {
        val reservation = Reservation(
            reservationID = "reservation123",
            campsiteID = "campsite123",
            entrantID = "entrant123",
            startDate = "2026-11-10",
            endDate = "2026-11-15",
            status = ReserveStatus.CONFIRMED,
            rulesAcknowledged = true
        )

        info = ReservationInfo(
            reservation = reservation,
            campsiteName = "campsite 1",
            location = "Banff, Alberta",
            entrantName = "Test Entrant",
            ownerID = "owner123"
        )

        output = ByteArrayOutputStream()
    }

    // Checks if CSV headers are outputted correctly
    @Test
    fun testCSVHeaders() {
        output.createCSV(info)

        val csv = output.toString("UTF-8")

        assertEquals(
            "Reservation ID,Campsite,Location,Entrant,Check In,Check Out,Status",
            csv.lineSequence().first()
        )
    }

    // Checks if reservation details are exported correctly
    @Test
    fun testReservationCSV() {
        output.createCSV(info)

        val csv = output.toString("UTF-8")

        assertTrue(csv.contains("\"reservation123\""))
        assertTrue(csv.contains("\"campsite 1\""))
        assertTrue(csv.contains("\"Banff, Alberta\""))
        assertTrue(csv.contains("\"Test Entrant\""))
        assertTrue(csv.contains("\"2026-11-10\""))
        assertTrue(csv.contains("\"2026-11-15\""))
        assertTrue(csv.contains("\"CONFIRMED\""))
    }

    // Checks if cancelled reservations are outputted correctly
    @Test
    fun testCancellationCSV() {
        val cancelledInfo = info.copy(
            reservation = info.reservation.copy(
                status = ReserveStatus.CANCELLED
            )
        )

        output.createCSV(cancelledInfo)

        val csv = output.toString("UTF-8")

        assertTrue(csv.contains("\"CANCELLED\""))
        assertFalse(csv.contains("\"CONFIRMED\""))
    }

    // Checks if quotations and commas are handled
    @Test
    fun testCSVSpecialCharacters() {
        val updatedInfo = info.copy(
            campsiteName = "campsite \"1\""
        )

        output.createCSV(updatedInfo)

        val csv = output.toString("UTF-8")

        assertTrue(csv.contains("\"campsite \"\"1\"\"\""))
        assertTrue(csv.contains("\"Banff, Alberta\""))
    }
}
