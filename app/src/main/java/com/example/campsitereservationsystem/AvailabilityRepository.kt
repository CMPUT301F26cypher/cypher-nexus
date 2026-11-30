// Saving and loading a campsite's availability in Firestore (real dates).

package com.example.campsitereservationsystem

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/**
 * Reads and writes the availability of each campsite.
 *
 * Firestore layout: availabilitySchedules/{campsiteId}
 * - "availableDates": list of "yyyy-MM-dd" nights the owner opened for booking
 * - "bookedDates": list of "yyyy-MM-dd" nights that already have a reservation
 *
 * The owner screen only ever writes "availableDates".
 * "bookedDates" is written by the entrant Booking (Frames 56-59), so an owner can never erase a booking.
 */
class AvailabilityRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val schedules = db.collection("availabilitySchedules")

    /**
     * Loads the availability of a campsite.
     *
     * @param onLoaded Called with the saved schedule. A campsite with nothing saved gets an empty one.
     * @param onError Called if Firestore could not be reached.
     */
    fun load(
        campsiteId: String,
        onLoaded: (AvailabilitySchedule) -> Unit,
        onError: () -> Unit
    ) {
        schedules.document(campsiteId).get()
            .addOnSuccessListener { document -> onLoaded(readAvailabilitySchedule(document)) }
            .addOnFailureListener { onError() }
    }

    /**
     * Saves the nights the owner opened for booking. Booked nights are never touched.
     *
     * @param onResult Called with true when saved, or false if it could not be saved.
     */
    fun saveAvailableDates(
        campsiteId: String,
        availableDates: Set<String>,
        onResult: (Boolean) -> Unit
    ) {
        val data = mapOf("availableDates" to availableDates.sorted())

        // merge() changes only "availableDates" and keeps "bookedDates" as it is.
        schedules.document(campsiteId).set(data, SetOptions.merge())
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    /** Saves the same open nights to several schedule documents at once (all or nothing). */
    fun saveAvailableDatesToAll(
        documentIds: Collection<String>,
        availableDates: Set<String>,
        onResult: (Boolean) -> Unit
    ) {
        val data = mapOf("availableDates" to availableDates.sorted())
        val batch = db.batch()
        for (id in documentIds) {
            // merge keeps each campsite's existing "bookedDates"
            batch.set(schedules.document(id), data, SetOptions.merge())
        }
        batch.commit()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}

/**
 * Turns an availabilitySchedules document into an [AvailabilitySchedule].
 * Shared by every file that reads availability, so they all read it the same way.
 * A missing document or field gives an empty set.
 */
fun readAvailabilitySchedule(document: DocumentSnapshot): AvailabilitySchedule {
    return AvailabilitySchedule(
        availableDates = readDates(document, "availableDates"),
        bookedDates = readDates(document, "bookedDates")
    )
}

// Reads a list of "yyyy-MM-dd" dates, skipping anything that is not a real date.
private fun readDates(document: DocumentSnapshot, field: String): Set<String> {
    val list = document.get(field) as? List<*> ?: return emptySet()
    val dates = mutableSetOf<String>()
    for (item in list) {
        val text = item as? String ?: continue
        if (CalendarDates.toDate(text) != null) {
            dates.add(text)
        }
    }
    return dates
}
