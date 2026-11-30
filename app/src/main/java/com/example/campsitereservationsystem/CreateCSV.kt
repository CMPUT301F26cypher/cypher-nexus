package com.example.campsitereservationsystem

import java.io.OutputStream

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

// Handles commas and quotes that may be inputted within CSV fields
private fun csvField(value: String): String {
    return "\"" + value.replace("\"", "\"\"") + "\""
}
