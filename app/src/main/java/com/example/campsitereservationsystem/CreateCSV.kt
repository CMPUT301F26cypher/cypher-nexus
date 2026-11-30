package com.example.campsitereservationsystem

import java.io.OutputStream

/**
 * Creates CSV file containing reservation details.
 * Users are able to download details from both
 * canceled and active reservations. Information
 * added to CSV include, reservation id, campsite name,
 * location, entrant name, check-in/out dates, and status
 *
 * Reference:
 * Baeldung, "Read and Write CSV Files With Kotlin"
 * https://www.baeldung.com/kotlin/csv-files
 *
 * -Used as a reference for understanding how to write CSV files in Kotlin
 *
 * @receiver OutputStream used to write the CSV data
 * @param info - Reservation information
 */

fun OutputStream.createCSV(info: ReservationInfo) {
    val writer = bufferedWriter()
    val reservation = info.reservation

    // Write headers
    writer.write(
        "Reservation ID,Campsite,Location,Entrant,Check In,Check Out,Status"
    )
    writer.newLine()

    // Write info
    writer.write(
        "${csvField(reservation.reservationID)}," +
                "${csvField(info.campsiteName)}," +
                "${csvField(info.location)}," +
                "${csvField(info.entrantName)}," +
                "${csvField(reservation.startDate)}," +
                "${csvField(reservation.endDate)}," +
                csvField(reservation.status.name)
    )
    writer.newLine()
    writer.flush() // Writes remaining buffered data to output

}

// Handles commas and quotes when converting to CSV fields
private fun csvField(value: String): String {
    return "\"" + value.replace("\"", "\"\"") + "\""
}
